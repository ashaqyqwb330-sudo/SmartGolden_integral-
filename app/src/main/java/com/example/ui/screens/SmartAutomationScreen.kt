package com.example.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.layout.PaddingValues
import com.example.automation.AutomationBridge
import com.example.automation.AutomationLogEvent
import com.example.automation.GoldenUserScript
import com.example.model.VisualDescriptionEntity
import com.example.ui.theme.GoldenAccentOrange
import com.example.ui.theme.GoldenBlueInfo
import com.example.ui.theme.GoldenGold
import com.example.ui.theme.GoldenGreenSuccess
import com.example.ui.theme.GoldenNavyDark
import com.example.ui.theme.GoldenNavyPrimary
import com.example.ui.theme.GoldenNavySurfaceVariant

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SmartAutomationScreen(
    visualDescriptions: List<VisualDescriptionEntity>,
    onSaveGeneratedImage: (String, String, String) -> Unit,
    onImportSessionJson: (String) -> Unit = {},
    onShowStatus: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    var isUserscriptEnabled by remember { mutableStateOf(true) }
    var isDesktopMode by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var urlInput by remember { mutableStateOf("https://chat.deepseek.com/share/cgiclekay9952o1j1h") }
    var currentUrl by remember { mutableStateOf("https://chat.deepseek.com/share/cgiclekay9952o1j1h") }
    var pageProgress by remember { mutableFloatStateOf(0f) }
    var isPageLoading by remember { mutableStateOf(false) }
    var automationStatus by remember { mutableStateOf("الرفيق الذهبي 🔛 مشغل كسكربت مدمج") }
    var lastLogMessage by remember { mutableStateOf("جاهز لمزامنة الأوصاف والرسائل والصور") }

    val pendingPrompts = remember(visualDescriptions) {
        visualDescriptions.filter { it.status == "pending" }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // --- 1. Top Control Bar: Userscript Switch + Mode ---
        Card(
            colors = CardDefaults.cardColors(containerColor = GoldenNavyDark),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("automation_userscript_header")
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = GoldenGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "محرك سكربت الرفيق الذهبي",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }

                    // Toggle Userscript ON / OFF (Tampermonkey Equivalent)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = if (isUserscriptEnabled) GoldenGreenSuccess else Color(0xFF64748B),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = if (isUserscriptEnabled) "🔛 مشغل" else "📴 معطل",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }

                        Switch(
                            checked = isUserscriptEnabled,
                            onCheckedChange = {
                                isUserscriptEnabled = it
                                if (it) {
                                    injectScriptIntoWeb(webViewRef)
                                    onShowStatus("تم تفعيل سكربت الرفيق الذهبي 🔛")
                                } else {
                                    onShowStatus("تم تعطيل السكربت مؤقتاً")
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = GoldenGold,
                                checkedTrackColor = GoldenNavySurfaceVariant,
                                uncheckedThumbColor = Color.Gray,
                                uncheckedTrackColor = Color.DarkGray
                            ),
                            modifier = Modifier.size(width = 44.dp, height = 24.dp)
                        )
                    }
                }

                // Preset Bookmarks
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Direct External Browser Button (Solution 4)
                    FilledTonalButton(
                        onClick = {
                            try {
                                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(currentUrl))
                                context.startActivity(intent)
                                onShowStatus("تم فتح الرابط في المتصفح الخارجي للتحقق والمصادقة 🌐")
                            } catch (e: Exception) {
                                onShowStatus("تعذر فتح المتصفح الخارجي")
                            }
                        },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = GoldenGold.copy(alpha = 0.2f),
                            contentColor = GoldenGold
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "فتح خارجياً", modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("فتح في Chrome ↗", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    FilterChip(
                        selected = currentUrl.contains("cgiclekay9952o1j1h"),
                        onClick = {
                            urlInput = "https://chat.deepseek.com/share/cgiclekay9952o1j1h"
                            currentUrl = urlInput
                            webViewRef?.loadUrl(currentUrl)
                        },
                        label = { Text("🌟 الرابط المشترك", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldenNavyPrimary,
                            selectedLabelColor = GoldenGold,
                            containerColor = GoldenNavySurfaceVariant,
                            labelColor = Color.LightGray
                        )
                    )

                    FilterChip(
                        selected = currentUrl == "https://chat.deepseek.com",
                        onClick = {
                            urlInput = "https://chat.deepseek.com"
                            currentUrl = urlInput
                            webViewRef?.loadUrl(currentUrl)
                        },
                        label = { Text("DeepSeek Chat", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldenNavyPrimary,
                            selectedLabelColor = GoldenGold,
                            containerColor = GoldenNavySurfaceVariant,
                            labelColor = Color.LightGray
                        )
                    )

                    FilterChip(
                        selected = currentUrl.contains("gemini.google.com"),
                        onClick = {
                            urlInput = "https://gemini.google.com"
                            currentUrl = urlInput
                            webViewRef?.loadUrl(currentUrl)
                        },
                        label = { Text("Google Gemini", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldenNavyPrimary,
                            selectedLabelColor = GoldenGold,
                            containerColor = GoldenNavySurfaceVariant,
                            labelColor = Color.LightGray
                        )
                    )

                    FilterChip(
                        selected = currentUrl.contains("chatgpt.com"),
                        onClick = {
                            urlInput = "https://chatgpt.com"
                            currentUrl = urlInput
                            webViewRef?.loadUrl(currentUrl)
                        },
                        label = { Text("ChatGPT", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldenNavyPrimary,
                            selectedLabelColor = GoldenGold,
                            containerColor = GoldenNavySurfaceVariant,
                            labelColor = Color.LightGray
                        )
                    )
                }
            }
        }

        // --- 2. Interactive Navigation & Address Bar ---
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (webViewRef?.canGoBack() == true) webViewRef?.goBack()
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "الرجوع للخلف",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(
                        onClick = {
                            if (webViewRef?.canGoForward() == true) webViewRef?.goForward()
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "للأمام",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(
                        onClick = {
                            webViewRef?.reload()
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "تحديث الصفحة",
                            tint = GoldenGold
                        )
                    }

                    // Desktop / Mobile View Mode Toggle
                    IconButton(
                        onClick = {
                            isDesktopMode = !isDesktopMode
                            webViewRef?.let { wv ->
                                wv.settings.userAgentString = if (isDesktopMode) {
                                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
                                } else {
                                    "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
                                }
                                wv.reload()
                            }
                            onShowStatus(if (isDesktopMode) "تم التبديل لوضع الكمبيوتر 💻" else "تم التبديل لوضع الهاتف 📱")
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isDesktopMode) Icons.Default.Computer else Icons.Default.Smartphone,
                            contentDescription = "تبديل وضع العرض",
                            tint = if (isDesktopMode) GoldenAccentOrange else MaterialTheme.colorScheme.primary
                        )
                    }

                    // Address Input
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        modifier = Modifier.weight(1f).height(46.dp),
                        singleLine = true,
                        placeholder = { Text("أدخل رابط المحادثة أو الموقع...", fontSize = 11.sp) },
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldenGold,
                            unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f)
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(onGo = {
                            focusManager.clearFocus()
                            var target = urlInput.trim()
                            if (!target.startsWith("http://") && !target.startsWith("https://")) {
                                target = "https://$target"
                            }
                            currentUrl = target
                            webViewRef?.loadUrl(currentUrl)
                        }),
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    focusManager.clearFocus()
                                    var target = urlInput.trim()
                                    if (!target.startsWith("http://") && !target.startsWith("https://")) {
                                        target = "https://$target"
                                    }
                                    currentUrl = target
                                    webViewRef?.loadUrl(currentUrl)
                                }
                            ) {
                                Icon(Icons.Default.Send, contentDescription = "انتقال", tint = GoldenGold)
                            }
                        }
                    )
                }

                // Quick Action Bar directly under address bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⚡ $automationStatus",
                        fontSize = 10.sp,
                        color = GoldenBlueInfo,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )

                    Button(
                        onClick = {
                            injectScriptIntoWeb(webViewRef)
                            onShowStatus("تمت إعادة حقن سكربت الرفيق الذهبي 🔛")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldenNavyPrimary),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Icon(
                            Icons.Default.FlashOn,
                            contentDescription = null,
                            tint = GoldenGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("إعادة حقن السكربت", fontSize = 10.sp, color = GoldenGold, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Loading Progress Indicator
        AnimatedVisibility(visible = isPageLoading) {
            LinearProgressIndicator(
                progress = { pageProgress },
                modifier = Modifier.fillMaxWidth().height(3.dp),
                color = GoldenGold,
                trackColor = GoldenNavyDark
            )
        }

        // --- 3. Enhanced Web View with Injected Companion Userscript ---
        Card(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            AndroidView(
                factory = { context ->
                    WebView(context).apply {
                        webViewRef = this
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            databaseEnabled = true
                            allowFileAccess = true
                            allowContentAccess = true
                            loadWithOverviewMode = true
                            useWideViewPort = true
                            setSupportZoom(true)
                            builtInZoomControls = true
                            displayZoomControls = false
                            javaScriptCanOpenWindowsAutomatically = true
                            setSupportMultipleWindows(true)
                            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                            userAgentString = if (isDesktopMode) {
                                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36"
                            } else {
                                "Mozilla/5.0 (Linux; Android 14; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.6613.88 Mobile Safari/537.36"
                            }
                        }

                        val webViewInstance = this
                        CookieManager.getInstance().apply {
                            setAcceptCookie(true)
                            setAcceptThirdPartyCookies(webViewInstance, true)
                            flush()
                        }

                        val bridge = AutomationBridge(
                            onLogReceived = { logEvent ->
                                lastLogMessage = logEvent.message
                            },
                            onImageReceived = { imgEvent ->
                                onSaveGeneratedImage(imgEvent.fileName, imgEvent.folderPath, imgEvent.base64Data)
                                onShowStatus("تم حفظ الصورة في الأرشيف: ${imgEvent.fileName}")
                            },
                            onStatusUpdate = { status ->
                                automationStatus = status
                            },
                            onSessionImport = { sessionJson ->
                                onImportSessionJson(sessionJson)
                                onShowStatus("تم استيراد المحادثة بنجاح إلى المنظومة 🚀")
                            },
                            pendingPromptsProvider = { pendingPrompts }
                        )

                        addJavascriptInterface(bridge, "GoldenAndroidBridge")

                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                super.onPageStarted(view, url, favicon)
                                isPageLoading = true
                                if (url != null && url != urlInput) {
                                    urlInput = url
                                    currentUrl = url
                                }
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                isPageLoading = false
                                if (isUserscriptEnabled) {
                                    injectScriptIntoWeb(view)
                                }
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                super.onReceivedError(view, request, error)
                                if (request?.isForMainFrame == true) {
                                    automationStatus = "تنبيه شبكة: ${error?.description ?: "خطأ في التحميل"}"
                                }
                            }
                        }

                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                pageProgress = newProgress / 100f
                                if (newProgress == 100) {
                                    isPageLoading = false
                                }
                            }
                        }

                        loadUrl(currentUrl)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

private fun injectScriptIntoWeb(webView: WebView?) {
    if (webView == null) return
    val jsCode = GoldenUserScript.getFullUserscriptJs(8154)
    webView.evaluateJavascript(jsCode, null)
}
