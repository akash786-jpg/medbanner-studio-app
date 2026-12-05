package com.example.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine.BilingualTypographyEngine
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmartFormInspectorTab(
    project: BannerProjectDomain,
    onSwitchCategory: (MedicalCategory, Boolean) -> Unit,
    onUpdateFormData: ((BannerFormData) -> BannerFormData) -> Unit,
    onApplyQuickPhrase: (String, LayerBindingKey) -> Unit,
    onFocusBoundLayer: (LayerBindingKey) -> Unit
) {
    val cat = project.category
    val form = project.formData

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Specialty Schema Selector
        Text(
            text = "Medical Specialty Schema (বিভাগ নির্বাচন করুন)",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MedicalCategory.entries.forEach { specialty ->
                val selected = specialty == cat
                FilterChip(
                    selected = selected,
                    onClick = { onSwitchCategory(specialty, false) },
                    label = {
                        Column(modifier = Modifier.padding(vertical = 2.dp)) {
                            Text(
                                text = specialty.titleEn,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = specialty.titleBn,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    },
                    modifier = Modifier.testTag("schema_chip_${specialty.name.lowercase()}")
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Active Schema: ${cat.titleBn}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            OutlinedButton(
                onClick = { onSwitchCategory(cat, true) },
                modifier = Modifier.testTag("reset_specialty_sample_button")
            ) {
                Text("Load Sample Bilingual Data", style = MaterialTheme.typography.labelSmall)
            }
        }

        HorizontalDivider()

        // 2. One-Tap Bilingual Phrase Helper Chips
        Text(
            text = "One-Tap Bengali & English Clinical Phrases",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BilingualTypographyEngine.quickMedicalPhrases.forEach { preset ->
                AssistChip(
                    onClick = {
                        onFocusBoundLayer(preset.targetBinding)
                        onApplyQuickPhrase(preset.textBnEn, preset.targetBinding)
                    },
                    label = { Text("+ ${preset.labelEn}") }
                )
            }
        }

        // 3. Real-Time Bound Smart Form Fields
        OutlinedTextField(
            value = form.clinicName,
            onValueChange = { value ->
                onFocusBoundLayer(LayerBindingKey.CLINIC_NAME)
                onUpdateFormData { it.copy(clinicName = value) }
            },
            label = { Text(cat.clinicLabel) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_clinic_name")
        )

        OutlinedTextField(
            value = form.doctorName,
            onValueChange = { value ->
                onFocusBoundLayer(LayerBindingKey.DOCTOR_NAME)
                onUpdateFormData { it.copy(doctorName = value) }
            },
            label = { Text(cat.doctorLabel) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_doctor_name")
        )

        OutlinedTextField(
            value = form.qualifications,
            onValueChange = { value ->
                onFocusBoundLayer(LayerBindingKey.QUALIFICATIONS)
                onUpdateFormData { it.copy(qualifications = value) }
            },
            label = { Text(cat.qualificationsLabel) },
            maxLines = 2,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_qualifications")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = form.registrationNo,
                onValueChange = { value ->
                    onFocusBoundLayer(LayerBindingKey.REGISTRATION_NO)
                    onUpdateFormData { it.copy(registrationNo = value) }
                },
                label = { Text(cat.registrationLabel) },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_registration_no")
            )
            OutlinedTextField(
                value = form.contactText,
                onValueChange = { value ->
                    onFocusBoundLayer(LayerBindingKey.SCHEDULE_TIMING)
                    onUpdateFormData { it.copy(contactText = value) }
                },
                label = { Text(cat.contactLabel) },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_contact_text")
            )
        }

        // Specialty-Distinct Schema Fields (Dynamic per MedicalCategory)
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${cat.titleEn} Specific Fields",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = form.specialtyField1,
                    onValueChange = { value ->
                        onFocusBoundLayer(LayerBindingKey.SPECIALTY_EXTRA_1)
                        onUpdateFormData { it.copy(specialtyField1 = value) }
                    },
                    label = { Text(cat.specialtyField1Label) },
                    placeholder = { Text(cat.specialtyField1Hint) },
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_specialty_field_1")
                )
                OutlinedTextField(
                    value = form.specialtyField2,
                    onValueChange = { value ->
                        onFocusBoundLayer(LayerBindingKey.SPECIALTY_EXTRA_2)
                        onUpdateFormData { it.copy(specialtyField2 = value) }
                    },
                    label = { Text(cat.specialtyField2Label) },
                    placeholder = { Text(cat.specialtyField2Hint) },
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_specialty_field_2")
                )
            }
        }

        OutlinedTextField(
            value = form.treatmentsText,
            onValueChange = { value ->
                onFocusBoundLayer(LayerBindingKey.TREATMENT_LIST)
                onUpdateFormData { it.copy(treatmentsText = value) }
            },
            label = { Text(cat.treatmentsLabel) },
            minLines = 3,
            maxLines = 6,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_treatments_list")
        )

        OutlinedTextField(
            value = form.scheduleText,
            onValueChange = { value ->
                onFocusBoundLayer(LayerBindingKey.SCHEDULE_TIMING)
                onUpdateFormData { it.copy(scheduleText = value) }
            },
            label = { Text(cat.scheduleLabel) },
            maxLines = 2,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_schedule_text")
        )

        OutlinedTextField(
            value = form.addressText,
            onValueChange = { value ->
                onFocusBoundLayer(LayerBindingKey.SCHEDULE_TIMING)
                onUpdateFormData { it.copy(addressText = value) }
            },
            label = { Text(cat.addressLabel) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_address_text")
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LayerStackInspectorTab(
    project: BannerProjectDomain,
    selectedLayerId: String?,
    onSelectLayer: (String) -> Unit,
    onToggleVisibility: (String) -> Unit,
    onToggleLock: (String) -> Unit,
    onBringForward: (String) -> Unit,
    onSendBackward: (String) -> Unit,
    onAddLayer: (LayerType) -> Unit,
    onDeleteSelectedLayer: () -> Unit,
    onUpdateSelectedLayer: ((CanvasLayer) -> CanvasLayer) -> Unit,
    onUpdateSelectedLayerLive: ((CanvasLayer) -> CanvasLayer) -> Unit = onUpdateSelectedLayer,
    onSliderDragStart: () -> Unit = {},
    onLaunchPhotoPickerForSelectedLayer: () -> Unit
) {
    val selectedLayer = project.layers.firstOrNull { it.layerId == selectedLayerId }
    var sizeSliderUndoCaptured by remember(selectedLayerId) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Add New Layer Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onAddLayer(LayerType.TEXT) },
                modifier = Modifier.testTag("add_text_layer_button")
            ) {
                Icon(Icons.Default.TextFields, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("+ Text Layer")
            }
            OutlinedButton(
                onClick = { onAddLayer(LayerType.DOCTOR_PHOTO) },
                modifier = Modifier.testTag("add_photo_layer_button")
            ) {
                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("+ Doctor Photo")
            }
            OutlinedButton(
                onClick = { onAddLayer(LayerType.LOGO_BADGE) },
                modifier = Modifier.testTag("add_logo_layer_button")
            ) {
                Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("+ Clinic Logo")
            }
        }

        // Selected Layer Fine-Tuning Inspector
        if (selectedLayer != null) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Selected: ${selectedLayer.name}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Type: ${selectedLayer.type.displayName} • Bound: ${selectedLayer.bindingKey.displayName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onDeleteSelectedLayer,
                            modifier = Modifier.testTag("delete_selected_layer_button")
                        ) {
                            Icon(
                                Icons.Default.DeleteOutline,
                                contentDescription = "Delete Layer",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    // If image or logo layer, show Photo Picker button & preset switcher
                    if (selectedLayer.type == LayerType.DOCTOR_PHOTO || selectedLayer.type == LayerType.LOGO_BADGE) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onLaunchPhotoPickerForSelectedLayer,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pick_custom_photo_button")
                            ) {
                                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Choose Photo from Device")
                            }
                            if (selectedLayer.customImageUri.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        onUpdateSelectedLayer { it.copy(customImageUri = "") }
                                    }
                                ) {
                                    Text("Reset Preset")
                                }
                            }
                        }
                    }

                    // Direct layer text override field
                    OutlinedTextField(
                        value = selectedLayer.customText,
                        onValueChange = { txt ->
                            onUpdateSelectedLayer { it.copy(customText = txt) }
                        },
                        label = { Text("Layer Content / Caption (বাংলা বা English)") },
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("selected_layer_text_input")
                    )

                    // Width & Height Sliders
                    Text(
                        text = "Width: ${(selectedLayer.widthPercent * 100).toInt()}% • Height: ${(selectedLayer.heightPercent * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Slider(
                            value = selectedLayer.widthPercent,
                            onValueChange = { w ->
                                if (!sizeSliderUndoCaptured) {
                                    onSliderDragStart()
                                    sizeSliderUndoCaptured = true
                                }
                                onUpdateSelectedLayerLive { it.copy(widthPercent = w.coerceIn(0.08f, 0.96f)) }
                            },
                            onValueChangeFinished = { sizeSliderUndoCaptured = false },
                            valueRange = 0.08f..0.96f,
                            modifier = Modifier.weight(1f)
                        )
                        Slider(
                            value = selectedLayer.heightPercent,
                            onValueChange = { h ->
                                if (!sizeSliderUndoCaptured) {
                                    onSliderDragStart()
                                    sizeSliderUndoCaptured = true
                                }
                                onUpdateSelectedLayerLive { it.copy(heightPercent = h.coerceIn(0.06f, 0.85f)) }
                            },
                            onValueChangeFinished = { sizeSliderUndoCaptured = false },
                            valueRange = 0.06f..0.85f,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Frame Shape Selector
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FrameShape.entries.forEach { shape ->
                            FilterChip(
                                selected = selectedLayer.frameShape == shape,
                                onClick = {
                                    onUpdateSelectedLayer { it.copy(frameShape = shape) }
                                },
                                label = { Text(shape.displayName, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }
        }

        // Layer Stack List (Top zIndex first)
        Text(
            text = "Canvas Layer Stack (${project.layers.size} layers — tap to select or drag on canvas)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )

        val orderedLayers = project.layers.sortedByDescending { it.zIndex }
        orderedLayers.forEach { layer ->
            val isSelected = layer.layerId == selectedLayerId
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectLayer(layer.layerId) }
                    .testTag("layer_row_${layer.layerId}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${layer.name} (z:${layer.zIndex})",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = layer.customText.ifBlank { layer.type.displayName },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(onClick = { onBringForward(layer.layerId) }) {
                        Icon(Icons.Default.ArrowUpward, contentDescription = "Bring Forward", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { onSendBackward(layer.layerId) }) {
                        Icon(Icons.Default.ArrowDownward, contentDescription = "Send Backward", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { onToggleLock(layer.layerId) }) {
                        Icon(
                            imageVector = if (layer.locked) Icons.Default.Lock else Icons.Default.LockOpen,
                            contentDescription = "Toggle Lock",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = { onToggleVisibility(layer.layerId) }) {
                        Icon(
                            imageVector = if (layer.visible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = "Toggle Visibility",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TypographyInspectorTab(
    project: BannerProjectDomain,
    selectedLayerId: String?,
    onUpdateGlobalFonts: (BengaliFontOption, EnglishFontOption) -> Unit,
    onUpdateSelectedLayer: ((CanvasLayer) -> CanvasLayer) -> Unit,
    onUpdateSelectedLayerLive: ((CanvasLayer) -> CanvasLayer) -> Unit = onUpdateSelectedLayer,
    onSliderDragStart: () -> Unit = {}
) {
    val selectedLayer = project.layers.firstOrNull { it.layerId == selectedLayerId }
    var fontSliderUndoCaptured by remember(selectedLayerId) { mutableStateOf(false) }

    val colorSwatches = listOf(
        "#FFFFFF", "#0F172A", "#00796B", "#1A365D", "#E53935",
        "#D97706", "#0284C7", "#6D28D9", "#15803D", "#00000000"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Bilingual Bengali & English Typography Engine",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Automatically segments Bengali Unicode (বাংলা যুক্তাক্ষর) and English scripts so each renders in its paired bundled font.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // 1. Bengali Font Selection
        Text(
            text = "Bengali Script Font (বাংলা ফন্ট)",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BengaliFontOption.entries.forEach { bnOption ->
                val isSelected = (selectedLayer?.bengaliFont ?: project.bengaliFont) == bnOption
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            onUpdateGlobalFonts(bnOption, project.englishFont)
                        }
                        .testTag("bn_font_${bnOption.name.lowercase()}")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = bnOption.displayName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = bnOption.sampleBn,
                            fontFamily = BilingualTypographyEngine.getComposeBengaliFont(bnOption),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }

        // 2. English Font Selection
        Text(
            text = "English Script Font (ইংরেজি ফন্ট)",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            EnglishFontOption.entries.forEach { enOption ->
                val isSelected = (selectedLayer?.englishFont ?: project.englishFont) == enOption
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        }
                    ),
                    modifier = Modifier
                        .width(175.dp)
                        .clickable {
                            onUpdateGlobalFonts(project.bengaliFont, enOption)
                        }
                        .testTag("en_font_${enOption.name.lowercase()}")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = enOption.displayName,
                            fontFamily = BilingualTypographyEngine.getComposeEnglishFont(enOption),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = enOption.sampleEn,
                            fontFamily = BilingualTypographyEngine.getComposeEnglishFont(enOption),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }

        // 3. Selected Layer Font Size & Color Swatches
        if (selectedLayer != null) {
            HorizontalDivider()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.FormatSize, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = "Selected Layer (${selectedLayer.name}) Size: ${selectedLayer.fontSizeSp} sp",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Slider(
                value = selectedLayer.fontSizeSp.toFloat(),
                onValueChange = { sz ->
                    if (!fontSliderUndoCaptured) {
                        onSliderDragStart()
                        fontSliderUndoCaptured = true
                    }
                    onUpdateSelectedLayerLive { it.copy(fontSizeSp = sz.toInt().coerceIn(8, 36)) }
                },
                onValueChangeFinished = { fontSliderUndoCaptured = false },
                valueRange = 8f..36f,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Selected Layer Text Color",
                style = MaterialTheme.typography.labelMedium
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                colorSwatches.filter { it != "#00000000" }.forEach { hex ->
                    ColorSwatchCircle(
                        hex = hex,
                        isSelected = selectedLayer.textColorHex.equals(hex, ignoreCase = true),
                        onClick = {
                            onUpdateSelectedLayer { it.copy(textColorHex = hex) }
                        }
                    )
                }
            }

            Text(
                text = "Selected Layer Background / Badge Fill",
                style = MaterialTheme.typography.labelMedium
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                colorSwatches.forEach { hex ->
                    ColorSwatchCircle(
                        hex = hex,
                        isSelected = selectedLayer.backgroundColorHex.equals(hex, ignoreCase = true),
                        onClick = {
                            onUpdateSelectedLayer { it.copy(backgroundColorHex = hex) }
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun ColorSwatchCircle(
    hex: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val isTransparent = hex == "#00000000"
    val parsedColor = if (isTransparent) {
        Color.LightGray.copy(alpha = 0.25f)
    } else {
        BilingualTypographyEngine.parseColorSafe(hex)
    }
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(36.dp)
            .clip(CircleShape)
            .background(parsedColor, CircleShape)
            .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isTransparent) {
            Text("Ø", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FormatThemeInspectorTab(
    project: BannerProjectDomain,
    onSwitchAspectRatio: (BannerAspectRatio) -> Unit,
    onApplyThemePalette: (String, String, String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Banner Aspect Ratio & Print/Social Format",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        BannerAspectRatio.entries.forEach { ratio ->
            val selected = project.aspectRatio == ratio
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSwitchAspectRatio(ratio) }
                    .testTag("aspect_ratio_${ratio.name.lowercase()}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ratio.displayTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = ratio.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${ratio.widthPx}×${ratio.heightPx}",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        HorizontalDivider()

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Default.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(
                text = "Clinical Color Theme Presets",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }

        MedicalTemplateFactory.clinicalThemePalettes.forEach { palette ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onApplyThemePalette(
                            palette.primaryHex,
                            palette.accentHex,
                            palette.backgroundHex
                        )
                    }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = palette.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(palette.primaryHex, palette.accentHex, palette.backgroundHex).forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(BilingualTypographyEngine.parseColorSafe(hex))
                                    .border(1.dp, Color.Gray, CircleShape)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
