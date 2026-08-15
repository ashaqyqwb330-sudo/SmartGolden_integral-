package com.example.engine

import com.example.model.ChatMessageEntity
import com.example.model.ChatSessionEntity
import com.example.model.ExtractedBlock
import com.example.model.FullChatMessage
import com.example.model.FullChatSession
import com.example.model.MessageFragment
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import java.util.regex.Pattern

object GoldenParserEngine {

    private val EXTENSION_MAP = mapOf(
        "html" to ".html", "css" to ".css", "js" to ".js", "javascript" to ".js",
        "py" to ".py", "python" to ".py", "json" to ".json", "md" to ".md",
        "markdown" to ".md", "txt" to ".txt", "" to ".txt", "yaml" to ".yaml",
        "yml" to ".yml", "xml" to ".xml", "svg" to ".svg", "csv" to ".csv",
        "kt" to ".kt", "kotlin" to ".kt", "sql" to ".sql"
    )

    fun parseBulkJson(jsonString: String): List<FullChatSession> {
        val result = mutableListOf<FullChatSession>()
        val trimmed = jsonString.trim()
        if (trimmed.isEmpty()) return result

        try {
            if (trimmed.startsWith("[")) {
                val array = JSONArray(trimmed)
                for (i in 0 until array.length()) {
                    val item = array.optJSONObject(i) ?: continue
                    parseSingleJson(item, i + 1)?.let { result.add(it) }
                }
            } else if (trimmed.startsWith("{")) {
                val root = JSONObject(trimmed)

                // Check for containers: conversations, data, sessionStore, biz_data
                val bizData = root.optJSONObject("data")?.optJSONObject("biz_data")
                if (bizData != null) {
                    parseSingleJson(bizData, 1)?.let { result.add(it) }
                    return result
                }

                var foundArray: JSONArray? = null
                val possibleKeys = listOf("conversations", "data", "sessions")
                for (key in possibleKeys) {
                    val arr = root.optJSONArray(key)
                    if (arr != null) {
                        foundArray = arr
                        break
                    }
                }

                if (foundArray != null) {
                    for (i in 0 until foundArray.length()) {
                        val item = foundArray.optJSONObject(i) ?: continue
                        parseSingleJson(item, i + 1)?.let { result.add(it) }
                    }
                } else if (root.has("sessionStore")) {
                    val store = root.optJSONObject("sessionStore")
                    if (store != null) {
                        var idx = 1
                        for (key in store.keys()) {
                            val item = store.optJSONObject(key) ?: continue
                            parseSingleJson(item, idx++)?.let { result.add(it) }
                        }
                    }
                } else {
                    // Single session object
                    parseSingleJson(root, 1)?.let { result.add(it) }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return result
    }

    private fun parseSingleJson(json: JSONObject, index: Int): FullChatSession? {
        val chatSessionObj = json.optJSONObject("chat_session") ?: json
        var title = json.optString("title", "").ifEmpty {
            chatSessionObj.optString("title", "محادثة_${String.format("%03d", index)}")
        }
        val id = json.optString("id", "").ifEmpty {
            chatSessionObj.optString("id", UUID.randomUUID().toString())
        }
        val modelType = json.optString("model_type", chatSessionObj.optString("model_type", "DeepSeek-V3"))
        val insertedAt = json.optLong("inserted_at", chatSessionObj.optLong("inserted_at", System.currentTimeMillis() / 1000))
        val updatedAt = json.optLong("updatedAt", chatSessionObj.optLong("updatedAt", insertedAt))

        val messagesList = mutableListOf<FullChatMessage>()
        var globalBlockCounter = 0

        // Determine message source: messageStore, mapping, chat_messages, messages
        val rawMessagesArray = json.optJSONArray("chat_messages")
            ?: json.optJSONArray("messages")
            ?: chatSessionObj.optJSONArray("chat_messages")

        if (rawMessagesArray != null) {
            for (m in 0 until rawMessagesArray.length()) {
                val msgObj = rawMessagesArray.optJSONObject(m) ?: continue
                val parsedMsg = parseMessageObject(msgObj, id, m)
                messagesList.add(parsedMsg)
            }
        } else if (json.has("messageStore")) {
            // Handle tree format
            val store = json.optJSONObject("messageStore")
            val rootBranchIds = json.optJSONArray("rootBranchIds")
            if (store != null && rootBranchIds != null && rootBranchIds.length() > 0) {
                var currId = rootBranchIds.optString(0)
                var m = 0
                while (currId.isNotEmpty()) {
                    val msgObj = store.optJSONObject(currId) ?: break
                    messagesList.add(parseMessageObject(msgObj, id, m++))
                    val childIds = msgObj.optJSONArray("childIds")
                    val childIndex = msgObj.optInt("currentChildIndex", 0)
                    currId = if (childIds != null && childIndex < childIds.length()) {
                        childIds.optString(childIndex)
                    } else {
                        ""
                    }
                }
            }
        }

        if (messagesList.isEmpty()) return null

        val safeTitle = GoldenSanitizer.sanitizeFilename(title)
        val folderName = String.format("%03d_%s", index, safeTitle)

        // Count total extracted blocks
        val totalBlocks = messagesList.sumOf { it.extractedBlocks.size }

        val sessionEntity = ChatSessionEntity(
            id = id,
            title = title,
            originalTitle = title,
            modelType = modelType,
            updatedAt = updatedAt,
            insertedAt = insertedAt,
            messageCount = messagesList.size,
            extractedCount = totalBlocks,
            folderName = folderName
        )

        return FullChatSession(sessionEntity, messagesList)
    }

    private fun parseMessageObject(msgObj: JSONObject, sessionId: String, index: Int): FullChatMessage {
        val role = inferRole(msgObj)
        val insertedAt = msgObj.optLong("inserted_at", msgObj.optLong("createdAt", System.currentTimeMillis() / 1000))
        val timeFormatted = GoldenSanitizer.formatTimestamp(insertedAt)

        val fragments = mutableListOf<MessageFragment>()
        val fragsArray = msgObj.optJSONArray("fragments")

        if (fragsArray != null) {
            for (f in 0 until fragsArray.length()) {
                val fObj = fragsArray.optJSONObject(f) ?: continue
                val fType = fObj.optString("type", "RESPONSE")
                val content = fObj.optString("content", "")
                val elapsedSecs = fObj.optInt("elapsedSecs", 0)
                fragments.add(MessageFragment(type = fType, content = content, elapsedSecs = elapsedSecs))
            }
        } else {
            // Fallback for simple message text
            val text = msgObj.optString("content", msgObj.optString("text", ""))
            if (text.isNotEmpty()) {
                fragments.add(MessageFragment(type = if (role == "USER") "REQUEST" else "RESPONSE", content = text))
            }
        }

        // Extract code & html blocks from content and thinking
        val extractedBlocks = mutableListOf<ExtractedBlock>()
        var blockIdx = 1

        for (frag in fragments) {
            val isThinking = frag.type.contains("THINK", ignoreCase = true)
            val blocks = extractAllBlocks(frag.content, isThinking)
            for ((lang, code, thinking, usedBuilder) in blocks) {
                val title = extractTitleFromCode(code, blockIdx, usedBuilder)
                val ext = determineExtension(lang, code)
                val fileName = if (title.endsWith(ext, ignoreCase = true)) {
                    String.format("%02d_%s", blockIdx, title)
                } else {
                    String.format("%02d_%s%s", blockIdx, title, ext)
                }
                extractedBlocks.add(
                    ExtractedBlock(
                        index = blockIdx,
                        lang = lang.ifEmpty { ext.replace(".", "") },
                        code = code,
                        isThinking = thinking,
                        usedBuilder = usedBuilder,
                        title = title,
                        fileName = fileName,
                        sizeBytes = code.toByteArray().size.toLong()
                    )
                )
                blockIdx++
            }
        }

        val messageEntity = ChatMessageEntity(
            sessionId = sessionId,
            messageId = msgObj.optString("id", "msg_$index"),
            role = role,
            timestamp = insertedAt,
            timeFormatted = timeFormatted
        )

        return FullChatMessage(messageEntity, fragments, extractedBlocks)
    }

    fun inferRole(msg: JSONObject): String {
        val role = msg.optString("role", "").uppercase()
        if (role == "USER") return "USER"
        if (role == "ASSISTANT") return "ASSISTANT"

        val frags = msg.optJSONArray("fragments")
        if (frags != null) {
            var hasReq = false
            var hasResp = false
            for (i in 0 until frags.length()) {
                val t = frags.optJSONObject(i)?.optString("type", "") ?: ""
                if (t == "REQUEST") hasReq = true
                if (t == "RESPONSE" || t.contains("THINK")) hasResp = true
            }
            if (hasReq && !hasResp) return "USER"
            if (hasResp && !hasReq) return "ASSISTANT"
        }
        return "ASSISTANT"
    }

    data class RawCodeBlock(
        val lang: String,
        val code: String,
        val isThinking: Boolean,
        val usedBuilder: Boolean
    )

    fun extractAllBlocks(content: String, isThinking: Boolean = false): List<RawCodeBlock> {
        if (content.isBlank()) return emptyList()
        val blocks = mutableListOf<RawCodeBlock>()

        // 1. Closed markdown blocks: ```lang\n...```
        val closedPattern = Pattern.compile("```(\\w*)\\s*\\n(.*?)```", Pattern.DOTALL)
        val matcher = closedPattern.matcher(content)
        var lastEnd = 0
        while (matcher.find()) {
            val lang = matcher.group(1).orEmpty().lowercase()
            var code = matcher.group(2).orEmpty().trim()
            val usedBuilder = code.contains("@builder:file", ignoreCase = true)
            code = code.replace(Regex("<!--\\s*@builder:(?:file|mode|end)\\s*.*?-->", RegexOption.IGNORE_CASE), "").trim()
            if (code.isNotEmpty()) {
                blocks.add(RawCodeBlock(lang, code, isThinking, usedBuilder))
            }
            lastEnd = matcher.end()
        }

        // 2. Unclosed trailing block
        val remaining = content.substring(lastEnd)
        val unclosedPattern = Pattern.compile("```(\\w*)\\s*\\n(.*?)(?=```|\\Z)", Pattern.DOTALL)
        val unclosedMatcher = unclosedPattern.matcher(remaining)
        while (unclosedMatcher.find()) {
            val lang = unclosedMatcher.group(1).orEmpty().lowercase()
            var code = unclosedMatcher.group(2).orEmpty().trim()
            if (code.isNotEmpty() && !blocks.any { it.code == code }) {
                val usedBuilder = code.contains("@builder:file", ignoreCase = true)
                code = code.replace(Regex("<!--\\s*@builder:(?:file|mode|end)\\s*.*?-->", RegexOption.IGNORE_CASE), "").trim()
                if (code.isNotEmpty()) {
                    blocks.add(RawCodeBlock(lang, code, isThinking, usedBuilder))
                }
            }
        }

        // 3. Builder file comment patterns
        val builderPattern = Pattern.compile("<!--\\s*@builder:file\\s+(.+?)\\s*-->(.*?)<!--\\s*@builder:end\\s*-->", Pattern.DOTALL or Pattern.CASE_INSENSITIVE)
        val builderMatcher = builderPattern.matcher(content)
        while (builderMatcher.find()) {
            val path = builderMatcher.group(1).orEmpty().trim()
            val code = builderMatcher.group(2).orEmpty().trim()
            val lang = if (path.contains(".")) path.substringAfterLast(".") else ""
            if (code.isNotEmpty() && !blocks.any { it.code == code }) {
                blocks.add(RawCodeBlock(lang, code, isThinking, true))
            }
        }

        // 4. Standalone HTML documents
        val htmlPattern = Pattern.compile("(<!DOCTYPE html>.*?</html>|<html.*?</html>)", Pattern.DOTALL or Pattern.CASE_INSENSITIVE)
        val htmlMatcher = htmlPattern.matcher(content)
        while (htmlMatcher.find()) {
            val code = htmlMatcher.group(1).orEmpty().trim()
            if (code.isNotEmpty() && !blocks.any { it.code == code }) {
                blocks.add(RawCodeBlock("html", code, isThinking, false))
            }
        }

        return blocks
    }

    fun extractTitleFromCode(code: String, fallbackIndex: Int, usedBuilder: Boolean): String {
        // <title>...</title>
        val titleMatch = Regex("<title>(.+?)</title>", RegexOption.IGNORE_CASE).find(code)
        if (titleMatch != null) {
            val clean = GoldenSanitizer.sanitizeFilename(titleMatch.groupValues[1])
            if (clean.length > 3) return clean
        }

        // <h1>...</h1>
        val h1Match = Regex("<h1[^>]*>(.+?)</h1>", RegexOption.IGNORE_CASE).find(code)
        if (h1Match != null) {
            val clean = GoldenSanitizer.sanitizeFilename(h1Match.groupValues[1])
            if (clean.length > 3) return clean
        }

        // <h2>...</h2>
        val h2Match = Regex("<h2[^>]*>(.+?)</h2>", RegexOption.IGNORE_CASE).find(code)
        if (h2Match != null) {
            val clean = GoldenSanitizer.sanitizeFilename(h2Match.groupValues[1])
            if (clean.length > 3) return clean
        }

        // First sentence
        val plainText = code.replace(Regex("<[^>]+>"), " ").trim()
        if (plainText.length > 15) {
            val firstSentence = plainText.substringBefore(".").trim()
            if (firstSentence.length > 5) {
                val clean = GoldenSanitizer.sanitizeFilename(firstSentence.take(80))
                if (clean.length > 3) return clean
            }
        }

        // Builder filename
        val builderMatch = Regex("<!--\\s*@builder:file\\s+(.+?)\\s*-->", RegexOption.IGNORE_CASE).find(code)
        if (builderMatch != null) {
            val path = builderMatch.groupValues[1].trim()
            val fileName = path.substringAfterLast("/")
            val clean = GoldenSanitizer.sanitizeFilename(fileName)
            if (clean.isNotBlank()) return clean
        }

        return String.format("كتلة_%02d", fallbackIndex)
    }

    fun determineExtension(lang: String, code: String): String {
        if (lang.isNotBlank() && EXTENSION_MAP.containsKey(lang)) {
            return EXTENSION_MAP[lang] ?: ".txt"
        }
        val trimmed = code.trim()
        return when {
            trimmed.startsWith("<!DOCTYPE html>", ignoreCase = true) || trimmed.contains("<html", ignoreCase = true) -> ".html"
            trimmed.startsWith("<?xml", ignoreCase = true) || trimmed.contains("<svg", ignoreCase = true) -> ".svg"
            trimmed.startsWith("{") && trimmed.contains(":") && trimmed.endsWith("}") -> ".json"
            Regex("^(import|from|def|class|if __name__)", RegexOption.MULTILINE).containsMatchIn(code) -> ".py"
            Regex("^[a-zA-Z_][a-zA-Z0-9_]*\\s*\\(.*\\)\\s*\\{", RegexOption.MULTILINE).containsMatchIn(code) -> ".js"
            else -> ".txt"
        }
    }
}
