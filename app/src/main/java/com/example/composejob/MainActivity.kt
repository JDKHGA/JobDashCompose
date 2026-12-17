package com.example.composejob

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.example.composejob.data.AccountRepository
import com.example.composejob.ui.App
import com.example.composejob.ui.theme.JobDashTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // A link only works once, so don't open it again when the screen is rebuilt
        if (savedInstanceState == null) openLink(intent)
        setContent { JobDashTheme { App() } }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openLink(intent)
    }

    private fun openLink(intent: Intent) {
        val link = intent.data ?: return
        lifecycleScope.launch { AccountRepository.openLink(link) }
    }
}
