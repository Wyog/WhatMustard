package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.AvatarConfig
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object AvatarOptions {
    val styles = listOf("mii" to "Mii Classic", "chibi" to "Chibi Clay", "pixel" to "Pixel Retro", "cyber" to "Cyber Neon")
    val skinColors = listOf("#FFE0BD", "#FAD4B8", "#E5B887", "#C68642", "#8D5524", "#5C381C", "#BCE7FD", "#D8B4FE")
    val hairColors = listOf("#1D1912", "#4A2C2A", "#D97706", "#F4B400", "#DC2626", "#2563EB", "#EC4899", "#E5E7EB")
    val outfitColors = listOf("#F4B400", "#FF5A36", "#14B8A6", "#8B5CF6", "#3B82F6", "#10B981", "#EC4899", "#1D1912")
    val hairNames = listOf("Smooth", "Spiky", "Bob Cut", "Curly Puff", "Long Wavy", "Mohawk", "Twin Buns", "Side Sweep", "Braids", "Messy")
    val eyeNames = listOf("Classic", "Wink", "Starry", "Chill", "Happy", "Anime", "Sharp", "Visor")
    val mouthNames = listOf("Smile", "Big Grin", "Smirk", "Cat :3", "Surprised", "Playful", "Zen", "Mustache")
    val accessoryNames = listOf("None", "Shades", "Beanie", "Headset", "Crown", "Blush", "Cat Ears", "Mustard Cap")
}

fun parseHexColor(hex: String, fallback: Color = Color(0xFFF4B400)): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (_: Exception) {
    fallback
}

@Composable
fun AvatarCanvas(
    config: AvatarConfig,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier,
    ringColor: Color? = null
) {
    val skin = parseHexColor(config.skinHex, Color(0xFFFAD4B8))
    val hair = parseHexColor(config.hairHex, Color(0xFF2C1B18))
    val outfit = parseHexColor(config.outfitHex, Color(0xFFF4B400))

    Box(
        modifier = modifier
            .size(size)
            .clip(if (config.style == "pixel") RoundedCornerShape(12.dp) else CircleShape)
            .background(outfit.copy(alpha = 0.22f))
            .then(
                if (ringColor != null) Modifier.border(2.dp, ringColor, if (config.style == "pixel") RoundedCornerShape(12.dp) else CircleShape)
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h * 0.52f
            val headR = w * 0.30f

            // Outfit shoulders
            drawOval(
                color = outfit,
                topLeft = Offset(cx - w * 0.36f, h * 0.72f),
                size = Size(w * 0.72f, h * 0.42f)
            )

            // Cyber neon aura
            if (config.style == "cyber") {
                drawCircle(
                    color = Color(0xFF22D3EE).copy(alpha = 0.28f),
                    radius = headR * 1.25f,
                    center = Offset(cx, cy)
                )
            }

            // Back hair for long/bob/buns
            val hairStyle = config.hairStyle.toInt()
            if (hairStyle == 2 || hairStyle == 4 || hairStyle == 8) {
                drawOval(
                    color = hair,
                    topLeft = Offset(cx - headR * 1.18f, cy - headR * 0.95f),
                    size = Size(headR * 2.36f, headR * 2.3f)
                )
            } else if (hairStyle == 3) {
                drawCircle(color = hair, radius = headR * 1.24f, center = Offset(cx, cy - headR * 0.2f))
            } else if (hairStyle == 6) {
                drawCircle(color = hair, radius = headR * 0.46f, center = Offset(cx - headR * 0.9f, cy - headR * 0.85f))
                drawCircle(color = hair, radius = headR * 0.46f, center = Offset(cx + headR * 0.9f, cy - headR * 0.85f))
            }

            // Ears
            drawCircle(color = skin, radius = headR * 0.22f, center = Offset(cx - headR * 0.95f, cy + headR * 0.05f))
            drawCircle(color = skin, radius = headR * 0.22f, center = Offset(cx + headR * 0.95f, cy + headR * 0.05f))

            // Head (pixel square vs rounded chibi vs classic Mii oval)
            when (config.style) {
                "pixel" -> drawRoundRect(
                    color = skin,
                    topLeft = Offset(cx - headR, cy - headR),
                    size = Size(headR * 2f, headR * 1.95f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                )
                "chibi" -> drawOval(
                    color = skin,
                    topLeft = Offset(cx - headR * 1.08f, cy - headR * 0.96f),
                    size = Size(headR * 2.16f, headR * 1.92f)
                )
                else -> drawOval(
                    color = skin,
                    topLeft = Offset(cx - headR * 0.96f, cy - headR * 1.02f),
                    size = Size(headR * 1.92f, headR * 2.04f)
                )
            }

            // Front Hair
            drawHair(hairStyle, hair, cx, cy, headR)

            // Eyes
            drawEyes(config.eyeStyle.toInt(), cx, cy, headR, config.style)

            // Mouth
            drawMouth(config.mouthStyle.toInt(), cx, cy, headR)

            // Accessory
            drawAccessory(config.accessory.toInt(), cx, cy, headR, outfit)
        }
    }
}

private fun DrawScope.drawHair(style: Int, hair: Color, cx: Float, cy: Float, r: Float) {
    when (style) {
        0 -> Unit // Smooth/bald
        1 -> { // Spiky
            val path = Path().apply {
                moveTo(cx - r * 0.95f, cy - r * 0.3f)
                lineTo(cx - r * 0.7f, cy - r * 1.25f)
                lineTo(cx - r * 0.25f, cy - r * 0.9f)
                lineTo(cx, cy - r * 1.4f)
                lineTo(cx + r * 0.35f, cy - r * 0.95f)
                lineTo(cx + r * 0.8f, cy - r * 1.22f)
                lineTo(cx + r * 0.95f, cy - r * 0.3f)
                close()
            }
            drawPath(path, hair)
        }
        5 -> { // Mohawk
            drawRoundRect(
                color = hair,
                topLeft = Offset(cx - r * 0.25f, cy - r * 1.48f),
                size = Size(r * 0.5f, r * 0.9f),
                cornerRadius = CornerRadius(r * 0.2f, r * 0.2f)
            )
        }
        7 -> { // Side sweep
            drawArc(
                color = hair,
                startAngle = 175f,
                sweepAngle = 190f,
                useCenter = true,
                topLeft = Offset(cx - r * 1.02f, cy - r * 1.15f),
                size = Size(r * 2.04f, r * 1.35f)
            )
        }
        9 -> { // Messy fringe
            for (i in -2..2) {
                drawCircle(color = hair, radius = r * 0.34f, center = Offset(cx + i * r * 0.36f, cy - r * 0.85f))
            }
        }
        else -> {
            drawArc(
                color = hair,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - r * 1.02f, cy - r * 1.08f),
                size = Size(r * 2.04f, r * 1.12f)
            )
        }
    }
}

private fun DrawScope.drawEyes(style: Int, cx: Float, cy: Float, r: Float, avatarStyle: String) {
    val eyeY = cy - r * 0.08f
    val eyeOffset = r * 0.42f
    val ink = if (avatarStyle == "cyber") Color(0xFF06B6D4) else Color(0xFF1D1912)
    val eyeR = r * 0.14f

    when (style) {
        1 -> { // Wink
            drawCircle(ink, eyeR, Offset(cx - eyeOffset, eyeY))
            drawArc(
                color = ink,
                startAngle = 190f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(cx + eyeOffset - eyeR, eyeY - eyeR * 0.6f),
                size = Size(eyeR * 2f, eyeR * 1.4f),
                style = Stroke(width = r * 0.09f, cap = StrokeCap.Round)
            )
        }
        2 -> { // Starry
            drawCircle(ink, eyeR * 1.25f, Offset(cx - eyeOffset, eyeY))
            drawCircle(ink, eyeR * 1.25f, Offset(cx + eyeOffset, eyeY))
            drawCircle(Color.White, eyeR * 0.45f, Offset(cx - eyeOffset - eyeR * 0.3f, eyeY - eyeR * 0.3f))
            drawCircle(Color.White, eyeR * 0.45f, Offset(cx + eyeOffset - eyeR * 0.3f, eyeY - eyeR * 0.3f))
        }
        4 -> { // Happy arcs
            listOf(-eyeOffset, eyeOffset).forEach { dx ->
                drawArc(
                    color = ink,
                    startAngle = 190f,
                    sweepAngle = 160f,
                    useCenter = false,
                    topLeft = Offset(cx + dx - eyeR * 1.1f, eyeY - eyeR * 0.6f),
                    size = Size(eyeR * 2.2f, eyeR * 1.4f),
                    style = Stroke(width = r * 0.1f, cap = StrokeCap.Round)
                )
            }
        }
        7 -> { // Cyber visor
            drawRoundRect(
                color = Color(0xFF0EA5E9),
                topLeft = Offset(cx - r * 0.78f, eyeY - eyeR * 1.2f),
                size = Size(r * 1.56f, eyeR * 2.4f),
                cornerRadius = CornerRadius(eyeR, eyeR)
            )
        }
        else -> {
            drawCircle(ink, eyeR, Offset(cx - eyeOffset, eyeY))
            drawCircle(ink, eyeR, Offset(cx + eyeOffset, eyeY))
            drawCircle(Color.White, eyeR * 0.35f, Offset(cx - eyeOffset - eyeR * 0.25f, eyeY - eyeR * 0.25f))
            drawCircle(Color.White, eyeR * 0.35f, Offset(cx + eyeOffset - eyeR * 0.25f, eyeY - eyeR * 0.25f))
        }
    }
}

private fun DrawScope.drawMouth(style: Int, cx: Float, cy: Float, r: Float) {
    val mouthY = cy + r * 0.36f
    val ink = Color(0xFF1D1912)
    when (style) {
        1 -> { // Big grin
            drawArc(
                color = Color.White,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - r * 0.36f, mouthY - r * 0.16f),
                size = Size(r * 0.72f, r * 0.44f)
            )
            drawArc(
                color = ink,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - r * 0.36f, mouthY - r * 0.16f),
                size = Size(r * 0.72f, r * 0.44f),
                style = Stroke(width = r * 0.07f)
            )
        }
        3 -> { // Cat :3
            drawArc(
                color = ink,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.26f, mouthY - r * 0.08f),
                size = Size(r * 0.26f, r * 0.22f),
                style = Stroke(width = r * 0.08f, cap = StrokeCap.Round)
            )
            drawArc(
                color = ink,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(cx, mouthY - r * 0.08f),
                size = Size(r * 0.26f, r * 0.22f),
                style = Stroke(width = r * 0.08f, cap = StrokeCap.Round)
            )
        }
        4 -> { // Surprised O
            drawCircle(color = Color(0xFFFF5A36), radius = r * 0.15f, center = Offset(cx, mouthY + r * 0.04f))
        }
        6 -> { // Zen line
            drawLine(
                color = ink,
                start = Offset(cx - r * 0.24f, mouthY + r * 0.04f),
                end = Offset(cx + r * 0.24f, mouthY + r * 0.04f),
                strokeWidth = r * 0.08f,
                cap = StrokeCap.Round
            )
        }
        else -> {
            drawArc(
                color = ink,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.32f, mouthY - r * 0.18f),
                size = Size(r * 0.64f, r * 0.38f),
                style = Stroke(width = r * 0.09f, cap = StrokeCap.Round)
            )
        }
    }
}

private fun DrawScope.drawAccessory(acc: Int, cx: Float, cy: Float, r: Float, outfit: Color) {
    when (acc) {
        1 -> { // Sunglasses
            val eyeY = cy - r * 0.12f
            drawRoundRect(
                color = Color(0xFF1D1912),
                topLeft = Offset(cx - r * 0.78f, eyeY - r * 0.2f),
                size = Size(r * 0.68f, r * 0.42f),
                cornerRadius = CornerRadius(r * 0.12f, r * 0.12f)
            )
            drawRoundRect(
                color = Color(0xFF1D1912),
                topLeft = Offset(cx + r * 0.10f, eyeY - r * 0.2f),
                size = Size(r * 0.68f, r * 0.42f),
                cornerRadius = CornerRadius(r * 0.12f, r * 0.12f)
            )
            drawLine(Color(0xFF1D1912), Offset(cx - r * 0.12f, eyeY), Offset(cx + r * 0.12f, eyeY), r * 0.08f)
        }
        2 -> { // Cozy Beanie
            drawArc(
                color = outfit,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - r * 1.05f, cy - r * 1.38f),
                size = Size(r * 2.1f, r * 1.3f)
            )
            drawCircle(color = outfit, radius = r * 0.22f, center = Offset(cx, cy - r * 1.45f))
        }
        3 -> { // Headphones
            drawArc(
                color = Color(0xFF1D1912),
                startAngle = 185f,
                sweepAngle = 170f,
                useCenter = false,
                topLeft = Offset(cx - r * 1.15f, cy - r * 1.15f),
                size = Size(r * 2.3f, r * 2.1f),
                style = Stroke(width = r * 0.14f)
            )
            drawRoundRect(Color(0xFFFF5A36), Offset(cx - r * 1.25f, cy - r * 0.25f), Size(r * 0.28f, r * 0.62f), CornerRadius(r * 0.1f, r * 0.1f))
            drawRoundRect(Color(0xFFFF5A36), Offset(cx + r * 0.97f, cy - r * 0.25f), Size(r * 0.28f, r * 0.62f), CornerRadius(r * 0.1f, r * 0.1f))
        }
        4 -> { // Crown
            val crown = Path().apply {
                moveTo(cx - r * 0.55f, cy - r * 0.95f)
                lineTo(cx - r * 0.62f, cy - r * 1.48f)
                lineTo(cx - r * 0.22f, cy - r * 1.18f)
                lineTo(cx, cy - r * 1.56f)
                lineTo(cx + r * 0.22f, cy - r * 1.18f)
                lineTo(cx + r * 0.62f, cy - r * 1.48f)
                lineTo(cx + r * 0.55f, cy - r * 0.95f)
                close()
            }
            drawPath(crown, Color(0xFFF4B400))
        }
        5 -> { // Rosy blush
            drawCircle(Color(0xFFFF6B8B).copy(alpha = 0.45f), r * 0.18f, Offset(cx - r * 0.56f, cy + r * 0.2f))
            drawCircle(Color(0xFFFF6B8B).copy(alpha = 0.45f), r * 0.18f, Offset(cx + r * 0.56f, cy + r * 0.2f))
        }
        6 -> { // Cat ears
            val leftEar = Path().apply {
                moveTo(cx - r * 0.85f, cy - r * 0.72f)
                lineTo(cx - r * 0.75f, cy - r * 1.45f)
                lineTo(cx - r * 0.25f, cy - r * 0.98f)
                close()
            }
            val rightEar = Path().apply {
                moveTo(cx + r * 0.85f, cy - r * 0.72f)
                lineTo(cx + r * 0.75f, cy - r * 1.45f)
                lineTo(cx + r * 0.25f, cy - r * 0.98f)
                close()
            }
            drawPath(leftEar, Color(0xFF1D1912))
            drawPath(rightEar, Color(0xFF1D1912))
        }
        7 -> { // Mustard Cap
            drawArc(
                color = Color(0xFFF4B400),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - r * 1.05f, cy - r * 1.25f),
                size = Size(r * 2.1f, r * 1.05f)
            )
            drawRoundRect(
                color = Color(0xFFC28200),
                topLeft = Offset(cx - r * 0.4f, cy - r * 0.82f),
                size = Size(r * 1.45f, r * 0.22f),
                cornerRadius = CornerRadius(r * 0.1f, r * 0.1f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AvatarCustomizerPanel(
    config: AvatarConfig,
    onChange: (AvatarConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            AvatarCanvas(config = config, size = 104.dp, ringColor = MaterialTheme.colorScheme.primary)
        }

        Text("Avatar Style", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AvatarOptions.styles.forEach { (id, label) ->
                FilterChip(
                    selected = config.style == id,
                    onClick = { onChange(config.copy(style = id)) },
                    label = { Text(label) },
                    modifier = Modifier.testTag("avatar_style_$id")
                )
            }
        }

        Text("Skin Tone", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AvatarOptions.skinColors.forEach { hex ->
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(parseHexColor(hex))
                        .border(
                            width = if (config.skinHex == hex) 3.dp else 1.dp,
                            color = if (config.skinHex == hex) MaterialTheme.colorScheme.onSurface else Color.Gray.copy(0.4f),
                            shape = CircleShape
                        )
                        .clickable { onChange(config.copy(skinHex = hex)) }
                )
            }
        }

        Text("Hair & Outfit Colors", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AvatarOptions.hairColors.forEach { hex ->
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(parseHexColor(hex))
                        .border(
                            width = if (config.hairHex == hex) 3.dp else 1.dp,
                            color = if (config.hairHex == hex) MaterialTheme.colorScheme.primary else Color.Gray.copy(0.4f),
                            shape = CircleShape
                        )
                        .clickable { onChange(config.copy(hairHex = hex)) }
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AvatarOptions.outfitColors.forEach { hex ->
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(parseHexColor(hex))
                        .border(
                            width = if (config.outfitHex == hex) 3.dp else 1.dp,
                            color = if (config.outfitHex == hex) MaterialTheme.colorScheme.onSurface else Color.Gray.copy(0.4f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onChange(config.copy(outfitHex = hex)) }
                )
            }
        }

        Text("Hair: ${AvatarOptions.hairNames[config.hairStyle.toInt().coerceIn(0, 9)]}", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AvatarOptions.hairNames.forEachIndexed { idx, name ->
                FilterChip(
                    selected = config.hairStyle.toInt() == idx,
                    onClick = { onChange(config.copy(hairStyle = idx.toLong())) },
                    label = { Text(name) }
                )
            }
        }

        Text("Eyes & Expression", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AvatarOptions.eyeNames.forEachIndexed { idx, name ->
                FilterChip(
                    selected = config.eyeStyle.toInt() == idx,
                    onClick = { onChange(config.copy(eyeStyle = idx.toLong())) },
                    label = { Text(name) }
                )
            }
        }

        Text("Mouth", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AvatarOptions.mouthNames.forEachIndexed { idx, name ->
                FilterChip(
                    selected = config.mouthStyle.toInt() == idx,
                    onClick = { onChange(config.copy(mouthStyle = idx.toLong())) },
                    label = { Text(name) }
                )
            }
        }

        Text("Accessories", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AvatarOptions.accessoryNames.forEachIndexed { idx, name ->
                FilterChip(
                    selected = config.accessory.toInt() == idx,
                    onClick = { onChange(config.copy(accessory = idx.toLong())) },
                    label = { Text(name) }
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
    }
}
