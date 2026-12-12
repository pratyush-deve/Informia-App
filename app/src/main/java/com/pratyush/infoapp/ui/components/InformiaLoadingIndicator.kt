package com.pratyush.infoapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Reusable Informia loading indicator backed by Material 3 Expressive
 * [LoadingIndicator] and [ContainedLoadingIndicator] morphing-shape APIs.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun InformiaLoadingIndicator(
    modifier: Modifier = Modifier,
    contained: Boolean = false,
    size: Dp = if (contained) 52.dp else 36.dp,
    indicatorColor: Color = Color(0xFFC4B5FD),
    containerColor: Color = Color(0xFF281956),
    statusText: String? = null,
    contentDescription: String = statusText ?: "Loading",
    textColor: Color = Color.White
) {
    Column(
        modifier = modifier.semantics {
            this.contentDescription = contentDescription
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (contained) {
            ContainedLoadingIndicator(
                modifier = Modifier.size(size),
                containerColor = containerColor,
                indicatorColor = indicatorColor
            )
        } else {
            LoadingIndicator(
                modifier = Modifier.size(size),
                color = indicatorColor
            )
        }

        if (!statusText.isNullOrBlank()) {
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = textColor,
                textAlign = TextAlign.Center
            )
        }
    }
}
