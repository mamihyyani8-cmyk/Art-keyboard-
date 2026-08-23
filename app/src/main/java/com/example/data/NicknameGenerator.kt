package com.example.data

data class NicknameStyle(
    val name: String,
    val prefix: String,
    val suffix: String,
    val fontId: String = "fraktur_bold",
    val category: String = "Gaming"
)

object NicknameGenerator {

    val styles: List<NicknameStyle> = listOf(
        // Gaming / Pro Styles
        NicknameStyle("Devil Slayer", "꧁༒☬", "☬༒꧂", "fraktur_bold", "Gaming"),
        NicknameStyle("Thunder God", "⚡『", "』⚡", "sans_bold", "Gaming"),
        NicknameStyle("Shadow Ghost", "亗 ꜱʜᴀᴅᴏᴡ | ", " 亗", "small_caps", "Gaming"),
        NicknameStyle("Sniper Headshot", "︻╦̵̵͇̿̿̿̿══╤─ ", " 🎯", "normal", "Gaming"),
        NicknameStyle("Dual Swords", "⚔️ ༺", "༻ ⚔️", "serif_bold_italic", "Gaming"),
        NicknameStyle("Cyber Warrior", "【﻿", "】", "wide", "Gaming"),
        NicknameStyle("Valkyrie Wings", "ʚĭɞ ", " ʚĭɞ", "script_bold", "Aesthetic"),
        NicknameStyle("Royal Crown", "♛ 𝕶𝖎𝖓𝖌 ", " ♛", "fraktur_bold", "Royal"),
        NicknameStyle("Queen Empress", "👑 𝓠𝓾𝓮𝓮𝓷 ", " 👑", "script_bold", "Royal"),
        NicknameStyle("Angel Sparkle", "✧･ﾟ: *", "*:･ﾟ✧", "italic", "Aesthetic"),
        NicknameStyle("Cherry Blossom", "🌸 ✿ ", " ✿ 🌸", "double_struck", "Cute"),
        NicknameStyle("Cute Teddy", "ʕ•ᴥ•ʔ ", " ʕ•ᴥ•ʔ", "bubble", "Cute"),
        NicknameStyle("Broken Soul", "💔「", "」💔", "sans_bold", "Aesthetic"),
        NicknameStyle("Fire Demon", "🔥 亗 ", " 亗 🔥", "fraktur_bold", "Gaming"),
        NicknameStyle("Toxic Venom", "☠️ ☣️ ", " ☣️ ☠️", "fraktur_bold", "Gaming"),
        NicknameStyle("Star Boy / Girl", "★彡 ", " 彡★", "sans_bold", "Popular"),
        NicknameStyle("Diamond VIP", "💎 ⟨ ", " ⟩ 💎", "double_struck", "Popular"),
        NicknameStyle("Glitch Phantom", "░▒▓█ ", " █▓▒░", "normal", "Gaming")
    )

    val ornaments: List<String> = listOf(
        "꧁༒", "༒꧂", "★彡", "彡★", "⚡", "亗", "☬", "༺", "༻",
        "♛", "👑", "⚔️", "🛡️", "🌸", "🦋", "✨", "💎", "🔥",
        "☠️", "🎯", "ʚĭɞ", "『", "』", "【", "】", "✦", "✧",
        "᚛", "᚜", "✿", "★", "✪", "✞", "†", "乂", "ツ"
    )

    fun generateVariations(input: String): List<String> {
        val cleanInput = if (input.isBlank()) "Facemoji" else input.trim()
        val results = mutableListOf<String>()

        for (style in styles) {
            val font = UnicodeFontData.getFontById(style.fontId)
            val fontTransformed = font.transform(cleanInput)
            results.add("${style.prefix}$fontTransformed${style.suffix}")
        }

        // Add extra dynamic stylized combinations
        val gothic = UnicodeFontData.getFontById("fraktur_bold").transform(cleanInput)
        val smallCaps = UnicodeFontData.getFontById("small_caps").transform(cleanInput)
        val script = UnicodeFontData.getFontById("script_bold").transform(cleanInput)
        val doubleStruck = UnicodeFontData.getFontById("double_struck").transform(cleanInput)
        val bubble = UnicodeFontData.getFontById("bubble").transform(cleanInput)

        results.add("꧁༺$gothic༻꧂")
        results.add("★ $smallCaps ★")
        results.add("亗『$gothic』亗")
        results.add("🌸 𝒩𝒶𝓂𝑒: $script 🌸")
        results.add("⚡ $doubleStruck ⚡")
        results.add("🎮 $bubble 🎮")
        results.add("⚔️_ $gothic _⚔️")
        results.add("『₮ØӾƗ€』$cleanInput")
        results.add("°°° $smallCaps °°°")

        return results.distinct()
    }
}
