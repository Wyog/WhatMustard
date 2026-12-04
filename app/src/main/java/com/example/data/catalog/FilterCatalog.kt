package com.example.data.catalog

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorMatrix

data class FilterPreset(
    val id: Int,
    val name: String,
    val category: String,
    val contrast: Float,
    val saturation: Float,
    val brightness: Float,
    val tintColor: Color,
    val tintAlpha: Float,
    val hueShiftDegrees: Float
) {
    fun toColorMatrix(): ColorMatrix {
        val cm = ColorMatrix()
        cm.setToSaturation(saturation)
        val c = contrast
        val t = (1f - c) / 2f * 255f + brightness
        val contrastMatrix = ColorMatrix(
            floatArrayOf(
                c, 0f, 0f, 0f, t,
                0f, c, 0f, 0f, t,
                0f, 0f, c, 0f, t,
                0f, 0f, 0f, 1f, 0f
            )
        )
        cm.timesAssign(contrastMatrix)
        return cm
    }
}

object FilterCatalog {
    val categories = listOf(
        "Mustard Lab",
        "Retro Film",
        "Cyber Neon",
        "Pastel Dream",
        "Thermal & X-Ray",
        "Comic Pop",
        "Nature Tone",
        "Glitch FX",
        "Noir Cinema",
        "Golden Hour"
    )

    private val categoryPalettes = listOf(
        Color(0xFFF4B400),
        Color(0xFFD97706),
        Color(0xFF06B6D4),
        Color(0xFFF472B6),
        Color(0xFFEF4444),
        Color(0xFF8B5CF6),
        Color(0xFF10B981),
        Color(0xFFEC4899),
        Color(0xFF1F2937),
        Color(0xFFF59E0B)
    )

    private val adjectives = listOf(
        "Crisp", "Velvet", "Solar", "Neon", "Mellow", "Tangy", "Electric", "Dreamy", "Frost", "Amber",
        "Prism", "Hyper", "Vintage", "Lucid", "Chrome", "Bloom", "Spark", "Haze", "Pulse", "Aura",
        "Vapor", "Drift", "Glow", "Pop", "Ultra", "Soft", "Sharp", "Breeze", "Flame", "Zen"
    )

    val all: List<FilterPreset> by lazy {
        List(300) { idx ->
            val catIdx = idx / 30
            val subIdx = idx % 30
            val category = categories[catIdx]
            val baseColor = categoryPalettes[catIdx]
            val contrast = when (catIdx) {
                4, 8 -> 1.15f + (subIdx % 10) * 0.04f
                3, 9 -> 0.90f + (subIdx % 8) * 0.03f
                else -> 0.95f + (subIdx % 10) * 0.035f
            }
            val saturation = when (catIdx) {
                8 -> (subIdx % 5) * 0.08f
                2, 5, 7 -> 1.25f + (subIdx % 10) * 0.06f
                3 -> 0.75f + (subIdx % 8) * 0.04f
                else -> 0.85f + (subIdx % 12) * 0.05f
            }
            val brightness = -14f + (subIdx % 15) * 2.2f
            val tintAlpha = 0.08f + (subIdx % 10) * 0.025f
            FilterPreset(
                id = idx,
                name = "${adjectives[subIdx]} ${category.substringBefore(" ")} #${idx + 1}",
                category = category,
                contrast = contrast,
                saturation = saturation,
                brightness = brightness,
                tintColor = baseColor,
                tintAlpha = tintAlpha,
                hueShiftDegrees = (subIdx * 12f) % 360f
            )
        }
    }

    fun get(id: Int): FilterPreset = all[id.coerceIn(0, all.lastIndex)]
}
