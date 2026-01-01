package com.example.composejob.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.composejob.R
import com.example.composejob.ui.theme.DarkSlateBlue
import com.example.composejob.ui.theme.BlueGray
import com.example.composejob.ui.theme.Green

private val DarkColorScheme = darkColorScheme(
    primary = DarkSlateBlue,
    secondary = BlueGray,
    tertiary = Green
)

private val LightColorScheme = lightColorScheme(
    primary = DarkSlateBlue,
    secondary = BlueGray,
    tertiary = Green
)

val Mako = FontFamily(
    Font(R.font.mako_regular, FontWeight.Normal)
)

// Define your custom typography
val CustomTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = Mako,
        fontWeight = FontWeight.Normal,
        fontSize = 30.sp
    ),
    // Add other text styles as needed
)

@Composable
fun ComposeJobTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = CustomTypography,
        content = content
    )


}