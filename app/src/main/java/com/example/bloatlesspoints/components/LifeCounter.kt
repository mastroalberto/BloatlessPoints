package com.example.bloatlesspoints.components

import android.content.Context
import android.content.res.Configuration
import android.graphics.drawable.Icon
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlin.math.sqrt

@Composable
fun LifeCounter() {
    var lifePlayer1 by rememberSaveable { mutableIntStateOf(20) }
    var lifePlayer2 by rememberSaveable { mutableIntStateOf(20) }

    val systemInDarkTheme = isSystemInDarkTheme()
    var lastSystemInDarkTheme by rememberSaveable { mutableStateOf(systemInDarkTheme) }
    var isAmoledMode by rememberSaveable { mutableStateOf(systemInDarkTheme) }

    if (systemInDarkTheme != lastSystemInDarkTheme) {
        lastSystemInDarkTheme = systemInDarkTheme
        isAmoledMode = systemInDarkTheme
    }

    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    fun resetLifeCounters() {
        lifePlayer1 = 20
        lifePlayer2 = 20
    }

    DisposableEffect(Unit) {
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        var lastShakeTIme = 0L
        val shakeThresholdGravity = 2.7f // to check

        val sensorEventListener = object : SensorEventListener {
            override fun onSensorChanged(p0: SensorEvent?) {
                val x = p0?.values[0]
                val y = p0?.values[1]
                val z = p0?.values[2]

                // calculating G force
                val g1 = x?.div(SensorManager.GRAVITY_EARTH)
                val g2 = y?.div(SensorManager.GRAVITY_EARTH)
                val g3 = z?.div(SensorManager.GRAVITY_EARTH)
                // total g force on device:
                val totalGForce = sqrt(g1?.times(g1)?.plus(g2?.times(g2) ?: 0f )?.plus(g3?.times(g3) ?: 0f ) ?: 0f ).toDouble().toFloat()

                if(totalGForce > shakeThresholdGravity) {
                    val currTime = System.currentTimeMillis()
                    if(currTime - lastShakeTIme > 1000) {
                        lastShakeTIme = currTime
                        lifePlayer1 = 20
                        lifePlayer2 = 20
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, acc: Int) {
                if(sensor == accelerometer) {
                   when (acc) {
                       0 -> println("Unreliable")
                       1 -> println("Low reliability")
                       2 -> println("Medium accuracy")
                       3 -> println("High accuracy")
                   }
                }
            }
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

    val backgroundColor = if (isAmoledMode) Color.Black else MaterialTheme.colorScheme.background

    if (isLandscape) {
        Row(
            Modifier
                .fillMaxSize()
                .background(backgroundColor)
        ) {
            PlayerPanel(
                modifier = Modifier
                    .weight(1f),
                life = lifePlayer1,
                onLifeChange = { lifePlayer1 = it },
                isAmoledMode = isAmoledMode
            )
            IconButton(
                onClick = { isAmoledMode = !isAmoledMode },
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .background(
                        color = if (isAmoledMode) Color(0xFF222222) else Color.White,
                        shape = CircleShape
                    )
                    .padding(4.dp)
            ) {
                Icon(
                    imageVector = if (isAmoledMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = "Cambia Tema",
                    tint = if (isAmoledMode) Color.White else Color.Black
                )
            }
            PlayerPanel(
                modifier = Modifier
                    .weight(1f),
                life = lifePlayer2,
                onLifeChange = { lifePlayer2 = it },
                isAmoledMode = isAmoledMode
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
                life = lifePlayer1,
                onLifeChange = { lifePlayer1 = it },
                isAmoledMode = isAmoledMode
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { isAmoledMode = !isAmoledMode },
                    modifier = Modifier
                        .background(
                            color = if (isAmoledMode) Color(0xFF222222) else Color.White,
                            shape = CircleShape
                        )
                        .padding(4.dp)
                ) {
                    Icon(
                        imageVector = if (isAmoledMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = "Cambia Tema",
                        tint = if (isAmoledMode) Color.White else Color.Black
                    )
                }
                IconButton(
                    onClick = { resetLifeCounters() },
                    modifier = Modifier.background(
                        color = if (isAmoledMode) Color(0xFF222222) else Color.White,
                        shape = CircleShape
                    )
                        .padding(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Autorenew,
                        contentDescription = "Reset life counters",
                        tint = if (isAmoledMode) Color.White else Color.Black,
                    )
                }
            }
            PlayerPanel(
                modifier = Modifier
                    .weight(1f),
                life = lifePlayer2,
                onLifeChange = { lifePlayer2 = it },
                isAmoledMode = isAmoledMode
            )
        }
    }
}
