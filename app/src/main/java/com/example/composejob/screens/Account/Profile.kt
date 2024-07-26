package com.example.composejob.screens.Account

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.composejob.ui.theme.DarkSlateBlue
import com.example.composejob.ui.theme.LightGray
import com.example.composejob.ui.theme.Mako
import com.example.composejob.ui.theme.PaleBlue

// ... (Rest of your code from the previous example)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(color = PaleBlue)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = White)
        ) {
            ProfileHeader(navController)
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(profileOptions) { option ->
                    ProfileOptionCard(option.text, navController)
                }
            }
        }
    }
}

@Composable
fun ProfileHeader(navController: NavController) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            IconButton(
                onClick = { navController.popBackStack() } // Navigate back
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = DarkSlateBlue // Replace with your desired color
                )
            }
            Spacer(modifier = Modifier.width(20.dp))
            Text(
                text = "My Profile",
                fontSize = 24.sp,
                fontWeight = FontWeight.Light,
                style = TextStyle(fontFamily = Mako),
                color = DarkSlateBlue,
            )
        }
    }
}

@Composable
fun ProfileOptionCard(text: String, navController: NavController) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(5.dp),
        colors = CardDefaults.cardColors(
            containerColor = LightGray
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clickable {
                    when (text) {
                        "Identity Details" -> navController.navigate("identityDetails")
                        "Payment Account Details" -> navController.navigate("paymentDetails")
                        "Location Settings" -> navController.navigate("locationSettings")
                        "Username & Email Settings" -> navController.navigate("usernameEmailSettings")
                        "Password Settings" -> navController.navigate("passwordSettings")
                    }
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = TextStyle(fontFamily = Mako),
                color = Color.Black
            )
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                imageVector = Icons.Default.ArrowForwardIos,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

data class ProfileOption(val text: String)

val profileOptions = listOf(
    ProfileOption("Identity Details"),
    ProfileOption("Payment Account Details"),
    ProfileOption("Location Settings"),
    ProfileOption("Username & Email Settings"),
    ProfileOption("Password Settings"),
)