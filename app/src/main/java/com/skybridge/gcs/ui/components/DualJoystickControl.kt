package com.skybridge.gcs.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skybridge.gcs.ui.theme.SkyBridgeColors
import com.skybridge.gcs.ui.viewmodel.JoystickValue
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sqrt

@Composable
fun DualJoystickControl(
    title: String,
    joystickValue: JoystickValue,
    onJoystickChange: (Float, Float) -> Unit,
    isActive: Boolean = false,
    axisXLabel: String = "",
    axisYLabel: String = "",
    modifier: Modifier = Modifier
) {
    var localX by remember { mutableStateOf(0f) }
    var localY by remember { mutableStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var canvasWidthPx by remember { mutableStateOf(300f) }
    var canvasHeightPx by remember { mutableStateOf(200f) }

    val animatedX by animateFloatAsState(
        targetValue = if (!isDragging) 0f else localX,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 300f),
        label = "joystickX"
    )
    val animatedY by animateFloatAsState(
        targetValue = if (!isDragging) 0f else localY,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 300f),
        label = "joystickY"
    )

    LaunchedEffect(joystickValue) {
        if (!isDragging) {
            localX = joystickValue.x
            localY = joystickValue.y
        }
    }

    val accentColor = if (isActive) SkyBridgeColors.Primary else SkyBridgeColors.JoystickBorder
    val thumbColor = if (isActive) SkyBridgeColors.JoystickThumb else SkyBridgeColors.JoystickThumb.copy(alpha = 0.7f)

    Column(
        modifier = modifier
            .background(
                if (isActive) SkyBridgeColors.Surface.copy(alpha = 0.9f) else SkyBridgeColors.Surface,
                RoundedCornerShape(12.dp)
            )
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // En-tête: titre + indicateur actif
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 10.sp
                ),
                color = if (isActive) SkyBridgeColors.Primary else SkyBridgeColors.OnSurface.copy(alpha = 0.6f)
            )
            if (isActive) {
                Text(
                    text = "ACTIF",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                    color = SkyBridgeColors.Success
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Zone joystick avec labels des axes
        Box(modifier = Modifier.fillMaxSize()) {
            // Label axe Y (haut)
            if (axisYLabel.isNotEmpty()) {
                Text(
                    text = "▲ $axisYLabel",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = SkyBridgeColors.OnSurface.copy(alpha = 0.4f),
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { size ->
                        canvasWidthPx = size.width.toFloat()
                        canvasHeightPx = size.height.toFloat()
                    }
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { isDragging = true },
                            onDragEnd = {
                                isDragging = false
                                localX = 0f
                                localY = 0f
                                onJoystickChange(0f, 0f)
                            },
                            onDragCancel = {
                                isDragging = false
                                localX = 0f
                                localY = 0f
                                onJoystickChange(0f, 0f)
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                val radius = min(canvasWidthPx, canvasHeightPx) / 2f
                                val sensitivity = radius.coerceAtLeast(80f)
                                val newX = (localX + dragAmount.x / sensitivity).coerceIn(-1f, 1f)
                                // Y inversé: drag vers le haut = valeur positive
                                val newY = (localY - dragAmount.y / sensitivity).coerceIn(-1f, 1f)
                                localX = newX
                                localY = newY
                                onJoystickChange(newX, newY)
                            }
                        )
                    }
            ) {
                val centerX = size.width / 2
                val centerY = size.height / 2
                val radius = min(centerX, centerY) - 16f
                val thumbRadius = (radius * 0.22f).coerceIn(18f, 32f)

                // Cercle de fond
                drawCircle(
                    color = SkyBridgeColors.JoystickBackground,
                    radius = radius,
                    center = Offset(centerX, centerY)
                )

                // Cercles de graduation (25%, 50%, 75%)
                for (factor in listOf(0.33f, 0.66f, 1f)) {
                    drawCircle(
                        color = accentColor.copy(alpha = if (factor == 1f) 0.5f else 0.15f),
                        radius = radius * factor,
                        center = Offset(centerX, centerY),
                        style = Stroke(width = if (factor == 1f) 2.5f else 1f)
                    )
                }

                // Croix de centrage
                val crossLen = radius * 0.15f
                for (i in -1..1 step 2) {
                    drawLine(
                        color = accentColor.copy(alpha = 0.35f),
                        start = Offset(centerX + i * crossLen, centerY),
                        end = Offset(centerX - i * crossLen, centerY),
                        strokeWidth = 1.5f
                    )
                    drawLine(
                        color = accentColor.copy(alpha = 0.35f),
                        start = Offset(centerX, centerY + i * crossLen),
                        end = Offset(centerX, centerY - i * crossLen),
                        strokeWidth = 1.5f
                    )
                }

                // Position du thumb: Y inversé visuellement (drag haut = thumb haut)
                val thumbX = centerX + (animatedX * radius * 0.8f)
                val thumbY = centerY - (animatedY * radius * 0.8f)

                // Ligne de direction depuis le centre
                val magnitude = sqrt(animatedX * animatedX + animatedY * animatedY)
                if (magnitude > 0.05f) {
                    drawLine(
                        color = accentColor.copy(alpha = 0.5f),
                        start = Offset(centerX, centerY),
                        end = Offset(thumbX, thumbY),
                        strokeWidth = 2.5f,
                        cap = StrokeCap.Round
                    )
                }

                // Ombre du thumb
                drawCircle(
                    color = Color.Black.copy(alpha = 0.3f),
                    radius = thumbRadius + 3f,
                    center = Offset(thumbX + 2f, thumbY + 2f)
                )

                // Thumb principal
                drawCircle(
                    color = thumbColor,
                    radius = thumbRadius,
                    center = Offset(thumbX, thumbY)
                )

                // Anneau du thumb
                drawCircle(
                    color = accentColor,
                    radius = thumbRadius,
                    center = Offset(thumbX, thumbY),
                    style = Stroke(width = 2f)
                )

                // Point central du thumb
                drawCircle(
                    color = accentColor.copy(alpha = 0.6f),
                    radius = thumbRadius * 0.25f,
                    center = Offset(thumbX, thumbY)
                )
            }

            // Label axe Y (bas)
            if (axisYLabel.isNotEmpty()) {
                Text(
                    text = "▼",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = SkyBridgeColors.OnSurface.copy(alpha = 0.3f),
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }

            // Label axe X (gauche/droite)
            if (axisXLabel.isNotEmpty()) {
                Text(
                    text = "◀",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = SkyBridgeColors.OnSurface.copy(alpha = 0.3f),
                    modifier = Modifier.align(Alignment.CenterStart)
                )
                Text(
                    text = "▶ $axisXLabel",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = SkyBridgeColors.OnSurface.copy(alpha = 0.3f),
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
            }
        }

        // Valeurs numériques
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Text(
                text = "X: ${String.format("%.2f", localX)}",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = SkyBridgeColors.OnSurface.copy(alpha = 0.6f)
            )
            Text(
                text = "Y: ${String.format("%.2f", localY)}",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = SkyBridgeColors.OnSurface.copy(alpha = 0.6f)
            )
        }
    }
}