package com.example.data

object WordPredictionEngine {

    // High frequency english vocabulary for autocomplete & suggestions
    private val commonWords = listOf(
        "the", "be", "to", "of", "and", "a", "in", "that", "have", "i",
        "it", "for", "not", "on", "with", "he", "as", "you", "do", "at",
        "this", "but", "his", "by", "from", "they", "we", "say", "her", "she",
        "or", "an", "will", "my", "one", "all", "would", "there", "their", "what",
        "so", "up", "out", "if", "about", "who", "get", "which", "go", "me",
        "when", "make", "can", "like", "time", "no", "just", "him", "know", "take",
        "people", "into", "year", "your", "good", "some", "could", "them", "see", "other",
        "than", "then", "now", "look", "only", "come", "its", "over", "think", "also",
        "back", "after", "use", "two", "how", "our", "work", "first", "well", "way",
        "even", "new", "want", "because", "any", "these", "give", "day", "most", "us",
        "great", "amazing", "awesome", "perfect", "beautiful", "love", "happy", "hello",
        "friend", "family", "please", "thanks", "thank", "welcome", "sorry", "game",
        "gaming", "winner", "legend", "streamer", "player", "party", "fire", "cool",
        "nice", "super", "epic", "best", "bro", "dude", "boss", "champion", "pro",
        "music", "aesthetic", "vibes", "heart", "smile", "morning", "night", "today",
        "tomorrow", "always", "forever", "sweet", "cute", "dream", "star", "shine"
    )

    // Next-word bigram contextual prediction
    private val nextWordMap = mapOf(
        "how" to listOf("are", "is", "much", "do", "you"),
        "what" to listOf("is", "are", "do", "a", "time"),
        "where" to listOf("are", "is", "did", "were", "you"),
        "when" to listOf("are", "will", "is", "can", "did"),
        "who" to listOf("is", "are", "was", "will", "can"),
        "why" to listOf("is", "are", "did", "not", "do"),
        "thank" to listOf("you", "you so much", "very much", "god", "bro"),
        "thanks" to listOf("a lot", "so much", "bro", "man", "mate"),
        "i" to listOf("am", "love", "will", "can", "want", "think", "have", "need"),
        "you" to listOf("are", "can", "will", "look", "have", "know", "mean"),
        "we" to listOf("are", "can", "will", "have", "need", "go"),
        "let" to listOf("us", "me", "go", "play", "do", "see"),
        "good" to listOf("morning", "night", "luck", "job", "vibes", "day"),
        "happy" to listOf("birthday", "anniversary", "new year", "day", "weekend"),
        "see" to listOf("you", "you soon", "you later", "ya", "tomorrow"),
        "love" to listOf("you", "you so much", "this", "it", "forever"),
        "have" to listOf("a good day", "a great time", "fun", "to go", "done"),
        "are" to listOf("you", "we", "they", "there", "coming"),
        "is" to listOf("it", "this", "that", "there", "everything"),
        "don't" to listOf("worry", "know", "forget", "think", "care"),
        "can" to listOf("you", "i", "we", "do", "help"),
        "please" to listOf("help", "let me know", "call me", "check", "send"),
        "take" to listOf("care", "it easy", "time", "your time", "a look"),
        "no" to listOf("problem", "worries", "way", "idea", "thanks"),
        "yes" to listOf("of course", "please", "sure", "definitely", "i am")
    )

    // Contextual Emoji mapping
    private val emojiMap = mapOf(
        "love" to listOf("❤️", "💖", "💕", "😍", "🥰"),
        "heart" to listOf("❤️", "💓", "💘", "💝"),
        "like" to listOf("👍", "✨", "❤️", "🔥"),
        "happy" to listOf("😊", "😄", "✨", "🥳"),
        "sad" to listOf("😢", "😭", "💔", "🥺"),
        "cry" to listOf("😭", "😿", "💧"),
        "fire" to listOf("🔥", "💥", "⚡"),
        "cool" to listOf("😎", "🤙", "🆒", "🕶️"),
        "party" to listOf("🎉", "🥳", "🍾", "🎈"),
        "game" to listOf("🎮", "🕹️", "👾", "🎯"),
        "gaming" to listOf("🎮", "👾", "🏆", "🔥"),
        "win" to listOf("🏆", "🥇", "🎉", "👑"),
        "winner" to listOf("👑", "🏆", "🌟"),
        "legend" to listOf("👑", "⚡", "🔥"),
        "king" to listOf("👑", "🤴", "⚔️"),
        "queen" to listOf("👑", "👸", "💎"),
        "star" to listOf("⭐", "🌟", "✨", "💫"),
        "shine" to listOf("✨", "🌟", "💫"),
        "sun" to listOf("☀️", "🌅", "🌞"),
        "moon" to listOf("🌙", "🌕", "🌌"),
        "night" to listOf("🌙", "🌌", "💤"),
        "morning" to listOf("☀️", "🌅", "☕"),
        "coffee" to listOf("☕", "🥐", "🍩"),
        "music" to listOf("🎵", "🎶", "🎧", "🎸"),
        "skull" to listOf("💀", "☠️", "🏴‍☠️"),
        "pro" to listOf("⚡", "🔥", "💎", "👑"),
        "cat" to listOf("🐱", "🐈", "🐾"),
        "dog" to listOf("🐶", "🐕", "🦴"),
        "money" to listOf("💰", "💵", "💸", "🤑"),
        "laugh" to listOf("😂", "🤣", "😆"),
        "lol" to listOf("😂", "🤣", "💀"),
        "wow" to listOf("😲", "🤩", "✨"),
        "nice" to listOf("👌", "👍", "✨"),
        "bye" to listOf("👋", "✨", "🏃"),
        "hello" to listOf("👋", "😊", "✨"),
        "hi" to listOf("👋", "✨", "😊")
    )

    fun getPredictions(currentInput: String): List<String> {
        val trimmed = currentInput.trim()
        val results = mutableListOf<String>()

        if (trimmed.isEmpty()) {
            return listOf("I", "The", "How", "Thank", "Hello")
        }

        val words = trimmed.split(Regex("\\s+"))
        val lastWord = words.lastOrNull()?.lowercase()?.filter { it.isLetter() } ?: ""

        // If input ends with space, provide next word prediction for the last complete word
        if (currentInput.endsWith(" ") && lastWord.isNotEmpty()) {
            val nextWords = nextWordMap[lastWord]
            if (!nextWords.isNullOrEmpty()) {
                results.addAll(nextWords)
            }
            // Add emoji suggestion for previous word
            emojiMap[lastWord]?.let { emojis ->
                results.addAll(emojis.take(2))
            }
        } else if (lastWord.isNotEmpty()) {
            // Typing in progress: prefix matching
            val matchingWords = commonWords.filter { it.startsWith(lastWord) && it != lastWord }
                .take(4)
            results.addAll(matchingWords)

            // Direct emoji trigger
            emojiMap[lastWord]?.let { emojis ->
                results.addAll(emojis.take(2))
            }

            // Next words if exact match exists
            if (nextWordMap.containsKey(lastWord)) {
                nextWordMap[lastWord]?.take(2)?.let { results.addAll(it) }
            }
        }

        // Pad with standard popular candidates if few results
        if (results.size < 3) {
            val fallback = listOf("and", "you", "for", "with", "is", "are", "love", "cool")
            for (word in fallback) {
                if (!results.contains(word) && results.size < 5) {
                    results.add(word)
                }
            }
        }

        return results.distinct().take(6)
    }
}
