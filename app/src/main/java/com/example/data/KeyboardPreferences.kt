package com.example.data

import android.content.Context
import android.content.SharedPreferences

enum class KeyShape(val id: String, val displayName: String, val cornerRadiusDp: Int) {
    ROUNDED_RECT("rounded_rect", "Rounded Standard", 8),
    FULL_ROUND("full_round", "Smooth Oval", 16),
    PILL("pill", "Pill Shape", 24),
    SQUARE("square", "Crisp Modern", 4),
    NEON_GLOW("neon_glow", "Neon Outline", 10),
    SHADOW_3D("shadow_3d", "3D Elevated Key", 12)
}

enum class TapEffect(val id: String, val displayName: String, val icon: String) {
    NONE("none", "None", "🚫"),
    HEARTS("hearts", "Heart Burst", "💖"),
    STARS("stars", "Golden Stars", "⭐"),
    FIRE("fire", "Fire Sparks", "🔥"),
    SPARKLES("sparkles", "Magic Sparkles", "✨"),
    CYBER_BURST("cyber", "Cyber Pulse", "⚡"),
    CHERRY_BLOSSOM("sakura", "Cherry Petals", "🌸"),
    MUSIC_NOTES("music", "Music Notes", "🎵")
}

enum class SoundFxType(val id: String, val displayName: String, val icon: String) {
    DEFAULT_CLICK("default", "Standard Click", "🔊"),
    MECHANICAL("mechanical", "Mechanical Key", "⌨️"),
    WATER_DROP("water", "Water Drop", "💧"),
    RETRO_8BIT("retro", "8-Bit Arcade", "👾"),
    TYPEWRITER("typewriter", "Typewriter", "📜"),
    BUBBLE_POP("bubble", "Bubble Pop", "🫧"),
    PIANO("piano", "Melodic Piano", "🎹"),
    NONE("none", "Silent Mute", "🔇")
}

data class KeyboardTheme(
    val id: String,
    val displayName: String,
    val backgroundColor: Long,
    val keyBackgroundColor: Long,
    val keyAltBackgroundColor: Long,
    val keyTextColor: Long,
    val accentColor: Long,
    val keyShadowColor: Long,
    val isDark: Boolean,
    val gradientColors: List<Long>? = null
) {
    companion object {
        val ADI_ROY_GOLD = KeyboardTheme(
            id = "adi_roy_gold",
            displayName = "Adi Roy VIP Gold",
            backgroundColor = 0xFF0D0D11,
            keyBackgroundColor = 0xFF1C1A24,
            keyAltBackgroundColor = 0xFF2B2738,
            keyTextColor = 0xFFFFDF00,
            accentColor = 0xFFFFC107,
            keyShadowColor = 0xAA000000,
            isDark = true,
            gradientColors = listOf(0xFF1B1728, 0xFF0A0910)
        )
        val FACEMOJI_VIBRANT = KeyboardTheme(
            id = "facemoji_vibrant",
            displayName = "Facemoji Neon Yellow",
            backgroundColor = 0xFF181829,
            keyBackgroundColor = 0xFF282846,
            keyAltBackgroundColor = 0xFF3D3D6B,
            keyTextColor = 0xFFFFEB3B,
            accentColor = 0xFFFFD700,
            keyShadowColor = 0x88000000,
            isDark = true,
            gradientColors = listOf(0xFF1F1C38, 0xFF121024)
        )
        val CYBER_NEON = KeyboardTheme(
            id = "cyber_neon",
            displayName = "Cyberpunk 2077",
            backgroundColor = 0xFF0B0F19,
            keyBackgroundColor = 0xFF161E2E,
            keyAltBackgroundColor = 0xFF243048,
            keyTextColor = 0xFF38BDF8,
            accentColor = 0xFFF43F5E,
            keyShadowColor = 0x88000000,
            isDark = true,
            gradientColors = listOf(0xFF0F172A, 0xFF020617)
        )
        val RGB_GAMER = KeyboardTheme(
            id = "rgb_gamer",
            displayName = "RGB Stealth Gamer",
            backgroundColor = 0xFF090A0F,
            keyBackgroundColor = 0xFF151824,
            keyAltBackgroundColor = 0xFF23283B,
            keyTextColor = 0xFF00FFCC,
            accentColor = 0xFFFF0055,
            keyShadowColor = 0xAA000000,
            isDark = true,
            gradientColors = listOf(0xFF121526, 0xFF05060A)
        )
        val ANIME_SAKURA = KeyboardTheme(
            id = "anime_sakura",
            displayName = "Sakura Blossom Pink",
            backgroundColor = 0xFFFDF2F8,
            keyBackgroundColor = 0xFFFFFFFF,
            keyAltBackgroundColor = 0xFFFCE7F3,
            keyTextColor = 0xFFBE185D,
            accentColor = 0xFFEC4899,
            keyShadowColor = 0x22F472B6,
            isDark = false,
            gradientColors = listOf(0xFFFDF2F8, 0xFFFBCFE8)
        )
        val GALAXY_PURPLE = KeyboardTheme(
            id = "galaxy_purple",
            displayName = "Galaxy Nebula",
            backgroundColor = 0xFF0F0728,
            keyBackgroundColor = 0xFF231454,
            keyAltBackgroundColor = 0xFF392082,
            keyTextColor = 0xFFE9D5FF,
            accentColor = 0xFFA855F7,
            keyShadowColor = 0x99000000,
            isDark = true,
            gradientColors = listOf(0xFF1E1035, 0xFF0B041A)
        )
        val PASTEL_LAVENDER = KeyboardTheme(
            id = "pastel_lavender",
            displayName = "Pastel Dream",
            backgroundColor = 0xFFEDE9FE,
            keyBackgroundColor = 0xFFFFFFFF,
            keyAltBackgroundColor = 0xFFDDD6FE,
            keyTextColor = 0xFF5B21B6,
            accentColor = 0xFF8B5CF6,
            keyShadowColor = 0x228B5CF6,
            isDark = false
        )
        val IOS_LIGHT = KeyboardTheme(
            id = "ios_light",
            displayName = "Minimal Light",
            backgroundColor = 0xFFD1D5DB,
            keyBackgroundColor = 0xFFFFFFFF,
            keyAltBackgroundColor = 0xFFACB4BF,
            keyTextColor = 0xFF111827,
            accentColor = 0xFF007AFF,
            keyShadowColor = 0x33000000,
            isDark = false
        )
        val MIDNIGHT_OLED = KeyboardTheme(
            id = "midnight_oled",
            displayName = "Pure AMOLED Midnight",
            backgroundColor = 0xFF000000,
            keyBackgroundColor = 0xFF18181B,
            keyAltBackgroundColor = 0xFF27272A,
            keyTextColor = 0xFFFAFAFA,
            accentColor = 0xFF6366F1,
            keyShadowColor = 0x99000000,
            isDark = true
        )
        val SUNSET_CORAL = KeyboardTheme(
            id = "sunset_coral",
            displayName = "Sunset Mirage",
            backgroundColor = 0xFFFFF1F2,
            keyBackgroundColor = 0xFFFFFFFF,
            keyAltBackgroundColor = 0xFFFFE4E6,
            keyTextColor = 0xFFE11D48,
            accentColor = 0xFFF97316,
            keyShadowColor = 0x22FB7185,
            isDark = false
        )
        val MINT_EMERALD = KeyboardTheme(
            id = "mint_emerald",
            displayName = "Mint Green Glow",
            backgroundColor = 0xFF064E3B,
            keyBackgroundColor = 0xFF047857,
            keyAltBackgroundColor = 0xFF065F46,
            keyTextColor = 0xFFD1FAE5,
            accentColor = 0xFF10B981,
            keyShadowColor = 0x66000000,
            isDark = true
        )

        fun values(): List<KeyboardTheme> = listOf(
            ADI_ROY_GOLD,
            FACEMOJI_VIBRANT,
            CYBER_NEON,
            RGB_GAMER,
            ANIME_SAKURA,
            GALAXY_PURPLE,
            PASTEL_LAVENDER,
            IOS_LIGHT,
            MIDNIGHT_OLED,
            SUNSET_CORAL,
            MINT_EMERALD
        )
    }
}

class KeyboardPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("adi_roy_keyboard_settings", Context.MODE_PRIVATE)

    var themeId: String
        get() = prefs.getString("theme_id", KeyboardTheme.ADI_ROY_GOLD.id) ?: KeyboardTheme.ADI_ROY_GOLD.id
        set(value) = prefs.edit().putString("theme_id", value).apply()

    var keyShapeId: String
        get() = prefs.getString("key_shape_id", KeyShape.ROUNDED_RECT.id) ?: KeyShape.ROUNDED_RECT.id
        set(value) = prefs.edit().putString("key_shape_id", value).apply()

    var tapEffectId: String
        get() = prefs.getString("tap_effect_id", TapEffect.HEARTS.id) ?: TapEffect.HEARTS.id
        set(value) = prefs.edit().putString("tap_effect_id", value).apply()

    var soundFxId: String
        get() = prefs.getString("sound_fx_id", SoundFxType.DEFAULT_CLICK.id) ?: SoundFxType.DEFAULT_CLICK.id
        set(value) = prefs.edit().putString("sound_fx_id", value).apply()

    var activeFontId: String
        get() = prefs.getString("active_font_id", "normal") ?: "normal"
        set(value) = prefs.edit().putString("active_font_id", value).apply()

    var vibrationEnabled: Boolean
        get() = prefs.getBoolean("vibration_enabled", true)
        set(value) = prefs.edit().putBoolean("vibration_enabled", value).apply()

    var soundEnabled: Boolean
        get() = prefs.getBoolean("sound_enabled", true)
        set(value) = prefs.edit().putBoolean("sound_enabled", value).apply()

    var keyPopupEnabled: Boolean
        get() = prefs.getBoolean("key_popup_enabled", true)
        set(value) = prefs.edit().putBoolean("key_popup_enabled", value).apply()

    var numberRowEnabled: Boolean
        get() = prefs.getBoolean("number_row_enabled", true)
        set(value) = prefs.edit().putBoolean("number_row_enabled", value).apply()

    var autoCapitalize: Boolean
        get() = prefs.getBoolean("auto_capitalize", true)
        set(value) = prefs.edit().putBoolean("auto_capitalize", value).apply()

    var smartSuggestionsEnabled: Boolean
        get() = prefs.getBoolean("smart_suggestions_enabled", true)
        set(value) = prefs.edit().putBoolean("smart_suggestions_enabled", value).apply()

    var emojiSuggestionsEnabled: Boolean
        get() = prefs.getBoolean("emoji_suggestions_enabled", true)
        set(value) = prefs.edit().putBoolean("emoji_suggestions_enabled", value).apply()

    var translateSourceLang: String
        get() = prefs.getString("translate_source_lang", "en") ?: "en"
        set(value) = prefs.edit().putString("translate_source_lang", value).apply()

    var translateTargetLang: String
        get() = prefs.getString("translate_target_lang", "id") ?: "id"
        set(value) = prefs.edit().putString("translate_target_lang", value).apply()

    // DIY Custom Theme parameters
    var isDiyThemeActive: Boolean
        get() = prefs.getBoolean("is_diy_theme_active", false)
        set(value) = prefs.edit().putBoolean("is_diy_theme_active", value).apply()

    var diyBgColor: Long
        get() = prefs.getLong("diy_bg_color", 0xFF111118)
        set(value) = prefs.edit().putLong("diy_bg_color", value).apply()

    var diyKeyBgColor: Long
        get() = prefs.getLong("diy_key_bg_color", 0xFF222233)
        set(value) = prefs.edit().putLong("diy_key_bg_color", value).apply()

    var diyKeyTextColor: Long
        get() = prefs.getLong("diy_key_text_color", 0xFFFFDF00)
        set(value) = prefs.edit().putLong("diy_key_text_color", value).apply()

    var diyAccentColor: Long
        get() = prefs.getLong("diy_accent_color", 0xFFFFC107)
        set(value) = prefs.edit().putLong("diy_accent_color", value).apply()

    fun getTheme(): KeyboardTheme {
        if (isDiyThemeActive) {
            return KeyboardTheme(
                id = "custom_diy",
                displayName = "My DIY Theme",
                backgroundColor = diyBgColor,
                keyBackgroundColor = diyKeyBgColor,
                keyAltBackgroundColor = diyKeyBgColor,
                keyTextColor = diyKeyTextColor,
                accentColor = diyAccentColor,
                keyShadowColor = 0x88000000,
                isDark = true
            )
        }
        return KeyboardTheme.values().firstOrNull { it.id == themeId } ?: KeyboardTheme.ADI_ROY_GOLD
    }

    fun getKeyShape(): KeyShape {
        return KeyShape.values().firstOrNull { it.id == keyShapeId } ?: KeyShape.ROUNDED_RECT
    }

    fun getTapEffect(): TapEffect {
        return TapEffect.values().firstOrNull { it.id == tapEffectId } ?: TapEffect.HEARTS
    }

    fun getSoundFx(): SoundFxType {
        return SoundFxType.values().firstOrNull { it.id == soundFxId } ?: SoundFxType.DEFAULT_CLICK
    }
}
