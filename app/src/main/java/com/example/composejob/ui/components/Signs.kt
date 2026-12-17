package com.example.composejob.ui.components

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

/** How far a sheet's rounded top reaches over the sign above it. */
val SheetOverlap = 28.dp
val SheetShape = RoundedCornerShape(topStart = SheetOverlap, topEnd = SheetOverlap)

/** A painted shop sign: flat colour, with a big faint tool running off its edge. */
@Composable
fun Sign(
    color: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    iconSize: Dp = 230.dp,
    iconTilt: Float = -18f,
    content: @Composable BoxScope.() -> Unit
) {
    val background by animateColorAsState(color)
    Box(modifier.fillMaxWidth().background(background).clipToBounds()) {
        // Takes no space, so it never makes the sign taller
        Box(Modifier.matchParentSize()) {
            Icon(
                icon, null,
                Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = iconSize / 4)
                    .rotate(iconTilt)
                    .size(iconSize),
                tint = Color.White.copy(alpha = 0.15f)
            )
        }
        CompositionLocalProvider(LocalContentColor provides Color.White) { content() }
    }
}

/** A scrolling form on a sheet, under a painted sign with a headline. */
@Composable
fun SignFormScreen(
    color: Color,
    icon: ImageVector,
    title: String,
    text: String,
    onBack: (() -> Unit)?,
    content: @Composable ColumnScope.() -> Unit
) {
    PaintedStatusBar()
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())) {
            Sign(color, icon) {
                Column(
                    Modifier
                        .statusBarsPadding()
                        .padding(horizontal = ScreenMargin)
                        .padding(top = 6.dp, bottom = SheetOverlap + 24.dp)
                ) {
                    Box(Modifier.size(48.dp)) {
                        if (onBack != null) {
                            IconButton(onBack, Modifier.offset(x = (-12).dp)) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                            }
                        }
                    }
                    Text(
                        title,
                        Modifier.padding(top = 28.dp).widthIn(max = 320.dp),
                        style = MaterialTheme.typography.displayMedium
                    )
                    Text(
                        text,
                        Modifier.padding(top = 8.dp).widthIn(max = 300.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            Surface(
                Modifier.fillMaxWidth().offset(y = -SheetOverlap),
                shape = SheetShape,
                color = MaterialTheme.colorScheme.background
            ) {
                Column(
                    Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = ScreenMargin)
                        .padding(top = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    content = content
                )
            }
        }
    }
}

private var paintedScreens by mutableIntStateOf(0)

/** For a screen with a painted sign or photo behind the status bar, so its text is white. */
@Composable
fun PaintedStatusBar() {
    DisposableEffect(Unit) {
        paintedScreens++
        onDispose { paintedScreens-- }
    }
}

/** Keeps the status bar's text readable. Used once, around the whole app. */
@Composable
fun StatusBarText() {
    val window = LocalActivity.current?.window ?: return
    val view = LocalView.current
    val isDark = !isSystemInDarkTheme() && paintedScreens == 0
    LaunchedEffect(isDark) {
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = isDark
    }
}
