package com.example.composejob.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.composejob.screens.Account.AccountScreenContent
import com.example.composejob.ui.theme.Mako
import com.example.composejob.ui.theme.MediumSkyBlue

data class BottomNavigationItem(
    val title: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val badgeCount: Int? = null,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomNavigation(navController: NavHostController) {
    val items = listOf(
        BottomNavigationItem(
            title = "Home",
            icon = Icons.Outlined.Home,
            selectedIcon = Icons.Filled.Home
        ),
        BottomNavigationItem(
            title = "Chat",
            icon = Icons.Outlined.Chat,
            selectedIcon = Icons.Filled.Chat,
        ),
        BottomNavigationItem(
            title = "Account",
            icon = Icons.Outlined.AccountCircle,
            selectedIcon = Icons.Filled.AccountCircle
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
                                1 -> navController.navigate("chat_list") // Navigate to the chat list
                                2 -> navController.navigate("account")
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
        NavHost(navController, startDestination = "home_screen", Modifier.padding(innerPadding)) {
            composable("home_screen") { HomeScreen(navController) }
            // Define the route for the ChatListScreen
            composable("chat_list") { ChatListScreen(navController) }
            composable("account") { AccountScreenContent() }
            composable("add") { AddJobPage(navController = navController) }
            composable("service_offer_details/{serviceOfferId}") { backStackEntry ->
                val serviceOfferId = backStackEntry.arguments?.getString("serviceOfferId") ?: ""
                ServiceOfferDetails(navController, serviceOfferId)
            }
            composable("service_request_details/{serviceRequestId}") { backStackEntry ->
                val serviceRequestId = backStackEntry.arguments?.getString("serviceRequestId") ?: ""
                ServiceRequestDetails(navController, serviceRequestId)
            }
            // Add the route for the chat screen
            composable("chat_screen/{userId}") { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId") ?: ""
                ChatScreen(navController, userId)
            }
        }
    }
}

