package com.skybridge.gcs.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skybridge.gcs.ui.theme.SkyBridgeColors

@Composable
fun VideoFeedView(
    isRecording: Boolean,
    isConnected: Boolean = false,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "video")
    val recAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "recAlpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0A), RoundedCornerShape(8.dp))
    ) {
        // Fond du flux vidéo
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (!isConnected) {
                // État NO SIGNAL
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.VideocamOff,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = SkyBridgeColors.OnSurface.copy(alpha = 0.25f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "PAS DE SIGNAL",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = SkyBridgeColors.OnSurface.copy(alpha = 0.3f)
                    )
                }
            } else {
                // Placeholder flux vidéo actif (sera remplacé par SurfaceTexture)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF0D1117), Color(0xFF0A0F14))
                            )
                        )
                )

                // Réticule/Crosshair central
                Crosshair()
            }
        }

        // Overlay gradient en bas (pour lisibilité des boutons)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))
                    )
                )
        )

        // Badge HD en haut à gauche
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(6.dp)
                .background(SkyBridgeColors.VideoOverlay, RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(
                        if (isConnected) SkyBridgeColors.Success else SkyBridgeColors.Error,
                        CircleShape
                    )
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (isConnected) "HD LIVE" else "HORS LIGNE",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = if (isConnected) SkyBridgeColors.Success else SkyBridgeColors.OnSurface.copy(alpha = 0.5f)
            )
        }

        // Badge REC clignotant en haut à droite
        if (isRecording) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .alpha(recAlpha)
                    .background(SkyBridgeColors.VideoRec, RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(Color.White, CircleShape)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "REC",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    ),
                    color = Color.White
                )
            }
        }

        // Bouton enregistrement en bas à droite
        IconButton(
            onClick = { if (isRecording) onStopRecording() else onStartRecording() },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
                .size(40.dp)
                .background(
                    if (isRecording) SkyBridgeColors.VideoRec
                    else SkyBridgeColors.Primary.copy(alpha = 0.85f),
                    CircleShape
                )
        ) {
            Icon(
                imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.FiberManualRecord,
                contentDescription = if (isRecording) "Arrêter REC" else "Démarrer REC",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }

        // Bouton muet en bas à gauche (icône correcte: VolumeOff)
        IconButton(
            onClick = { /* Toggle mute audio */ },
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
                .size(36.dp)
                .background(SkyBridgeColors.VideoOverlay, CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.VolumeOff,
                contentDescription = "Muet",
                tint = SkyBridgeColors.OnSurface.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun Crosshair() {
    Box(modifier = Modifier.fillMaxSize()) {
        // Lignes horizontales du réticule
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .width(40.dp)
                .height(1.dp)
                .background(Color.White.copy(alpha = 0.25f))
        )
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .width(1.dp)
                .height(40.dp)
                .background(Color.White.copy(alpha = 0.25f))
        )
        // Point central
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(4.dp)
                .background(Color.White.copy(alpha = 0.4f), CircleShape)
        )
        // Coins du réticule
        CrosshairCorner(Alignment.TopStart)
        CrosshairCorner(Alignment.TopEnd)
        CrosshairCorner(Alignment.BottomStart)
        CrosshairCorner(Alignment.BottomEnd)
    }
}

@Composable
private fun BoxScope.CrosshairCorner(alignment: Alignment) {
    // Petit carré blanc dans chaque coin du réticule central
    Box(
        modifier = Modifier
            .align(alignment)
            .padding(
                start = if (alignment == Alignment.TopStart || alignment == Alignment.BottomStart) 12.dp else 0.dp,
                end = if (alignment == Alignment.TopEnd || alignment == Alignment.BottomEnd) 12.dp else 0.dp,
                top = if (alignment == Alignment.TopStart || alignment == Alignment.TopEnd) 12.dp else 0.dp,
                bottom = if (alignment == Alignment.BottomStart || alignment == Alignment.BottomEnd) 12.dp else 0.dp
            )
    )
}