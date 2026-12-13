package com.pratyush.infoapp.ui.vault.editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ClearAll
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pratyush.infoapp.data.local.CardFieldType
import com.pratyush.infoapp.ui.vault.EditableField

@Composable
fun EditableFieldCard(
    field: EditableField,
    fieldIndex: Int = 0,
    onLabelChange: (String) -> Unit,
    onValueChange: (String) -> Unit,
    onTypeChange: (CardFieldType) -> Unit,
    onRemove: () -> Unit,
    borderColor: Color = Color.Transparent,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    accentContentColor: Color = MaterialTheme.colorScheme.onPrimary
) {
    val resolvedBorderColor = if (borderColor != Color.Transparent) {
        borderColor
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, resolvedBorderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Header Strip: Field 1, Field 2, ...
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.45f))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = "Field ${fieldIndex + 1}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = accentColor
                )
            }

            HorizontalDivider(color = resolvedBorderColor, thickness = 1.dp)

            // Middle Body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = field.label,
                    onValueChange = onLabelChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Label") },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = resolvedBorderColor,
                        focusedLabelColor = accentColor,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    singleLine = true
                )

                OutlinedTextField(
                    value = field.value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Value") },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = resolvedBorderColor,
                        focusedLabelColor = accentColor,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    keyboardOptions = keyboardOptionsFor(field.fieldType),
                    singleLine = field.fieldType != CardFieldType.MULTILINE,
                    minLines = if (field.fieldType == CardFieldType.MULTILINE) 2 else 1,
                    maxLines = if (field.fieldType == CardFieldType.MULTILINE) 4 else 1
                )

                SegmentedTypeSelector(
                    selectedType = field.fieldType,
                    onTypeChange = onTypeChange,
                    accentColor = accentColor,
                    accentContentColor = accentContentColor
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
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = accentContentColor,
                                checkedTrackColor = accentColor
                            )
                        )
                    }
                }
            }

            HorizontalDivider(color = resolvedBorderColor, thickness = 1.dp)

            // Bottom Action Strip: Clear | Delete
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .background(accentColor.copy(alpha = 0.14f))
                        .clickable {
                            onLabelChange("")
                            onValueChange("")
                        }
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ClearAll,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Clear",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = accentColor
                    )
                }

                VerticalDivider(
                    color = resolvedBorderColor,
                    thickness = 1.dp,
                    modifier = Modifier.fillMaxHeight()
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.16f))
                        .clickable(onClick = onRemove)
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Delete",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SegmentedTypeSelector(
    selectedType: CardFieldType,
    onTypeChange: (CardFieldType) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    accentContentColor: Color = MaterialTheme.colorScheme.onPrimary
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
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
    ) {
        options.forEachIndexed { index, (label, type) ->
            val isSelected = activeOption == type
            ToggleButton(
                checked = isSelected,
                onCheckedChange = {
                    if (type == CardFieldType.TEXT && selectedType == CardFieldType.MULTILINE) {
                        onTypeChange(CardFieldType.MULTILINE)
                    } else {
                        onTypeChange(type)
                    }
                },
                shapes = when (index) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
                colors = ToggleButtonDefaults.toggleButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    checkedContainerColor = accentColor,
                    checkedContentColor = accentContentColor
                ),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
