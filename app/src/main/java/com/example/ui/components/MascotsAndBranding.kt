package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class MascotType { MUSTY, JANIE, BOB }

@Composable
fun WhatmustardWmLogo(
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // Outer golden mustard border + inner rich mustard body
        drawRoundRect(
            color = Color(0xFFFFCA3A),
            topLeft = Offset.Zero,
            size = this.size,
            cornerRadius = CornerRadius(w * 0.22f, w * 0.22f)
        )
        drawRoundRect(
            color = Color(0xFFFFBB0F),
            topLeft = Offset(w * 0.06f, h * 0.06f),
            size = Size(w * 0.88f, h * 0.88f),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
        )
        // Creamy light-yellow handwritten W
        val wPath = Path().apply {
            moveTo(w * 0.09f, h * 0.26f)
            quadraticTo(w * 0.19f, h * 0.09f, w * 0.24f, h * 0.34f)
            lineTo(w * 0.26f, h * 0.68f)
            quadraticTo(w * 0.28f, h * 0.72f, w * 0.36f, h * 0.44f)
            lineTo(w * 0.44f, h * 0.25f)
            lineTo(w * 0.48f, h * 0.69f)
            quadraticTo(w * 0.50f, h * 0.72f, w * 0.58f, h * 0.45f)
            quadraticTo(w * 0.66f, h * 0.28f, w * 0.74f, h * 0.22f)
        }
        drawPath(
            path = wPath,
            color = Color(0xFFFFF8D6),
            style = Stroke(width = w * 0.095f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Coral-red lowercase m
        val mPath = Path().apply {
            moveTo(w * 0.59f, h * 0.71f)
            lineTo(w * 0.59f, h * 0.50f)
            quadraticTo(w * 0.65f, h * 0.34f, w * 0.72f, h * 0.49f)
            lineTo(w * 0.72f, h * 0.72f)
            moveTo(w * 0.72f, h * 0.51f)
            quadraticTo(w * 0.79f, h * 0.34f, w * 0.86f, h * 0.50f)
            lineTo(w * 0.88f, h * 0.71f)
        }
        drawPath(
            path = mPath,
            color = Color(0xFFFA3827),
            style = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun MascotCharacter(
    mascot: MascotType,
    size: Dp = 76.dp,
    modifier: Modifier = Modifier
) {
    val headColor = when (mascot) {
        MascotType.MUSTY -> Color(0xFFFF7A00)
        MascotType.JANIE -> Color(0xFF14C2D6)
        MascotType.BOB -> Color(0xFF7C3AED)
    }
    val limbColor = when (mascot) {
        MascotType.MUSTY -> Color(0xFFEF3E2E)
        MascotType.JANIE -> Color(0xFF14C2D6)
        MascotType.BOB -> Color(0xFF7C3AED)
    }
    val wingAccent = if (mascot == MascotType.JANIE) Color(0xFF16A34A) else limbColor

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.055f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Left arm
        rotate(degrees = -18f, pivot = Offset(w * 0.34f, h * 0.56f)) {
            drawOval(
                color = limbColor,
                topLeft = Offset(w * 0.14f, h * 0.50f),
                size = Size(w * 0.24f, h * 0.14f),
                style = stroke
            )
        }
        // Right waving arm
        rotate(degrees = -26f, pivot = Offset(w * 0.62f, h * 0.54f)) {
            drawOval(
                color = wingAccent,
                topLeft = Offset(w * 0.58f, h * 0.45f),
                size = Size(w * 0.28f, h * 0.13f),
                style = stroke
            )
        }
        // Left & Right legs
        rotate(degrees = 12f, pivot = Offset(w * 0.40f, h * 0.74f)) {
            drawOval(
                color = limbColor,
                topLeft = Offset(w * 0.31f, h * 0.71f),
                size = Size(w * 0.16f, h * 0.22f),
                style = stroke
            )
        }
        rotate(degrees = -24f, pivot = Offset(w * 0.58f, h * 0.74f)) {
            drawOval(
                color = limbColor,
                topLeft = Offset(w * 0.51f, h * 0.71f),
                size = Size(w * 0.16f, h * 0.22f),
                style = stroke
            )
        }
        // Torso
        drawOval(
            color = limbColor,
            topLeft = Offset(w * 0.37f, h * 0.46f),
            size = Size(w * 0.24f, h * 0.28f),
            style = stroke
        )
        // Round Head
        drawOval(
            color = headColor,
            topLeft = Offset(w * 0.25f, h * 0.08f),
            size = Size(w * 0.48f, h * 0.40f),
            style = stroke
        )
        // Two expressive vertical eyes
        drawLine(
            color = headColor,
            start = Offset(w * 0.42f, h * 0.20f),
            end = Offset(w * 0.43f, h * 0.34f),
            strokeWidth = w * 0.055f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = headColor,
            start = Offset(w * 0.55f, h * 0.20f),
            end = Offset(w * 0.56f, h * 0.34f),
            strokeWidth = w * 0.055f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun MascotSpeechCard(
    mascot: MascotType,
    name: String,
    roleTag: String,
    message: String,
    modifier: Modifier = Modifier
) {
    val accent = when (mascot) {
        MascotType.MUSTY -> Color(0xFFFF7A00)
        MascotType.JANIE -> Color(0xFF14B8A6)
        MascotType.BOB -> Color(0xFF7C3AED)
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.5.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                MascotCharacter(mascot = mascot, size = 66.dp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    Surface(
                        color = accent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = roleTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun RoleCheckmarkBadge(
    roleTag: String,
    badgeColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        modifier = modifier
    ) {
        Icon(
            imageVector = Icons.Default.Verified,
            contentDescription = "$roleTag Verified",
            tint = badgeColor,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = roleTag,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = badgeColor
        )
    }
}
