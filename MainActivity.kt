package {{PACKAGE_NAME}}

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Message
import android.view.KeyEvent
import android.net.Uri
import android.view.View
import android.webkit.*
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
{{PULL_TO_REFRESH_IMPORT}}
{{FILE_UPLOAD_IMPORT}}
{{FCM_IMPORT}}
{{TOOLBAR_IMPORTS}}
{{DRAWER_IMPORTS}}
{{IN_APP_NOTIF_IMPORT}}

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private var progressBar: ProgressBar? = null
    {{PULL_TO_REFRESH_FIELD}}
    {{FILE_UPLOAD_FIELD}}
    {{BOTTOM_NAV_FIELDS}}
    {{DRAWER_FIELD}}

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Controls whether content renders under the system status bar.
        {{EDGE_TO_EDGE_CONFIG}}
        setContentView(R.layout.activity_main)

        webView     = findViewById(R.id.webView)
        progressBar = findViewById(R.id.progressBar)
        {{PULL_TO_REFRESH_INIT}}
        {{FILE_UPLOAD_LAUNCHER}}

        // ── WebView settings ──────────────────────────────────────────────
        webView.settings.apply {
            javaScriptEnabled        = true
            domStorageEnabled        = true
            databaseEnabled          = true
            allowFileAccess          = true
            allowContentAccess       = true
            mixedContentMode         = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            setSupportZoom(true)
            builtInZoomControls      = true
            displayZoomControls      = false
            loadsImagesAutomatically = true
            mediaPlaybackRequiresUserGesture = false
            // Support target="_blank" and window.open() links
            setSupportMultipleWindows(true)
            javaScriptCanOpenWindowsAutomatically = true
            userAgentString = userAgentString.replace("wv", "") + " EzeeWebApp/1.0"
        }

        WebView.setWebContentsDebuggingEnabled(false)

        // ── WebViewClient ─────────────────────────────────────────────────
        webView.webViewClient = object : WebViewClient() {

            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                super.onPageStarted(view, url, favicon)
                progressBar?.visibility = View.VISIBLE
                {{PULL_TO_REFRESH_START}}
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                progressBar?.visibility = View.GONE
                {{PULL_TO_REFRESH_FINISH}}
                {{BOTTOM_NAV_PAGE_CHANGED}}
            }

            @Deprecated("Deprecated in API 23")
            override fun onReceivedError(
                view: WebView?,
                errorCode: Int,
                description: String?,
                failingUrl: String?
            ) {
                {{OFFLINE_MODE_CODE}}
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                if (request?.isForMainFrame == true) {
                    {{OFFLINE_MODE_CODE}}
                }
            }

            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url?.toString() ?: return false
                // Open external schemes (tel:, mailto:, intent:) in system apps
                if (!url.startsWith("http://") && !url.startsWith("https://")) {
                    try {
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    } catch (e: Exception) { /* ignore */ }
                    return true
                }
                return false
            }
        }

        // ── WebChromeClient (file upload + geolocation) ───────────────────
        webView.webChromeClient = object : WebChromeClient() {

            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progressBar?.progress = newProgress
            }

            override fun onGeolocationPermissionsShowPrompt(
                origin: String?,
                callback: GeolocationPermissions.Callback?
            ) {
                callback?.invoke(origin, true, false)
            }

            {{FILE_UPLOAD_CODE}}

            override fun onCreateWindow(
                view: WebView?,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: Message?
            ): Boolean {
                // Load target="_blank" and window.open() links in the same WebView
                val href = view?.hitTestResult?.extra
                if (!href.isNullOrBlank() && (href.startsWith("http://") || href.startsWith("https://"))) {
                    webView.loadUrl(href)
                    return true
                }
                // Fallback: create a temporary WebView to extract the URL from the message
                val tempWebView = WebView(this@MainActivity)
                tempWebView.webViewClient = object : WebViewClient() {
                    override fun onPageStarted(v: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                        if (!url.isNullOrBlank() && url != "about:blank") {
                            webView.loadUrl(url)
                        }
                        tempWebView.destroy()
                    }
                }
                resultMsg?.let {
                    (it.obj as? WebView.WebViewTransport)?.webView = tempWebView
                    it.sendToTarget()
                }
                return true
            }
        }

        // ── FCM / Push Notifications setup ────────────────────────────────
        {{FCM_CODE}}

        // ── In-App Notifications setup ─────────────────────────────────────
        {{IN_APP_NOTIF_SETUP}}

        // ── Bottom navigation ──────────────────────────────────────────────
        {{BOTTOM_NAV_INIT}}

        // ── Navigation toolbar ────────────────────────────────────────────
        {{TOOLBAR_INIT}}

        // ── Side drawer ───────────────────────────────────────────────────
        {{DRAWER_INIT}}

        // ── Load URL ──────────────────────────────────────────────────────
        webView.loadUrl("{{WEBSITE_URL}}")
    }

    // ── Back navigation ───────────────────────────────────────────────────────
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            {{DRAWER_BACK_PRESS}}
            if (webView.canGoBack()) {
                webView.goBack()
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    // ── WebView lifecycle ─────────────────────────────────────────────────────
    override fun onResume() {
        super.onResume()
        webView.onResume()
        webView.resumeTimers()
    }

    override fun onPause() {
        super.onPause()
        webView.onPause()
        webView.pauseTimers()
    }

    override fun onDestroy() {
        super.onDestroy()
        webView.stopLoading()
        webView.destroy()
    }

    {{BOTTOM_NAV_METHODS}}

    {{TOOLBAR_METHODS}}

    {{DRAWER_METHODS}}

    {{IN_APP_NOTIF_METHODS}}
}
