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
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.RequestPage
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.navigation.compose.rememberNavController
import com.example.composejob.ui.theme.DarkSlateBlue
import com.example.composejob.ui.theme.LightGray
import com.example.composejob.ui.theme.PaleBlue as PaleBlue1
import com.example.composejob.ui.theme.Mako as Mako1


@Composable
fun AccountScreen() {
    val navController = rememberNavController()


}
@Preview
@Composable
fun AccountScreenContent() {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(color = PaleBlue1)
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
                    AccountOptionCard(
                        icon = option.icon,
                        text = option.text,
                        onClick = {

                        }
                    )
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
            style = TextStyle(fontFamily = Mako1),
            color = DarkSlateBlue,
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
        style = TextStyle(fontFamily = Mako1),
        color = Color.Black,
    )
}

@Composable
fun AccountOptionCard(icon: ImageVector, text: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(5.dp),
        colors = CardDefaults.cardColors(
            containerColor = LightGray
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
                style = TextStyle(fontFamily = Mako1),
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


@Composable
fun JobRequestsScreen() {
    // Content for Job Requests screen
    Text("Job Requests Screen")
}

@Composable
fun JobOrdersScreen() {
    // Content for Job Orders screen
    Text("Job Orders Screen")
}

@Composable
fun OurPoliciesScreen() {
    // Content for Our Policies screen
    Text("Our Policies Screen")
}

@Composable
fun SettingsScreen() {
    // Content for Settings screen
    Text("Settings Screen")
}

@Composable
fun ReportsFeedbackScreen() {
    // Content for Reports / Feedback screen
    Text("Reports / Feedback Screen")
}

@Composable
fun LogoutScreen() {
    // Content for Logout screen
    Text("Logout Screen")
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
