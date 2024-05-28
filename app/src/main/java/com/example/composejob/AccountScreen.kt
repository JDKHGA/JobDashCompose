package com.example.composejob

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable

fun AccountScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Filled.AccountCircle,
                contentDescription = "Account",
                modifier = Modifier.size (100.dp)
            )
            Text(
                text = "Account Details",
                style = MaterialTheme.typography.headlineSmall ,
                modifier = Modifier.padding(top = 16.dp)
            )
            Text(
                text = "Username: johndoe",
                style = MaterialTheme.typography.displaySmall ,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                text = "Email: johndoe@example.com",
                style = MaterialTheme.typography.displaySmall ,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}


