package com.example.data

object TextBombGenerator {

    fun repeatText(text: String, count: Int, separator: String = "\n"): String {
        if (text.isBlank() || count <= 0) return ""
        val safeCount = count.coerceIn(1, 500)
        return (1..safeCount).joinToString(separator) { text }
    }

    fun makeEmojiLetters(text: String, emoji: String = "❤️"): String {
        if (text.isBlank()) return ""
        val charMap = mapOf(
            'A' to "  #  \n # # \n#####\n#   #\n#   #",
            'B' to "#### \n#   #\n#### \n#   #\n#### ",
            'C' to " ####\n#    \n#    \n#    \n ####",
            'D' to "#### \n#   #\n#   #\n#   #\n#### ",
            'E' to "#####\n#    \n#### \n#    \n#####",
            'H' to "#   #\n#   #\n#####\n#   #\n#   #",
            'I' to "#####\n  #  \n  #  \n  #  \n#####",
            'L' to "#    \n#    \n#    \n#    \n#####",
            'O' to " ### \n#   #\n#   #\n#   #\n ### ",
            'U' to "#   #\n#   #\n#   #\n#   #\n ### ",
            'Y' to "#   #\n # # \n  #  \n  #  \n  #  "
        )

        val clean = text.uppercase().filter { it.isLetter() }.take(5)
        if (clean.isEmpty()) return text

        val letterMatrices = clean.map { c ->
            charMap[c] ?: "#   #\n# # #\n# # #\n#   #\n#   #"
        }

        val rows = (0 until 5).map { rowIndex ->
            letterMatrices.joinToString("  ") { matrix ->
                matrix.lines().getOrElse(rowIndex) { "     " }
            }
        }

        return rows.joinToString("\n") { row ->
            row.replace("#", emoji).replace(" ", "⬜")
        }
    }

    fun glitchText(input: String): String {
        val zalgoUp = listOf('\u0300', '\u0301', '\u0302', '\u0303', '\u0304', '\u0305', '\u0306', '\u0307', '\u0308', '\u0309', '\u030A', '\u030B', '\u030C', '\u030D')
        val zalgoDown = listOf('\u0316', '\u0317', '\u0318', '\u0319', '\u031C', '\u031D', '\u031E', '\u031F', '\u0320', '\u0324', '\u0325', '\u0326')

        val sb = StringBuilder()
        for (char in input) {
            sb.append(char)
            if (char.isLetterOrDigit()) {
                sb.append(zalgoUp.random())
                sb.append(zalgoDown.random())
            }
        }
        return sb.toString()
    }
}
