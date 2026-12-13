package com.pratyush.infoapp.ui.vault.editor

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import android.provider.Settings
import android.text.format.Formatter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.InsertDriveFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
import com.pratyush.infoapp.ui.vault.editor.colorstudio.AllColorsBottomSheet
import com.pratyush.infoapp.ui.vault.editor.colorstudio.CardColorStudioSection
import com.pratyush.infoapp.ui.vault.editor.colorstudio.MascotMood
import com.pratyush.infoapp.ui.vault.editor.colorstudio.PaintballProjectileOverlay
import com.pratyush.infoapp.ui.vault.editor.colorstudio.PaintballShot
import com.pratyush.infoapp.ui.vault.pdf.PdfViewerScreen
import com.pratyush.infoapp.ui.vault.utils.FileType
import com.pratyush.infoapp.ui.vault.utils.GradientOption
import com.pratyush.infoapp.ui.vault.utils.createTempImageUri
import com.pratyush.infoapp.ui.vault.utils.getFileType
import com.pratyush.infoapp.ui.vault.utils.toneFor
import com.pratyush.infoapp.utils.decodeImageUriGroup
import com.pratyush.infoapp.utils.encodeImageUriGroup
import com.pratyush.infoapp.utils.isImageUriGroup
import com.pratyush.infoapp.utils.primaryAttachmentUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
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
    val keyboardController = LocalSoftwareKeyboardController.current
    var showAttachmentOptions by remember { mutableStateOf(false) }
    var showReplaceConfirmation by remember { mutableStateOf(false) }
    var showAddImageDialog by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboardController?.show()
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
    var pdfPageCount by remember(primaryUri) { mutableStateOf(0) }
    var pdfLoading by remember(primaryUri) { mutableStateOf(false) }
    var pdfError by remember(primaryUri) { mutableStateOf(false) }
    var showPdfPreview by remember { mutableStateOf(false) }

    LaunchedEffect(primaryUri) {
        if (fileType == FileType.PDF && primaryUri != null) {
            pdfLoading = true
            pdfError = false
            val result = withContext(Dispatchers.IO) {
                try {
                    val pfd = if (primaryUri.scheme == "file") {
                        ParcelFileDescriptor.open(java.io.File(primaryUri.path!!), ParcelFileDescriptor.MODE_READ_ONLY)
                    } else context.contentResolver.openFileDescriptor(primaryUri, "r")
                    pfd?.use {
                        PdfRenderer(it).use { renderer ->
                            val count = renderer.pageCount
                            if (count > 0) {
                                val page = renderer.openPage(0)
                                val bmp = Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888)
                                bmp.eraseColor(android.graphics.Color.WHITE)
                                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                page.close()
                                val scaled = Bitmap.createScaledBitmap(bmp, (bmp.width * 0.5f).toInt(), (bmp.height * 0.5f).toInt(), true)
                                scaled to count
                            } else null
                        }
                    }
                } catch (e: Exception) { null }
            }
            if (result != null) {
                pdfBitmap = result.first
                pdfPageCount = result.second
                pdfError = false
            } else {
                pdfBitmap = null
                pdfPageCount = 0
                pdfError = true
            }
            pdfLoading = false
        }
    }

    var hasSelectedCategory by remember(state.id) { mutableStateOf(state.id != 0L) }
    val targetContainerColor = if (hasSelectedCategory) {
        state.category.glowColor
    } else {
        MaterialTheme.colorScheme.primary
    }
    val targetContentColor = if (hasSelectedCategory) {
        if (state.category.glowColor.luminance() > 0.4f) Color(0xFF111827) else Color.White
    } else {
        MaterialTheme.colorScheme.onPrimary
    }
    val chipContainerColor by animateColorAsState(
        targetValue = targetContainerColor,
        label = "CategoryContainerColor"
    )
    val chipContentColor by animateColorAsState(
        targetValue = targetContentColor,
        label = "CategoryContentColor"
    )
    val faintBorderColor by animateColorAsState(
        targetValue = if (hasSelectedCategory) {
            lerp(MaterialTheme.colorScheme.outlineVariant, targetContainerColor, 0.22f)
        } else {
            MaterialTheme.colorScheme.outlineVariant
        },
        label = "CategoryFaintBorderColor"
    )
    val splitButtonColors = ButtonDefaults.buttonColors(
        containerColor = chipContainerColor,
        contentColor = chipContentColor
    )

    val reducedMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }
    var muzzleRootOffset by remember { mutableStateOf<Offset?>(null) }
    var attachmentTargetRootOffset by remember { mutableStateOf<Offset?>(null) }
    var activeShot by remember { mutableStateOf<PaintballShot?>(null) }
    var mascotMood by remember { mutableStateOf(MascotMood.IDLE) }
    var showAllColorsSheet by remember { mutableStateOf(false) }

    var previousGradientStart by remember(state.id) { mutableStateOf(state.gradientStart) }
    var previousGradientEnd by remember(state.id) { mutableStateOf(state.gradientEnd) }
    var displayedGradientStart by remember(state.id) { mutableStateOf(state.gradientStart) }
    var displayedGradientEnd by remember(state.id) { mutableStateOf(state.gradientEnd) }
    var splashGeneration by remember { mutableStateOf(0L) }
    val splashProgress = remember { Animatable(1f) }

    LaunchedEffect(state.id, state.gradientStart, state.gradientEnd) {
        if (activeShot == null) {
            previousGradientStart = state.gradientStart
            previousGradientEnd = state.gradientEnd
            displayedGradientStart = state.gradientStart
            displayedGradientEnd = state.gradientEnd
            splashProgress.snapTo(1f)
        }
    }

    LaunchedEffect(splashGeneration) {
        if (splashGeneration > 0L) {
            if (reducedMotion) {
                splashProgress.snapTo(1f)
            } else {
                splashProgress.snapTo(0.05f)
                splashProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    LaunchedEffect(mascotMood) {
        if (mascotMood == MascotMood.EXCITED) {
            delay(650L)
            mascotMood = MascotMood.IDLE
        }
    }

    fun fireGradient(option: GradientOption) {
        onGradientChange(option.start, option.end)
        mascotMood = MascotMood.SHOOTING
        activeShot = PaintballShot(id = System.nanoTime(), option = option)
    }

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize().imePadding(),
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
                                indicatorColor = chipContainerColor,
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
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = chipContainerColor,
                                contentColor = chipContentColor
                            ),
                            modifier = Modifier.size(40.dp)
                        ) { Icon(Icons.Default.Check, contentDescription = "Save card", tint = chipContentColor) }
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
                containerColor = chipContainerColor,
                contentColor = chipContentColor,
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
            val isImeVisible = WindowInsets.isImeVisible
            var wasImeVisible by remember { mutableStateOf(false) }

            LaunchedEffect(isImeVisible) {
                if (wasImeVisible && !isImeVisible && isTitleFocused) {
                    focusManager.clearFocus()
                }
                wasImeVisible = isImeVisible
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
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
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = chipContainerColor,
                        unfocusedBorderColor = faintBorderColor,
                        focusedLabelColor = chipContainerColor,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        }
                    ),
                    maxLines = 2
                )

                if (isTitleFocused) {
                    FilledIconButton(
                        onClick = {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = chipContainerColor,
                            contentColor = chipContentColor
                        ),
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

            var categoryMenuExpanded by remember { mutableStateOf(false) }
            val arrowRotation by animateFloatAsState(
                targetValue = if (categoryMenuExpanded) 180f else 0f,
                label = "CategoryArrowRotation"
            )

            Box {
                SplitButtonLayout(
                    leadingButton = {
                        SplitButtonDefaults.LeadingButton(
                            onClick = { categoryMenuExpanded = true },
                            colors = splitButtonColors
                        ) {
                            Icon(
                                imageVector = if (hasSelectedCategory) state.category.icon else Icons.Rounded.GridView,
                                contentDescription = null,
                                modifier = Modifier.size(SplitButtonDefaults.LeadingIconSize)
                            )
                            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                            Text(
                                text = if (hasSelectedCategory) state.category.title else "Category"
                            )
                        }
                    },
                    trailingButton = {
                        SplitButtonDefaults.TrailingButton(
                            checked = categoryMenuExpanded,
                            onCheckedChange = { categoryMenuExpanded = it },
                            colors = splitButtonColors
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Select category",
                                modifier = Modifier
                                    .size(SplitButtonDefaults.TrailingIconSize)
                                    .graphicsLayer { rotationZ = arrowRotation }
                            )
                        }
                    }
                )

                DropdownMenu(
                    expanded = categoryMenuExpanded,
                    onDismissRequest = { categoryMenuExpanded = false },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    VaultCategory.entries.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(text = category.title) },
                            leadingIcon = {
                                Icon(
                                    imageVector = category.icon,
                                    contentDescription = null,
                                    tint = category.glowColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            trailingIcon = if (hasSelectedCategory && state.category == category) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = chipContainerColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            } else null,
                            onClick = {
                                hasSelectedCategory = true
                                onCategoryChange(category)
                                categoryMenuExpanded = false
                            }
                        )
                    }
                }
            }
            val hasAttachment = !state.imageUri.isNullOrBlank()
            val attachmentTone = remember(displayedGradientStart, displayedGradientEnd) {
                toneFor(displayedGradientStart, displayedGradientEnd)
            }
            val attachmentBlackBorder = Color.Black.copy(alpha = 0.78f)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, attachmentBlackBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coords ->
                        val pos = coords.positionInRoot()
                        attachmentTargetRootOffset = Offset(
                            x = pos.x + coords.size.width / 2f,
                            y = pos.y + coords.size.height / 2f
                        )
                    }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawBehind {
                            val prevBrush = Brush.horizontalGradient(
                                listOf(Color(previousGradientStart), Color(previousGradientEnd))
                            )
                            val newBrush = Brush.horizontalGradient(
                                listOf(Color(displayedGradientStart), Color(displayedGradientEnd))
                            )
                            val p = splashProgress.value
                            if (p >= 1f) {
                                drawRect(brush = newBrush)
                            } else {
                                drawRect(brush = prevBrush)
                                val center = Offset(size.width * 0.5f, size.height * 0.45f)
                                val maxR = kotlin.math.hypot(size.width, size.height) * 0.75f
                                val baseR = maxR * p
                                val lobeAmp = (1f - p) * 22.dp.toPx()
                                val steps = 36
                                val splashPath = Path().apply {
                                    for (i in 0 until steps) {
                                        val angle = (i / steps.toFloat()) * (2f * Math.PI.toFloat())
                                        val wave = kotlin.math.sin(angle * 7f) * 0.6f + kotlin.math.cos(angle * 5f) * 0.4f
                                        val r = (baseR + lobeAmp * wave).coerceAtLeast(1f)
                                        val x = center.x + kotlin.math.cos(angle) * r
                                        val y = center.y + kotlin.math.sin(angle) * r
                                        if (i == 0) moveTo(x, y) else lineTo(x, y)
                                    }
                                    close()
                                }
                                clipPath(splashPath) {
                                    drawRect(brush = newBrush)
                                }
                            }
                        }
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(attachmentTone.fieldContainer)
                                .border(1.dp, attachmentBlackBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AttachFile,
                                contentDescription = null,
                                tint = attachmentTone.content,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Attachments",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = attachmentTone.content
                            )
                            Text(
                                text = if (state.type == CardType.PROFILE) "Add a profile photo" else "Add an image or PDF",
                                style = MaterialTheme.typography.bodySmall,
                                color = attachmentTone.secondary
                            )
                        }
                        if (!isPdfSelected && (state.type != CardType.PROFILE || !hasAttachment)) {
                            Button(
                                onClick = {
                                    if (!hasAttachment || state.type == CardType.PROFILE) {
                                        showAttachmentOptions = true
                                    } else {
                                        showAddImageDialog = true
                                    }
                                },
                                shape = CircleShape,
                                colors = splitButtonColors,
                                border = BorderStroke(1.dp, attachmentBlackBorder),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "Add")
                            }
                        }
                    }

                    if (!hasAttachment) {
                        Surface(
                            onClick = { showAttachmentOptions = true },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, attachmentBlackBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (state.type == CardType.PROFILE) Icons.Outlined.PhotoCamera else Icons.Outlined.Image,
                                    contentDescription = null,
                                    modifier = Modifier.size(32.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (state.type == CardType.PROFILE) "Tap to add photo" else "Add img/PDFs",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else if (isMixedAttachment) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.size(width = 160.dp, height = 180.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(imageVector = Icons.AutoMirrored.Outlined.InsertDriveFile, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.size(32.dp))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(text = "Invalid State", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onErrorContainer, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                    Text(text = "Mixed PDF & Images", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                }
                            }
                        }
                    } else if (state.type == CardType.PROFILE) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                onClick = { showAttachmentOptions = true },
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                tonalElevation = 2.dp,
                                modifier = Modifier.size(width = 160.dp, height = 200.dp)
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
                        }
                    } else if (selectedImageUris.size == 1) {
                        val singleUriString = selectedImageUris.first()
                        if (isPdfSelected) {
                            PdfAttachmentShowcase(
                                uriString = singleUriString,
                                pdfBitmap = pdfBitmap,
                                pdfPageCount = pdfPageCount,
                                pdfLoading = pdfLoading,
                                pdfError = pdfError,
                                onPreview = { showPdfPreview = true },
                                onReplace = { showReplaceConfirmation = true },
                                onRemove = { onImageChange(null) }
                            )
                        } else {
                            SingleAttachmentShowcase(
                                uriString = singleUriString,
                                isPdf = false,
                                pdfBitmap = null,
                                pdfLoading = false,
                                pdfError = false,
                                onReplace = { showAttachmentOptions = true },
                                onRemove = { onImageChange(null) }
                            )
                        }
                    } else {
                        MultipleAttachmentsShowcase(
                            uriStrings = selectedImageUris,
                            onAddMore = { showAddImageDialog = true },
                            onRemoveSingle = { uriString ->
                                onImageChange(encodeImageUriGroup(selectedImageUris.filterNot { it == uriString }))
                            },
                            onRemoveAll = { onImageChange(null) }
                        )
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Card Style",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium, fontSize = 14.sp),
                    color = if (hasSelectedCategory) chipContainerColor else MaterialTheme.colorScheme.secondary
                )
                CardColorStudioSection(
                    selectedStart = state.gradientStart,
                    selectedEnd = state.gradientEnd,
                    accentColor = chipContainerColor,
                    borderColor = faintBorderColor,
                    mascotMood = mascotMood,
                    isShooting = activeShot != null,
                    reducedMotion = reducedMotion,
                    onMuzzlePositioned = { muzzleRootOffset = it },
                    onSelectGradient = { option -> fireGradient(option) },
                    onOpenAllColors = { showAllColorsSheet = true }
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Fields",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium, fontSize = 14.sp),
                    color = if (hasSelectedCategory) chipContainerColor else MaterialTheme.colorScheme.secondary
                )
                if (state.fields.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, faintBorderColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Text(text = "No Fields Added", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Tap the 'Add Field' button below to add custom fields to this card.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                    }
                } else {
                    state.fields.forEachIndexed { index, field ->
                        AnimatedVisibility(visible = true, enter = fadeIn() + scaleIn(initialScale = 0.95f), exit = fadeOut() + scaleOut(targetScale = 0.95f)) {
                            EditableFieldCard(
                                field = field,
                                fieldIndex = index,
                                onLabelChange = { onFieldLabelChange(field.id, it) },
                                onValueChange = { onFieldValueChange(field.id, it) },
                                onTypeChange = { onFieldTypeChange(field.id, it) },
                                onRemove = { onRemoveField(field.id) },
                                borderColor = faintBorderColor,
                                accentColor = chipContainerColor,
                                accentContentColor = chipContentColor
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(80.dp))
        }
    }

        PaintballProjectileOverlay(
            activeShot = activeShot,
            muzzleRootOffset = muzzleRootOffset,
            targetRootOffset = attachmentTargetRootOffset,
            reducedMotion = reducedMotion,
            onImpact = { option ->
                previousGradientStart = displayedGradientStart
                previousGradientEnd = displayedGradientEnd
                displayedGradientStart = option.start
                displayedGradientEnd = option.end
                splashGeneration += 1L
                mascotMood = MascotMood.EXCITED
            },
            onFinished = { shotId ->
                if (activeShot?.id == shotId) {
                    activeShot = null
                }
            }
        )
    }

    if (showAllColorsSheet) {
        AllColorsBottomSheet(
            selectedStart = state.gradientStart,
            selectedEnd = state.gradientEnd,
            onSelectGradient = { option -> fireGradient(option) },
            onDismiss = { showAllColorsSheet = false }
        )
    }

    if (showReplaceConfirmation) {
        AlertDialog(
            onDismissRequest = { showReplaceConfirmation = false },
            shape = RoundedCornerShape(24.dp),
            icon = { Icon(imageVector = Icons.AutoMirrored.Outlined.InsertDriveFile, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text(text = "Replace PDF Document?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) },
            text = { Text(text = "Are you sure you want to change or replace the currently attached PDF document? It can only be replaced by another PDF document, unless you remove the current attachment first.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                Button(
                    onClick = { showReplaceConfirmation = false; showAttachmentOptions = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = splitButtonColors
                ) { Text("Replace") }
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

    if (showPdfPreview && primaryUriString != null) {
        Dialog(
            onDismissRequest = { showPdfPreview = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            PdfViewerScreen(
                uriString = primaryUriString,
                onBack = { showPdfPreview = false }
            )
        }
    }
}

private data class AttachmentMetadata(
    val displayName: String,
    val subtitle: String
)

@Composable
private fun rememberAttachmentMetadata(uriString: String, isPdf: Boolean): AttachmentMetadata {
    val context = LocalContext.current
    return remember(uriString, isPdf) {
        val uri = runCatching { Uri.parse(uriString) }.getOrNull()
        var name: String? = null
        var sizeBytes = -1L

        if (uri != null) {
            if (uri.scheme == "file") {
                val file = uri.path?.let { java.io.File(it) }
                name = file?.name
                sizeBytes = file?.length() ?: -1L
            } else {
                runCatching {
                    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                            if (nameIdx >= 0) name = cursor.getString(nameIdx)
                            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                            if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) sizeBytes = cursor.getLong(sizeIdx)
                        }
                    }
                }
            }
        }

        val mimeType = uri?.let { runCatching { context.contentResolver.getType(it) }.getOrNull() }
        val extLabel = when {
            isPdf -> "PDF"
            mimeType?.contains("png", ignoreCase = true) == true -> "PNG"
            mimeType?.contains("webp", ignoreCase = true) == true -> "WEBP"
            mimeType?.contains("jpeg", ignoreCase = true) == true || mimeType?.contains("jpg", ignoreCase = true) == true -> "JPEG"
            name?.contains('.') == true -> name!!.substringAfterLast('.').uppercase()
            else -> "IMAGE"
        }
        val sizeLabel = if (sizeBytes > 0L) Formatter.formatShortFileSize(context, sizeBytes) else null
        val subtitle = listOfNotNull(extLabel, sizeLabel).joinToString(" • ")

        AttachmentMetadata(
            displayName = name ?: if (isPdf) "document.pdf" else "image.jpg",
            subtitle = subtitle
        )
    }
}

@Composable
private fun rememberTotalImagesSummary(uriStrings: List<String>): String {
    val context = LocalContext.current
    return remember(uriStrings) {
        var totalBytes = 0L
        uriStrings.forEach { uriString ->
            val uri = runCatching { Uri.parse(uriString) }.getOrNull() ?: return@forEach
            if (uri.scheme == "file") {
                val file = uri.path?.let { java.io.File(it) }
                totalBytes += file?.length() ?: 0L
            } else {
                runCatching {
                    context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                            if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                                totalBytes += cursor.getLong(sizeIdx)
                            }
                        }
                    }
                }
            }
        }
        val countLabel = "${uriStrings.size} images"
        if (totalBytes > 0L) {
            "$countLabel • ${Formatter.formatShortFileSize(context, totalBytes)}"
        } else {
            countLabel
        }
    }
}

@Composable
private fun MultipleAttachmentsShowcase(
    uriStrings: List<String>,
    onAddMore: () -> Unit,
    onRemoveSingle: (String) -> Unit,
    onRemoveAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val summary = rememberTotalImagesSummary(uriStrings)
    var showAllExpanded by remember(uriStrings.size) { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (showAllExpanded) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(uriStrings) { uriString ->
                    MiniImageThumbnail(
                        uriString = uriString,
                        onRemove = { onRemoveSingle(uriString) },
                        modifier = Modifier.size(76.dp)
                    )
                }
            }
        } else {
            val hasOverflow = uriStrings.size > 3
            val visibleUris = if (hasOverflow) uriStrings.take(3) else uriStrings

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                visibleUris.forEach { uriString ->
                    MiniImageThumbnail(
                        uriString = uriString,
                        onRemove = { onRemoveSingle(uriString) },
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                    )
                }

                if (hasOverflow) {
                    Surface(
                        onClick = { showAllExpanded = true },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Image,
                                contentDescription = "View all images",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "+${uriStrings.size - 3}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                } else {
                    repeat(4 - visibleUris.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Image,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Box {
                Surface(
                    onClick = { menuExpanded = true },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Attachment options",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    DropdownMenuItem(
                        text = { Text("Add images") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = null
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onAddMore()
                        }
                    )
                    if (uriStrings.size > 3) {
                        DropdownMenuItem(
                            text = { Text(if (showAllExpanded) "Collapse grid" else "Show all") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.GridView,
                                    contentDescription = null
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                showAllExpanded = !showAllExpanded
                            }
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    DropdownMenuItem(
                        text = { Text("Remove all", color = MaterialTheme.colorScheme.error) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onRemoveAll()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniImageThumbnail(
    uriString: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uri = remember(uriString) { Uri.parse(uriString) }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, Color.Black.copy(alpha = 0.78f), RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
    ) {
        AsyncImage(
            model = uri,
            contentDescription = "Image attachment",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Surface(
            onClick = onRemove,
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.55f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .size(20.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove image",
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

@Composable
private fun PdfAttachmentShowcase(
    uriString: String,
    pdfBitmap: Bitmap?,
    pdfPageCount: Int,
    pdfLoading: Boolean,
    pdfError: Boolean,
    onPreview: () -> Unit,
    onReplace: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val metadata = rememberAttachmentMetadata(uriString = uriString, isPdf = true)
    val pageText = when {
        pdfPageCount == 1 -> "1 page"
        pdfPageCount > 1 -> "$pdfPageCount pages"
        else -> null
    }
    val subtitle = listOfNotNull(metadata.subtitle.takeIf { it.isNotBlank() }, pageText).joinToString(" • ")
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, Color.Black.copy(alpha = 0.78f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 88.dp, height = 118.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .clickable { onPreview() },
                contentAlignment = Alignment.Center
            ) {
                when {
                    pdfLoading -> InformiaLoadingIndicator(
                        size = 24.dp,
                        indicatorColor = MaterialTheme.colorScheme.primary,
                        contentDescription = "Preparing PDF preview"
                    )
                    pdfError -> Icon(
                        imageVector = Icons.AutoMirrored.Outlined.InsertDriveFile,
                        contentDescription = null,
                        tint = Color(0xFFD32F2F),
                        modifier = Modifier.size(28.dp)
                    )
                    pdfBitmap != null -> Image(
                        bitmap = pdfBitmap.asImageBitmap(),
                        contentDescription = "PDF preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFFC62828),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                ) {
                    Text(
                        text = "PDF",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = metadata.displayName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                OutlinedButton(
                    onClick = onPreview,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Preview",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            Box(modifier = Modifier.align(Alignment.Top)) {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "PDF options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    DropdownMenuItem(
                        text = { Text("Replace") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.SwapHoriz,
                                contentDescription = null
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onReplace()
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    DropdownMenuItem(
                        text = { Text("Remove", color = MaterialTheme.colorScheme.error) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onRemove()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SingleAttachmentShowcase(
    uriString: String,
    isPdf: Boolean,
    pdfBitmap: Bitmap?,
    pdfLoading: Boolean,
    pdfError: Boolean,
    onReplace: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uri = remember(uriString) { Uri.parse(uriString) }
    val metadata = rememberAttachmentMetadata(uriString = uriString, isPdf = isPdf)
    var menuExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, Color.Black.copy(alpha = 0.78f), RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .clickable { onReplace() }
    ) {
        if (isPdf) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                when {
                    pdfLoading -> InformiaLoadingIndicator(
                        size = 32.dp,
                        indicatorColor = MaterialTheme.colorScheme.primary,
                        contentDescription = "Preparing PDF preview"
                    )
                    pdfError -> Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.InsertDriveFile,
                            contentDescription = null,
                            tint = Color(0xFFD32F2F),
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("PDF Preview Unavailable", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                    pdfBitmap != null -> Image(
                        bitmap = pdfBitmap.asImageBitmap(),
                        contentDescription = "PDF preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize().padding(8.dp)
                    )
                }
            }
        } else {
            AsyncImage(
                model = uri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(24.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.35f))
            )
            AsyncImage(
                model = uri,
                contentDescription = "Attachment preview",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))
                    )
                )
        )

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.Black.copy(alpha = 0.55f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier.padding(start = 6.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPdf) Icons.AutoMirrored.Outlined.InsertDriveFile else Icons.Outlined.Image,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Column {
                    Text(
                        text = metadata.displayName,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = metadata.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
        ) {
            Surface(
                onClick = { menuExpanded = true },
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.55f),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Attachment options",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                shape = RoundedCornerShape(16.dp),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                DropdownMenuItem(
                    text = { Text("Replace") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.SwapHoriz,
                            contentDescription = null
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onReplace()
                    }
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                DropdownMenuItem(
                    text = { Text("Remove", color = MaterialTheme.colorScheme.error) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onRemove()
                    }
                )
            }
        }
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
