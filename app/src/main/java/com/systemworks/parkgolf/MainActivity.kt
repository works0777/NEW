package com.systemworks.parkgolf

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding

/**
 * 파크골프 스코어카드 메인 화면.
 *
 * 앱의 모든 UI와 로직은 `assets/index.html`(단일 HTML 파일)에 들어 있고,
 * 이 Activity는 이를 WebView로 불러오기만 한다.
 * - JavaScript + DOM Storage(localStorage/sessionStorage)를 활성화해 라운드 데이터가 기기에 영구 저장된다.
 * - 외부 네트워크 권한이 없고, asset 밖의 URL 이동은 차단한다.
 * - 뒤로 가기: WebView 이동 기록이 있으면 뒤로, 없으면 앱을 종료한다.
 */
class MainActivity : ComponentActivity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val cream = Color.parseColor("#FFF7ED")

        // Android 15(API 35) 이상에서도 웹 콘텐츠가 화면 전체에 자연스럽게 그려지도록
        // edge-to-edge를 켜고, 아래 WindowInsets 처리로 시스템 UI에 가려지지 않게 한다.
        enableEdgeToEdge()
        window.decorView.setBackgroundColor(cream)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }

        webView = WebView(this).apply {
            setBackgroundColor(cream)
            settings.apply {
                javaScriptEnabled = true               // 스코어 입력·계산·저장 로직 실행
                domStorageEnabled = true               // localStorage / sessionStorage 영구 저장
                databaseEnabled = true
                allowFileAccess = true                 // file:///android_asset/index.html 로드
                allowContentAccess = false
                allowFileAccessFromFileURLs = false
                allowUniversalAccessFromFileURLs = false
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                setSupportZoom(false)
                builtInZoomControls = false
                displayZoomControls = false
                mediaPlaybackRequiresUserGesture = true
            }
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    // 앱 내부(asset) 페이지 이동만 허용하고 외부 URL은 차단한다.
                    return !request.url.toString().startsWith(APP_URL_PREFIX)
                }
            }
            loadUrl(APP_URL)
        }

        setContentView(webView)

        // 상태 표시줄·내비게이션 바·컷아웃·키보드(IME)만큼 웹뷰에 여백을 주어
        // 콘텐츠가 시스템 UI에 가려지지 않도록 한다.
        ViewCompat.setOnApplyWindowInsetsListener(webView) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.displayCutout() or
                    WindowInsetsCompat.Type.ime()
            )
            view.updatePadding(
                left = bars.left,
                top = bars.top,
                right = bars.right,
                bottom = bars.bottom
            )
            insets
        }

        // 뒤로 가기 처리: 웹뷰에 이동 기록이 있으면 뒤로 이동, 없으면 앱 종료.
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.destroy()
        }
        super.onDestroy()
    }

    companion object {
        private const val APP_URL_PREFIX = "file:///android_asset/"
        private const val APP_URL = "${APP_URL_PREFIX}index.html"
    }
}
