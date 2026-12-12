package com.pratyush.infoapp.ui.vault

import android.app.Activity
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import androidx.activity.result.IntentSenderRequest
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import com.pratyush.infoapp.ui.vault.utils.FileType
import com.pratyush.infoapp.ui.vault.utils.getFileType
import com.pratyush.infoapp.utils.DocumentScanOcrHelper
import com.pratyush.infoapp.utils.encodeImageUriGroup
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TextSnippet
import coil.request.ImageRequest
import com.pratyush.infoapp.data.local.RecentActivity
import com.pratyush.infoapp.data.local.RecentActivityType
import com.pratyush.infoapp.utils.primaryAttachmentUri
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.media.MediaPlayer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.view.MotionEvent
import android.view.ViewGroup
import android.widget.MediaController
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.togetherWith
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.lerp as colorLerp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import kotlin.math.absoluteValue
import kotlin.math.cos
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.InsertDriveFile
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Notes
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Slideshow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import coil.compose.AsyncImage
import com.pratyush.infoapp.data.local.VaultCard
import com.pratyush.infoapp.data.local.CardFieldType
import com.pratyush.infoapp.data.local.CardType
import com.pratyush.infoapp.data.local.VaultField
import com.pratyush.infoapp.ui.theme.InfoAppTheme
import com.pratyush.infoapp.ui.vault.components.VaultCardItem
import com.pratyush.infoapp.ui.vault.components.HeroSection
import com.pratyush.infoapp.ui.vault.preview.PreviewViewerDialog
import com.pratyush.infoapp.ui.vault.editor.AttachmentOption
import com.pratyush.infoapp.ui.components.ActionDialog
import com.pratyush.infoapp.ui.components.ConfirmationDialog
import com.pratyush.infoapp.ui.components.InformiaLoadingIndicator
import com.pratyush.infoapp.ui.vault.utils.CardTone
import com.pratyush.infoapp.ui.vault.utils.gradientOptions
import com.pratyush.infoapp.ui.vault.utils.iconOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private enum class DialogState {
    NONE,
    ACTIONS,
    DELETE_CONFIRMATION
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultScreen(
    uiState: VaultUiState,
    recentActivities: List<RecentActivity> = emptyList(),
    onCreateCard: () -> Unit,
    onEditCard: (VaultCard) -> Unit,
    onDeleteCard: (VaultCard) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSearch: () -> Unit = {},
    onOpenCategory: (VaultCategory) -> Unit = {},
    lastSavedCategory: VaultCategory? = null,
    onConsumeLastSavedCategory: () -> Unit = {},
    onRecordCopiedText: (VaultCard, VaultField) -> Unit = { _, _ -> },
    onRecordPdfOpened: (VaultCard, String, String?) -> Unit = { _, _, _ -> },
    onRecordImageOpened: (VaultCard, String, String?) -> Unit = { _, _, _ -> },
    onRemoveRecentActivity: (Long) -> Unit = {},
    onClearRecentActivities: () -> Unit = {},
    onCreateCardWithAttachments: (uriString: String?, extractedText: String?, suggestedTitle: String) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var viewerCard by remember { mutableStateOf<VaultCard?>(null) }
    var recentPreviewUri by remember { mutableStateOf<String?>(null) }
    var dialogState by remember { mutableStateOf(DialogState.NONE) }
    var selectedCard by remember { mutableStateOf<VaultCard?>(null) }
    var showImportSheet by remember { mutableStateOf(false) }
    var processingMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        DocumentScanOcrHelper.cleanupStaleStagingFiles(context)
    }

    val scannerClient = remember { DocumentScanOcrHelper.createScannerClient() }

    val scannerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) {
            return@rememberLauncherForActivityResult
        }
        val scanResult = GmsDocumentScanningResult.fromActivityResultIntent(result.data)
            ?: return@rememberLauncherForActivityResult

        scope.launch {
            processingMessage = "Processing scanned document..."
            try {
                val pageImageUris = scanResult.pages?.map { it.imageUri }.orEmpty()
                val pdfUri = scanResult.pdf?.uri

                val stagedAttachment: String? = if (pdfUri != null) {
                    DocumentScanOcrHelper.stageUriToCache(context, pdfUri, "pdf")?.toString()
                        ?: pdfUri.toString()
                } else if (pageImageUris.isNotEmpty()) {
                    val stagedPages = pageImageUris.mapNotNull { pageUri ->
                        DocumentScanOcrHelper.stageUriToCache(context, pageUri, "jpg")?.toString()
                            ?: pageUri.toString()
                    }
                    encodeImageUriGroup(stagedPages)
                } else {
                    null
                }

                if (stagedAttachment == null) {
                    snackbarHostState.showSnackbar("No scanned pages were returned.")
                    return@launch
                }

                val ocrResult = when {
                    pageImageUris.isNotEmpty() -> {
                        DocumentScanOcrHelper.extractTextFromImages(context, pageImageUris)
                    }
                    pdfUri != null -> {
                        DocumentScanOcrHelper.extractTextFromPdf(context, pdfUri)
                    }
                    else -> com.pratyush.infoapp.utils.OcrResult(text = null)
                }

                if (ocrResult.hadError && ocrResult.text.isNullOrBlank()) {
                    snackbarHostState.showSnackbar("Document attached; OCR could not extract text.")
                }

                onCreateCardWithAttachments(
                    stagedAttachment,
                    ocrResult.text,
                    "Scanned Document"
                )
            } finally {
                processingMessage = null
            }
        }
    }

    val importGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        scope.launch {
            processingMessage = "Extracting text from images..."
            try {
                val encoded = encodeImageUriGroup(uris.map { it.toString() })
                if (encoded == null) {
                    snackbarHostState.showSnackbar("Could not read selected images.")
                    return@launch
                }
                val ocrResult = DocumentScanOcrHelper.extractTextFromImages(context, uris)
                if (ocrResult.hadError && ocrResult.text.isNullOrBlank()) {
                    snackbarHostState.showSnackbar("Images attached; OCR could not extract text.")
                }
                onCreateCardWithAttachments(
                    encoded,
                    ocrResult.text,
                    if (uris.size == 1) "Imported Image" else "Imported Images"
                )
            } finally {
                processingMessage = null
            }
        }
    }

    val importFilesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        scope.launch {
            processingMessage = "Processing imported file..."
            try {
                val fileType = getFileType(context, uri)
                val ocrResult = when (fileType) {
                    FileType.PDF -> DocumentScanOcrHelper.extractTextFromPdf(context, uri)
                    FileType.IMAGE -> DocumentScanOcrHelper.extractTextFromImages(context, listOf(uri))
                    else -> com.pratyush.infoapp.utils.OcrResult(text = null)
                }
                if (ocrResult.hadError && ocrResult.text.isNullOrBlank()) {
                    snackbarHostState.showSnackbar("File attached; OCR could not extract text.")
                }
                onCreateCardWithAttachments(
                    uri.toString(),
                    ocrResult.text,
                    if (fileType == FileType.PDF) "Imported Document" else "Imported Image"
                )
            } finally {
                processingMessage = null
            }
        }
    }

    fun launchDocumentScanner() {
        val activity = context.findActivity()
        if (activity == null) {
            scope.launch { snackbarHostState.showSnackbar("Unable to launch document scanner.") }
            return
        }
        scannerClient.getStartScanIntent(activity)
            .addOnSuccessListener { intentSender ->
                scannerLauncher.launch(IntentSenderRequest.Builder(intentSender).build())
            }
            .addOnFailureListener {
                scope.launch {
                    snackbarHostState.showSnackbar(
                        "Document scanner is unavailable on this device."
                    )
                }
            }
    }

    val categoryCounts = remember(uiState.cards) {
        uiState.cards.groupingBy { it.toVaultCategory() }.eachCount()
    }

    val homeBackground = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0A0618),
            Color(0xFF160D32),
            Color(0xFF0B0719)
        )
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(homeBackground)
        ) {
            // Subtle ambient purple glow backdrop
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF7C3AED).copy(alpha = 0.24f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.10f),
                        radius = size.width * 0.65f
                    ),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * 0.85f, size.height * 0.10f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF5B21B6).copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.20f, size.height * 0.55f),
                        radius = size.width * 0.70f
                    ),
                    radius = size.width * 0.70f,
                    center = Offset(size.width * 0.20f, size.height * 0.55f)
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item(key = "home_header") {
                    HomeHeaderBar(
                        onOpenSearch = onOpenSearch,
                        onOpenSettings = onOpenSettings,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                    )
                }

                item(key = "home_quick_action") {
                    HomeQuickActionRow(
                        onAddItem = onCreateCard,
                        onScanDoc = ::launchDocumentScanner,
                        onImport = { showImportSheet = true },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }

                item(key = "home_category_carousel") {
                    CategoryCarouselSection(
                        categoryCounts = categoryCounts,
                        lastSavedCategory = lastSavedCategory,
                        onConsumeLastSavedCategory = onConsumeLastSavedCategory,
                        onOpenCategory = onOpenCategory
                    )
                }

                item(key = "recently_viewed_header") {
                    RecentlyViewedSectionHeader(
                        hasItems = recentActivities.isNotEmpty(),
                        onClear = onClearRecentActivities,
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .padding(top = 20.dp)
                    )
                }

                if (recentActivities.isEmpty()) {
                    item(key = "recently_viewed_empty") {
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            RecentlyViewedEmptyCard()
                        }
                    }
                } else {
                    items(
                        items = recentActivities.take(5),
                        key = { "recent_${it.id}" }
                    ) { activity ->
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            RecentActivityRow(
                                activity = activity,
                                onCopyAgain = {
                                    val textToCopy = activity.copiedText.orEmpty()
                                    if (textToCopy.isNotBlank()) {
                                        clipboard.setText(AnnotatedString(textToCopy))
                                        val sourceCard = uiState.cards.firstOrNull { it.id == activity.sourceCardId }
                                        if (sourceCard != null) {
                                            val matchedField = sourceCard.fields.firstOrNull {
                                                "copy:${sourceCard.id}:${it.id}" == activity.resourceKey
                                            } ?: VaultField(
                                                label = activity.fieldLabel.orEmpty(),
                                                value = textToCopy
                                            )
                                            onRecordCopiedText(sourceCard, matchedField)
                                        }
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Copied to clipboard")
                                        }
                                    }
                                },
                                onOpenAttachment = {
                                    val attachmentUri = activity.attachmentUri
                                    if (attachmentUri.isNullOrBlank() || !isAttachmentAccessible(context, attachmentUri)) {
                                        onRemoveRecentActivity(activity.id)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Attachment is no longer available")
                                        }
                                    } else {
                                        recentPreviewUri = attachmentUri
                                        val sourceCard = uiState.cards.firstOrNull { it.id == activity.sourceCardId }
                                        if (sourceCard != null) {
                                            if (activity.activityType == RecentActivityType.PDF_OPENED) {
                                                onRecordPdfOpened(sourceCard, attachmentUri, activity.attachmentName)
                                            } else if (activity.activityType == RecentActivityType.IMAGE_OPENED) {
                                                onRecordImageOpened(sourceCard, attachmentUri, activity.attachmentName)
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }

            if (processingMessage != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.58f))
                        .clickable(enabled = false, onClick = {}),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xFF1A1038),
                        border = BorderStroke(1.dp, Color(0xFFA78BFA).copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 28.dp, vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            InformiaLoadingIndicator(
                                contained = true,
                                size = 56.dp,
                                statusText = processingMessage.orEmpty()
                            )
                        }
                    }
                }
            }
        }
    }

    if (showImportSheet) {
        ImportSourceSheet(
            onDismiss = { showImportSheet = false },
            onSelectGallery = {
                showImportSheet = false
                importGalleryLauncher.launch("image/*")
            },
            onSelectFiles = {
                showImportSheet = false
                importFilesLauncher.launch(arrayOf("image/*", "application/pdf"))
            }
        )
    }

    if (viewerCard != null) {
        val imageUri = viewerCard?.imageUri

        if (!imageUri.isNullOrEmpty()) {
            PreviewViewerDialog(
                uriString = imageUri,
                onDismiss = { viewerCard = null }
            )
        } else {
            viewerCard = null
        }
    }

    if (!recentPreviewUri.isNullOrEmpty()) {
        PreviewViewerDialog(
            uriString = recentPreviewUri!!,
            onDismiss = { recentPreviewUri = null }
        )
    }

    when (dialogState) {
        DialogState.ACTIONS -> {
            selectedCard?.let { card ->
                ActionDialog(
                    onDismiss = {
                        dialogState = DialogState.NONE
                        selectedCard = null
                    },
                    onEdit = {
                        dialogState = DialogState.NONE
                        selectedCard = null
                        onEditCard(card)
                    },
                    onDelete = {
                        dialogState = DialogState.DELETE_CONFIRMATION
                    }
                )
            }
        }
        DialogState.DELETE_CONFIRMATION -> {
            selectedCard?.let { card ->
                ConfirmationDialog(
                    message = "Are you sure you want to delete this card?",
                    onDismiss = {
                        dialogState = DialogState.NONE
                        selectedCard = null
                    },
                    onConfirm = {
                        onDeleteCard(card)
                        dialogState = DialogState.NONE
                        selectedCard = null
                    }
                )
            }
        }
        DialogState.NONE -> {}
    }
}

@Composable
private fun HomeHeaderBar(
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, Color(0xFFA78BFA).copy(alpha = 0.45f)),
                modifier = Modifier.size(38.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF7C3AED), Color(0xFF4C1D95))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Layers,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(
                text = "Informia",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = onOpenSearch,
                shape = CircleShape,
                color = Color(0xFF23164B).copy(alpha = 0.65f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search vault",
                        tint = Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Surface(
                onClick = onOpenSettings,
                shape = CircleShape,
                color = Color(0xFF23164B).copy(alpha = 0.65f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "Open settings",
                        tint = Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeQuickActionRow(
    onAddItem: () -> Unit,
    onScanDoc: () -> Unit,
    onImport: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        QuickActionCard(
            label = "Add Item",
            icon = Icons.Rounded.Add,
            onClick = onAddItem,
            modifier = Modifier.weight(1f)
        )
        QuickActionCard(
            label = "Scan Doc",
            icon = Icons.Rounded.DocumentScanner,
            onClick = onScanDoc,
            modifier = Modifier.weight(1f)
        )
        QuickActionCard(
            label = "Import",
            icon = Icons.Rounded.FileUpload,
            onClick = onImport,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun QuickActionCard(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "quickActionScale"
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF261754).copy(alpha = 0.72f),
        border = BorderStroke(1.dp, Color(0xFFA78BFA).copy(alpha = 0.34f)),
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ImportSourceSheet(
    onDismiss: () -> Unit,
    onSelectGallery: () -> Unit,
    onSelectFiles: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = Color(0xFF160E30),
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Import to New Card",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Choose existing photos or a PDF document",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFB8A9E6)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                onClick = onSelectGallery,
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF25174E).copy(alpha = 0.85f),
                border = BorderStroke(1.dp, Color(0xFFA78BFA).copy(alpha = 0.30f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoLibrary,
                        contentDescription = null,
                        tint = Color(0xFFA78BFA),
                        modifier = Modifier.size(26.dp)
                    )
                    Column {
                        Text(
                            text = "Photos & Gallery",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        Text(
                            text = "Select one or more images with OCR",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFB8A9E6)
                        )
                    }
                }
            }
            Surface(
                onClick = onSelectFiles,
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF25174E).copy(alpha = 0.85f),
                border = BorderStroke(1.dp, Color(0xFFA78BFA).copy(alpha = 0.30f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FolderOpen,
                        contentDescription = null,
                        tint = Color(0xFFA78BFA),
                        modifier = Modifier.size(26.dp)
                    )
                    Column {
                        Text(
                            text = "Files & PDFs",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        Text(
                            text = "Pick an image or PDF document",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFB8A9E6)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun CategoryCarouselSection(
    categoryCounts: Map<VaultCategory, Int>,
    lastSavedCategory: VaultCategory?,
    onConsumeLastSavedCategory: () -> Unit,
    onOpenCategory: (VaultCategory) -> Unit
) {
    val categories = VaultCategory.entries
    val count = categories.size
    val virtualCount = count * 1000
    val initialIndex = remember {
        val mid = (virtualCount / 2) - ((virtualCount / 2) % count)
        mid + categories.indexOf(VaultCategory.DOCUMENTS).coerceAtLeast(0)
    }
    val pagerState = rememberPagerState(
        initialPage = initialIndex,
        pageCount = { virtualCount }
    )
    val scope = rememberCoroutineScope()
    val springSpec = remember {
        spring<Float>(
            dampingRatio = 0.84f,
            stiffness = Spring.StiffnessLow
        )
    }

    LaunchedEffect(lastSavedCategory) {
        val targetCategory = lastSavedCategory ?: return@LaunchedEffect
        val targetIndex = categories.indexOf(targetCategory)
        if (targetIndex != -1) {
            val currentIndex = ((pagerState.currentPage % count) + count) % count
            val delta = circularShortestDelta(currentIndex, targetIndex, count)
            if (delta != 0) {
                pagerState.animateScrollToPage(
                    page = pagerState.currentPage + delta,
                    animationSpec = springSpec
                )
            }
        }
        onConsumeLastSavedCategory()
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(516.dp)
        ) {
            // Smooth, non-snapping trapezoidal water reflection directly below the centre card
            CenterWaterReflection(
                categories = categories,
                pagerState = pagerState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(112.dp)
            )

            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 76.dp),
                pageSpacing = (-48).dp,
                beyondViewportPageCount = 3,
                flingBehavior = PagerDefaults.flingBehavior(
                    state = pagerState,
                    snapAnimationSpec = springSpec
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(516.dp)
                    .graphicsLayer { clip = false }
            ) { page ->
                val category = categories[((page % count) + count) % count]
                val itemCount = categoryCounts[category] ?: 0

                CategoryCarouselCard(
                    category = category,
                    itemCount = itemCount,
                    pagerState = pagerState,
                    page = page,
                    onClick = {
                        if (page == pagerState.currentPage) {
                            onOpenCategory(category)
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(
                                    page = page,
                                    animationSpec = springSpec
                                )
                            }
                        }
                    }
                )
            }

            // Previous / Circular Orbital Arc Indicator / Next controls — layered over the water reflection
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(
                                page = pagerState.currentPage - 1,
                                animationSpec = springSpec
                            )
                        }
                    },
                    shape = CircleShape,
                    color = Color(0xFF1A1038).copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                    modifier = Modifier
                        .size(36.dp)
                        .graphicsLayer { translationY = 7.dp.toPx() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Previous category",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                CircularOrbitalIndicator(
                    categories = categories,
                    pagerState = pagerState
                )

                Surface(
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(
                                page = pagerState.currentPage + 1,
                                animationSpec = springSpec
                            )
                        }
                    },
                    shape = CircleShape,
                    color = Color(0xFF1A1038).copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                    modifier = Modifier
                        .size(36.dp)
                        .graphicsLayer { translationY = 7.dp.toPx() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Next category",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Icon(
            imageVector = Icons.Outlined.KeyboardArrowDown,
            contentDescription = "Scroll down for saved items",
            tint = Color(0xFFA78BFA).copy(alpha = 0.70f),
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun CenterWaterReflection(
    categories: List<VaultCategory>,
    pagerState: PagerState,
    modifier: Modifier = Modifier
) {
    val count = categories.size
    Canvas(modifier = modifier) {
        val continuous = pagerState.currentPage + pagerState.currentPageOffsetFraction
        val baseIndex = kotlin.math.floor(continuous).toInt()
        val frac = (continuous - baseIndex).coerceIn(0f, 1f)

        val catA = categories[((baseIndex % count) + count) % count]
        val catB = categories[(((baseIndex + 1) % count) + count) % count]

        val glowColor = colorLerp(catA.glowColor, catB.glowColor, frac)
        val startColor = colorLerp(catA.gradientStart, catB.gradientStart, frac)
        val endColor = colorLerp(catA.gradientEnd, catB.gradientEnd, frac)

        val topHalfWidth = ((size.width - 152.dp.toPx()) / 2f).coerceAtLeast(size.width * 0.28f)
        val flarePx = 42.dp.toPx()
        val bottomHalfWidth = (topHalfWidth + flarePx).coerceAtMost(size.width * 0.48f)
        val cx = size.width / 2f
        val topLeft = cx - topHalfWidth
        val topRight = cx + topHalfWidth
        val bottomLeft = cx - bottomHalfWidth
        val bottomRight = cx + bottomHalfWidth
        val cornerRadius = 30.dp.toPx()

        val reflectionPath = Path().apply {
            moveTo(topLeft, cornerRadius)
            quadraticTo(topLeft, 0f, topLeft + cornerRadius, 0f)
            lineTo(topRight - cornerRadius, 0f)
            quadraticTo(topRight, 0f, topRight, cornerRadius)
            lineTo(bottomRight, size.height)
            lineTo(bottomLeft, size.height)
            close()
        }

        drawPath(
            path = reflectionPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    glowColor.copy(alpha = 0.36f),
                    startColor.copy(alpha = 0.22f),
                    endColor.copy(alpha = 0.10f),
                    Color.Transparent
                )
            )
        )

        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = 0.32f),
                    Color.Transparent
                )
            ),
            start = Offset(topLeft + 14.dp.toPx(), 1.dp.toPx()),
            end = Offset(topRight - 14.dp.toPx(), 1.dp.toPx()),
            strokeWidth = 1.5.dp.toPx()
        )
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = 0.12f),
                    Color.Transparent
                )
            ),
            start = Offset(topLeft + 6.dp.toPx(), size.height * 0.26f),
            end = Offset(topRight - 6.dp.toPx(), size.height * 0.26f),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    glowColor.copy(alpha = 0.16f),
                    Color.Transparent
                )
            ),
            start = Offset(bottomLeft + 24.dp.toPx(), size.height * 0.50f),
            end = Offset(bottomRight - 24.dp.toPx(), size.height * 0.50f),
            strokeWidth = 1.dp.toPx()
        )
    }
}

@Composable
private fun RecentlyViewedSectionHeader(
    hasItems: Boolean,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.History,
                contentDescription = null,
                tint = Color(0xFFC4B5FD),
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "Recently Viewed",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        if (hasItems) {
            TextButton(onClick = onClear) {
                Text(
                    text = "Clear",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFB8A9E6)
                )
            }
        }
    }
}

@Composable
private fun RecentlyViewedEmptyCard(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF1A1038).copy(alpha = 0.68f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.History,
                contentDescription = null,
                tint = Color(0xFFA78BFA).copy(alpha = 0.72f),
                modifier = Modifier.size(26.dp)
            )
            Text(
                text = "Nothing here yet",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Text(
                text = "Copied text and opened documents will appear here.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFB8A9E6),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun RecentActivityRow(
    activity: RecentActivity,
    onCopyAgain: () -> Unit,
    onOpenAttachment: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCopiedText = activity.activityType == RecentActivityType.COPIED_TEXT
    val subtext = if (isCopiedText) {
        buildString {
            append(activity.sourceCardTitle)
            append(" · ")
            append(activity.sourceCategory)
            if (!activity.fieldLabel.isNullOrBlank()) {
                append(" · ")
                append(activity.fieldLabel)
            }
        }
    } else {
        activity.sourceCategory
    }

    Surface(
        onClick = if (isCopiedText) onCopyAgain else onOpenAttachment,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF1D123D).copy(alpha = 0.74f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (activity.activityType) {
                RecentActivityType.COPIED_TEXT -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF6D28D9).copy(alpha = 0.28f),
                        border = BorderStroke(1.dp, Color(0xFFA78BFA).copy(alpha = 0.35f)),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.TextSnippet,
                                contentDescription = "Copied text",
                                tint = Color(0xFFDDD6FE),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                RecentActivityType.PDF_OPENED -> {
                    RecentPdfThumbnail(
                        uriString = activity.attachmentUri,
                        modifier = Modifier.size(width = 44.dp, height = 52.dp)
                    )
                }

                RecentActivityType.IMAGE_OPENED -> {
                    RecentImageThumbnail(
                        uriString = activity.attachmentUri,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                val primaryTitle = when (activity.activityType) {
                    RecentActivityType.COPIED_TEXT -> activity.copiedText.orEmpty()
                    RecentActivityType.PDF_OPENED,
                    RecentActivityType.IMAGE_OPENED -> activity.sourceCardTitle
                }
                Text(
                    text = primaryTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = if (isCopiedText) 2 else 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = subtext,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFB8A9E6),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (activity.activityType == RecentActivityType.PDF_OPENED) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFEF4444).copy(alpha = 0.22f)
                        ) {
                            Text(
                                text = "PDF",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFCA5A5),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            if (isCopiedText) {
                IconButton(
                    onClick = onCopyAgain,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = "Copy text again",
                        tint = Color(0xFFC4B5FD),
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = "Open attachment",
                    tint = Color(0xFFC4B5FD),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun RecentPdfThumbnail(
    uriString: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val primary = remember(uriString) { primaryAttachmentUri(uriString) }
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = primary) {
        value = if (primary.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    val uri = Uri.parse(primary)
                    val pfd = if (uri.scheme == "file") {
                        ParcelFileDescriptor.open(File(uri.path.orEmpty()), ParcelFileDescriptor.MODE_READ_ONLY)
                    } else {
                        context.contentResolver.openFileDescriptor(uri, "r")
                    }
                    pfd?.use { descriptor ->
                        PdfRenderer(descriptor).use { renderer ->
                            if (renderer.pageCount > 0) {
                                renderer.openPage(0).use { page ->
                                    val bmp = Bitmap.createBitmap(132, 160, Bitmap.Config.ARGB_8888)
                                    bmp.eraseColor(android.graphics.Color.WHITE)
                                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                    bmp
                                }
                            } else {
                                null
                            }
                        }
                    }
                }.getOrNull()
            }
        }
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFFEF4444).copy(alpha = 0.20f),
        border = BorderStroke(1.dp, Color(0xFFFCA5A5).copy(alpha = 0.35f))
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!.asImageBitmap(),
                contentDescription = "PDF preview",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.PictureAsPdf,
                    contentDescription = "PDF document",
                    tint = Color(0xFFFCA5A5),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun RecentImageThumbnail(
    uriString: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val primary = remember(uriString) { primaryAttachmentUri(uriString) }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF2563EB).copy(alpha = 0.22f),
        border = BorderStroke(1.dp, Color(0xFF93C5FD).copy(alpha = 0.32f))
    ) {
        if (primary.isNullOrBlank()) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Image,
                    contentDescription = "Image",
                    tint = Color(0xFFBFDBFE),
                    modifier = Modifier.size(22.dp)
                )
            }
        } else {
            AsyncImage(
                model = remember(primary) {
                    ImageRequest.Builder(context)
                        .data(Uri.parse(primary))
                        .size(128)
                        .crossfade(true)
                        .build()
                },
                contentDescription = "Image thumbnail",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}

private fun isAttachmentAccessible(context: Context, uriString: String): Boolean {
    val primary = primaryAttachmentUri(uriString) ?: return false
    return runCatching {
        val uri = Uri.parse(primary)
        if (uri.scheme == "file") {
            File(uri.path.orEmpty()).exists()
        } else {
            context.contentResolver.openFileDescriptor(uri, "r")?.use { true } ?: false
        }
    }.getOrDefault(false)
}

@Composable
private fun CircularOrbitalIndicator(
    categories: List<VaultCategory>,
    pagerState: PagerState,
    modifier: Modifier = Modifier
) {
    val count = categories.size
    Canvas(
        modifier = modifier
            .width(148.dp)
            .height(34.dp)
    ) {
        val centerX = size.width / 2f
        val crestY = 11.dp.toPx()
        val stepPx = 26.dp.toPx()
        val dropFactor = 2.6.dp.toPx()

        // Subtle curved orbital track fading toward both ends
        val trackPath = Path().apply {
            moveTo(centerX - 2.3f * stepPx, crestY + (2.3f * 2.3f) * dropFactor)
            quadraticTo(
                centerX,
                crestY - (2.3f * 2.3f) * dropFactor * 0.45f,
                centerX + 2.3f * stepPx,
                crestY + (2.3f * 2.3f) * dropFactor
            )
        }
        drawPath(
            path = trackPath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = 0.24f),
                    Color.White.copy(alpha = 0.24f),
                    Color.Transparent
                )
            ),
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
        )

        // Continuous orbital position (never jumps on wrap-around)
        val continuousPage = pagerState.currentPage + pagerState.currentPageOffsetFraction
        categories.forEachIndexed { index, category ->
            var relPos = (index - continuousPage) % count
            if (relPos > count / 2f) relPos -= count
            if (relPos < -count / 2f) relPos += count

            val absPos = relPos.absoluteValue
            if (absPos <= 2.4f) {
                val x = centerX + relPos * stepPx
                val y = crestY + (relPos * relPos) * dropFactor
                val edgeFade = if (absPos <= 1.6f) {
                    1f
                } else {
                    lerp(1f, 0f, ((absPos - 1.6f) / 0.8f).coerceIn(0f, 1f))
                }

                val centerWeight = (1f - absPos.coerceIn(0f, 1f))
                val dotRadius = lerp(2.8.dp.toPx(), 5.6.dp.toPx(), centerWeight)

                if (centerWeight > 0.05f) {
                    drawCircle(
                        color = category.glowColor.copy(alpha = 0.42f * centerWeight),
                        radius = dotRadius * 2.1f,
                        center = Offset(x, y)
                    )
                }
                drawCircle(
                    color = category.glowColor.copy(alpha = lerp(0.55f, 1f, centerWeight) * edgeFade),
                    radius = dotRadius,
                    center = Offset(x, y)
                )
                if (centerWeight > 0.25f) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.92f * centerWeight),
                        radius = dotRadius * 0.48f,
                        center = Offset(x, y)
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryCarouselCard(
    category: VaultCategory,
    itemCount: Int,
    pagerState: PagerState,
    page: Int,
    onClick: () -> Unit
) {
    val isCentered = pagerState.currentPage == page

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(516.dp)
            .zIndex(10f - ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue)
            .graphicsLayer {
                // Read continuous pager offset in graphics phase to avoid recomposition during swipe
                val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                val absOffset = pageOffset.absoluteValue
                val t1 = absOffset.coerceIn(0f, 1f)
                val t2 = (absOffset - 1f).coerceIn(0f, 1f)

                // True circular wheel arc: smooth cosine drop from the center crest
                val angleRad = (pageOffset * 0.34f).coerceIn(-1.1f, 1.1f)
                val arcRadiusPx = 360.dp.toPx()
                translationY = (1f - cos(angleRad)) * arcRadiusPx

                // Centre card is tallest (1.0x); side cards scale gracefully along the curve
                scaleX = if (absOffset <= 1f) lerp(1.0f, 0.84f, t1) else lerp(0.84f, 0.74f, t2)
                scaleY = if (absOffset <= 1f) lerp(1.0f, 0.78f, t1) else lerp(0.78f, 0.68f, t2)

                // Fan side cards gracefully outwards from the top around a lower wheel pivot
                transformOrigin = TransformOrigin(0.5f, 0.82f)
                rotationZ = (-pageOffset * 7.2f).coerceIn(-15f, 15f)

                // Subtle opposing Y-axis rotations; centre card faces user directly (0°)
                val sign = if (pageOffset >= 0f) -1f else 1f
                rotationY = if (absOffset <= 1f) {
                    lerp(0f, sign * 9f, t1)
                } else {
                    lerp(sign * 9f, sign * 15f, t2)
                }
                cameraDistance = 13f * density

                alpha = if (absOffset <= 1f) lerp(1.0f, 0.88f, t1) else lerp(0.88f, 0.74f, t2)
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(34.dp),
            color = Color.Transparent,
            border = BorderStroke(
                width = if (isCentered) 1.8.dp else 1.1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (isCentered) 0.75f else 0.35f),
                        category.glowColor.copy(alpha = if (isCentered) 0.90f else 0.42f)
                    )
                )
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(404.dp)
                .shadow(
                    elevation = if (isCentered) 24.dp else 8.dp,
                    shape = RoundedCornerShape(34.dp),
                    spotColor = category.glowColor,
                    ambientColor = category.glowColor
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                category.gradientStart,
                                category.gradientEnd
                            )
                        )
                    )
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.22f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.28f)
                            )
                        )
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val wave1 = Path().apply {
                        moveTo(0f, h * 0.78f)
                        cubicTo(w * 0.35f, h * 0.66f, w * 0.65f, h * 0.90f, w, h * 0.74f)
                    }
                    drawPath(
                        path = wave1,
                        color = Color.White.copy(alpha = if (isCentered) 0.28f else 0.14f),
                        style = Stroke(width = 2.5f, cap = StrokeCap.Round)
                    )
                    val wave2 = Path().apply {
                        moveTo(0f, h * 0.85f)
                        cubicTo(w * 0.40f, h * 0.96f, w * 0.70f, h * 0.72f, w, h * 0.84f)
                    }
                    drawPath(
                        path = wave2,
                        color = category.glowColor.copy(alpha = if (isCentered) 0.45f else 0.20f),
                        style = Stroke(width = 2f, cap = StrokeCap.Round)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = Color.White.copy(alpha = 0.18f),
                        border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.42f)),
                        modifier = Modifier.size(112.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = category.icon,
                                contentDescription = category.title,
                                tint = Color.White,
                                modifier = Modifier.size(60.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(26.dp))

                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    AnimatedContent(
                        targetState = itemCount,
                        transitionSpec = {
                            (fadeIn(animationSpec = tween(240)) +
                                slideInVertically(animationSpec = tween(240)) { it / 3 } +
                                scaleIn(initialScale = 0.92f, animationSpec = tween(240)))
                                .togetherWith(
                                    fadeOut(animationSpec = tween(180)) +
                                        slideOutVertically(animationSpec = tween(180)) { -it / 3 }
                                )
                        },
                        label = "categoryItemCountAnim"
                    ) { animatedCount ->
                        Text(
                            text = if (animatedCount == 1) "1 item" else "$animatedCount items",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.86f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Tight bottom-edge glow for side cards only (centre reflection is rendered smoothly by CenterWaterReflection)
        Canvas(
            modifier = Modifier
                .fillMaxWidth(0.76f)
                .height(20.dp)
                .graphicsLayer {
                    val absOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                    val sideWeight = ((absOffset - 0.35f) / 0.45f).coerceIn(0f, 1f)
                    alpha = sideWeight * lerp(0.85f, 0.35f, (absOffset - 1f).coerceIn(0f, 1f))
                }
        ) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        category.glowColor.copy(alpha = 0.32f),
                        Color.Transparent
                    )
                )
            )
        }
    }
}

@Composable
private fun HeroSection(cardCount: Int) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.42f),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Your identity, organized beautifully",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Store personal details, addresses, vehicles, documents, and custom records as editable smart cards.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AssistChip(
                    onClick = {},
                    label = { Text("$cardCount cards") }
                )
                AssistChip(
                    onClick = {},
                    label = { Text("Tap to Copy") }
                )
            }
        }
    }
}

@Composable
private fun CompactHeaderSection(cardCount: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "Current Cards",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = if (cardCount == 1) "1 Card" else "$cardCount Cards",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
        ) {
            Text(
                text = "Tap to Copy",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun EmptyVaultSection(onCreateCard: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.42f),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No cards yet",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Create your first smart card to securely store important information.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onCreateCard,
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Create Card")
            }
        }
    }
}

@Composable
private fun VaultCardItem(
    card: VaultCard,
    onEditCard: () -> Unit,
    onFieldCopied: () -> Unit,
    onOpenPreview: () -> Unit
) {
    val context = LocalContext.current
    val tone = remember(card.gradientStart, card.gradientEnd) {
        toneFor(card.gradientStart, card.gradientEnd)
    }
    var expanded by rememberSaveable(card.id) { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 240),
        label = "cardExpandArrow"
    )

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = { expanded = !expanded }),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 10.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(card.gradientStart), Color(card.gradientEnd))
                    )
                )
                .padding(18.dp)
                .animateContentSize()
        ) {
            if (card.type == CardType.PROFILE) {
                ProfileCardHeader(
                    card = card,
                    expanded = expanded,
                    onEditCard = onEditCard,
                    tone = tone
                )
            } else {
                StandardCardHeader(
                    card = card,
                    expanded = expanded,
                    rotation = rotation,
                    onEditCard = onEditCard,
                    tone = tone
                )
                CardMedia(
                    card = card,
                    expanded = expanded,
                    editablePreview = false,
                    onOpenPreview = onOpenPreview,
                    onShare = if (canShare(card)) {
                        { shareCard(context, card) }
                    } else {
                        null
                    },
                    tone = tone
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut() + slideOutVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    card.fields.forEach { field ->
                        FieldRow(
                            field = field,
                            onFieldCopied = onFieldCopied,
                            tone = tone
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StandardCardHeader(
    card: VaultCard,
    expanded: Boolean,
    rotation: Float,
    onEditCard: () -> Unit,
    tone: CardTone
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        CardIconBubble(icon = iconFor(card.iconKey), size = 48.dp)
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = card.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = tone.content
            )
            Text(
                text = card.type.name.lowercase().replaceFirstChar { it.titlecase() },
                style = MaterialTheme.typography.bodySmall,
                color = tone.secondary
            )
        }
        IconButton(onClick = onEditCard) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = "Edit card",
                tint = tone.content
            )
        }
        Icon(
            imageVector = if (expanded) Icons.Outlined.Remove else Icons.Outlined.Add,
            contentDescription = "Expand or collapse card",
            modifier = Modifier
                .padding(top = 8.dp)
                .rotate(rotation),
            tint = tone.content.copy(alpha = 0.9f)
        )
    }
}

@Composable
private fun ProfileCardHeader(
    card: VaultCard,
    expanded: Boolean,
    onEditCard: () -> Unit,
    tone: CardTone
) {
    val avatarSize by animateDpAsState(
        targetValue = if (expanded) 112.dp else 58.dp,
        animationSpec = tween(260),
        label = "profileAvatarSize"
    )
    val name = card.fields.firstOrNull()?.value?.ifBlank { null }
        ?: card.fields.firstOrNull()?.label
        ?: card.title

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(onClick = onEditCard) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Edit card",
                    tint = tone.content
                )
            }
        }

        if (expanded) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ProfileAvatar(
                    imageUri = card.imageUri,
                    size = avatarSize
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    color = tone.content
                )
                Text(
                    text = card.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = tone.secondary
                )
                Spacer(modifier = Modifier.height(18.dp))
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProfileAvatar(
                    imageUri = card.imageUri,
                    size = avatarSize
                )
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                    color = tone.content
                )
            }
        }
    }
}

@Composable
private fun ProfileAvatar(
    imageUri: String?,
    size: androidx.compose.ui.unit.Dp
) {
    val uri = imageUri?.toUri()
    if (uri != null) {
        AsyncImage(
            model = uri,
            contentDescription = "Profile image",
            modifier = Modifier
                .size(size)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = null,
                modifier = Modifier.size(size * 0.46f),
                tint = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun CardIconBubble(
    icon: ImageVector,
    size: androidx.compose.ui.unit.Dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFFB0B0B0).copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = Color.Black.copy(alpha = 0.82f)
        )
    }
}

@Composable
private fun CardMedia(
    card: VaultCard,
    expanded: Boolean,
    editablePreview: Boolean,
    onOpenPreview: (() -> Unit)? = null,
    onShare: (() -> Unit)? = null,
    tone: CardTone
) {
    val context = LocalContext.current
    val uri = card.imageUri?.toUri()
    val fileType = remember(uri) { uri?.let { getFileType(context, it) } ?: FileType.UNKNOWN }

    when {
        card.type == CardType.PROFILE && editablePreview -> {
            Spacer(modifier = Modifier.height(10.dp))
            TinyProfilePreviewCard(card = card)
            Spacer(modifier = Modifier.height(6.dp))
        }

        card.type == CardType.PROFILE -> Unit
        uri != null -> {
            Spacer(modifier = Modifier.height(if (editablePreview) 10.dp else 16.dp))
            if (!expanded && !editablePreview) {
                CollapsedPreviewButton(
                    icon = previewIconFor(fileType),
                    label = fileType.chipLabel,
                    tone = tone,
                    onShare = onShare,
                    onClick = onOpenPreview
                )
            } else {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = onOpenPreview != null) {
                            onOpenPreview?.invoke()
                        },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Black.copy(alpha = 0.18f)
                    )
                ) {
                    when (fileType) {
                        FileType.IMAGE -> {
                            Box {
                                AsyncImage(
                                    model = uri,
                                    contentDescription = "${card.title} preview",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(
                                            if (editablePreview) {
                                                78.dp
                                            } else if (expanded) {
                                                220.dp
                                            } else {
                                                132.dp
                                            }
                                        ),
                                    contentScale = if (editablePreview) {
                                        ContentScale.Crop
                                    } else {
                                        ContentScale.Fit
                                    }
                                )
                                if (!editablePreview) {
                                    Text(
                                        text = "Preview",
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(8.dp)
                                            .background(
                                                tone.mediaLabelBackground,
                                                RoundedCornerShape(10.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                        color = tone.content,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                                if (!editablePreview && onShare != null) {
                                    IconButton(
                                        onClick = onShare,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(10.dp)
                                            .background(
                                                tone.mediaLabelBackground,
                                                RoundedCornerShape(14.dp)
                                            )
                                            .border(
                                                1.dp,
                                                tone.content.copy(alpha = 0.22f),
                                                RoundedCornerShape(14.dp)
                                            )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Share,
                                            contentDescription = "Share preview",
                                            tint = tone.content
                                        )
                                    }
                                }
                            }
                        }

                        FileType.PDF -> {
                            FileIconRow(
                                icon = Icons.AutoMirrored.Outlined.InsertDriveFile,
                                label = if (editablePreview) "Selected PDF" else "PDF attached",
                                subtitle = if (editablePreview) "" else "Tap to view",
                                onShare = if (editablePreview) null else onShare,
                                tone = tone
                            )
                        }

                        FileType.VIDEO -> {
                            FileIconRow(
                                icon = Icons.Outlined.Slideshow,
                                label = if (editablePreview) "Selected Video" else "Video attached",
                                subtitle = if (editablePreview) "" else "Tap to play",
                                onShare = if (editablePreview) null else onShare,
                                tone = tone
                            )
                        }

                        FileType.AUDIO -> {
                            FileIconRow(
                                icon = Icons.Outlined.Description,
                                label = if (editablePreview) "Selected Audio" else "Audio attached",
                                subtitle = if (editablePreview) "" else "Tap to play",
                                onShare = if (editablePreview) null else onShare,
                                tone = tone
                            )
                        }

                        FileType.TEXT -> {
                            FileIconRow(
                                icon = Icons.Outlined.Notes,
                                label = if (editablePreview) "Selected Text" else "Text file attached",
                                subtitle = if (editablePreview) "" else "Tap to read",
                                onShare = if (editablePreview) null else onShare,
                                tone = tone
                            )
                        }

                        FileType.UNKNOWN -> {
                            FileIconRow(
                                icon = Icons.AutoMirrored.Outlined.InsertDriveFile,
                                label = if (editablePreview) "Selected File" else "File attached",
                                subtitle = if (editablePreview) "" else "Tap to open",
                                onShare = if (editablePreview) null else onShare,
                                tone = tone
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(if (editablePreview) 6.dp else 14.dp))
        }
    }
}

@Composable
private fun CollapsedPreviewButton(
    icon: ImageVector,
    label: String,
    tone: CardTone,
    onShare: (() -> Unit)?,
    onClick: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(tone.mediaLabelBackground, RoundedCornerShape(14.dp))
            .clickable(enabled = onClick != null) {
                onClick?.invoke()
            }
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = tone.content.copy(alpha = 0.9f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            color = tone.content,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (onShare != null) {
            IconButton(
                onClick = onShare,
                modifier = Modifier
                    .background(
                        tone.mediaLabelBackground,
                        RoundedCornerShape(14.dp)
                    )
                    .border(
                        1.dp,
                        tone.content.copy(alpha = 0.22f),
                        RoundedCornerShape(14.dp)
                    )
            ) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = "Share preview",
                    tint = tone.content
                )
            }
        }
    }
}

private fun previewIconFor(fileType: FileType): ImageVector {
    return when (fileType) {
        FileType.IMAGE -> Icons.Outlined.Image
        FileType.VIDEO -> Icons.Outlined.Slideshow
        FileType.AUDIO -> Icons.Outlined.Description
        FileType.PDF,
        FileType.UNKNOWN -> Icons.AutoMirrored.Outlined.InsertDriveFile
        FileType.TEXT -> Icons.Outlined.Notes
    }
}

@Composable
private fun FileIconRow(
    icon: ImageVector,
    label: String,
    subtitle: String,
    onShare: (() -> Unit)? = null,
    tone: CardTone
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tone.content
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = tone.content,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle.isNotEmpty()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = tone.secondary
                )
            }
        }
        if (onShare != null) {
            IconButton(
                onClick = onShare,
                modifier = Modifier
                    .background(
                        tone.mediaLabelBackground,
                        RoundedCornerShape(14.dp)
                    )
                    .border(
                        1.dp,
                        tone.content.copy(alpha = 0.22f),
                        RoundedCornerShape(14.dp)
                    )
            ) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = "Share preview",
                    tint = tone.content
                )
            }
        }
    }
}

@Composable
private fun TinyProfilePreviewCard(card: VaultCard) {
    val tone = remember(card.gradientStart, card.gradientEnd) {
        toneFor(card.gradientStart, card.gradientEnd)
    }
    val name = card.fields.firstOrNull()?.value?.ifBlank { null }
        ?: card.fields.firstOrNull()?.label
        ?: "Profile"

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.38f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProfileAvatar(
                imageUri = card.imageUri,
                size = 42.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = tone.content
                )
                Text(
                    text = if (card.imageUri == null) "Avatar placeholder active" else "Selected profile image",
                    style = MaterialTheme.typography.bodySmall,
                    color = tone.secondary
                )
            }
        }
    }
}

@Composable
private fun FieldRow(
    field: VaultField,
    onFieldCopied: () -> Unit,
    tone: CardTone
) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var copyJob by remember(field.id, field.value) { mutableStateOf<Job?>(null) }

    Surface(
        color = tone.fieldContainer,
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInteropFilter { event ->
                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN -> {
                            copyJob?.cancel()
                            copyJob = scope.launch {
                                delay(3_000L)
                                if (field.value.isNotBlank()) {
                                    copyValue(clipboard as ClipboardManager, field.value)
                                    onFieldCopied()
                                }
                            }
                        }

                        MotionEvent.ACTION_MOVE -> {
                            if (event.historySize > 0) {
                                val dx = kotlin.math.abs(event.x - event.getHistoricalX(0))
                                val dy = kotlin.math.abs(event.y - event.getHistoricalY(0))
                                if (dx > 24f || dy > 24f) {
                                    copyJob?.cancel()
                                    copyJob = null
                                }
                            }
                        }

                        MotionEvent.ACTION_UP,
                        MotionEvent.ACTION_CANCEL -> {
                            copyJob?.cancel()
                            copyJob = null
                        }
                    }
                    false
                }
                .combinedClickable(onClick = {})
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = field.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = tone.secondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = field.value.ifBlank { "No value" },
                    style = MaterialTheme.typography.bodyLarge,
                    color = tone.content
                )
            }
            if (field.fieldType == CardFieldType.EMAIL || field.fieldType == CardFieldType.PHONE) {
                IconButton(onClick = { openValue(context, field) }) {
                    Icon(
                        imageVector = if (field.fieldType == CardFieldType.EMAIL) {
                            Icons.Outlined.Email
                        } else {
                            Icons.Outlined.Phone
                        },
                        contentDescription = "Open value",
                        tint = tone.content
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CardEditorSheet(
    state: CardEditorState,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onTitleChange: (String) -> Unit,
    onIconChange: (String) -> Unit,
    onGradientChange: (Long, Long) -> Unit,
    onImageChange: (String?) -> Unit,
    onAddField: () -> Unit,
    onRemoveField: (Long) -> Unit,
    onFieldLabelChange: (Long, String) -> Unit,
    onFieldValueChange: (Long, String) -> Unit,
    onFieldTypeChange: (Long, CardFieldType) -> Unit
) {
    val context = LocalContext.current
    var showAttachmentOptions by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        onImageChange(uri?.toString())
    }
    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        onImageChange(uri?.toString())
    }
    val attachmentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
        }
        onImageChange(uri?.toString())
    }
    val cameraPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        onImageChange(if (success) pendingCameraUri?.toString() else null)
        if (!success) pendingCameraUri = null
    }

    val previewCard = remember(state.imageUri, state.type, state.title, state.iconKey) {
        VaultCard(
            id = state.id,
            title = state.title.ifBlank { "Preview" },
            type = state.type,
            iconKey = state.iconKey,
            imageUri = state.imageUri,
            gradientStart = state.gradientStart,
            gradientEnd = state.gradientEnd,
            fields = emptyList()
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (state.id == 0L) "Create Card" else "Edit Card",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Update fields, colors, icon, and preview content",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
                FilledIconButton(onClick = onSave) {
                    Icon(Icons.Outlined.Edit, contentDescription = "Save card")
                }
            }

            OutlinedTextField(
                value = state.title,
                onValueChange = onTitleChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Card Title") },
                singleLine = true
            )

            Text(
                text = "Icon",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                iconOptions.forEach { (key, icon) ->
                    FilterChip(
                        selected = state.iconKey == key,
                        onClick = { onIconChange(key) },
                        label = {
                            Text(key.replaceFirstChar { it.titlecase() })
                        },
                        leadingIcon = {
                            Icon(icon, contentDescription = null)
                        }
                    )
                }
            }

            Text(
                text = "Card Colors",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                gradientOptions.forEach { option ->
                    val selected = state.gradientStart == option.start && state.gradientEnd == option.end
                    Box(
                        modifier = Modifier
                            .size(width = 72.dp, height = 42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(option.start), Color(option.end))
                                )
                            )
                            .clickable { onGradientChange(option.start, option.end) }
                    ) {
                        if (selected) {
                            Text(
                                text = "Selected",
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .background(Color.Black.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }

            Text(
                text = "Preview",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            AttachmentChooserButton(
                isProfile = state.type == CardType.PROFILE,
                hasPreview = state.imageUri != null,
                onChoose = { showAttachmentOptions = true },
                onRemove = { onImageChange(null) }
            )
            CardMedia(
                card = previewCard,
                expanded = true,
                editablePreview = true,
                tone = toneFor(previewCard.gradientStart, previewCard.gradientEnd)
            )

            Text(
                text = "Fields",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            state.fields.forEach { field ->
                EditableFieldCard(
                    field = field,
                    onLabelChange = { onFieldLabelChange(field.id, it) },
                    onValueChange = { onFieldValueChange(field.id, it) },
                    onTypeChange = { onFieldTypeChange(field.id, it) },
                    onRemove = { onRemoveField(field.id) }
                )
            }

            OutlinedButton(
                onClick = onAddField,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add New Field")
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showAttachmentOptions) {
        ModalBottomSheet(
            onDismissRequest = { showAttachmentOptions = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Select Attachment Source",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Pick the source that feels right for this card",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                AttachmentOptionCard(
                    option = AttachmentOption.GALLERY,
                    onClick = {
                        showAttachmentOptions = false
                        if (state.type == CardType.PROFILE) {
                            imagePicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        } else {
                            galleryPicker.launch("image/*")
                        }
                    }
                )
                AttachmentOptionCard(
                    option = AttachmentOption.CAMERA,
                    onClick = {
                        showAttachmentOptions = false
                        val cameraUri = createTempImageUri(context)
                        pendingCameraUri = cameraUri
                        cameraPicker.launch(cameraUri)
                    }
                )
                AttachmentOptionCard(
                    option = AttachmentOption.FILES,
                    onClick = {
                        showAttachmentOptions = false
                        if (state.type == CardType.PROFILE) {
                            imagePicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        } else {
                            galleryPicker.launch("image/*")
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun AttachmentChooserButton(
    isProfile: Boolean,
    hasPreview: Boolean,
    onChoose: () -> Unit,
    onRemove: () -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(onClick = onChoose) {
            Icon(Icons.Outlined.Image, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (isProfile) "Choose Photo" else "Choose Preview")
        }
        if (hasPreview) {
            OutlinedButton(onClick = onRemove) {
                Text("Remove")
            }
        }
    }
}

@Composable
private fun AttachmentOptionCard(
    option: AttachmentOption,
    onClick: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CardIconBubble(icon = option.icon, size = 48.dp)
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = option.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = option.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EditableFieldCard(
    field: EditableField,
    onLabelChange: (String) -> Unit,
    onValueChange: (String) -> Unit,
    onTypeChange: (CardFieldType) -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.42f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Field",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.SemiBold
                )
                TextButton(onClick = onRemove) {
                    Text("Remove")
                }
            }
            OutlinedTextField(
                value = field.label,
                onValueChange = onLabelChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Label") },
                singleLine = true
            )
            OutlinedTextField(
                value = field.value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Value") },
                keyboardOptions = keyboardOptionsFor(field.fieldType),
                minLines = if (field.fieldType == CardFieldType.MULTILINE) 3 else 1
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CardFieldType.entries.forEach { type ->
                    FilterChip(
                        selected = field.fieldType == type,
                        onClick = { onTypeChange(type) },
                        label = {
                            Text(type.name.lowercase().replaceFirstChar { it.titlecase() })
                        }
                    )
                }
            }
        }
    }
}

fun openFileExternally(context: Context, uri: Uri, mimeType: String) {
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, mimeType)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "No app found to open this file", Toast.LENGTH_SHORT).show()
    }
}

/**
 * Categorizes files for the preview system.
 */
enum class FileType(val label: String, val chipLabel: String) {
    IMAGE("Image viewer", "Image preview"),
    VIDEO("Video player", "Video preview"),
    AUDIO("Audio player", "Audio file"),
    PDF("Document viewer", "PDF preview"),
    TEXT("Text viewer", "Text preview"),
    UNKNOWN("File viewer", "Tap to open")
}

/**
 * Centralized file type detection.
 */
fun getFileType(context: Context, uri: Uri): FileType {
    val mimeType = context.contentResolver.getType(uri) ?: ""
    return when {
        mimeType.startsWith("image/") -> FileType.IMAGE
        mimeType.startsWith("video/") -> FileType.VIDEO
        mimeType.startsWith("audio/") -> FileType.AUDIO
        mimeType == "application/pdf" -> FileType.PDF
        mimeType.startsWith("text/") || mimeType == "application/json" || 
        mimeType in setOf("text/plain", "text/html", "text/css", "text/javascript", "text/xml") -> FileType.TEXT
        else -> FileType.UNKNOWN
    }
}

/**
 * Reusable external file opener.
 */
fun openFileExternally(context: Context, uri: Uri) {
    val mimeType = context.contentResolver.getType(uri)
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, mimeType)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    try {
        context.startActivity(Intent.createChooser(intent, "Open with"))
    } catch (e: Exception) {
        // Fallback or toast if needed
    }
}

@Composable
fun PreviewViewerDialog(
    uriString: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val uri = remember(uriString) { Uri.parse(uriString) }
    val fileType = remember(uri) { getFileType(context, uri) }
    val mimeType = remember(uri) { context.contentResolver.getType(uri) ?: "" }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "File Preview",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = fileType.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    when (fileType) {
                        FileType.IMAGE -> ImagePreview(uri)
                        FileType.PDF -> PdfPreview(uri)
                        FileType.VIDEO -> VideoPreview(uri)
                        FileType.AUDIO -> AudioPreview(uri)
                        FileType.TEXT -> TextPreview(uri)
                        FileType.UNKNOWN -> FallbackPreview(uri, mimeType)
                    }
                }

                // Footer Action
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = { openFileExternally(context, uri, mimeType) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.OpenInNew, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Open in other app")
                    }
                }
            }
        }
    }
}

@Composable
private fun ImagePreview(uri: Uri) {
    AsyncImage(
        model = uri,
        contentDescription = "Image Preview",
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Fit
    )
}

@Composable
private fun PdfPreview(uri: Uri) {
    val context = LocalContext.current
    var bitmaps by remember { mutableStateOf<List<Bitmap>>(emptyList()) }

    LaunchedEffect(uri) {
        withContext(Dispatchers.IO) {
            try {
                context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                    val renderer = PdfRenderer(pfd)
                    val pageCount = renderer.pageCount
                    val list = mutableListOf<Bitmap>()
                    for (i in 0 until pageCount.coerceAtMost(10)) { // Limit to 10 pages for preview performance
                        renderer.openPage(i).use { page ->
                            val bitmap = Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888)
                            bitmap.eraseColor(android.graphics.Color.WHITE)
                            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            list.add(bitmap)
                        }
                    }
                    renderer.close()
                    bitmaps = list
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    if (bitmaps.isEmpty()) {
        InformiaLoadingIndicator(statusText = "Preparing PDF...")
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(bitmaps) { bitmap ->
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "PDF Page",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    contentScale = ContentScale.FillWidth
                )
            }
        }
    }
}

@Composable
private fun VideoPreview(uri: Uri) {
    AndroidView(
        factory = { context ->
            VideoView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                val controller = MediaController(context)
                controller.setAnchorView(this)
                setMediaController(controller)
                setVideoURI(uri)
                requestFocus()
                start()
            }
        },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun AudioPreview(uri: Uri) {
    val context = LocalContext.current
    var isPlaying by remember { mutableStateOf(false) }
    
    // Store MediaPlayer reference for play/pause control
    val mediaPlayer = remember {
        MediaPlayer().apply {
            try {
                setDataSource(context, uri)
                prepareAsync()
                setOnCompletionListener { isPlaying = false }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    DisposableEffect(uri) {
        onDispose {
            try {
                mediaPlayer.release()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = Icons.Default.Description, // Placeholder for audio icon
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(24.dp))
        FilledIconButton(
            onClick = {
                try {
                    if (isPlaying) {
                        mediaPlayer.pause()
                    } else {
                        mediaPlayer.start()
                    }
                    isPlaying = !isPlaying
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            },
            modifier = Modifier.size(64.dp)
        ) {
            Icon(
                if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (isPlaying) "Pause" else "Play",
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
private fun TextPreview(uri: Uri) {
    val context = LocalContext.current
    var content by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(uri) {
        withContext(Dispatchers.IO) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    content = stream.bufferedReader().readText()
                }
            } catch (e: Exception) {
                content = "Error loading text content."
            }
        }
    }

    if (content == null) {
        InformiaLoadingIndicator(statusText = "Loading text...")
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = content!!,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace)
            )
        }
    }
}

@Composable
private fun FallbackPreview(uri: Uri, mimeType: String) {
    val context = LocalContext.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(24.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Description,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "This file can't be previewed here",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Try opening it with another application on your device.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { openFileExternally(context, uri, mimeType) }
        ) {
            Icon(Icons.Default.OpenInNew, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Open in other app")
        }
    }
}

@Composable
private fun rememberPdfPages(uri: Uri): androidx.compose.runtime.State<List<Bitmap>> {
    val context = LocalContext.current
    return produceState(initialValue = emptyList(), uri) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openFileDescriptor(uri, "r")?.use { descriptor ->
                    renderPdfPages(descriptor)
                } ?: emptyList()
            }.getOrDefault(emptyList())
        }
    }
}

private fun renderPdfPages(descriptor: ParcelFileDescriptor): List<Bitmap> {
    val pages = mutableListOf<Bitmap>()
    PdfRenderer(descriptor).use { renderer ->
        repeat(renderer.pageCount) { index ->
            renderer.openPage(index).use { page ->
                val scale = 2
                val bitmap = Bitmap.createBitmap(
                    page.width * scale,
                    page.height * scale,
                    Bitmap.Config.ARGB_8888
                )
                bitmap.eraseColor(android.graphics.Color.WHITE)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                pages += bitmap
            }
        }
    }
    return pages
}

private fun keyboardOptionsFor(fieldType: CardFieldType): KeyboardOptions {
    return when (fieldType) {
        CardFieldType.EMAIL ->
            KeyboardOptions(keyboardType = KeyboardType.Email)

        CardFieldType.PHONE ->
            KeyboardOptions(keyboardType = KeyboardType.Phone)

        CardFieldType.LINK ->
            KeyboardOptions(keyboardType = KeyboardType.Uri)

        CardFieldType.MULTILINE ->
            KeyboardOptions(keyboardType = KeyboardType.Text)

        CardFieldType.TEXT ->
            KeyboardOptions.Default
    }
}

private fun iconFor(key: String): ImageVector {
    return iconOptions.firstOrNull { it.first == key }?.second ?: Icons.Outlined.Description
}

private fun copyValue(clipboard: ClipboardManager, value: String) {
    clipboard.setText(AnnotatedString(value))
}

private fun openValue(context: Context, field: VaultField) {
    val intent = when (field.fieldType) {
        CardFieldType.EMAIL -> Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${field.value}"))
        CardFieldType.PHONE -> Intent(Intent.ACTION_DIAL, Uri.parse("tel:${field.value}"))
        else -> null
    } ?: return

    runCatching {
        context.startActivity(intent)
    }
}

private fun canShare(card: VaultCard): Boolean {
    val shareableKinds = setOf(CardType.DOCUMENT, CardType.CERTIFICATE)
    val shareableIcons = setOf("document", "certificate", "article", "badge")
    return (card.type in shareableKinds || card.iconKey in shareableIcons) &&
        !card.imageUri.isNullOrBlank()
}

private fun shareCard(context: Context, card: VaultCard) {
    val summary = buildString {
        append(card.title)
        val usableFields = card.fields.filter { it.value.isNotBlank() }
        if (usableFields.isNotEmpty()) {
            append("\n\n")
            append(
                usableFields.joinToString("\n") { field ->
                    "${field.label}: ${field.value}"
                }
            )
        }
    }

    val attachmentUri = card.imageUri?.toUri()
    val intent = if (attachmentUri != null) {
        val mimeType = context.contentResolver.getType(attachmentUri) ?: "*/*"
        Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, attachmentUri)
            putExtra(Intent.EXTRA_TEXT, summary)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    } else {
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, summary)
        }
    }

    runCatching {
        context.startActivity(Intent.createChooser(intent, "Share card"))
    }
}

private fun createTempImageUri(context: Context): Uri {
    val imagesDir = File(context.getExternalFilesDir(null), "Pictures").apply {
        mkdirs()
    }
    val file = File(imagesDir, "vault_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
}

private fun toneFor(start: Long, end: Long): CardTone {
    val startColor = Color(start)
    val endColor = Color(end)
    val averageLuminance = (startColor.luminance() + endColor.luminance()) / 2f
    val isLight = averageLuminance > 0.52f
    return if (isLight) {
        CardTone(
            content = Color(0xFF111827),
            secondary = Color(0xCC111827),
            tertiary = Color(0x99111827),
            fieldContainer = Color.White.copy(alpha = 0.34f),
            mediaLabelBackground = Color.White.copy(alpha = 0.42f)
        )
    } else {
        CardTone(
            content = Color.White,
            secondary = Color.White.copy(alpha = 0.72f),
            tertiary = Color.White.copy(alpha = 0.58f),
            fieldContainer = Color.Black.copy(alpha = 0.14f),
            mediaLabelBackground = Color.Black.copy(alpha = 0.34f)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun VaultScreenPreview() {
    InfoAppTheme {
        VaultScreen(
            uiState = VaultUiState(
                cards = listOf(
                    VaultCard(
                        id = 1L,
                        title = "Identity",
                        type = CardType.PROFILE,
                        iconKey = "person",
                        gradientStart = 0xFF355C7D,
                        gradientEnd = 0xFF6C5B7B,
                        fields = listOf(
                            VaultField(label = "Full Name", value = "Your Name Here")
                        )
                    ),
                    VaultCard(
                        id = 2L,
                        title = "Connect",
                        type = CardType.CONTACT,
                        iconKey = "contact",
                        gradientStart = 0xFF134E5E,
                        gradientEnd = 0xFF71B280,
                        fields = listOf(
                            VaultField(
                                label = "Phone Number",
                                value = "",
                                fieldType = CardFieldType.PHONE
                            ),
                            VaultField(
                                label = "Email Address",
                                value = "",
                                fieldType = CardFieldType.EMAIL
                            )
                        )
                    )
                )
            ),
            onCreateCard = {},
            onEditCard = {},
            onDeleteCard = {},
            onOpenSettings = {}
        )
    }
}
