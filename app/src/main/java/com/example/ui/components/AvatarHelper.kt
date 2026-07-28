package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object AvatarColors {
    val gradients = listOf(
        Brush.linearGradient(listOf(Color(0xFF4F46E5), Color(0xFF06B6D4))), // Indigo - Cyan
        Brush.linearGradient(listOf(Color(0xFF0D9488), Color(0xFF10B981))), // Teal - Emerald
        Brush.linearGradient(listOf(Color(0xFFD97706), Color(0xFFF59E0B))), // Amber
        Brush.linearGradient(listOf(Color(0xFFE11D48), Color(0xFFF43F5E))), // Rose
        Brush.linearGradient(listOf(Color(0xFF7C3AED), Color(0xFFA855F7))), // Purple
        Brush.linearGradient(listOf(Color(0xFF2563EB), Color(0xFF3B82F6))), // Blue
        Brush.linearGradient(listOf(Color(0xFF059669), Color(0xFF34D399))), // Green
        Brush.linearGradient(listOf(Color(0xFFDB2777), Color(0xFFEC4899))), // Pink
        Brush.linearGradient(listOf(Color(0xFFEA580C), Color(0xFFFB923C))), // Orange
        Brush.linearGradient(listOf(Color(0xFF4338CA), Color(0xFF6366F1)))  // Deep Indigo
    )

    fun getGradient(index: Int): Brush {
        return gradients[index.coerceIn(0, gradients.lastIndex)]
    }
}

@Composable
fun StudentAvatar(
    name: String,
    colorIndex: Int,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    showBorder: Boolean = false
) {
    val initials = name.trim().split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")
        .ifEmpty { "M" }

    val brush = AvatarColors.getGradient(colorIndex)

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .then(
                if (showBorder) Modifier.border(2.dp, MaterialTheme.colorScheme.primaryContainer, CircleShape)
                else Modifier
            )
            .background(brush),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.4).sp
        )
    }
}
