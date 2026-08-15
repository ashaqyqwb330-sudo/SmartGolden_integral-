package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.GoldenBottomNavBar
import com.example.ui.components.GoldenTopBar
import com.example.ui.dialogs.CompanionPromptDialog
import com.example.ui.dialogs.ExportViewerDialog
import com.example.ui.dialogs.ImportJsonDialog
import com.example.ui.screens.ChatExplorerScreen
import com.example.ui.screens.FoundryMergerScreen
import com.example.ui.screens.PublishingExportScreen
import com.example.ui.screens.SmartAutomationScreen
import com.example.ui.screens.StorageServerScreen
import com.example.ui.screens.VisualIntelligenceScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.GoldenNavTab
import com.example.viewmodel.GoldenViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: GoldenViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                GoldenPlatformApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun GoldenPlatformApp(viewModel: GoldenViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val chatSessions by viewModel.chatSessions.collectAsStateWithLifecycle()
    val selectedSession by viewModel.selectedSession.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val expandedThinkingIds by viewModel.expandedThinkingIds.collectAsStateWithLifecycle()
    val visualDescriptions by viewModel.visualDescriptions.collectAsStateWithLifecycle()
    val activeComponentFilter by viewModel.activeComponentFilter.collectAsStateWithLifecycle()
    val activeStatusFilter by viewModel.activeStatusFilter.collectAsStateWithLifecycle()
    val mergedBooks by viewModel.mergedBooks.collectAsStateWithLifecycle()
    val isMerging by viewModel.isMerging.collectAsStateWithLifecycle()
    val serverStats by viewModel.serverStats.collectAsStateWithLifecycle()
    val currentStoragePath by viewModel.currentStoragePath.collectAsStateWithLifecycle()
    val storageItems by viewModel.storageItems.collectAsStateWithLifecycle()

    val showImportDialog by viewModel.showImportDialog.collectAsStateWithLifecycle()
    val exportDialogData by viewModel.exportDialogData.collectAsStateWithLifecycle()
    val companionPromptText by viewModel.companionPromptText.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            if (selectedSession == null) {
                GoldenTopBar(
                    currentTab = currentTab,
                    onImportClick = { viewModel.openImportDialog() }
                )
            }
        },
        bottomBar = {
            if (selectedSession == null) {
                GoldenBottomNavBar(
                    selectedTab = currentTab,
                    onTabSelected = { viewModel.setTab(it) }
                )
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                GoldenNavTab.CHAT_EXPLORER -> {
                    ChatExplorerScreen(
                        sessions = chatSessions,
                        selectedSession = selectedSession,
                        searchQuery = searchQuery,
                        expandedThinkingIds = expandedThinkingIds,
                        onSearchChange = { viewModel.setSearchQuery(it) },
                        onSelectSession = { viewModel.selectSession(it) },
                        onToggleThinking = { viewModel.toggleThinking(it) },
                        onExportFormat = { viewModel.triggerExport(it) },
                        onCopyText = { viewModel.copyToClipboard(it) },
                        onDeleteSession = { viewModel.deleteSelectedSession() },
                        onImportClick = { viewModel.openImportDialog() }
                    )
                }

                GoldenNavTab.AUTOMATION_HUB -> {
                    SmartAutomationScreen(
                        visualDescriptions = visualDescriptions,
                        onSaveGeneratedImage = { fileName, folder, base64 ->
                            viewModel.saveBase64Image(fileName, folder, base64)
                        },
                        onImportSessionJson = { viewModel.importRawJson(it) },
                        onShowStatus = { viewModel.showToast(it) }
                    )
                }

                GoldenNavTab.VISUAL_INTELLIGENCE -> {
                    VisualIntelligenceScreen(
                        visualDescriptions = visualDescriptions,
                        activeComponentFilter = activeComponentFilter,
                        activeStatusFilter = activeStatusFilter,
                        onComponentFilterChange = { viewModel.setComponentFilter(it) },
                        onStatusFilterChange = { viewModel.setStatusFilter(it) },
                        onOpenCompanionPrompt = { viewModel.openCompanionPrompt(it) },
                        onMarkAsGenerated = { viewModel.markVisualAsGenerated(it) },
                        onCopyText = { viewModel.copyToClipboard(it) }
                    )
                }

                GoldenNavTab.FOUNDRY_MERGER -> {
                    FoundryMergerScreen(
                        books = mergedBooks,
                        isMerging = isMerging,
                        onMergeUnitBooks = { title, lessons -> viewModel.mergeUnitBooks(title, lessons) },
                        onMergeArchive = { viewModel.mergeArchiveAll() },
                        onDeleteBook = { viewModel.deleteBook(it) },
                        onCopyText = { viewModel.copyToClipboard(it) }
                    )
                }

                GoldenNavTab.PUBLISHING_EXPORT -> {
                    PublishingExportScreen(
                        sessions = chatSessions,
                        books = mergedBooks,
                        onTriggerExport = { viewModel.triggerExport(it) },
                        onSharePackage = { viewModel.copyToClipboard("حزمة الأرشيف الذهبي الموحد - تم التصدير") }
                    )
                }

                GoldenNavTab.STORAGE_SERVER -> {
                    StorageServerScreen(
                        serverStats = serverStats,
                        currentPath = currentStoragePath,
                        storageItems = storageItems,
                        onToggleServer = { viewModel.toggleServer() },
                        onNavigateDirectory = { viewModel.navigateToDirectory(it) },
                        onNavigateBack = { viewModel.navigateStorageBack() },
                        onRefreshStorage = { viewModel.refreshStorageItems() },
                        onCopyPath = { viewModel.copyToClipboard(it) }
                    )
                }
            }
        }
    }

    // Dialogs
    if (showImportDialog) {
        ImportJsonDialog(
            onDismiss = { viewModel.closeImportDialog() },
            onImport = { viewModel.importRawJson(it) }
        )
    }

    exportDialogData?.let { (format, content) ->
        ExportViewerDialog(
            format = format,
            content = content,
            onDismiss = { viewModel.closeExportDialog() },
            onCopy = { viewModel.copyToClipboard(it) }
        )
    }

    companionPromptText?.let { prompt ->
        CompanionPromptDialog(
            promptText = prompt,
            onDismiss = { viewModel.closeCompanionPrompt() },
            onCopy = { viewModel.copyToClipboard(it) }
        )
    }
}
