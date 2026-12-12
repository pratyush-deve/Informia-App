package com.pratyush.infoapp.ui.vault.editor

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.InsertDriveFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import android.widget.Toast
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.pratyush.infoapp.data.local.CardFieldType
import com.pratyush.infoapp.data.local.CardType
import com.pratyush.infoapp.ui.components.InformiaLoadingIndicator
import com.pratyush.infoapp.ui.vault.CardEditorState
import com.pratyush.infoapp.ui.vault.VaultCategory
import com.pratyush.infoapp.ui.vault.components.ProfileAvatar
import com.pratyush.infoapp.ui.vault.utils.FileType
import com.pratyush.infoapp.ui.vault.utils.createTempImageUri
import com.pratyush.infoapp.ui.vault.utils.getFileType
import com.pratyush.infoapp.ui.vault.utils.gradientOptions
import com.pratyush.infoapp.utils.decodeImageUriGroup
import com.pratyush.infoapp.utils.encodeImageUriGroup
import com.pratyush.infoapp.utils.isImageUriGroup
import com.pratyush.infoapp.utils.primaryAttachmentUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CardEditScreen(
    navController: NavController,
    state: CardEditorState,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    onTitleChange: (String) -> Unit,
    onGradientChange: (Long, Long) -> Unit,
    onCategoryChange: (VaultCategory) -> Unit = {},
    onImageChange: (String?) -> Unit,
    onAddField: () -> Unit,
    onRemoveField: (Long) -> Unit,
    onFieldLabelChange: (Long, String) -> Unit,
    onFieldValueChange: (Long, String) -> Unit,
    onFieldTypeChange: (Long, CardFieldType) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    var showAttachmentOptions by remember { mutableStateOf(false) }
    var showReplaceConfirmation by remember { mutableStateOf(false) }
    var showAddImageDialog by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    val selectedImageUris = remember(context, state.imageUri) {
        val attachment = state.imageUri
        if (attachment.isNullOrBlank()) emptyList()
        else if (isImageUriGroup(attachment)) decodeImageUriGroup(attachment)
        else listOf(attachment)
    }

    val attachmentTypes = remember(context, selectedImageUris) {
        selectedImageUris.map { uriString ->
            try {
                getFileType(context, Uri.parse(uriString))
            } catch (e: Exception) {
                FileType.UNKNOWN
            }
        }
    }

    val containsPdf = remember(attachmentTypes) { attachmentTypes.contains(FileType.PDF) }
    val containsImages = remember(attachmentTypes) { attachmentTypes.contains(FileType.IMAGE) }
    val isMixedAttachment = remember(containsPdf, containsImages) { containsPdf && containsImages }

    val hasImages = remember(containsImages, containsPdf) { containsImages && !containsPdf }
    val hasPdf = remember(containsPdf, containsImages) { containsPdf && !containsImages }
    val isPdfSelected = hasPdf

    fun appendImageUris(newUris: List<Uri>) {
        if (newUris.isEmpty()) return
        val newUriStrings = newUris.map { it.toString() }
        onImageChange(
            if (state.type == CardType.PROFILE) newUriStrings.firstOrNull()
            else encodeImageUriGroup(selectedImageUris.map { it.toString() } + newUriStrings)
        )
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (hasPdf) {
            Toast.makeText(context, "Unavailable - This card already contains a PDF", Toast.LENGTH_LONG).show()
        } else {
            appendImageUris(uris)
        }
    }

    val attachmentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            runCatching { context.contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            val selectedFileType = getFileType(context, it)
            if (selectedFileType == FileType.PDF) {
                if (hasImages) {
                    Toast.makeText(context, "Unavailable - This card already contains image attachments", Toast.LENGTH_LONG).show()
                } else {
                    onImageChange(it.toString())
                }
            } else {
                if (hasPdf) {
                    Toast.makeText(context, "Unavailable - This card already contains a PDF", Toast.LENGTH_LONG).show()
                } else {
                    appendImageUris(listOf(it))
                }
            }
        }
    }

    val cameraPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && pendingCameraUri != null) {
            if (hasPdf) {
                Toast.makeText(context, "Unavailable - This card already contains a PDF", Toast.LENGTH_LONG).show()
            } else {
                if (state.type == CardType.PROFILE) onImageChange(pendingCameraUri.toString())
                else appendImageUris(listOf(pendingCameraUri!!))
            }
        }
        if (!success) pendingCameraUri = null
    }

    val primaryUriString = remember(state.imageUri) { primaryAttachmentUri(state.imageUri) }
    val primaryUri = remember(primaryUriString) {
        if (primaryUriString?.isNotEmpty() == true) {
            try { primaryUriString.toUri() } catch (e: Exception) { null }
        } else null
    }
    val fileType = remember(primaryUri) { primaryUri?.let { getFileType(context, it) } ?: FileType.UNKNOWN }

    var pdfBitmap by remember(primaryUri) { mutableStateOf<Bitmap?>(null) }
    var pdfLoading by remember(primaryUri) { mutableStateOf(false) }
    var pdfError by remember(primaryUri) { mutableStateOf(false) }

    LaunchedEffect(primaryUri) {
        if (fileType == FileType.PDF && primaryUri != null) {
            pdfLoading = true
            pdfError = false
            val bitmap = withContext(Dispatchers.IO) {
                try {
                    val pfd = if (primaryUri.scheme == "file") {
                        ParcelFileDescriptor.open(java.io.File(primaryUri.path!!), ParcelFileDescriptor.MODE_READ_ONLY)
                    } else context.contentResolver.openFileDescriptor(primaryUri, "r")
                    pfd?.use {
                        PdfRenderer(it).use { renderer ->
                            if (renderer.pageCount > 0) {
                                val page = renderer.openPage(0)
                                val bmp = Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888)
                                bmp.eraseColor(android.graphics.Color.WHITE)
                                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                page.close()
                                Bitmap.createScaledBitmap(bmp, (bmp.width * 0.5f).toInt(), (bmp.height * 0.5f).toInt(), true)
                            } else null
                        }
                    }
                } catch (e: Exception) { null }
            }
            if (bitmap != null) { pdfBitmap = bitmap; pdfError = false }
            else { pdfBitmap = null; pdfError = true }
            pdfLoading = false
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize().imePadding(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(text = if (state.id == 0L) "Create Card" else "Edit Card", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold) },
                navigationIcon = { IconButton(onClick = onDismiss) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Navigate back") } },
                actions = {
                    if (state.isSaving) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            InformiaLoadingIndicator(
                                size = 24.dp,
                                indicatorColor = MaterialTheme.colorScheme.primary,
                                contentDescription = "Saving card"
                            )
                        }
                    } else {
                        FilledIconButton(
                            onClick = {
                                if (isMixedAttachment) {
                                    Toast.makeText(context, "Cannot save: mixed image and PDF attachments are invalid.", Toast.LENGTH_LONG).show()
                                } else {
                                    onSave()
                                }
                            },
                            enabled = !state.isSaving,
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.size(40.dp)
                        ) { Icon(Icons.Default.Check, contentDescription = "Save card", tint = MaterialTheme.colorScheme.onPrimary) }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface, titleContentColor = MaterialTheme.colorScheme.onSurface)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddField,
                icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                text = { Text("Add Field") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape,
                modifier = Modifier.navigationBarsPadding().imePadding()
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onTap = {
                        focusManager.clearFocus()
                    })
                }
                .verticalScroll(rememberScrollState())
                .padding(paddingValues)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(text = "Customize your personal card", style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 4.dp).padding(bottom = 8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Details", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium, fontSize = 14.sp), color = MaterialTheme.colorScheme.secondary)
                
                var titleFieldValue by remember {
                    mutableStateOf(
                        TextFieldValue(
                            text = state.title,
                            selection = TextRange(state.title.length)
                        )
                    )
                }
                LaunchedEffect(state.title) {
                    if (state.title != titleFieldValue.text) {
                        titleFieldValue = TextFieldValue(
                            text = state.title,
                            selection = TextRange(state.title.length)
                        )
                    }
                }
                var hasFocusedTitleOnce by remember { mutableStateOf(false) }
                var isTitleFocused by remember { mutableStateOf(false) }

                Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerLow, tonalElevation = 1.dp) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TextField(
                                value = titleFieldValue,
                                onValueChange = { newValue ->
                                    titleFieldValue = newValue
                                    onTitleChange(newValue.text)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .focusRequester(focusRequester)
                                    .onFocusChanged { focusState ->
                                        isTitleFocused = focusState.isFocused
                                        if (focusState.isFocused && !hasFocusedTitleOnce) {
                                            titleFieldValue = titleFieldValue.copy(
                                                selection = TextRange(0, titleFieldValue.text.length)
                                            )
                                            hasFocusedTitleOnce = true
                                        } else if (!focusState.isFocused) {
                                            hasFocusedTitleOnce = false
                                        }
                                    },
                                label = { Text("Card Title") },
                                shape = RoundedCornerShape(16.dp),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    disabledIndicatorColor = Color.Transparent
                                ),
                                maxLines = 2
                            )
                            
                            if (isTitleFocused) {
                                FilledIconButton(
                                    onClick = {
                                        focusManager.clearFocus()
                                    },
                                    modifier = Modifier.size(56.dp),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Save title"
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium, fontSize = 14.sp),
                    color = MaterialTheme.colorScheme.secondary
                )
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 1.dp
                ) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VaultCategory.entries.forEach { category ->
                            val selected = state.category == category
                            Surface(
                                onClick = { onCategoryChange(category) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) {
                                    category.gradientStart.copy(alpha = 0.24f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHighest
                                },
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) category.glowColor else Color.Transparent
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = category.icon,
                                        contentDescription = null,
                                        tint = if (selected) category.glowColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = category.title,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                        ),
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Preview", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium, fontSize = 14.sp), color = MaterialTheme.colorScheme.secondary)
                    if (state.type != CardType.PROFILE && !isPdfSelected) {
                        IconButton(
                            onClick = { showAddImageDialog = true },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = "Add preview images",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                val hasAttachment = !state.imageUri.isNullOrBlank()
                if (!hasAttachment) {
                    Surface(
                        onClick = { if (isPdfSelected) showReplaceConfirmation = true else showAttachmentOptions = true },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.size(width = 160.dp, height = 213.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxSize().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Icon(imageVector = if (state.type == CardType.PROFILE) Icons.Outlined.PhotoCamera else Icons.Outlined.Image, contentDescription = null, modifier = Modifier.size(36.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(text = if (state.type == CardType.PROFILE) "Add Photo" else "Add Preview", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            Text(text = if (state.type == CardType.PROFILE) "Image files" else "Images or PDF", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                    }
                } else if (isMixedAttachment) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.size(width = 160.dp, height = 213.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxSize().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Icon(imageVector = Icons.AutoMirrored.Outlined.InsertDriveFile, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Invalid State", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onErrorContainer, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            Text(text = "Mixed PDF & Images", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                    }
                } else if (state.type == CardType.PROFILE) {
                    Surface(
                        onClick = { showAttachmentOptions = true },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 2.dp,
                        modifier = Modifier.size(width = 160.dp, height = 213.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            val brush = Brush.horizontalGradient(listOf(Color(state.gradientStart), Color(state.gradientEnd)))
                            Box(modifier = Modifier.fillMaxSize().background(brush), contentAlignment = Alignment.Center) {
                                ProfileAvatar(imageUri = state.imageUri, size = 80.dp)
                            }
                            Surface(
                                onClick = { onImageChange(null) },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                tonalElevation = 4.dp,
                                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Remove preview", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                } else if (selectedImageUris.size == 1) {
                    PreviewItemCard(
                        uriString = selectedImageUris.first(),
                        onRemove = { onImageChange(null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(3f / 4f)
                            .clickable { if (isPdfSelected) showReplaceConfirmation = true else showAttachmentOptions = true }
                    )
                } else {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(selectedImageUris) { uriString ->
                            PreviewItemCard(
                                uriString = uriString,
                                onRemove = {
                                    onImageChange(encodeImageUriGroup(selectedImageUris.filterNot { it == uriString }))
                                },
                                modifier = Modifier
                                    .size(width = 160.dp, height = 213.dp)
                                    .clickable { if (isPdfSelected) showReplaceConfirmation = true else showAttachmentOptions = true }
                            )
                        }
                        if (!isPdfSelected) {
                            item {
                                Surface(
                                    onClick = { showAddImageDialog = true },
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.size(width = 160.dp, height = 213.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Add,
                                            contentDescription = "Add more previews",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "Add Preview",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(text = "Card Style", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium, fontSize = 14.sp), color = MaterialTheme.colorScheme.secondary)
                Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerLow, tonalElevation = 1.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(text = "Colors", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            LazyRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                items(gradientOptions) { option ->
                                    val selected = state.gradientStart == option.start && state.gradientEnd == option.end
                                    Box(modifier = Modifier.size(56.dp).clip(CircleShape).background(Brush.horizontalGradient(listOf(Color(option.start), Color(option.end)))).clickable { onGradientChange(option.start, option.end) }, contentAlignment = Alignment.Center) {
                                        if (selected) {
                                            Box(modifier = Modifier.fillMaxSize().padding(4.dp).border(2.5.dp, Color.White, CircleShape))
                                            Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "Fields", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium, fontSize = 14.sp), color = MaterialTheme.colorScheme.secondary)
                if (state.fields.isEmpty()) {
                    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Text(text = "No Fields Added", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Tap the 'Add Field' button below to add custom fields to this card.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                    }
                } else {
                    state.fields.forEach { field ->
                        AnimatedVisibility(visible = true, enter = fadeIn() + scaleIn(initialScale = 0.95f), exit = fadeOut() + scaleOut(targetScale = 0.95f)) {
                            EditableFieldCard(field = field, onLabelChange = { onFieldLabelChange(field.id, it) }, onValueChange = { onFieldValueChange(field.id, it) }, onTypeChange = { onFieldTypeChange(field.id, it) }, onRemove = { onRemoveField(field.id) })
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
    if (showReplaceConfirmation) {
        AlertDialog(
            onDismissRequest = { showReplaceConfirmation = false },
            shape = RoundedCornerShape(24.dp),
            icon = { Icon(imageVector = Icons.AutoMirrored.Outlined.InsertDriveFile, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text(text = "Replace PDF Document?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) },
            text = { Text(text = "Are you sure you want to change or replace the currently attached PDF document? It can only be replaced by another PDF document, unless you remove the current attachment first.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                Button(onClick = { showReplaceConfirmation = false; showAttachmentOptions = true }, shape = RoundedCornerShape(12.dp)) { Text("Replace") }
            },
            dismissButton = { TextButton(onClick = { showReplaceConfirmation = false }) { Text(text = "Cancel", color = MaterialTheme.colorScheme.error) } }
        )
    }
    if (showAttachmentOptions) {
        AttachmentOptionsSheet(
            isVisible = showAttachmentOptions,
            onDismiss = { showAttachmentOptions = false },
            onOptionSelected = { option ->
                showAttachmentOptions = false
                when (option) {
                    AttachmentOption.GALLERY -> {
                        if (hasPdf) {
                            Toast.makeText(context, "Unavailable - This card already contains a PDF", Toast.LENGTH_LONG).show()
                        } else {
                            imagePicker.launch("image/*")
                        }
                    }
                    AttachmentOption.CAMERA -> {
                        if (hasPdf) {
                            Toast.makeText(context, "Unavailable - This card already contains a PDF", Toast.LENGTH_LONG).show()
                        } else {
                            val cameraUri = createTempImageUri(context)
                            pendingCameraUri = cameraUri
                            cameraPicker.launch(cameraUri)
                        }
                    }
                    AttachmentOption.FILES -> {
                        val mimeTypes = when {
                            state.type == CardType.PROFILE -> arrayOf("image/*")
                            hasImages -> arrayOf("image/*")
                            hasPdf -> arrayOf("application/pdf")
                            else -> arrayOf("image/*", "application/pdf")
                        }
                        attachmentPicker.launch(mimeTypes)
                    }
                }
            },
            isProfile = state.type == CardType.PROFILE,
            hasImages = selectedImageUris.isNotEmpty(),
            hasPdf = isPdfSelected
        )
    }

    if (showAddImageDialog) {
        AddImageDialog(
            isVisible = showAddImageDialog,
            onDismiss = { showAddImageDialog = false },
            onGallerySelected = {
                showAddImageDialog = false
                imagePicker.launch("image/*")
            },
            onCameraSelected = {
                showAddImageDialog = false
                val cameraUri = createTempImageUri(context)
                pendingCameraUri = cameraUri
                cameraPicker.launch(cameraUri)
            }
        )
    }
}

@Composable
fun PreviewItemCard(
    uriString: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uri = remember(uriString) { Uri.parse(uriString) }
    val itemFileType = remember(uri) { getFileType(context, uri) }

    var pdfBitmap by remember(uri) { mutableStateOf<Bitmap?>(null) }
    var pdfLoading by remember(uri) { mutableStateOf(false) }
    var pdfError by remember(uri) { mutableStateOf(false) }

    LaunchedEffect(uri) {
        if (itemFileType == FileType.PDF && uri != null) {
            pdfLoading = true
            pdfError = false
            val bitmap = withContext(Dispatchers.IO) {
                try {
                    val pfd = if (uri.scheme == "file") {
                        ParcelFileDescriptor.open(java.io.File(uri.path!!), ParcelFileDescriptor.MODE_READ_ONLY)
                    } else context.contentResolver.openFileDescriptor(uri, "r")
                    pfd?.use {
                        PdfRenderer(it).use { renderer ->
                            if (renderer.pageCount > 0) {
                                val page = renderer.openPage(0)
                                val bmp = Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888)
                                bmp.eraseColor(android.graphics.Color.WHITE)
                                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                page.close()
                                Bitmap.createScaledBitmap(bmp, (bmp.width * 0.5f).toInt(), (bmp.height * 0.5f).toInt(), true)
                            } else null
                        }
                    }
                } catch (e: Exception) { null }
            }
            if (bitmap != null) {
                pdfBitmap = bitmap
                pdfError = false
            } else {
                pdfBitmap = null
                pdfError = true
            }
            pdfLoading = false
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        tonalElevation = 2.dp,
        modifier = modifier
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (itemFileType == FileType.PDF) {
                Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
                    when {
                        pdfLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            InformiaLoadingIndicator(
                                size = 32.dp,
                                indicatorColor = MaterialTheme.colorScheme.primary,
                                contentDescription = "Preparing PDF preview"
                            )
                        }
                        pdfError -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Icon(imageVector = Icons.AutoMirrored.Outlined.InsertDriveFile, contentDescription = null, tint = Color(0xFFD32F2F), modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("PDF Error", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                        }
                        pdfBitmap != null -> Image(
                            bitmap = pdfBitmap!!.asImageBitmap(),
                            contentDescription = "PDF page preview",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = 36.dp, start = 8.dp, end = 8.dp, bottom = 8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .border(0.5.dp, Color(0xFFCCCCCC), RoundedCornerShape(4.dp)),
                            contentScale = ContentScale.Crop
                        )
                        else -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            InformiaLoadingIndicator(
                                size = 32.dp,
                                indicatorColor = MaterialTheme.colorScheme.primary,
                                contentDescription = "Preparing PDF preview"
                            )
                        }
                    }

                    // Document Header Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(32.dp)
                            .background(Color(0xFFE57373).copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.InsertDriveFile,
                            contentDescription = null,
                            tint = Color(0xFFD32F2F),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "PDF Document",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFD32F2F)
                        )
                    }
                }
            } else {
                AsyncImage(
                    model = uri,
                    contentDescription = "Image preview",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Surface(
                onClick = onRemove,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                tonalElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(28.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Remove preview",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
