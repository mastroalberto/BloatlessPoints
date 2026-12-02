package com.example.bloatlesspoints.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.example.bloatlesspoints.LifeCounterViewModel
import com.example.bloatlesspoints.R

@Composable
fun ModifyBaseLifePointsDialog(
    currentBaseLife: Int,
    isAmoledMode: Boolean,
    onDismissRequest: () -> Unit,
    onConfirmation: (Int) -> Unit,
    onResetToDefault: () -> Unit,
) {
    var text by remember { mutableStateOf(currentBaseLife.toString()) }

    val containerColor = if (isAmoledMode) Color(0xFF1A1A1A) else Color.White
    val contentColor = if (isAmoledMode) Color.White else Color.Black

    AlertDialog(
        containerColor = containerColor,
        iconContentColor = contentColor,
        titleContentColor = contentColor,
        textContentColor = contentColor,
        icon = {
            Icon(
                Icons.Default.Edit,
                contentDescription = stringResource(R.string.modify_base_lifepoints)
            )
        },
        title = { Text(stringResource(R.string.modify_base_lifepoints))},
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { newValue ->
                    if (newValue.all { it.isDigit() }) {
                        text = newValue
                    }
                },
                label = { Text(stringResource(R.string.life_points)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = contentColor,
                    unfocusedTextColor = contentColor,
                    focusedLabelColor = contentColor,
                    unfocusedLabelColor = contentColor.copy(alpha = 0.7f),
                    cursorColor = contentColor,
                    focusedBorderColor = contentColor,
                    unfocusedBorderColor = contentColor.copy(alpha = 0.5f)
                )
            )
        },
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(
                onClick = {
                    val newLife = text.toIntOrNull() ?: currentBaseLife
                    if (newLife > 0) onConfirmation(newLife)
                }
            ) {
                Text(
                    stringResource(R.string.action_confirm),
                    color = contentColor
                )
            }
        },
        dismissButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(
                    onClick = onResetToDefault,
                ) {
                    Text(
                        stringResource(R.string.default_val, LifeCounterViewModel.DEFAULT_LIFE),
                        color = contentColor
                    )
                }
                TextButton(onClick = onDismissRequest) {
                    Text(
                        stringResource(R.string.action_cancel),
                        color = contentColor
                    )
                }
            }
        }
    )
}
