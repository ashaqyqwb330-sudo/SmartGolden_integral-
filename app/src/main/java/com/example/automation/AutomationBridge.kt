package com.example.automation

import android.webkit.JavascriptInterface
import com.example.model.VisualDescriptionEntity
import org.json.JSONArray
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
    private val onStatusUpdate: (String) -> Unit,
    private val onSessionImport: (String) -> Unit,
    private val pendingPromptsProvider: () -> List<VisualDescriptionEntity>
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
    fun importSessionJson(jsonContent: String) {
        onSessionImport(jsonContent)
    }

    @JavascriptInterface
    fun getPendingPromptsJson(): String {
        val list = pendingPromptsProvider()
        val arr = JSONArray()
        for (item in list) {
            val obj = JSONObject().apply {
                put("id", item.id)
                put("unitNumber", item.unitNumber)
                put("componentType", item.componentType)
                put("number", item.number)
                put("medium", item.medium)
                put("tool", item.tool)
                put("descArabic", item.descArabic)
                put("promptEnglish", item.promptEnglish)
                put("sourceFile", item.sourceFile)
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    @JavascriptInterface
    fun getIdealFilename(commandText: String): String {
        return com.example.engine.GoldenParserEngine.generateIdealFilename(commandText)
    }
}
