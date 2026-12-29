package com.avano.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ===== Brand palette =====
val Teal = Color(0xFF16C79A)
val TealDark = Color(0xFF0B8C6C)
val Blue = Color(0xFF4FB8FF)
val Pink = Color(0xFFFF7A9C)
val Amber = Color(0xFFFFC24B)
val Violet = Color(0xFF9B8CFF)
val Indigo = Color(0xFF6C7CFF)
val Cyan = Color(0xFF22D3EE)

// ===== Neutrals (light) =====
val LightBg = Color(0xFFF5F7FB)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE9EEF6)
val LightText = Color(0xFF10151C)
val LightOnVariant = Color(0xFF48566B)

// ===== Neutrals (dark) =====
val DarkBg = Color(0xFF0B0F14)
val DarkSurface = Color(0xFF141A22)
val DarkSurfaceVariant = Color(0xFF1E2732)
val DarkText = Color(0xFFEAF0F7)
val DarkOnVariant = Color(0xFF9FB0C3)

// ===== Signature gradients =====
fun brandGradient(): Brush = Brush.linearGradient(listOf(Teal, Cyan, Indigo))

fun heroGradient(dark: Boolean): Brush = Brush.linearGradient(
    listOf(
        if (dark) Color(0xFF0E7C66) else Teal,
        if (dark) Color(0xFF3A47C4) else Indigo
    )
)

fun progressGradient(): Brush = Brush.linearGradient(listOf(Teal, Blue))
fun scienceGradient(): Brush = Brush.linearGradient(listOf(Violet, Indigo, Blue))
fun dietGradient(): Brush = Brush.linearGradient(listOf(Amber, Pink))
fun adminGradient(): Brush = Brush.linearGradient(listOf(Pink, Violet))

fun accentGradient(hex: String): Brush {
    val c = runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(Teal)
    return Brush.linearGradient(listOf(c, c.copy(alpha = 0.55f)))
}
