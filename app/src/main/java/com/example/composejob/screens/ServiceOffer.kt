package com.example.composejob.screens

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.composejob.viewmodels.ServiceUiEvent
import com.example.composejob.viewmodels.ServiceViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AddOfferScreen(navController: NavController, viewModel: ServiceViewModel = viewModel()) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is ServiceUiEvent.Success -> {
                    Toast.makeText(context, "Service offer added successfully!", Toast.LENGTH_SHORT).show()
                }
                is ServiceUiEvent.Error -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    ServiceForm(
        viewModel = viewModel,
        titlePrefix = "I will ",
        buttonText = "Add Service Offer",
        onSubmit = { viewModel.addServiceOffer() }
    )
}
