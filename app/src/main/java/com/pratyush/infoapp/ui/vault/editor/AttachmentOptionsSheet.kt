package com.pratyush.infoapp.ui.vault.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import com.pratyush.infoapp.ui.vault.components.CardIconBubble

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttachmentOptionsSheet(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    onOptionSelected: (AttachmentOption) -> Unit,
    isProfile: Boolean,
    hasImages: Boolean = false,
    hasPdf: Boolean = false
) {
    if (isVisible) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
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
                    onClick = { onOptionSelected(AttachmentOption.GALLERY) },
                    enabled = !hasPdf,
                    subtitle = if (hasPdf) {
                        "Unavailable - This card already contains a PDF"
                    } else {
                        AttachmentOption.GALLERY.subtitle
                    }
                )
                AttachmentOptionCard(
                    option = AttachmentOption.CAMERA,
                    onClick = { onOptionSelected(AttachmentOption.CAMERA) },
                    enabled = !hasPdf,
                    subtitle = if (hasPdf) {
                        "Unavailable - This card already contains a PDF"
                    } else {
                        AttachmentOption.CAMERA.subtitle
                    }
                )
                AttachmentOptionCard(
                    option = AttachmentOption.FILES,
                    onClick = { onOptionSelected(AttachmentOption.FILES) },
                    enabled = !hasImages,
                    subtitle = if (hasImages) {
                        "Unavailable - This card already contains image attachments"
                    } else if (isProfile) {
                        "Browse image files"
                    } else {
                        "Browse image files or PDF documents"
                    }
                )
            }
        }
    }
}

@Composable
fun AttachmentOptionCard(
    option: AttachmentOption,
    onClick: () -> Unit,
    enabled: Boolean = true,
    subtitle: String = option.subtitle
) {
    val containerColor = if (enabled) {
        MaterialTheme.colorScheme.surfaceContainerLow
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.5f)
    }

    Surface(
        onClick = if (enabled) onClick else ({ }),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CardIconBubble(
                icon = option.icon,
                size = 40.dp,
                iconTint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = option.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                    )
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                )
            }
            if (enabled) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
