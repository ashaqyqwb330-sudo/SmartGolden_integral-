package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.GoldenParserEngine
import com.example.engine.GoldenSanitizer
import com.example.model.ChatSessionEntity
import com.example.model.ExtractedBlock
import com.example.ui.theme.GoldenAccentOrange
import com.example.ui.theme.GoldenBlueInfo
import com.example.ui.theme.GoldenGold
import com.example.ui.theme.GoldenNavyDark
import com.example.ui.theme.GoldenNavyPrimary
import com.example.ui.theme.GoldenNavySurface

@Composable
fun ExtractionEngineScreen(
    sessions: List<ChatSessionEntity>,
    onCopyText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var testInput by remember { mutableStateOf("01_النظري_علم_الأجنة_تطور_القلب_والأوعية_النسخة_النهائية [2026-03-01] (Part 1).html") }
    var selectedLangFilter by remember { mutableStateOf("ALL") }

    val sanitizedTestResult = remember(testInput) {
        GoldenSanitizer.sanitizeFilename(testInput)
    }
    val extractedUnitNum = remember(testInput) {
        GoldenSanitizer.extractUnitNumber(testInput)
    }

    val totalExtractedFiles = sessions.sumOf { it.extractedCount }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Engine Header Stats
        Card(
            colors = CardDefaults.cardColors(containerColor = GoldenNavyDark),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("extraction_engine_header")
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.Engineering,
                        contentDescription = null,
                        tint = GoldenGold,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "محرك الاستخراج والتنقية والتنظيم (Golden Organizer Pro)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    MetricStatItem("إجمالي الملفات المستخرجة", "$totalExtractedFiles ملف", GoldenGold)
                    MetricStatItem("المحادثات المفهرسة", "${sessions.size} محادثة", GoldenBlueInfo)
                    MetricStatItem("حالة المنظومة", "نشطة وجاهزة", GoldenAccentOrange)
                }
            }
        }

        // Live Sanitization & Regex Tester
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Science, contentDescription = null, tint = GoldenAccentOrange)
                    Text(
                        text = "مختبر التنقية والتنظيف التلقائي للأسماء (Sanitizer Lab):",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )
                }

                OutlinedTextField(
                    value = testInput,
                    onValueChange = { testInput = it },
                    label = { Text("أدخل عنوان أو اسم ملف خام للتنقية...") },
                    modifier = Modifier.fillMaxWidth().testTag("sanitizer_lab_input"),
                    singleLine = true
                )

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "✨ الاسم المنقى النهائي: $sanitizedTestResult",
                            fontWeight = FontWeight.Bold,
                            color = GoldenNavyPrimary,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "🔢 رقم الوحدة المستنتج: الوحدة $extractedUnitNum",
                            fontSize = 12.sp,
                            color = GoldenAccentOrange
                        )
                    }
                }
            }
        }

        // Extracted Rules Info
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "⚙️ قواعد محرك الاستخراج المنفذة في Kotlin:",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                RuleBullet("استخراج كتل الأكواد المغلقة ```lang ... ``` وغير المغلقة.")
                RuleBullet("كشف وسوم @builder:file وسحب المسارات وتوليد أسماء الدروس الذكية.")
                RuleBullet("استخراج كتل HTML المستقلة <!DOCTYPE html> والمستندات التعليمية.")
                RuleBullet("تحديد الأدوار USER و ASSISTANT والتفريق الدقيق لمسارات THINK.")
            }
        }
    }
}

@Composable
private fun MetricStatItem(title: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = color)
        Text(text = title, fontSize = 11.sp, color = Color(0xFFCBD5E1))
    }
}

@Composable
private fun RuleBullet(text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "✔", color = GoldenGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Text(text = text, style = MaterialTheme.typography.bodySmall)
    }
}
