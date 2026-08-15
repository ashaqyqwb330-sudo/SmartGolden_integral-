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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.VisualDescriptionEntity
import com.example.ui.theme.GoldenAccentOrange
import com.example.ui.theme.GoldenGold
import com.example.ui.theme.GoldenGreenSuccess
import com.example.ui.theme.GoldenNavyDark
import com.example.ui.theme.GoldenNavyPrimary

@Composable
fun VisualIntelligenceScreen(
    visualDescriptions: List<VisualDescriptionEntity>,
    activeComponentFilter: String,
    activeStatusFilter: String,
    onComponentFilterChange: (String) -> Unit,
    onStatusFilterChange: (String) -> Unit,
    onOpenCompanionPrompt: (VisualDescriptionEntity) -> Unit,
    onMarkAsGenerated: (String) -> Unit,
    onCopyText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredList = visualDescriptions.filter { item ->
        (activeComponentFilter == "ALL" || item.componentType == activeComponentFilter) &&
                (activeStatusFilter == "ALL" || item.status == activeStatusFilter)
    }

    val pendingCount = visualDescriptions.count { it.status == "pending" }
    val generatedCount = visualDescriptions.count { it.status == "generated" }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = GoldenNavyDark),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("visual_intelligence_header")
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.Image,
                        contentDescription = null,
                        tint = GoldenGold,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "محرك الاستشعار والوسائط البصرية (Smart Companion v12)",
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
                    MetricItem("إجمالي الأوصاف", "${visualDescriptions.size}", GoldenGold)
                    MetricItem("قيد التوليد", "$pendingCount", GoldenAccentOrange)
                    MetricItem("مكتمل التوليد", "$generatedCount", GoldenGreenSuccess)
                }
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val components = listOf("ALL" to "الكل", "نظري" to "نظري (VT)", "عملي" to "عملي (VP)", "مرئي" to "مرئي (VV)", "أسئلة" to "أسئلة (VQ)")
            items(components) { (key, label) ->
                FilterChip(
                    selected = activeComponentFilter == key,
                    onClick = { onComponentFilterChange(key) },
                    label = { Text(label, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldenNavyPrimary,
                        selectedLabelColor = GoldenGold
                    ),
                    modifier = Modifier.testTag("filter_comp_$key")
                )
            }
        }

        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "لا توجد أوصاف بصرية مطابقة للفلتر المحدد",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize().testTag("visual_descriptions_list")
            ) {
                items(filteredList, key = { it.id }) { item ->
                    VisualDescriptionCard(
                        item = item,
                        onOpenPrompt = { onOpenCompanionPrompt(item) },
                        onMarkGenerated = { onMarkAsGenerated(item.id) },
                        onCopy = onCopyText
                    )
                }
            }
        }
    }
}

@Composable
fun VisualDescriptionCard(
    item: VisualDescriptionEntity,
    onOpenPrompt: () -> Unit,
    onMarkGenerated: () -> Unit,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isGenerated = item.status == "generated"

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("visual_card_${item.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = GoldenNavyPrimary,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = item.id,
                            fontWeight = FontWeight.Bold,
                            color = GoldenGold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "الوحدة ${item.unitNumber} • ${item.componentType}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    color = if (isGenerated) GoldenGreenSuccess.copy(alpha = 0.15f) else GoldenAccentOrange.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = if (isGenerated) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isGenerated) GoldenGreenSuccess else GoldenAccentOrange,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = if (isGenerated) "تم التوليد" else "قيد الانتظار",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isGenerated) GoldenGreenSuccess else GoldenAccentOrange
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "🖼️ الوسيط: ${item.medium}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "📐 الوسيلة: ${item.tool}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = "📝 الوصف العربي: ${item.descArabic}",
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "🌐 Prompt: ${item.promptEnglish}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = GoldenNavyPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(8.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onOpenPrompt,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("open_companion_prompt_${item.id}")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp), tint = GoldenGold)
                    Text(" أمر الرفيق الذكي", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                if (!isGenerated) {
                    Button(
                        onClick = onMarkGenerated,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldenGreenSuccess),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("mark_generated_btn_${item.id}")
                    ) {
                        Text("تمييز كمكتمل ✅", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricItem(title: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = color)
        Text(text = title, fontSize = 11.sp, color = Color(0xFFCBD5E1))
    }
}
