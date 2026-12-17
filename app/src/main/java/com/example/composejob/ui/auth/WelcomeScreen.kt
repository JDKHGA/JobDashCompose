package com.example.composejob.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Plumbing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.composejob.ui.components.MainButton
import com.example.composejob.ui.components.PaintedStatusBar
import com.example.composejob.ui.components.ScreenMargin
import com.example.composejob.ui.components.SecondButton
import com.example.composejob.ui.components.Sign
import com.example.composejob.ui.theme.JobDashTheme
import com.example.composejob.ui.theme.SignBlue
import com.example.composejob.ui.theme.SignRed

/** Two painted signs, one for each reason to use the app. */
@Composable
fun WelcomeScreen(onSignUp: () -> Unit, onLogIn: () -> Unit) {
    PaintedStatusBar()
    Column(Modifier.fillMaxSize()) {
        Sign(SignBlue, Icons.Filled.Plumbing, Modifier.weight(1.2f), iconSize = 290.dp) {
            Text(
                "JobDash",
                Modifier.statusBarsPadding().padding(horizontal = ScreenMargin, vertical = 16.dp),
                style = MaterialTheme.typography.titleLarge
            )
            Headline("Need a job done?", "Find plumbers, tailors, cleaners and more in your city.")
        }
        Sign(
            SignRed, Icons.Filled.ContentCut, Modifier.weight(1f), iconSize = 270.dp, iconTilt = 24f
        ) {
            Headline("Looking for work?", "Offer your skills, or apply to jobs people have posted.")
        }
        Column(
            Modifier
                .navigationBarsPadding()
                .padding(horizontal = ScreenMargin, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MainButton("Create an account", onSignUp)
            SecondButton("Log in", onLogIn)
        }
    }
}

@Composable
private fun BoxScope.Headline(title: String, text: String) {
    Column(
        Modifier.align(Alignment.BottomStart).padding(ScreenMargin).padding(bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(title, Modifier.widthIn(max = 300.dp), style = MaterialTheme.typography.displayMedium)
        Text(text, Modifier.widthIn(max = 290.dp), style = MaterialTheme.typography.bodyLarge)
    }
}

@Preview
@Composable
private fun WelcomePreview() = JobDashTheme { WelcomeScreen({}, {}) }
