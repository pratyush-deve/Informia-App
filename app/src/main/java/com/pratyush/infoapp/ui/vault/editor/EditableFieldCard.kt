package com.pratyush.infoapp.ui.vault.editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import com.pratyush.infoapp.data.local.CardFieldType
import com.pratyush.infoapp.ui.vault.EditableField

@Composable
fun EditableFieldCard(
    field: EditableField,
    onLabelChange: (String) -> Unit,
    onValueChange: (String) -> Unit,
    onTypeChange: (CardFieldType) -> Unit,
    onRemove: () -> Unit,
    borderColor: Color = Color.Transparent
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
        border = if (borderColor != Color.Transparent) BorderStroke(1.dp, borderColor) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Field",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Remove field",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            TextField(
                value = field.label,
                onValueChange = onLabelChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Label") },
                shape = RoundedCornerShape(16.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent
                ),
                singleLine = true
            )

            TextField(
                value = field.value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Value") },
                shape = RoundedCornerShape(16.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent
                ),
                keyboardOptions = keyboardOptionsFor(field.fieldType),
                singleLine = field.fieldType != CardFieldType.MULTILINE,
                minLines = if (field.fieldType == CardFieldType.MULTILINE) 2 else 1,
                maxLines = if (field.fieldType == CardFieldType.MULTILINE) 4 else 1
            )

            SegmentedTypeSelector(
                selectedType = field.fieldType,
                onTypeChange = onTypeChange
            )

            if (field.fieldType == CardFieldType.TEXT || field.fieldType == CardFieldType.MULTILINE) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Multiline",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Switch(
                        checked = field.fieldType == CardFieldType.MULTILINE,
                        onCheckedChange = { isChecked ->
                            onTypeChange(if (isChecked) CardFieldType.MULTILINE else CardFieldType.TEXT)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SegmentedTypeSelector(
    selectedType: CardFieldType,
    onTypeChange: (CardFieldType) -> Unit,
    modifier: Modifier = Modifier
) {
    val options = listOf(
        "Text" to CardFieldType.TEXT,
        "Phone" to CardFieldType.PHONE,
        "Email" to CardFieldType.EMAIL,
        "Link" to CardFieldType.LINK
    )

    val activeOption = when (selectedType) {
        CardFieldType.MULTILINE -> CardFieldType.TEXT
        else -> selectedType
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.6f))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { (label, type) ->
            val isSelected = activeOption == type
            val backgroundColor = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                Color.Transparent
            }
            val contentColor = if (isSelected) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(backgroundColor)
                    .clickable {
                        if (type == CardFieldType.TEXT && selectedType == CardFieldType.MULTILINE) {
                            onTypeChange(CardFieldType.MULTILINE)
                        } else {
                            onTypeChange(type)
                        }
                    }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = contentColor
                )
            }
        }
    }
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
