package com.pratyush.infoapp.ui.vault.reorder

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.pratyush.infoapp.data.local.VaultCard
import com.pratyush.infoapp.ui.vault.utils.iconOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class DragDropState(
    val lazyListState: LazyListState,
    private val scope: CoroutineScope,
    private val onMove: (Int, Int) -> Unit
) {
    var draggedIndex by mutableStateOf<Int?>(null)
        private set

    var dragOffset by mutableStateOf(0f)
        private set

    private var initialItemOffset = 0
    private var initialItemHeight = 0
    private var initialTouchY = 0f
    private var scrollJob: Job? = null

    fun onDragStart(index: Int, touchOffset: Offset) {
        val itemInfo = lazyListState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == index } ?: return
        draggedIndex = index
        initialItemOffset = itemInfo.offset
        initialItemHeight = itemInfo.size
        initialTouchY = touchOffset.y
        dragOffset = 0f
        
        startAutoScroll()
    }

    fun onDrag(dragAmount: Float) {
        dragOffset += dragAmount
        checkAndSwapItems()
    }

    fun onDragEnd() {
        draggedIndex = null
        dragOffset = 0f
        scrollJob?.cancel()
        scrollJob = null
    }

    private fun checkAndSwapItems() {
        val draggedIdx = draggedIndex ?: return
        val currentDraggedOffset = initialItemOffset + dragOffset
        val draggedCenter = currentDraggedOffset + (initialItemHeight / 2f)

        val targetItem = lazyListState.layoutInfo.visibleItemsInfo
            .firstOrNull { item ->
                if (item.index == draggedIdx) return@firstOrNull false
                val itemStart = item.offset
                val itemEnd = itemStart + item.size
                draggedCenter > itemStart && draggedCenter < itemEnd
            }

        if (targetItem != null) {
            onMove(draggedIdx, targetItem.index)
            draggedIndex = targetItem.index
            val delta = targetItem.offset - initialItemOffset
            initialItemOffset = targetItem.offset
            initialItemHeight = targetItem.size
            dragOffset -= delta
        }
    }

    private fun startAutoScroll() {
        scrollJob?.cancel()
        scrollJob = scope.launch {
            while (draggedIndex != null) {
                val layoutInfo = lazyListState.layoutInfo
                val viewportStart = layoutInfo.viewportStartOffset
                val viewportEnd = layoutInfo.viewportEndOffset
                
                val fingerY = initialItemOffset + dragOffset + initialTouchY
                val distToTop = fingerY - viewportStart
                val distToBottom = viewportEnd - fingerY

                val edgeThreshold = 150f
                var scrollSpeed = 0f

                if (distToTop < edgeThreshold) {
                    val ratio = (edgeThreshold - distToTop) / edgeThreshold
                    scrollSpeed = -25f * ratio.coerceIn(0f, 2f)
                } else if (distToBottom < edgeThreshold) {
                    val ratio = (edgeThreshold - distToBottom) / edgeThreshold
                    scrollSpeed = 25f * ratio.coerceIn(0f, 2f)
                }

                if (scrollSpeed != 0f) {
                    lazyListState.scrollBy(scrollSpeed)
                    initialItemOffset = (initialItemOffset - scrollSpeed).toInt()
                    checkAndSwapItems()
                }
                
                delay(10)
            }
        }
    }
}

@Composable
fun rememberDragDropState(
    lazyListState: LazyListState,
    scope: CoroutineScope,
    onMove: (Int, Int) -> Unit
): DragDropState {
    return remember(lazyListState, scope, onMove) {
        DragDropState(lazyListState, scope, onMove)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ReorderScreen(
    cards: List<VaultCard>,
    onSave: (List<Long>) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val initialCards = remember(cards) { cards }
    var cardsList by remember(cards) { mutableStateOf(cards) }
    val lazyListState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val dragDropState = rememberDragDropState(lazyListState, scope) { fromIndex, toIndex ->
        cardsList = cardsList.toMutableList().apply {
            add(toIndex, removeAt(fromIndex))
        }
    }

    val hasChanges = remember(cardsList, initialCards) { cardsList != initialCards }
    var showDiscardDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = hasChanges) {
        showDiscardDialog = true
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("Discard changes?") },
            text = { Text("Your new card order hasn't been saved.") },
            confirmButton = {
                TextButton(onClick = {
                    showDiscardDialog = false
                    onCancel()
                }) {
                    Text("Discard")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Reorder Cards", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Arrange your cards the way you prefer", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (hasChanges) {
                            showDiscardDialog = true
                        } else {
                            onCancel()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Navigate back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            if (cards.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                            .navigationBarsPadding(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCancel,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                if (hasChanges) {
                                    onSave(cardsList.map { it.id })
                                } else {
                                    onCancel()
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Save")
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (cards.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No cards available to reorder.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                state = lazyListState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(cardsList, key = { _, card -> card.id }) { index, card ->
                    val isDragging = dragDropState.draggedIndex == index
                    val translationY = if (isDragging) dragDropState.dragOffset else 0f

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem()
                            .graphicsLayer {
                                this.translationY = translationY
                                val scale = if (isDragging) 1.02f else 1.0f
                                scaleX = scale
                                scaleY = scale
                                alpha = if (isDragging) 0.95f else 1.0f
                                shadowElevation = if (isDragging) 8.dp.toPx() else 0f
                                shape = RoundedCornerShape(16.dp)
                                clip = isDragging
                            }
                            .zIndex(if (isDragging) 1f else 0f)
                            .background(
                                color = if (isDragging) {
                                    MaterialTheme.colorScheme.surfaceContainerHighest
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                shape = RoundedCornerShape(16.dp)
                            )
                            .border(
                                1.dp,
                                if (isDragging) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                },
                                RoundedCornerShape(16.dp)
                            )
                            .pointerInput(card.id) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = { touchOffset ->
                                        val currentIndex = cardsList.indexOfFirst { it.id == card.id }
                                        if (currentIndex != -1) {
                                            dragDropState.onDragStart(currentIndex, touchOffset)
                                        }
                                    },
                                    onDragEnd = { dragDropState.onDragEnd() },
                                    onDragCancel = { dragDropState.onDragEnd() },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        dragDropState.onDrag(dragAmount.y)
                                    }
                                )
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Drag handle",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))

                        val icon = remember(card.iconKey) { getCardIcon(card.iconKey) }
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))

                        Text(
                            text = card.title,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private fun getCardIcon(iconKey: String): ImageVector {
    return iconOptions.firstOrNull { it.first == iconKey }?.second ?: Icons.Filled.Person
}
