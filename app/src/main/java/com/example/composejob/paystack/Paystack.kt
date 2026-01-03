package com.example.composejob.paystack

import android.annotation.SuppressLint
import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

// Paystack API Service using Retrofit
interface PaystackApiService {
    @Headers(
        "Authorization: Bearer YOUR_PAYSTACK_SECRET_KEY", // TODO: Move to a secure location (e.g., BuildConfig or backend)
        "Content-Type: application/json"
    )
    @POST("transaction/initialize")
    suspend fun initializeTransaction(@Body requestBody: okhttp3.RequestBody): ResponseBody
}

object RetrofitClient {
    private const val BASE_URL = "https://api.paystack.co/"

    val paystackApi: PaystackApiService by lazy {
        val client = OkHttpClient.Builder().build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PaystackApiService::class.java)
    }
}

// Paystack Repository to handle transaction initialization
class PaystackRepository(private val apiService: PaystackApiService) {

    suspend fun initializeTransaction(
        email: String,
        amount: Int,
        callbackUrl: String,
        cancelUrl: String,
    ): String? {
        val jsonObject = JSONObject().apply {
            put("email", email)
            put("amount", amount)
            put("callback_url", callbackUrl)
            put("metadata", JSONObject().put("cancel_action", cancelUrl))
        }

        val requestBody = jsonObject.toString()
            .toRequestBody("application/json".toMediaTypeOrNull())

        val response = apiService.initializeTransaction(requestBody)

        // Parse the response and return the authorization URL
        val jsonResponse = JSONObject(response.string())
        return jsonResponse.optJSONObject("data")?.getString("authorization_url")
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PaystackScreen(
    email: String,
    amount: Int,
    callbackUrl: String = "https://hello.pstk.xyz/callback",
    cancelUrl: String = "https://your-cancel-url.com",
    onPaymentSuccess: () -> Unit,
    onPaymentCancel: () -> Unit,
) {
    val context = LocalContext.current
    var authorizationUrl by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()
    val paystackRepository = PaystackRepository(RetrofitClient.paystackApi)

    // Make the network request to initialize the transaction and get the authorization URL
    LaunchedEffect(Unit) {
        coroutineScope.launch {
            authorizationUrl =
                paystackRepository.initializeTransaction(email, amount, callbackUrl, cancelUrl)
        }
    }

    // Once the authorization URL is ready, load it in WebView
    authorizationUrl?.let { url ->
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.javaScriptCanOpenWindowsAutomatically = true
                    settings.domStorageEnabled = true

                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?,
                        ): Boolean {
                            val requestUrl: Uri? = request?.url

                            // Check if the URL matches the callback or cancel URL
                            return when {
                                requestUrl?.toString() == callbackUrl -> {
                                    onPaymentSuccess()
                                    true
                                }

                                requestUrl?.toString() == cancelUrl -> {
                                    onPaymentCancel()
                                    true
                                }

                                requestUrl?.toString() == "https://standard.paystack.co/close" -> {
                                    // Close the WebView after the transaction
                                    view?.destroy()
                                    true
                                }

                                else -> false
                            }
                        }
                    }
                    // Load the dynamically generated Paystack authorization URL
                    loadUrl(url)
                }
            }
        )
    }
}
