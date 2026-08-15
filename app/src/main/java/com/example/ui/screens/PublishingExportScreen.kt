package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextSnippet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChatSessionEntity
import com.example.model.MergedBookEntity
import com.example.ui.theme.GoldenGold
import com.example.ui.theme.GoldenGreenSuccess
import com.example.ui.theme.GoldenNavyDark
import com.example.ui.theme.GoldenNavyPrimary
import com.example.ui.theme.GoldenPurple

data class ExportFormatOption(
    val id: String,
    val title: String,
    val description: String,
    val extension: String,
    val icon: ImageVector,
    val color: Color
)

@Composable
fun PublishingExportScreen(
    sessions: List<ChatSessionEntity>,
    books: List<MergedBookEntity>,
    onTriggerExport: (String) -> Unit,
    onSharePackage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val exportFormats = listOf(
        ExportFormatOption(
            id = "HTML",
            title = "العارض التفاعلي الموحد (HTML Package)",
            description = "ملف تفاعلي متكامل يعمل دون إنترنت مع فهارس متحركة وبحث لحظي وطرق عرض مرنة.",
            extension = ".html",
            icon = Icons.Default.Language,
            color = Color(0xFF3B82F6)
        ),
        ExportFormatOption(
            id = "DOCX",
            title = "مستند مايكروسوفت وورد (Academic DOCX)",
            description = "مهيأ وفق هوامش A4/A5 القياسية والخطوط الأكاديمية الرسمية للطباعة والمراجعة الجامعية.",
            extension = ".docx",
            icon = Icons.Default.Description,
            color = Color(0xFF2563EB)
        ),
        ExportFormatOption(
            id = "MD",
            title = "ماركداون غني (Standard Markdown)",
            description = "نصوص Markdown نقية متوافقة مع Obsidian و GitHub وأدوات التوثيق المتقدمة.",
            extension = ".md",
            icon = Icons.Default.TextSnippet,
            color = Color(0xFF10B981)
        ),
        ExportFormatOption(
            id = "JSON",
            title = "قاعدة بيانات JSON الهيكلية (Raw Data Archive)",
            description = "أرشيف كامل يحتوي على المحادثات، الكتل، الأوصاف البصرية، والبيانات الوصفية.",
            extension = ".json",
            icon = Icons.Default.MenuBook,
            color = GoldenGold
        ),
        ExportFormatOption(
            id = "TXT",
            title = "نص أكاديمي منسق (Formatted Plain Text)",
            description = "نسخة خفيفة خالية من التعقيدات للقراءة السريعة والأرشفة النصية البسيطة.",
            extension = ".txt",
            icon = Icons.Default.TextSnippet,
            color = Color(0xFF8B5CF6)
        )
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = GoldenNavyDark),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("publishing_header_card")
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.Publish,
                        contentDescription = null,
                        tint = GoldenGold,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "محرك النشر والتصدير الشامل (Publishing Engine v15)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                }
                Text(
                    text = "تحويل المحادثات والكتب المصهورة إلى 5 صيغ قياسية قابلة للنشر والطباعة والمشاركة الفورية.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCBD5E1)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "اختر صيغة التصدير المستهدفة:",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Button(
                onClick = onSharePackage,
                colors = ButtonDefaults.buttonColors(containerColor = GoldenGreenSuccess),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("share_archive_package_btn")
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Text(" مشاركة الحزمة 📤", fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize().testTag("export_options_list")
        ) {
            items(exportFormats, key = { it.id }) { format ->
                ExportFormatCard(
                    format = format,
                    onExport = { onTriggerExport(format.id) }
                )
            }
        }
    }
}

@Composable
fun ExportFormatCard(
    format: ExportFormatOption,
    onExport: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("export_card_${format.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = format.color.copy(alpha = 0.15f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = format.icon,
                        contentDescription = null,
                        tint = format.color,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = format.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        color = GoldenNavyPrimary,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = format.extension,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldenGold,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = format.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = onExport,
                colors = ButtonDefaults.buttonColors(containerColor = GoldenNavyPrimary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("export_action_btn_${format.id}")
            ) {
                Text("تصدير", color = GoldenGold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }
    }
}
