package com.skybridge.gcs.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import com.skybridge.gcs.ui.theme.SkyBridgeColors
import com.skybridge.gcs.ui.theme.SkyBridgeTheme

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel = hiltViewModel(),
    onRegisterSuccess: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }

    val passwordMismatch = confirmPassword.isNotEmpty() && password != confirmPassword
    val passwordWeak = password.isNotEmpty() && password.length < 8
    val confirmOk = confirmPassword.isNotEmpty() && password == confirmPassword
    val canRegister = !uiState.isLoading
            && name.isNotBlank()
            && email.isNotBlank()
            && password.length >= 8
            && confirmOk

    SkyBridgeTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SkyBridgeColors.Background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // ── TopBar ─────────────────────────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SkyBridgeColors.Surface)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Retour",
                            tint = SkyBridgeColors.Primary
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            "CRÉER UN COMPTE",
                            style = MaterialTheme.typography.titleSmall.copy(
                                letterSpacing = 2.sp, fontSize = 13.sp
                            ),
                            color = SkyBridgeColors.Primary
                        )
                        Text(
                            "OPÉRATEUR SKYBRIDGE",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = SkyBridgeColors.OnSurface.copy(alpha = 0.4f)
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                // ── Formulaire ─────────────────────────────────────────
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    colors = CardDefaults.cardColors(containerColor = SkyBridgeColors.Surface),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, SkyBridgeColors.Primary.copy(alpha = 0.18f))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {

                        // Nom
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it; viewModel.clearError() },
                            label = { Text("NOM COMPLET") },
                            leadingIcon = {
                                Icon(Icons.Outlined.Person, null, tint = SkyBridgeColors.Primary)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                            modifier = Modifier.fillMaxWidth(),
                            colors = fieldColors()
                        )
                        Spacer(Modifier.height(12.dp))

                        // Email
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it; viewModel.clearError() },
                            label = { Text("EMAIL") },
                            leadingIcon = {
                                Icon(Icons.Outlined.AlternateEmail, null, tint = SkyBridgeColors.Primary)
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = fieldColors()
                        )
                        Spacer(Modifier.height(12.dp))

                        // Mot de passe
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it; viewModel.clearError() },
                            label = { Text("MOT DE PASSE") },
                            leadingIcon = {
                                Icon(Icons.Outlined.Lock, null, tint = SkyBridgeColors.Primary)
                            },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                        contentDescription = if (passwordVisible) "Masquer" else "Afficher",
                                        tint = SkyBridgeColors.OnSurface.copy(alpha = 0.5f)
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                            singleLine = true,
                            isError = passwordWeak,
                            supportingText = when {
                                passwordWeak -> { { Text("8 caractères minimum", color = MaterialTheme.colorScheme.error, fontSize = 11.sp) } }
                                else -> null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = fieldColors()
                        )
                        Spacer(Modifier.height(12.dp))

                        // Confirmer mot de passe
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it; viewModel.clearError() },
                            label = { Text("CONFIRMER MOT DE PASSE") },
                            leadingIcon = {
                                Icon(
                                    if (confirmOk) Icons.Outlined.LockOpen else Icons.Outlined.Lock,
                                    null,
                                    tint = when {
                                        confirmOk -> SkyBridgeColors.Primary
                                        passwordMismatch -> MaterialTheme.colorScheme.error
                                        else -> SkyBridgeColors.OnSurface.copy(alpha = 0.4f)
                                    }
                                )
                            },
                            trailingIcon = {
                                IconButton(onClick = { confirmVisible = !confirmVisible }) {
                                    Icon(
                                        if (confirmVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                        contentDescription = if (confirmVisible) "Masquer" else "Afficher",
                                        tint = SkyBridgeColors.OnSurface.copy(alpha = 0.5f)
                                    )
                                }
                            },
                            visualTransformation = if (confirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    focusManager.clearFocus()
                                    if (canRegister) viewModel.register(name, email, password, onRegisterSuccess)
                                }
                            ),
                            singleLine = true,
                            isError = passwordMismatch,
                            supportingText = when {
                                passwordMismatch -> { { Text("Les mots de passe ne correspondent pas", color = MaterialTheme.colorScheme.error, fontSize = 11.sp) } }
                                confirmOk -> { { Text("Mots de passe identiques ✓", color = SkyBridgeColors.Primary, fontSize = 11.sp) } }
                                else -> null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = fieldColors()
                        )

                        // Erreur serveur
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

                        Spacer(Modifier.height(20.dp))

                        // Bouton créer
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                viewModel.register(name, email, password, onRegisterSuccess)
                            },
                            enabled = canRegister,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SkyBridgeColors.Primary,
                                contentColor = SkyBridgeColors.Background,
                                disabledContainerColor = SkyBridgeColors.Primary.copy(alpha = 0.3f),
                                disabledContentColor = SkyBridgeColors.Background.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (uiState.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = SkyBridgeColors.Background,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Outlined.PersonAdd, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("CRÉER MON COMPTE", letterSpacing = 1.5.sp, fontSize = 13.sp)
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        // Lien retour login
                        TextButton(
                            onClick = onNavigateBack,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Déjà un compte ? Se connecter",
                                color = SkyBridgeColors.Primary.copy(alpha = 0.8f),
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(40.dp))
            }
        }
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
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