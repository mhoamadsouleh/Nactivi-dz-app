package com.djezzy.app.ui.theme

import android.app.Activity
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ─── Djezzy Brand Colors ─────────────────────────────────────────────────────

val Purple900  = Color(0xFF1A0533)
val Purple800  = Color(0xFF2D0A52)
val Purple700  = Color(0xFF4A1080)
val Purple600  = Color(0xFF6B22B5)
val Purple500  = Color(0xFF8A2BE2)   // Main brand
val Purple400  = Color(0xFFA855F7)
val Purple300  = Color(0xFFC084FC)
val Purple200  = Color(0xFFE9D5FF)
val Purple100  = Color(0xFFF3E8FF)

val Pink500    = Color(0xFFEC4899)
val Pink400    = Color(0xFFF472B6)

val Cyan500    = Color(0xFF06B6D4)
val Cyan400    = Color(0xFF22D3EE)

val GreenAccent = Color(0xFF22C55E)
val RedAccent   = Color(0xFFEF4444)
val AmberAccent = Color(0xFFF59E0B)

val DarkBg      = Color(0xFF070712)
val DarkSurface = Color(0xFF0F0F23)
val DarkCard    = Color(0xFF16162E)
val DarkElevated= Color(0xFF1E1E3A)
val OnDark      = Color(0xFFF1F5F9)
val OnDarkMuted = Color(0xFF94A3B8)

// ─── Dark Color Scheme ────────────────────────────────────────────────────────

private val DarkColors = darkColorScheme(
    primary              = Purple500,
    onPrimary            = Color.White,
    primaryContainer     = Purple800,
    onPrimaryContainer   = Purple200,
    secondary            = Cyan500,
    onSecondary          = Color.White,
    secondaryContainer   = Color(0xFF083344),
    onSecondaryContainer = Cyan400,
    tertiary             = Pink500,
    onTertiary           = Color.White,
    background           = DarkBg,
    onBackground         = OnDark,
    surface              = DarkSurface,
    onSurface            = OnDark,
    surfaceVariant       = DarkCard,
    onSurfaceVariant     = OnDarkMuted,
    outline              = Color(0xFF334155),
    error                = RedAccent,
    onError              = Color.White,
)

@Composable
fun DjezzyTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor         = DarkBg.toArgb()
            window.navigationBarColor     = DarkBg.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }
    MaterialTheme(
        colorScheme = DarkColors,
        typography  = AppTypography,
        content     = content
    )
}
