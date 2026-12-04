package com.gpnotes.app.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

enum class PopMessageType {
    SUCCESS,
    INFO,
    WARNING,
    ERROR,
    CONFIRM
}

data class DynamicPopState(
    val isVisible: Boolean = false,
    val type: PopMessageType = PopMessageType.INFO,
    val title: String = "",
    val message: String = "",
    val positiveText: String = "OK",
    val negativeText: String? = null,
    val onPositive: () -> Unit = {},
    val onNegative: (() -> Unit)? = null
)

/**
 * Modern Dynamic Pop Message Dialog.
 * Adapts its visual style, icons, and action buttons according to the message type.
 */
@Composable
fun DynamicPopDialog(
    state: DynamicPopState,
    onDismiss: () -> Unit
) {
    if (!state.isVisible) return

    val (headerColor, icon) = when (state.type) {
        PopMessageType.SUCCESS -> Pair(Color(0xFF2E7D32), Icons.Default.CheckCircle)
        PopMessageType.INFO -> Pair(Color(0xFF1976D2), Icons.Default.Info)
        PopMessageType.WARNING -> Pair(Color(0xFFF57C00), Icons.Default.Warning)
        PopMessageType.ERROR -> Pair(Color(0xFFD32F2F), Icons.Default.Error)
        PopMessageType.CONFIRM -> Pair(Color(0xFF6200EE), Icons.Default.HelpOutline)
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Animated Dynamic Icon Badge
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(30.dp))
                        .background(headerColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = state.type.name,
                        tint = headerColor,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Title
                Text(
                    text = state.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Message Body
                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Buttons row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (state.negativeText != null) {
                        TextButton(
                            onClick = {
                                state.onNegative?.invoke()
                                onDismiss()
                            }
                        ) {
                            Text(
                                text = state.negativeText,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Button(
                        onClick = {
                            state.onPositive()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = headerColor),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = state.positiveText, color = Color.White)
                    }
                }
            }
        }
    }
}
