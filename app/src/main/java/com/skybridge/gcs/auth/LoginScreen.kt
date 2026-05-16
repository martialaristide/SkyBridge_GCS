package com.skybridge.gcs.auth

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import com.skybridge.gcs.ui.theme.SkyBridgeColors
import com.skybridge.gcs.ui.theme.SkyBridgeTheme

@Composable
fun LoginScreen(
    viewModel: AuthViewModel = hiltViewModel(),
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "bg_anim")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.04f, targetValue = 0.10f,
        animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Reverse),
        label = "glow"
    )

    SkyBridgeTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SkyBridgeColors.Background)
        ) {
            // Halo d'ambiance bleu
            Box(
                modifier = Modifier
                    .size(500.dp)
                    .align(Alignment.Center)
                    .offset(y = (-80).dp)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                SkyBridgeColors.Primary.copy(alpha = glowAlpha),
                                Color.Transparent
                            )
                        ),
                        CircleShape
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Spacer(Modifier.height(48.dp))

                // Logo
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(tween(800)) + slideInVertically(tween(700)) { -40 }
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(SkyBridgeColors.Primary.copy(alpha = 0.12f))
                                .border(1.dp, SkyBridgeColors.Primary.copy(alpha = 0.4f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FlightTakeoff,
                                contentDescription = null,
                                tint = SkyBridgeColors.Primary,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Spacer(Modifier.height(20.dp))
                        Text(
                            "SKYBRIDGE",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontSize = 30.sp,
                                letterSpacing = 6.sp
                            ),
                            color = SkyBridgeColors.Primary
                        )
                        Text(
                            "GROUND CONTROL STATION",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 3.sp,
                                fontSize = 10.sp
                            ),
                            color = SkyBridgeColors.OnSurface.copy(alpha = 0.45f)
                        )
                    }
                }

                Spacer(Modifier.height(40.dp))

                // Card formulaire
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SkyBridgeColors.Surface),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, SkyBridgeColors.Primary.copy(alpha = 0.18f))
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            "ACCÈS OPÉRATEUR",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = SkyBridgeColors.Primary,
                                letterSpacing = 2.sp,
                                fontSize = 12.sp
                            )
                        )
                        Spacer(Modifier.height(20.dp))

                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                viewModel.clearError()
                            },
                            label = { Text("EMAIL") },
                            leadingIcon = {
                                Icon(Icons.Outlined.AlternateEmail, null, tint = SkyBridgeColors.Primary)
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = outlinedColors()
                        )

                        Spacer(Modifier.height(14.dp))

                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                viewModel.clearError()
                            },
                            label = { Text("MOT DE PASSE") },
                            leadingIcon = {
                                Icon(Icons.Outlined.Lock, null, tint = SkyBridgeColors.Primary)
                            },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                        null,
                                        tint = SkyBridgeColors.OnSurface.copy(alpha = 0.4f)
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = outlinedColors()
                        )

                        // Message d'erreur
                        AnimatedVisibility(visible = uiState.error != null) {
                            uiState.error?.let { error ->
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = error,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = MaterialTheme.colorScheme.error,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        Spacer(Modifier.height(22.dp))

                        Button(
                            onClick = { viewModel.login(email, password, onLoginSuccess) },
                            enabled = !uiState.isLoading && email.isNotBlank() && password.isNotBlank(),
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SkyBridgeColors.Primary,
                                contentColor = SkyBridgeColors.Background
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            if (uiState.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = SkyBridgeColors.Background,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("SE CONNECTER", letterSpacing = 2.sp, fontSize = 13.sp)
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        TextButton(
                            onClick = onNavigateToRegister,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Créer un compte opérateur",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SkyBridgeColors.Primary.copy(alpha = 0.75f)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Mode terrain (bypass auth)
                OutlinedButton(
                    onClick = { viewModel.loginOffline(onLoginSuccess) },
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    border = BorderStroke(1.dp, SkyBridgeColors.Secondary.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = SkyBridgeColors.Secondary
                    )
                ) {
                    Icon(Icons.Outlined.WifiOff, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("MODE TERRAIN (sans compte)", fontSize = 11.sp, letterSpacing = 1.sp)
                }

                Spacer(Modifier.height(48.dp))
            }
        }
    }
}

@Composable
private fun outlinedColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = SkyBridgeColors.Primary,
    unfocusedBorderColor = SkyBridgeColors.OnSurface.copy(alpha = 0.2f),
    focusedLabelColor = SkyBridgeColors.Primary,
    unfocusedLabelColor = SkyBridgeColors.OnSurface.copy(alpha = 0.5f),
    cursorColor = SkyBridgeColors.Primary,
    focusedTextColor = SkyBridgeColors.OnBackground,
    unfocusedTextColor = SkyBridgeColors.OnBackground,
    focusedLeadingIconColor = SkyBridgeColors.Primary,
    unfocusedLeadingIconColor = SkyBridgeColors.OnSurface.copy(alpha = 0.4f)
)