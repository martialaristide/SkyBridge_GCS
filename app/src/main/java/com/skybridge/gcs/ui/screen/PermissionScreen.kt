// filepath: app/src/main/java/com/skybridge/gcs/ui/screen/PermissionScreen.kt
package com.skybridge.gcs.ui.screen

import android.Manifest
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.skybridge.gcs.ui.theme.SkyBridgeColors
import com.skybridge.gcs.ui.theme.SkyBridgeTheme
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState

/**
 * Écran de demande des permissions au démarrage
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun PermissionScreen(
    onPermissionsGranted: () -> Unit
) {
    // Liste des permissions requises
    val permissions = buildList {
        add(Manifest.permission.ACCESS_FINE_LOCATION)
        add(Manifest.permission.ACCESS_COARSE_LOCATION)
        add(Manifest.permission.CAMERA)
        add(Manifest.permission.RECORD_AUDIO)
        add(Manifest.permission.READ_EXTERNAL_STORAGE)
        add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(Manifest.permission.READ_MEDIA_IMAGES)
            add(Manifest.permission.READ_MEDIA_VIDEO)
            add(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val permissionsState = rememberMultiplePermissionsState(permissions)

    LaunchedEffect(permissionsState.allPermissionsGranted) {
        if (permissionsState.allPermissionsGranted) {
            onPermissionsGranted()
        }
    }

    SkyBridgeTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SkyBridgeColors.Background)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .wrapContentHeight(),
                colors = CardDefaults.cardColors(
                    containerColor = SkyBridgeColors.Surface
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Logo/Icon
                    Icon(
                        imageVector = Icons.Default.FlightTakeoff,
                        contentDescription = null,
                        modifier = Modifier.size(80.dp),
                        tint = SkyBridgeColors.Primary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Titre
                    Text(
                        text = "SkyBridge GCS",
                        style = MaterialTheme.typography.headlineLarge,
                        color = SkyBridgeColors.OnBackground
                    )

                    Text(
                        text = "Un pont unique entre vous et tous vos drones",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SkyBridgeColors.OnSurface.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Description
                    Text(
                        text = "SkyBridge GCS nécessite l'accès à plusieurs fonctionnalités de votre appareil pour fonctionner correctement.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SkyBridgeColors.OnSurface.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Liste des permissions
                    PermissionItem(
                        icon = Icons.Default.LocationOn,
                        title = "Localisation",
                        description = "Nécessaire pour afficher la position du drone sur la carte"
                    )

                    PermissionItem(
                        icon = Icons.Default.CameraAlt,
                        title = "Caméra",
                        description = "Nécessaire pour capturer des photos et vidéos"
                    )

                    PermissionItem(
                        icon = Icons.Default.Storage,
                        title = "Stockage",
                        description = "Nécessaire pour enregistrer les médias"
                    )

                    PermissionItem(
                        icon = Icons.Default.Wifi,
                        title = "Réseau",
                        description = "Nécessaire pour la connexion au drone"
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Bouton
                    if (!permissionsState.allPermissionsGranted) {
                        Button(
                            onClick = { permissionsState.launchMultiplePermissionRequest() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SkyBridgeColors.Primary,
                                contentColor = SkyBridgeColors.OnPrimary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Accorder les Permissions",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    } else {
                        CircularProgressIndicator(
                            color = SkyBridgeColors.Primary,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionItem(
    icon: ImageVector,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SkyBridgeColors.Primary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SkyBridgeColors.Primary,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = SkyBridgeColors.OnBackground
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = SkyBridgeColors.OnSurface.copy(alpha = 0.7f)
            )
        }
    }
}