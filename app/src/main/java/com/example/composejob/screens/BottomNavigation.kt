package com.example.composejob.screens

import android.util.Log
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.RequestQuote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavHostController
import com.example.composejob.screens.Account.AccountScreen
import com.example.composejob.ui.theme.Mako
import com.example.composejob.ui.theme.MediumSkyBlue
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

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
            selectedIcon = Icons.Filled.Chat,
            badgeCount = newRequestCount // Add badge count if needed
        )
    )

    var selectedItemIndex by remember { mutableStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
            ) {
                items.forEachIndexed { index, item ->
                    val selected = selectedItemIndex == index
                    val tintColor by animateColorAsState(
                        targetValue = if (selected) Color.Black else Color.Gray,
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
                                style = TextStyle(
                                    fontFamily = Mako,
                                    color = tintColor
                                )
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
                            selectedIconColor = Color.Black,
                            unselectedIconColor = Color.Gray,
                            selectedTextColor = Color.Black,
                            unselectedTextColor = Color.Gray
                        )
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("add") },
                containerColor = MediumSkyBlue,
                contentColor = Color.White
            ) {
                Icon(Icons.Filled.AddCircle, contentDescription = "Add")
            }
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { innerPadding ->
        // Set the initial screen to HomeScreen
        when (selectedItemIndex) {
            0 -> HomeScreen(navController)
            1 -> ChatListScreen(navController)
            2 -> AccountScreen(navController)
            3 -> RequestScreen(navController)
        }
    }
}