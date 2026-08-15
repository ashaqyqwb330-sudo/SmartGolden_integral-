package com.example.automation

import android.webkit.JavascriptInterface
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import org.json.JSONObject

data class AutomationLogEvent(
    val message: String,
    val type: String, // info, success, error, warning
    val timestamp: Long = System.currentTimeMillis()
)

data class GeneratedImageEvent(
    val fileName: String,
    val folderPath: String,
    val base64Data: String
)

class AutomationBridge(
    private val onLogReceived: (AutomationLogEvent) -> Unit,
    private val onImageReceived: (GeneratedImageEvent) -> Unit,
    private val onStatusUpdate: (String) -> Unit
) {

    @JavascriptInterface
    fun postLog(msg: String, type: String) {
        onLogReceived(AutomationLogEvent(msg, type))
    }

    @JavascriptInterface
    fun postStatus(statusText: String) {
        onStatusUpdate(statusText)
    }

    @JavascriptInterface
    fun saveGeneratedImage(fileName: String, folderPath: String, base64Data: String) {
        onImageReceived(GeneratedImageEvent(fileName, folderPath, base64Data))
    }

    @JavascriptInterface
    fun getIdealFilename(commandText: String): String {
        return com.example.engine.GoldenParserEngine.generateIdealFilename(commandText)
    }
}
