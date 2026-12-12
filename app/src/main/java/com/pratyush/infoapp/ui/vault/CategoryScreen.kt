package com.pratyush.infoapp.ui.vault

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pratyush.infoapp.data.local.VaultCard
import com.pratyush.infoapp.data.local.VaultField
import com.pratyush.infoapp.ui.components.ActionDialog
import com.pratyush.infoapp.ui.components.ConfirmationDialog
import com.pratyush.infoapp.ui.vault.components.VaultCardItem
import com.pratyush.infoapp.ui.vault.preview.PreviewViewerDialog
import com.pratyush.infoapp.ui.vault.utils.FileType
import com.pratyush.infoapp.ui.vault.utils.getFileName
import com.pratyush.infoapp.ui.vault.utils.getFileType
import com.pratyush.infoapp.utils.primaryAttachmentUri
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class CategoryDialogState {
    NONE,
    ACTIONS,
    DELETE_CONFIRMATION
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen(
    category: VaultCategory,
    cards: List<VaultCard>,
    onBack: () -> Unit,
    onCreateCard: () -> Unit,
    onEditCard: (VaultCard) -> Unit,
    onDeleteCard: (VaultCard) -> Unit,
    onRecordCopiedText: (VaultCard, VaultField) -> Unit = { _, _ -> },
    onRecordPdfOpened: (VaultCard, String, String?) -> Unit = { _, _, _ -> },
    onRecordImageOpened: (VaultCard, String, String?) -> Unit = { _, _, _ -> },
    highlightCardId: Long? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val categoryCards = remember(cards, category) {
        cards.filter { it.toVaultCategory() == category }
    }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var activeHighlightId by remember(highlightCardId) { mutableStateOf(highlightCardId) }

    LaunchedEffect(highlightCardId, categoryCards.size) {
        if (highlightCardId != null && highlightCardId != 0L) {
            val targetIndex = categoryCards.indexOfFirst { it.id == highlightCardId }
            if (targetIndex != -1) {
                listState.animateScrollToItem(targetIndex)
                activeHighlightId = highlightCardId
                delay(1_800L)
                activeHighlightId = null
            }
        }
    }

    var viewerCard by remember { mutableStateOf<VaultCard?>(null) }
    var dialogState by remember { mutableStateOf(CategoryDialogState.NONE) }
    var selectedCard by remember { mutableStateOf<VaultCard?>(null) }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0A0618),
            Color(0xFF150C2E),
            Color(0xFF0C071B)
        )
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                modifier = Modifier.statusBarsPadding(),
                windowInsets = WindowInsets(0, 0, 0, 0),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF100924).copy(alpha = 0.94f),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to home"
                        )
                    }
                },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = category.glowColor.copy(alpha = 0.20f),
                            border = BorderStroke(1.dp, category.glowColor.copy(alpha = 0.45f)),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = category.icon,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = category.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = if (categoryCards.size == 1) "1 item" else "${categoryCards.size} items",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.70f)
                            )
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateCard,
                containerColor = category.gradientStart,
                contentColor = Color.White,
                modifier = Modifier.navigationBarsPadding()
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Add item")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
                .padding(innerPadding)
        ) {
            if (categoryCards.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = Color(0xFF1A1138).copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, category.glowColor.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = category.glowColor.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, category.glowColor.copy(alpha = 0.45f)),
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = category.icon,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                            Text(
                                text = "No ${category.title} Yet",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = category.emptyMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.72f),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = onCreateCard,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = category.gradientStart,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Add Item")
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        top = 14.dp,
                        end = 20.dp,
                        bottom = 100.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    items(
                        items = categoryCards,
                        key = { it.id }
                    ) { card ->
                        VaultCardItem(
                            card = card,
                            initialExpanded = card.id == highlightCardId,
                            highlighted = card.id == activeHighlightId,
                            onEditCard = {
                                selectedCard = card
                                dialogState = CategoryDialogState.ACTIONS
                            },
                            onFieldCopied = {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Copied to clipboard")
                                }
                            },
                            onRecordCopiedField = { field ->
                                onRecordCopiedText(card, field)
                            },
                            onOpenPreview = {
                                viewerCard = card
                                val attachment = card.imageUri
                                val primary = primaryAttachmentUri(attachment)
                                if (!attachment.isNullOrBlank() && !primary.isNullOrBlank()) {
                                    val parsed = Uri.parse(primary)
                                    val fileType = getFileType(context, parsed)
                                    val fileName = runCatching { getFileName(context, parsed) }.getOrNull()
                                        ?: parsed.lastPathSegment
                                    if (fileType == FileType.PDF) {
                                        onRecordPdfOpened(card, attachment, fileName)
                                    } else {
                                        onRecordImageOpened(card, attachment, fileName)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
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

    when (dialogState) {
        CategoryDialogState.ACTIONS -> {
            selectedCard?.let { card ->
                ActionDialog(
                    onDismiss = {
                        dialogState = CategoryDialogState.NONE
                        selectedCard = null
                    },
                    onEdit = {
                        dialogState = CategoryDialogState.NONE
                        selectedCard = null
                        onEditCard(card)
                    },
                    onDelete = {
                        dialogState = CategoryDialogState.DELETE_CONFIRMATION
                    }
                )
            }
        }
        CategoryDialogState.DELETE_CONFIRMATION -> {
            selectedCard?.let { card ->
                ConfirmationDialog(
                    message = "Are you sure you want to delete this card?",
                    onDismiss = {
                        dialogState = CategoryDialogState.NONE
                        selectedCard = null
                    },
                    onConfirm = {
                        onDeleteCard(card)
                        dialogState = CategoryDialogState.NONE
                        selectedCard = null
                    }
                )
            }
        }
        CategoryDialogState.NONE -> Unit
    }
}
