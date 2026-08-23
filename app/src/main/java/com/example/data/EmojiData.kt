package com.example.data

data class EmojiCategory(
    val id: String,
    val name: String,
    val icon: String,
    val emojis: List<String>
)

data class EmojiComboItem(
    val title: String,
    val combo: String,
    val category: String
)

data class EmojiArtItem(
    val title: String,
    val art: String,
    val category: String
)

object EmojiData {
    val categories: List<EmojiCategory> = listOf(
        EmojiCategory(
            id = "popular",
            name = "Popular & Trends",
            icon = "🔥",
            emojis = listOf(
                "🔥", "✨", "💯", "💎", "👑", "🌟", "⚡", "🎯", "🏆", "🥇",
                "🎨", "🎭", "🎪", "🎧", "🎵", "🎶", "💬", "🗯️", "💡", "💰",
                "💵", "💸", "📈", "🎉", "🎊", "🎈", "🎁", "🪄", "🪩", "🌈"
            )
        ),
        EmojiCategory(
            id = "smileys",
            name = "Smileys & Mood",
            icon = "😀",
            emojis = listOf(
                "😀", "😃", "😄", "😁", "😆", "🥹", "😅", "😂", "🤣", "🥲",
                "☺️", "😊", "😇", "🙂", "🙃", "😉", "😌", "😍", "🥰", "😘",
                "😗", "😙", "😚", "😋", "😛", "😝", "😜", "🤪", "🤨", "🧐",
                "🤓", "😎", "🥸", "🤩", "🥳", "😏", "😒", "😞", "😔", "😟",
                "😕", "🙁", "☹️", "😣", "😖", "😫", "😩", "🥺", "😢", "😭",
                "😮‍💨", "😤", "😠", "😡", "🤬", "🤯", "😳", "🥵", "🥶", "😱",
                "😨", "😰", "😥", "😓", "🫣", "🤫", "🫡", "🫠", "🤥", "🫥"
            )
        ),
        EmojiCategory(
            id = "hearts",
            name = "Hearts & Love",
            icon = "💖",
            emojis = listOf(
                "❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍", "🤎", "❤️‍🔥",
                "❤️‍🩹", "💔", "❣️", "💕", "💞", "💓", "💗", "💖", "💘", "💝",
                "💟", "💌", "💋", "😻", "😽", "🫶", "💍", "💐", "🌹", "🌷"
            )
        ),
        EmojiCategory(
            id = "robots",
            name = "Robots & Cyber",
            icon = "🤖",
            emojis = listOf(
                "🤖", "🦾", "🦿", "👾", "🎮", "🕹️", "💻", "🖥️", "⌨️", "🖱️",
                "⚡", "🔋", "📡", "🛸", "🚀", "🪐", "🌌", "🔮", "🧬", "🧪",
                "🔬", "🔭", "📡", "💡", "💾", "💿", "📀", "🕹️", "🔌", "⚙️",
                "🔧", "🔨", "🛡️", "⚔️", "💣", "🧨", "💥", "✨", "🌟", "💫"
            )
        ),
        EmojiCategory(
            id = "gestures",
            name = "Gestures & Hands",
            icon = "👍",
            emojis = listOf(
                "👍", "👎", "👊", "✊", "🤛", "🤜", "👏", "🙌", "👐", "🤲",
                "🤝", "🙏", "✌️", "🤞", "🫰", "🤟", "🤘", "🤙", "👈", "👉",
                "👆", "🖕", "👇", "☝️", "🫵", "👋", "🤚", "🖐️", "✋", "🖖",
                "✍️", "💪", "💅", "🤳", "🤌", "🤏", "🫳", "🫴", "🫡", "🫶"
            )
        ),
        EmojiCategory(
            id = "animals",
            name = "Animals & Nature",
            icon = "🐱",
            emojis = listOf(
                "🐶", "🐱", "🐭", "🐹", "🐰", "🦊", "🐻", "🐼", "🐨", "🐯",
                "🦁", "🐮", "🐷", "🐸", "🐵", "🦄", "🐝", "🐛", "🦋", "🐌",
                "🐞", "🐜", "🪲", "🪳", "🕷️", "🦂", "🐢", "🐍", "🦎", "🐙",
                "🦑", "🦐", "🦞", "🦀", "🐡", "🐠", "🐟", "🐬", "🐳", "🦈",
                "🌸", "🌺", "🌼", "🌻", "🌹", "🌷", "🌱", "🪴", "🌲", "🌳",
                "🌴", "🌵", "🌾", "🌿", "☘️", "🍀", "🍁", "🍂", "🍃", "🍄"
            )
        ),
        EmojiCategory(
            id = "food",
            name = "Food & Drink",
            icon = "🍕",
            emojis = listOf(
                "🍕", "🍔", "🍟", "🌭", "🍿", "🥪", "🌮", "🌯", "🍜", "🍣",
                "🍱", "🍙", "🍛", "🍲", "🍝", "🥩", "🍗", "🥓", "🍳", "🥞",
                "🧇", "🧀", "🥗", "🍨", "🍧", "🍦", "🍩", "🍰", "🧁", "🍫",
                "🍬", "🍭", "☕", "🧋", "🍵", "🥤", "🧃", "🍹", "🍸", "🍺",
                "🍻", "🥂", "🍷", "🥑", "🍓", "🍉", "🍇", "🍒", "🍑", "🥭"
            )
        )
    )

    val emojiCombos: List<EmojiComboItem> = listOf(
        // Love & Romance
        EmojiComboItem("Love & Forever", "❤️‍🔥💍👩‍❤️‍👨✨", "Love"),
        EmojiComboItem("Kiss & Hugs", "😘💋🫂🌹💖", "Love"),
        EmojiComboItem("Heartbeat", "💓ﮩـﮩﮩـ❤️ـﮩﮩـﮩ💗", "Love"),
        EmojiComboItem("Broken to Healed", "💔➡️❤️‍🩹➡️💖✨", "Love"),
        EmojiComboItem("Sweet Heart", "🍭( ˘ ³˘)♥🥰", "Love"),
        EmojiComboItem("Cupid's Arrow", "💘🏹✨👩‍❤️‍💋‍👨", "Love"),
        EmojiComboItem("I Love You", "🫵🏻❤️✨🫶🏻🧸", "Love"),

        // Celebrations & Birthday
        EmojiComboItem("Happy Birthday", "🎂🎉🥳🎁🎈🍾✨", "Party"),
        EmojiComboItem("Party Time", "🪩🕺💃🍻🍹🍾🎉", "Party"),
        EmojiComboItem("Congrats", "🎊👏🥂✨🏆👑", "Party"),
        EmojiComboItem("Fireworks", "🎆🎇✨🌟💫🥳", "Party"),

        // Gaming & Cyber
        EmojiComboItem("Headshot", "🎯💥🔫🩸👾", "Gaming"),
        EmojiComboItem("Winner Chicken", "🏆🍗🎮🔥🥇", "Gaming"),
        EmojiComboItem("Cyberpunk Vibe", "⚡🤖🛸🦾🔮🕹️", "Gaming"),
        EmojiComboItem("Game Night", "🎮🕹️🍿🥤👾⚔️", "Gaming"),
        EmojiComboItem("Sword Duel", "⚔️🛡️🔥🗡️👑", "Gaming"),

        // Aesthetic & Vibes
        EmojiComboItem("Dreamy Night", "🌙☁️✨🪐🌌💫", "Aesthetic"),
        EmojiComboItem("Sunset Breeze", "🌅🌊🌴🍹🥥🌸", "Aesthetic"),
        EmojiComboItem("Cozy Autumn", "🍂☕🧣📖🕯️🍁", "Aesthetic"),
        EmojiComboItem("Fairy Garden", "🍄🧚‍♀️🌸🦋🌱✨", "Aesthetic"),
        EmojiComboItem("Vintage Film", "🎞️📷📼📻🕯️☕", "Aesthetic"),

        // Mood & Savage
        EmojiComboItem("Fire Savage", "🔥💀👑💅✨", "Mood"),
        EmojiComboItem("Clown Check", "🤡🎪🎭🍿", "Mood"),
        EmojiComboItem("Minding My Business", "💅☕🕶️✨", "Mood"),
        EmojiComboItem("Brain Overloaded", "🤯💥🧠⚡😵‍💫", "Mood"),
        EmojiComboItem("Dead Silence", "🗿🤐🤫💀", "Mood"),

        // Animals & Cute
        EmojiComboItem("Cat Lover", "🐈🐾🧶🐟😻", "Cute"),
        EmojiComboItem("Puppy Love", "🐶🦴🐾🎾🧸", "Cute"),
        EmojiComboItem("Bunny Hops", "🐰🥕🌸🍓✨", "Cute"),
        EmojiComboItem("Panda Nap", "🐼🎋💤🍃🌿", "Cute")
    )

    val emojiArts: List<EmojiArtItem> = listOf(
        EmojiArtItem(
            title = "Big Red Heart",
            art = "❤️❤️❤️❤️\n❤️💗💗❤️\n  ❤️💗❤️\n    ❤️❤️\n      ❤️",
            category = "Love"
        ),
        EmojiArtItem(
            title = "Rose Bouquet",
            art = "🌹🌹🌹🌹🌹\n 🌹🌹🌹🌹 \n  🌹🌹🌹 \n   🌹🌹 \n    💐",
            category = "Love"
        ),
        EmojiArtItem(
            title = "Love You Sign",
            art = "╭━━━━━━╮\n┃ 💖 𝐼 𝐿𝑜𝑣𝑒 𝑌𝑜𝑢 💖┃\n╰━━━━━━╯",
            category = "Love"
        ),
        EmojiArtItem(
            title = "Birthday Cake",
            art = "   🕯️  🕯️  🕯️\n ┌────┐\n┌┤  🎉   ├┐\n│ 🎂 🎂 🎂 │\n└────────┘",
            category = "Party"
        ),
        EmojiArtItem(
            title = "Gun / Sniper",
            art = "︻╦̵̵͇̿̿̿̿══━━─── - - - 🎯",
            category = "Gaming"
        ),
        EmojiArtItem(
            title = "Dual Swords",
            art = "⚔️═━一    一━═⚔️\n      🛡️\n   🔥 𝓥𝓘𝓒𝓣𝓞𝓡𝓨 🔥",
            category = "Gaming"
        ),
        EmojiArtItem(
            title = "Cute Teddy Bear",
            art = " (\\(\\ \n ( -.-) \n o_(\")(\")",
            category = "Cute"
        ),
        EmojiArtItem(
            title = "Cute Kitty Face",
            art = " /\\_/\\ \n( o.o )\n > ^ <",
            category = "Cute"
        ),
        EmojiArtItem(
            title = "Butterfly Wings",
            art = "🦋 𖦹 . ° ˖ ִֶָ 🦋 ִֶָ ˖ ° . 𖦹 🦋",
            category = "Aesthetic"
        ),
        EmojiArtItem(
            title = "Crown Champion",
            art = "      👑\n 🌟 🏆 🌟\n ┏━━━━┓\n ┃ #𝟣   ┃\n ┗━━━━┛",
            category = "Gaming"
        ),
        EmojiArtItem(
            title = "Dancing Star",
            art = "      ✨\n   ٩(ˊᗜˋ*)و\n      🌟",
            category = "Cute"
        )
    )

    fun getAllEmojis(): List<String> = categories.flatMap { it.emojis }.distinct()
}
