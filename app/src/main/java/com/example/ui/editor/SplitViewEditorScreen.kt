package com.example.ui.editor

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AlignHorizontalCenter
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.engine.ExportImageFormat
import com.example.engine.HighResBitmapExporter
import com.example.model.BannerProjectDomain
import com.example.model.LayerType
import com.example.ui.canvas.LayeredBannerCanvas
import com.example.viewmodel.BannerStudioViewModel
import com.example.viewmodel.EditorInspectorTab

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplitViewEditorScreen(
    project: BannerProjectDomain,
    viewModel: BannerStudioViewModel
) {
    val context = LocalContext.current
    val selectedLayerId by viewModel.selectedLayerId.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeInspectorTab.collectAsStateWithLifecycle()
    val isInspectorCollapsed by viewModel.isInspectorCollapsed.collectAsStateWithLifecycle()
    val canUndo by viewModel.canUndo.collectAsStateWithLifecycle()
    val canRedo by viewModel.canRedo.collectAsStateWithLifecycle()
    val isSavingSync by viewModel.isSavingSync.collectAsStateWithLifecycle()
    val isExporting by viewModel.isExporting.collectAsStateWithLifecycle()
    val lastExportResult by viewModel.lastExportResult.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusBannerMessage.collectAsStateWithLifecycle()

    var zoomScale by remember { mutableFloatStateOf(0.96f) }
    var showGridGuides by remember { mutableStateOf(true) }
    var showExportDialog by remember { mutableStateOf(false) }

    // Zero-permission Android Photo Picker (Google Play Policy compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Transient URI read grant is still valid for session
            }
            viewModel.updateSelectedLayer { layer ->
                layer.copy(customImageUri = uri.toString())
            }
        }
    }

    BackHandler {
        viewModel.closeEditorToDashboard()
    }

    Scaffold(
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.closeEditorToDashboard() },
                        modifier = Modifier.testTag("editor_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Dashboard"
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = project.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${project.category.titleEn} • ${project.aspectRatio.displayTitle}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Cloud & Local Sync Button (compact padding so title stays legible on 360dp phones)
                    OutlinedButton(
                        onClick = { viewModel.saveAndSyncCurrentBanner() },
                        enabled = !isSavingSync,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .testTag("save_sync_banner_button")
                    ) {
                        if (isSavingSync) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = if (project.syncedToCloud) Icons.Default.CloudDone else Icons.Default.CloudSync,
                                contentDescription = "Sync Status",
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (project.syncedToCloud) "Synced" else "Sync",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }

                    // High-Res Export Button
                    Button(
                        onClick = { showExportDialog = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("open_export_dialog_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Export Banner",
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Export", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            val isWideScreen = maxWidth >= 700.dp

            if (isWideScreen) {
                // Canonical Tablet / Expanded Side-by-Side Split-View
                Row(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxHeight()
                    ) {
                        CanvasStudioActionToolbar(
                            canUndo = canUndo,
                            canRedo = canRedo,
                            zoomScale = zoomScale,
                            showGridGuides = showGridGuides,
                            isInspectorCollapsed = false,
                            showCollapseToggle = false,
                            onUndo = viewModel::undo,
                            onRedo = viewModel::redo,
                            onToggleZoom = {
                                zoomScale = if (zoomScale > 0.90f) 0.80f else 0.98f
                            },
                            onToggleGrid = { showGridGuides = !showGridGuides },
                            onCenterSnapLayer = viewModel::snapSelectedLayerHorizontallyCenter,
                            onToggleCollapse = {}
                        )
                        LayeredBannerCanvas(
                            project = project,
                            selectedLayerId = selectedLayerId,
                            zoomScale = zoomScale,
                            showGridGuides = showGridGuides,
                            onSelectLayer = viewModel::selectLayer,
                            onMoveLayerDelta = viewModel::moveLayerByDelta,
                            onDragStart = viewModel::captureUndoSnapshot,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }

                    Surface(
                        tonalElevation = 2.dp,
                        modifier = Modifier
                            .weight(0.9f)
                            .fillMaxHeight()
                    ) {
                        InspectorTabSheetContent(
                            project = project,
                            selectedLayerId = selectedLayerId,
                            activeTab = activeTab,
                            viewModel = viewModel,
                            onLaunchPhotoPicker = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        )
                    }
                }
            } else {
                // Compact / Handheld Vertical Split-View: Live Canvas on Top + Collapsible Form/Layer Tabs Below
                Column(modifier = Modifier.fillMaxSize()) {
                    CanvasStudioActionToolbar(
                        canUndo = canUndo,
                        canRedo = canRedo,
                        zoomScale = zoomScale,
                        showGridGuides = showGridGuides,
                        isInspectorCollapsed = isInspectorCollapsed,
                        showCollapseToggle = true,
                        onUndo = viewModel::undo,
                        onRedo = viewModel::redo,
                        onToggleZoom = {
                            zoomScale = if (zoomScale > 0.90f) 0.80f else 0.98f
                        },
                        onToggleGrid = { showGridGuides = !showGridGuides },
                        onCenterSnapLayer = viewModel::snapSelectedLayerHorizontallyCenter,
                        onToggleCollapse = viewModel::toggleInspectorCollapsed
                    )

                    LayeredBannerCanvas(
                        project = project,
                        selectedLayerId = selectedLayerId,
                        zoomScale = zoomScale,
                        showGridGuides = showGridGuides,
                        onSelectLayer = viewModel::selectLayer,
                        onMoveLayerDelta = viewModel::moveLayerByDelta,
                        onDragStart = viewModel::captureUndoSnapshot,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(if (isInspectorCollapsed) 1f else 0.44f)
                    )

                    if (statusMessage != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = statusMessage ?: "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = viewModel::dismissStatusMessage) {
                                    Text("OK", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    if (!isInspectorCollapsed) {
                        Surface(
                            tonalElevation = 3.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.56f)
                        ) {
                            InspectorTabSheetContent(
                                project = project,
                                selectedLayerId = selectedLayerId,
                                activeTab = activeTab,
                                viewModel = viewModel,
                                onLaunchPhotoPicker = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showExportDialog) {
        HighResExportDialog(
            project = project,
            isExporting = isExporting,
            lastExportResult = lastExportResult,
            onDismiss = {
                showExportDialog = false
                viewModel.clearExportResult()
            },
            onExport = { format, saveToGallery, shareNow ->
                viewModel.exportCurrentBanner(
                    context = context,
                    format = format,
                    saveToGallery = saveToGallery,
                    shareImmediately = shareNow
                )
            },
            onShareExisting = { exported ->
                HighResBitmapExporter.launchShareIntent(context, exported)
            }
        )
    }
}

@Composable
private fun CanvasStudioActionToolbar(
    canUndo: Boolean,
    canRedo: Boolean,
    zoomScale: Float,
    showGridGuides: Boolean,
    isInspectorCollapsed: Boolean,
    showCollapseToggle: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onToggleZoom: () -> Unit,
    onToggleGrid: () -> Unit,
    onCenterSnapLayer: () -> Unit,
    onToggleCollapse: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onUndo,
                    enabled = canUndo,
                    modifier = Modifier.testTag("undo_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
                }
                IconButton(
                    onClick = onRedo,
                    enabled = canRedo,
                    modifier = Modifier.testTag("redo_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo")
                }
                IconButton(
                    onClick = onCenterSnapLayer,
                    modifier = Modifier.testTag("center_snap_layer_button")
                ) {
                    Icon(
                        Icons.Default.AlignHorizontalCenter,
                        contentDescription = "Center Selected Layer Horizontally"
                    )
                }
                IconButton(
                    onClick = onToggleGrid,
                    modifier = Modifier.testTag("toggle_grid_button")
                ) {
                    Icon(
                        Icons.Default.GridOn,
                        contentDescription = "Toggle Alignment Grid",
                        tint = if (showGridGuides) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
                IconButton(
                    onClick = onToggleZoom,
                    modifier = Modifier.testTag("toggle_zoom_button")
                ) {
                    Icon(
                        imageVector = if (zoomScale > 0.90f) Icons.Default.ZoomOut else Icons.Default.ZoomIn,
                        contentDescription = "Toggle Canvas Zoom"
                    )
                }
            }

            if (showCollapseToggle) {
                TextButton(
                    onClick = onToggleCollapse,
                    modifier = Modifier.testTag("toggle_collapse_inspector_button")
                ) {
                    Icon(
                        imageVector = if (isInspectorCollapsed) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isInspectorCollapsed) "Show Form & Layers" else "Expand Canvas",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InspectorTabSheetContent(
    project: BannerProjectDomain,
    selectedLayerId: String?,
    activeTab: EditorInspectorTab,
    viewModel: BannerStudioViewModel,
    onLaunchPhotoPicker: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryScrollableTabRow(
            selectedTabIndex = activeTab.ordinal,
            edgePadding = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            EditorInspectorTab.entries.forEach { tab ->
                Tab(
                    selected = activeTab == tab,
                    onClick = { viewModel.selectInspectorTab(tab) },
                    text = {
                        Text(
                            text = tab.title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (activeTab == tab) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    modifier = Modifier.testTag("inspector_tab_${tab.name.lowercase()}")
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when (activeTab) {
                EditorInspectorTab.SMART_FORM -> {
                    SmartFormInspectorTab(
                        project = project,
                        onSwitchCategory = viewModel::switchMedicalCategory,
                        onUpdateFormData = viewModel::updateFormData,
                        onApplyQuickPhrase = viewModel::applyQuickPhraseToField,
                        onFocusBoundLayer = { bindingKey ->
                            val matchingLayer = project.layers.firstOrNull { it.bindingKey == bindingKey }
                            if (matchingLayer != null) {
                                viewModel.selectLayer(matchingLayer.layerId)
                            }
                        }
                    )
                }
                EditorInspectorTab.LAYERS -> {
                    LayerStackInspectorTab(
                        project = project,
                        selectedLayerId = selectedLayerId,
                        onSelectLayer = viewModel::selectLayer,
                        onToggleVisibility = viewModel::toggleLayerVisibility,
                        onToggleLock = viewModel::toggleLayerLock,
                        onBringForward = viewModel::bringLayerForward,
                        onSendBackward = viewModel::sendLayerBackward,
                        onAddLayer = viewModel::addNewLayer,
                        onDeleteSelectedLayer = viewModel::deleteSelectedLayer,
                        onUpdateSelectedLayer = { transform -> viewModel.updateSelectedLayer(recordUndo = true, transform = transform) },
                        onUpdateSelectedLayerLive = { transform -> viewModel.updateSelectedLayer(recordUndo = false, transform = transform) },
                        onSliderDragStart = viewModel::captureUndoSnapshot,
                        onLaunchPhotoPickerForSelectedLayer = {
                            val currentSel = project.layers.firstOrNull { it.layerId == selectedLayerId }
                            if (currentSel == null || (currentSel.type != LayerType.DOCTOR_PHOTO && currentSel.type != LayerType.LOGO_BADGE)) {
                                val photoLayer = project.layers.firstOrNull { it.type == LayerType.DOCTOR_PHOTO }
                                if (photoLayer != null) {
                                    viewModel.selectLayer(photoLayer.layerId)
                                }
                            }
                            onLaunchPhotoPicker()
                        }
                    )
                }
                EditorInspectorTab.TYPOGRAPHY -> {
                    TypographyInspectorTab(
                        project = project,
                        selectedLayerId = selectedLayerId,
                        onUpdateGlobalFonts = viewModel::updateGlobalFonts,
                        onUpdateSelectedLayer = { transform -> viewModel.updateSelectedLayer(recordUndo = true, transform = transform) },
                        onUpdateSelectedLayerLive = { transform -> viewModel.updateSelectedLayer(recordUndo = false, transform = transform) },
                        onSliderDragStart = viewModel::captureUndoSnapshot
                    )
                }
                EditorInspectorTab.FORMAT_THEME -> {
                    FormatThemeInspectorTab(
                        project = project,
                        onSwitchAspectRatio = viewModel::switchAspectRatio,
                        onApplyThemePalette = viewModel::applyThemePalette
                    )
                }
            }
        }
    }
}

@Composable
private fun HighResExportDialog(
    project: BannerProjectDomain,
    isExporting: Boolean,
    lastExportResult: com.example.engine.ExportedBannerResult?,
    onDismiss: () -> Unit,
    onExport: (ExportImageFormat, Boolean, Boolean) -> Unit,
    onShareExisting: (com.example.engine.ExportedBannerResult) -> Unit
) {
    var selectedFormat by remember { mutableStateOf(ExportImageFormat.PNG) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Export High-Resolution Banner",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Format: ${project.aspectRatio.displayTitle} (${project.aspectRatio.widthPx}×${project.aspectRatio.heightPx} px)",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Renders all visible layers using native Android StaticLayout with bundled Bengali (${project.bengaliFont.displayName}) & English (${project.englishFont.displayName}) fonts.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExportImageFormat.entries.forEach { fmt ->
                        FilterChip(
                            selected = selectedFormat == fmt,
                            onClick = { selectedFormat = fmt },
                            label = { Text(fmt.extension.uppercase()) },
                            modifier = Modifier.testTag("export_format_${fmt.extension}")
                        )
                    }
                }

                if (isExporting) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp))
                        Text("Rendering high-DPI layered bitmap...")
                    }
                }

                if (lastExportResult != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Ready: ${lastExportResult.file.name} (${lastExportResult.widthPx}×${lastExportResult.heightPx})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { onShareExisting(lastExportResult) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Share Exported Image Now")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onExport(selectedFormat, true, false) },
                    enabled = !isExporting,
                    modifier = Modifier.testTag("save_to_gallery_button")
                ) {
                    Text("Save to Gallery")
                }
                Button(
                    onClick = { onExport(selectedFormat, true, true) },
                    enabled = !isExporting,
                    modifier = Modifier.testTag("export_and_share_button")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export & Share")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
