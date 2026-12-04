package com.gpnotes.app

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import com.gpnotes.app.data.model.Note
import com.gpnotes.app.receiver.ReminderReceiver
import com.gpnotes.app.security.BiometricAuthManager
import com.gpnotes.app.ui.components.DynamicDueNotesDialog
import com.gpnotes.app.ui.components.DynamicPinDialog
import com.gpnotes.app.ui.components.PopMessageType
import com.gpnotes.app.ui.screens.NoteEditScreen
import com.gpnotes.app.ui.screens.NotesHomeScreen
import com.gpnotes.app.ui.screens.SecuritySettingsScreen
import com.gpnotes.app.ui.screens.TrashScreen
import com.gpnotes.app.ui.theme.GPNotesTheme
import com.gpnotes.app.ui.viewmodel.NotesViewModel
import com.gpnotes.app.ui.viewmodel.NotesViewModelFactory

sealed class Screen {
    object Home : Screen()
    data class Edit(val noteId: Long) : Screen()
    object Trash : Screen()
    object Security : Screen()
}

class MainActivity : FragmentActivity() {

    private val app by lazy { application as GPNotesApp }
    private val viewModel: NotesViewModel by viewModels {
        NotesViewModelFactory(app.repository, app.securityManager, app.reminderScheduler)
    }

    private lateinit var biometricManager: BiometricAuthManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        biometricManager = BiometricAuthManager(this)

        updateScreenSecurity(app.securityManager.isScreenSecurityEnabled())

        setContent {
            GPNotesTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }

                    val isDueNotesDialogOpen by viewModel.isDueNotesDialogOpen.collectAsState()
                    val overdueNotes by viewModel.overdueNotes.collectAsState()
                    val approachingNotes by viewModel.approachingNotes.collectAsState()

                    // Check for intent from notifications or auto-check due notes on launch
                    LaunchedEffect(Unit) {
                        val notificationNoteId = intent.getLongExtra(ReminderReceiver.EXTRA_NOTE_ID, 0L)
                        if (notificationNoteId > 0L) {
                            currentScreen = Screen.Edit(notificationNoteId)
                        } else {
                            viewModel.checkDueNotesAndPrompt()
                        }
                    }

                    // PIN Verification state
                    var isPinDialogOpen by remember { mutableStateOf(false) }
                    var pinErrorMessage by remember { mutableStateOf<String?>(null) }
                    var pendingAuthSuccess by remember { mutableStateOf<(() -> Unit)?>(null) }

                    fun requestAuthentication(title: String, onSuccess: () -> Unit) {
                        if (app.securityManager.isBiometricEnabled() && biometricManager.isBiometricAvailable()) {
                            biometricManager.promptBiometric(
                                title = title,
                                subtitle = "Authenticate with fingerprint or PIN to continue",
                                onSuccess = onSuccess,
                                onError = {
                                    // Fallback to Master PIN dialog
                                    if (app.securityManager.isPinSet()) {
                                        pendingAuthSuccess = onSuccess
                                        pinErrorMessage = null
                                        isPinDialogOpen = true
                                    } else {
                                        viewModel.showPopMessage(
                                            type = PopMessageType.ERROR,
                                            title = "Authentication Required",
                                            message = "Biometric was cancelled and no Master PIN has been set yet. Please set a Master PIN in Security Settings."
                                        )
                                    }
                                }
                            )
                        } else if (app.securityManager.isPinSet()) {
                            pendingAuthSuccess = onSuccess
                            pinErrorMessage = null
                            isPinDialogOpen = true
                        } else {
                            // No PIN or Biometric configured yet; allow or prompt to set PIN
                            onSuccess()
                        }
                    }

                    when (val screen = currentScreen) {
                        is Screen.Home -> {
                            NotesHomeScreen(
                                viewModel = viewModel,
                                onNavigateToCreate = { currentScreen = Screen.Edit(0L) },
                                onNavigateToEdit = { id -> currentScreen = Screen.Edit(id) },
                                onNavigateToTrash = { currentScreen = Screen.Trash },
                                onNavigateToSecurity = { currentScreen = Screen.Security },
                                onAuthenticateNote = { note, onSuccess ->
                                    requestAuthentication("Unlock \"${note.title.ifBlank { "Note" }}\"", onSuccess)
                                },
                                onShareNote = { note ->
                                    shareNote(note)
                                }
                            )
                        }

                        is Screen.Edit -> {
                            NoteEditScreen(
                                noteId = screen.noteId,
                                viewModel = viewModel,
                                onNavigateBack = { currentScreen = Screen.Home },
                                onAuthenticateSecurity = { onSuccess ->
                                    requestAuthentication("Security Verification", onSuccess)
                                }
                            )
                        }

                        is Screen.Trash -> {
                            TrashScreen(
                                viewModel = viewModel,
                                onNavigateBack = { currentScreen = Screen.Home }
                            )
                        }

                        is Screen.Security -> {
                            SecuritySettingsScreen(
                                viewModel = viewModel,
                                securityManager = app.securityManager,
                                onNavigateBack = { currentScreen = Screen.Home },
                                onScreenSecurityToggled = { enabled ->
                                    updateScreenSecurity(enabled)
                                }
                            )
                        }
                    }

                    // Master PIN Dialog for authentication fallback
                    DynamicPinDialog(
                        isOpen = isPinDialogOpen,
                        title = "Verify Master PIN",
                        subtitle = "Enter your PIN to access this secure note",
                        isSettingPin = false,
                        errorMessage = pinErrorMessage,
                        onDismiss = {
                            isPinDialogOpen = false
                            pendingAuthSuccess = null
                        },
                        onConfirm = { enteredPin ->
                            if (app.securityManager.verifyPin(enteredPin)) {
                                isPinDialogOpen = false
                                pinErrorMessage = null
                                val action = pendingAuthSuccess
                                pendingAuthSuccess = null
                                action?.invoke()
                            } else {
                                pinErrorMessage = "Incorrect PIN. Please try again."
                            }
                        }
                    )

                    // Dynamic Due & Overdue Notes Dialog ("vy jay toy" / "paasse aave")
                    DynamicDueNotesDialog(
                        isOpen = isDueNotesDialogOpen,
                        overdueNotes = overdueNotes,
                        approachingNotes = approachingNotes,
                        onDismiss = { viewModel.closeDueNotesDialog() },
                        onOpenNote = { noteId ->
                            viewModel.closeDueNotesDialog()
                            currentScreen = Screen.Edit(noteId)
                        },
                        onSnoozeNote = { note, snoozeTime ->
                            viewModel.snoozeNote(note, snoozeTime)
                        },
                        onMarkCompleted = { note ->
                            viewModel.markNoteCompleted(note)
                        }
                    )
                }
            }
        }
    }

    private fun updateScreenSecurity(enable: Boolean) {
        if (enable) {
            window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
            )
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    private fun shareNote(note: Note) {
        val shareText = buildString {
            if (note.title.isNotBlank()) {
                append(note.title)
                append("\n\n")
            }
            append(if (note.isLocked) "[Locked Note]" else note.content)
            append("\n\n-- Shared from GP_notes")
        }

        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, shareText)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Share note via")
        startActivity(shareIntent)
    }
}
