package com.remindr.app.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

val Context.remindrDataStore: DataStore<Preferences> by preferencesDataStore(name = "remindr_prefs")

@Serializable
data class CustomThemeConfig(
    val enabled: Boolean = false,
    val backgroundHex: Long = 0xFF111512L,
    val surfaceHex: Long = 0xFF1E2420L,
    val accentHex: Long = 0xFFA9BA8EL,
    val textHex: Long = 0xFFF2F4F0L,
    val cornerDp: Int = 18
)

data class AppTheme(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val isLight: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceStrong: Color,
    val border: Color,
    val onBackground: Color,
    val onBackgroundMuted: Color,
    val onCard: Color,
    val onCardMuted: Color,
    val accent: Color,
    val onAccent: Color,
    val pillBg: Color,
    val pillText: Color,
    val editBadgeBg: Color,
    val editBadgeColor: Color,
    val grainAlpha: Float,
    val topoAlpha: Float,
    val showDaisies: Boolean = false,
    val floatingLeftEditBadge: Boolean = false,
    val cardCornerDp: Int = 18
)

fun CustomThemeConfig.toAppTheme(): AppTheme {
    val bg = Color(backgroundHex)
    val surf = Color(surfaceHex)
    val acc = Color(accentHex)
    val txt = Color(textHex)
    val bgLight = bg.luminance() > 0.5f
    val accLight = acc.luminance() > 0.52f
    val onAcc = if (accLight) Color(0xFF141B12) else Color(0xFFFFFFFF)
    val borderCol = if (bgLight) Color(0x26000000) else Color(0x29FFFFFF)
    return AppTheme(
        id = "custom-theme",
        displayName = "Custom Theme",
        subtitle = "Personal Style",
        isLight = bgLight,
        background = bg,
        surface = surf.copy(alpha = 0.88f),
        surfaceStrong = surf,
        border = borderCol,
        onBackground = txt,
        onBackgroundMuted = txt.copy(alpha = 0.72f),
        onCard = txt,
        onCardMuted = txt.copy(alpha = 0.72f),
        accent = acc,
        onAccent = onAcc,
        pillBg = Color(0xFF7A1E1F),
        pillText = Color(0xFFFFFFFF),
        editBadgeBg = acc.copy(alpha = 0.22f),
        editBadgeColor = txt,
        grainAlpha = 0f,
        topoAlpha = 0.08f,
        showDaisies = false,
        floatingLeftEditBadge = false,
        cardCornerDp = cornerDp.coerceIn(10, 26)
    )
}

enum class AppThemeStyle(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val isLight: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceStrong: Color,
    val border: Color,
    val onBackground: Color,
    val onBackgroundMuted: Color,
    val onCard: Color,
    val onCardMuted: Color,
    val accent: Color,
    val onAccent: Color,
    val pillBg: Color,
    val pillText: Color,
    val editBadgeBg: Color,
    val editBadgeColor: Color,
    val grainAlpha: Float,
    val topoAlpha: Float,
    val showDaisies: Boolean = false,
    val floatingLeftEditBadge: Boolean = false,
    val cardCornerDp: Int = 18
) {
    MIDNIGHT_TEAL(
        id = "midnight-teal",
        displayName = "Midnight Teal",
        subtitle = "Smooth Dark",
        isLight = false,
        background = Color(0xFF01232C),
        surface = Color(0x14FFFFFF),
        surfaceStrong = Color(0x21FFFFFF),
        border = Color(0x24FFFFFF),
        onBackground = Color(0xFFF1F8F8),
        onBackgroundMuted = Color(0xADF1F8F8),
        onCard = Color(0xFFF1F8F8),
        onCardMuted = Color(0xADF1F8F8),
        accent = Color(0xFF2DD4BF),
        onAccent = Color(0xFF022026),
        pillBg = Color(0xFF7A1E1F),
        pillText = Color(0xFFFFFFFF),
        editBadgeBg = Color(0x24FFFFFF),
        editBadgeColor = Color(0xFFF1F8F8),
        grainAlpha = 0f,
        topoAlpha = 0.09f
    ),
    OCEAN_GRAIN(
        id = "ocean-grain",
        displayName = "Ocean Grain",
        subtitle = "Textured Teal",
        isLight = false,
        background = Color(0xFF095A5B),
        surface = Color(0x57021C1E),
        surfaceStrong = Color(0x7A021C1E),
        border = Color(0x2EFFFFFF),
        onBackground = Color(0xFFF4FAFA),
        onBackgroundMuted = Color(0xC2F4FAFA),
        onCard = Color(0xFFF4FAFA),
        onCardMuted = Color(0xC2F4FAFA),
        accent = Color(0xFFA7F3D0),
        onAccent = Color(0xFF063536),
        pillBg = Color(0xFF7A1E1F),
        pillText = Color(0xFFFFFFFF),
        editBadgeBg = Color(0x29FFFFFF),
        editBadgeColor = Color(0xFFF4FAFA),
        grainAlpha = 0.14f,
        topoAlpha = 0.05f
    ),
    SAGE_OLIVE(
        id = "sage-olive",
        displayName = "Sage Olive",
        subtitle = "Calm Green",
        isLight = false,
        background = Color(0xFF6E866A),
        surface = Color(0x2EFFFFFF),
        surfaceStrong = Color(0x47FFFFFF),
        border = Color(0x47FFFFFF),
        onBackground = Color(0xFFFAFDF9),
        onBackgroundMuted = Color(0xD1FAFDF9),
        onCard = Color(0xFFFAFDF9),
        onCardMuted = Color(0xD1FAFDF9),
        accent = Color(0xFF1B3022),
        onAccent = Color(0xFFF7FBF6),
        pillBg = Color(0xFF7A1E1F),
        pillText = Color(0xFFFFFFFF),
        editBadgeBg = Color(0x33FFFFFF),
        editBadgeColor = Color(0xFFFAFDF9),
        grainAlpha = 0f,
        topoAlpha = 0.06f
    ),
    CHARCOAL_SLATE(
        id = "slate-grain",
        displayName = "Charcoal Slate",
        subtitle = "Textured Dark",
        isLight = false,
        background = Color(0xFF1E3037),
        surface = Color(0x14FFFFFF),
        surfaceStrong = Color(0x24FFFFFF),
        border = Color(0x26FFFFFF),
        onBackground = Color(0xFFF1F5F9),
        onBackgroundMuted = Color(0xB3F1F5F9),
        onCard = Color(0xFFF1F5F9),
        onCardMuted = Color(0xB3F1F5F9),
        accent = Color(0xFF7DD3FC),
        onAccent = Color(0xFF0E1F26),
        pillBg = Color(0xFF7A1E1F),
        pillText = Color(0xFFFFFFFF),
        editBadgeBg = Color(0x24FFFFFF),
        editBadgeColor = Color(0xFFF1F5F9),
        grainAlpha = 0.15f,
        topoAlpha = 0.04f
    ),
    DEEP_PINE(
        id = "deep-pine",
        displayName = "Deep Pine",
        subtitle = "Forest Teal",
        isLight = false,
        background = Color(0xFF022B2D),
        surface = Color(0x12FFFFFF),
        surfaceStrong = Color(0x1FFFFFFF),
        border = Color(0x21FFFFFF),
        onBackground = Color(0xFFECFDF5),
        onBackgroundMuted = Color(0xADECFDF5),
        onCard = Color(0xFFECFDF5),
        onCardMuted = Color(0xADECFDF5),
        accent = Color(0xFF34D399),
        onAccent = Color(0xFF022122),
        pillBg = Color(0xFF7A1E1F),
        pillText = Color(0xFFFFFFFF),
        editBadgeBg = Color(0x24FFFFFF),
        editBadgeColor = Color(0xFFECFDF5),
        grainAlpha = 0f,
        topoAlpha = 0.08f
    ),
    DUSTY_ROSE(
        id = "dusty-rose",
        displayName = "Dusty Rose",
        subtitle = "Aesthetic Mauve",
        isLight = false,
        background = Color(0xFFA54D63),
        surface = Color(0x3D1E080F),
        surfaceStrong = Color(0x5C1E080F),
        border = Color(0x38FFFFFF),
        onBackground = Color(0xFFFFF5F7),
        onBackgroundMuted = Color(0xCCFFF5F7),
        onCard = Color(0xFFFFF5F7),
        onCardMuted = Color(0xCCFFF5F7),
        accent = Color(0xFFFFE4E6),
        onAccent = Color(0xFF5B192B),
        pillBg = Color(0xFF5E1420),
        pillText = Color(0xFFFFFFFF),
        editBadgeBg = Color(0x2EFFFFFF),
        editBadgeColor = Color(0xFFFFF5F7),
        grainAlpha = 0.04f,
        topoAlpha = 0.05f
    ),
    DAISY_MEADOW(
        id = "daisy-meadow",
        displayName = "Daisy Meadow",
        subtitle = "Sage + Daisies",
        isLight = true,
        background = Color(0xFF8E9E79),
        surface = Color(0x38FFFFFF),
        surfaceStrong = Color(0x57FFFFFF),
        border = Color(0x5CFFFFFF),
        onBackground = Color(0xFF1B2717),
        onBackgroundMuted = Color(0xBD1B2717),
        onCard = Color(0xFF1B2717),
        onCardMuted = Color(0xBD1B2717),
        accent = Color(0xFF273D22),
        onAccent = Color(0xFFF9FCF7),
        pillBg = Color(0xFF7A1E1F),
        pillText = Color(0xFFFFFFFF),
        editBadgeBg = Color(0x8CFFFFFF),
        editBadgeColor = Color(0xFF1B2717),
        grainAlpha = 0.10f,
        topoAlpha = 0f,
        showDaisies = true
    ),
    TAUPE_AMOLED(
        id = "taupe-amoled",
        displayName = "Taupe Card AMOLED",
        subtitle = "AMOLED + Badge",
        isLight = false,
        background = Color(0xFF000000),
        surface = Color(0xFFAA997F),
        surfaceStrong = Color(0xFFB8A88F),
        border = Color(0x40FFFFFF),
        onBackground = Color(0xFFF5EFE6),
        onBackgroundMuted = Color(0xB8F5EFE6),
        onCard = Color(0xFF1D1811),
        onCardMuted = Color(0xC21D1811),
        accent = Color(0xFFD9C5A9),
        onAccent = Color(0xFF1D1811),
        pillBg = Color(0xFF7A1E1F),
        pillText = Color(0xFFFFFFFF),
        editBadgeBg = Color(0xFFD9C5A9),
        editBadgeColor = Color(0xFF1D1811),
        grainAlpha = 0f,
        topoAlpha = 0f,
        floatingLeftEditBadge = true,
        cardCornerDp = 22
    ),
    CRIMSON_LIGHT(
        id = "crimson-light",
        displayName = "Crimson Pill Light",
        subtitle = "Clean Light",
        isLight = true,
        background = Color(0xFFFFFFFF),
        surface = Color(0xFFF7F4F4),
        surfaceStrong = Color(0xFFEFE9E9),
        border = Color(0x297A1E1F),
        onBackground = Color(0xFF1F1515),
        onBackgroundMuted = Color(0xFF645353),
        onCard = Color(0xFF1F1515),
        onCardMuted = Color(0xFF645353),
        accent = Color(0xFF7A1E1F),
        onAccent = Color(0xFFFFFFFF),
        pillBg = Color(0xFF7A1E1F),
        pillText = Color(0xFFFFFFFF),
        editBadgeBg = Color(0x1A7A1E1F),
        editBadgeColor = Color(0xFF7A1E1F),
        grainAlpha = 0f,
        topoAlpha = 0.04f
    );

    fun toAppTheme(): AppTheme = AppTheme(
        id = id,
        displayName = displayName,
        subtitle = subtitle,
        isLight = isLight,
        background = background,
        surface = surface,
        surfaceStrong = surfaceStrong,
        border = border,
        onBackground = onBackground,
        onBackgroundMuted = onBackgroundMuted,
        onCard = onCard,
        onCardMuted = onCardMuted,
        accent = accent,
        onAccent = onAccent,
        pillBg = pillBg,
        pillText = pillText,
        editBadgeBg = editBadgeBg,
        editBadgeColor = editBadgeColor,
        grainAlpha = grainAlpha,
        topoAlpha = topoAlpha,
        showDaisies = showDaisies,
        floatingLeftEditBadge = floatingLeftEditBadge,
        cardCornerDp = cardCornerDp
    )

    companion object {
        fun fromId(id: String?): AppThemeStyle =
            entries.firstOrNull { it.id == id } ?: MIDNIGHT_TEAL
    }
}

class ThemePreferenceStore(private val context: Context) {
    private val themeKey = stringPreferencesKey("selected_theme_id")
    private val customThemeKey = stringPreferencesKey("custom_theme_json_v1")
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    val customThemeConfig: Flow<CustomThemeConfig> = context.remindrDataStore.data.map { prefs ->
        val raw = prefs[customThemeKey]
        if (raw.isNullOrBlank()) {
            CustomThemeConfig()
        } else {
            runCatching { json.decodeFromString<CustomThemeConfig>(raw) }
                .getOrElse { CustomThemeConfig() }
        }
    }

    val selectedTheme: Flow<AppTheme> = context.remindrDataStore.data.map { prefs ->
        val customRaw = prefs[customThemeKey]
        val custom = if (!customRaw.isNullOrBlank()) {
            runCatching { json.decodeFromString<CustomThemeConfig>(customRaw) }.getOrNull()
        } else null

        if (custom != null && custom.enabled) {
            custom.toAppTheme()
        } else {
            AppThemeStyle.fromId(prefs[themeKey]).toAppTheme()
        }
    }

    suspend fun saveTheme(style: AppThemeStyle) {
        context.remindrDataStore.edit { prefs ->
            prefs[themeKey] = style.id
            val customRaw = prefs[customThemeKey]
            if (!customRaw.isNullOrBlank()) {
                val existing = runCatching { json.decodeFromString<CustomThemeConfig>(customRaw) }.getOrNull()
                if (existing != null && existing.enabled) {
                    prefs[customThemeKey] = json.encodeToString(existing.copy(enabled = false))
                }
            }
        }
    }

    suspend fun saveCustomTheme(config: CustomThemeConfig) {
        context.remindrDataStore.edit { prefs ->
            prefs[customThemeKey] = json.encodeToString(config.copy(enabled = true))
        }
    }
}
