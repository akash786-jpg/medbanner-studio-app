package com.example.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BannerProjectRepository
import com.example.engine.ExportImageFormat
import com.example.engine.ExportedBannerResult
import com.example.engine.HighResBitmapExporter
import com.example.engine.MedicalTemplateFactory
import com.example.model.BannerAspectRatio
import com.example.model.BannerFormData
import com.example.model.BannerProjectDomain
import com.example.model.BengaliFontOption
import com.example.model.CanvasLayer
import com.example.model.EnglishFontOption
import com.example.model.FrameShape
import com.example.model.LayerBindingKey
import com.example.model.LayerType
import com.example.model.MedicalCategory
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class EditorInspectorTab(val title: String) {
    SMART_FORM("Smart Form"),
    LAYERS("Layers"),
    TYPOGRAPHY("Typography"),
    FORMAT_THEME("Format & Theme")
}

enum class WorkspaceTab(val title: String) {
    GALLERY("Template Gallery"),
    PROJECTS("My Projects")
}

class BannerStudioViewModel(
    private val repository: BannerProjectRepository,
    private val currentUserId: String
) : ViewModel() {

    // Local offline Room cache stream for instant responsiveness
    val localCachedBanners: StateFlow<List<BannerProjectDomain>> =
        repository.observeLocalCachedBanners(currentUserId)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = emptyList()
            )

    // Two-tier Kotlin Flow error handling on Firestore real-time cloud listener
    val cloudSyncState: StateFlow<UiState<List<BannerProjectDomain>>> =
        repository.observeAndSyncCloudBanners()
            .map<List<BannerProjectDomain>, UiState<List<BannerProjectDomain>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Cloud banner observation error", rootError)
                emit(UiState.Error(rootError.message ?: "Offline mode active — working from local cache"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    private val _selectedCategoryFilter = MutableStateFlow<MedicalCategory?>(null)
    val selectedCategoryFilter: StateFlow<MedicalCategory?> = _selectedCategoryFilter.asStateFlow()

    private val _activeProject = MutableStateFlow<BannerProjectDomain?>(null)
    val activeProject: StateFlow<BannerProjectDomain?> = _activeProject.asStateFlow()

    private val _selectedLayerId = MutableStateFlow<String?>(null)
    val selectedLayerId: StateFlow<String?> = _selectedLayerId.asStateFlow()

    private val _activeInspectorTab = MutableStateFlow(EditorInspectorTab.SMART_FORM)
    val activeInspectorTab: StateFlow<EditorInspectorTab> = _activeInspectorTab.asStateFlow()

    private val _isInspectorCollapsed = MutableStateFlow(false)
    val isInspectorCollapsed: StateFlow<Boolean> = _isInspectorCollapsed.asStateFlow()

    private val _statusBannerMessage = MutableStateFlow<String?>(null)
    val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

    private val _isSavingSync = MutableStateFlow(false)
    val isSavingSync: StateFlow<Boolean> = _isSavingSync.asStateFlow()

    private val _isExporting = MutableStateFlow(false)
    val isExporting: StateFlow<Boolean> = _isExporting.asStateFlow()

    private val _lastExportResult = MutableStateFlow<ExportedBannerResult?>(null)
    val lastExportResult: StateFlow<ExportedBannerResult?> = _lastExportResult.asStateFlow()

    private val _activeWorkspaceTab = MutableStateFlow(WorkspaceTab.GALLERY)
    val activeWorkspaceTab: StateFlow<WorkspaceTab> = _activeWorkspaceTab.asStateFlow()

    private val undoStack = ArrayDeque<BannerProjectDomain>()
    private val redoStack = ArrayDeque<BannerProjectDomain>()

    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()

    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    private var draftSaveJob: Job? = null

    init {
        viewModelScope.launch {
            repository.seedInitialTemplatesIfEmpty(currentUserId)
        }
    }

    fun setCategoryFilter(category: MedicalCategory?) {
        _selectedCategoryFilter.value = category
    }

    fun selectInspectorTab(tab: EditorInspectorTab) {
        _activeInspectorTab.value = tab
        _isInspectorCollapsed.value = false
    }

    fun toggleInspectorCollapsed() {
        _isInspectorCollapsed.value = !_isInspectorCollapsed.value
    }

    fun dismissStatusMessage() {
        _statusBannerMessage.value = null
    }

    fun clearExportResult() {
        _lastExportResult.value = null
    }

    fun selectWorkspaceTab(tab: WorkspaceTab) {
        _activeWorkspaceTab.value = tab
    }

    fun openProjectInEditor(project: BannerProjectDomain) {
        undoStack.clear()
        redoStack.clear()
        updateUndoRedoFlags()
        _activeProject.value = project
        _selectedLayerId.value = project.layers.firstOrNull { it.type == LayerType.DOCTOR_PHOTO }?.layerId
            ?: project.layers.firstOrNull()?.layerId
    }

    fun createNewBannerFromCategory(
        category: MedicalCategory,
        aspectRatio: BannerAspectRatio = BannerAspectRatio.CHAMBER_SIGNBOARD
    ) {
        val newId = "banner_${category.name.lowercase()}_${System.currentTimeMillis()}"
        val project = MedicalTemplateFactory.createStarterProject(
            category = category,
            userId = currentUserId,
            aspectRatio = aspectRatio,
            projectId = newId
        )
        openProjectInEditor(project)
        viewModelScope.launch {
            repository.saveLocalDraftOnly(project)
            _statusBannerMessage.value = "Created ${category.titleEn} template (cached offline)"
        }
    }

    fun createProjectFromGalleryTemplate(template: MedicalTemplateFactory.PreMadeMedicalTemplate) {
        val project = MedicalTemplateFactory.createProjectFromTemplate(
            template = template,
            userId = currentUserId
        )
        openProjectInEditor(project)
        viewModelScope.launch {
            repository.saveLocalDraftOnly(project)
            _statusBannerMessage.value = "Loaded \"${template.nameEn}\" into Studio"
        }
    }

    fun closeEditorToDashboard() {
        draftSaveJob?.cancel()
        val current = _activeProject.value
        if (current != null) {
            viewModelScope.launch {
                withContext(NonCancellable) {
                    repository.saveLocalDraftOnly(current)
                }
            }
        }
        _activeProject.value = null
    }

    fun selectLayer(layerId: String?) {
        _selectedLayerId.value = layerId
    }

    /**
     * Captures a single undo snapshot before continuous gestures (dragging a layer or sliding
     * width/height/font sliders) so the whole gesture reverts in one Undo tap without flooding the stack.
     */
    fun captureUndoSnapshot() {
        val current = _activeProject.value ?: return
        if (undoStack.lastOrNull() != current) {
            if (undoStack.size >= 25) undoStack.removeFirst()
            undoStack.addLast(current)
            redoStack.clear()
            updateUndoRedoFlags()
        }
    }

    private fun commitProjectEdit(updated: BannerProjectDomain, recordUndo: Boolean = true) {
        val current = _activeProject.value
        if (recordUndo && current != null) {
            if (undoStack.size >= 25) undoStack.removeFirst()
            undoStack.addLast(current)
            redoStack.clear()
            updateUndoRedoFlags()
        }
        val stamped = updated.copy(
            syncedToCloud = false,
            updatedAtEpochMs = System.currentTimeMillis()
        )
        _activeProject.value = stamped
        draftSaveJob?.cancel()
        draftSaveJob = viewModelScope.launch {
            delay(350L)
            repository.saveLocalDraftOnly(stamped)
        }
    }

    fun undo() {
        val current = _activeProject.value ?: return
        if (undoStack.isEmpty()) return
        val previous = undoStack.removeLast()
        redoStack.addLast(current)
        updateUndoRedoFlags()
        _activeProject.value = previous
        viewModelScope.launch {
            repository.saveLocalDraftOnly(previous)
        }
    }

    fun redo() {
        val current = _activeProject.value ?: return
        if (redoStack.isEmpty()) return
        val next = redoStack.removeLast()
        undoStack.addLast(current)
        updateUndoRedoFlags()
        _activeProject.value = next
        viewModelScope.launch {
            repository.saveLocalDraftOnly(next)
        }
    }

    private fun updateUndoRedoFlags() {
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
    }

    fun updateProjectTitle(newTitle: String) {
        val current = _activeProject.value ?: return
        commitProjectEdit(current.copy(title = newTitle.take(150)))
    }

    /**
     * Real-time Smart Form-to-Template system: updates formData and immediately rebinds
     * all tagged layers on the layered canvas.
     */
    fun updateFormData(transform: (BannerFormData) -> BannerFormData) {
        val current = _activeProject.value ?: return
        val updatedForm = transform(current.formData)
        val reboundLayers = MedicalTemplateFactory.applyFormToLayers(current.layers, updatedForm)
        commitProjectEdit(
            current.copy(
                formData = updatedForm,
                layers = reboundLayers
            )
        )
    }

    fun applyQuickPhraseToField(phrase: String, targetBinding: LayerBindingKey) {
        updateFormData { form ->
            when (targetBinding) {
                LayerBindingKey.CLINIC_NAME -> form.copy(clinicName = phrase)
                LayerBindingKey.DOCTOR_NAME -> form.copy(doctorName = phrase)
                LayerBindingKey.QUALIFICATIONS -> form.copy(qualifications = phrase)
                LayerBindingKey.REGISTRATION_NO -> form.copy(registrationNo = phrase)
                LayerBindingKey.SCHEDULE_TIMING -> form.copy(scheduleText = phrase)
                LayerBindingKey.CONTACT_FOOTER -> form.copy(contactText = phrase)
                LayerBindingKey.ADDRESS_LINE -> form.copy(addressText = phrase)
                LayerBindingKey.TREATMENT_LIST -> {
                    val combined = if (form.treatmentsText.isBlank()) "• $phrase"
                    else "${form.treatmentsText}\n• $phrase"
                    form.copy(treatmentsText = combined.take(800))
                }
                LayerBindingKey.SPECIALTY_EXTRA_1 -> form.copy(specialtyField1 = phrase)
                LayerBindingKey.SPECIALTY_EXTRA_2 -> form.copy(specialtyField2 = phrase)
                LayerBindingKey.NONE -> form
            }
        }
    }

    /**
     * Switches medical specialty category, swapping the Smart Form schema and optionally loading
     * that specialty's default bilingual sample content and color palette.
     */
    fun switchMedicalCategory(newCategory: MedicalCategory, loadSpecialtyDefaults: Boolean) {
        val current = _activeProject.value ?: return
        val defaultForCat = MedicalTemplateFactory.defaultFormDataForCategory(newCategory)
        val mergedForm = if (loadSpecialtyDefaults) {
            defaultForCat
        } else {
            current.formData.copy(
                specialtyField1 = defaultForCat.specialtyField1,
                specialtyField2 = defaultForCat.specialtyField2,
                treatmentsText = defaultForCat.treatmentsText
            )
        }
        val newThemeHex = newCategory.defaultThemeHex
        val newAccentHex = newCategory.defaultAccentHex
        val newBgHex = newCategory.defaultBgHex

        val rebound = MedicalTemplateFactory.applyFormToLayers(current.layers, mergedForm)
        val updatedLayers = recolorLayersForPalette(rebound, newThemeHex, newAccentHex)

        commitProjectEdit(
            current.copy(
                category = newCategory,
                title = "${newCategory.titleBn} (${current.aspectRatio.displayTitle})",
                formData = mergedForm,
                themeColorHex = newThemeHex,
                accentColorHex = newAccentHex,
                backgroundColorHex = newBgHex,
                layers = updatedLayers
            )
        )
        _statusBannerMessage.value = "Switched schema to ${newCategory.titleEn}"
    }

    fun switchAspectRatio(newRatio: BannerAspectRatio) {
        val current = _activeProject.value ?: return
        if (current.aspectRatio == newRatio) return
        val adapted = MedicalTemplateFactory.adaptLayersForAspectRatioChange(current, newRatio)
        commitProjectEdit(
            current.copy(
                aspectRatio = newRatio,
                layers = adapted
            )
        )
        // Ensure selectedLayerId remains valid after Rx <-> Banner layout switch
        val currentSel = _selectedLayerId.value
        if (currentSel != null && adapted.none { it.layerId == currentSel }) {
            _selectedLayerId.value = adapted.firstOrNull { it.type == LayerType.DOCTOR_PHOTO }?.layerId
                ?: adapted.firstOrNull()?.layerId
        }
    }

    fun applyThemePalette(primaryHex: String, accentHex: String, backgroundHex: String) {
        val current = _activeProject.value ?: return
        val recoloredLayers = recolorLayersForPalette(current.layers, primaryHex, accentHex)
        commitProjectEdit(
            current.copy(
                themeColorHex = primaryHex,
                accentColorHex = accentHex,
                backgroundColorHex = backgroundHex,
                layers = recoloredLayers
            )
        )
    }

    private fun isTransparentHex(hex: String): Boolean {
        val clean = hex.trim().lowercase()
        return clean.isEmpty() || clean == "#00000000" || clean == "transparent"
    }

    private fun recolorLayersForPalette(
        layers: List<CanvasLayer>,
        primaryHex: String,
        accentHex: String
    ): List<CanvasLayer> {
        return layers.map { layer ->
            val transparentBg = isTransparentHex(layer.backgroundColorHex)
            when {
                layer.type == LayerType.SHAPE_BANNER ->
                    layer.copy(backgroundColorHex = primaryHex)
                layer.layerId == "rx_symbol_badge" ->
                    layer.copy(backgroundColorHex = accentHex)
                layer.bindingKey == LayerBindingKey.SPECIALTY_EXTRA_1 ->
                    if (transparentBg) layer.copy(textColorHex = accentHex)
                    else layer.copy(backgroundColorHex = accentHex)
                layer.bindingKey == LayerBindingKey.DOCTOR_NAME ->
                    layer.copy(textColorHex = primaryHex)
                layer.bindingKey == LayerBindingKey.REGISTRATION_NO ->
                    layer.copy(textColorHex = primaryHex)
                layer.bindingKey == LayerBindingKey.SPECIALTY_EXTRA_2 ->
                    if (transparentBg) layer.copy(textColorHex = primaryHex)
                    else layer.copy(backgroundColorHex = primaryHex)
                layer.type == LayerType.DOCTOR_PHOTO ->
                    layer.copy(backgroundColorHex = primaryHex)
                else -> layer
            }
        }
    }

    fun updateGlobalFonts(bengaliFont: BengaliFontOption, englishFont: EnglishFontOption) {
        val current = _activeProject.value ?: return
        val updatedLayers = current.layers.map {
            it.copy(bengaliFont = bengaliFont, englishFont = englishFont)
        }
        commitProjectEdit(
            current.copy(
                bengaliFont = bengaliFont,
                englishFont = englishFont,
                layers = updatedLayers
            )
        )
    }

    // --- Layer Stack Manipulation ---

    fun moveLayerByDelta(layerId: String, deltaXPercent: Float, deltaYPercent: Float) {
        val current = _activeProject.value ?: return
        val target = current.layers.firstOrNull { it.layerId == layerId } ?: return
        if (target.locked) return

        val maxX = (1f - target.widthPercent).coerceAtLeast(0f)
        val maxY = (1f - target.heightPercent).coerceAtLeast(0f)
        val newX = (target.xPercent + deltaXPercent).coerceIn(0f, maxX)
        val newY = (target.yPercent + deltaYPercent).coerceIn(0f, maxY)
        val updatedLayers = current.layers.map {
            if (it.layerId == layerId) it.copy(xPercent = newX, yPercent = newY) else it
        }
        commitProjectEdit(current.copy(layers = updatedLayers), recordUndo = false)
    }

    fun snapSelectedLayerHorizontallyCenter() {
        val current = _activeProject.value ?: return
        val selId = _selectedLayerId.value ?: return
        val updatedLayers = current.layers.map { layer ->
            if (layer.layerId == selId && !layer.locked) {
                val centeredX = ((1f - layer.widthPercent) / 2f).coerceIn(0f, (1f - layer.widthPercent).coerceAtLeast(0f))
                layer.copy(xPercent = centeredX)
            } else layer
        }
        commitProjectEdit(current.copy(layers = updatedLayers))
    }

    fun updateSelectedLayer(
        recordUndo: Boolean = true,
        transform: (CanvasLayer) -> CanvasLayer
    ) {
        val current = _activeProject.value ?: return
        val selId = _selectedLayerId.value ?: return
        val updatedLayers = current.layers.map { layer ->
            if (layer.layerId == selId) {
                val raw = transform(layer)
                val safeW = raw.widthPercent.coerceIn(0.08f, 0.98f)
                val safeH = raw.heightPercent.coerceIn(0.06f, 0.95f)
                val safeX = raw.xPercent.coerceIn(0f, (1f - safeW).coerceAtLeast(0f))
                val safeY = raw.yPercent.coerceIn(0f, (1f - safeH).coerceAtLeast(0f))
                raw.copy(
                    xPercent = safeX,
                    yPercent = safeY,
                    widthPercent = safeW,
                    heightPercent = safeH,
                    fontSizeSp = raw.fontSizeSp.coerceIn(8, 36)
                )
            } else {
                layer
            }
        }
        commitProjectEdit(current.copy(layers = updatedLayers), recordUndo = recordUndo)
    }

    fun toggleLayerVisibility(layerId: String) {
        val current = _activeProject.value ?: return
        val updatedLayers = current.layers.map {
            if (it.layerId == layerId) it.copy(visible = !it.visible) else it
        }
        commitProjectEdit(current.copy(layers = updatedLayers))
    }

    fun toggleLayerLock(layerId: String) {
        val current = _activeProject.value ?: return
        val updatedLayers = current.layers.map {
            if (it.layerId == layerId) it.copy(locked = !it.locked) else it
        }
        commitProjectEdit(current.copy(layers = updatedLayers))
    }

    fun bringLayerForward(layerId: String) {
        val current = _activeProject.value ?: return
        val sorted = current.layers.sortedBy { it.zIndex }.toMutableList()
        val index = sorted.indexOfFirst { it.layerId == layerId }
        if (index == -1 || index >= sorted.lastIndex) return
        val item = sorted.removeAt(index)
        sorted.add(index + 1, item)
        val reindexed = sorted.mapIndexed { idx, layer -> layer.copy(zIndex = idx + 1) }
        commitProjectEdit(current.copy(layers = reindexed))
    }

    fun sendLayerBackward(layerId: String) {
        val current = _activeProject.value ?: return
        val sorted = current.layers.sortedBy { it.zIndex }.toMutableList()
        val index = sorted.indexOfFirst { it.layerId == layerId }
        if (index <= 0) return
        val item = sorted.removeAt(index)
        sorted.add(index - 1, item)
        val reindexed = sorted.mapIndexed { idx, layer -> layer.copy(zIndex = idx + 1) }
        commitProjectEdit(current.copy(layers = reindexed))
    }

    fun addNewLayer(type: LayerType) {
        val current = _activeProject.value ?: return
        if (current.layers.size >= 30) {
            _statusBannerMessage.value = "Maximum of 30 layers reached for this banner"
            return
        }
        val maxZ = (current.layers.maxOfOrNull { it.zIndex } ?: 0) + 1
        val uniqueSuffix = UUID.randomUUID().toString().replace("-", "").take(8)
        val newId = "layer_${type.name.lowercase().take(10)}_$uniqueSuffix"
        val newLayer = when (type) {
            LayerType.TEXT -> CanvasLayer(
                layerId = newId,
                name = "Custom Bilingual Text",
                type = LayerType.TEXT,
                bindingKey = LayerBindingKey.NONE,
                xPercent = 0.15f,
                yPercent = 0.42f,
                widthPercent = 0.55f,
                heightPercent = 0.12f,
                zIndex = maxZ,
                fontSizeSp = 15,
                textColorHex = "#FFFFFF",
                backgroundColorHex = current.accentColorHex,
                customText = "বিশেষ ঘোষণা / Special Clinical Note",
                bengaliFont = current.bengaliFont,
                englishFont = current.englishFont,
                frameShape = FrameShape.PILL
            )
            LayerType.DOCTOR_PHOTO -> CanvasLayer(
                layerId = newId,
                name = "Additional Doctor Photo",
                type = LayerType.DOCTOR_PHOTO,
                bindingKey = LayerBindingKey.NONE,
                xPercent = 0.70f,
                yPercent = 0.20f,
                widthPercent = 0.24f,
                heightPercent = 0.44f,
                zIndex = maxZ,
                fontSizeSp = 11,
                textColorHex = "#FFFFFF",
                backgroundColorHex = current.themeColorHex,
                customText = "বিশেষজ্ঞ চিকিৎসক",
                frameShape = FrameShape.CIRCLE,
                avatarPreset = 0
            )
            LayerType.LOGO_BADGE -> CanvasLayer(
                layerId = newId,
                name = "Medical Crest Emblem",
                type = LayerType.LOGO_BADGE,
                bindingKey = LayerBindingKey.NONE,
                xPercent = 0.84f,
                yPercent = 0.04f,
                widthPercent = 0.10f,
                heightPercent = 0.14f,
                zIndex = maxZ,
                backgroundColorHex = "#FFFFFF",
                frameShape = FrameShape.CIRCLE,
                avatarPreset = 1
            )
            else -> CanvasLayer(
                layerId = newId,
                name = type.displayName,
                type = type,
                bindingKey = LayerBindingKey.NONE,
                xPercent = 0.10f,
                yPercent = 0.35f,
                widthPercent = 0.60f,
                heightPercent = 0.14f,
                zIndex = maxZ,
                fontSizeSp = 14,
                textColorHex = "#FFFFFF",
                backgroundColorHex = current.themeColorHex,
                customText = "নতুন ব্যানার লেয়ার / New Banner Element",
                bengaliFont = current.bengaliFont,
                englishFont = current.englishFont
            )
        }
        commitProjectEdit(current.copy(layers = current.layers + newLayer))
        _selectedLayerId.value = newId
    }

    fun deleteSelectedLayer() {
        val current = _activeProject.value ?: return
        val selId = _selectedLayerId.value ?: return
        if (current.layers.size <= 1) {
            _statusBannerMessage.value = "At least one layer must remain on the canvas"
            return
        }
        val remaining = current.layers
            .filterNot { it.layerId == selId }
            .sortedBy { it.zIndex }
            .mapIndexed { idx, layer -> layer.copy(zIndex = idx + 1) }
        commitProjectEdit(current.copy(layers = remaining))
        _selectedLayerId.value = remaining.lastOrNull()?.layerId
    }

    fun saveAndSyncCurrentBanner() {
        val snapshotToSync = _activeProject.value ?: return
        if (_isSavingSync.value) return
        val startedAtMs = snapshotToSync.updatedAtEpochMs
        _isSavingSync.value = true
        viewModelScope.launch {
            val result = repository.saveAndSyncBanner(snapshotToSync)
            _isSavingSync.value = false
            result.fold(
                onSuccess = { synced ->
                    // Only mark activeProject synced if user did not make newer edits mid-flight
                    val latest = _activeProject.value
                    if (latest != null && latest.id == synced.id && latest.updatedAtEpochMs == startedAtMs) {
                        _activeProject.value = synced
                    }
                    _statusBannerMessage.value = "Saved offline & synced to Firestore cloud!"
                },
                onFailure = { err ->
                    _statusBannerMessage.value = "Saved to offline cache (Cloud sync pending: ${err.localizedMessage ?: "Offline"})"
                }
            )
        }
    }

    fun syncPendingLocalDrafts() {
        if (_isSavingSync.value) return
        _isSavingSync.value = true
        viewModelScope.launch {
            val result = repository.syncAllPendingLocalBanners()
            _isSavingSync.value = false
            result.fold(
                onSuccess = { count ->
                    _statusBannerMessage.value = if (count > 0) {
                        "Synced $count offline banner(s) to cloud!"
                    } else {
                        "All banners are up to date with cloud"
                    }
                },
                onFailure = { err ->
                    _statusBannerMessage.value = "Cloud sync unavailable (${err.localizedMessage ?: "Working offline"})"
                }
            )
        }
    }

    fun deleteProjectFromDashboard(bannerId: String) {
        viewModelScope.launch {
            val result = repository.deleteBannerProject(bannerId)
            result.fold(
                onSuccess = {
                    _statusBannerMessage.value = "Banner deleted from offline cache and cloud"
                },
                onFailure = { err ->
                    _statusBannerMessage.value = "Removed locally (${err.localizedMessage ?: "Cloud delete failed"})"
                }
            )
        }
    }

    fun exportCurrentBanner(
        context: Context,
        format: ExportImageFormat,
        saveToGallery: Boolean,
        shareImmediately: Boolean
    ) {
        val current = _activeProject.value ?: return
        if (_isExporting.value) return
        _isExporting.value = true
        viewModelScope.launch {
            val res = HighResBitmapExporter.renderAndExportBanner(
                context = context,
                project = current,
                format = format,
                saveToGallery = saveToGallery
            )
            _isExporting.value = false
            res.fold(
                onSuccess = { exported ->
                    _lastExportResult.value = exported
                    _statusBannerMessage.value = if (exported.gallerySaved) {
                        "Exported ${exported.widthPx}×${exported.heightPx} ${format.extension.uppercase()} to Gallery!"
                    } else {
                        "Rendered ${exported.widthPx}×${exported.heightPx} ${format.extension.uppercase()}!"
                    }
                    if (shareImmediately) {
                        val shared = HighResBitmapExporter.launchShareIntent(context, exported)
                        if (!shared) {
                            _statusBannerMessage.value = "Saved file, but no sharing app was found on device"
                        }
                    }
                },
                onFailure = { err ->
                    _statusBannerMessage.value = "Export failed: ${err.localizedMessage ?: "Bitmap error"}"
                }
            )
        }
    }

    private companion object {
        const val TAG = "BannerStudioVM"
    }
}
