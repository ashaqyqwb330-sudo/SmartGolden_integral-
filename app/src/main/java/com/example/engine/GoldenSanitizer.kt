package com.example.engine

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.regex.Pattern

object GoldenSanitizer {

    private val STOP_WORDS = listOf(
        "التاريخ", "الحالة الراهنة", "المقرر الح", "الموقف الفوري",
        "النسخة النهائية", "الكاملة", "النهائي", "الأخير",
        "الجزء", "ج", "جـ", "ج1", "ج2", "ج3", "ج4",
        "Part", "part", "Vol", "vol", "Chapter", "chapter",
        "Final", "Complete", "Ultimate", "Full"
    )

    fun sanitizeFilename(name: String?): String {
        if (name.isNullOrBlank()) return "غير_معروف"
        var clean = name
        // Strip HTML tags
        clean = clean.replace(Regex("<[^>]+>"), "")
        clean = clean.replace(Regex("\\{[^}]*\\}"), "")
        clean = clean.replace(Regex("\\[[^\\]]*\\]"), "")
        clean = clean.replace(Regex("\\([^)]*\\)"), "")
        clean = clean.replace(Regex("[\\\\/*?:\"<>|]"), "")
        clean = clean.replace(Regex("\\b\\d{4}-\\d{2}-\\d{2}\\b"), "")
        clean = clean.replace(Regex("\\b\\d{2}/\\d{2}/\\d{4}\\b"), "")

        for (word in STOP_WORDS) {
            clean = clean.replace(Regex("(?i)\\b${Pattern.quote(word)}\\b"), "")
        }

        clean = clean.replace(Regex("^[\\s#@\\.\\-_]+"), "")
        clean = clean.replace(Regex("[\\s#@\\.\\-_]+$"), "")
        clean = clean.replace(Regex("\\s+"), " ").trim()

        if (clean.length > 60) {
            val truncated = clean.substring(0, 60)
            clean = if (truncated.contains(" ")) {
                truncated.substringBeforeLast(" ")
            } else {
                truncated
            }
        }

        if (clean.isBlank() || clean.all { it.isDigit() }) {
            return "غير_معروف"
        }
        return clean
    }

    fun formatTimestamp(ts: Long): String {
        return try {
            val adjusted = if (ts > 100_000_000_000L) ts else ts * 1000L
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            sdf.format(Date(adjusted))
        } catch (e: Exception) {
            ""
        }
    }

    fun formatDateForFilename(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault())
        return sdf.format(Date())
    }

    fun cleanSnippet(text: String?, maxLen: Int = 120): String {
        if (text.isNullOrBlank()) return ""
        val clean = text.replace(Regex("<[^>]+>"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        return if (clean.length > maxLen) clean.substring(0, maxLen) + "..." else clean
    }

    fun safePart(text: String, maxLen: Int = 15): String {
        return text.replace(Regex("[/\\\\?%*:|\"<>]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(maxLen)
    }

    fun extractUnitNumber(filename: String): Int {
        val match = Regex("(\\d{2})_").find(filename)
        return match?.groupValues?.get(1)?.toIntOrNull() ?: 999
    }

    fun extractSmartId(fileName: String): String {
        val nameWithoutExt = fileName.replace(Regex("\\.html?$", RegexOption.IGNORE_CASE), "")
        val mskMatch = Regex("^([A-Za-z]+_[A-Za-z]+_\\d+)").find(nameWithoutExt)
        if (mskMatch != null) return mskMatch.groupValues[1]

        val numMatch = Regex("^(\\d+)").find(nameWithoutExt)
        if (numMatch != null) {
            val unitNum = numMatch.groupValues[1]
            val rest = nameWithoutExt.substring(unitNum.length).replace(Regex("^[\\s_\\-🧬]+"), "")
            val firstWord = rest.split(Regex("[\\s_\\-]+")).firstOrNull()?.takeIf { it.isNotBlank() } ?: "وحدة"
            return "UNIT$unitNum $firstWord"
        }

        val words = nameWithoutExt.split(Regex("[\\s_\\-]+")).filter { it.isNotBlank() }
        return words.take(3).joinToString(" ").ifEmpty { "UNIT01" }
    }

    fun buildIdealFilename(id: String, number: String, medium: String, tool: String, desc: String): String {
        val parts = mutableListOf<String>()
        if (number.isNotBlank()) parts.add(number.padStart(3, '0'))
        if (id.isNotBlank()) parts.add(safePart(id, 20))
        if (tool.isNotBlank()) parts.add(safePart(tool, 12))
        if (medium.isNotBlank()) parts.add(safePart(medium, 15))
        if (desc.isNotBlank()) {
            val cleanDesc = desc.replace(Regex("\\s+"), " ").trim().take(30)
            parts.add(cleanDesc)
        }
        parts.add(formatDateForFilename())
        val name = parts.joinToString(" ").replace(Regex("\\s+"), " ").trim().take(200)
        return "$name.png"
    }

    fun formatSize(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        val k = 1024.0
        val sizes = arrayOf("B", "KB", "MB", "GB", "TB")
        val i = (Math.log(bytes.toDouble()) / Math.log(k)).toInt().coerceIn(0, sizes.size - 1)
        val value = bytes / Math.pow(k, i.toDouble())
        return String.format(Locale.US, "%.1f %s", value, sizes[i])
    }
}
