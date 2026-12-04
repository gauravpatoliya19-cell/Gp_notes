package com.gpnotes.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gpnotes.app.security.SecurityManager
import com.gpnotes.app.ui.components.DynamicPinDialog
import com.gpnotes.app.ui.components.PopMessageType
import com.gpnotes.app.ui.viewmodel.NotesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecuritySettingsScreen(
    viewModel: NotesViewModel,
    securityManager: SecurityManager,
    onNavigateBack: () -> Unit,
    onScreenSecurityToggled: (Boolean) -> Unit
) {
    var isBiometricEnabled by remember { mutableStateOf(securityManager.isBiometricEnabled()) }
    var isScreenSecurityEnabled by remember { mutableStateOf(securityManager.isScreenSecurityEnabled()) }
    var isPinSet by remember { mutableStateOf(securityManager.isPinSet()) }

    var showPinDialog by remember { mutableStateOf(false) }
    var pinDialogTitle by remember { mutableStateOf("Set Master PIN") }
    var pinDialogSubtitle by remember { mutableStateOf("Enter a 4-digit Master PIN") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Data Security Settings",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Security Status Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = "Shield",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Hardware Encryption Active",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "AES-256 GCM backed by AndroidKeyStore protects your sensitive notes against data theft.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            Text(
                text = "ACCESS PROTECTION",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 4.dp, top = 8.dp)
            )

            // Master PIN Settings
            SecurityToggleItem(
                icon = Icons.Default.Pin,
                title = if (isPinSet) "Change Master PIN" else "Set Master PIN",
                subtitle = if (isPinSet) "Master PIN is active" else "Protect app and locked notes with a PIN",
                trailing = {
                    Button(
                        onClick = {
                            pinDialogTitle = if (isPinSet) "Change Master PIN" else "Set Master PIN"
                            pinDialogSubtitle = "Enter 4 to 8 digits for your PIN"
                            showPinDialog = true
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isPinSet) "Change" else "Set PIN")
                    }
                }
            )

            // Biometric Authentication Toggle
            SecurityToggleItem(
                icon = Icons.Default.Fingerprint,
                title = "Biometric Authentication",
                subtitle = "Unlock notes quickly with Fingerprint or Face ID",
                trailing = {
                    Switch(
                        checked = isBiometricEnabled,
                        onCheckedChange = { checked ->
                            isBiometricEnabled = checked
                            securityManager.setBiometricEnabled(checked)
                            viewModel.showPopMessage(
                                type = PopMessageType.INFO,
                                title = "Biometrics Updated",
                                message = if (checked) "Biometric authentication enabled." else "Biometric authentication disabled."
                            )
                        }
                    )
                }
            )

            // Screen Security (FLAG_SECURE) Toggle
            SecurityToggleItem(
                icon = Icons.Default.Screenshot,
                title = "Block Screenshots & Recording",
                subtitle = "Prevent screenshots and hide note contents in recent apps view",
                trailing = {
                    Switch(
                        checked = isScreenSecurityEnabled,
                        onCheckedChange = { checked ->
                            isScreenSecurityEnabled = checked
                            securityManager.setScreenSecurityEnabled(checked)
                            onScreenSecurityToggled(checked)
                            viewModel.showPopMessage(
                                type = PopMessageType.INFO,
                                title = "Screen Security",
                                message = if (checked)
                                    "Screenshots and screen recordings are now blocked (FLAG_SECURE)."
                                else
                                    "Screenshots allowed."
                            )
                        }
                    )
                }
            )
        }
    }

    // Dynamic PIN Dialog
    DynamicPinDialog(
        isOpen = showPinDialog,
        title = pinDialogTitle,
        subtitle = pinDialogSubtitle,
        isSettingPin = true,
        onDismiss = { showPinDialog = false },
        onConfirm = { newPin ->
            securityManager.setMasterPin(newPin)
            isPinSet = true
            showPinDialog = false
            viewModel.showPopMessage(
                type = PopMessageType.SUCCESS,
                title = "Master PIN Saved",
                message = "Your Master PIN has been set successfully."
            )
        }
    )
}

@Composable
private fun SecurityToggleItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailing: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            trailing()
        }
    }
}
