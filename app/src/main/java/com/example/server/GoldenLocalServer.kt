package com.example.server

import android.content.Context
import android.util.Base64
import android.util.Log
import com.example.engine.GoldenSanitizer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketException

data class ServerStatistics(
    val isRunning: Boolean = false,
    val port: Int = 8154,
    val totalUploads: Int = 0,
    val totalBytesReceived: Long = 0,
    val lastUploadedFile: String? = null,
    val lastUploadTime: Long = 0L
)

class GoldenLocalServer private constructor(private val context: Context) {

    private var serverSocket: ServerSocket? = null
    private var serverJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _serverStats = MutableStateFlow(ServerStatistics())
    val serverStats = _serverStats.asStateFlow()

    private val baseStorageDir: File by lazy {
        val dir = File(context.getExternalFilesDir(null) ?: context.filesDir, "الرفيق_الذهبي/02_الوسائط_والأوصاف_البصرية")
        if (!dir.exists()) dir.mkdirs()
        dir
    }

    @Synchronized
    fun startServer(port: Int = 8154): Boolean {
        if (serverSocket != null && serverSocket?.isClosed == false) {
            return true
        }

        return try {
            val socket = ServerSocket(port)
            serverSocket = socket
            _serverStats.value = _serverStats.value.copy(isRunning = true, port = port)
            Log.i("GoldenServer", "Server socket listening on port $port")

            serverJob = scope.launch {
                while (!socket.isClosed) {
                    try {
                        val client = socket.accept()
                        launch {
                            handleClientSocket(client)
                        }
                    } catch (e: SocketException) {
                        // Socket closed gracefully
                        break
                    } catch (e: Exception) {
                        Log.e("GoldenServer", "Error accepting client: ${e.message}")
                    }
                }
                _serverStats.value = _serverStats.value.copy(isRunning = false)
            }
            true
        } catch (e: Exception) {
            Log.e("GoldenServer", "Failed to start server on port $port: ${e.message}", e)
            _serverStats.value = _serverStats.value.copy(isRunning = false)
            false
        }
    }

    @Synchronized
    fun stopServer() {
        try {
            serverSocket?.close()
            serverSocket = null
            serverJob?.cancel()
            serverJob = null
            _serverStats.value = _serverStats.value.copy(isRunning = false)
            Log.i("GoldenServer", "Server stopped")
        } catch (e: Exception) {
            Log.e("GoldenServer", "Error stopping server: ${e.message}", e)
        }
    }

    private fun handleClientSocket(client: Socket) {
        try {
            client.soTimeout = 10000
            val input = BufferedInputStream(client.getInputStream())
            val output = BufferedOutputStream(client.getOutputStream())

            // Read request line and headers
            val headerBytes = ByteArrayOutputStream()
            var prev = -1
            var prevPrev = -1
            var prevPrevPrev = -1
            var b: Int

            while (input.read().also { b = it } != -1) {
                headerBytes.write(b)
                if (prevPrevPrev == '\r'.code && prevPrev == '\n'.code && prev == '\r'.code && b == '\n'.code) {
                    break
                }
                prevPrevPrev = prevPrev
                prevPrev = prev
                prev = b
            }

            val headerText = String(headerBytes.toByteArray(), Charsets.ISO_8859_1)
            val headerLines = headerText.split("\r\n")
            if (headerLines.isEmpty() || headerLines[0].isBlank()) {
                client.close()
                return
            }

            val requestParts = headerLines[0].split(" ")
            if (requestParts.size < 2) {
                client.close()
                return
            }

            val method = requestParts[0].uppercase()
            val uri = requestParts[1]

            // Parse headers
            val headers = mutableMapOf<String, String>()
            for (i in 1 until headerLines.size) {
                val line = headerLines[i]
                val idx = line.indexOf(':')
                if (idx > 0) {
                    val key = line.substring(0, idx).trim().lowercase()
                    val value = line.substring(idx + 1).trim()
                    headers[key] = value
                }
            }

            val contentLength = headers["content-length"]?.toIntOrNull() ?: 0
            val contentType = headers["content-type"] ?: ""

            // Read body if exists
            val bodyBytes = if (contentLength > 0) {
                readExactBytes(input, contentLength)
            } else {
                ByteArray(0)
            }

            // Handle CORS OPTIONS preflight
            if (method == "OPTIONS") {
                sendResponse(output, 204, "No Content", "text/plain", ByteArray(0))
                client.close()
                return
            }

            val cleanPath = uri.substringBefore('?')

            when {
                cleanPath == "/ping" -> {
                    val json = JSONObject().apply {
                        put("status", "ok")
                        put("app", "الرفيق الذهبي")
                        put("version", "v15.0")
                        put("message", "Golden Companion Server is active and listening")
                    }
                    sendJsonResponse(output, 200, json.toString())
                }

                cleanPath == "/status" -> {
                    val stats = _serverStats.value
                    val filesList = baseStorageDir.listFiles() ?: emptyArray()
                    val totalSize = filesList.sumOf { it.length() }

                    val json = JSONObject().apply {
                        put("status", if (stats.isRunning) "online" else "offline")
                        put("port", stats.port)
                        put("total_files", filesList.size)
                        put("total_size", formatBytes(totalSize))
                        put("total_uploads_session", stats.totalUploads)
                        put("last_file", stats.lastUploadedFile ?: "")
                        put("storage_path", baseStorageDir.absolutePath)
                    }
                    sendJsonResponse(output, 200, json.toString())
                }

                cleanPath == "/upload" && method == "POST" -> {
                    var savedFileName = "IMG_${GoldenSanitizer.formatTimestampForFilename()}.png"
                    var targetFolder = "عام"
                    var fileBytes = bodyBytes

                    if (contentType.contains("application/json", ignoreCase = true)) {
                        // Support JSON payload { "fileName": "...", "folder": "...", "base64": "..." }
                        try {
                            val jsonStr = String(bodyBytes, Charsets.UTF_8)
                            val jsonObj = JSONObject(jsonStr)
                            val b64 = jsonObj.optString("base64", "")
                            targetFolder = jsonObj.optString("folder", "عام")
                            val name = jsonObj.optString("fileName", "")
                            if (name.isNotBlank()) savedFileName = name

                            if (b64.isNotBlank()) {
                                val cleanB64 = if (b64.contains(",")) b64.substringAfter(",") else b64
                                fileBytes = Base64.decode(cleanB64, Base64.DEFAULT)
                            }
                        } catch (e: Exception) {
                            Log.e("GoldenServer", "Error parsing JSON upload: ${e.message}")
                        }
                    } else if (contentType.contains("multipart/form-data", ignoreCase = true)) {
                        val boundary = contentType.substringAfter("boundary=").trim().removeSurrounding("\"")
                        val parts = parseMultipart(bodyBytes, boundary)
                        targetFolder = parts["folder"]?.let { String(it, Charsets.UTF_8) } ?: "عام"
                        val parsedName = parts["fileName"]?.let { String(it, Charsets.UTF_8) }
                        if (!parsedName.isNullOrBlank()) {
                            savedFileName = parsedName
                        }
                        fileBytes = parts["image"] ?: parts["file"] ?: bodyBytes
                    }

                    saveImageToFile(targetFolder, savedFileName, fileBytes)

                    _serverStats.value = _serverStats.value.let {
                        it.copy(
                            totalUploads = it.totalUploads + 1,
                            totalBytesReceived = it.totalBytesReceived + fileBytes.size,
                            lastUploadedFile = savedFileName,
                            lastUploadTime = System.currentTimeMillis()
                        )
                    }

                    val jsonResp = JSONObject().apply {
                        put("status", "success")
                        put("filename", savedFileName)
                        put("folder", targetFolder)
                        put("size_bytes", fileBytes.size)
                        put("message", "تم استلام الصورة وحفظها في التخزين المنظم بنجاح")
                    }
                    sendJsonResponse(output, 200, jsonResp.toString())
                }

                else -> {
                    val notFound = JSONObject().apply {
                        put("status", "not_found")
                        put("message", "Endpoint $uri not found")
                    }
                    sendJsonResponse(output, 404, notFound.toString())
                }
            }

            client.close()
        } catch (e: Exception) {
            Log.e("GoldenServer", "Error in client handler: ${e.message}", e)
            try { client.close() } catch (_: Exception) {}
        }
    }

    private fun sendJsonResponse(output: BufferedOutputStream, statusCode: Int, json: String) {
        val bytes = json.toByteArray(Charsets.UTF_8)
        val statusText = if (statusCode == 200) "OK" else if (statusCode == 404) "Not Found" else "Error"
        sendResponse(output, statusCode, statusText, "application/json; charset=utf-8", bytes)
    }

    private fun sendResponse(
        output: BufferedOutputStream,
        statusCode: Int,
        statusText: String,
        contentType: String,
        body: ByteArray
    ) {
        val header = buildString {
            append("HTTP/1.1 $statusCode $statusText\r\n")
            append("Content-Type: $contentType\r\n")
            append("Content-Length: ${body.size}\r\n")
            append("Access-Control-Allow-Origin: *\r\n")
            append("Access-Control-Allow-Methods: GET, POST, OPTIONS, HEAD\r\n")
            append("Access-Control-Allow-Headers: *\r\n")
            append("Connection: close\r\n")
            append("\r\n")
        }
        output.write(header.toByteArray(Charsets.ISO_8859_1))
        if (body.isNotEmpty()) {
            output.write(body)
        }
        output.flush()
    }

    private fun readExactBytes(stream: InputStream, count: Int): ByteArray {
        val buffer = ByteArray(count)
        var totalRead = 0
        while (totalRead < count) {
            val read = stream.read(buffer, totalRead, count - totalRead)
            if (read == -1) break
            totalRead += read
        }
        return if (totalRead == count) buffer else buffer.copyOf(totalRead)
    }

    private fun saveImageToFile(folderName: String, fileName: String, bytes: ByteArray) {
        val safeFolder = GoldenSanitizer.sanitizeFilename(folderName)
        val folder = File(baseStorageDir, safeFolder)
        if (!folder.exists()) folder.mkdirs()

        val safeName = if (fileName.endsWith(".png", ignoreCase = true) || fileName.endsWith(".jpg", ignoreCase = true)) {
            fileName
        } else {
            "$fileName.png"
        }

        val targetFile = File(folder, safeName)
        targetFile.writeBytes(bytes)
        Log.i("GoldenServer", "Saved file to: ${targetFile.absolutePath} (${bytes.size} bytes)")
    }

    private fun parseMultipart(body: ByteArray, boundary: String): Map<String, ByteArray> {
        val result = mutableMapOf<String, ByteArray>()
        val bodyStr = String(body, Charsets.ISO_8859_1)
        val delimiter = "--$boundary"
        val parts = bodyStr.split(delimiter)

        for (part in parts) {
            if (part.isBlank() || part.startsWith("--")) continue
            val headerBodySplit = part.split("\r\n\r\n", limit = 2)
            if (headerBodySplit.size < 2) continue

            val header = headerBodySplit[0]
            val content = headerBodySplit[1].removeSuffix("\r\n")

            val nameMatch = Regex("name=\"([^\"]+)\"").find(header)
            val filenameMatch = Regex("filename=\"([^\"]+)\"").find(header)

            val fieldName = nameMatch?.groupValues?.get(1) ?: continue
            if (filenameMatch != null) {
                result["fileName"] = filenameMatch.groupValues[1].toByteArray(Charsets.UTF_8)
            }
            result[fieldName] = content.toByteArray(Charsets.ISO_8859_1)
        }
        return result
    }

    private fun formatBytes(bytes: Long): String {
        return when {
            bytes >= 1024 * 1024 * 1024 -> String.format("%.2f GB", bytes.toDouble() / (1024 * 1024 * 1024))
            bytes >= 1024 * 1024 -> String.format("%.2f MB", bytes.toDouble() / (1024 * 1024))
            bytes >= 1024 -> String.format("%.2f KB", bytes.toDouble() / 1024)
            else -> "$bytes B"
        }
    }

    companion object {
        @Volatile
        private var instance: GoldenLocalServer? = null

        fun getInstance(context: Context): GoldenLocalServer {
            return instance ?: synchronized(this) {
                instance ?: GoldenLocalServer(context.applicationContext).also { instance = it }
            }
        }
    }
}
