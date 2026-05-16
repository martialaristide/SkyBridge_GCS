package com.skybridge.gcs.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import com.skybridge.gcs.auth.AuthViewModel
import com.skybridge.gcs.ui.theme.SkyBridgeColors
import com.skybridge.gcs.ui.theme.SkyBridgeTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    authViewModel: AuthViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit
) {
    val userName = authViewModel.getUserName()
    val userEmail = authViewModel.getUserEmail()
    var showLogoutDialog by remember { mutableStateOf(false) }

    SkyBridgeTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "PARAMÈTRES",
                            style = MaterialTheme.typography.titleSmall.copy(
                                letterSpacing = 2.sp, fontSize = 13.sp
                            ),
                            color = SkyBridgeColors.Primary
                        )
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Profil utilisateur
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SkyBridgeColors.Surface),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp, SkyBridgeColors.Primary.copy(alpha = 0.2f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(SkyBridgeColors.Primary.copy(alpha = 0.15f))
                                .border(1.5.dp, SkyBridgeColors.Primary.copy(alpha = 0.4f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = userName.take(2).uppercase(),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 18.sp, color = SkyBridgeColors.Primary
                                )
                            )
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                userName,
                                style = MaterialTheme.typography.titleMedium,
                                color = SkyBridgeColors.OnBackground
                            )
                            if (userEmail.isNotBlank()) {
                                Text(
                                    userEmail,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = SkyBridgeColors.OnSurface.copy(alpha = 0.5f)
                                )
                            }
                            Text(
                                "OPÉRATEUR CERTIFIÉ",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp, letterSpacing = 1.5.sp
                                ),
                                color = SkyBridgeColors.Primary.copy(alpha = 0.7f)
                            )
                        }
                    }
                }

                // Section: Application
                SectionTitle("APPLICATION")
                SettingsSection {
                    SettingsItem(
                        icon = Icons.Outlined.Map,
                        title = "Fournisseur de carte",
                        subtitle = "OpenStreetMap (CartoDB Dark)",
                        onClick = {}
                    )
                    SettingsDivider()
                    SettingsItem(
                        icon = Icons.Outlined.Speed,
                        title = "Unités de vitesse",
                        subtitle = "m/s",
                        onClick = {}
                    )
                    SettingsDivider()
                    SettingsItem(
                        icon = Icons.Outlined.Height,
                        title = "Unités d'altitude",
                        subtitle = "Mètres (m)",
                        onClick = {}
                    )
                }

                // Section: Drone
                SectionTitle("DRONE")
                SettingsSection {
                    SettingsItem(
                        icon = Icons.Outlined.FlightTakeoff,
                        title = "Altitude de décollage par défaut",
                        subtitle = "2.0 m",
                        onClick = {}
                    )
                    SettingsDivider()
                    SettingsItem(
                        icon = Icons.Outlined.Home,
                        title = "Altitude RTH (Retour Maison)",
                        subtitle = "50 m",
                        onClick = {}
                    )
                }

                // Section: Connexion
                SectionTitle("CONNEXION")
                SettingsSection {
                    SettingsItem(
                        icon = Icons.Outlined.Router,
                        title = "Adresse MAVLink",
                        subtitle = "192.168.1.1:14550",
                        onClick = {}
                    )
                    SettingsDivider()
                    SettingsItem(
                        icon = Icons.Outlined.Wifi,
                        title = "IP Drone WiFi",
                        subtitle = "192.168.10.1:8889",
                        onClick = {}
                    )
                }

                // Section: À propos
                SectionTitle("À PROPOS")
                SettingsSection {
                    SettingsItem(
                        icon = Icons.Outlined.Info,
                        title = "Version",
                        subtitle = "SkyBridge GCS v1.0.0",
                        onClick = {}
                    )
                    SettingsDivider()
                    SettingsItem(
                        icon = Icons.Outlined.Code,
                        title = "Protocoles supportés",
                        subtitle = "DJI MSDK · MAVLink · WiFi · Bluetooth",
                        onClick = {}
                    )
                }

                Spacer(Modifier.height(8.dp))

                // Bouton déconnexion
                OutlinedButton(
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SkyBridgeColors.Error.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SkyBridgeColors.Error)
                ) {
                    Icon(Icons.Outlined.Logout, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("DÉCONNEXION", fontSize = 12.sp, letterSpacing = 1.sp)
                }

                Spacer(Modifier.height(24.dp))
            }
        }

        // Dialogue de confirmation déconnexion
        if (showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                icon = {
                    Icon(Icons.Outlined.Logout, null, tint = SkyBridgeColors.Error)
                },
                title = {
                    Text("DÉCONNEXION", style = MaterialTheme.typography.titleMedium, color = SkyBridgeColors.Error)
                },
                text = {
                    Text(
                        "Vous serez redirigé vers l'écran de connexion.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SkyBridgeColors.OnBackground
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        showLogoutDialog = false
                        authViewModel.logout(onLogout)
                    }) {
                        Text("DÉCONNECTER", color = SkyBridgeColors.Error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showLogoutDialog = false }) {
                        Text("ANNULER", color = SkyBridgeColors.OnSurface.copy(alpha = 0.6f))
                    }
                },
                containerColor = SkyBridgeColors.Surface,
                tonalElevation = 0.dp
            )
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.labelSmall.copy(
            letterSpacing = 2.sp, fontSize = 10.sp
        ),
        color = SkyBridgeColors.OnSurface.copy(alpha = 0.45f),
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
private fun SettingsSection(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SkyBridgeColors.Surface),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SkyBridgeColors.OnSurface.copy(alpha = 0.06f))
    ) {
        Column(modifier = Modifier.padding(vertical = 4.dp), content = content)
    }
}

@Composable
private fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = SkyBridgeColors.Primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = SkyBridgeColors.OnBackground)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = SkyBridgeColors.OnSurface.copy(alpha = 0.5f)
            )
        }
        Icon(
            Icons.Default.ChevronRight,
            null,
            tint = SkyBridgeColors.OnSurface.copy(alpha = 0.3f),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SettingsDivider() {
    Divider(
        modifier = Modifier.padding(horizontal = 50.dp),
        color = SkyBridgeColors.OnSurface.copy(alpha = 0.05f)
    )
}