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
    NavHost(navController = navController, startDestination = "job_card", modifier = modifier) {
        composable("job_card") {
            JobCard(navController)
        }
        composable("login") {
            LoginScreen(navController = navController)

        }
        composable(
            "home_Screen/{serviceOfferId}",
            arguments = listOf(navArgument("serviceOfferId") { type = NavType.StringType })
        ) { backStackEntry ->
            val serviceOfferId = backStackEntry.arguments?.getString("serviceOfferId")
            HomeScreen(navController, serviceOfferId)
        }
    }
}
