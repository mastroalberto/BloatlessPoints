package com.example.bloatlesspoints.components

import android.content.Context
import android.content.res.Configuration
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bloatlesspoints.LifeCounterViewModel
import com.example.bloatlesspoints.R
import kotlin.math.sqrt

@Composable
fun LifeCounter(viewModel: LifeCounterViewModel = viewModel()) {

    val systemInDarkTheme = isSystemInDarkTheme()
    var lastSystemInDarkTheme by rememberSaveable { mutableStateOf(systemInDarkTheme) }

    if (systemInDarkTheme != lastSystemInDarkTheme) {
        lastSystemInDarkTheme = systemInDarkTheme
        viewModel.updateAmoledMode(systemInDarkTheme)
    }

    val context = LocalContext.current
    val sensorManager =
        remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    DisposableEffect(Unit) {
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        var lastShakeTime = 0L
        val shakeThresholdGravity = 2.7f

        val sensorEventListener = object : SensorEventListener {
            override fun onSensorChanged(p0: SensorEvent?) {
                val x = p0?.values?.get(0) ?: return
                val y = p0.values[1]
                val z = p0.values[2]

                val gX = x / SensorManager.GRAVITY_EARTH
                val gY = y / SensorManager.GRAVITY_EARTH
                val gZ = z / SensorManager.GRAVITY_EARTH
                val totalGForce = sqrt(gX * gX + gY * gY + gZ * gZ)

                if (totalGForce > shakeThresholdGravity) {
                    val currTime = System.currentTimeMillis()
                    if (currTime - lastShakeTime > 1000) {
                        lastShakeTime = currTime
                        viewModel.resetLifeCounters()
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, acc: Int) {}
        }
        sensorManager.registerListener(
            sensorEventListener,
            accelerometer,
            SensorManager.SENSOR_DELAY_UI
        )
        onDispose {
            sensorManager.unregisterListener(sensorEventListener)
        }
    }

    val backgroundColor =
        if (viewModel.isAmoledMode) Color.Black else MaterialTheme.colorScheme.background
    val buttonBackground = if (viewModel.isAmoledMode) Color(0xFF222222) else Color.White
    val buttonTint = if (viewModel.isAmoledMode) Color.White else Color.Black

    if (viewModel.showDialog) {
        ModifyBaseLifePointsDialog(
            currentBaseLife = viewModel.baseLife,
            isAmoledMode = viewModel.isAmoledMode,
            onDismissRequest = { viewModel.dismissDialog() },
            onConfirmation = { newLife -> viewModel.updateBaseLife(newLife) },
            onResetToDefault = { viewModel.resetToDefault() }
        )
    }

    if (isLandscape) {
        Row(
            Modifier
                .fillMaxSize()
                .background(backgroundColor)
        ) {
            PlayerPanel(
                modifier = Modifier.weight(1f),
                life = viewModel.lifePlayer1,
                onLifeChange = { viewModel.updateLifePlayer1(it) },
                isAmoledMode = viewModel.isAmoledMode,
            )
            Column(
                modifier = Modifier.align(Alignment.CenterVertically),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconButton(
                    onClick = { viewModel.toggleAmoledMode() },
                    modifier = Modifier
                        .background(color = buttonBackground, shape = CircleShape)
                        .padding(4.dp)
                ) {
                    Icon(
                        imageVector = if (viewModel.isAmoledMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = stringResource(R.string.cd_change_theme),
                        tint = buttonTint
                    )
                }
                IconButton(
                    onClick = { viewModel.resetLifeCounters() },
                    modifier = Modifier
                        .background(color = buttonBackground, shape = CircleShape)
                        .padding(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Autorenew,
                        contentDescription = stringResource(R.string.cd_reset),
                        tint = buttonTint
                    )
                }
                IconButton(
                    onClick = { viewModel.openDialog() },
                    modifier = Modifier
                        .background(color = buttonBackground, shape = CircleShape)
                        .padding(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.modify_lifepoints),
                        tint = buttonTint
                    )
                }
            }
            PlayerPanel(
                modifier = Modifier.weight(1f),
                life = viewModel.lifePlayer2,
                onLifeChange = { viewModel.updateLifePlayer2(it) },
                isAmoledMode = viewModel.isAmoledMode,
            )
        }
    } else {
        Column(
            Modifier
                .fillMaxSize()
                .background(backgroundColor)
        ) {
            PlayerPanel(
                modifier = Modifier
                    .weight(1f)
                    .rotate(180f),
                life = viewModel.lifePlayer1,
                onLifeChange = { viewModel.updateLifePlayer1(it) },
                isAmoledMode = viewModel.isAmoledMode
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.toggleAmoledMode() },
                    modifier = Modifier
                        .background(color = buttonBackground, shape = CircleShape)
                        .padding(4.dp)
                ) {
                    Icon(
                        imageVector = if (viewModel.isAmoledMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = stringResource(R.string.cd_change_theme),
                        tint = buttonTint
                    )
                }
                IconButton(
                    onClick = { viewModel.resetLifeCounters() },
                    modifier = Modifier
                        .background(color = buttonBackground, shape = CircleShape)
                        .padding(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Autorenew,
                        contentDescription = stringResource(R.string.cd_reset),
                        tint = buttonTint
                    )
                }
                IconButton(
                    onClick = { viewModel.openDialog() },
                    modifier = Modifier
                        .background(color = buttonBackground, shape = CircleShape)
                        .padding(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.modify_lifepoints),
                        tint = buttonTint
                    )
                }
            }
            PlayerPanel(
                modifier = Modifier
                    .weight(1f),
                life = viewModel.lifePlayer2,
                onLifeChange = { viewModel.updateLifePlayer2(it) },
                isAmoledMode = viewModel.isAmoledMode,
            )
        }
    }
}
