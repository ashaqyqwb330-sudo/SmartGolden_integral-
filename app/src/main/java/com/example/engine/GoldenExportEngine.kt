package com.example.engine

import com.example.model.FullChatSession
import org.json.JSONArray
import org.json.JSONObject

object GoldenExportEngine {

    fun exportToMarkdown(session: FullChatSession): String {
        val sb = StringBuilder()
        sb.append("# ${session.session.title}\n\n")
        sb.append("> **النموذج:** ${session.session.modelType} | **المعرف:** `${session.session.id}`\n\n---\n\n")

        for (msg in session.messages) {
            val isUser = msg.entity.role == "USER"
            val roleHeader = if (isUser) "### 👤 المستخدم (Human)" else "### 🤖 المساعد (DeepSeek)"
            val time = msg.entity.timeFormatted
            sb.append("$roleHeader\n*$time*\n\n")

            for (frag in msg.fragments) {
                when {
                    frag.type.contains("THINK", ignoreCase = true) -> {
                        sb.append("> 💭 تفكير (${frag.elapsedSecs}s):\n> ")
                        sb.append(frag.content.replace("\n", "\n> "))
                        sb.append("\n\n")
                    }
                    frag.type == "SEARCH_RESULT" -> {
                        sb.append("🔍 مصادر وبحث:\n${frag.content}\n\n")
                    }
                    else -> {
                        sb.append("${frag.content}\n\n")
                    }
                }
            }
            sb.append("---\n\n")
        }
        return sb.toString().trim()
    }

    fun exportToHtml(session: FullChatSession): String {
        val mdContent = exportToMarkdown(session)
        val title = session.session.title

        return """
            <!DOCTYPE html>
            <html lang="ar" dir="rtl">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>$title - المنصة الذهبية</title>
                <style>
                    ${FoundryMergerEngine.UNIFIED_STYLES}
                </style>
            </head>
            <body>
                <div class="cover-container">
                    <div style="font-size:2.5rem;">📄</div>
                    <div class="cover-title">$title</div>
                    <div class="cover-subtitle">المنصة الذهبية - تصدير أكاديمي</div>
                    <div style="font-size:12pt; opacity:0.7;">📅 ${GoldenSanitizer.formatTimestamp(session.session.insertedAt)} | 📨 ${session.messages.size} رسائل</div>
                </div>
                ${FoundryMergerEngine.cleanInlineStyles(mdContent.replace("\n", "<br>"))}
            </body>
            </html>
        """.trimIndent()
    }

    fun exportToJson(session: FullChatSession): String {
        val root = JSONObject()
        root.put("code", 0)
        root.put("msg", "")

        val dataObj = JSONObject()
        val bizDataObj = JSONObject()

        val chatSessionObj = JSONObject()
        chatSessionObj.put("id", session.session.id)
        chatSessionObj.put("title", session.session.title)
        chatSessionObj.put("model_type", session.session.modelType)
        chatSessionObj.put("inserted_at", session.session.insertedAt)
        chatSessionObj.put("updatedAt", session.session.updatedAt)

        val messagesArr = JSONArray()
        for (m in session.messages) {
            val mObj = JSONObject()
            mObj.put("id", m.entity.messageId)
            mObj.put("role", m.entity.role)
            mObj.put("inserted_at", m.entity.timestamp)

            val fragsArr = JSONArray()
            for (f in m.fragments) {
                val fObj = JSONObject()
                fObj.put("type", f.type)
                fObj.put("content", f.content)
                fObj.put("elapsedSecs", f.elapsedSecs)
                fragsArr.put(fObj)
            }
            mObj.put("fragments", fragsArr)
            messagesArr.put(mObj)
        }

        bizDataObj.put("chat_session", chatSessionObj)
        bizDataObj.put("chat_messages", messagesArr)

        dataObj.put("biz_code", 0)
        dataObj.put("biz_msg", "")
        dataObj.put("biz_data", bizDataObj)

        root.put("data", dataObj)
        return root.toString(2)
    }

    fun exportToPlainText(session: FullChatSession): String {
        val sb = StringBuilder()
        sb.append("┌" + "─".repeat(60) + "┐\n")
        sb.append("│ " + session.session.title.padEnd(58) + " │\n")
        sb.append("└" + "─".repeat(60) + "┘\n\n")

        for (m in session.messages) {
            val role = if (m.entity.role == "USER") "👤 المستخدم" else "🤖 المساعد"
            sb.append("=== $role (${m.entity.timeFormatted}) ===\n")
            for (f in m.fragments) {
                if (f.type.contains("THINK", ignoreCase = true)) {
                    sb.append("💭 [تفكير]: ${f.content}\n\n")
                } else {
                    sb.append("${f.content}\n\n")
                }
            }
            sb.append("─".repeat(40) + "\n\n")
        }
        return sb.toString().trim()
    }

    fun exportToWordHtml(session: FullChatSession): String {
        val bodyContent = exportToHtml(session)
        return """
            <html xmlns:o='urn:schemas-microsoft-com:office:office' 
                  xmlns:w='urn:schemas-microsoft-com:office:word' 
                  xmlns='http://www.w3.org/TR/REC-html40'>
            <head>
                <meta charset="utf-8">
                <!--[if gte mso 9]>
                <xml>
                <w:WordDocument>
                    <w:View>Print</w:View>
                    <w:Zoom>100</w:Zoom>
                    <w:DoNotOptimizeForBrowser/>
                </w:WordDocument>
                </xml>
                <![endif]-->
                <style>
                    @page Section1 { size: 595.3pt 841.9pt; margin: 70.85pt 70.85pt 70.85pt 70.85pt; mso-header-margin: 35.4pt; mso-footer-margin: 35.4pt; mso-paper-source: 0; }
                    div.Section1 { page: Section1; }
                    body { font-family: 'Times New Roman', serif; font-size: 14pt; direction: rtl; }
                </style>
            </head>
            <body>
                <div class="Section1">
                    $bodyContent
                </div>
            </body>
            </html>
        """.trimIndent()
    }
}
