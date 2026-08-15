package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.GoldenSanitizer
import com.example.model.ChatSessionEntity
import com.example.model.ExtractedBlockEntity
import com.example.model.FullChatMessage
import com.example.model.FullChatSession
import com.example.ui.theme.GoldenAccentOrange
import com.example.ui.theme.GoldenBlueInfo
import com.example.ui.theme.GoldenGold
import com.example.ui.theme.GoldenGoldLight
import com.example.ui.theme.GoldenNavyDark
import com.example.ui.theme.GoldenNavyPrimary
import com.example.ui.theme.GoldenNavySurfaceVariant
import kotlinx.coroutines.launch

@Composable
fun ChatExplorerScreen(
    sessions: List<ChatSessionEntity>,
    selectedSession: FullChatSession?,
    searchQuery: String,
    expandedThinkingIds: Set<String>,
    onSearchChange: (String) -> Unit,
    onSelectSession: (String?) -> Unit,
    onToggleThinking: (String) -> Unit,
    onExportFormat: (String) -> Unit,
    onCopyText: (String) -> Unit,
    onDeleteSession: () -> Unit,
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredSessions = sessions.filter {
        it.title.contains(searchQuery, ignoreCase = true) ||
                it.modelType.contains(searchQuery, ignoreCase = true) ||
                it.id.contains(searchQuery, ignoreCase = true)
    }

    if (selectedSession == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("بحث في أرشيف المحادثات...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chat_search_text_field"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "إجمالي المحادثات: ${filteredSessions.size}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "انقر على أي محادثة لتشغيل العارض التفاعلي 📑",
                    style = MaterialTheme.typography.bodySmall,
                    color = GoldenGold
                )
            }

            if (filteredSessions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(text = "📭", fontSize = 48.sp)
                        Text(
                            text = "لا توجد محادثات مسجلة بعد",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Button(
                            onClick = onImportClick,
                            colors = ButtonDefaults.buttonColors(containerColor = GoldenNavyPrimary)
                        ) {
                            Text("استيراد محادثات JSON جديدة 📥", color = GoldenGold)
                        }
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("sessions_lazy_column")
                ) {
                    items(filteredSessions, key = { it.id }) { session ->
                        ChatSessionCard(
                            session = session,
                            onClick = { onSelectSession(session.id) }
                        )
                    }
                }
            }
        }
    } else {
        InteractiveChatViewer(
            fullSession = selectedSession,
            expandedThinkingIds = expandedThinkingIds,
            onBack = { onSelectSession(null) },
            onToggleThinking = onToggleThinking,
            onExportFormat = onExportFormat,
            onCopyText = onCopyText,
            onDeleteSession = onDeleteSession,
            modifier = modifier
        )
    }
}

@Composable
fun ChatSessionCard(
    session: ChatSessionEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("session_card_${session.id}"),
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
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(GoldenNavyPrimary),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "💬", fontSize = 22.sp)
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🤖 ${session.modelType}",
                        fontSize = 11.sp,
                        color = GoldenAccentOrange,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "•",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "📨 ${session.messageCount} رسائل",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "عرض ❯",
                color = GoldenGold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun InteractiveChatViewer(
    fullSession: FullChatSession,
    expandedThinkingIds: Set<String>,
    onBack: () -> Unit,
    onToggleThinking: (String) -> Unit,
    onExportFormat: (String) -> Unit,
    onCopyText: (String) -> Unit,
    onDeleteSession: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val userMsgIndices = fullSession.messages
        .mapIndexedNotNull { index, msg -> if (msg.entity.role == "USER") index to msg else null }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(
            color = GoldenNavyDark,
            tonalElevation = 4.dp
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("viewer_back_btn")) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "رجوع", tint = GoldenGold)
                        }
                        Column {
                            Text(
                                text = fullSession.session.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "🆔 ${fullSession.session.id} | ${fullSession.session.modelType}",
                                fontSize = 11.sp,
                                color = GoldenGoldLight
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = { onExportFormat("MD") }) {
                            Text("MD", color = GoldenGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        IconButton(onClick = { onExportFormat("HTML") }) {
                            Text("HTML", color = GoldenGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        IconButton(onClick = onDeleteSession) {
                            Icon(Icons.Default.Delete, contentDescription = "حذف", tint = Color(0xFFEF4444))
                        }
                    }
                }

                if (userMsgIndices.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "📑 القفز السريع لرسائل المستخدم:",
                        fontSize = 11.sp,
                        color = GoldenGold,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(userMsgIndices) { (index, msg) ->
                            val snippet = GoldenSanitizer.cleanSnippet(
                                msg.fragments.firstOrNull()?.content ?: "رسالة $index",
                                25
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = GoldenNavySurfaceVariant,
                                modifier = Modifier.clickable {
                                    coroutineScope.launch {
                                        listState.animateScrollToItem(index)
                                    }
                                }
                            ) {
                                Text(
                                    text = "${index + 1}. $snippet",
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(fullSession.messages) { msg ->
                ChatMessageItem(
                    msg = msg,
                    isThinkingExpanded = expandedThinkingIds.contains(msg.entity.messageId),
                    onToggleThinking = { onToggleThinking(msg.entity.messageId) },
                    onCopy = onCopyText
                )
            }
        }
    }
}

@Composable
fun ChatMessageItem(
    msg: FullChatMessage,
    isThinkingExpanded: Boolean,
    onToggleThinking: () -> Unit,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isUser = msg.entity.role == "USER"

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUser) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
        ),
        border = if (!isUser) androidx.compose.foundation.BorderStroke(1.dp, GoldenGold.copy(alpha = 0.3f)) else null
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isUser) "👤 المستخدم (Human)" else "🤖 المساعد (DeepSeek)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isUser) GoldenBlueInfo else GoldenGold
                    )
                    Text(
                        text = msg.entity.timeFormatted,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = {
                        val fullText = msg.fragments.joinToString("\n") { it.content }
                        onCopy(fullText)
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        Icons.Default.ContentCopy,
                        contentDescription = "نسخ الرسالة",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            for (frag in msg.fragments) {
                if (frag.type.contains("THINK", ignoreCase = true)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = GoldenNavyDark,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable(onClick = onToggleThinking)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Psychology,
                                        contentDescription = null,
                                        tint = GoldenGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "💭 مسار التفكير (${frag.elapsedSecs} ثانية)",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldenGold
                                    )
                                }
                                Icon(
                                    imageVector = if (isThinkingExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    tint = GoldenGold
                                )
                            }

                            AnimatedVisibility(
                                visible = isThinkingExpanded,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                Text(
                                    text = frag.content,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    color = GoldenGoldLight,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = frag.content,
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (msg.extractedBlocks.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = GoldenGold.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "📦 كتل الأكواد والدروس المستخرجة (${msg.extractedBlocks.size}):",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldenAccentOrange
                )
                Spacer(modifier = Modifier.height(6.dp))
                for (block in msg.extractedBlocks) {
                    ExtractedBlockView(block = block, onCopy = onCopy)
                }
            }
        }
    }
}

@Composable
fun ExtractedBlockView(
    block: ExtractedBlockEntity,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = GoldenNavyDark),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GoldenNavyPrimary)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Default.Code,
                        contentDescription = null,
                        tint = GoldenGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = block.fileName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        color = GoldenAccentOrange,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = block.lang.uppercase(),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                    IconButton(
                        onClick = { onCopy(block.code) },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            Icons.Default.ContentCopy,
                            contentDescription = "نسخ الكود",
                            tint = GoldenGold,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
                    .horizontalScroll(rememberScrollState())
            ) {
                Text(
                    text = block.code.take(400) + if (block.code.length > 400) "\n... [المزيد]" else "",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = GoldenGoldLight
                )
            }
        }
    }
}
