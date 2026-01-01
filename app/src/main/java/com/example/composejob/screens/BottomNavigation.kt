package com.example.composejob.screens

import android.util.Log
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.RequestQuote
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavHostController
import com.example.composejob.screens.Account.AccountScreen
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

data class BottomNavigationItem(
    val title: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val badgeCount: Int? = null,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomNavigation(navController: NavHostController) {
    val firestore = FirebaseFirestore.getInstance()
    val currentUser = FirebaseAuth.getInstance().currentUser
    val currentUserId = currentUser?.uid ?: ""
    var newRequestCount by remember { mutableIntStateOf(0) }

    // Listen for new requests in Firestore
    LaunchedEffect(key1 = currentUserId) {
        firestore.collection("requestsO")
            .whereEqualTo("requesterId", currentUserId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("BottomNavigation", "Error listening for requests: ${error.message}")
                } else {
                    // Get the total number of new requests
                    val newRequests = snapshot?.documents?.size ?: 0
                    newRequestCount = newRequests
                }
            }
    }

    val items = listOf(
        BottomNavigationItem(
            title = "Home",
            icon = Icons.Outlined.Home,
            selectedIcon = Icons.Filled.Home
        ),
        BottomNavigationItem(
            title = "Chat",
            icon = Icons.Outlined.Chat,
            selectedIcon = Icons.Filled.Chat
        ),
        BottomNavigationItem(
            title = "Account",
            icon = Icons.Outlined.AccountCircle,
            selectedIcon = Icons.Filled.AccountCircle
        ),
        BottomNavigationItem(
            title = "Requests",
            icon = Icons.Outlined.RequestQuote,
            selectedIcon = Icons.Outlined.RequestQuote,
            badgeCount = newRequestCount // Add badge count if needed
        )
    )

    var selectedItemIndex by remember { mutableStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                items.forEachIndexed { index, item ->
                    val selected = selectedItemIndex == index
                    val selectedColor = MaterialTheme.colorScheme.primary
                    val unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant
                    val tintColor by animateColorAsState(
                        targetValue = if (selected) selectedColor else unselectedColor,
                        animationSpec = tween(durationMillis = 300)
                    )

                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            selectedItemIndex = index
                            when (index) {
                                0 -> navController.navigate("home_screen")
                                1 -> navController.navigate("chat_list")
                                2 -> navController.navigate("account")
                                3 -> {
                                    // Reset badge count after navigating to 'request_screen'
                                    newRequestCount = 0
                                    navController.navigate("request_screen")
                                }
                            }
                        },
                        label = {
                            Text(
                                text = item.title,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        icon = {
                            if (item.badgeCount != null && item.badgeCount > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge { Text(text = item.badgeCount.toString()) }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.icon,
                                        contentDescription = item.title,
                                        tint = tintColor
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.icon,
                                    contentDescription = item.title,
                                    tint = tintColor
                                )
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            indicatorColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("add") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Filled.AddCircle, contentDescription = "Add")
            }
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            // Set the initial screen to HomeScreen
            when (selectedItemIndex) {
                0 -> HomeScreen(navController)
                1 -> ChatListScreen(navController)
                2 -> AccountScreen(navController)
                3 -> RequestScreen(navController)
            }
        }
    }
}