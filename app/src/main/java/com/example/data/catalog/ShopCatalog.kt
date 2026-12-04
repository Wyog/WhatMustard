package com.example.data.catalog

import androidx.compose.ui.graphics.Color

data class ShopItem(
    val id: String,
    val name: String,
    val category: String,
    val subtitle: String,
    val priceCents: Long,
    val displayPrice: String,
    val originalPrice: String? = null,
    val cryptoPrice: String,
    val yuanPrice: String,
    val accentColor: Color,
    val badge: String? = null,
    val variants: List<String> = emptyList(),
    val specs: String = ""
)

data class ShopFlyerPartner(
    val id: String,
    val name: String,
    val dealHeadline: String,
    val accent: Color
)

object ShopCatalog {
    val paymentRails: List<Pair<String, Color>> = listOf(
        "Whatmustard Pay" to Color(0xFFFFBB0F),
        "WeChat Pay" to Color(0xFF07C160),
        "Google Pay" to Color(0xFF4285F4),
        "Apple Pay" to Color(0xFF1D1912),
        "Samsung Pay" to Color(0xFF1428A0),
        "NFC Tap" to Color(0xFF14B8A6),
        "UniCredit" to Color(0xFFE30613),
        "Revolut" to Color(0xFF0075EB),
        "Intesa S.P." to Color(0xFF008751),
        "UnionPay" to Color(0xFFD32F2F)
    )

    val shopFullyPartners: List<ShopFlyerPartner> = listOf(
        ShopFlyerPartner("esselunga", "Esselunga", "Snacks & Fresh Weekly Flyer • -30%", Color(0xFFD32F2F)),
        ShopFlyerPartner("aldi", "ALDI", "Super Weekend Tech & Pantry Deals", Color(0xFF00479B)),
        ShopFlyerPartner("lidl", "Lidl", "Parkside & Bakery Drops", Color(0xFF0050AA)),
        ShopFlyerPartner("caddys", "Caddy's", "Home & Personal Care Bundles", Color(0xFFE91E63)),
        ShopFlyerPartner("famila", "Famila", "Family Size Multipacks", Color(0xFF2E7D32)),
        ShopFlyerPartner("despar", "Despar / SPAR", "Express Neighborhood Savings", Color(0xFF00843D))
    )

    val coolestItems: List<ShopItem> = listOf(
        ShopItem(
            id = "takis_unemployed",
            name = "Takis: Unemployed Pack",
            category = "Coolest Items",
            subtitle = "Spicy rolled tortilla snack bag",
            priceCents = 200L,
            displayPrice = "1,87€",
            cryptoPrice = "0.000021 BTC",
            yuanPrice = "14.60 ¥",
            accentColor = Color(0xFF7C3AED),
            badge = "HOT",
            specs = "Blue Heat / Fuego crunch"
        ),
        ShopItem(
            id = "takis_family",
            name = "Takis Family Size",
            category = "Coolest Items",
            subtitle = "Shareable party pack + Netflix Tiki Takis",
            priceCents = 1100L,
            displayPrice = "11,07€",
            cryptoPrice = "0.00012 BTC",
            yuanPrice = "86.50 ¥",
            accentColor = Color(0xFFF59E0B),
            badge = "PARTY",
            specs = "Giant bag for Watch YouTube Together nights"
        ),
        ShopItem(
            id = "water_gigachad",
            name = "Water: Gigachad",
            category = "Coolest Items",
            subtitle = "30 crisp hydration bottles",
            priceCents = 100L,
            displayPrice = "1€ / 30 bottles",
            cryptoPrice = "0.000011 BTC",
            yuanPrice = "7.80 ¥",
            accentColor = Color(0xFF0EA5E9),
            badge = "MEGA VALUE",
            specs = "30x 500ml spring bottles"
        ),
        ShopItem(
            id = "kanju_tea",
            name = "Kanju Tea (China Special)",
            category = "Coolest Items",
            subtitle = "Brewed warm & shipped via WeChat Pay bridge",
            priceCents = 1400L,
            displayPrice = "13,90€",
            cryptoPrice = "0.00015 BTC",
            yuanPrice = "100.72 ¥",
            accentColor = Color(0xFF16A34A),
            badge = "WECHAT PAY",
            specs = "Artisan roasted oolong blend"
        )
    )

    val phoneDeals: List<ShopItem> = listOf(
        ShopItem(
            id = "galaxy_s26",
            name = "Samsung Galaxy S26",
            category = "Phone & Electronics",
            subtitle = "With Galaxy AI • Flagship Drop",
            priceCents = 65000L,
            displayPrice = "650€",
            originalPrice = "1200€",
            cryptoPrice = "0.0071 BTC",
            yuanPrice = "5,080 ¥",
            accentColor = Color(0xFF2563EB),
            badge = "46% OFF",
            variants = listOf("128 GB", "256 GB", "512 GB"),
            specs = "Galaxy AI • AMOLED 120Hz • Triple Pro Cam"
        ),
        ShopItem(
            id = "redmi_note_17_pro_max",
            name = "Redmi Note 17 Pro Max",
            category = "Phone & Electronics",
            subtitle = "Snapdragon Gen 8 • 8GB RAM • HyperOS 4 + HyperAI",
            priceCents = 45000L,
            displayPrice = "450€",
            originalPrice = "820€",
            cryptoPrice = "0.0049 BTC",
            yuanPrice = "3,515 ¥",
            accentColor = Color(0xFFFF5A36),
            badge = "BEST!",
            variants = listOf("Black", "Mint", "Lavender"),
            specs = "Dual SIM slot • Pro camera • HyperOS 4"
        ),
        ShopItem(
            id = "poco_f9_ultra",
            name = "Poco F9 ULTRA",
            category = "Phone & Electronics",
            subtitle = "Best phone for gaming • Xiaomi ecosystem sync",
            priceCents = 19000L,
            displayPrice = "189,99€",
            originalPrice = "320€",
            cryptoPrice = "0.0021 BTC",
            yuanPrice = "1,485 ¥",
            accentColor = Color(0xFFDC2626),
            badge = "GAMING",
            variants = listOf("Stealth Black", "Crimson"),
            specs = "Connects seamlessly to Redmi & Xiaomi devices"
        ),
        ShopItem(
            id = "blu_bold_k22",
            name = "BLU Bold k22",
            category = "Phone & Electronics",
            subtitle = "For people who are casual",
            priceCents = 12000L,
            displayPrice = "120€",
            originalPrice = "290€",
            cryptoPrice = "0.0013 BTC",
            yuanPrice = "938 ¥",
            accentColor = Color(0xFF334155),
            badge = "58% OFF",
            variants = listOf("Midnight Blue"),
            specs = "Lightweight everyday companion • All-day battery"
        )
    )

    val all: List<ShopItem> = coolestItems + phoneDeals
}
