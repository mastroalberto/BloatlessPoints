package com.example.bloatlesspoints.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun PlayerPanel(
    modifier: Modifier = Modifier,
    life: Int,
    onLifeChange: (Int) -> Unit, // Callback for updating the life
    isAmoledMode: Boolean = false,
) {
    val cardBackgroundColor =
        if (isAmoledMode) Color.Black else MaterialTheme.colorScheme.surfaceVariant
    val textColor = if (isAmoledMode) Color.White else Color.Black
    val border = if (isAmoledMode) BorderStroke(1.dp, Color(0xFF333333)) else null
    val haptics = LocalHapticFeedback.current

    var delta by remember {
        mutableIntStateOf(0)
    }

    var showDelta by remember {
        mutableStateOf(false)
    }

    var interactionTrigger by remember {
        mutableIntStateOf(0)
    }

    LaunchedEffect(interactionTrigger) {
        if (interactionTrigger > 0) {
            showDelta = true
            delay(5000L.milliseconds)
            showDelta = false
            delta = 0
        }
    }

    fun applyChange(amount: Int) {
        onLifeChange(life + amount)
        delta += amount
        interactionTrigger++
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = cardBackgroundColor,
        ),
        border = border,
        modifier = modifier.padding(all = 20.dp)
    ) {
        Box(Modifier.fillMaxSize()) {
            Row {
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .combinedClickable(
                            onClick = { applyChange(-1) },
                            onLongClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                applyChange(-5)
                            }
                        )
                ) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "-",
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )
                    }
                }
                Column(
                    modifier = Modifier.align(Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = life.toString(),
                        fontSize = 120.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                }
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .combinedClickable(
                            onClick = { applyChange(+1) },
                            onLongClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                applyChange(+5)
                            }
                        )
                ) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "+",
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )
                    }
                }
            }
            DeltaBadge(
                visible = showDelta && delta != 0,
                delta = delta,
                textColor = textColor,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp)
            )
        }
    }
}
