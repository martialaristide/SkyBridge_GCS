package com.skybridge.gcs.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skybridge.gcs.ui.theme.SkyBridgeColors
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun AttitudeIndicator(
    pitch: Double,
    roll: Double,
    heading: Double,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(Color(0xFF0A0A12))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val radius = min(cx, cy) - 3f

            // Décalage vertical du à l'assiette longitudinale (pitch)
            // 2.5px par degré dans les limites du rayon
            val pitchPx = (pitch * 2.5f).toFloat().coerceIn(-radius * 0.8f, radius * 0.8f)

            // === Éléments dynamiques (tournent avec le roll) ===
            rotate(degrees = -roll.toFloat(), pivot = Offset(cx, cy)) {
                // translate(top = pitchPx) déplace l'horizon vers le bas quand pitchPx > 0
                translate(top = pitchPx) {
                    // Ciel (au-dessus de l'horizon, qui est à cy dans ce système de coords)
                    drawRect(
                        color = Color(0xFF1B3A6B),
                        topLeft = Offset(cx - radius * 2, cy - radius * 4),
                        size = Size(radius * 4, radius * 4)
                    )
                    // Sol (en dessous de l'horizon)
                    drawRect(
                        color = Color(0xFF5C3317),
                        topLeft = Offset(cx - radius * 2, cy),
                        size = Size(radius * 4, radius * 4)
                    )
                    // Ligne d'horizon
                    drawLine(
                        color = Color.White.copy(alpha = 0.9f),
                        start = Offset(cx - radius * 1.6f, cy),
                        end = Offset(cx + radius * 1.6f, cy),
                        strokeWidth = 2f
                    )
                    // Graduation de tangage (pitch ladder)
                    for (deg in listOf(-30, -20, -10, 10, 20, 30)) {
                        val yOff = cy - (deg * 2.5f)
                        val halfW = if (deg % 20 == 0) radius * 0.32f else radius * 0.18f
                        drawLine(
                            color = Color.White.copy(alpha = 0.55f),
                            start = Offset(cx - halfW, yOff),
                            end = Offset(cx + halfW, yOff),
                            strokeWidth = 1.5f
                        )
                    }
                }
            }

            // === Masque circulaire pour couper les débordements ===
            val maskPath = Path().apply {
                addRect(Rect(0f, 0f, size.width, size.height))
                addOval(Rect(center = Offset(cx, cy), radius = radius - 1f))
                fillType = PathFillType.EvenOdd
            }
            drawPath(maskPath, color = Color(0xFF0A0A12))

            // Cercle de bord
            drawCircle(
                color = SkyBridgeColors.JoystickBorder,
                radius = radius,
                center = Offset(cx, cy),
                style = Stroke(width = 2f)
            )

            // === Arc de roll (fixe en haut) ===
            val rollArcR = radius * 0.86f
            for (deg in listOf(-60f, -45f, -30f, -20f, -10f, 10f, 20f, 30f, 45f, 60f)) {
                val rad = Math.toRadians((deg - 90.0))
                val tickLen = if (deg % 30 == 0f) 9f else 5f
                val ox = cx + rollArcR * cos(rad).toFloat()
                val oy = cy + rollArcR * sin(rad).toFloat()
                val ix = cx + (rollArcR - tickLen) * cos(rad).toFloat()
                val iy = cy + (rollArcR - tickLen) * sin(rad).toFloat()
                drawLine(Color.White.copy(alpha = 0.45f), Offset(ox, oy), Offset(ix, iy), 1.5f)
            }

            // Triangle indicateur de roll (tourne)
            rotate(degrees = -roll.toFloat(), pivot = Offset(cx, cy)) {
                val tipY = cy - rollArcR + 3f
                val triPath = Path().apply {
                    moveTo(cx, tipY)
                    lineTo(cx - 5f, tipY + 9f)
                    lineTo(cx + 5f, tipY + 9f)
                    close()
                }
                drawPath(triPath, color = Color.White)
            }

            // === Symbole avion fixe (ne tourne jamais) ===
            val wingLen = radius * 0.38f
            val wy = cy
            drawLine(Color(0xFFFFD700), Offset(cx - wingLen, wy), Offset(cx - radius * 0.1f, wy), 4f)
            drawLine(Color(0xFFFFD700), Offset(cx + radius * 0.1f, wy), Offset(cx + wingLen, wy), 4f)
            drawLine(Color(0xFFFFD700), Offset(cx - radius * 0.1f, wy - 3f), Offset(cx + radius * 0.1f, wy - 3f), 4f)
            drawCircle(Color(0xFFFFD700), 3f, Offset(cx, wy))
        }

        // Valeurs P et R superposées en bas
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AttVal("P", "${String.format("%.1f", pitch)}°")
            AttVal("R", "${String.format("%.1f", roll)}°")
        }
    }
}

@Composable
private fun AttVal(label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(3.dp))
            .padding(horizontal = 4.dp, vertical = 1.dp)
    ) {
        Text(label, style = TextStyle(fontSize = 8.sp, color = SkyBridgeColors.OnSurface.copy(alpha = 0.5f)))
        Spacer(Modifier.width(2.dp))
        Text(value, style = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White))
    }
}