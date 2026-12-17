package com.example.composejob.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.composejob.R

@OptIn(ExperimentalTextApi::class)
private fun archivo(weight: FontWeight, width: Float) = Font(
    R.font.archivo,
    weight = weight,
    variationSettings = FontVariation.Settings(
        FontVariation.weight(weight.weight),
        FontVariation.width(width)
    )
)

private val Text = FontFamily(
    archivo(FontWeight.Normal, 100f),
    archivo(FontWeight.Medium, 100f),
    archivo(FontWeight.SemiBold, 100f),
    archivo(FontWeight.Bold, 100f)
)

// Wide and heavy, like a painted shop sign
private val Display = FontFamily(
    archivo(FontWeight.Bold, 112f),
    archivo(FontWeight.ExtraBold, 118f)
)

private fun display(size: Int, line: Int, weight: FontWeight = FontWeight.ExtraBold) = TextStyle(
    fontFamily = Display, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp,
    letterSpacing = (-0.3).sp
)

private fun text(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = Text, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp
)

val AppTypography = Typography(
    displayLarge = display(44, 46),
    displayMedium = display(36, 40),
    displaySmall = display(32, 36),
    headlineLarge = display(30, 34),
    headlineMedium = display(26, 31),
    headlineSmall = display(22, 27),
    titleLarge = display(20, 25, FontWeight.Bold),
    titleMedium = text(16, 22, FontWeight.SemiBold),
    titleSmall = text(14, 20, FontWeight.SemiBold),
    bodyLarge = text(16, 24),
    bodyMedium = text(14, 20),
    bodySmall = text(13, 18),
    labelLarge = text(15, 20, FontWeight.SemiBold),
    labelMedium = text(13, 18, FontWeight.Medium),
    labelSmall = text(12, 16, FontWeight.Medium)
)
