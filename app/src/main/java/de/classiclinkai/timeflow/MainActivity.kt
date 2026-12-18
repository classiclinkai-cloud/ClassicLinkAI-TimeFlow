package de.classiclinkai.timeflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.Locale

private val Navy = Color(0xFF0D1524)
private val Panel = Color(0xFF172338)
private val Gold = Color(0xFFD6AE68)
private val Muted = Color(0xFF9BAAC0)
private val Cream = Color(0xFFF4EBDD)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TimeFlowApp() }
    }
}

@Composable
private fun TimeFlowApp() {
    var selectedMinutes by remember { mutableIntStateOf(25) }
    var customMinutes by remember { mutableStateOf("25") }
    var remainingSeconds by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }
    var focusMode by remember { mutableStateOf(true) }
    var endAt by remember { mutableStateOf(0L) }

    LaunchedEffect(running, endAt) {
        while (running) {
            val left = ((endAt - System.currentTimeMillis()) / 1000L).toInt()
            remainingSeconds = left.coerceAtLeast(0)
            if (left <= 0) {
                running = false
                remainingSeconds = 0
                break
            }
            delay(250)
        }
    }

    val totalSeconds = (selectedMinutes * 60).coerceAtLeast(1)
    val progress = (remainingSeconds.toFloat() / totalSeconds).coerceIn(0f, 1f)

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Gold,
            background = Navy,
            surface = Panel,
            onPrimary = Navy,
            onBackground = Cream,
            onSurface = Cream
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Navy) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(42.dp).background(Gold, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("⌛", fontSize = 23.sp, color = Navy)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("CLASSICLINK AI", color = Cream, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                        Text("TIMEFLOW", color = Muted, fontSize = 10.sp, letterSpacing = 2.8.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    Text("PREMIUM", color = Gold, fontSize = 10.sp, letterSpacing = 1.5.sp)
                }

                Spacer(Modifier.height(34.dp))
                Text(
                    if (focusMode) "FOKUS AUF DAS WESENTLICHE" else "DEIN ZEITMANAGER",
                    color = Muted, fontSize = 11.sp, letterSpacing = 2.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                Text(formatTime(remainingSeconds), color = Gold, fontSize = 48.sp, fontWeight = FontWeight.Light, letterSpacing = 2.sp)
                Text(if (running) "ZEIT LÄUFT" else if (remainingSeconds == 0) "ZEIT ABGELAUFEN" else "BEREIT", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)

                Spacer(Modifier.height(18.dp))
                Hourglass(progress = progress, running = running, modifier = Modifier.size(width = 220.dp, height = 270.dp))
                Spacer(Modifier.height(18.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    TimePreset("5 MIN", selectedMinutes == 5) { setTimer(5) { selectedMinutes = it; remainingSeconds = it * 60; running = false } }
                    TimePreset("15 MIN", selectedMinutes == 15) { setTimer(15) { selectedMinutes = it; remainingSeconds = it * 60; running = false } }
                    TimePreset("25 MIN", selectedMinutes == 25) { setTimer(25) { selectedMinutes = it; remainingSeconds = it * 60; running = false } }
                    TimePreset("45 MIN", selectedMinutes == 45) { setTimer(45) { selectedMinutes = it; remainingSeconds = it * 60; running = false } }
                }

                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Fokusmodus", color = Cream, fontWeight = FontWeight.SemiBold)
                        Text("Konzentriert an einer Aufgabe arbeiten", color = Muted, fontSize = 11.sp)
                    }
                    Switch(checked = focusMode, onCheckedChange = { focusMode = it }, colors = SwitchDefaults.colors(checkedThumbColor = Navy, checkedTrackColor = Gold))
                }

                Spacer(Modifier.height(16.dp))
                Text("EIGENE ZEIT EINSTELLEN", color = Muted, fontSize = 10.sp, letterSpacing = 1.8.sp)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    OutlinedTextField(
                        value = customMinutes,
                        onValueChange = { value -> customMinutes = value.filter(Char::isDigit).take(3) },
                        modifier = Modifier.width(112.dp),
                        singleLine = true,
                        label = { Text("Minuten") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Gold, unfocusedBorderColor = Muted,
                            focusedLabelColor = Gold, unfocusedLabelColor = Muted,
                            focusedTextColor = Cream, unfocusedTextColor = Cream
                        )
                    )
                    Spacer(Modifier.width(10.dp))
                    Button(
                        onClick = {
                            val mins = customMinutes.toIntOrNull()?.coerceIn(1, 180) ?: 25
                            selectedMinutes = mins
                            remainingSeconds = mins * 60
                            running = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Navy)
                    ) { Text("ÜBERNEHMEN", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                }

                Spacer(Modifier.height(22.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = {
                            if (running) {
                                running = false
                            } else if (remainingSeconds > 0) {
                                endAt = System.currentTimeMillis() + remainingSeconds * 1000L
                                running = true
                            } else {
                                remainingSeconds = totalSeconds
                                endAt = System.currentTimeMillis() + totalSeconds * 1000L
                                running = true
                            }
                        },
                        modifier = Modifier.weight(1f).height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Navy)
                    ) {
                        Icon(if (running) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (running) "PAUSE" else "START", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    }
                    OutlinedButton(
                        onClick = { running = false; remainingSeconds = totalSeconds },
                        modifier = Modifier.height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Muted),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Cream)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Zurücksetzen")
                        Spacer(Modifier.width(5.dp))
                        Text("RESET")
                    }
                }

                Spacer(Modifier.height(26.dp))
                Text("Jede Minute zählt.", color = Cream, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(5.dp))
                Text("CLASSICLINK AI  ·  SMART TIME MANAGEMENT", color = Muted, fontSize = 9.sp, letterSpacing = 1.4.sp)
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

private fun setTimer(minutes: Int, update: (Int) -> Unit) = update(minutes)

@Composable
private fun TimePreset(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(if (selected) Gold.copy(alpha = 0.16f) else Panel, RoundedCornerShape(12.dp))
            .border(1.dp, if (selected) Gold else Panel, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp)
    ) {
        Text(label, color = if (selected) Gold else Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun Hourglass(progress: Float, running: Boolean, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "sand")
    val drift by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Restart),
        label = "sandDrift"
    )
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val top = h * 0.07f
        val bottom = h * 0.93f
        val neckY = h * 0.50f
        val half = w * 0.34f
        val neck = w * 0.045f

        // Metallic frame and glass outline
        drawLine(Gold, Offset(cx - half - 8, top), Offset(cx + half + 8, top), 7f)
        drawLine(Gold, Offset(cx - half - 8, bottom), Offset(cx + half + 8, bottom), 7f)
        val outline = Path().apply {
            moveTo(cx - half, top + 5)
            cubicTo(cx - half, h * 0.27f, cx - neck, h * 0.35f, cx - neck, neckY)
            cubicTo(cx - neck, h * 0.65f, cx - half, h * 0.73f, cx - half, bottom - 5)
            lineTo(cx + half, bottom - 5)
            cubicTo(cx + half, h * 0.73f, cx + neck, h * 0.65f, cx + neck, neckY)
            cubicTo(cx + neck, h * 0.35f, cx + half, h * 0.27f, cx + half, top + 5)
            close()
        }
        drawPath(outline, Color(0xFFB7C2D1).copy(alpha = 0.8f), style = Stroke(width = 3f))

        val topSandHeight = h * 0.30f * progress
        val topSand = Path().apply {
            moveTo(cx - half * 0.82f, top + 13)
            lineTo(cx + half * 0.82f, top + 13)
            lineTo(cx + neck, top + 13 + topSandHeight)
            lineTo(cx - neck, top + 13 + topSandHeight)
            close()
        }
        drawPath(topSand, Gold)

        val lowerAmount = 1f - progress
        val lowerY = bottom - 13 - h * 0.27f * lowerAmount
        val lowerSand = Path().apply {
            moveTo(cx - half * 0.82f, bottom - 13)
            lineTo(cx + half * 0.82f, bottom - 13)
            lineTo(cx + neck, lowerY)
            lineTo(cx - neck, lowerY)
            close()
        }
        drawPath(lowerSand, Gold)

        if (running && progress > 0f) {
            drawLine(Gold, Offset(cx, neckY - 2), Offset(cx, neckY + 36), 3f)
            val particleY = neckY + 8 + drift * 24f
            drawCircle(Gold, radius = 2.8f, center = Offset(cx + (drift - 0.5f) * 5f, particleY))
        }
        drawCircle(Cream.copy(alpha = 0.7f), radius = 2f, center = Offset(cx - half * 0.55f, top + 35))
        drawCircle(Cream.copy(alpha = 0.5f), radius = 1.5f, center = Offset(cx + half * 0.48f, bottom - 25))
    }
}

private fun formatTime(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    return String.format(Locale.getDefault(), "%02d:%02d", safe / 60, safe % 60)
}
