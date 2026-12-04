package com.example.data.catalog

import androidx.compose.ui.graphics.Color
import kotlin.math.absoluteValue

enum class BgPattern {
    GRADIENT, DOTS, GRID, STARS, WAVES, STRIPES, CONFETTI, CHALK, CIRCUIT, RINGS
}

data class BackgroundPreset(
    val id: Int,
    val name: String,
    val category: String,
    val color1: Color,
    val color2: Color,
    val accent: Color,
    val pattern: BgPattern,
    val darkSurface: Boolean
)

object BackgroundCatalog {
    val categories = listOf(
        "Mustard Vibes",
        "Gradient Mesh",
        "Cozy Lo-Fi",
        "Cyber Grid",
        "Starry Cosmos",
        "Retro Arcade",
        "Botanical",
        "Geometric Pop",
        "Ocean Waves",
        "Sunset Blvd",
        "Pixel Art",
        "Abstract Ink",
        "School Chalkboard",
        "Neon Tokyo",
        "Minimal Paper"
    )

    private val categoryAnchors = listOf(
        Triple(0xFFFFF4D2L, 0xFFF4B400L, 0xFF1D1912L),
        Triple(0xFFFDE68AL, 0xFFFCA5A5L, 0xFF7C3AEDL),
        Triple(0xFF2D241EL, 0xFF4A3728L, 0xFFFBBF24L),
        Triple(0xFF0F172AL, 0xFF1E1B4BL, 0xFF22D3EEL),
        Triple(0xFF090D16L, 0xFF1E1B4BL, 0xFFFDE047L),
        Triple(0xFF18181BL, 0xFF3B0764L, 0xFF4ADE80L),
        Triple(0xFFECFDF5L, 0xFFA7F3D0L, 0xFF065F46L),
        Triple(0xFFFFF1F2L, 0xFFFECDD3L, 0xFFE11D48L),
        Triple(0xFFE0F2FEL, 0xFF7DD3FCL, 0xFF0369A1L),
        Triple(0xFFFFEDD5L, 0xFFFDBA74L, 0xFFEA580CL),
        Triple(0xFF1E293BL, 0xFF334155L, 0xFF38BDF8L),
        Triple(0xFFFAF5FFL, 0xFFE9D5FFL, 0xFF6B21A8L),
        Triple(0xFF143326L, 0xFF1B4332L, 0xFFD8F3DCL),
        Triple(0xFF170B28L, 0xFF311042L, 0xFFF43F5EL),
        Triple(0xFFFFFBF0L, 0xFFF5EFE0L, 0xFF78716CL)
    )

    private val moodNames = listOf(
        "Dawn", "Spark", "Breeze", "Drift", "Glow", "Rush", "Echo", "Wave", "Bloom", "Horizon",
        "Orbit", "Prism", "Cloud", "Velvet", "Mint", "Zest", "Pulse", "Mirage", "Flash", "Canvas",
        "Tile", "Mosaic", "Sketch", "Beam", "Mist", "Tide", "Meadow", "Canyon", "Studio", "Apex"
    )

    val all: List<BackgroundPreset> by lazy {
        List(450) { idx ->
            val catIdx = idx / 30
            val subIdx = idx % 30
            val category = categories[catIdx]
            val anchor = categoryAnchors[catIdx]
            val isDark = catIdx in setOf(2, 3, 4, 5, 10, 12, 13)
            val c1 = shiftColor(Color(anchor.first), subIdx * 7)
            val c2 = shiftColor(Color(anchor.second), subIdx * 11)
            val acc = shiftColor(Color(anchor.third), subIdx * 13)
            val pattern = BgPattern.entries[(catIdx + subIdx) % BgPattern.entries.size]
            BackgroundPreset(
                id = idx,
                name = "${moodNames[subIdx]} • $category #${idx + 1}",
                category = category,
                color1 = c1,
                color2 = c2,
                accent = acc,
                pattern = pattern,
                darkSurface = isDark
            )
        }
    }

    private fun shiftColor(base: Color, step: Int): Color {
        val delta = ((step * 17) % 36 - 18) / 255f
        return Color(
            red = (base.red + delta).coerceIn(0.03f, 0.98f),
            green = (base.green + delta * 0.7f).coerceIn(0.03f, 0.98f),
            blue = (base.blue - delta * 0.5f).coerceIn(0.03f, 0.98f),
            alpha = 1f
        )
    }

    fun get(id: Int): BackgroundPreset = all[id.absoluteValue % all.size]
}
