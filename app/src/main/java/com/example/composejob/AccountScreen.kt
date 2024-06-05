package com.example.composejob

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.composejob.ui.theme.MyBlue
import com.example.composejob.ui.theme.e
import com.example.composejob.ui.theme.f
import com.example.composejob.ui.theme.m
import com.example.composejob.ui.theme.u
import com.example.composejob.ui.theme.Mako


@Preview
@Composable
fun AccountScreen() {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(color = u)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = White)
        ) {
            Header()
            Spacer(modifier = Modifier.height(10.dp))
            SectionTitle(title = "My Account")
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(accountOptions) { option ->
                    AccountOptionCard(icon = option.icon, text = option.text)
                }
            }
        }
    }
}

@Composable
fun Header() {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "JobDash",
            modifier = Modifier.padding(top = 20.dp),
            fontSize = 27.sp,
            fontWeight = FontWeight.Light,
            style = TextStyle(fontFamily = Mako),
            color = e,
        )
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        modifier = Modifier
            .padding(20.dp),
        fontSize = 25.sp,
        fontWeight = FontWeight.Light,
        style = TextStyle(fontFamily = Mako),
        color = Color.Black,
    )
}

@Composable
fun AccountOptionCard(icon: ImageVector, text: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = f
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(24.dp)
            )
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

data class AccountOption(val icon: ImageVector, val text: String)

val accountOptions = listOf(
    AccountOption(Icons.Default.Person, "Profile"),
    AccountOption(Icons.Default.RequestPage, "Job Requests"),
    AccountOption(Icons.Default.Person, "Job Orders"),
    AccountOption(Icons.Default.Policy, "Our Policies"),
    AccountOption(Icons.Default.Settings, "Settings"),
    AccountOption(Icons.Default.Feedback, "Reports / Feedback"),
    AccountOption(Icons.Default.Logout, "Logout")
)
