package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.prayer.CompassSensorObserver
import com.example.prayer.QiblaHelper
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblaCompassDialog(
    cityName: String,
    latitude: Double,
    longitude: Double,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var deviceAzimuth by remember { mutableFloatStateOf(0f) }
    val observer = remember(context) {
        CompassSensorObserver(context) { azimuth ->
            deviceAzimuth = azimuth
        }
    }

    DisposableEffect(observer) {
        observer.start()
        onDispose { observer.stop() }
    }

    val qiblaBearing = remember(latitude, longitude) {
        QiblaHelper.calculateQiblaBearing(latitude, longitude)
    }
    val needleAngle = (qiblaBearing - deviceAzimuth + 360f) % 360f
    val animatedNeedle by animateFloatAsState(
        targetValue = needleAngle,
        animationSpec = tween(durationMillis = 180),
        label = "qibla_needle"
    )
    val diffFromTop = minOf(needleAngle, 360f - needleAngle)
    val isAligned = diffFromTop <= 6f

    val primaryColor = MaterialTheme.colorScheme.primary
    val goldColor = MaterialTheme.colorScheme.secondary
    val outlineColor = MaterialTheme.colorScheme.outline
    val surfaceColor = MaterialTheme.colorScheme.surfaceVariant

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Explore,
                            contentDescription = null,
                            tint = goldColor
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "Kompas Arah Kiblat",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("qibla_close_button")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Tutup kompas kiblat")
                    }
                }

                Text(
                    text = "$cityName • ${qiblaBearing.roundToInt()}° dari Utara",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(20.dp))

                Box(
                    modifier = Modifier.size(220.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(210.dp)) {
                        val radius = size.minDimension / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)

                        drawCircle(
                            color = surfaceColor,
                            radius = radius,
                            center = center
                        )
                        drawCircle(
                            color = if (isAligned) primaryColor else outlineColor,
                            radius = radius,
                            center = center,
                            style = Stroke(width = if (isAligned) 5f else 3f)
                        )

                        // Compass tick marks
                        for (deg in 0 until 360 step 15) {
                            val rad = Math.toRadians(deg.toDouble())
                            val inner = if (deg % 90 == 0) radius * 0.80f else radius * 0.88f
                            val start = Offset(
                                center.x + (inner * cos(rad)).toFloat(),
                                center.y + (inner * sin(rad)).toFloat()
                            )
                            val end = Offset(
                                center.x + (radius * 0.96f * cos(rad)).toFloat(),
                                center.y + (radius * 0.96f * sin(rad)).toFloat()
                            )
                            drawLine(
                                color = if (deg % 90 == 0) goldColor else outlineColor,
                                start = start,
                                end = end,
                                strokeWidth = if (deg % 90 == 0) 4f else 2f
                            )
                        }

                        // Rotating Qibla Pointer
                        rotate(degrees = animatedNeedle, pivot = center) {
                            val tip = Offset(center.x, center.y - radius * 0.72f)
                            val left = Offset(center.x - 16f, center.y + 12f)
                            val right = Offset(center.x + 16f, center.y + 12f)
                            val path = Path().apply {
                                moveTo(tip.x, tip.y)
                                lineTo(left.x, left.y)
                                lineTo(center.x, center.y - 6f)
                                lineTo(right.x, right.y)
                                close()
                            }
                            drawPath(
                                path = path,
                                color = if (isAligned) primaryColor else goldColor
                            )
                        }

                        drawCircle(
                            color = Color.White,
                            radius = 8f,
                            center = center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isAligned) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Text(
                        text = when {
                            !observer.hasCompassSensor ->
                                "Sensor kompas tidak terdeteksi. Arahkan bagian atas perangkat ke ${qiblaBearing.roundToInt()}° (Barat Laut)."
                            isAligned ->
                                "Sudah Tepat Menghadap Kiblat!"
                            else ->
                                "Putar perangkat ${abs(diffFromTop).roundToInt()}° untuk sejajar dengan Ka'bah."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isAligned) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}
