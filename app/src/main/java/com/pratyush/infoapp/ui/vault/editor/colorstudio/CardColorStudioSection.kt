package com.pratyush.infoapp.ui.vault.editor.colorstudio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pratyush.infoapp.ui.vault.utils.GradientOption
import com.pratyush.infoapp.ui.vault.utils.gradientOptions

/**
 * Four representative presets from [gradientOptions] displayed in the 2x2 quick-pick grid.
 */
private val studioFeaturedPresets: List<GradientOption> = listOf(
    gradientOptions[2],  // Baby blue
    gradientOptions[1],  // Light pink / Peach
    gradientOptions[4],  // Bright lime / green
    gradientOptions[11]  // Indigo / purple
)

/**
 * 40:60 Card Style studio container:
 * - Left 40%: [InformiaMascot] + [PaintCannonIllustration]
 * - Right 60%: 2x2 gradient preset grid + full-width "All Colors" button
 */
@Composable
fun CardColorStudioSection(
    selectedStart: Long,
    selectedEnd: Long,
    accentColor: Color,
    borderColor: Color,
    mascotMood: MascotMood,
    isShooting: Boolean,
    reducedMotion: Boolean,
    onMuzzlePositioned: (Offset) -> Unit,
    onSelectGradient: (GradientOption) -> Unit,
    onOpenAllColors: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left 40%: Mascot + Paint Cannon + Paintball box
            Box(
                modifier = Modifier
                    .weight(0.40f)
                    .fillMaxHeight()
                    .clipToBounds(),
                contentAlignment = Alignment.BottomCenter
            ) {
                Row(
                    modifier = Modifier.padding(end = 4.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.Center
                ) {
                    InformiaMascot(
                        mood = mascotMood,
                        accentColor = accentColor,
                        reducedMotion = reducedMotion
                    )
                    PaintCannonIllustration(
                        isShooting = isShooting,
                        projectileColor = Color(selectedEnd),
                        onMuzzlePositioned = onMuzzlePositioned,
                        reducedMotion = reducedMotion,
                        modifier = Modifier.padding(start = 2.dp)
                    )
                }
            }

            // Subtle vertical divider
            Box(
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
            )

            // Right 60%: 2x2 Preset Grid + All Colors Button
            Column(
                modifier = Modifier.weight(0.60f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val rows = studioFeaturedPresets.chunked(2)
                rows.forEachIndexed { rowIdx, rowPresets ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowPresets.forEachIndexed { colIdx, option ->
                            val isSelected = selectedStart == option.start && selectedEnd == option.end
                            val presetIndex = rowIdx * 2 + colIdx + 1
                            val avgLuminance = (Color(option.start).luminance() + Color(option.end).luminance()) / 2f
                            val checkColor = if (avgLuminance > 0.52f) Color(0xFF111827) else Color.White

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(option.start), Color(option.end))
                                        )
                                    )
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(
                                                width = 2.5.dp,
                                                color = Color.White,
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                        } else {
                                            Modifier.border(
                                                width = 1.dp,
                                                color = Color.White.copy(alpha = 0.14f),
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                        }
                                    )
                                    .semantics {
                                        contentDescription = "Featured gradient preset $presetIndex"
                                        selected = isSelected
                                    }
                                    .clickable(role = Role.Button) { onSelectGradient(option) }
                            ) {
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(6.dp)
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = if (avgLuminance > 0.52f) 0.85f else 0.92f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = if (avgLuminance > 0.52f) checkColor else Color(0xFF111827),
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(
                    color = Color.White.copy(alpha = 0.35f),
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 2.dp)
                )

                // 3rd row: Left = current / More-Colors selection preview, Right = Multi-color All Colors card
                val isFeaturedSelected = studioFeaturedPresets.any {
                    it.start == selectedStart && it.end == selectedEnd
                }
                val selectedAvgLuminance = (Color(selectedStart).luminance() + Color(selectedEnd).luminance()) / 2f
                val selectedCheckColor = if (selectedAvgLuminance > 0.52f) Color(0xFF111827) else Color.White

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Left card: reflects the currently selected color (highlighted when chosen from All Colors)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(selectedStart), Color(selectedEnd))
                                )
                            )
                            .then(
                                if (!isFeaturedSelected) {
                                    Modifier.border(
                                        width = 2.5.dp,
                                        color = Color.White,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                } else {
                                    Modifier.border(
                                        width = 1.dp,
                                        color = Color.White.copy(alpha = 0.18f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                }
                            )
                            .semantics {
                                contentDescription = "Current selected color"
                                selected = !isFeaturedSelected
                            }
                            .clickable(role = Role.Button) {
                                onSelectGradient(GradientOption(selectedStart, selectedEnd))
                            }
                    ) {
                        if (!isFeaturedSelected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(6.dp)
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = if (selectedAvgLuminance > 0.52f) 0.85f else 0.92f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = if (selectedAvgLuminance > 0.52f) selectedCheckColor else Color(0xFF111827),
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }

                    // Right card: Multi-color All Colors card
                    val multiColorBrush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFFF6B6B),
                            Color(0xFFFFD166),
                            Color(0xFF06D6A0),
                            Color(0xFF56CCF2),
                            Color(0xFFA78BFA),
                            Color(0xFFF472B6)
                        )
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(multiColorBrush)
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .semantics { contentDescription = "Open all 17 card colors" }
                            .clickable(role = Role.Button, onClick = onOpenAllColors)
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFF111827),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "More",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color(0xFF111827),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
