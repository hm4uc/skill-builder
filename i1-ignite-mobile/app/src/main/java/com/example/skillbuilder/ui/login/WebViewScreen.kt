package com.example.skillbuilder.ui.login

import android.annotation.SuppressLint
import android.net.Uri
import android.util.Log
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.navigation.NavController
import com.example.skillbuilder.SkillBuilderScreen

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebViewScreen(
    navController: NavController,
    viewModel: GoogleAuthViewModel,
    url: String,
    codeVerifier: String
) {
    val context = LocalContext.current
    AndroidView(factory = {
        WebView(it).apply {
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView,
                    request: WebResourceRequest
                ): Boolean {
                    val redirectUrl = request.url.toString()
                    Log.d("WebView", "Loading URL: $redirectUrl") // Thêm log để debug

                    if (redirectUrl.startsWith("com.example.skillbuilder://oauth2redirect") ||
                        redirectUrl.startsWith("com.example.skillbuilder:/oauth2redirect"))  {
                        val uri = redirectUrl.toUri()
                        val code = uri.getQueryParameter("code")

                        if (!code.isNullOrEmpty()) {
                            Log.d("WebView", "Received authorization code: $code")
                            viewModel.handleGoogleRedirectCode(
                                code,
                                codeVerifier = codeVerifier,
                                onSuccess = {
                                    navController.navigate(SkillBuilderScreen.Home.route) {
                                        popUpTo(0)
                                    }
                                },
                                onError = { error ->
                                    Log.e("WebView", "Google login error: $error")
                                    Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                                    navController.popBackStack()
                                }
                            )
                            return true
                        } else {
                            Log.e("WebView", "Authorization code not found in redirect URL")
                            Toast.makeText(context, "Authorization code not found", Toast.LENGTH_LONG).show()
                            navController.popBackStack()
                        }
                    }
                    return false
                }
                override fun onReceivedError(
                    view: WebView,
                    errorCode: Int,
                    description: String,
                    failingUrl: String
                ) {
                    Log.e("WebView", "Error $errorCode: $description\nURL: $failingUrl")
                    Toast.makeText(context, "Error: $description", Toast.LENGTH_LONG).show()
                    navController.popBackStack()
                }
            }
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true // Bật DOM storage
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true

            settings.userAgentString = "Mozilla/5.0 (Linux; Android 10; Pixel 4) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/100.0.4896.127 Mobile Safari/537.36"

            loadUrl(url)
        }
    }, modifier = Modifier.fillMaxSize())
}