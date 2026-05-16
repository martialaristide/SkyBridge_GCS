package com.skybridge.gcs.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.*
import com.skybridge.gcs.ui.theme.SkyBridgeColors
import com.skybridge.gcs.ui.theme.SkyBridgeTheme
import java.text.SimpleDateFormat
import java.util.*

data class FlightLogUi(
    val id: Int,
    val droneName: String,
    val protocol: String,
    val startTime: Long,
    val durationMinutes: Int,
    val maxAltitude: Float,
    val maxSpeed: Float,
    val batteryUsed: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightLogScreen(
    onNavigateBack: () -> Unit
) {
    // Données de démonstration (Room DB sera connectée dans une prochaine itération)
    val demoLogs = remember {
        listOf(
            FlightLogUi(1, "DJI Mini 4 Pro", "DJI MSDK", System.currentTimeMillis() - 3600000, 24, 85f, 12.5f, 35),
            FlightLogUi(2, "ArduPilot Quad", "MAVLink", System.currentTimeMillis() - 86400000, 18, 120f, 8.2f, 42),
            FlightLogUi(3, "Tello WiFi", "WiFi Direct", System.currentTimeMillis() - 172800000, 11, 30f, 5.0f, 28)
        )
    }

    SkyBridgeTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                "LOGS DE VOL",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    letterSpacing = 2.sp, fontSize = 13.sp
                                ),
                                color = SkyBridgeColors.Primary
                            )
                            Text(
                                "${demoLogs.size} VOLS ENREGISTRÉS",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = SkyBridgeColors.OnSurface.copy(alpha = 0.4f)
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = "Retour",
                                tint = SkyBridgeColors.Primary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = SkyBridgeColors.Surface
                    )
                )
            },
            containerColor = SkyBridgeColors.Background
        ) { padding ->
            if (demoLogs.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Outlined.History,
                            null,
                            tint = SkyBridgeColors.OnSurface.copy(alpha = 0.2f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "AUCUN VOL ENREGISTRÉ",
                            style = MaterialTheme.typography.labelLarge.copy(
                                letterSpacing = 2.sp,
                                color = SkyBridgeColors.OnSurface.copy(alpha = 0.3f)
                            )
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    itemsIndexed(demoLogs) { index, log ->
                        FlightLogCard(log = log, index = index)
                    }
                }
            }
        }
    }
}

@Composable
private fun FlightLogCard(log: FlightLogUi, index: Int) {
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy  HH:mm", Locale.getDefault()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SkyBridgeColors.Surface),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SkyBridgeColors.OnSurface.copy(alpha = 0.08f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Numéro du vol
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(SkyBridgeColors.Primary.copy(alpha = 0.12f))
                        .border(1.dp, SkyBridgeColors.Primary.copy(alpha = 0.3f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "#${index + 1}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 11.sp, color = SkyBridgeColors.Primary
                        )
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        log.droneName,
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
                        color = SkyBridgeColors.OnBackground
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProtocolChip(log.protocol)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            dateFormat.format(Date(log.startTime)),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = SkyBridgeColors.OnSurface.copy(alpha = 0.4f)
                        )
                    }
                }
                Text(
                    "${log.durationMinutes}min",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.sp, color = SkyBridgeColors.Primary
                    )
                )
            }

            Spacer(Modifier.height(12.dp))
            Divider(color = SkyBridgeColors.OnSurface.copy(alpha = 0.06f))
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                FlightStat("ALT MAX", "${log.maxAltitude.toInt()}m", SkyBridgeColors.Primary)
                FlightStat("VIT MAX", "${log.maxSpeed}m/s", SkyBridgeColors.Info)
                FlightStat("BATTERIE", "-${log.batteryUsed}%", when {
                    log.batteryUsed > 50 -> SkyBridgeColors.BatteryLow
                    log.batteryUsed > 30 -> SkyBridgeColors.BatteryMedium
                    else -> SkyBridgeColors.BatteryHigh
                })
            }
        }
    }
}

@Composable
private fun FlightStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp),
            color = color
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 1.sp),
            color = SkyBridgeColors.OnSurface.copy(alpha = 0.4f)
        )
    }
}

@Composable
private fun ProtocolChip(protocol: String) {
    val color = when {
        protocol.contains("DJI") -> SkyBridgeColors.Primary
        protocol.contains("MAVLink") -> SkyBridgeColors.Secondary
        else -> SkyBridgeColors.Info
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            protocol,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
            color = color
        )
    }
}