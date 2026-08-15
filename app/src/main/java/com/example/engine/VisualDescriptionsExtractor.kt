package com.example.engine

import com.example.model.VisualDescriptionEntity
import java.util.regex.Pattern

object VisualDescriptionsExtractor {

    private val PREFIX_MAP = mapOf(
        "نظري" to "VT",
        "عملي" to "VP",
        "مرئي" to "VV",
        "أسئلة" to "VQ",
        "عروض" to "VS",
        "مراجع" to "VR"
    )

    fun extractFromHtml(htmlContent: String, sourceFileName: String = "درس_01.html"): List<VisualDescriptionEntity> {
        val results = mutableListOf<VisualDescriptionEntity>()
        val lessonCode = GoldenSanitizer.extractSmartId(sourceFileName)
        val unitNumber = GoldenSanitizer.extractUnitNumber(sourceFileName).coerceAtLeast(1)

        // 1. Table row pattern matching (common in academy lessons)
        // <td>number</td><td>visual medium</td><td>tool</td><td>arabic desc</td><td>english prompt</td>
        val tableRowPattern = Pattern.compile("<tr[^>]*>([\\s\\S]*?)</tr>", Pattern.CASE_INSENSITIVE)
        val rowMatcher = tableRowPattern.matcher(htmlContent)

        var autoSeq = 100
        while (rowMatcher.find()) {
            val rowContent = rowMatcher.group(1).orEmpty()
            val cellPattern = Pattern.compile("<td[^>]*>([\\s\\S]*?)</td>", Pattern.CASE_INSENSITIVE)
            val cellMatcher = cellPattern.matcher(rowContent)
            val cells = mutableListOf<String>()
            while (cellMatcher.find()) {
                val cleanCell = cellMatcher.group(1).orEmpty().replace(Regex("<[^>]+>"), "").trim()
                cells.add(cleanCell)
            }

            if (cells.size >= 4) {
                val number = cells[0].takeIf { it.all { ch -> ch.isDigit() } } ?: autoSeq++.toString()
                val visualMedium = cells[1]
                val tool = cells.getOrNull(2) ?: "رسم تخطيطي"
                val descArabic = cells.getOrNull(3) ?: ""
                val promptEnglish = cells.getOrNull(4) ?: ""

                if (visualMedium.isNotBlank() || promptEnglish.isNotBlank() || descArabic.isNotBlank()) {
                    val component = classifyComponent(sourceFileName, visualMedium)
                    val prefix = PREFIX_MAP[component] ?: "VT"
                    val uniqueId = "$prefix-${number.padStart(4, '0')}"

                    results.add(
                        VisualDescriptionEntity(
                            id = uniqueId,
                            number = number,
                            medium = visualMedium.ifEmpty { "رسم توضيحي" },
                            tool = tool.ifEmpty { "رسم بياني" },
                            descArabic = descArabic.ifEmpty { visualMedium },
                            promptEnglish = promptEnglish.ifEmpty { "High quality detailed medical diagram of $descArabic" },
                            sourceFile = sourceFileName,
                            componentType = component,
                            status = "pending",
                            unitNumber = unitNumber
                        )
                    )
                }
            }
        }

        // 2. Pattern matching for text markers: 🖼️ or [ID:...] or الوصف البصري
        val cardPattern = Pattern.compile("(\\[ID:(.+?)\\][\\s\\S]*?(?:🌐|📁|$)|🖼️[\\s\\S]*?(?=\\n\\n|🖼️|<hr>|$))", Pattern.CASE_INSENSITIVE)
        val cardMatcher = cardPattern.matcher(htmlContent)

        while (cardMatcher.find()) {
            val block = cardMatcher.group(1).orEmpty().trim()
            if (block.length > 20) {
                val idMatch = Regex("\\[ID:(.+?)\\]").find(block)
                val numMatch = Regex("📋\\s*رقم\\s*الوسيط\\s*:\\s*(\\d+)").find(block)
                val medMatch = Regex("🖼️\\s*الوسيط\\s*البصري\\s*:\\s*(.+?)(?:\\n|$)").find(block)
                val toolMatch = Regex("📐\\s*الوسيلة\\s*:\\s*(.+?)(?:\\n|$)").find(block)
                val descMatch = Regex("📝\\s*الوصف العربي\\s*:\\s*([\\s\\S]*?)(?:🌐|$)").find(block)
                val promptMatch = Regex("🌐\\s*الأمر الإنجليزي\\s*:\\s*([\\s\\S]*?)(?:📁|$)").find(block)

                val number = numMatch?.groupValues?.get(1) ?: (autoSeq++).toString()
                val component = classifyComponent(sourceFileName, medMatch?.groupValues?.get(1).orEmpty())
                val prefix = PREFIX_MAP[component] ?: "VT"
                val id = idMatch?.groupValues?.get(1) ?: "$prefix-${number.padStart(4, '0')}"

                if (!results.any { it.id == id }) {
                    results.add(
                        VisualDescriptionEntity(
                            id = id,
                            number = number,
                            medium = medMatch?.groupValues?.get(1)?.trim() ?: "رسم بياني",
                            tool = toolMatch?.groupValues?.get(1)?.trim() ?: "رسم توضيحي",
                            descArabic = descMatch?.groupValues?.get(1)?.trim() ?: "وصف مرئي للدرس",
                            promptEnglish = promptMatch?.groupValues?.get(1)?.trim() ?: "Detailed illustration",
                            sourceFile = sourceFileName,
                            componentType = component,
                            status = "pending",
                            unitNumber = unitNumber
                        )
                    )
                }
            }
        }

        return results
    }

    private fun classifyComponent(fileName: String, medium: String): String {
        return when {
            fileName.contains("نظري", ignoreCase = true) -> "نظري"
            fileName.contains("عملي", ignoreCase = true) -> "عملي"
            fileName.contains("مرئي", ignoreCase = true) -> "مرئي"
            fileName.contains("أسئلة", ignoreCase = true) || fileName.contains("اسئلة", ignoreCase = true) -> "أسئلة"
            fileName.contains("عروض", ignoreCase = true) -> "عروض"
            fileName.contains("مراجع", ignoreCase = true) -> "مراجع"
            else -> "نظري"
        }
    }

    fun buildSmartCompanionPrompt(entity: VisualDescriptionEntity): String {
        return buildString {
            appendLine("[ID:${entity.id}]")
            appendLine("📋 رقم الوسيط: ${entity.number}")
            appendLine("🖼️ الوسيط البصري: ${entity.medium}")
            appendLine("📐 الوسيلة: ${entity.tool}")
            appendLine("📝 الوصف العربي:")
            appendLine(entity.descArabic)
            appendLine("🌐 الأمر الإنجليزي:")
            appendLine(entity.promptEnglish)
            appendLine("📁 الملف المصدر: ${entity.sourceFile}")
        }
    }
}
