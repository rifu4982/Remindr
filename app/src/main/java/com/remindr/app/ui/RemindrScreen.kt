package com.remindr.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindr.app.R
import com.remindr.app.data.AppThemeStyle
import com.remindr.app.data.Deadline
import com.remindr.app.data.DeadlineCategory
import com.remindr.app.data.UserProfile
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val DotQuiz = Color(0xFFA855F7)
private val DotExam = Color(0xFFF43F5E)
private val DotPresentation = Color(0xFF38BDF8)
private val DotAssignment = Color(0xFFF59E0B)
private val DotMidterm = Color(0xFF10B981)
private val DotFinal = Color(0xFFEC4899)

@Composable
fun RemindrScreen(
    theme: AppThemeStyle,
    user: UserProfile,
    savedProfiles: List<UserProfile>,
    deadlines: List<Deadline>,
    notificationsEnabled: Boolean,
    exactAlarmsEnabled: Boolean,
    currentVersion: String,
    onSelectTheme: (AppThemeStyle) -> Unit,
    onUpsertDeadline: (Deadline) -> Unit,
    onToggleCompleted: (String) -> Unit,
    onDeleteDeadline: (String) -> Unit,
    onRequestPermissions: () -> Unit,
    onTestNotification: () -> Unit,
    onCheckForUpdate: () -> Unit,
    onSignOut: () -> Unit
) {
    var selectedTab by remember { mutableStateOf("upcoming") }
    var selectedCategory by remember { mutableStateOf<DeadlineCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    var showThemeSheet by remember { mutableStateOf(false) }
    var showUrgentSheet by remember { mutableStateOf(false) }
    var showAccountDialog by remember { mutableStateOf(false) }
    var showAdminSheet by remember { mutableStateOf(false) }
    var showAddEditSheet by remember { mutableStateOf(false) }
    var editingDeadline by remember { mutableStateOf<Deadline?>(null) }
    var deletingDeadline by remember { mutableStateOf<Deadline?>(null) }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val activeAll = remember(deadlines) { deadlines.filter { !it.completed } }
    val urgentAll = remember(activeAll, nowMillis) {
        activeAll.filter { it.dueAtMillis - nowMillis <= 48L * 3600_000L }.sortedBy { it.dueAtMillis }
    }

    val filtered = remember(deadlines, selectedTab, selectedCategory, searchQuery) {
        val q = searchQuery.trim().lowercase()
        deadlines
            .filter { if (selectedTab == "completed") it.completed else !it.completed }
            .filter { selectedCategory == null || it.category == selectedCategory }
            .filter {
                q.isEmpty() ||
                    it.title.lowercase().contains(q) ||
                    it.course.lowercase().contains(q) ||
                    it.notes.lowercase().contains(q)
            }
            .sortedBy { it.dueAtMillis }
    }

    val overdue = remember(filtered, nowMillis, selectedTab) {
        if (selectedTab == "upcoming") filtered.filter { it.dueAtMillis <= nowMillis } else emptyList()
    }
    val within48 = remember(filtered, nowMillis, selectedTab) {
        if (selectedTab == "upcoming") {
            filtered.filter { it.dueAtMillis > nowMillis && it.dueAtMillis - nowMillis <= 48L * 3600_000L }
        } else emptyList()
    }
    val upcoming = remember(filtered, nowMillis, selectedTab) {
        if (selectedTab == "upcoming") {
            filtered.filter { it.dueAtMillis - nowMillis > 48L * 3600_000L }
        } else emptyList()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        TopographicBackground(theme = theme)

        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = {
                        editingDeadline = null
                        showAddEditSheet = true
                    },
                    containerColor = theme.accent,
                    contentColor = theme.onAccent,
                    shape = RoundedCornerShape(999.dp),
                    icon = { Icon(Icons.Default.Add, contentDescription = "Add Exam Date") },
                    text = { Text("Add Exam Date", fontWeight = FontWeight.ExtraBold) }
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top Bar
                item(key = "top_bar") {
                    TopBarHeader(
                        theme = theme,
                        user = user,
                        urgentCount = urgentAll.size,
                        onOpenAccount = { showAccountDialog = true },
                        onOpenThemePicker = { showThemeSheet = true },
                        onOpenUrgentSheet = { showUrgentSheet = true }
                    )
                }

                // Upcoming / Completed Tabs
                item(key = "nav_tabs") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = theme.surface,
                        border = BorderStroke(1.dp, theme.border)
                    ) {
                        Row(
                            modifier = Modifier.padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("upcoming" to "Upcoming", "completed" to "Completed").forEach { (key, label) ->
                                val isActive = selectedTab == key
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isActive) theme.accent else Color.Transparent)
                                        .clickable { selectedTab = key }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isActive) theme.onAccent else theme.onCardMuted
                                    )
                                }
                            }
                        }
                    }
                }

                // Notification Status Banner (auto-hides once permissions are active)
                if (!(notificationsEnabled && exactAlarmsEnabled)) {
                    item(key = "notif_banner") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = theme.surface,
                            border = BorderStroke(1.dp, theme.border)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                    Text(
                                        text = "Enable Mobile Notifications",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = theme.onCard
                                    )
                                    Text(
                                        text = "Receive reliable alerts even when the app is closed.",
                                        fontSize = 11.5.sp,
                                        color = theme.onCardMuted
                                    )
                                }
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable { onRequestPermissions() },
                                    shape = RoundedCornerShape(999.dp),
                                    color = theme.pillBg
                                ) {
                                    Text(
                                        text = "Enable",
                                        color = theme.pillText,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Hero Metrics
                item(key = "hero_metrics") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricCard(
                            theme = theme,
                            label = "ACTIVE EXAM DATES",
                            value = activeAll.size.toString(),
                            subtitle = "Upcoming milestones",
                            modifier = Modifier.weight(1f)
                        )
                        MetricCard(
                            theme = theme,
                            label = "DUE WITHIN 48H",
                            value = urgentAll.size.toString(),
                            subtitle = "Priority alerts",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Search Bar
                item(key = "search_bar") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(999.dp),
                        color = theme.surface,
                        border = BorderStroke(1.dp, theme.border)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = theme.onCardMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search quizzes, exams, courses, or notes",
                                        fontSize = 14.sp,
                                        color = theme.onCardMuted
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = TextStyle(color = theme.onCard, fontSize = 14.sp),
                                    cursorBrush = SolidColor(theme.accent),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear",
                                    tint = theme.onCardMuted,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable { searchQuery = "" }
                                )
                            }
                        }
                    }
                }

                // 6 Category Filter Chips: All, Quiz, Exam, Presentation, Assignment, Midterm, Final
                item(key = "filter_chips") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryFilterPill(
                            theme = theme,
                            label = "All",
                            dotColor = null,
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null }
                        )
                        DeadlineCategory.entries.forEach { cat ->
                            CategoryFilterPill(
                                theme = theme,
                                label = cat.label,
                                dotColor = categoryDotColor(cat),
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat }
                            )
                        }
                    }
                }

                // Exam Dates List Sections
                if (filtered.isEmpty()) {
                    item(key = "empty_state") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(theme.cardCornerDp.dp),
                            color = theme.surface,
                            border = BorderStroke(1.dp, theme.border)
                        ) {
                            Column(
                                modifier = Modifier.padding(26.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (selectedTab == "completed") "No completed exam dates yet" else "No matching exam dates",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = theme.onCard
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Tap + Add Exam Date to log a quiz, exam, midterm, final, assignment, or presentation.",
                                    fontSize = 12.sp,
                                    color = theme.onCardMuted
                                )
                            }
                        }
                    }
                } else if (selectedTab == "completed") {
                    item(key = "hdr_completed") {
                        SectionHeaderRow(theme = theme, title = "COMPLETED", count = filtered.size)
                    }
                    items(filtered, key = { it.id }) { item ->
                        DeadlineCard(
                            theme = theme,
                            deadline = item,
                            nowMillis = nowMillis,
                            onToggle = { onToggleCompleted(item.id) },
                            onEdit = {
                                editingDeadline = item
                                showAddEditSheet = true
                            },
                            onDelete = { deletingDeadline = item }
                        )
                    }
                } else {
                    if (overdue.isNotEmpty()) {
                        item(key = "hdr_overdue") {
                            SectionHeaderRow(theme = theme, title = "OVERDUE", count = overdue.size)
                        }
                        items(overdue, key = { it.id }) { item ->
                            DeadlineCard(
                                theme = theme,
                                deadline = item,
                                nowMillis = nowMillis,
                                onToggle = { onToggleCompleted(item.id) },
                                onEdit = {
                                    editingDeadline = item
                                    showAddEditSheet = true
                                },
                                onDelete = { deletingDeadline = item }
                            )
                        }
                    }
                    if (within48.isNotEmpty()) {
                        item(key = "hdr_48h") {
                            SectionHeaderRow(theme = theme, title = "DUE WITHIN 48 HOURS", count = within48.size)
                        }
                        items(within48, key = { it.id }) { item ->
                            DeadlineCard(
                                theme = theme,
                                deadline = item,
                                nowMillis = nowMillis,
                                onToggle = { onToggleCompleted(item.id) },
                                onEdit = {
                                    editingDeadline = item
                                    showAddEditSheet = true
                                },
                                onDelete = { deletingDeadline = item }
                            )
                        }
                    }
                    if (upcoming.isNotEmpty()) {
                        item(key = "hdr_upcoming") {
                            SectionHeaderRow(theme = theme, title = "UPCOMING SCHEDULE", count = upcoming.size)
                        }
                        items(upcoming, key = { it.id }) { item ->
                            DeadlineCard(
                                theme = theme,
                                deadline = item,
                                nowMillis = nowMillis,
                                onToggle = { onToggleCompleted(item.id) },
                                onEdit = {
                                    editingDeadline = item
                                    showAddEditSheet = true
                                },
                                onDelete = { deletingDeadline = item }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showThemeSheet) {
        ThemePickerSheet(
            currentTheme = theme,
            onSelectTheme = { style ->
                onSelectTheme(style)
                scope.launch { snackbarHostState.showSnackbar("Theme updated: ${style.displayName}") }
            },
            onDismiss = { showThemeSheet = false }
        )
    }

    if (showUrgentSheet) {
        UrgentNotificationsSheet(
            currentTheme = theme,
            urgentDeadlines = urgentAll,
            notificationsEnabled = notificationsEnabled,
            exactAlarmsEnabled = exactAlarmsEnabled,
            currentVersion = currentVersion,
            onTestNotification = {
                onTestNotification()
                scope.launch { snackbarHostState.showSnackbar("Test notification triggered!") }
            },
            onRequestPermissions = onRequestPermissions,
            onCheckForUpdate = {
                showUrgentSheet = false
                onCheckForUpdate()
            },
            onDismiss = { showUrgentSheet = false }
        )
    }

    if (showAccountDialog) {
        AlertDialog(
            onDismissRequest = { showAccountDialog = false },
            title = { Text("Signed-in Gmail Account", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        text = user.displayName.ifBlank { user.email.substringBefore("@") },
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = user.email, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Your exam dates and reminders are saved separately for this Gmail account.",
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                showAccountDialog = false
                                showAdminSheet = true
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF3D5444)
                    ) {
                        Text(
                            text = "Admin Access (View Logged-in Users)",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showAccountDialog = false
                    onSignOut()
                }) {
                    Text("Switch / Sign Out", color = Color(0xFFF43F5E), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAccountDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    if (showAdminSheet) {
        AdminPanelSheet(
            currentTheme = theme,
            localProfiles = savedProfiles,
            activeEmail = user.email,
            onDismiss = { showAdminSheet = false }
        )
    }

    if (showAddEditSheet) {
        AddEditDeadlineSheet(
            currentTheme = theme,
            existing = editingDeadline,
            onSave = { saved ->
                onUpsertDeadline(saved)
                showAddEditSheet = false
                editingDeadline = null
                scope.launch { snackbarHostState.showSnackbar("Exam date saved & alarm scheduled!") }
            },
            onDismiss = {
                showAddEditSheet = false
                editingDeadline = null
            }
        )
    }

    deletingDeadline?.let { item ->
        AlertDialog(
            onDismissRequest = { deletingDeadline = null },
            title = { Text("Delete Exam Date?") },
            text = { Text("Delete '${item.title}' and cancel its scheduled reminder?") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteDeadline(item.id)
                    deletingDeadline = null
                    scope.launch { snackbarHostState.showSnackbar("Exam date deleted") }
                }) {
                    Text("Delete", color = Color(0xFFF43F5E), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingDeadline = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun TopBarHeader(
    theme: AppThemeStyle,
    user: UserProfile,
    urgentCount: Int,
    onOpenAccount: () -> Unit,
    onOpenThemePicker: () -> Unit,
    onOpenUrgentSheet: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = if (theme.showDaisies) 18.dp else 0.dp,
                top = 4.dp,
                bottom = 4.dp
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f).padding(end = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color(0xFF3D5444)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                    contentDescription = "Remindr logo",
                    modifier = Modifier.size(46.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(
                    text = "Remindr",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = theme.onBackground
                )
                Text(
                    text = user.email,
                    fontSize = 11.sp,
                    color = theme.onBackgroundMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            val iconBg = if (theme == AppThemeStyle.TAUPE_AMOLED) Color(0x38AA997F) else theme.surface
            val iconTint = if (theme == AppThemeStyle.TAUPE_AMOLED) Color(0xFFF5EFE6) else theme.onBackground

            // Account Avatar Button
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(theme.accent)
                    .clickable(onClick = onOpenAccount),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = user.initial,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = theme.onAccent
                )
            }

            // Top Bar Palette Icon (Custom Background Theme Picker)
            Surface(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenThemePicker),
                shape = RoundedCornerShape(12.dp),
                color = iconBg,
                border = BorderStroke(1.dp, theme.border)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(18.dp)) {
                        drawCircle(
                            color = iconTint,
                            radius = size.minDimension * 0.44f,
                            style = Stroke(width = 1.8.dp.toPx())
                        )
                        drawCircle(color = Color(0xFFF43F5E), radius = 2.2.dp.toPx(), center = Offset(size.width * 0.35f, size.height * 0.38f))
                        drawCircle(color = Color(0xFF2DD4BF), radius = 2.2.dp.toPx(), center = Offset(size.width * 0.65f, size.height * 0.38f))
                        drawCircle(color = Color(0xFFF59E0B), radius = 2.2.dp.toPx(), center = Offset(size.width * 0.50f, size.height * 0.66f))
                    }
                }
            }

            // Urgent Bell Icon with Badge
            Box {
                Surface(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenUrgentSheet),
                    shape = RoundedCornerShape(12.dp),
                    color = iconBg,
                    border = BorderStroke(1.dp, theme.border)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Urgent Reminders",
                            tint = iconTint,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                if (urgentCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 5.dp, y = (-5).dp)
                            .defaultMinSize(minWidth = 20.dp, minHeight = 20.dp)
                            .clip(CircleShape)
                            .background(theme.pillBg)
                            .border(1.5.dp, theme.background, CircleShape)
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (urgentCount > 99) "99+" else urgentCount.toString(),
                            style = TextStyle(
                                fontSize = 10.sp,
                                lineHeight = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = theme.pillText,
                                textAlign = TextAlign.Center,
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(
    theme: AppThemeStyle,
    label: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(theme.cardCornerDp.dp),
        color = theme.surface,
        border = BorderStroke(1.dp, theme.border)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = theme.onCardMuted
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = theme.onCard
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = theme.onCardMuted
            )
        }
    }
}

@Composable
private fun CategoryFilterPill(
    theme: AppThemeStyle,
    label: String,
    dotColor: Color?,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(999.dp),
        color = if (selected) theme.accent else theme.surface,
        border = if (selected) null else BorderStroke(1.dp, theme.border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) theme.onAccent else theme.onCard
            )
        }
    }
}

@Composable
private fun SectionHeaderRow(
    theme: AppThemeStyle,
    title: String,
    count: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.7.sp,
            color = theme.onBackgroundMuted
        )
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = theme.surfaceStrong
        ) {
            Text(
                text = count.toString(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = theme.onCard,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun DeadlineCard(
    theme: AppThemeStyle,
    deadline: Deadline,
    nowMillis: Long,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val (countdownText, isUrgent) = formatCountdown(deadline.dueAtMillis, nowMillis)
    val dotColor = categoryDotColor(deadline.category)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = if (theme.floatingLeftEditBadge) 12.dp else 0.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(theme.cardCornerDp.dp),
            color = theme.surface,
            border = BorderStroke(1.dp, theme.border)
        ) {
            Column(
                modifier = Modifier.padding(
                    start = 15.dp,
                    end = 15.dp,
                    top = if (theme.floatingLeftEditBadge) 20.dp else 14.dp,
                    bottom = 13.dp
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    // Completion circle
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(if (deadline.completed) theme.accent else Color.Transparent)
                            .border(
                                width = 2.dp,
                                color = if (deadline.completed) theme.accent else theme.onCardMuted,
                                shape = CircleShape
                            )
                            .clickable(onClick = onToggle),
                        contentAlignment = Alignment.Center
                    ) {
                        if (deadline.completed) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Done",
                                tint = theme.onAccent,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = deadline.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = theme.onCard.copy(alpha = if (deadline.completed) 0.58f else 1f),
                            textDecoration = if (deadline.completed) TextDecoration.LineThrough else TextDecoration.None,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (deadline.course.isNotBlank()) {
                            Text(
                                text = deadline.course,
                                fontSize = 12.sp,
                                color = theme.onCardMuted
                            )
                        }
                    }

                    // Cleanly separated Edit & Delete circular buttons (zero overlap!)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!theme.floatingLeftEditBadge) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(theme.editBadgeBg)
                                    .border(1.dp, theme.border, CircleShape)
                                    .clickable(onClick = onEdit),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit",
                                    tint = theme.editBadgeColor,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(theme.editBadgeBg)
                                .border(1.dp, theme.border, CircleShape)
                                .clickable(onClick = onDelete),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = theme.editBadgeColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                if (deadline.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = deadline.notes,
                        fontSize = 12.sp,
                        color = theme.onCardMuted,
                        modifier = Modifier.padding(start = 32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(theme.border)
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = theme.surfaceStrong
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                )
                                Text(
                                    text = deadline.category.label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = theme.onCard
                                )
                            }
                        }

                        Text(
                            text = formatDueDate(deadline.dueAtMillis),
                            fontSize = 11.5.sp,
                            color = theme.onCard
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (!deadline.completed && isUrgent) theme.pillBg else theme.surfaceStrong
                    ) {
                        Text(
                            text = if (deadline.completed) "Done" else countdownText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (!deadline.completed && isUrgent) theme.pillText else theme.onCard,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                if (!deadline.completed) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Reminder: ${formatOffset(deadline.reminderOffsetMinutes)}",
                        fontSize = 11.sp,
                        color = theme.onCardMuted
                    )
                }
            }
        }

        // Circular #D9C5A9 floating pencil edit badge on card top-left (Taupe Card AMOLED theme)
        if (theme.floatingLeftEditBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = 16.dp, y = (-14).dp)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(theme.editBadgeBg)
                    .border(2.dp, Color.White, CircleShape)
                    .clickable(onClick = onEdit),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit exam date",
                    tint = theme.editBadgeColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

private fun categoryDotColor(category: DeadlineCategory): Color = when (category) {
    DeadlineCategory.QUIZ -> DotQuiz
    DeadlineCategory.EXAM -> DotExam
    DeadlineCategory.PRESENTATION -> DotPresentation
    DeadlineCategory.ASSIGNMENT -> DotAssignment
    DeadlineCategory.MIDTERM -> DotMidterm
    DeadlineCategory.FINAL -> DotFinal
}

fun formatCountdown(dueAtMillis: Long, nowMillis: Long = System.currentTimeMillis()): Pair<String, Boolean> {
    val diff = dueAtMillis - nowMillis
    if (diff <= 0L) {
        val mins = maxOf(1L, -diff / 60_000L)
        if (mins < 60L) return "Overdue ${mins}m" to true
        val hrs = mins / 60L
        if (hrs < 24L) return "Overdue ${hrs}h" to true
        return "Overdue ${hrs / 24L}d" to true
    }
    val mins = diff / 60_000L
    if (mins < 60L) return "${mins}m left" to true
    val hrs = mins / 60L
    if (hrs < 48L) return "${hrs}h ${mins % 60L}m left" to true
    val days = hrs / 24L
    return "${days}d ${hrs % 24L}h left" to false
}

fun formatDueDate(ts: Long): String =
    SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(ts))

fun formatOffset(min: Int): String = when {
    min <= 0 -> "At exact time"
    min < 60 -> "${min}m before"
    min < 1440 -> "${min / 60}h before"
    else -> "1 day before"
}
