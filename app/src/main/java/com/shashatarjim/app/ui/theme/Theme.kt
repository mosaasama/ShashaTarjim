package com.shashatarjim.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val TealPrimary = Color(0xFF14B8A6)
val TealDark = Color(0xFF0D9488)
val TealDeep = Color(0xFF0B3D38)
val TealLight = Color(0xFF5EEAD4)

val AmberSlang = Color(0xFFF59E0B)
val AmberSlangLight = Color(0xFFFDE68A)
val AmberSlangBgDark = Color(0xFF3B2506)

val DarkBg = Color(0xFF090F1B)
val DarkSurface = Color(0xFF111A2B)
val DarkSurfaceVariant = Color(0xFF19243A)
val DarkOutline = Color(0xFF26344F)

val LightBg = Color(0xFFF3F7F6)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE6F0EE)
val LightOutline = Color(0xFFC5D6D2)

private val ShashaDarkColors = darkColorScheme(
    primary = TealPrimary,
    onPrimary = Color(0xFF04221F),
    primaryContainer = TealDeep,
    onPrimaryContainer = TealLight,
    secondary = AmberSlang,
    onSecondary = Color(0xFF2A1800),
    secondaryContainer = AmberSlangBgDark,
    onSecondaryContainer = AmberSlangLight,
    background = DarkBg,
    onBackground = Color(0xFFF1F5F9),
    surface = DarkSurface,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = DarkOutline
)

private val ShashaLightColors = lightColorScheme(
    primary = TealDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCFBF1),
    onPrimaryContainer = Color(0xFF0F3F3A),
    secondary = Color(0xFFD97706),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    background = LightBg,
    onBackground = Color(0xFF0F172A),
    surface = LightSurface,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = Color(0xFF475569),
    outline = LightOutline
)

@Composable
fun ShashaTarjimTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) ShashaDarkColors else ShashaLightColors,
        content = content
    )
}
