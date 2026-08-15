package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import com.example.ui.theme.GoldenGold
import com.example.ui.theme.GoldenNavyDark
import com.example.ui.theme.GoldenNavyPrimary
import com.example.viewmodel.GoldenNavTab

@Composable
fun GoldenTopBar(
    currentTab: GoldenNavTab,
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = GoldenNavyDark,
        tonalElevation = 4.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = GoldenGold,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = "👑", fontSize = 16.sp)
                    }
                }
                Column {
                    Text(
                        text = "المنصة الذهبية (Golden Platform)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Text(
                        text = "منظومة صهر الأرشيف والأتمتة الذكية v15",
                        fontSize = 11.sp,
                        color = GoldenGold
                    )
                }
            }

            Button(
                onClick = onImportClick,
                colors = ButtonDefaults.buttonColors(containerColor = GoldenNavyPrimary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("topbar_import_btn")
            ) {
                Icon(
                    Icons.Default.FileDownload,
                    contentDescription = null,
                    tint = GoldenGold,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = " استيراد JSON",
                    color = GoldenGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun GoldenBottomNavBar(
    selectedTab: GoldenNavTab,
    onTabSelected: (GoldenNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        containerColor = GoldenNavyDark,
        tonalElevation = 8.dp,
        modifier = modifier.testTag("golden_bottom_nav_bar")
    ) {
        val items = listOf(
            Triple(GoldenNavTab.CHAT_EXPLORER, "المحادثات", Icons.Default.Chat),
            Triple(GoldenNavTab.AUTOMATION_HUB, "الرفيق الذكي", Icons.Default.AutoAwesome),
            Triple(GoldenNavTab.VISUAL_INTELLIGENCE, "الوسائط", Icons.Default.Language),
            Triple(GoldenNavTab.FOUNDRY_MERGER, "الصهر والدمج", Icons.Default.AutoStories),
            Triple(GoldenNavTab.PUBLISHING_EXPORT, "النشر", Icons.Default.Publish),
            Triple(GoldenNavTab.STORAGE_SERVER, "الخادم والتخزين", Icons.Default.Storage)
        )

        items.forEach { (tab, label, icon) ->
            val isSelected = selectedTab == tab
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(tab) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (isSelected) GoldenGold else Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = {
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) GoldenGold else Color.Gray
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = GoldenNavyPrimary
                ),
                modifier = Modifier.testTag("nav_item_${tab.name.lowercase()}")
            )
        }
    }
}
