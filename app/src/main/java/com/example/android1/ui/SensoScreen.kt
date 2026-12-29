
package com.example.android1.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@Composable
fun SensorScreen(onBack: () -> Unit) {
    val context = LocalContext.current

    var x by remember { mutableFloatStateOf(0f) }
    var y by remember { mutableFloatStateOf(0f) }
    var z by remember { mutableFloatStateOf(0f) }
    var available by remember { mutableStateOf(true) }

    DisposableEffect(context) {
        val manager =
            context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

        val sensor = manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        available = sensor != null

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                x = event.values[0]
                y = event.values[1]
                z = event.values[2]
            }

            override fun onAccuracyChanged(
                sensor: Sensor?,
                accuracy: Int
            ) = Unit
        }

        if (sensor != null) {
            manager.registerListener(
                listener,
                sensor,
                SensorManager.SENSOR_DELAY_UI
            )
        }

        onDispose {
            manager.unregisterListener(listener)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            "Accelerometer",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Live readings from the device's motion sensor.")

        if (!available) {
            Text(
                "This device does not have an accelerometer.",
                color = MaterialTheme.colorScheme.error
            )
        } else {
            SensorValue("X axis", x)
            SensorValue("Y axis", y)
            SensorValue("Z axis", z)

            Text(
                "Values are measured in m/s².",
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(Modifier.weight(1f))

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back to gallery")
        }
    }
}

@Composable
private fun SensorValue(label: String, value: Float) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                label,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                "${(value * 100).roundToInt() / 100f} m/s²",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
