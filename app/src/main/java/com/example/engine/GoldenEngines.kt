package com.example.engine

import com.example.model.ExtractedBlockEntity
import com.example.model.VisualDescriptionEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.regex.Pattern

object GoldenSanitizer {

    fun sanitizeFilename(raw: String, maxLen: Int = 80): String {
        var clean = raw
            .replace(Regex("""\[\d{4}-\d{2}-\d{2}[^\]]*\]"""), "")
            .replace(Regex("""\(\s*Part\s*\d+\s*\)""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\b(النسخة_النهائية|النهائية|المعدلة|المحدثة|معدل|نهائي)\b"""), "")
            .replace(Regex("""[\/\\?%*:|"<>\.]"""), " ")
            .replace(Regex("""[_\s]+"""), " ")
            .trim()

        if (clean.length > maxLen) {
            clean = clean.substring(0, maxLen).trim()
        }
        return clean.ifBlank { "ملف_أكاديمي" }
    }

    fun extractUnitNumber(text: String): String {
        val pattern = Pattern.compile("""(?:الوحدة|UNIT)\s*(\d+)""", Pattern.CASE_INSENSITIVE)
        val matcher = pattern.matcher(text)
        if (matcher.find()) {
            return matcher.group(1)?.padStart(2, '0') ?: "01"
        }
        val numPattern = Pattern.compile("""^0*(\d+)""")
        val numMatcher = numPattern.matcher(text)
        if (numMatcher.find()) {
            return numMatcher.group(1)?.padStart(2, '0') ?: "01"
        }
        return "01"
    }

    fun formatTimestampForFilename(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US)
        return sdf.format(Date())
    }

    fun formatTimestamp(time: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        return sdf.format(Date(time))
    }

    fun cleanSnippet(text: String, maxLen: Int = 40): String {
        val oneLine = text.replace("\n", " ").trim()
        return if (oneLine.length > maxLen) oneLine.substring(0, maxLen) + "..." else oneLine
    }
}

object GoldenParserEngine {

    fun extractBlocks(messageId: String, sessionId: String, content: String): List<ExtractedBlockEntity> {
        val blocks = mutableListOf<ExtractedBlockEntity>()

        // 1. Check code blocks ```lang ... ```
        val codeBlockRegex = Regex("""```([a-zA-Z0-9_-]*)\n([\s\S]*?)```""")
        val matches = codeBlockRegex.findAll(content)

        var blockIndex = 1
        for (match in matches) {
            val lang = match.groupValues[1].ifBlank { "txt" }
            val code = match.groupValues[2]
            val fileName = "كتلة_${blockIndex}_$lang"

            blocks.add(
                ExtractedBlockEntity(
                    messageId = messageId,
                    sessionId = sessionId,
                    fileName = fileName,
                    lang = lang,
                    code = code
                )
            )
            blockIndex++
        }

        // 2. Check standalone HTML lessons <!DOCTYPE html>
        if (blocks.isEmpty() && content.contains("<!DOCTYPE html>", ignoreCase = true)) {
            val htmlContent = content.substring(content.indexOf("<!DOCTYPE html>", ignoreCase = true))
            blocks.add(
                ExtractedBlockEntity(
                    messageId = messageId,
                    sessionId = sessionId,
                    fileName = "درس_تفاعلي.html",
                    lang = "html",
                    code = htmlContent
                )
            )
        }

        return blocks
    }

    fun parseVisualDescriptionsFromText(text: String, sourceFile: String = "محادثة_مستوردة"): List<VisualDescriptionEntity> {
        val list = mutableListOf<VisualDescriptionEntity>()

        // Regex pattern to extract [ID:...] or tables
        val commandBlockRegex = Regex(
            """\[ID:([^\n\]]+)\][\s\S]*?📋\s*رقم\s*الوسيط\s*:\s*(\d+)[\s\S]*?🖼️\s*الوسيط\s*البصري\s*:\s*([^\n]+)[\s\S]*?📐\s*الوسيلة\s*:\s*([^\n]+)[\s\S]*?📝\s*الوصف\s*العربي\s*:\s*([\s\S]*?)🌐\s*الأمر\s*الإنجليزي\s*:\s*([^\n📁]+)""",
            RegexOption.IGNORE_CASE
        )

        val matches = commandBlockRegex.findAll(text)
        for (m in matches) {
            val id = m.groupValues[1].trim()
            val number = m.groupValues[2].trim()
            val medium = m.groupValues[3].trim()
            val tool = m.groupValues[4].trim()
            val desc = m.groupValues[5].trim()
            val prompt = m.groupValues[6].trim()

            val unit = GoldenSanitizer.extractUnitNumber(id)
            val compType = when {
                id.contains("HISTO", true) || id.contains("نظري") -> "نظري"
                id.contains("LAB", true) || id.contains("عملي") -> "عملي"
                id.contains("VISUAL", true) || id.contains("مرئي") -> "مرئي"
                else -> "أسئلة"
            }

            list.add(
                VisualDescriptionEntity(
                    id = id,
                    unitNumber = unit,
                    componentType = compType,
                    number = number,
                    medium = medium,
                    tool = tool,
                    descArabic = desc,
                    promptEnglish = prompt,
                    sourceFile = sourceFile
                )
            )
        }

        return list
    }

    fun generateIdealFilename(commandText: String): String {
        val idMatch = Regex("""\[ID:(.+?)\]""").find(commandText)?.groupValues?.get(1)?.trim() ?: "VT-GEN"
        val numMatch = Regex("""📋\s*رقم\s*الوسيط\s*:\s*(\d+)""").find(commandText)?.groupValues?.get(1)?.padStart(3, '0') ?: "001"
        val toolMatch = Regex("""📐\s*الوسيلة\s*:\s*(.+?)(?:\n|$)""").find(commandText)?.groupValues?.get(1)?.trim() ?: "توضيح"
        val medMatch = Regex("""🖼️\s*الوسيط\s*البصري\s*:\s*(.+?)(?:\n|$)""").find(commandText)?.groupValues?.get(1)?.trim() ?: "صورة"
        val descMatch = Regex("""📝\s*الوصف العربي\s*:\s*([\s\S]*?)🌐""").find(commandText)?.groupValues?.get(1)?.trim()?.take(30) ?: "وصف_الوسيط"

        val timestamp = GoldenSanitizer.formatTimestampForFilename()
        val safeId = GoldenSanitizer.sanitizeFilename(idMatch, 15)
        val safeDesc = GoldenSanitizer.sanitizeFilename(descMatch, 30)

        return "$numMatch $safeId $toolMatch $medMatch $safeDesc $timestamp.png"
    }
}

object GoldenExportEngine {

    fun generateNativeDocxBytes(title: String, lessons: List<String>, versionTag: String = "v15"): ByteArray {
        val bos = java.io.ByteArrayOutputStream()
        val zos = java.util.zip.ZipOutputStream(bos)

        fun addZipEntry(name: String, content: String) {
            val entry = java.util.zip.ZipEntry(name)
            zos.putNextEntry(entry)
            zos.write(content.toByteArray(Charsets.UTF_8))
            zos.closeEntry()
        }

        // 1. [Content_Types].xml
        addZipEntry(
            "[Content_Types].xml",
            """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
    <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
    <Default Extension="xml" ContentType="application/xml"/>
    <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
</Types>"""
        )

        // 2. _rels/.rels
        addZipEntry(
            "_rels/.rels",
            """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
    <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
</Relationships>"""
        )

        // 3. word/document.xml with RTL Arabic text support
        val docXml = StringBuilder()
        docXml.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
<w:body>
    <w:p>
        <w:pPr><w:jc w:val="center"/><w:bidi/></w:pPr>
        <w:r><w:rPr><w:b/><w:sz w:val="48"/><w:color w:val="B45309"/><w:rtl/></w:rPr><w:t>🏛️ $title</w:t></w:r>
    </w:p>
    <w:p>
        <w:pPr><w:jc w:val="center"/><w:bidi/></w:pPr>
        <w:r><w:rPr><w:i/><w:sz w:val="24"/><w:rtl/></w:rPr><w:t>المنظومة الذهبية للكتب والموسوعات الأكاديمية ($versionTag)</w:t></w:r>
    </w:p>
    <w:p><w:pPr><w:bidi/></w:pPr><w:r><w:t> </w:t></w:r></w:p>
""")

        lessons.forEachIndexed { index, lesson ->
            val cleanText = lesson
                .replace("<[^>]*>".toRegex(), " ")
                .replace("&nbsp;", " ")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .trim()

            docXml.append("""
    <w:p>
        <w:pPr><w:bidi/></w:pPr>
        <w:r><w:rPr><w:b/><w:sz w:val="32"/><w:color w:val="0F172A"/><w:rtl/></w:rPr><w:t>📖 القسم ${index + 1}</w:t></w:r>
    </w:p>
""")
            cleanText.split("\n").forEach { line ->
                val trimmed = line.trim()
                if (trimmed.isNotEmpty()) {
                    docXml.append("""
    <w:p>
        <w:pPr><w:bidi/></w:pPr>
        <w:r><w:rPr><w:sz w:val="24"/><w:rtl/></w:rPr><w:t>${escapeXml(trimmed)}</w:t></w:r>
    </w:p>
""")
                }
            }
        }

        docXml.append("</w:body></w:document>")
        addZipEntry("word/document.xml", docXml.toString())

        zos.finish()
        zos.flush()
        return bos.toByteArray()
    }

    private fun escapeXml(input: String): String {
        return input
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
    }

    fun assembleAcademicBook(title: String, lessons: List<String>, versionTag: String = "v15"): String {
        val tocBuilder = StringBuilder()
        val contentBuilder = StringBuilder()

        lessons.forEachIndexed { index, lessonHtml ->
            val lessonTitle = "الفصل ${index + 1}: ${GoldenSanitizer.sanitizeFilename(title)} - جزء ${index + 1}"
            tocBuilder.append("<li><a href=\"#lesson_$index\">$lessonTitle</a></li>\n")
            contentBuilder.append(
                """
                <section id="lesson_$index" class="academic-lesson-card">
                    <div class="lesson-header">
                        <h2>$lessonTitle</h2>
                        <span class="badge-tag">القالب الأكاديمي $versionTag</span>
                    </div>
                    <div class="lesson-body">
                        $lessonHtml
                    </div>
                </section>
                """.trimIndent()
            )
        }

        return """
        <!DOCTYPE html>
        <html lang="ar" dir="rtl">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>$title</title>
            <style>
                :root {
                    --primary-color: #0F172A;
                    --gold-accent: #D4AF37;
                    --bg-page: #F8FAFC;
                    --text-color: #1E293B;
                }
                body {
                    font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                    background-color: var(--bg-page);
                    color: var(--text-color);
                    margin: 0;
                    padding: 20px;
                    line-height: 1.8;
                }
                .academic-cover {
                    background: linear-gradient(135deg, #0F172A 0%, #1E293B 100%);
                    color: #FFFFFF;
                    padding: 40px 20px;
                    border-radius: 16px;
                    text-align: center;
                    border-bottom: 4px solid var(--gold-accent);
                    margin-bottom: 30px;
                    box-shadow: 0 10px 25px rgba(0,0,0,0.1);
                }
                .academic-cover h1 {
                    color: var(--gold-accent);
                    margin: 0 0 10px 0;
                    font-size: 28px;
                }
                .academic-toc {
                    background: #FFFFFF;
                    border: 1px solid #E2E8F0;
                    padding: 20px;
                    border-radius: 12px;
                    margin-bottom: 30px;
                }
                .academic-toc h3 {
                    margin-top: 0;
                    color: var(--primary-color);
                    border-bottom: 2px solid var(--gold-accent);
                    padding-bottom: 8px;
                }
                .academic-toc ul {
                    list-style-type: square;
                    padding-right: 20px;
                }
                .academic-toc a {
                    color: #2563EB;
                    text-decoration: none;
                    font-weight: 500;
                }
                .academic-lesson-card {
                    background: #FFFFFF;
                    border: 1px solid #E2E8F0;
                    border-radius: 12px;
                    padding: 24px;
                    margin-bottom: 24px;
                    box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05);
                }
                .lesson-header {
                    display: flex;
                    justify-content: space-between;
                    align-items: center;
                    border-bottom: 1px solid #E2E8F0;
                    padding-bottom: 12px;
                    margin-bottom: 16px;
                }
                .badge-tag {
                    background: #FEF3C7;
                    color: #92400E;
                    padding: 4px 10px;
                    border-radius: 6px;
                    font-size: 12px;
                    font-weight: bold;
                }
            </style>
        </head>
        <body>
            <div class="academic-cover">
                <h1>🏛️ $title</h1>
                <p>المنظومة الذهبية للكتب والموسوعات الأكاديمية ($versionTag)</p>
                <small>تم الإنشاء والصهر التلقائي في: ${GoldenSanitizer.formatTimestamp(System.currentTimeMillis())}</small>
            </div>

            <div class="academic-toc">
                <h3>📑 الفهرس التفاعلي العام</h3>
                <ul>
                    $tocBuilder
                </ul>
            </div>

            <div class="lessons-container">
                $contentBuilder
            </div>
        </body>
        </html>
        """.trimIndent()
    }
}
