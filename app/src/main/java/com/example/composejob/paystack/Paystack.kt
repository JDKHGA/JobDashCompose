package com.example.composejob.paystack

import android.content.Context
import android.util.Log
import com.paystack.android.core.Paystack
import com.paystack.android.ui.paymentsheet.PaymentSheet
import com.paystack.android.ui.paymentsheet.PaymentSheetResult

class PaystackHandler(private val context: Context) {

    private lateinit var paymentSheet: PaymentSheet

    init {
        // Initialize Paystack SDK
        Paystack.builder()
            .setPublicKey("pk_test_d8bca99d816456f8defcdae93abd8fc524f83b89") // Replace with your actual public key
            .setLoggingEnabled(true)
            .build()

        // Initialize PaymentSheet
        paymentSheet = PaymentSheet(context as androidx.activity.ComponentActivity, ::paymentComplete)
    }

    fun makePayment(accessCode: String) {
        paymentSheet.launch(accessCode)
    }

    private fun paymentComplete(paymentSheetResult: PaymentSheetResult) {
        val message = when (paymentSheetResult) {
            PaymentSheetResult.Cancelled -> "Payment Cancelled"
            is PaymentSheetResult.Failed -> {
                Log.e("PaystackHandler", paymentSheetResult.error.message.orEmpty(), paymentSheetResult.error)
                paymentSheetResult.error.message ?: "Payment Failed"
            }
            is PaymentSheetResult.Completed -> {
                Log.d("PaystackHandler", "Payment successful: ${paymentSheetResult.paymentCompletionDetails}")
                "Payment Successful"
            }
        }
        Log.d("PaystackHandler", message)
    }
}
