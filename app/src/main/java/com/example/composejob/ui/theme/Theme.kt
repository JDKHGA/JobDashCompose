package com.example.composejob.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.composejob.data.ListingType

// Blue is for offered services and the app's own actions, vermilion for jobs that need doing.
val SignBlue = Color(0xFF0A5BD3)
val SignRed = Color(0xFFCF3A1B)
val StarYellow = Color(0xFFE9A800)

private val LightColors = lightColorScheme(
    primary = SignBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE9FF),
    onPrimaryContainer = Color(0xFF06327A),
    secondary = Color(0xFF454C57),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDDE9FF),
    onSecondaryContainer = Color(0xFF06327A),
    tertiary = SignRed,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE2D9),
    onTertiaryContainer = Color(0xFF7A1D08),
    background = Color.White,
    onBackground = Color(0xFF14181F),
    surface = Color.White,
    onSurface = Color(0xFF14181F),
    surfaceVariant = Color(0xFFF1F2F4),
    onSurfaceVariant = Color(0xFF565D69),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF7F7F8),
    surfaceContainer = Color(0xFFF1F2F4),
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color(0xFFE8EAED),
    outline = Color(0xFF8A919D),
    outlineVariant = Color(0xFFDFE2E6),
    error = Color(0xFFB3261E),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8FB8FF),
    onPrimary = Color(0xFF042658),
    primaryContainer = Color(0xFF12376F),
    onPrimaryContainer = Color(0xFFDDE9FF),
    secondary = Color(0xFFC2C8D2),
    onSecondary = Color(0xFF22272F),
    secondaryContainer = Color(0xFF12376F),
    onSecondaryContainer = Color(0xFFDDE9FF),
    tertiary = Color(0xFFFFA58D),
    onTertiary = Color(0xFF561203),
    tertiaryContainer = Color(0xFF6E200D),
    onTertiaryContainer = Color(0xFFFFE2D9),
    background = Color(0xFF111418),
    onBackground = Color(0xFFE9EBEE),
    surface = Color(0xFF111418),
    onSurface = Color(0xFFE9EBEE),
    surfaceVariant = Color(0xFF20252C),
    onSurfaceVariant = Color(0xFFADB4BF),
    surfaceContainerLowest = Color(0xFF0C0F12),
    surfaceContainerLow = Color(0xFF181C21),
    surfaceContainer = Color(0xFF1C2127),
    surfaceContainerHigh = Color(0xFF252B32),
    surfaceContainerHighest = Color(0xFF2F363F),
    outline = Color(0xFF7D8591),
    outlineVariant = Color(0xFF333A43),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun JobDashTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}

/** The colour of a painted header, with white on top. The same in light and dark. */
val ListingType.signColor: Color get() = if (this == ListingType.OFFER) SignBlue else SignRed

/** A listing type's colour for text on the app's background. */
@Composable
fun ListingType.textColor(): Color =
    if (this == ListingType.OFFER) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.tertiary

/** A listing type's background and text colours. */
@Composable
fun ListingType.containerColors(): Pair<Color, Color> = with(MaterialTheme.colorScheme) {
    if (this@containerColors == ListingType.OFFER) primaryContainer to onPrimaryContainer
    else tertiaryContainer to onTertiaryContainer
}
