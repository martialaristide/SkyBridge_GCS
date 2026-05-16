package com.skybridge.gcs.ui.screen

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import com.skybridge.gcs.domain.controller.ProtocolType
import com.skybridge.gcs.ui.theme.SkyBridgeColors
import com.skybridge.gcs.ui.theme.SkyBridgeTheme
import com.skybridge.gcs.ui.viewmodel.DroneViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DroneConfigScreen(
    viewModel: DroneViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val activeProtocol by viewModel.activeProtocol.collectAsState()

    var mavlinkHost by remember { mutableStateOf("192.168.1.1") }
    var mavlinkPort by remember { mutableStateOf("14550") }
    var wifiHost by remember { mutableStateOf("192.168.10.1") }
    var wifiPort by remember { mutableStateOf("8889") }
    var droneName by remember { mutableStateOf("Mon Drone") }

    SkyBridgeTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                "CONFIGURATION DRONE",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    letterSpacing = 2.sp, fontSize = 13.sp
                                ),
                                color = SkyBridgeColors.Primary
                            )
                            Text(
                                "CHOISIR LE PROTOCOLE",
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Sélecteur de protocole en grille
                Text(
                    "PROTOCOLE DE CONNEXION",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 2.sp, fontSize = 10.sp
                    ),
                    color = SkyBridgeColors.OnSurface.copy(alpha = 0.5f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProtocolCard(
                        name = "DJI MSDK",
                        subtitle = "USB OTG · RC-N1",
                        icon = Icons.Outlined.Usb,
                        isSelected = activeProtocol == ProtocolType.DJI,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.switchToDji() }
                    )
                    ProtocolCard(
                        name = "MAVLink",
                        subtitle = "WiFi UDP · 14550",
                        icon = Icons.Outlined.Router,
                        isSelected = activeProtocol == ProtocolType.MAVLink,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.switchToMavlink() }
                    )
                }

                Spacer(Modifier.height(8.dp))

                // Config MAVLink
                AnimatedConfig(visible = activeProtocol == ProtocolType.MAVLink) {
                    ConfigCard(title = "CONFIGURATION MAVLINK") {
                        ConfigTextField(
                            label = "Adresse IP du drone",
                            value = mavlinkHost,
                            onValueChange = { mavlinkHost = it },
                            icon = Icons.Outlined.Wifi,
                            keyboardType = KeyboardType.Uri
                        )
                        Spacer(Modifier.height(10.dp))
                        ConfigTextField(
                            label = "Port UDP",
                            value = mavlinkPort,
                            onValueChange = { mavlinkPort = it },
                            icon = Icons.Outlined.Numbers,
                            keyboardType = KeyboardType.Number
                        )
                        Spacer(Modifier.height(16.dp))
                        InfoBadge("Assurez-vous que le drone est sur le même réseau WiFi")
                    }
                }

                // Config DJI
                AnimatedConfig(visible = activeProtocol == ProtocolType.DJI) {
                    ConfigCard(title = "CONFIGURATION DJI MSDK") {
                        InfoBadge("Connectez la télécommande RC-N1 via USB OTG. La connexion DJI est automatique.")
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    SkyBridgeColors.Warning.copy(alpha = 0.08f),
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Outlined.Info,
                                null,
                                tint = SkyBridgeColors.Warning,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Mode simulation actif — SDK DJI nécessite une clé API dans gradle.properties",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = SkyBridgeColors.Warning
                            )
                        }
                    }
                }

                // Nom du profil de drone
                ConfigCard(title = "PROFIL DRONE") {
                    ConfigTextField(
                        label = "Nom du drone",
                        value = droneName,
                        onValueChange = { droneName = it },
                        icon = Icons.Outlined.DriveFileRenameOutline
                    )
                }

                Spacer(Modifier.height(8.dp))

                Button(
                    onClick = onNavigateBack,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SkyBridgeColors.Primary,
                        contentColor = SkyBridgeColors.Background
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("APPLIQUER LA CONFIGURATION", fontSize = 12.sp, letterSpacing = 1.sp)
                }
            }
        }
    }
}

@Composable
private fun ProtocolCard(
    name: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val borderColor = if (isSelected) SkyBridgeColors.Primary else SkyBridgeColors.OnSurface.copy(alpha = 0.12f)
    val bgAlpha = if (isSelected) 0.12f else 0f

    Card(
        modifier = modifier.clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = SkyBridgeColors.Surface
        ),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SkyBridgeColors.Primary.copy(alpha = bgAlpha))
                .padding(14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) SkyBridgeColors.Primary else SkyBridgeColors.OnSurface.copy(alpha = 0.5f),
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                name,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
                color = if (isSelected) SkyBridgeColors.Primary else SkyBridgeColors.OnBackground
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                color = SkyBridgeColors.OnSurface.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
private fun ConfigCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SkyBridgeColors.Surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, SkyBridgeColors.OnSurface.copy(alpha = 0.08f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 2.sp, fontSize = 10.sp
                ),
                color = SkyBridgeColors.Primary
            )
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun ConfigTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, null, tint = SkyBridgeColors.Primary) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = SkyBridgeColors.Primary,
            unfocusedBorderColor = SkyBridgeColors.OnSurface.copy(alpha = 0.2f),
            focusedLabelColor = SkyBridgeColors.Primary,
            unfocusedLabelColor = SkyBridgeColors.OnSurface.copy(alpha = 0.5f),
            cursorColor = SkyBridgeColors.Primary,
            focusedTextColor = SkyBridgeColors.OnBackground,
            unfocusedTextColor = SkyBridgeColors.OnBackground
        )
    )
}

@Composable
private fun InfoBadge(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SkyBridgeColors.Info.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Outlined.Info, null,
            tint = SkyBridgeColors.Info,
            modifier = Modifier.size(15.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = SkyBridgeColors.Info
        )
    }
}

@Composable
private fun AnimatedConfig(visible: Boolean, content: @Composable () -> Unit) {
    androidx.compose.animation.AnimatedVisibility(
        visible = visible,
        enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.expandVertically(),
        exit = androidx.compose.animation.fadeOut() + androidx.compose.animation.shrinkVertically()
    ) {
        content()
    }
}