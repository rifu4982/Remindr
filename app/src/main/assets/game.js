(() => {
  const GRID_SIZE = 20;
  const HIGH_SCORE_KEY = "neon_snake_high_score_v1";

  const canvas = document.getElementById("game-canvas");
  const ctx = canvas.getContext("2d");
  const scoreEl = document.getElementById("score");
  const highScoreEl = document.getElementById("high-score");
  const speedSelect = document.getElementById("speed-select");
  const wrapToggle = document.getElementById("wrap-toggle");
  const soundToggle = document.getElementById("sound-toggle");
  const pauseBtn = document.getElementById("pause-btn");
  const restartBtn = document.getElementById("restart-btn");
  const overlay = document.getElementById("overlay");
  const overlayTitle = document.getElementById("overlay-title");
  const overlayMessage = document.getElementById("overlay-message");
  const startBtn = document.getElementById("start-btn");
  const dpadButtons = document.querySelectorAll(".dpad-btn");

  const DIRS = {
    UP: { x: 0, y: -1 },
    DOWN: { x: 0, y: 1 },
    LEFT: { x: -1, y: 0 },
    RIGHT: { x: 1, y: 0 },
  };

  const OPPOSITE = {
    UP: "DOWN",
    DOWN: "UP",
    LEFT: "RIGHT",
    RIGHT: "LEFT",
  };

  let snake = [];
  let direction = "RIGHT";
  let directionQueue = [];
  let apple = null;
  let bonusOrb = null;
  let bonusExpiresAt = 0;
  let applesEaten = 0;
  let score = 0;
  let highScore = loadHighScore();
  let status = "idle"; // idle | running | paused | gameover
  let stepMs = Number(speedSelect.value);
  let lastTick = 0;
  let lastFrame = 0;
  let particles = [];
  let audioCtx = null;
  let touchStart = null;

  highScoreEl.textContent = String(highScore);

  function loadHighScore() {
    try {
      const saved = localStorage.getItem(HIGH_SCORE_KEY);
      return saved ? Math.max(0, Number(saved) || 0) : 0;
    } catch {
      return 0;
    }
  }

  function saveHighScore(value) {
    try {
      localStorage.setItem(HIGH_SCORE_KEY, String(value));
    } catch {
      // Ignore storage errors in restricted environments.
    }
  }

  function playTone(freq, duration, type = "sine", volume = 0.08) {
    if (!soundToggle.checked) return;
    try {
      if (!audioCtx) {
        const AudioContextClass = window.AudioContext || window.webkitAudioContext;
        if (!AudioContextClass) return;
        audioCtx = new AudioContextClass();
      }
      if (audioCtx.state === "suspended") {
        audioCtx.resume();
      }
      const osc = audioCtx.createOscillator();
      const gain = audioCtx.createGain();
      osc.type = type;
      osc.frequency.setValueAtTime(freq, audioCtx.currentTime);
      gain.gain.setValueAtTime(volume, audioCtx.currentTime);
      gain.gain.exponentialRampToValueAtTime(0.001, audioCtx.currentTime + duration);
      osc.connect(gain);
      gain.connect(audioCtx.destination);
      osc.start();
      osc.stop(audioCtx.currentTime + duration);
    } catch {
      // Audio playback is optional.
    }
  }

  function initGameState() {
    const mid = Math.floor(GRID_SIZE / 2);
    snake = [
      { x: mid, y: mid },
      { x: mid - 1, y: mid },
      { x: mid - 2, y: mid },
    ];
    direction = "RIGHT";
    directionQueue = [];
    applesEaten = 0;
    score = 0;
    particles = [];
    bonusOrb = null;
    bonusExpiresAt = 0;
    scoreEl.textContent = "0";
    apple = spawnFreeCell();
    stepMs = Number(speedSelect.value);
  }

  function isOccupied(x, y) {
    if (snake.some((seg) => seg.x === x && seg.y === y)) return true;
    if (apple && apple.x === x && apple.y === y) return true;
    if (bonusOrb && bonusOrb.x === x && bonusOrb.y === y) return true;
    return false;
  }

  function spawnFreeCell() {
    const free = [];
    for (let y = 0; y < GRID_SIZE; y++) {
      for (let x = 0; x < GRID_SIZE; x++) {
        if (!isOccupied(x, y)) {
          free.push({ x, y });
        }
      }
    }
    if (free.length === 0) return null;
    return free[Math.floor(Math.random() * free.length)];
  }

  function spawnParticles(gridX, gridY, color) {
    const cellSize = canvas.width / GRID_SIZE;
    const cx = (gridX + 0.5) * cellSize;
    const cy = (gridY + 0.5) * cellSize;
    for (let i = 0; i < 12; i++) {
      const angle = (Math.PI * 2 * i) / 12 + Math.random() * 0.35;
      const speed = 1.2 + Math.random() * 2.4;
      particles.push({
        x: cx,
        y: cy,
        vx: Math.cos(angle) * speed,
        vy: Math.sin(angle) * speed,
        life: 1,
        color,
      });
    }
  }

  function setOverlay(visible, title = "", message = "", buttonLabel = "Start Game") {
    overlay.classList.toggle("hidden", !visible);
    if (visible) {
      overlayTitle.textContent = title;
      overlayMessage.textContent = message;
      startBtn.textContent = buttonLabel;
    }
  }

  function startGame() {
    window.__snakePauseIfRunning = () => { if (status === "running") togglePause(); };
  initGameState();
    status = "running";
    pauseBtn.textContent = "Pause";
    lastTick = performance.now();
    setOverlay(false);
  }

  function togglePause() {
    if (status === "running") {
      status = "paused";
      pauseBtn.textContent = "Resume";
      setOverlay(true, "Paused", "Press Space or click Resume to keep playing.", "Resume");
    } else if (status === "paused") {
      status = "running";
      pauseBtn.textContent = "Pause";
      lastTick = performance.now();
      setOverlay(false);
    }
  }

  function endGame(won = false) {
    status = "gameover";
    pauseBtn.textContent = "Pause";
    playTone(170, 0.28, "sawtooth", 0.09);
    if (navigator.vibrate) navigator.vibrate([90, 50, 120]);
    const title = won ? "You Cleared the Board!" : "Game Over";
    const msg = `Final Score: ${score}  |  Best: ${highScore}`;
    setOverlay(true, title, msg, "Play Again");
  }

  function queueDirection(nextDir) {
    if (!DIRS[nextDir]) return;
    if (status === "idle") {
      startGame();
    }
    if (status !== "running") return;

    const effectiveCurrent =
      directionQueue.length > 0 ? directionQueue[directionQueue.length - 1] : direction;
    if (nextDir === effectiveCurrent || OPPOSITE[nextDir] === effectiveCurrent) {
      return;
    }
    if (directionQueue.length < 2) {
      directionQueue.push(nextDir);
    }
  }

  function updateScore(points) {
    score += points;
    scoreEl.textContent = String(score);
    if (score > highScore) {
      highScore = score;
      highScoreEl.textContent = String(highScore);
      saveHighScore(highScore);
    }
  }

  function stepGame(now) {
    if (bonusOrb && now > bonusExpiresAt) {
      bonusOrb = null;
    }

    if (directionQueue.length > 0) {
      direction = directionQueue.shift();
    }

    const vec = DIRS[direction];
    let nextX = snake[0].x + vec.x;
    let nextY = snake[0].y + vec.y;

    if (wrapToggle.checked) {
      nextX = (nextX + GRID_SIZE) % GRID_SIZE;
      nextY = (nextY + GRID_SIZE) % GRID_SIZE;
    } else if (nextX < 0 || nextX >= GRID_SIZE || nextY < 0 || nextY >= GRID_SIZE) {
      endGame(false);
      return;
    }

    const eatingApple = apple && nextX === apple.x && nextY === apple.y;
    const eatingBonus = bonusOrb && nextX === bonusOrb.x && nextY === bonusOrb.y;
    const bodyToCheck = eatingApple ? snake : snake.slice(0, -1);

    if (bodyToCheck.some((seg) => seg.x === nextX && seg.y === nextY)) {
      endGame(false);
      return;
    }

    snake.unshift({ x: nextX, y: nextY });

    if (eatingApple) {
      applesEaten += 1;
      updateScore(10);
      spawnParticles(nextX, nextY, "#f43f5e");
      playTone(540, 0.08, "triangle", 0.08);
      if (navigator.vibrate) navigator.vibrate(18);
      apple = spawnFreeCell();
      if (!apple) {
        endGame(true);
        return;
      }
      if (applesEaten % 5 === 0 && !bonusOrb) {
        bonusOrb = spawnFreeCell();
        bonusExpiresAt = now + 7000;
      }
    } else {
      snake.pop();
    }

    if (eatingBonus) {
      updateScore(30);
      spawnParticles(nextX, nextY, "#f59e0b");
      playTone(760, 0.14, "sine", 0.1);
      if (navigator.vibrate) navigator.vibrate([25, 30, 35]);
      bonusOrb = null;
    }
  }

  function drawRoundedRect(x, y, w, h, r) {
    ctx.beginPath();
    ctx.roundRect(x, y, w, h, r);
    ctx.fill();
  }

  function drawBoard(now) {
    const size = canvas.width;
    const cell = size / GRID_SIZE;

    ctx.fillStyle = "#070b16";
    ctx.fillRect(0, 0, size, size);

    // Subtle arcade grid
    ctx.strokeStyle = "rgba(36, 49, 84, 0.35)";
    ctx.lineWidth = 1;
    for (let i = 1; i < GRID_SIZE; i++) {
      const pos = i * cell;
      ctx.beginPath();
      ctx.moveTo(pos, 0);
      ctx.lineTo(pos, size);
      ctx.stroke();

      ctx.beginPath();
      ctx.moveTo(0, pos);
      ctx.lineTo(size, pos);
      ctx.stroke();
    }

    // Regular apple
    if (apple) {
      const pulse = 1 + Math.sin(now * 0.008) * 0.08;
      const cx = (apple.x + 0.5) * cell;
      const cy = (apple.y + 0.5) * cell;
      ctx.save();
      ctx.fillStyle = "#f43f5e";
      ctx.shadowColor = "#f43f5e";
      ctx.shadowBlur = 12;
      ctx.beginPath();
      ctx.arc(cx, cy, cell * 0.34 * pulse, 0, Math.PI * 2);
      ctx.fill();
      ctx.restore();
    }

    // Golden bonus orb
    if (bonusOrb) {
      const remaining = Math.max(0, (bonusExpiresAt - now) / 7000);
      const cx = (bonusOrb.x + 0.5) * cell;
      const cy = (bonusOrb.y + 0.5) * cell;
      ctx.save();
      ctx.fillStyle = "#f59e0b";
      ctx.shadowColor = "#f59e0b";
      ctx.shadowBlur = 14;
      ctx.beginPath();
      ctx.arc(cx, cy, cell * 0.36, 0, Math.PI * 2);
      ctx.fill();

      ctx.strokeStyle = "#fde68a";
      ctx.lineWidth = 2;
      ctx.beginPath();
      ctx.arc(cx, cy, cell * 0.44, -Math.PI / 2, -Math.PI / 2 + Math.PI * 2 * remaining);
      ctx.stroke();
      ctx.restore();
    }

    // Snake segments
    for (let i = snake.length - 1; i >= 0; i--) {
      const seg = snake[i];
      const isHead = i === 0;
      const pad = isHead ? 2 : 3;
      const x = seg.x * cell + pad;
      const y = seg.y * cell + pad;
      const dim = cell - pad * 2;
      const ratio = 1 - i / Math.max(snake.length + 2, 4);

      ctx.fillStyle = isHead
        ? "#34d399"
        : `rgba(16, 185, 129, ${(0.45 + ratio * 0.55).toFixed(2)})`;
      drawRoundedRect(x, y, dim, dim, isHead ? 7 : 5);

      if (isHead) {
        drawSnakeEyes(seg, cell);
      }
    }

    // Particles
    for (let i = particles.length - 1; i >= 0; i--) {
      const p = particles[i];
      p.x += p.vx;
      p.y += p.vy;
      p.life -= 0.04;
      if (p.life <= 0) {
        particles.splice(i, 1);
        continue;
      }
      ctx.save();
      ctx.globalAlpha = p.life;
      ctx.fillStyle = p.color;
      ctx.beginPath();
      ctx.arc(p.x, p.y, 2.5, 0, Math.PI * 2);
      ctx.fill();
      ctx.restore();
    }
  }

  function drawSnakeEyes(head, cell) {
    const cx = (head.x + 0.5) * cell;
    const cy = (head.y + 0.5) * cell;
    const offsetForward = cell * 0.18;
    const offsetSide = cell * 0.16;
    const vec = DIRS[direction];

    const eye1 = {
      x: cx + vec.x * offsetForward - vec.y * offsetSide,
      y: cy + vec.y * offsetForward + vec.x * offsetSide,
    };
    const eye2 = {
      x: cx + vec.x * offsetForward + vec.y * offsetSide,
      y: cy + vec.y * offsetForward - vec.x * offsetSide,
    };

    ctx.fillStyle = "#052e16";
    [eye1, eye2].forEach((eye) => {
      ctx.beginPath();
      ctx.arc(eye.x, eye.y, 2.6, 0, Math.PI * 2);
      ctx.fill();
    });
  }

  function loop(now) {
    const dt = now - lastFrame;
    lastFrame = now;

    if (status === "running" && now - lastTick >= stepMs) {
      lastTick = now - ((now - lastTick) % stepMs);
      stepGame(now);
    }

    if (dt >= 0) {
      drawBoard(now);
    }
    requestAnimationFrame(loop);
  }

  document.addEventListener("keydown", (event) => {
    const keyMap = {
      ArrowUp: "UP",
      KeyW: "UP",
      ArrowDown: "DOWN",
      KeyS: "DOWN",
      ArrowLeft: "LEFT",
      KeyA: "LEFT",
      ArrowRight: "RIGHT",
      KeyD: "RIGHT",
    };

    if (keyMap[event.code]) {
      event.preventDefault();
      queueDirection(keyMap[event.code]);
      return;
    }

    if (event.code === "Space" || event.code === "KeyP") {
      event.preventDefault();
      if (status === "idle" || status === "gameover") {
        startGame();
      } else {
        togglePause();
      }
    }
  });

  dpadButtons.forEach((btn) => {
    btn.addEventListener("click", () => {
      queueDirection(btn.dataset.dir);
    });
  });

  canvas.addEventListener(
    "touchstart",
    (event) => {
      if (event.touches.length === 1) {
        touchStart = {
          x: event.touches[0].clientX,
          y: event.touches[0].clientY,
        };
      }
    },
    { passive: true }
  );

  canvas.addEventListener(
    "touchend",
    (event) => {
      if (!touchStart || event.changedTouches.length === 0) return;
      const dx = event.changedTouches[0].clientX - touchStart.x;
      const dy = event.changedTouches[0].clientY - touchStart.y;
      touchStart = null;

      if (Math.abs(dx) < 20 && Math.abs(dy) < 20) return;
      if (Math.abs(dx) > Math.abs(dy)) {
        queueDirection(dx > 0 ? "RIGHT" : "LEFT");
      } else {
        queueDirection(dy > 0 ? "DOWN" : "UP");
      }
    },
    { passive: true }
  );

  speedSelect.addEventListener("change", () => {
    stepMs = Number(speedSelect.value);
  });

  pauseBtn.addEventListener("click", togglePause);
  restartBtn.addEventListener("click", startGame);
  startBtn.addEventListener("click", () => {
    if (status === "paused") {
      togglePause();
    } else {
      startGame();
    }
  });

  window.__snakePauseIfRunning = () => { if (status === "running") togglePause(); };
  initGameState();
  requestAnimationFrame(loop);
})();
