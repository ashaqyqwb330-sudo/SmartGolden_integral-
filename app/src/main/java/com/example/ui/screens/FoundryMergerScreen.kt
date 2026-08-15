package com.example.ui.screens

import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MergeType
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.engine.GoldenSanitizer
import com.example.model.MergedBookEntity
import com.example.ui.theme.GoldenGold
import com.example.ui.theme.GoldenGreenSuccess
import com.example.ui.theme.GoldenNavyDark
import com.example.ui.theme.GoldenNavyPrimary
import com.example.ui.theme.GoldenPurple

@Composable
fun FoundryMergerScreen(
    books: List<MergedBookEntity>,
    isMerging: Boolean,
    onMergeUnitBooks: (String, List<String>) -> Unit,
    onMergeArchive: () -> Unit,
    onDeleteBook: (String) -> Unit,
    onCopyText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var bookTitleInput by remember { mutableStateOf("الوحدة الأولى: علم الأجنة المتقدم") }
    var activeBookForPreview by remember { mutableStateOf<MergedBookEntity?>(null) }

    if (activeBookForPreview != null) {
        BookWebViewer(
            book = activeBookForPreview!!,
            onBack = { activeBookForPreview = null },
            onCopy = { onCopyText(activeBookForPreview!!.htmlContent) },
            modifier = modifier
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = GoldenNavyDark),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("foundry_header_card")
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.AutoStories,
                        contentDescription = null,
                        tint = GoldenGold,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "مصنع صهر ودمج الكتب الأكاديمية (Foundry v15)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                }
                Text(
                    text = "صهر فصول ودروس الوحدات تلقائيًا في كتاب أكاديمي متكامل وفق القالب الموحد (Academic Master Template v15) مع الشعار والفهارس التفاعلية.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCBD5E1)
                )
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "⚙️ إعدادات صهر الوحدات الأكاديمية",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                OutlinedTextField(
                    value = bookTitleInput,
                    onValueChange = { bookTitleInput = it },
                    label = { Text("عنوان الكتاب / الوحدة") },
                    modifier = Modifier.fillMaxWidth().testTag("book_title_input"),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val dummyLessons = listOf(
                                "<h3>المحاضرة الأولى: التطور الجنيني الأولي</h3><p>مقدمة شاملة حول الانقسامات الخلوية وتكوين القرص الجنيني ثنائي وثلاثي الطبقات مع الرسوم التوضيحية المعتمدة.</p>",
                                "<h3>المحاضرة الثانية: تمايز الطبقات الجرثومية</h3><p>شرح تفصيلي لتشكل الأديم الظاهر والأديم الباطن وتكون الأنبوب العصبي والجهاز الدوراني البدائي.</p>",
                                "<h3>المحاضرة الثالثة: أسئلة التقويم والتطبيقات السريرية</h3><p>دراسة الحالات السريرية والتشوهات الجنينية المرتبطة بخلل الانغلاق العصبي مع بنك أسئلة تدريبية.</p>"
                            )
                            onMergeUnitBooks(bookTitleInput, dummyLessons)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldenNavyPrimary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).testTag("merge_unit_btn"),
                        enabled = !isMerging
                    ) {
                        Icon(Icons.Default.MergeType, contentDescription = null, tint = GoldenGold, modifier = Modifier.size(16.dp))
                        Text(" صهر كتاب الوحدة ⚡", color = GoldenGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = onMergeArchive,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).testTag("merge_archive_btn"),
                        enabled = !isMerging
                    ) {
                        Text("صهر الأرشيف بالكامل 🏛️", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Text(
            text = "📚 الكتب والموسوعات المصهورة الجاهزة (${books.size}):",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        if (books.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "لم يتم إنشاء كتب أكاديمية مصهورة بعد. انقر على 'صهر كتاب الوحدة' أعلاه للبدء!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize().testTag("merged_books_list")
            ) {
                items(books, key = { it.id }) { book ->
                    MergedBookCard(
                        book = book,
                        onOpen = { activeBookForPreview = book },
                        onDelete = { onDeleteBook(book.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun MergedBookCard(
    book: MergedBookEntity,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("book_card_${book.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    color = if (book.type == "UNIT_BOOK") GoldenNavyPrimary else GoldenPurple,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = "📖", fontSize = 20.sp)
                    }
                }

                Column {
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "🏷️ ${book.versionTag} • ${book.lessonCount} فصول • ${GoldenSanitizer.formatTimestamp(book.timestamp)}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "حذف الكتاب", tint = Color(0xFFEF4444))
            }
        }
    }
}

@Composable
fun BookWebViewer(
    book: MergedBookEntity,
    onBack: () -> Unit,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = GoldenNavyDark, tonalElevation = 4.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "رجوع", tint = GoldenGold)
                    }
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                }

                IconButton(onClick = onCopy) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "نسخ HTML", tint = GoldenGold)
                }
            }
        }

        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.builtInZoomControls = true
                    settings.displayZoomControls = false
                    loadDataWithBaseURL(null, book.htmlContent, "text/html", "utf-8", null)
                }
            },
            update = { webView ->
                webView.loadDataWithBaseURL(null, book.htmlContent, "text/html", "utf-8", null)
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}
