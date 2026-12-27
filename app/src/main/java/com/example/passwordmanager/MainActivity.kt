package com.example.passwordmanager

import android.os.Bundle
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.fragment.app.FragmentActivity
import com.example.passwordmanager.crypto.BiometricLauncher
import com.example.passwordmanager.crypto.BiometricStatus
import com.example.passwordmanager.crypto.PasswordCrypto
import com.example.passwordmanager.data.PasswordStore
import com.example.passwordmanager.ui.AddPasswordScreen
import com.example.passwordmanager.ui.DetailUiState
import com.example.passwordmanager.ui.PasswordDetailScreen
import com.example.passwordmanager.ui.PasswordListItem
import com.example.passwordmanager.ui.PasswordListScreen

private sealed interface Screen {
    data object List : Screen
    data object Add : Screen
    data class Detail(val item: PasswordListItem) : Screen
}

class MainActivity : FragmentActivity() {

    private lateinit var store: PasswordStore
    private val crypto = PasswordCrypto()
    private val biometric = BiometricLauncher()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = PasswordStore(applicationContext)

        setContent {
            MaterialTheme {
                PasswordManagerApp()
            }
        }
    }

    @Composable
    private fun PasswordManagerApp() {
        var currentScreen by remember { mutableStateOf<Screen>(Screen.List) }
        var entries by remember { mutableStateOf(loadListItems()) }
        var detailState by remember { mutableStateOf<DetailUiState>(DetailUiState.Locked) }

        when (val screen = currentScreen) {
            is Screen.List -> {
                PasswordListScreen(
                    entries = entries,
                    onAddClick = { currentScreen = Screen.Add },
                    onEntryClick = { item ->
                        detailState = DetailUiState.Locked
                        currentScreen = Screen.Detail(item)
                        unlockEntry(item.id) { newState -> detailState = newState }
                    }
                )
            }

            is Screen.Add -> {
                AddPasswordScreen(
                    onCancel = { currentScreen = Screen.List },
                    onSave = { title, username, password ->
                        saveEntry(title, username, password) {
                            entries = loadListItems()
                            currentScreen = Screen.List
                        }
                    }
                )
            }

            is Screen.Detail -> {
                PasswordDetailScreen(
                    entry = screen.item,
                    state = detailState,
                    onBack = {
                        detailState = DetailUiState.Locked
                        currentScreen = Screen.List
                    },
                    onRetry = {
                        detailState = DetailUiState.Locked
                        unlockEntry(screen.item.id) { newState -> detailState = newState }
                    },
                    onDelete = {
                        store.delete(screen.item.id)
                        entries = loadListItems()
                        currentScreen = Screen.List
                    },
                    onRecreate = {
                        // Ungültigen Key & Eintrag entfernen, dann direkt neu anlegen
                        crypto.deleteKey()
                        store.delete(screen.item.id)
                        entries = loadListItems()
                        currentScreen = Screen.Add
                    }
                )
            }
        }
    }

    private fun loadListItems(): List<PasswordListItem> {
        return store.getAll().map { it.toListItem() }
    }

    private fun saveEntry(
        title: String,
        username: String,
        password: String,
        onSaved: () -> Unit
    ) {
        if (!checkBiometricReady()) return

        try {
            val payload = crypto.encrypt(password)
            store.add(
                title = title,
                username = username,
                ciphertext = payload.ciphertext,
                iv = payload.iv
            )
            onSaved()
        } catch (e: Exception) {
            showToast("Verschlüsselung fehlgeschlagen: ${e.message}")
        }
    }

    private fun unlockEntry(
        entryId: String,
        onStateChange: (DetailUiState) -> Unit
    ) {
        val stored = store.getById(entryId)
        if (stored == null) {
            onStateChange(DetailUiState.Canceled("Eintrag nicht gefunden", "Der Eintrag existiert nicht mehr."))
            return
        }

        if (!checkBiometricReady()) {
            onStateChange(
                DetailUiState.Canceled(
                    title = "Biometrie nicht verfügbar",
                    message = "Bitte richte zuerst einen Fingerabdruck in den Geräte-Einstellungen ein."
                )
            )
            return
        }

        val cipher = try {
            crypto.initDecryptCipher()
        } catch (e: KeyPermanentlyInvalidatedException) {
            onStateChange(DetailUiState.KeyInvalidated)
            return
        } catch (e: Exception) {
            onStateChange(DetailUiState.Canceled("Fehler", e.message ?: "Unbekannter Fehler"))
            return
        }

        biometric.authenticate(
            activity = this,
            title = stored.title,
            subtitle = "Fingerabdruck zum Entsperren des Passworts",
            cipher = cipher,
            onSucceeded = { unlockedCipher ->
                try {
                    val plainPassword = crypto.decrypt(stored.ciphertext, unlockedCipher)
                    onStateChange(DetailUiState.Unlocked(plainPassword))
                } catch (e: Exception) {
                    onStateChange(
                        DetailUiState.Canceled(
                            title = "Entschlüsselung fehlgeschlagen",
                            message = "Das Passwort konnte nicht entschlüsselt werden."
                        )
                    )
                }
            },
            onCanceled = {
                onStateChange(DetailUiState.Canceled())
            },
            onError = { message ->
                onStateChange(DetailUiState.Canceled("Authentifizierung fehlgeschlagen", message))
            }
        )
    }

    private fun checkBiometricReady(): Boolean {
        return when (biometric.checkAvailability(this)) {
            BiometricStatus.AVAILABLE -> true
            BiometricStatus.NONE_ENROLLED -> {
                showToast("Kein Fingerabdruck eingerichtet. Bitte in den Einstellungen anlegen.")
                false
            }
            BiometricStatus.UNAVAILABLE -> {
                showToast("Starke Biometrie (Class 3) ist auf diesem Gerät nicht verfügbar.")
                false
            }
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}