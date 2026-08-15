package com.example.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.automation.AutomationBridge
import com.example.automation.AutomationLogEvent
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
    onShowStatus: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTargetEngine by remember { mutableStateOf("GEMINI") } // GEMINI or DEEPSEEK
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var currentUrl by remember {
        mutableStateOf("https://gemini.google.com")
    }
    var isAutomating by remember { mutableStateOf(false) }
    var logs by remember { mutableStateOf(listOf<AutomationLogEvent>()) }
    var automationStatus by remember { mutableStateOf("الرفيق الذكي جاهز للأتمتة") }

    val pendingPrompts = remember(visualDescriptions) {
        visualDescriptions.filter { it.status == "pending" }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Automation Banner
        Card(
            colors = CardDefaults.cardColors(containerColor = GoldenNavyDark),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("automation_hub_header")
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = GoldenGold)
                        Text(
                            text = "محطة الأتمتة المدمجة (Native Smart Companion)",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }
                    Surface(
                        color = if (isAutomating) GoldenGreenSuccess else GoldenAccentOrange,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (isAutomating) "⚡ جاري التنفيذ" else "🟢 خامل",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = "تشغيل سكريبتات الأتمتة v12.0 و v3.5 مباشرة من التطبيق لتوليد الأوصاف البصرية وسحب وتسمية الصور تلقائياً.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCBD5E1)
                )

                // Select Engine Tabs
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedTargetEngine == "GEMINI",
                        onClick = {
                            selectedTargetEngine = "GEMINI"
                            currentUrl = "https://gemini.google.com"
                            webViewRef?.loadUrl(currentUrl)
                        },
                        label = { Text("Google Gemini") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldenNavyPrimary,
                            selectedLabelColor = GoldenGold
                        )
                    )
                    FilterChip(
                        selected = selectedTargetEngine == "DEEPSEEK",
                        onClick = {
                            selectedTargetEngine = "DEEPSEEK"
                            currentUrl = "https://chat.deepseek.com"
                            webViewRef?.loadUrl(currentUrl)
                        },
                        label = { Text("DeepSeek Chat") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldenNavyPrimary,
                            selectedLabelColor = GoldenGold
                        )
                    )
                }
            }
        }

        // Action & Controller Bar
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "📋 الأوامر قيد الانتظار: ${pendingPrompts.size} أمر",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = automationStatus,
                        fontSize = 11.sp,
                        color = GoldenBlueInfo
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = {
                            isAutomating = !isAutomating
                            if (isAutomating) {
                                automationStatus = "جاري حقن أوامر التوليد البصري..."
                                injectAutomationScript(webViewRef, pendingPrompts)
                            } else {
                                automationStatus = "تم إيقاف الأتمتة مؤقتاً"
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isAutomating) Color(0xFFEF4444) else GoldenNavyPrimary
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isAutomating) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = GoldenGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isAutomating) " إيقاف" else " تشغيل الأتمتة",
                            color = GoldenGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }

                    IconButton(
                        onClick = { webViewRef?.reload() }
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "تحديث", tint = GoldenGold)
                    }
                }
            }
        }

        // Embedded Automation WebView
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
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.databaseEnabled = true
                        settings.setSupportZoom(true)
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false
                        settings.userAgentString = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"

                        CookieManager.getInstance().setAcceptCookie(true)
                        CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

                        val bridge = AutomationBridge(
                            onLogReceived = { logEvent ->
                                logs = listOf(logEvent) + logs.take(20)
                            },
                            onImageReceived = { imgEvent ->
                                onSaveGeneratedImage(imgEvent.fileName, imgEvent.folderPath, imgEvent.base64Data)
                                onShowStatus("تم استلام وحفظ صورة: ${imgEvent.fileName}")
                            },
                            onStatusUpdate = { status ->
                                automationStatus = status
                            }
                        )

                        addJavascriptInterface(bridge, "GoldenAndroidBridge")

                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                // Inject Core Listener
                                view?.evaluateJavascript(
                                    """
                                    console.log('Golden Native Bridge Initialized');
                                    window.AndroidAutomationActive = true;
                                    """.trimIndent(), null
                                )
                            }
                        }

                        webChromeClient = WebChromeClient()
                        loadUrl(currentUrl)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

private fun injectAutomationScript(webView: WebView?, prompts: List<VisualDescriptionEntity>) {
    if (webView == null || prompts.isEmpty()) return

    val firstPrompt = prompts.first()
    val fullCommand = """
        [ID:${firstPrompt.id}]
        📋 رقم الوسيط: ${firstPrompt.number}
        🖼️ الوسيط البصري: ${firstPrompt.medium}
        📐 الوسيلة: ${firstPrompt.tool}
        📝 الوصف العربي:
        ${firstPrompt.descArabic}
        🌐 الأمر الإنجليزي:
        ${firstPrompt.promptEnglish}
        📁 الملف المصدر: ${firstPrompt.sourceFile}
    """.trimIndent().replace("\n", "\\n").replace("'", "\\'")

    val script = """
        (function() {
            try {
                if (window.GoldenAndroidBridge) {
                    window.GoldenAndroidBridge.postStatus('جاري إرسال الأمر: ${firstPrompt.id}');
                }
                const editor = document.querySelector('div.ql-editor[aria-label*="Gemini"]') || 
                               document.querySelector('textarea[placeholder*="DeepSeek"]');
                if (editor) {
                    if (editor.tagName === 'TEXTAREA') {
                        editor.value = '$fullCommand';
                        editor.dispatchEvent(new Event('input', { bubbles: true }));
                    } else {
                        editor.textContent = '$fullCommand';
                        editor.dispatchEvent(new Event('input', { bubbles: true }));
                    }
                    setTimeout(() => {
                        const sendBtn = document.querySelector('button[aria-label*="إرسال"]') || 
                                        document.querySelector('div.ds-button--primary');
                        if (sendBtn) sendBtn.click();
                        if (window.GoldenAndroidBridge) {
                            window.GoldenAndroidBridge.postLog('تم إرسال أمر التوليد بنجاح', 'success');
                        }
                    }, 800);
                } else {
                    if (window.GoldenAndroidBridge) {
                        window.GoldenAndroidBridge.postLog('لم يتم العثور على حقل الإدخال. تأكد من تسجيل الدخول', 'warning');
                    }
                }
            } catch(e) {
                if (window.GoldenAndroidBridge) {
                    window.GoldenAndroidBridge.postLog('خطأ أتمتة: ' + e.message, 'error');
                }
            }
        })();
    """.trimIndent()

    webView.evaluateJavascript(script, null)
}
