package com.example.composejob.paystack

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun PaymentUI() {
    var email by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf(false) }
    var amountError by remember { mutableStateOf(false) }
    var showPaymentScreen by remember { mutableStateOf(false) }

    // Function to validate and convert amount
    fun validateAmount(input: String): Int? {
        return input.toIntOrNull()?.takeIf { it > 0 }
    }

    // Handle payment screen visibility
    if (showPaymentScreen) {
        PaystackScreen(
            email = email,
            amount = validateAmount(amount)!! * 100, // Convert to kobo
            onPaymentSuccess = {
                // Handle payment success
                showPaymentScreen = false
            },
            onPaymentCancel = {
                // Handle payment cancellation
                showPaymentScreen = false
            }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                isError = emailError,
                modifier = Modifier.fillMaxWidth()
            )
            if (emailError) {
                Text("Please enter a valid email", color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Amount") },
                isError = amountError,
                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            if (amountError) {
                Text("Please enter a valid amount", color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    emailError = email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
                    amountError = validateAmount(amount) == null

                    if (!emailError && !amountError) {
                        showPaymentScreen = true
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Pay Now")
            }
        }
    }
}
