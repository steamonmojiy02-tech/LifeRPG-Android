package com.liferpg.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val SlateBg = Color(0xFF0F172A)
val SlateCard = Color(0xFF1E293B)
val SlateBorder = Color(0xFF334155)
val VioletPrimary = Color(0xFF8B5CF6)
val StrOrange = Color(0xFFF97316)
val ChaPink = Color(0xFFEC4899)
val IntCyan = Color(0xFF06B6D4)
val EmeraldOk = Color(0xFF10B981)
val AmberGold = Color(0xFFF59E0B)

private val DarkScheme = darkColorScheme(
    primary = VioletPrimary,
    secondary = ChaPink,
    tertiary = IntCyan,
    background = SlateBg,
    surface = SlateCard,
    onPrimary = Color.White,
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF8FAFC)
)

@Composable
fun LifeRpgTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkScheme,
        content = content
    )
}
