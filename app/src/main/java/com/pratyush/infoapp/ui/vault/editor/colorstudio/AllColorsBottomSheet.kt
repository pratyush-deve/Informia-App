package com.pratyush.infoapp.ui.vault.editor.colorstudio

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pratyush.infoapp.ui.vault.utils.GradientOption
import com.pratyush.infoapp.ui.vault.utils.gradientOptions

/**
 * Material 3 [ModalBottomSheet] displaying all 17 gradients from [gradientOptions],
 * grouped into Bright / Pastel (10) and Medium / Dark (7).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllColorsBottomSheet(
    selectedStart: Long,
    selectedEnd: Long,
    onSelectGradient: (GradientOption) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val brightPastel = gradientOptions.take(10)
    val mediumDark = gradientOptions.drop(10)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "All Card Colors",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Pick any gradient to fire it onto your card",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            GradientSwatchGroup(
                title = "Bright / Pastel (${brightPastel.size})",
                options = brightPastel,
                startIndex = 1,
                selectedStart = selectedStart,
                selectedEnd = selectedEnd,
                onSelectGradient = { option ->
                    onSelectGradient(option)
                    onDismiss()
                }
            )

            GradientSwatchGroup(
                title = "Medium / Dark (${mediumDark.size})",
                options = mediumDark,
                startIndex = 11,
                selectedStart = selectedStart,
                selectedEnd = selectedEnd,
                onSelectGradient = { option ->
                    onSelectGradient(option)
                    onDismiss()
                }
            )
        }
    }
}

@Composable
private fun GradientSwatchGroup(
    title: String,
    options: List<GradientOption>,
    startIndex: Int,
    selectedStart: Long,
    selectedEnd: Long,
    onSelectGradient: (GradientOption) -> Unit
) {
    val columns = 4
    val rows = options.chunked(columns)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEachIndexed { rowIdx, rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEachIndexed { colIdx, option ->
                        val isSelected = selectedStart == option.start && selectedEnd == option.end
                        val labelIndex = startIndex + rowIdx * columns + colIdx
                        val avgLuminance = (Color(option.start).luminance() + Color(option.end).luminance()) / 2f
                        val checkColor = if (avgLuminance > 0.52f) Color(0xFF111827) else Color.White

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(option.start), Color(option.end))
                                    )
                                )
                                .then(
                                    if (isSelected) {
                                        Modifier.border(
                                            width = 2.5.dp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                    } else {
                                        Modifier.border(
                                            width = 1.dp,
                                            color = Color.White.copy(alpha = 0.14f),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                    }
                                )
                                .semantics {
                                    contentDescription = "Gradient preset $labelIndex"
                                    selected = isSelected
                                }
                                .clickable(role = Role.Button) { onSelectGradient(option) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = if (avgLuminance > 0.52f) 0.72f else 0.24f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = checkColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    repeat(columns - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
