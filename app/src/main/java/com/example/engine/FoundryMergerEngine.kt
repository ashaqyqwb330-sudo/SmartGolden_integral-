package com.example.engine

import com.example.model.FullChatSession
import java.util.regex.Pattern

object FoundryMergerEngine {

    val UNIFIED_STYLES = """
        * { margin:0!important; padding:0!important; box-sizing:border-box!important; }
        body { font-family:'Times New Roman',Times,serif!important; font-size:16pt!important; line-height:1.4!important; color:#0f172a!important; background:white!important; direction:rtl!important; padding:20px; max-width:1000px; margin:auto; }
        h1,h2,h3,h4,h5,h6 { font-family:'Times New Roman',Times,serif!important; font-weight:700!important; margin:0!important; padding:0.3em 0!important; border-bottom:none!important; line-height:1.2!important; }
        h1 { font-size:22pt!important; color:#0b3b5c!important; border-right:8px solid #d35400!important; padding-right:20px!important; background-color:#f0f7ff!important; border-radius:8px 0 0 8px!important; margin-top:20px!important; margin-bottom:15px!important; }
        h2 { font-size:20pt!important; color:#d35400!important; border-bottom:3px solid #0b3b5c!important; padding-bottom:6px!important; display:inline-block!important; margin-top:16px!important; margin-bottom:12px!important; }
        h3 { font-size:18pt!important; color:#0b3b5c!important; background-color:#f8fafc!important; padding:8px 15px!important; border-radius:8px 30px 30px 8px!important; border-right:5px solid #d35400!important; margin-top:14px!important; margin-bottom:10px!important; }
        strong,b { color:#0b3b5c!important; font-weight:700!important; }
        em,i { color:#d35400!important; font-style:italic!important; }
        p { line-height:1.6!important; color:#0f172a!important; margin:8px 0!important; }
        table { direction:rtl!important; border-collapse:collapse!important; width:100%!important; margin:15px 0!important; border:1pt solid black!important; }
        th,td { border:1pt solid black!important; padding:8px 12px!important; text-align:start!important; vertical-align:top!important; font-size:15pt!important; }
        th { background-color:#0b3b5c!important; color:white!important; font-weight:700!important; }
        tbody tr:nth-child(even) td { background-color:#f8fafc!important; }
        ul,ol { padding-right:2rem!important; margin:8px 0!important; }
        li { margin:4px 0!important; line-height:1.4!important; font-size:15pt!important; }
        .md-code-block { border:2px solid #0b3b5c!important; border-radius:12px!important; margin:16px 0!important; overflow:hidden!important; }
        .md-code-block-banner { background-color:#0b3b5c!important; color:white!important; padding:8px 16px!important; font-weight:600!important; font-size:15pt!important; }
        .md-code-block pre { background-color:#1e293b!important; color:#e2e8f0!important; padding:16px!important; overflow-x:auto!important; font-family:'Courier New',monospace!important; font-size:0.95rem!important; }
        hr { border:none!important; height:3px!important; background-color:#0b3b5c!important; margin:25px 0!important; border-radius:3px!important; }
        .cover-container { text-align:center; padding:40px 20px; background:linear-gradient(135deg, #0b192c, #13293d); color:white; border-radius:16px; margin-bottom:30px; border:2px solid #d4af37; box-shadow:0 10px 30px rgba(0,0,0,0.15); }
        .cover-title { font-size:26pt!important; color:#d4af37!important; margin-bottom:10px!important; }
        .cover-subtitle { font-size:18pt!important; color:#e2e8f0!important; margin-bottom:20px!important; }
        .toc-container { background:#f8fafc; border-radius:16px; padding:25px 30px; margin:30px 0; border-right:6px solid #0b3b5c; box-shadow:0 4px 12px rgba(0,0,0,0.05); }
        .toc-title { color:#0b3b5c!important; font-size:1.6rem!important; border-bottom:3px solid #d35400!important; padding-bottom:10px!important; margin-bottom:15px!important; }
        .toc-list { list-style:none!important; padding-right:0!important; }
        .toc-list li { margin-bottom:8px!important; font-size:1rem!important; }
        .toc-list a { color:#d35400!important; text-decoration:none!important; font-weight:600!important; }
        .toc-list a:hover { color:#0b3b5c!important; text-decoration:underline!important; }
        .book-section { margin:40px 0; padding:25px; background:#ffffff; border-radius:12px; border-right:5px solid #0b3b5c; box-shadow:0 2px 8px rgba(0,0,0,0.06); }
        .version-footer { text-align:center; font-size:12pt; color:#888; margin-top:40px; padding-top:20px; border-top:1px solid #ddd; }
        @media print {
            body { background:white!important; color:black!important; }
            .cover-container { border:1px solid #0b3b5c; page-break-after:always; }
            .book-section { page-break-inside:avoid; }
        }
    """.trimIndent()

    fun cleanInlineStyles(html: String): String {
        var clean = html
        val conflictingProps = listOf(
            "line-height", "font-size", "font-family", "margin", "margin-top",
            "margin-bottom", "margin-left", "margin-right", "padding", "padding-top",
            "padding-bottom", "padding-left", "padding-right", "font-weight"
        )
        // Clean style="..." attributes
        val styleAttrPattern = Pattern.compile("style=\"([^\"]*)\"", Pattern.CASE_INSENSITIVE)
        val matcher = styleAttrPattern.matcher(clean)
        val sb = StringBuffer()
        while (matcher.find()) {
            val styleContent = matcher.group(1).orEmpty()
            val newStyles = styleContent.split(";")
                .map { it.trim() }
                .filter { rule ->
                    val prop = rule.substringBefore(":").trim().lowercase()
                    prop.isNotEmpty() && !conflictingProps.contains(prop)
                }
            val replacement = if (newStyles.isNotEmpty()) "style=\"${newStyles.joinToString("; ")}\"" else ""
            matcher.appendReplacement(sb, replacement)
        }
        matcher.appendTail(sb)
        return sb.toString()
    }

    data class UnitLessonItem(
        val unitNumber: Int,
        val componentType: String,
        val title: String,
        val bodyContent: String,
        val sourceFile: String
    )

    fun mergeUnitLessons(
        items: List<UnitLessonItem>,
        megaBookTitle: String = "الوحدات الدراسية المدمجة",
        versionTag: String = "v15_fixed_v2"
    ): String {
        // Order by unit number then component priority
        val componentPriority = mapOf("نظري" to 1, "عملي" to 2, "مرئي" to 3, "أسئلة" to 4, "عروض" to 5, "مراجع" to 6)
        val sortedItems = items.sortedWith(
            compareBy<UnitLessonItem> { it.unitNumber }
                .thenBy { componentPriority[it.componentType] ?: 99 }
                .thenBy { it.title }
        )

        var headingIdCounter = 1
        val tocBuilder = StringBuilder()
        val lessonsBuilder = StringBuilder()

        tocBuilder.append("<div class=\"toc-container\">\n")
        tocBuilder.append("<h2 class=\"toc-title\">📑 فهرس كتب الوحدات الدراسية</h2>\n")
        tocBuilder.append("<ul class=\"toc-list\">\n")

        var currentUnit = -1

        sortedItems.forEachIndexed { index, item ->
            if (item.unitNumber != currentUnit) {
                currentUnit = item.unitNumber
                tocBuilder.append("<li style=\"margin-top:12px;\"><strong>📁 الوحدة ${String.format("%02d", currentUnit)}:</strong></li>\n")
            }

            val anchorId = "lesson_sec_${headingIdCounter++}"
            val cleanTitle = GoldenSanitizer.sanitizeFilename(item.title)
            val badge = "[${item.componentType}]"

            tocBuilder.append("<li style=\"margin-right:20px;\"><a href=\"#$anchorId\">$badge $cleanTitle</a></li>\n")

            lessonsBuilder.append("<div class=\"book-section\" id=\"$anchorId\">\n")
            lessonsBuilder.append("<h1>$badge $cleanTitle</h1>\n")
            lessonsBuilder.append("<div style=\"font-size:0.85em; opacity:0.7; margin-bottom:12px;\">📄 المصدر: ${item.sourceFile} | الوحدة: ${item.unitNumber}</div>\n")
            lessonsBuilder.append(cleanInlineStyles(item.bodyContent))
            lessonsBuilder.append("\n</div>\n<hr>\n")
        }

        tocBuilder.append("</ul>\n</div>\n")

        return """
            <!DOCTYPE html>
            <html lang="ar" dir="rtl">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>$megaBookTitle - المنصة الذهبية</title>
                <style>
                    $UNIFIED_STYLES
                </style>
            </head>
            <body>
                <div class="cover-container">
                    <div style="font-size:3rem; margin-bottom:10px;">🏛️</div>
                    <div class="cover-title">$megaBookTitle</div>
                    <div class="cover-subtitle">نظام المنصة الذهبية الأكاديمي ($versionTag)</div>
                    <div style="font-size:14pt; opacity:0.85;">عدد الكتب المدمجة: ${sortedItems.size} كتاب / درس</div>
                    <div style="font-size:12pt; opacity:0.6; margin-top:15px;">📅 ${GoldenSanitizer.formatTimestamp(System.currentTimeMillis())}</div>
                </div>
                ${tocBuilder}
                ${lessonsBuilder}
                <div class="version-footer">
                    تم إنشاء وتجميع هذا الكتاب الضخم بواسطة <b>المنصة الذهبية</b> – $versionTag<br>
                    إجمالي الفصول والدروس: ${sortedItems.size}
                </div>
            </body>
            </html>
        """.trimIndent()
    }

    fun mergeArchiveConversations(
        sessions: List<FullChatSession>,
        megaBookTitle: String = "أرشيف المحادثات المدمج",
        versionTag: String = "v15_archive_v2"
    ): String {
        var headingIdCounter = 1
        val tocBuilder = StringBuilder()
        val contentBuilder = StringBuilder()

        tocBuilder.append("<div class=\"toc-container\">\n")
        tocBuilder.append("<h2 class=\"toc-title\">📑 فهرس أرشيف المحادثات المدمجة</h2>\n")
        tocBuilder.append("<ul class=\"toc-list\">\n")

        sessions.forEachIndexed { index, fullSession ->
            val anchorId = "archive_sec_${headingIdCounter++}"
            val title = fullSession.session.title
            val msgCount = fullSession.messages.size

            tocBuilder.append("<li><a href=\"#$anchorId\">💬 ${index + 1}. $title ($msgCount رسائل)</a></li>\n")

            contentBuilder.append("<div class=\"book-section\" id=\"$anchorId\">\n")
            contentBuilder.append("<h1>💬 ${index + 1}. $title</h1>\n")
            contentBuilder.append("<div style=\"font-size:0.85em; opacity:0.7; margin-bottom:16px;\">🆔 ${fullSession.session.id} | 📅 ${GoldenSanitizer.formatTimestamp(fullSession.session.insertedAt)}</div>\n")

            for (msg in fullSession.messages) {
                val isUser = msg.entity.role == "USER"
                val roleLabel = if (isUser) "👤 المستخدم" else "🤖 المساعد (DeepSeek)"
                val bgStyle = if (isUser) "background:#f0f7ff; border-right:4px solid #3b82f6;" else "background:#fdfdfd; border-right:4px solid #d4af37;"

                contentBuilder.append("<div style=\"margin-bottom:18px; padding:12px 16px; border-radius:8px; $bgStyle\">\n")
                contentBuilder.append("<div style=\"font-weight:bold; margin-bottom:6px;\">$roleLabel <span style=\"font-size:0.8em; opacity:0.6;\">(${msg.entity.timeFormatted})</span></div>\n")

                for (frag in msg.fragments) {
                    if (frag.type.contains("THINK", ignoreCase = true)) {
                        contentBuilder.append("<details style=\"margin:8px 0; border:1px solid #d4af37; border-radius:6px; padding:6px;\"><summary style=\"cursor:pointer; color:#b45309;\">💭 مسار التفكير (${frag.elapsedSecs} ثانية)</summary><div style=\"white-space:pre-wrap; font-family:monospace; font-size:0.9em; padding:8px;\">${frag.content}</div></details>\n")
                    } else {
                        contentBuilder.append("<div style=\"line-height:1.6;\">${cleanInlineStyles(frag.content)}</div>\n")
                    }
                }
                contentBuilder.append("</div>\n")
            }
            contentBuilder.append("</div>\n<hr>\n")
        }

        tocBuilder.append("</ul>\n</div>\n")

        return """
            <!DOCTYPE html>
            <html lang="ar" dir="rtl">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>$megaBookTitle - المنصة الذهبية</title>
                <style>
                    $UNIFIED_STYLES
                </style>
            </head>
            <body>
                <div class="cover-container">
                    <div style="font-size:3rem; margin-bottom:10px;">📚</div>
                    <div class="cover-title">$megaBookTitle</div>
                    <div class="cover-subtitle">أرشيف المحادثات الشامل للمنصة الذهبية ($versionTag)</div>
                    <div style="font-size:14pt; opacity:0.85;">عدد المحادثات المدمجة: ${sessions.size} محادثة</div>
                    <div style="font-size:12pt; opacity:0.6; margin-top:15px;">📅 ${GoldenSanitizer.formatTimestamp(System.currentTimeMillis())}</div>
                </div>
                ${tocBuilder}
                ${contentBuilder}
                <div class="version-footer">
                    تم إنشاء وتجميع هذا الأرشيف بواسطة <b>المنصة الذهبية</b> – $versionTag
                </div>
            </body>
            </html>
        """.trimIndent()
    }
}
