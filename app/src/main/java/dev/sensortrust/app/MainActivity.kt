package dev.sensortrust.app

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import dev.sensortrust.core.SensorSample
import dev.sensortrust.core.SignalAnalyzer
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SensorTrustTheme { SensorDashboard() } }
    }
}

private val Ink = Color(0xFF101217)
private val Panel = Color(0xFF1A1E26)
private val Muted = Color(0xFF9299A7)
private val Accent = Color(0xFF9A88D8)
private val Good = Color(0xFF74C6A0)

@Composable
private fun SensorTrustTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink, surface = Panel, primary = Accent,
        onBackground = Color(0xFFF2F1F5), onSurface = Color(0xFFF2F1F5)
    ), content = content)
}

@Composable
private fun SensorDashboard() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val manager = remember(context) { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val accelerometer = remember(manager) { manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
    val gyroscope = remember(manager) { manager.getDefaultSensor(Sensor.TYPE_GYROSCOPE) }
    var running by remember { mutableStateOf(false) }
    var resumed by remember { mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) }
    var samples by remember { mutableStateOf(emptyList<SensorSample>()) }
    var gyroEvents by remember { mutableIntStateOf(0) }
    var latestGyro by remember { mutableStateOf("—") }
    var sensorError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) resumed = true
            if (event == Lifecycle.Event.ON_PAUSE) resumed = false
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    DisposableEffect(running, resumed, manager, accelerometer, gyroscope) {
        if (!running || !resumed) {
            onDispose { }
        } else if (accelerometer == null) {
            sensorError = "This device does not expose an accelerometer."
            onDispose { }
        } else {
            sensorError = null
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    when (event.sensor.type) {
                        Sensor.TYPE_ACCELEROMETER -> {
                            val values = event.values
                            if (values.size >= 3) {
                                val next = SensorSample(event.timestamp, values[0].toDouble(), values[1].toDouble(), values[2].toDouble())
                                samples = (samples + next).takeLast(300)
                            }
                        }
                        Sensor.TYPE_GYROSCOPE -> {
                            val values = event.values
                            if (values.size >= 3) {
                                gyroEvents++
                                latestGyro = String.format(Locale.US, "%.2f, %.2f, %.2f rad/s", values[0], values[1], values[2])
                            }
                        }
                    }
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            val accelRegistered = manager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_GAME)
            val gyroRegistered = gyroscope?.let { manager.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME) } ?: false
            if (!accelRegistered) sensorError = "Android could not register the accelerometer listener."
            onDispose { manager.unregisterListener(listener) }
        }
    }

    val assessment = remember(samples) { SignalAnalyzer.analyze(samples) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Ink).padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 28.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("SENSORTRUST", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Spacer(Modifier.height(8.dp))
            Text("Sensor integrity,\nmade observable.", fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text("MOTION SENSOR RELIABILITY  /  ANDROID PROTOTYPE", color = Muted, fontSize = 10.sp, letterSpacing = 1.sp)
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("SESSION", when { running && resumed -> "COLLECTING"; running -> "PAUSED"; else -> "IDLE" }, Modifier.weight(1f))
                MetricCard("ACCEL SAMPLES", samples.size.toString(), Modifier.weight(1f))
                MetricCard("GYRO EVENTS", gyroEvents.toString(), Modifier.weight(1f))
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("RELIABILITY INDEX", color = Muted, fontSize = 10.sp, letterSpacing = 1.sp)
                            Text(if (samples.isEmpty()) "--" else assessment.score.toString(), fontSize = 44.sp, fontWeight = FontWeight.SemiBold)
                        }
                        DecisionPill(if (samples.isEmpty()) "WAITING" else assessment.decision.name)
                    }
                    Text("Accelerometer · heuristic score, not a probability", color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.height(16.dp))
                    QualityChart(samples.map { it.magnitude().toFloat() })
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("QUALITY ASSESSMENT", fontWeight = FontWeight.SemiBold)
                    DetailRow("Median interval", assessment.metrics.medianIntervalMillis?.let { String.format(Locale.US, "%.1f ms", it) } ?: "—")
                    DetailRow("Interval jitter", assessment.metrics.intervalJitterPercent?.let { String.format(Locale.US, "%.1f%%", it) } ?: "—")
                    DetailRow("Large gaps", assessment.metrics.largeGapCount.toString())
                    DetailRow("Invalid samples", assessment.metrics.invalidSampleCount.toString())
                    Text(if (samples.isEmpty()) "Start collection to inspect real accelerometer readings." else assessment.explanation, color = Muted, fontSize = 12.sp)
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("HARDWARE", fontWeight = FontWeight.SemiBold)
                    DetailRow("Accelerometer", accelerometer?.name ?: "Unavailable")
                    DetailRow("Gyroscope", gyroscope?.name ?: "Unavailable")
                    Text("Latest gyro: $latestGyro", color = Muted, fontSize = 11.sp)
                    if (sensorError != null) Text(sensorError!!, color = Color(0xFFFF9C91), fontSize = 12.sp)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = {
                    if (running) running = false
                    else { samples = emptyList(); gyroEvents = 0; latestGyro = "—"; running = true }
                }, modifier = Modifier.weight(1f)) { Text(if (running) "Stop collection" else "Start collection") }
                OutlinedButton(onClick = { running = false; samples = emptyList(); gyroEvents = 0; latestGyro = "—" }, modifier = Modifier.weight(1f)) { Text("Reset") }
            }
            Spacer(Modifier.height(4.dp))
            Text("FOREGROUND COLLECTION ONLY · SAMPLES STAY ON DEVICE", color = Muted, fontSize = 9.sp, letterSpacing = 0.7.sp)
        }
        item {
            Text("ENGINE", color = Accent, fontSize = 10.sp, letterSpacing = 1.5.sp)
            Text("Deterministic Kotlin analysis core · no network requests · collection pauses outside foreground", color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable private fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text(label, color = Muted, fontSize = 9.sp, letterSpacing = 0.8.sp)
            Spacer(Modifier.height(5.dp))
            Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable private fun DecisionPill(value: String) {
    Surface(color = if (value == "ACCEPT") Good.copy(alpha = 0.15f) else Accent.copy(alpha = 0.15f), shape = RoundedCornerShape(30.dp)) {
        Text(value, Modifier.padding(horizontal = 12.dp, vertical = 7.dp), color = if (value == "ACCEPT") Good else Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable private fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Muted, fontSize = 12.sp)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable private fun QualityChart(values: List<Float>) {
    Canvas(Modifier.fillMaxWidth().height(90.dp)) {
        if (values.size < 2) return@Canvas
        val min = values.minOrNull() ?: 0f
        val max = values.maxOrNull() ?: 1f
        val range = (max - min).coerceAtLeast(0.001f)
        val points = values.mapIndexed { index, v ->
            Offset(index * size.width / (values.size - 1), size.height - ((v - min) / range) * (size.height * 0.78f) - size.height * 0.1f)
        }
        for (i in 0 until points.lastIndex) drawLine(Accent, points[i], points[i + 1], strokeWidth = 3.dp.toPx())
        points.forEach { drawCircle(Accent, radius = 2.dp.toPx(), center = it) }
    }
}
