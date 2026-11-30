package com.example.bloatlesspoints.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun DeltaBadge(
    visible: Boolean,
    delta: Int,
    textColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier
    ) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        val deltaText = if (delta > 0) "+$delta" else "$delta"
        Text(
            text = deltaText,
            fontSize = 28.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor.copy(alpha = 0.7f)
        )
    }
}