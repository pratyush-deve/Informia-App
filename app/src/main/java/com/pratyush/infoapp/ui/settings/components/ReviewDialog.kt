package com.pratyush.infoapp.ui.settings.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import com.pratyush.infoapp.ui.components.InformiaLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pratyush.infoapp.ui.theme.InfoAppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewBottomSheet(
    onDismiss: () -> Unit,
    onSubmit: (rating: Int, feedback: String) -> Unit
) {

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF101723),
        contentColor = MaterialTheme.colorScheme.onSurface,
        dragHandle = null
    ) {

        ReviewBottomSheetContent(
            onDismiss = onDismiss,
            onSubmit = onSubmit
        )
    }
}

@Composable
private fun ReviewBottomSheetContent(
    onDismiss: () -> Unit,
    onSubmit: (rating: Int, feedback: String) -> Unit
) {

    var selectedRating by remember {
        mutableIntStateOf(0)
    }

    var feedback by remember {
        mutableStateOf("")
    }

    var isSubmitting by remember {
        mutableStateOf(false)
    }

    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 18.dp,
                vertical = 8.dp
            )
            .navigationBarsPadding(),
        shape = RoundedCornerShape(
            topStart = 30.dp,
            topEnd = 30.dp,
            bottomStart = 28.dp,
            bottomEnd = 28.dp
        ),
        colors = CardDefaults.elevatedCardColors(
            containerColor = Color(0xFF141D2B)
        ),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = 14.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier.fillMaxWidth()
            ) {

                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .width(46.dp)
                        .height(5.dp)
                        .background(
                            color = Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(100.dp)
                        )
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(34.dp)
                        .background(
                            color = Color.Red.copy(alpha = 0.06f),
                            shape = CircleShape
                        )
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.08f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(34.dp)
                    ) {

                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close",
                            tint = Color.White.copy(alpha = 0.72f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .size(74.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0x33FFD54F),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    )
                    .border(
                        width = 1.dp,
                        color = Color(0x22FFD54F),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = Icons.Outlined.Star,
                    contentDescription = null,
                    tint = Color(0xFFFFD54F),
                    modifier = Modifier.size(38.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Rate Informia",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFE082)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Your feedback helps shape future updates and improvements.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFB8C0CC)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                repeat(5) { index ->

                    val filled = index < selectedRating

                    val animatedScale by animateFloatAsState(
                        targetValue = if (filled) 1.18f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        ),
                        label = "star_scale"
                    )

                    val animatedTint by animateColorAsState(
                        targetValue = if (filled) {
                            Color(0xFFFFD54F)
                        } else {
                            Color.White.copy(alpha = 0.24f)
                        },
                        label = "star_tint"
                    )

                    Surface(
                        onClick = {
                            selectedRating = index + 1
                        },
                        shape = CircleShape,
                        color = Color.Transparent
                    ) {

                        Box(
                            modifier = Modifier
                                .size(50.dp),
                            contentAlignment = Alignment.Center
                        ) {

                            Icon(
                                imageVector = Icons.Outlined.Star,
                                contentDescription = null,
                                tint = animatedTint,
                                modifier = Modifier
                                    .size(34.dp)
                                    .scale(animatedScale)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            Box {

                OutlinedTextField(
                    value = feedback,
                    onValueChange = {
                        feedback = it
                    },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4,
                    maxLines = 6,
                    shape = RoundedCornerShape(22.dp),
                    label = {
                        Text("Share your thoughts")
                    },
                    placeholder = {
                        Text(
                            "What did you like? What can we improve?"
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences
                    )
                )

                androidx.compose.animation.AnimatedVisibility(
                    visible = feedback.isNotBlank() && !isSubmitting,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(
                            end = 14.dp,
                            bottom = 14.dp
                        )
                ) {

                    Surface(
                        onClick = {

                            keyboardController?.hide()
                            focusManager.clearFocus()

                            isSubmitting = true

                            onSubmit(
                                selectedRating,
                                feedback.trim()
                            )
                        },
                        shape = CircleShape,
                        color = Color(0xFFFFD54F),
                        shadowElevation = 8.dp
                    ) {

                        Box(
                            modifier = Modifier
                                .size(36.dp),
                            contentAlignment = Alignment.Center
                        ) {

                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send",
                                tint = Color(0xFF1A1A1A),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = {

                    isSubmitting = true

                    onSubmit(
                        selectedRating,
                        feedback.trim()
                    )
                },
                enabled = selectedRating > 0 && !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(20.dp)
            )  {

                if (isSubmitting) {

                    InformiaLoadingIndicator(
                        size = 26.dp,
                        indicatorColor = Color.White,
                        contentDescription = "Submitting review"
                    )

                } else {

                    Text(
                        text = "Submit Review",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = onDismiss
            ) {

                Text(
                    text = "Maybe Later",
                    color = Color.White.copy(alpha = 0.72f)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ReviewBottomSheetPreview() {

    InfoAppTheme {

        Box(
            modifier = Modifier
                .background(Color(0xFF071120))
                .padding(16.dp)
        ) {

            ReviewBottomSheetContent(
                onDismiss = {},
                onSubmit = { _, _ -> }
            )
        }
    }
}