package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class LanguageItem(
    val code: String,
    val name: String,
    val flag: String
)

object TranslationEngine {

    val supportedLanguages: List<LanguageItem> = listOf(
        LanguageItem("en", "English", "🇺🇸"),
        LanguageItem("id", "Indonesian", "🇮🇩"),
        LanguageItem("es", "Spanish", "🇪🇸"),
        LanguageItem("fr", "French", "🇫🇷"),
        LanguageItem("de", "German", "🇩🇪"),
        LanguageItem("ja", "Japanese", "🇯🇵"),
        LanguageItem("ko", "Korean", "🇰🇷"),
        LanguageItem("hi", "Hindi", "🇮🇳"),
        LanguageItem("ar", "Arabic", "🇸🇦"),
        LanguageItem("ru", "Russian", "🇷🇺"),
        LanguageItem("pt", "Portuguese", "🇧🇷"),
        LanguageItem("it", "Italian", "🇮🇹"),
        LanguageItem("tr", "Turkish", "🇹🇷"),
        LanguageItem("th", "Thai", "🇹🇭"),
        LanguageItem("vi", "Vietnamese", "🇻🇳"),
        LanguageItem("zh", "Chinese", "🇨🇳"),
        LanguageItem("nl", "Dutch", "🇳🇱"),
        LanguageItem("tl", "Tagalog / Filipino", "🇵🇭"),
        LanguageItem("ms", "Malay", "🇲🇾"),
        LanguageItem("bn", "Bengali", "🇧🇩"),
        LanguageItem("pl", "Polish", "🇵🇱")
    )

    fun getLanguage(code: String): LanguageItem {
        return supportedLanguages.firstOrNull { it.code.equals(code, ignoreCase = true) }
            ?: supportedLanguages[0]
    }

    // High frequency instant translation dictionary for common chat/keyboard phrases (instant & offline fallback)
    private val quickPhrases: Map<String, Map<String, String>> = mapOf(
        "hello" to mapOf(
            "id" to "halo", "es" to "hola", "fr" to "bonjour", "de" to "hallo",
            "ja" to "こんにちは (Konnichiwa)", "ko" to "안녕하세요 (Annyeonghaseyo)", "hi" to "नमस्ते (Namaste)",
            "ar" to "مرحبا (Marhaban)", "ru" to "Привет (Privet)", "pt" to "olá", "it" to "ciao",
            "zh" to "你好 (Nǐ hǎo)", "tl" to "kamusta", "ms" to "hai / salam"
        ),
        "how are you" to mapOf(
            "id" to "apa kabar?", "es" to "¿cómo estás?", "fr" to "comment allez-vous ?",
            "de" to "wie geht es dir?", "ja" to "お元気ですか？", "ko" to "어떻게 지내세요?",
            "hi" to "आप कैसे हैं?", "ar" to "كيف حالك؟", "ru" to "как дела?", "pt" to "como você está?",
            "it" to "come stai?", "zh" to "你好吗？", "tl" to "kumusta ka?"
        ),
        "i love you" to mapOf(
            "id" to "aku cinta kamu ❤️", "es" to "te amo ❤️", "fr" to "je t'aime ❤️",
            "de" to "ich liebe dich ❤️", "ja" to "愛してる (Aishiteru) ❤️", "ko" to "사랑해요 (Saranghae) ❤️",
            "hi" to "मैं तुमसे प्यार करता हूँ ❤️", "ar" to "أنا أحبك ❤️", "ru" to "я тебя люблю ❤️",
            "pt" to "eu te amo ❤️", "it" to "ti amo ❤️", "zh" to "我爱你 ❤️", "tl" to "mahal kita ❤️"
        ),
        "thank you" to mapOf(
            "id" to "terima kasih", "es" to "gracias", "fr" to "merci",
            "de" to "danke", "ja" to "ありがとう (Arigatou)", "ko" to "감사합니다 (Gamsahamnida)",
            "hi" to "धन्यवाद (Dhanyawad)", "ar" to "شكرا لك (Shukran)", "ru" to "спасибо (Spasibo)",
            "pt" to "obrigado", "it" to "grazie", "zh" to "谢谢 (Xièxiè)", "tl" to "salamat"
        ),
        "good morning" to mapOf(
            "id" to "selamat pagi ☀️", "es" to "buenos días ☀️", "fr" to "bonjour ☀️",
            "de" to "guten morgen ☀️", "ja" to "おはようございます ☀️", "ko" to "좋은 아침이에요 ☀️",
            "hi" to "सुप्रभात ☀️", "ar" to "صباح الخير ☀️", "ru" to "доброе утро ☀️",
            "pt" to "bom dia ☀️", "it" to "buongiorno ☀️", "zh" to "早上好 ☀️"
        ),
        "good night" to mapOf(
            "id" to "selamat malam / tidur yang nyenyak 🌙", "es" to "buenas noches 🌙", "fr" to "bonne nuit 🌙",
            "de" to "gute nacht 🌙", "ja" to "おやすみなさい 🌙", "ko" to "잘 자요 🌙",
            "hi" to "शुभ रात्रि 🌙", "ar" to "تصبح على خير 🌙", "ru" to "спокойной ночи 🌙",
            "pt" to "boa noite 🌙", "it" to "buona notte 🌙", "zh" to "晚安 🌙"
        ),
        "yes" to mapOf(
            "id" to "ya", "es" to "sí", "fr" to "oui", "de" to "ja", "ja" to "はい (Hai)",
            "ko" to "네 (Ne)", "hi" to "हाँ", "ar" to "نعم", "ru" to "да", "pt" to "sim", "zh" to "是的"
        ),
        "no" to mapOf(
            "id" to "tidak", "es" to "no", "fr" to "non", "de" to "nein", "ja" to "いいえ (Iie)",
            "ko" to "아니요 (Aniyo)", "hi" to "नहीं", "ar" to "لا", "ru" to "нет", "pt" to "não", "zh" to "不"
        ),
        "let's play" to mapOf(
            "id" to "ayo main game! 🎮", "es" to "¡vamos a jugar! 🎮", "fr" to "jouons ! 🎮",
            "de" to "lasst uns spielen! 🎮", "ja" to "ゲームしよう！ 🎮", "ko" to "게임하자! 🎮",
            "hi" to "चलो खेलते हैं! 🎮", "ar" to "هيا نلعب! 🎮", "ru" to "давай играть! 🎮",
            "pt" to "vamos jogar! 🎮", "zh" to "我们一起玩吧！ 🎮"
        ),
        "see you soon" to mapOf(
            "id" to "sampai jumpa lagi ✨", "es" to "hasta pronto ✨", "fr" to "à bientôt ✨",
            "de" to "bis bald ✨", "ja" to "またね ✨", "ko" to "곧 봐요 ✨",
            "hi" to "जल्द ही मिलेंगे ✨", "ar" to "أراك قريبا ✨", "ru" to "до скорой встречи ✨"
        )
    )

    suspend fun translate(
        text: String,
        fromLang: String = "en",
        toLang: String = "id"
    ): String {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return ""
        if (fromLang.equals(toLang, ignoreCase = true)) return trimmed

        // Check offline instant dictionary first
        val lowerKey = trimmed.lowercase().removeSuffix(".").removeSuffix("!").removeSuffix("?")
        val offlineMatch = quickPhrases[lowerKey]?.get(toLang.lowercase())
        if (offlineMatch != null) {
            return offlineMatch
        }

        // Real Network Translation (Free MyMemory API endpoint)
        return withContext(Dispatchers.IO) {
            try {
                val encodedText = URLEncoder.encode(trimmed, "UTF-8")
                val langPair = "${fromLang}|${toLang}"
                val urlString = "https://api.mymemory.translated.net/get?q=$encodedText&langpair=$langPair"
                val url = URL(urlString)
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "GET"
                conn.connectTimeout = 4000
                conn.readTimeout = 4000
                conn.setRequestProperty("User-Agent", "AdiRoyYaniArtKeyboard/1.0")

                if (conn.responseCode == 200) {
                    val responseStr = conn.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(responseStr)
                    val responseData = json.optJSONObject("responseData")
                    val translatedText = responseData?.optString("translatedText")
                    if (!translatedText.isNullOrBlank() && !translatedText.contains("MYMEMORY WARNING")) {
                        return@withContext translatedText
                    }
                }
            } catch (e: Exception) {
                // Fallback on network failure
            }

            // Word-by-word simple dictionary fallback if available
            val words = trimmed.split(" ")
            val translatedWords = words.map { word ->
                val cleanWord = word.lowercase().filter { it.isLetter() }
                quickPhrases[cleanWord]?.get(toLang.lowercase()) ?: word
            }
            return@withContext translatedWords.joinToString(" ")
        }
    }
}
