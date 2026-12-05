package com.example.ui.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.engine.BilingualTypographyEngine
import com.example.engine.MedicalTemplateFactory
import com.example.engine.MedicalTemplateFactory.PreMadeMedicalTemplate
import com.example.engine.MedicalTemplateFactory.TemplateFormatGroup
import com.example.model.BannerAspectRatio
import com.example.model.MedicalCategory
import com.example.ui.canvas.LayeredBannerCanvas
import com.example.viewmodel.BannerStudioViewModel
import com.example.viewmodel.UiState

@Composable
fun TemplateGalleryScreen(
    viewModel: BannerStudioViewModel,
    userEmail: String?,
    onSignOutClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cloudState by viewModel.cloudSyncState.collectAsStateWithLifecycle()
    val isSavingSync by viewModel.isSavingSync.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusBannerMessage.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var selectedFormatGroup by remember { mutableStateOf(TemplateFormatGroup.ALL) }
    var selectedCategory by remember { mutableStateOf<MedicalCategory?>(null) }
    var previewTemplate by remember { mutableStateOf<PreMadeMedicalTemplate?>(null) }

    val allTemplates = remember { MedicalTemplateFactory.preMadeTemplateCatalog }

    val filteredTemplates by remember(searchQuery, selectedFormatGroup, selectedCategory) {
        derivedStateOf {
            val q = searchQuery.trim()
            allTemplates.filter { tpl ->
                val matchesFormat = selectedFormatGroup == TemplateFormatGroup.ALL ||
                    tpl.formatGroup == selectedFormatGroup
                val matchesCategory = selectedCategory == null || tpl.category == selectedCategory
                val matchesQuery = q.isEmpty() ||
                    tpl.nameEn.contains(q, ignoreCase = true) ||
                    tpl.nameBn.contains(q, ignoreCase = true) ||
                    tpl.category.titleEn.contains(q, ignoreCase = true) ||
                    tpl.category.titleBn.contains(q, ignoreCase = true) ||
                    tpl.tagBadge.contains(q, ignoreCase = true) ||
                    tpl.previewSubtitleBn.contains(q, ignoreCase = true)
                matchesFormat && matchesCategory && matchesQuery
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Editorial Studio Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.GridView,
                            contentDescription = "Template Gallery",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Template Gallery",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = userEmail ?: "Medical Banners & Rx Prescriptions",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                val isCloudHealthy = cloudState is UiState.Success
                AssistChip(
                    onClick = { viewModel.syncPendingLocalDrafts() },
                    label = {
                        Text(
                            text = when {
                                isSavingSync -> "Syncing"
                                isCloudHealthy -> "Synced"
                                else -> "Sync"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    },
                    leadingIcon = {
                        if (isSavingSync) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = if (isCloudHealthy) Icons.Default.CloudDone else Icons.Default.OfflinePin,
                                contentDescription = "Sync Cloud Status",
                                modifier = Modifier.size(15.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    modifier = Modifier.testTag("gallery_sync_chip")
                )

                IconButton(
                    onClick = onSignOutClicked,
                    modifier = Modifier.testTag("gallery_sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Sign Out"
                    )
                }
            }
        }

        if (statusMessage != null) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = statusMessage ?: "",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = viewModel::dismissStatusMessage) {
                        Text("OK", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // Responsive Adaptive Grid Gallery
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 168.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("template_gallery_grid")
        ) {
            // Search Bar & Header Controls spanning full grid width
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = "Search Rx, Dental, Cardiology, ব্যানার, প্রেসক্রিপশন...",
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search templates"
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear search"
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gallery_search_input")
                    )

                    // Format Group Selector (All / Prescription Rx / Banners & Signboards / Social & Cards)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TemplateFormatGroup.entries.forEach { group ->
                            val isSelected = selectedFormatGroup == group
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedFormatGroup = group },
                                label = {
                                    Text(
                                        text = group.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                leadingIcon = if (isSelected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("gallery_format_${group.name.lowercase()}")
                            )
                        }
                    }

                    // Medical Specialty Filter Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("All Specialties") },
                            modifier = Modifier.testTag("gallery_cat_all")
                        )
                        MedicalCategory.entries.forEach { cat ->
                            val isSelected = selectedCategory == cat
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedCategory = if (isSelected) null else cat
                                },
                                label = {
                                    Text(
                                        text = cat.titleEn.substringBefore(" &"),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                modifier = Modifier.testTag("gallery_cat_${cat.name.lowercase()}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Pre-Made Templates (${filteredTemplates.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Tap to preview & customize",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (filteredTemplates.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MedicalServices,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "No matching templates found",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Try clearing your search or switching back to All Formats.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            OutlinedButton(
                                onClick = {
                                    searchQuery = ""
                                    selectedFormatGroup = TemplateFormatGroup.ALL
                                    selectedCategory = null
                                }
                            ) {
                                Text("Reset Filters")
                            }
                        }
                    }
                }
            } else {
                items(
                    items = filteredTemplates,
                    key = { it.templateId }
                ) { template ->
                    TemplateGalleryGridCard(
                        template = template,
                        onPreviewClick = { previewTemplate = template },
                        onUseDirectClick = { viewModel.createProjectFromGalleryTemplate(template) }
                    )
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // Interactive Live Template Preview Dialog before entering Split-View Studio
    val activePreview = previewTemplate
    if (activePreview != null) {
        TemplateQuickPreviewDialog(
            template = activePreview,
            onDismiss = { previewTemplate = null },
            onUseTemplate = {
                previewTemplate = null
                viewModel.createProjectFromGalleryTemplate(activePreview)
            }
        )
    }
}

@Composable
private fun TemplateGalleryGridCard(
    template: PreMadeMedicalTemplate,
    onPreviewClick: () -> Unit,
    onUseDirectClick: () -> Unit
) {
    val themeColor = remember(template.themeColorHex) {
        BilingualTypographyEngine.parseColorSafe(template.themeColorHex, Color(0xFF00796B))
    }
    val accentColor = remember(template.accentColorHex) {
        BilingualTypographyEngine.parseColorSafe(template.accentColorHex, Color(0xFFE53935))
    }
    val bgColor = remember(template.backgroundColorHex) {
        BilingualTypographyEngine.parseColorSafe(template.backgroundColorHex, Color(0xFFF4FBF9))
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPreviewClick)
            .testTag("gallery_card_${template.templateId}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Miniature Visual Template Thumbnail with dedicated non-overlapping badge strip
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.22f)
                    .background(Color(0xFF1E293B))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = if (template.formatGroup == TemplateFormatGroup.PRESCRIPTION) {
                            accentColor
                        } else {
                            themeColor
                        },
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = template.tagBadge,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "${template.aspectRatio.widthPx}×${template.aspectRatio.heightPx}",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 8.5.sp,
                        color = Color(0xFFCBD5E1)
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    if (template.aspectRatio == BannerAspectRatio.PRESCRIPTION_HEADER) {
                        MiniaturePrescriptionThumbnail(
                            template = template,
                            themeColor = themeColor,
                            accentColor = accentColor,
                            bgColor = bgColor
                        )
                    } else {
                        MiniatureBannerThumbnail(
                            template = template,
                            themeColor = themeColor,
                            accentColor = accentColor,
                            bgColor = bgColor
                        )
                    }
                }
            }

            // Card Metadata & Quick Use CTA
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = template.nameEn,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = template.nameBn,
                    fontFamily = BilingualTypographyEngine.getComposeBengaliFont(template.bengaliFont),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = template.category.titleEn.substringBefore(" &"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Palette dots
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(themeColor)
                        )
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(accentColor)
                        )
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(onClick = onUseDirectClick)
                            .testTag("use_template_${template.templateId}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Use Template",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Use",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Miniature visual preview specifically crafted for 3:1 Rx Prescription Pad Headers,
 * displaying an authentic paper sheet with top colored header, Rx emblem, and ruled lines.
 */
@Composable
private fun MiniaturePrescriptionThumbnail(
    template: PreMadeMedicalTemplate,
    themeColor: Color,
    accentColor: Color,
    bgColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .border(1.dp, themeColor.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
    ) {
        // Top header stripe
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(themeColor)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Text(
                text = template.nameBn,
                fontFamily = BilingualTypographyEngine.getComposeBengaliFont(template.bengaliFont),
                color = Color.White,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Rx Split Header Row (Doctor Left | Emblem + Rx Center | Schedule Right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1.2f)) {
                Text(
                    text = template.previewDoctorLine,
                    fontFamily = BilingualTypographyEngine.getComposeEnglishFont(template.englishFont),
                    color = themeColor,
                    fontSize = 7.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "BMDC Certified Specialist",
                    color = Color(0xFF475569),
                    fontSize = 6.5.sp,
                    maxLines = 1
                )
            }

            Surface(
                color = accentColor,
                shape = CircleShape,
                modifier = Modifier.size(22.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Rx",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        HorizontalDivider(color = themeColor.copy(alpha = 0.45f), thickness = 1.dp)

        // Subtle Rx body area preview
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Rx",
                color = themeColor.copy(alpha = 0.75f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(2.5.dp)
                        .background(Color(0xFFCBD5E1), RoundedCornerShape(2.dp))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(2.5.dp)
                        .background(Color(0xFFE2E8F0), RoundedCornerShape(2.dp))
                )
            }
        }
    }
}

/**
 * Miniature visual preview for Medical Banners, Chamber Signboards, Social Posts & Visiting Cards.
 */
@Composable
private fun MiniatureBannerThumbnail(
    template: PreMadeMedicalTemplate,
    themeColor: Color,
    accentColor: Color,
    bgColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(bgColor, themeColor.copy(alpha = 0.12f))
                )
            )
            .border(1.dp, themeColor.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
    ) {
        // Header bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(themeColor)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Text(
                text = template.nameBn,
                fontFamily = BilingualTypographyEngine.getComposeBengaliFont(template.bengaliFont),
                color = Color.White,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Body row: Left text lines + Right doctor portrait preview
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Surface(
                    color = accentColor,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = template.category.titleEn.substringBefore(" &"),
                        color = Color.White,
                        fontSize = 6.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
                Text(
                    text = template.previewDoctorLine,
                    fontFamily = BilingualTypographyEngine.getComposeBengaliFont(template.bengaliFont),
                    color = themeColor,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = template.previewSubtitleBn,
                    fontFamily = BilingualTypographyEngine.getComposeBengaliFont(template.bengaliFont),
                    color = Color(0xFF334155),
                    fontSize = 6.5.sp,
                    maxLines = 2,
                    lineHeight = 8.5.sp,
                    overflow = TextOverflow.Ellipsis
                )
            }

            AsyncImage(
                model = if (template.category == MedicalCategory.PHARMACY_PATHOLOGY) {
                    R.drawable.img_medical_caduceus_badge_1796437771014
                } else {
                    R.drawable.img_doctor_portrait_placeholder_1796437768244
                },
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, themeColor, RoundedCornerShape(8.dp))
            )
        }

        // Dark contact footer bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .background(Color(0xFF0F172A))
        )
    }
}

@Composable
private fun TemplateQuickPreviewDialog(
    template: PreMadeMedicalTemplate,
    onDismiss: () -> Unit,
    onUseTemplate: () -> Unit
) {
    val previewProject = remember(template.templateId) {
        MedicalTemplateFactory.createProjectFromTemplate(
            template = template,
            userId = "preview",
            projectId = "preview_${template.templateId}"
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = template.nameEn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${template.nameBn} • ${template.aspectRatio.displayTitle}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Live rendered miniature LayeredBannerCanvas bounded safely for tall 1:1 & 4:3 formats
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp, max = 230.dp)
                        .clip(RoundedCornerShape(10.dp))
                ) {
                    LayeredBannerCanvas(
                        project = previewProject,
                        selectedLayerId = null,
                        zoomScale = 0.96f,
                        showGridGuides = false,
                        onSelectLayer = {},
                        onMoveLayerDelta = { _, _, _ -> }
                    )
                }

                Text(
                    text = "Specialty Schema: ${template.category.titleEn}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Includes ${previewProject.layers.size} independent editable layers bound to the Smart Form, paired with ${template.bengaliFont.displayName} & ${template.englishFont.displayName} fonts (${template.aspectRatio.widthPx}×${template.aspectRatio.heightPx} px).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onUseTemplate,
                modifier = Modifier.testTag("confirm_use_template_button")
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Customize in Studio")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
