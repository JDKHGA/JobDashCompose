package com.example.composejob

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home_screen", modifier = modifier) {
        composable("home_screen") {
            HomeScreen(navController)
        }
        composable("login") {
            LoginScreen(navController = navController)

        }
        composable(
            "details_screen/{serviceOfferId}",
            arguments = listOf(navArgument("serviceOfferId") { type = NavType.StringType })
        ) { backStackEntry ->
            val serviceOfferId = backStackEntry.arguments?.getString("serviceOfferId")
            DetailsScreen(navController, serviceOfferId)
        }
    }
}
