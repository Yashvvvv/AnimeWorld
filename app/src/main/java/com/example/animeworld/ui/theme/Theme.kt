package com.example.animeworld.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

enum class ThemeStyle { System, Dynamic, Sakura, Midnight, Neon }

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40
)

private val SakuraLight = lightColorScheme(
    primary = SakuraPrimary,
    secondary = SakuraSecondary,
    tertiary = SakuraTertiary
)

private val SakuraDark = darkColorScheme(
    primary = SakuraSecondary,
    secondary = SakuraPrimary,
    tertiary = SakuraTertiary
)

private val MidnightLight = lightColorScheme(
    primary = MidnightPrimary,
    secondary = MidnightSecondary,
    tertiary = MidnightTertiary
)

private val MidnightDark = darkColorScheme(
    primary = MidnightSecondary,
    secondary = MidnightPrimary,
    tertiary = MidnightTertiary
)

private val NeonLight = lightColorScheme(
    primary = NeonPrimary,
    secondary = NeonSecondary,
    tertiary = NeonTertiary
)

private val NeonDark = darkColorScheme(
    primary = NeonSecondary,
    secondary = NeonPrimary,
    tertiary = NeonTertiary
)

@Composable
fun AnimeWorldTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeStyle: ThemeStyle = ThemeStyle.System,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when (themeStyle) {
        ThemeStyle.Dynamic -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
            if (darkTheme) DarkColorScheme else LightColorScheme
        }
        ThemeStyle.Sakura -> if (darkTheme) SakuraDark else SakuraLight
        ThemeStyle.Midnight -> if (darkTheme) MidnightDark else MidnightLight
        ThemeStyle.Neon -> if (darkTheme) NeonDark else NeonLight
        ThemeStyle.System -> if (darkTheme) DarkColorScheme else LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}