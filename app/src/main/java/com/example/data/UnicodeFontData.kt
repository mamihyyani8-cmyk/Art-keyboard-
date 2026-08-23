package com.example.data

data class FontStyle(
    val id: String,
    val name: String,
    val sampleText: String,
    val category: String = "Popular",
    val transform: (String) -> String,
    val transformChar: (Char) -> String
)

object UnicodeFontData {

    private fun mapChars(text: String, upperMap: String, lowerMap: String, digitMap: String? = null): String {
        val upperArr = upperMap.codePoints().toArray()
        val lowerArr = lowerMap.codePoints().toArray()
        val digitArr = digitMap?.codePoints()?.toArray()

        val sb = StringBuilder()
        for (ch in text) {
            when {
                ch in 'A'..'Z' && upperArr.size == 26 -> {
                    val codePoint = upperArr[ch - 'A']
                    sb.append(String(Character.toChars(codePoint)))
                }
                ch in 'a'..'z' && lowerArr.size == 26 -> {
                    val codePoint = lowerArr[ch - 'a']
                    sb.append(String(Character.toChars(codePoint)))
                }
                digitArr != null && ch in '0'..'9' && digitArr.size == 10 -> {
                    val codePoint = digitArr[ch - '0']
                    sb.append(String(Character.toChars(codePoint)))
                }
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun mapSingleChar(ch: Char, upperMap: String, lowerMap: String, digitMap: String? = null): String {
        return mapChars(ch.toString(), upperMap, lowerMap, digitMap)
    }

    // Mathematical Alphanumeric Symbols & Enclosed Characters
    private const val FRAKTUR_BOLD_UPPER = "𝕬𝕭𝕮𝕯𝕰𝕱𝕲𝕳𝕴𝕵𝕶𝕷𝕸𝕹𝕺𝕻𝕼𝕽𝕾𝕿𝖀𝖁𝖂𝖃𝖄𝖅"
    private const val FRAKTUR_BOLD_LOWER = "𝖆𝖇𝖈𝖉𝖊𝖋𝖌𝖍𝖎𝖏𝖐𝖑𝖒𝖓𝖔𝖕𝖖𝖗𝖘𝖙𝖚𝖛𝖜𝖝𝖞𝖟"

    private const val SCRIPT_BOLD_UPPER = "𝓐𝓑𝓒𝓓𝓔𝓕𝓖𝓗𝓘𝓙𝓚𝓛𝓜𝓝𝓞𝓟𝓠𝓡𝓢𝓣𝓤𝓥𝓦𝓧𝓨𝓩"
    private const val SCRIPT_BOLD_LOWER = "𝓪𝓫𝓬𝓭𝓮𝓯𝓰𝓱𝓲𝓳𝓴𝓵𝓶𝓷𝓸𝓹𝓺𝓻𝓼𝓽𝓾𝓿𝔀𝔁𝔂𝔃"

    private const val SCRIPT_LIGHT_UPPER = "𝒜𝐵𝒞𝒟𝐸𝐹𝒢𝐻𝐼𝒥𝒦𝐿𝑀𝒩𝒪𝒫𝒬𝑅𝒮𝒯𝒰𝒱𝒲𝒳𝒴𝒵"
    private const val SCRIPT_LIGHT_LOWER = "𝒶𝒷𝒸𝒹𝑒𝒻𝑔𝒽𝒾𝒿𝓀𝓁𝓂𝓃𝑜𝓅𝓆𝓇𝓈𝓉𝓊𝓋𝓌𝓍𝓎𝓏"

    private const val DOUBLE_STRUCK_UPPER = "𝔸𝔹ℂ𝔻𝔼𝔽𝔾ℍ𝕀𝕁𝕂𝕃𝕄ℕ𝕆ℙℚℝ𝕊𝕋𝕌𝕍𝕎𝕏𝕐ℤ"
    private const val DOUBLE_STRUCK_LOWER = "𝕒𝕓𝕔𝕕𝕖𝕗𝕘𝕙𝕚𝕛𝕜𝕝𝕞𝕟𝕠𝕡𝕢𝕣𝕤𝕥𝕦𝕧𝕨𝕩𝕪𝕫"
    private const val DOUBLE_STRUCK_DIGITS = "𝟘𝟙𝟚𝟛𝟜𝟝𝟞𝟟𝟠𝟡"

    private const val MONOSPACE_UPPER = "𝙰𝙱𝙲𝙳𝙴𝙵𝙶𝙷𝙸𝙹𝙺𝙻𝙼𝙽𝙾𝙿𝚀𝚁𝚂𝚃𝚄𝚅𝚆𝚇𝚈𝚉"
    private const val MONOSPACE_LOWER = "𝚊𝚋𝚌𝚍𝚎𝚏𝚐𝚑𝚒𝚓𝚔𝚕𝚖𝚗𝚘𝚙𝚚𝚛𝚜𝚝𝚞𝚟𝚠𝚡𝚢𝚣"
    private const val MONOSPACE_DIGITS = "𝟶𝟷𝟸𝟹𝟺𝟻𝟼𝟽𝟾𝟿"

    private const val SANS_BOLD_UPPER = "𝗔𝗕𝗖𝗗𝗘𝗙𝗚𝗛𝗜𝗝𝗞𝗟𝗠𝗡𝗢𝗣𝗤𝗥𝗦𝗧𝗨𝗩𝗪𝗫𝗬𝗭"
    private const val SANS_BOLD_LOWER = "𝗮𝗯𝗰𝗱𝗲𝗳𝗴𝗵𝗶𝗷𝗸𝗹𝗺𝗻𝗼𝗽𝗾𝗿𝘀𝘁𝘂𝘃𝘄𝘅𝘆𝘇"
    private const val SANS_BOLD_DIGITS = "𝟬𝟭𝟮𝟯𝟰𝟱𝟲𝟳𝟴𝟵"

    private const val SANS_ITALIC_UPPER = "𝘈𝘉𝘊𝘋𝘌𝘍𝘎𝘏𝘐𝘑𝘒𝘓𝘔𝘕𝘖𝘗𝘘𝘙𝘚𝘛𝘜𝘝𝘞𝘟𝘠𝘡"
    private const val SANS_ITALIC_LOWER = "𝘢𝘣𝘤𝘥𝘦𝘧𝘨𝘩𝘪𝘫𝘬𝘭𝘮𝘯𝘰𝘱𝘲𝘳𝘴𝘵𝘶𝘷𝘸𝘹𝘺𝘻"

    private const val SANS_BOLD_ITALIC_UPPER = "𝘼𝘽𝘾𝘿𝙀𝙁𝙂𝙃𝙄𝙅𝙆𝙇𝙈𝙉𝙊𝙋𝙌𝙍𝙎𝙏𝙐𝙑𝙒𝙓𝙔𝙕"
    private const val SANS_BOLD_ITALIC_LOWER = "𝙖𝙗𝙘𝙙𝙚𝙛𝙜𝙝𝙞𝙟𝙠𝙡𝙢𝙣𝙤𝙥𝙦𝙧𝙨𝙩𝙪𝙫𝙬𝙭𝙮𝙯"

    private const val SERIF_BOLD_UPPER = "𝐀𝐁𝐂𝐃𝐄𝐅𝐆𝐇𝐈𝐉𝐊𝐋𝐌𝐍𝐎𝐏𝐐𝐑𝐒𝐓𝐔𝐕𝐖𝐗𝐘𝐙"
    private const val SERIF_BOLD_LOWER = "𝐚𝐛𝐜𝐝𝐞𝐟𝐠𝐡𝐢𝐣𝐤𝐥𝐦𝐧𝐨𝐩𝐪𝐫𝐬𝐭𝐮𝐯𝐰𝐱𝐲𝐳"
    private const val SERIF_BOLD_DIGITS = "𝟎𝟏𝟐𝟑𝟒𝟓𝟔𝟕𝟖𝟗"

    private const val SERIF_ITALIC_UPPER = "𝐴𝐵𝐶𝐷𝐸𝐹𝐺𝐻𝐼𝐽𝐾𝐿𝑀𝑁𝑂𝑃𝑄𝑅𝑆𝑇𝑈𝑉𝑊𝑋𝑌𝑍"
    private const val SERIF_ITALIC_LOWER = "𝑎𝑏𝑐𝑑𝑒𝑓𝑔ℎ𝑖𝑗𝑘𝑙𝑚𝑛𝑜𝑝𝑞𝑟𝑠𝑡𝑢𝑣𝑤𝑥𝑦𝑧"

    private const val CIRCLED_UPPER = "ⒶⒷⒸⒹⒺⒻⒼⒽⒾⒿⓀⓁⓂⓃⓄⓅⓆⓇⓈⓉⓊⓋⓌⓍⓎⓏ"
    private const val CIRCLED_LOWER = "ⓐⓑⓒⓓⓔⓕⓖⓗⓘⓙⓚⓛⓜⓝⓞⓟⓠⓡⓢⓣⓤⓥⓦⓧⓨⓩ"
    private const val CIRCLED_DIGITS = "⓪①②③④⑤⑥⑦⑧⑨"

    private const val BUBBLE_BLACK_UPPER = "🅐🅑🅒🅓🅔🅕🅖🅗🅘🅙🅚🅛🅜🅝🅞🅟🅠🅡🅢🅣🅤🅥🅦🅧🅨🅩"
    private const val BUBBLE_BLACK_LOWER = "🅐🅑🅒🅓🅔🅕🅖🅗🅘🅙🅚🅛🅜🅝🅞🅟🅠🅡🅢🅣🅤🅥🅦🅧🅨🅩"
    private const val BUBBLE_BLACK_DIGITS = "⓿❶❷❸❹❺❻❼❽❾"

    private const val SQUARED_UPPER = "🄰🄱🄲🄳🄴🄵🄶🄷🄸🄹🄺🄻🄼🄽🄾🄿🅀🅁🅂🅃🅄🅅🅆🅇🅈🅉"
    private const val SQUARED_LOWER = "🄰🄱🄲🄳🄴🄵🄶🄷🄸🄹🄺🄻🄼🄽🄾🄿🅀🅁🅂🅃🅄🅅🅆🅇🅈🅉"

    private const val SQUARED_BLACK_UPPER = "🅰🅱🅲🅳🅴🅵🅶🅷🅸🅹🅺🅻🅼🅽🅾🅿🆀🆁🆂🆃🆄🆅🆆🆇🆈🆉"
    private const val SQUARED_BLACK_LOWER = "🅰🅱🅲🅳🅴🅵🅶🅷🅸🅹🅺🅻🅼🅽🅾🅿🆀🆁🆂🆃🆄🆅🆆🆇🆈🆉"

    private const val WIDE_UPPER = "ＡＢＣＤＥＦＧＨＩＪＫＬＭＮＯＰＱＲＳＴＵＶＷＸＹＺ"
    private const val WIDE_LOWER = "ａｂｃｄｅｆｇｈｉｊｋｌｍｎｏｐｑｒｓｔｕｖｗｘｙｚ"
    private const val WIDE_DIGITS = "０１２３４５６７８９"

    private const val GOTHIC_UPPER = "𝔄𝔅ℭ𝔇𝔈𝔉𝔊ℌℑ𝔍𝔎𝔏𝔐𝔑𝔒𝔓𝔔ℜ𝔖𝔗𝔘𝔙𝔚𝔛𝔜ℨ"
    private const val GOTHIC_LOWER = "𝔞𝔟𝔠𝔡𝔢𝔣𝔤𝔥𝔦𝔧𝔨𝔩𝔪𝔫𝔬𝔭𝔮𝔯𝔰𝔱𝔲𝔳𝔴𝔵𝔶𝔩"

    private val SMALL_CAPS_MAP = mapOf(
        'a' to "ᴀ", 'b' to "ʙ", 'c' to "ᴄ", 'd' to "ᴅ", 'e' to "ᴇ",
        'f' to "ꜰ", 'g' to "ɢ", 'h' to "ʜ", 'i' to "ɪ", 'j' to "ᴊ",
        'k' to "ᴋ", 'l' to "ʟ", 'm' to "ᴍ", 'n' to "ɴ", 'o' to "ᴏ",
        'p' to "ᴘ", 'q' to "ꞯ", 'r' to "ʀ", 's' to "ꜱ", 't' to "ᴛ",
        'u' to "ᴜ", 'v' to "ᴠ", 'w' to "ᴡ", 'x' to "x", 'y' to "ʏ", 'z' to "ᴢ",
        'A' to "ᴀ", 'B' to "ʙ", 'C' to "ᴄ", 'D' to "ᴅ", 'E' to "ᴇ",
        'F' to "ꜰ", 'G' to "ɢ", 'H' to "ʜ", 'I' to "ɪ", 'J' to "ᴊ",
        'K' to "ᴋ", 'L' to "ʟ", 'M' to "ᴍ", 'N' to "ɴ", 'O' to "ᴏ",
        'P' to "ᴘ", 'Q' to "ꞯ", 'R' to "ʀ", 'S' to "ꜱ", 'T' to "ᴛ",
        'U' to "ᴜ", 'V' to "ᴠ", 'W' to "ᴡ", 'X' to "x", 'Y' to "ʏ", 'Z' to "ᴢ"
    )

    private val UPSIDE_DOWN_MAP = mapOf(
        'a' to "ɐ", 'b' to "q", 'c' to "ɔ", 'd' to "p", 'e' to "ǝ",
        'f' to "ɟ", 'g' to "ƃ", 'h' to "ɥ", 'i' to "ᴉ", 'j' to "ɾ",
        'k' to "ʞ", 'l' to "l", 'm' to "ɯ", 'n' to "u", 'o' to "o",
        'p' to "d", 'q' to "b", 'r' to "ɹ", 's' to "s", 't' to "ʇ",
        'u' to "n", 'v' to "ʌ", 'w' to "ʍ", 'x' to "x", 'y' to "ʎ", 'z' to "z",
        'A' to "∀", 'B' to "𐐒", 'C' to "Ɔ", 'D' to "ᗡ", 'E' to "Ǝ",
        'F' to "Ⅎ", 'G' to "⅁", 'H' to "H", 'I' to "I", 'J' to "ſ",
        'K' to "ʞ", 'L' to "˥", 'M' to "W", 'N' to "N", 'O' to "O",
        'P' to "Ԁ", 'Q' to "Ό", 'R' to "ᴚ", 'S' to "S", 'T' to "┴",
        'U' to "∩", 'V' to "Λ", 'W' to "M", 'X' to "X", 'Y' to "⅄", 'Z' to "Z",
        '?' to "¿", '!' to "¡", '.' to "˙", ',' to "'", '_' to "‾", '(' to ")", ')' to "("
    )

    val fontStyles: List<FontStyle> = listOf(
        FontStyle(
            id = "normal",
            name = "Standard",
            sampleText = "Normal text",
            category = "Standard",
            transform = { it },
            transformChar = { it.toString() }
        ),
        FontStyle(
            id = "fraktur_bold",
            name = "𝕱𝖗𝖆𝖐𝖙𝖚𝖗",
            sampleText = "𝕱𝖗𝖆𝖐𝖙𝖚𝖗 𝖁𝖎𝖇𝖊",
            category = "Fancy",
            transform = { mapChars(it, FRAKTUR_BOLD_UPPER, FRAKTUR_BOLD_LOWER) },
            transformChar = { mapSingleChar(it, FRAKTUR_BOLD_UPPER, FRAKTUR_BOLD_LOWER) }
        ),
        FontStyle(
            id = "script_bold",
            name = "𝓢𝓬𝓻𝓲𝓹𝓽",
            sampleText = "𝓢𝓬𝓻𝓲𝓹𝓽 𝓕𝓵𝓪𝓲𝓻",
            category = "Fancy",
            transform = { mapChars(it, SCRIPT_BOLD_UPPER, SCRIPT_BOLD_LOWER) },
            transformChar = { mapSingleChar(it, SCRIPT_BOLD_UPPER, SCRIPT_BOLD_LOWER) }
        ),
        FontStyle(
            id = "script_light",
            name = "𝒞𝓊𝓇𝓈𝒾𝓋𝑒",
            sampleText = "𝒞𝓊𝓇𝓈𝒾𝓋𝑒 𝐸𝓁𝑒𝑔𝒶𝓃𝒸𝑒",
            category = "Fancy",
            transform = { mapChars(it, SCRIPT_LIGHT_UPPER, SCRIPT_LIGHT_LOWER) },
            transformChar = { mapSingleChar(it, SCRIPT_LIGHT_UPPER, SCRIPT_LIGHT_LOWER) }
        ),
        FontStyle(
            id = "gothic",
            name = "𝔊𝔬𝔱𝔥𝔦𝔠",
            sampleText = "𝔊𝔬𝔱𝔥𝔦𝔠 𝔖𝔱𝔶𝔩𝔢",
            category = "Fancy",
            transform = { mapChars(it, GOTHIC_UPPER, GOTHIC_LOWER) },
            transformChar = { mapSingleChar(it, GOTHIC_UPPER, GOTHIC_LOWER) }
        ),
        FontStyle(
            id = "double_struck",
            name = "𝔸𝔹ℂ",
            sampleText = "𝔻𝕠𝕦𝕓𝕝𝕖 𝕊𝕥𝕣𝕦𝕔𝕜",
            category = "Symbols",
            transform = { mapChars(it, DOUBLE_STRUCK_UPPER, DOUBLE_STRUCK_LOWER, DOUBLE_STRUCK_DIGITS) },
            transformChar = { mapSingleChar(it, DOUBLE_STRUCK_UPPER, DOUBLE_STRUCK_LOWER, DOUBLE_STRUCK_DIGITS) }
        ),
        FontStyle(
            id = "sans_bold",
            name = "𝗕𝗼𝗹𝗱",
            sampleText = "𝗕𝗼𝗹𝗱 𝗛𝗲𝗮𝗱𝗹𝗶𝗻𝗲",
            category = "Clean",
            transform = { mapChars(it, SANS_BOLD_UPPER, SANS_BOLD_LOWER, SANS_BOLD_DIGITS) },
            transformChar = { mapSingleChar(it, SANS_BOLD_UPPER, SANS_BOLD_LOWER, SANS_BOLD_DIGITS) }
        ),
        FontStyle(
            id = "sans_italic",
            name = "𝘐𝘵𝘢𝘭𝘪𝘤",
            sampleText = "𝘐𝘵𝘢𝘭𝘪𝘤 𝘚𝘭𝘢𝘯𝘵",
            category = "Clean",
            transform = { mapChars(it, SANS_ITALIC_UPPER, SANS_ITALIC_LOWER) },
            transformChar = { mapSingleChar(it, SANS_ITALIC_UPPER, SANS_ITALIC_LOWER) }
        ),
        FontStyle(
            id = "sans_bold_italic",
            name = "𝘽𝙤𝙡𝙙 𝙄𝙩𝙖𝙡𝙞𝙘",
            sampleText = "𝘽𝙤𝙡𝙙 𝙄𝙩𝙖𝙡𝙞𝙘 𝙁𝙤𝙘𝙪𝙨",
            category = "Clean",
            transform = { mapChars(it, SANS_BOLD_ITALIC_UPPER, SANS_BOLD_ITALIC_LOWER) },
            transformChar = { mapSingleChar(it, SANS_BOLD_ITALIC_UPPER, SANS_BOLD_ITALIC_LOWER) }
        ),
        FontStyle(
            id = "serif_bold",
            name = "𝐁𝐨𝐥𝐝 𝐒𝐞𝐫𝐢𝐟",
            sampleText = "𝐁𝐨𝐥𝐝 𝐒𝐞𝐫𝐢𝐟 𝐄𝐝𝐢𝐭",
            category = "Clean",
            transform = { mapChars(it, SERIF_BOLD_UPPER, SERIF_BOLD_LOWER, SERIF_BOLD_DIGITS) },
            transformChar = { mapSingleChar(it, SERIF_BOLD_UPPER, SERIF_BOLD_LOWER, SERIF_BOLD_DIGITS) }
        ),
        FontStyle(
            id = "serif_italic",
            name = "𝐼𝑡𝑎𝑙𝑖𝑐 𝑆𝑒𝑟𝑖𝑓",
            sampleText = "𝐼𝑡𝑎𝑙𝑖𝑐 𝑆𝑒𝑟𝑖𝑓 𝐿𝑢𝑥𝑒",
            category = "Clean",
            transform = { mapChars(it, SERIF_ITALIC_UPPER, SERIF_ITALIC_LOWER) },
            transformChar = { mapSingleChar(it, SERIF_ITALIC_UPPER, SERIF_ITALIC_LOWER) }
        ),
        FontStyle(
            id = "monospace",
            name = "𝙼𝚘𝚗𝚘",
            sampleText = "𝙼𝚘𝚗𝚘𝚜𝚙𝚊𝚌𝚎 𝙲𝚘𝚍𝚎",
            category = "Clean",
            transform = { mapChars(it, MONOSPACE_UPPER, MONOSPACE_LOWER, MONOSPACE_DIGITS) },
            transformChar = { mapSingleChar(it, MONOSPACE_UPPER, MONOSPACE_LOWER, MONOSPACE_DIGITS) }
        ),
        FontStyle(
            id = "circled",
            name = "Ⓒⓘⓡⓒⓛⓔ",
            sampleText = "Ⓒⓘⓡⓒⓛⓔⓓ Ⓣⓔⓧⓣ",
            category = "Symbols",
            transform = { mapChars(it, CIRCLED_UPPER, CIRCLED_LOWER, CIRCLED_DIGITS) },
            transformChar = { mapSingleChar(it, CIRCLED_UPPER, CIRCLED_LOWER, CIRCLED_DIGITS) }
        ),
        FontStyle(
            id = "bubble_black",
            name = "🅕🅤🅛🅛",
            sampleText = "🅑🅤🅑🅑🅛🅔 🅓🅐🅡🅚",
            category = "Symbols",
            transform = { mapChars(it, BUBBLE_BLACK_UPPER, BUBBLE_BLACK_LOWER, BUBBLE_BLACK_DIGITS) },
            transformChar = { mapSingleChar(it, BUBBLE_BLACK_UPPER, BUBBLE_BLACK_LOWER, BUBBLE_BLACK_DIGITS) }
        ),
        FontStyle(
            id = "small_caps",
            name = "ꜱᴍᴀʟʟ ᴄᴀᴘꜱ",
            sampleText = "ꜱᴍᴀʟʟ ᴄᴀᴘꜱ ᴍɪɴɪ",
            category = "Aesthetic",
            transform = { text -> text.map { SMALL_CAPS_MAP[it] ?: it.toString() }.joinToString("") },
            transformChar = { ch -> SMALL_CAPS_MAP[ch] ?: ch.toString() }
        ),
        FontStyle(
            id = "wide",
            name = "Ｗｉｄｅ",
            sampleText = "Ｗｉｄｅ Ａｅｓｔｈｅｔｉｃ",
            category = "Aesthetic",
            transform = { mapChars(it, WIDE_UPPER, WIDE_LOWER, WIDE_DIGITS) },
            transformChar = { mapSingleChar(it, WIDE_UPPER, WIDE_LOWER, WIDE_DIGITS) }
        ),
        FontStyle(
            id = "squared",
            name = "🄱🄾🅇",
            sampleText = "🅂🅀🅄🄰🅁🄴🄳",
            category = "Symbols",
            transform = { mapChars(it, SQUARED_UPPER, SQUARED_LOWER) },
            transformChar = { mapSingleChar(it, SQUARED_UPPER, SQUARED_LOWER) }
        ),
        FontStyle(
            id = "squared_dark",
            name = "🅱🅾🆇",
            sampleText = "🅱🅾🆇 🆂🆃🆈🅻🅴",
            category = "Symbols",
            transform = { mapChars(it, SQUARED_BLACK_UPPER, SQUARED_BLACK_LOWER) },
            transformChar = { mapSingleChar(it, SQUARED_BLACK_UPPER, SQUARED_BLACK_LOWER) }
        ),
        FontStyle(
            id = "upside_down",
            name = "ɐqɔ",
            sampleText = "uʍop ǝpᴉsd∩",
            category = "Fun",
            transform = { text -> text.reversed().map { UPSIDE_DOWN_MAP[it] ?: it.toString() }.joinToString("") },
            transformChar = { ch -> UPSIDE_DOWN_MAP[ch] ?: ch.toString() }
        ),
        FontStyle(
            id = "strikethrough",
            name = "S̶t̶r̶i̶k̶e̶",
            sampleText = "S̶t̶r̶i̶k̶e̶t̶h̶r̶o̶u̶g̶h̶",
            category = "Decorated",
            transform = { text -> text.map { "$it\u0336" }.joinToString("") },
            transformChar = { ch -> "$ch\u0336" }
        ),
        FontStyle(
            id = "slashed",
            name = "S̷l̷a̷s̷h̷",
            sampleText = "S̷l̷a̷s̷h̷e̷d̷",
            category = "Decorated",
            transform = { text -> text.map { "$it\u0337" }.joinToString("") },
            transformChar = { ch -> "$ch\u0337" }
        ),
        FontStyle(
            id = "underline",
            name = "U̲n̲d̲e̲r̲",
            sampleText = "U̲n̲d̲e̲r̲l̲i̲n̲e̲d̲",
            category = "Decorated",
            transform = { text -> text.map { "$it\u0332" }.joinToString("") },
            transformChar = { ch -> "$ch\u0332" }
        ),
        FontStyle(
            id = "brackets",
            name = "【B】【o】【x】",
            sampleText = "【C】【y】【b】【e】【r】",
            category = "Decorated",
            transform = { text -> text.map { if (it.isWhitespace()) " " else "【$it】" }.joinToString("") },
            transformChar = { ch -> if (ch.isWhitespace()) " " else "【$ch】" }
        ),
        FontStyle(
            id = "hearts",
            name = "♥Love♥",
            sampleText = "♥L♥o♥v♥e♥",
            category = "Decorated",
            transform = { text -> text.map { if (it.isWhitespace()) "  " else "♥$it♥" }.joinToString("") },
            transformChar = { ch -> if (ch.isWhitespace()) " " else "♥$ch♥" }
        ),
        FontStyle(
            id = "stars",
            name = "★Star★",
            sampleText = "★S★t★a★r★",
            category = "Decorated",
            transform = { text -> text.map { if (it.isWhitespace()) "  " else "★$it★" }.joinToString("") },
            transformChar = { ch -> if (ch.isWhitespace()) " " else "★$ch★" }
        )
    )

    fun getFontById(id: String): FontStyle {
        return fontStyles.firstOrNull { it.id == id } ?: fontStyles[0]
    }
}
