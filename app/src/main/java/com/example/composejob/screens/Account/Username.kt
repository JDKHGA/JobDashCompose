package com.example.composejob.screens.Account

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.composejob.firebase.FirebaseAuthManager
import com.example.composejob.ui.theme.DarkSlateBlue
import com.example.composejob.ui.theme.PaleBlue
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsernameSettings(navController: NavController) {
    var firstname by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var updateStatus by remember { mutableStateOf("") }
    val context = LocalContext.current
    val firebaseAuthManager = FirebaseAuthManager(context)
    val coroutineScope = rememberCoroutineScope()

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(color = PaleBlue)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            UsernameSettingsHeader()
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn {
                item {
                    TextField(
                        value = firstname,
                        onValueChange = { firstname = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Username", fontSize = 10.sp) },
                        colors = TextFieldDefaults.textFieldColors(
                            disabledTextColor = Color.Gray,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            containerColor = Color.Transparent,
                            cursorColor = Color.Black,
                            focusedIndicatorColor = Color.Black,
                            unfocusedIndicatorColor = Color.Gray
                        ),
                        singleLine = true,
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "This will be your public name.",
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 8.dp),
                        fontWeight = FontWeight.Light,
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    TextField(
                        value = email,
                        onValueChange = { email = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Email", fontSize = 10.sp) },
                        colors = TextFieldDefaults.textFieldColors(
                            disabledTextColor = Color.Gray,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            containerColor = Color.Transparent,
                            cursorColor = Color.Black,
                            focusedIndicatorColor = Color.Black,
                            unfocusedIndicatorColor = Color.Gray
                        ),
                        singleLine = true,
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "You will use this email to always login",
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 8.dp),
                        fontWeight = FontWeight.Light,
                    )
                    Spacer(modifier = Modifier.height(30.dp))

                    ElevatedButton(
                        onClick = {
                            coroutineScope.launch {
                                firebaseAuthManager.updateUserProfile(firstname, email) { success, message ->
                                    updateStatus = message
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Update Username and Email", fontSize = 10.sp)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = updateStatus,
                        fontSize = 14.sp,
                        color = if (updateStatus.contains("successful")) Color.Green else Color.Red,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun UsernameSettingsHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        IconButton(
            onClick = { },
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = DarkSlateBlue
            )
        }

        Text(
            text = "Username & Email Settings",
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            color = DarkSlateBlue,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}
