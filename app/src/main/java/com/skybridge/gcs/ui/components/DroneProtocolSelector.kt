package com.skybridge.gcs.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skybridge.gcs.domain.controller.ProtocolType
import com.skybridge.gcs.ui.theme.SkyBridgeColors

@Composable
fun DroneProtocolSelector(
    activeProtocol: ProtocolType,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, SkyBridgeColors.OnSurface.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
            .background(SkyBridgeColors.Background)
            .padding(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProtocolTab(
            label = "DJI",
            isSelected = activeProtocol == ProtocolType.DJI,
            selectedColor = SkyBridgeColors.Primary,
            onClick = { if (activeProtocol != ProtocolType.DJI) onToggle() }
        )
        ProtocolTab(
            label = "MAVLink",
            isSelected = activeProtocol == ProtocolType.MAVLink,
            selectedColor = SkyBridgeColors.Secondary,
            onClick = { if (activeProtocol != ProtocolType.MAVLink) onToggle() }
        )
    }
}

@Composable
private fun ProtocolTab(
    label: String,
    isSelected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) selectedColor.copy(alpha = 0.18f) else Color.Transparent,
        animationSpec = tween(200),
        label = "protocolBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) selectedColor else SkyBridgeColors.OnSurface.copy(alpha = 0.4f),
        animationSpec = tween(200),
        label = "protocolText"
    )

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .then(
                if (isSelected) Modifier.border(1.dp, selectedColor.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                else Modifier
            )
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                fontSize = 11.sp
            ),
            color = textColor
        )
    }
}