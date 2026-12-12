package app.coderbhaiya.mobile

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowInsets
import android.webkit.*
import android.widget.*
import android.window.OnBackInvokedDispatcher

class MainActivity : Activity() {
    private val home = "https://coderbhaiya.lovable.app"
    private lateinit var web: WebView
    private lateinit var progress: ProgressBar
    private lateinit var failure: LinearLayout

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val root = FrameLayout(this)
        root.setBackgroundColor(getColor(app.coderbhaiya.mobile.R.color.surface))
        web = WebView(this)
        root.addView(web, FrameLayout.LayoutParams(-1, -1))
        progress = ProgressBar(this)
        root.addView(progress, FrameLayout.LayoutParams(-2, -2, Gravity.CENTER))
        failure = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            setBackgroundColor(getColor(app.coderbhaiya.mobile.R.color.surface))
            setPadding(32, 32, 32, 32); visibility = View.GONE
        }
        failure.addView(TextView(this).apply {
            text = "Coder Bhaiya couldn't connect. Check your internet and try again."
            textSize = 18f; gravity = Gravity.CENTER
        })
        failure.addView(Button(this).apply {
            text = "Retry"
            setOnClickListener { failure.visibility = View.GONE; web.loadUrl(home) }
        })
        root.addView(failure, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
        if (Build.VERSION.SDK_INT >= 30) {
            root.setOnApplyWindowInsetsListener { view, insets ->
                val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout() or WindowInsets.Type.ime())
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
                WindowInsets.CONSUMED
            }
            root.requestApplyInsets()
        }
        WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)
        web.settings.apply {
            javaScriptEnabled = true; domStorageEnabled = true
            allowFileAccess = false; allowContentAccess = false
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            setSupportMultipleWindows(false)
        }
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, false)
        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                if (!request.isForMainFrame) return false
                val uri = request.url
                if (uri.scheme == "https" && uri.host == "coderbhaiya.lovable.app") return false
                if (request.hasGesture() && uri.scheme in listOf("https", "mailto", "tel")) {
                    try { startActivity(Intent(Intent.ACTION_VIEW, uri)) } catch (_: Exception) { }
                }
                return true
            }
            override fun onPageStarted(view: WebView, url: String?, icon: android.graphics.Bitmap?) { progress.visibility = View.VISIBLE }
            override fun onPageFinished(view: WebView, url: String?) { progress.visibility = View.GONE }
            override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                if (request.isForMainFrame) { progress.visibility = View.GONE; failure.visibility = View.VISIBLE }
            }
            override fun onReceivedHttpError(view: WebView, request: WebResourceRequest, response: WebResourceResponse) {
                if (request.isForMainFrame && response.statusCode >= 500) { progress.visibility = View.GONE; failure.visibility = View.VISIBLE }
            }
        }
        if (state == null || web.restoreState(state) == null) web.loadUrl(home)
        if (Build.VERSION.SDK_INT >= 33) onBackInvokedDispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT) { handleBack() }
    }
    private fun handleBack() {
        // Only click the app's own accessible dismiss action; no native bridge is exposed.
        web.evaluateJavascript("""(() => { const d=document.querySelector('[role="dialog"]'); if(!d)return false; const b=[...d.querySelectorAll('button')].find(b=>b.textContent.trim()==='Close'||b.getAttribute('aria-label')==='Close'); if(!b)return false;b.click();return true; })()""") { closed ->
            if (closed != "true") { if (web.canGoBack()) web.goBack() else finish() }
        }
    }
    @Deprecated("Compatibility for Android before API 33")
    override fun onBackPressed() { handleBack() }
    override fun onSaveInstanceState(outState: Bundle) { web.saveState(outState); super.onSaveInstanceState(outState) }
    override fun onDestroy() { web.destroy(); super.onDestroy() }
}
