package com.example.composejob.routes

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.composejob.screens.Account.AccountScreen
import com.example.composejob.screens.Account.IdentityScreen
import com.example.composejob.screens.Account.PasswordSettings
import com.example.composejob.screens.Account.PaymentAccountDetailsScreen
import com.example.composejob.screens.Account.ProfileScreen
import com.example.composejob.screens.Account.UsernameSettings
import com.example.composejob.screens.AddJobPage
import com.example.composejob.screens.BottomNavigation
import com.example.composejob.screens.ChatListScreen
import com.example.composejob.screens.ChatScreen
import com.example.composejob.screens.HomeScreen
import com.example.composejob.screens.LoginScreen
import com.example.composejob.screens.RegistrationScreen
import com.example.composejob.screens.RequestScreen
import com.example.composejob.screens.ServiceOfferDetails
import com.example.composejob.screens.ServiceRequestDetails
import com.example.composejob.screens.WelcomeScreen

@Composable
fun NavigationGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "home_screen" // Start at the home screen
    ) {
        composable("login") { LoginScreen(navController = navController) }
        composable("registration") { RegistrationScreen(navController = navController) }
        composable("bottomNav") {
            BottomNavigation(navController) // Now you're using BottomNavContent here
        }
        // Add the routes for your other screens
        composable("home_screen") { HomeScreen(navController) }
        composable("add") { AddJobPage(navController = navController) }
        composable("service_offer_details/{serviceOfferId}") { backStackEntry ->
            val serviceOfferId = backStackEntry.arguments?.getString("serviceOfferId") ?: ""
            ServiceOfferDetails(navController, serviceOfferId)
        }
        composable("service_request_details/{serviceRequestId}") { backStackEntry ->
            val serviceRequestId = backStackEntry.arguments?.getString("serviceRequestId") ?: ""
            ServiceRequestDetails(navController, serviceRequestId)
        }
        composable("chat_screen/{otherUserId}") { backStackEntry ->
            val otherUserId = backStackEntry.arguments?.getString("otherUserId") ?: ""
            ChatScreen(navController, otherUserId)
        }

        composable("chat_list") {
            ChatListScreen(navController)
        }

        composable("identityDetails") {
            IdentityScreen(navController)
        }
        composable("welcome") {
            WelcomeScreen(navController)
        }
        composable("passwordSettings") {
            PasswordSettings(navController)
        }
        composable("usernameEmailSettings") {
            UsernameSettings(navController)
        }
        composable("locationSettings") {
            PasswordSettings(navController)
        }
        composable("paymentDetails") {
            PaymentAccountDetailsScreen(navController)
        }


        composable("account") {
            AccountScreen(navController)
        }

        composable("profile") {
            ProfileScreen(navController)
        }
        composable("request_screen") {
            RequestScreen(navController)
        }



        composable("chat/{otherUserId}") { backStackEntry ->
            val otherUserId =
                backStackEntry.arguments?.getString("otherUserId") ?: ""
            ChatScreen(navController = navController, otherUserId = otherUserId)
        }
    }
}