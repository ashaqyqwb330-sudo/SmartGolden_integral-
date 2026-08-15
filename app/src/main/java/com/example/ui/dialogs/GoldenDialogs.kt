package com.example.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.GoldenAccentOrange
import com.example.ui.theme.GoldenGold
import com.example.ui.theme.GoldenNavyPrimary
import com.example.ui.theme.GoldenNavySurface

@Composable
fun ImportJsonDialog(
    onDismiss: () -> Unit,
    onImport: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var jsonText by remember { mutableStateOf("") }

    val sampleJson = """
    {
      "title": "03_المرئي_المجهري_الأنسجة_والخلايا",
      "model_type": "DeepSeek-V3",
      "inserted_at": 1771000000,
      "chat_messages": [
        {
          "role": "USER",
          "fragments": [{"type": "REQUEST", "content": "اشرح تصنيف النسيج الطلائي البسيط والمطبق مع الأوصاف البصرية للأشكال."}]
        },
        {
          "role": "ASSISTANT",
          "fragments": [
            {
              "type": "THINK",
              "content": "تحليل الأنسجة الطلائية البسيطة (حرشفية، مكعبة، عمادية) والمطبقة وإعداد جدول الأوصاف البصرية.",
              "elapsedSecs": 8
            },
            {
              "type": "RESPONSE",
              "content": "<h1>الأنسجة الطلائية (Epithelial Tissues)</h1>\n<p>تغطي الأنسجة الطلائية السطوح الخارجية وتبطن التجاويف الجسمية.</p>\n<table class=\"visual-media-card\">\n<tr><td>7788</td><td>صورة مجهرية ملونة</td><td>مجهر إلكتروني ماسح</td><td>صورة عالية الدقة للنسيج الطلائي المهدب في القصبة الهوائية</td><td>High magnification SEM microphotograph of pseudostratified ciliated columnar epithelium</td></tr>\n</table>\n```html\n<div class='tissue-box'>النسيج الطلائي البسيط</div>\n```"
            }
          ]
        }
      ]
    }
    """.trimIndent()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = modifier
                .fillMaxWidth(0.92f)
                .padding(16.dp)
                .testTag("import_json_dialog")
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📥 استيراد محادثات JSON (المنصة الذهبية)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "إغلاق")
                    }
                }

                Text(
                    text = "يدعم كافة صيغ DeepSeek و Gemini و ChatGPT (كائن مفرد، مصفوفة محادثات، messageStore، mapping، biz_data):",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { jsonText = sampleJson },
                        modifier = Modifier.testTag("load_sample_json_btn")
                    ) {
                        Text("🧪 ملء نموذج تجريبي", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = { jsonText = "" }
                    ) {
                        Text("مسح", fontSize = 12.sp)
                    }
                }

                OutlinedTextField(
                    value = jsonText,
                    onValueChange = { jsonText = it },
                    label = { Text("الصق كود الـ JSON هنا...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .testTag("import_json_text_field"),
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("إلغاء")
                    }
                    Button(
                        onClick = {
                            if (jsonText.isNotBlank()) {
                                onImport(jsonText)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldenNavyPrimary),
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .testTag("execute_import_json_btn")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(" استيراد ومعالجة", fontWeight = FontWeight.Bold, color = GoldenGold)
                    }
                }
            }
        }
    }
}

@Composable
fun ExportViewerDialog(
    format: String,
    content: String,
    onDismiss: () -> Unit,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = modifier
                .fillMaxWidth(0.95f)
                .padding(16.dp)
                .testTag("export_viewer_dialog")
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📤 معاينة التصدير الأكاديمي ($format)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "إغلاق")
                    }
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                            .verticalScroll(rememberScrollState())
                            .horizontalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = content,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "الحجم: ${content.toByteArray().size} بايت | الأسطر: ${content.lines().size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onCopy(content) },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldenNavyPrimary),
                            modifier = Modifier.testTag("copy_export_content_btn")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(" نسخ المحتوى", color = GoldenGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CompanionPromptDialog(
    promptText: String,
    onDismiss: () -> Unit,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = modifier
                .fillMaxWidth(0.92f)
                .padding(16.dp)
                .testTag("companion_prompt_dialog")
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🤖 أمر الرفيق الذكي (Smart Companion Payload)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "إغلاق")
                    }
                }

                Text(
                    text = "الأمر المهيكل الجاهز للإرسال إلى Gemini أو محرك توليد الصور:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp),
                    colors = CardDefaults.cardColors(containerColor = GoldenNavySurface),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = promptText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            color = GoldenGold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = { onCopy(promptText) },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldenNavyPrimary),
                        modifier = Modifier.testTag("copy_companion_prompt_btn")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text(" نسخ أمر التوليد", color = GoldenGold, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
