package dev.sensortrust.app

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
import dev.sensortrust.core.Decision
import dev.sensortrust.core.SensorSample
import dev.sensortrust.core.SignalAnalyzer
import kotlinx.coroutines.delay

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
    var running by remember { mutableStateOf(false) }
    var tick by remember { mutableIntStateOf(0) }
    var samples by remember { mutableStateOf(emptyList<SensorSample>()) }
    LaunchedEffect(running) {
        while (running) {
            tick++
            samples = (0 until tick.coerceAtMost(60)).map { i ->
                val t = i * 20L
                SensorSample(t * 1_000_000L, 0.12 + kotlin.math.sin(i / 4.0) * 0.02, 0.18, 9.78)
            }
            delay(250)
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
                MetricCard("SESSION", if (running) "LIVE DEMO" else "IDLE", Modifier.weight(1f))
                MetricCard("SAMPLES", samples.size.toString(), Modifier.weight(1f))
                MetricCard("SENSORS", "SIMULATED", Modifier.weight(1f))
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("RELIABILITY INDEX", color = Muted, fontSize = 10.sp, letterSpacing = 1.sp)
                            Text(if (samples.isEmpty()) "--" else "${assessment.score}", fontSize = 44.sp, fontWeight = FontWeight.SemiBold)
                        }
                        DecisionPill(if (samples.isEmpty()) "WAITING" else assessment.decision.name)
                    }
                    Text("Heuristic score · not a probability", color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.height(16.dp))
                    QualityChart(samples.map { it.magnitude().toFloat() })
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("QUALITY ASSESSMENT", fontWeight = FontWeight.SemiBold)
                    DetailRow("Median interval", assessment.metrics.medianIntervalMillis?.let { "${"%.1f".format(it)} ms" } ?: "—")
                    DetailRow("Interval jitter", assessment.metrics.intervalJitterPercent?.let { "${"%.1f".format(it)}%" } ?: "—")
                    DetailRow("Large gaps", assessment.metrics.largeGapCount.toString())
                    DetailRow("Invalid samples", assessment.metrics.invalidSampleCount.toString())
                    Text(if (samples.isEmpty()) "Start the demo stream to inspect the analysis pipeline." else assessment.explanation, color = Muted, fontSize = 12.sp)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { running = !running; if (!running) { tick = 0; samples = emptyList() } }, modifier = Modifier.weight(1f)) {
                    Text(if (running) "Stop demo" else "Run demo")
                }
                OutlinedButton(onClick = { running = false; tick = 0; samples = emptyList() }, modifier = Modifier.weight(1f)) { Text("Reset") }
            }
            Spacer(Modifier.height(4.dp))
            Text("DEMO DATA ONLY · LIVE DEVICE SENSOR ACQUISITION IS NOT YET CONNECTED", color = Muted, fontSize = 9.sp, letterSpacing = 0.7.sp)
        }
        item {
            Text("ENGINE", color = Accent, fontSize = 10.sp, letterSpacing = 1.5.sp)
            Text("Deterministic Kotlin analysis core · local-only prototype · no network requests", color = Muted, fontSize = 11.sp)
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
