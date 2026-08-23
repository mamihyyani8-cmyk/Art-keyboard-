package com.example.data

data class KaomojiGroup(
    val id: String,
    val name: String,
    val icon: String,
    val items: List<String>
)

data class TextDecorator(
    val name: String,
    val content: String,
    val category: String
)

object KaomojiData {
    val groups: List<KaomojiGroup> = listOf(
        KaomojiGroup(
            id = "cute_happy",
            name = "Happy & Cute",
            icon = "(◕‿◕)",
            items = listOf(
                "(◕‿◕)", "(づ｡◕‿‿◕｡)づ", "(ﾉ◕ヮ◕)ﾉ*:･ﾟ✧", "ʕ•ᴥ•ʔ",
                "(◠‿◠✿)", "╰(▔∀▔)╯", "(✿◠‿◠)", "(★ω★)",
                "٩(◕‿◕｡)۶", "(o´∀`o)", "(´｡• ᵕ •｡`)", "(⌒▽⌒)☆",
                "(✯◡✯)", "(´ ∀ ` *)", "(人◕‿◕)", "(*¯︶¯*)",
                "(≧◡≦)", "(o˘◡˘o)", "(っ˘ω˘ς )", "(☆ω☆)"
            )
        ),
        KaomojiGroup(
            id = "love_hugs",
            name = "Love & Hugs",
            icon = "(づ￣ ³￣)づ",
            items = listOf(
                "(づ￣ ³￣)づ", "(♡˙︶˙♡)", "(⁄ ⁄•⁄ω⁄•⁄ ⁄)", "(っ˘з(˘⌣˘ )",
                "(♥ω♥*)", "( ˘ ³˘)♥", "(๑♡⌓♡๑)", "(｡・//ε//・｡)",
                "(´｡• ω •｡`) ♡", "( ˘⌣˘)♡(˘⌣˘ )", "♡ (˘▽˘>ԅ( ˘⌣˘)", "(*♡∀♡)",
                "(ღ˘⌣˘ღ)", "(灬º‿º灬)♡", "꒰ ˘ ³˘꒱ ~♡", "(*˘︶˘*).｡.:*♡"
            )
        ),
        KaomojiGroup(
            id = "shrug_cool",
            name = "Shrug & Cool",
            icon = "¯\\_(ツ)_/¯",
            items = listOf(
                "¯\\_(ツ)_/¯", "ᕕ( ᐛ )ᕗ", "(⌐■_■)", "(•_•) ( •_•)>⌐■-■ (⌐■_■)",
                "(ง'̀-'́)ง", "¯\\(°_o)/¯", "┐(︶▽︶)┌", "╮(￣ω￣;)╭",
                "╮(︶︿︶)╭", "┐(￣ヘ￣)┌", "(¬_¬ )", "(¬‿¬ )",
                "( ͡° ͜ʖ ͡°)", "¯\\_(⊙_ʖ⊙)_/¯", "( ▀ ͜͞ʖ▀)", "( ‾́ ◡ ‾́ )"
            )
        ),
        KaomojiGroup(
            id = "animals",
            name = "Animals & Cats",
            icon = "(=^･ω･^=)",
            items = listOf(
                "(=^･ω･^=)", "(=^･ｪ･^=)", "/ᐠ｡ꞈ｡ᐟ\\", "ʕノ)ᴥ(ヾʔ",
                "(・(ｪ)・)", "ฅ^•ﻌ•^ฅ", "₍ᐢ. ̫.ᐢ₎", "( ⓛ ω ⓛ *)",
                "ʕ ˵• ₒ •˵ ʔ", "(^・ω・^ )", "(=`ω´=)", "U ´ᴥ` U",
                "(=①ω①=)", "ʕಠᴥಠʔ", "ᏊˊꈊˋᏊ", "(=^-ω-^=)"
            )
        ),
        KaomojiGroup(
            id = "rage_flip",
            name = "Rage & Table Flip",
            icon = "(╯°□°)╯︵ ┻━┻",
            items = listOf(
                "(╯°□°)╯︵ ┻━┻", "(ノಠ益ಠ)ノ彡┻━┻", "┬─┬ノ( º _ ºノ)",
                "(ง •̀_•́)ง", "ಠ_ಠ", "(ノ#-_-)ノ", "凸(¬‿¬)",
                "(╬ Ò﹏Ó)", "(ノ°益°)ノ", "(╯ರ ~ ರ)╯︵ ┻━┻",
                "┻━┻ ︵ ヽ(`Д´)ﾉ ︵ ┻━┻", "(┛◉Д◉)┛彡┻━┻",
                "(ノಥ,_｣ಥ)ノ彡┻━┻", "( `ε´ )", "(▼皿▼#)"
            )
        ),
        KaomojiGroup(
            id = "sad_cry",
            name = "Sad & Crying",
            icon = "(╥﹏╥)",
            items = listOf(
                "(╥﹏╥)", "(ノ_<。)", "(T_T)", "(つД｀)",
                "｡ﾟ(ﾟ´Д｀ﾟ)ﾟ｡", "(´；ω；`)", "(;´༎ຶД༎ຶ`)", "(个_个)",
                "(╯_╰)", "(｡•́︿•̀｡)", "(◞ ‸ ◟)", "(っ- ‸ – ς)",
                "ಥ_ಥ", "( ╥ω╥ )", "(｡T ω T｡)", "( p_q)"
            )
        )
    )

    val decorators: List<TextDecorator> = listOf(
        TextDecorator(
            name = "Star Divider",
            content = "─── ⋆⋅☆⋅⋆ ───",
            category = "Dividers"
        ),
        TextDecorator(
            name = "Sparkle Line",
            content = "✧･ﾟ: *✧･ﾟ:* *:･ﾟ✧*:･ﾟ✧",
            category = "Dividers"
        ),
        TextDecorator(
            name = "Floral Line",
            content = "❀•°•═════ஓ๑♡๑ஓ═════•°•❀",
            category = "Borders"
        ),
        TextDecorator(
            name = "Heart Box",
            content = "╔══ஓ๑♡๑ஓ══╗\n  Your Text Here\n╚══ஓ๑♡๑ஓ══╝",
            category = "Borders"
        ),
        TextDecorator(
            name = "Vintage Ribbon",
            content = "୨⎯ \"Your Quote\" ⎯୧",
            category = "Headers"
        ),
        TextDecorator(
            name = "Cyberpunk Wing",
            content = "꧁༒☬ 𝕮𝖍𝖆𝖒𝖕𝖎𝖔𝖓 ☬༒꧂",
            category = "Headers"
        ),
        TextDecorator(
            name = "Double Line Star",
            content = "━━━✦❘༻༺❘✦━━━",
            category = "Dividers"
        ),
        TextDecorator(
            name = "Japanese Aesthetic",
            content = "「 ✦ 𝓦𝓮𝓵𝓬𝓸𝓶𝓮 ✦ 」",
            category = "Headers"
        )
    )
}
