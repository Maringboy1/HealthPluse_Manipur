package com.example.hackathon.ui.patient

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.webkit.DownloadListener
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.hackathon.ui.shared.ModernScreenHeader

private fun handlePaymentExternalUrl(context: Context, url: String): Boolean {
  val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return false
  return when (uri.scheme?.lowercase()) {
    "tel" -> {
      runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, uri)) }
      true
    }
    "intent" -> {
      runCatching {
        val intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME)
        intent.addCategory(Intent.CATEGORY_BROWSABLE)
        context.startActivity(intent)
      }
      true
    }
    "upi", "whatsapp" -> {
      runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
      true
    }
    "healthpluse" -> {
      Toast.makeText(context, "Ticket link received. Verify it in the booking service.", Toast.LENGTH_SHORT).show()
      true
    }
    else -> false
  }
}

/** Receives the ticket the booking service issues after its own payment webhook confirms. */
private class AndroidPaymentBridge(
  private val onTicketConfirmed: (String) -> Unit
) {
  @JavascriptInterface
  fun ticketConfirmed(payload: String) {
    Handler(Looper.getMainLooper()).post { onTicketConfirmed(payload) }
  }
}

/** Keeps Cashfree's _blank checkout reachable inside the app instead of dropping it. */
private fun openPaymentPopup(context: Context, resultMsg: Message?): Boolean {
  val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
  val popup = WebView(context).apply {
    settings.javaScriptEnabled = true
    settings.javaScriptCanOpenWindowsAutomatically = true
    settings.domStorageEnabled = true
    settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
    webViewClient = object : WebViewClient() {
      override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean =
        handlePaymentExternalUrl(context, url)
    }
    setDownloadListener { downloadUrl, _, _, _, _ ->
      runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(downloadUrl))) }
        .onFailure { Toast.makeText(context, "Could not open the download.", Toast.LENGTH_SHORT).show() }
    }
  }
  transport.webView = popup
  resultMsg.sendToTarget()
  AlertDialog.Builder(context)
    .setTitle("Secure checkout")
    .setView(popup)
    .setCancelable(true)
    .setNegativeButton("Close", null)
    .setOnDismissListener { popup.destroy() }
    .show()
  return true
}

/**
 * In-screen browser for the provided booking/payment web app.
 * Payment confirmation and ticket issue are owned by that service and its webhook.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PaymentWebView(
  url: String,
  modifier: Modifier = Modifier,
  onClose: () -> Unit = {},
  onTicketConfirmed: (String) -> Unit = {}
) {
  val context = LocalContext.current
  val webViewRef = remember { mutableStateOf<WebView?>(null) }
  var pageReady by remember { mutableStateOf(false) }
  val lastRequestedUrl = remember { mutableStateOf<String?>(null) }
  val bridge = remember(onTicketConfirmed) { AndroidPaymentBridge(onTicketConfirmed) }

  DisposableEffect(Unit) {
    onDispose { webViewRef.value?.destroy() }
  }

  val handleBack: () -> Unit = {
    val webView = webViewRef.value
    if (webView?.canGoBack() == true) webView.goBack() else onClose()
  }

  BackHandler(enabled = true, onBack = handleBack)

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    ModernScreenHeader(
      title = "Booking & payment",
      subtitle = "Handled by the linked booking service",
      onBack = handleBack
    )

    Box(modifier = Modifier.fillMaxSize()) {
      AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { factoryContext ->
          WebView(factoryContext).apply {
            settings.javaScriptEnabled = true
            settings.javaScriptCanOpenWindowsAutomatically = true
            settings.setSupportMultipleWindows(true)
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.allowFileAccess = true
            settings.allowContentAccess = true
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
            settings.setSupportZoom(false)
            settings.builtInZoomControls = false
            settings.displayZoomControls = false
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW

            addJavascriptInterface(bridge, "AndroidPaymentBridge")
            webViewRef.value = this
            webViewClient = object : WebViewClient() {
              override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean =
                handlePaymentExternalUrl(factoryContext, url)

              override fun onPageFinished(view: WebView, url: String) {
                pageReady = true
              }
            }

            webChromeClient = object : WebChromeClient() {
              override fun onCreateWindow(
                view: WebView?,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: Message?
              ): Boolean = openPaymentPopup(factoryContext, resultMsg)
            }

            setDownloadListener { downloadUrl, _, _, _, _ ->
              runCatching {
                factoryContext.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(downloadUrl)))
              }.onFailure {
                Toast.makeText(factoryContext, "Could not open the download.", Toast.LENGTH_SHORT).show()
              }
            }

            if (lastRequestedUrl.value != url) {
              lastRequestedUrl.value = url
              loadUrl(url)
            }
          }
        },
        update = { webView ->
          // Track the requested URL, not the live checkout URL, so a redirect
          // cannot be thrown away by an unrelated recomposition.
          if (lastRequestedUrl.value != url) {
            lastRequestedUrl.value = url
            pageReady = false
            webView.loadUrl(url)
          }
        }
      )

      if (!pageReady) {
        LinearProgressIndicator(
          modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.TopCenter)
        )
      }
    }
  }
}
