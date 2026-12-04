package com.example.data.catalog

data class EasterEggItem(
    val id: String,
    val number: Int,
    val title: String,
    val hint: String,
    val triggerCode: String,
    val celebrationText: String
)

object EasterEggCatalog {
    val all: List<EasterEggItem> = listOf(
        EasterEggItem("egg_01", 1, "Golden Squeeze", "Type /mustard in any chat", "/mustard", "Extra tangy mustard unlocked!"),
        EasterEggItem("egg_02", 2, "Konami Legend", "Type /konami in chat or vault", "/konami", "Up Up Down Down Left Right B A!"),
        EasterEggItem("egg_03", 3, "Do a Barrel Roll", "Type /barrelroll in chat", "/barrelroll", "360 spin complete!"),
        EasterEggItem("egg_04", 4, "Zero Phone Zone", "Type /nophone in chat", "/nophone", "No SIM card required since day 1!"),
        EasterEggItem("egg_05", 5, "Mii Plaza Echo", "Create or customize your avatar", "action:avatar", "Your Mii vibes are immaculate!"),
        EasterEggItem("egg_06", 6, "Signal Flare", "Connect Signal bridge", "bridge:signal", "Encrypted flare launched!"),
        EasterEggItem("egg_07", 7, "WeChat Red Packet", "Send a Red Envelope money gift", "gift:red_envelope", "Lucky red envelope delivered!"),
        EasterEggItem("egg_08", 8, "QQ Penguin Wave", "Connect QQ bridge or type /qq", "/qq", "Classic chime unlocked!"),
        EasterEggItem("egg_09", 9, "Discord Nitrous", "Type /wumpus in chat", "/wumpus", "Wumpus waves hello!"),
        EasterEggItem("egg_10", 10, "SHH Rick Roll", "Tap SHH in chat or type /shh", "/shh", "Never gonna give you up!"),
        EasterEggItem("egg_11", 11, "8-Ball Shark", "Play the iMessage 8-Ball mini game", "game:8ball", "Corner pocket master!"),
        EasterEggItem("egg_12", 12, "Cup Pong Champion", "Score in Cup Pong mini game", "game:pong", "Splash! Clean sink!"),
        EasterEggItem("egg_13", 13, "Grid Master", "Play 4x4 Speed Grid", "game:grid", "Tactical victory!"),
        EasterEggItem("egg_14", 14, "Watch Party Popcorn", "Open a Watch YouTube Together room", "action:watch_party", "Pass the virtual popcorn!"),
        EasterEggItem("egg_15", 15, "Bloodline Roots", "Add your Mom or Dad to Family Tree", "family:parent", "Family tree branching strong!"),
        EasterEggItem("egg_16", 16, "Sibling Rivalry", "Add Sister or Brother to Family Tree", "family:sibling", "Sibling squad assembled!"),
        EasterEggItem("egg_17", 17, "School Bell", "Join or create a School Group", "group:school", "Class is in session!"),
        EasterEggItem("egg_18", 18, "Filter Fanatic", "Preview filter #300 in Studio", "filter:299", "Maximum filter saturation!"),
        EasterEggItem("egg_19", 19, "Wallpaper Wizard", "Apply background #450", "bg:449", "450th backdrop unlocked!"),
        EasterEggItem("egg_20", 20, "Mustard Tap x7", "Tap the Whatmustard header 7 times", "tap:logo7", "Secret mustard jar opened!"),
        EasterEggItem("egg_21", 21, "Hello World", "Send hello world in chat", "hello world", "Classic dev greeting!"),
        EasterEggItem("egg_22", 22, "GG EZ", "Type gg in chat", "gg", "Good game, well played!"),
        EasterEggItem("egg_23", 23, "Matrix Rain", "Type /matrix in chat", "/matrix", "Welcome to the Mustard Grid."),
        EasterEggItem("egg_24", 24, "Nyan Trail", "Type /nyan in chat", "/nyan", "Rainbow Pop-Tart trail!"),
        EasterEggItem("egg_25", 25, "Disco Fever", "Type /disco in chat", "/disco", "Mirrorball spinning!"),
        EasterEggItem("egg_26", 26, "Secret Meow", "Type /meow in chat", "/meow", "Purrfect privacy!"),
        EasterEggItem("egg_27", 27, "Woof Bark", "Type /woof in chat", "/woof", "Good boy badge!"),
        EasterEggItem("egg_28", 28, "Six Seven", "Type 67 in chat", "67", "6-7 meme energy!"),
        EasterEggItem("egg_29", 29, "To The Moon", "Type /moon in chat", "/moon", "Rocket boosters engaged!"),
        EasterEggItem("egg_30", 30, "Coffee Break", "Send a Coffee Treat gift", "gift:coffee_treat", "Fresh brew energy!"),
        EasterEggItem("egg_31", 31, "Double Checkmark", "Send 3 messages with checkmarks", "action:checkmark", "Delivered and seen!"),
        EasterEggItem("egg_32", 32, "Storyteller", "Post your first 24h Story", "action:story", "Story live for friends!"),
        EasterEggItem("egg_33", 33, "PIN Guardian", "Verify your 4-digit PIN lock", "action:pin", "Vault sealed tight!"),
        EasterEggItem("egg_34", 34, "Ghost Mode", "Inspect the Nobody Watches audit", "action:privacy", "Zero trackers confirmed!"),
        EasterEggItem("egg_35", 35, "Available Everywhere", "Open Cross-Device Sync panel", "action:everywhere", "Synced across all screens!"),
        EasterEggItem("egg_36", 36, "Friend Collector", "Add a friend by @username", "action:friend", "New @username pal!"),
        EasterEggItem("egg_37", 37, "Trendsetter", "Follow someone in Circles", "action:follow", "Following feed boosted!"),
        EasterEggItem("egg_38", 38, "Pizza Party", "Type /pizza in chat", "/pizza", "Hot slice delivered!"),
        EasterEggItem("egg_39", 39, "Taco Tuesday", "Type /taco in chat", "/taco", "Crunchy taco drop!"),
        EasterEggItem("egg_40", 40, "Hotdog & Mustard", "Type /hotdog in chat", "/hotdog", "The ultimate mustard pairing!"),
        EasterEggItem("egg_41", 41, "Pretzel Twist", "Type /pretzel in chat", "/pretzel", "Bavarian mustard dip!"),
        EasterEggItem("egg_42", 42, "Ninja Stealth", "Type /ninja in chat", "/ninja", "Silent & untraceable!"),
        EasterEggItem("egg_43", 43, "Wizard Spell", "Type /abracadabra in chat", "/abracadabra", "Poof! Instant sparkles!"),
        EasterEggItem("egg_44", 44, "Retro 1999", "Type /1999 in chat", "/1999", "Dial-up nostalgia chime!"),
        EasterEggItem("egg_45", 45, "Laser Eyes", "Type /laser in chat", "/laser", "Pew pew beams!"),
        EasterEggItem("egg_46", 46, "Chill Lo-Fi", "Type /lofi in chat", "/lofi", "Study beats activated!"),
        EasterEggItem("egg_47", 47, "Crown Royal", "Wear the Crown accessory on your Mii", "avatar:crown", "Royalty of Whatmustard!"),
        EasterEggItem("egg_48", 48, "Shades On", "Equip Sunglasses on your Mii", "avatar:shades", "Too cool for phone numbers!"),
        EasterEggItem("egg_49", 49, "Ping Pong", "Type /ping in chat", "/ping", "Pong! 1ms latency!"),
        EasterEggItem("egg_50", 50, "Mustard Mastermind", "Type /mustard50 or unlock eggs!", "/mustard50", "Golden Egg #50 Master!")
    )

    fun matchTrigger(input: String): EasterEggItem? {
        val normalized = input.trim().lowercase()
        return all.firstOrNull { egg ->
            val code = egg.triggerCode.lowercase()
            !code.contains(":") && (normalized == code || normalized.contains(code))
        }
    }

    fun byTriggerCode(code: String): EasterEggItem? =
        all.firstOrNull { it.triggerCode.equals(code, ignoreCase = true) }
}
