package com.example.passwordmanager.crypto

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import javax.crypto.Cipher

enum class BiometricStatus {
    AVAILABLE,
    NONE_ENROLLED,
    UNAVAILABLE
}

class BiometricLauncher {

    fun checkAvailability(context: Context): BiometricStatus {
        val manager = BiometricManager.from(context)
        return when (manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)) {
            BiometricManager.BIOMETRIC_SUCCESS -> BiometricStatus.AVAILABLE
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricStatus.NONE_ENROLLED
            else -> BiometricStatus.UNAVAILABLE
        }
    }

    fun authenticate(
        activity: FragmentActivity,
        title: String,
        subtitle: String,
        cipher: Cipher,
        onSucceeded: (Cipher) -> Unit,
        onCanceled: () -> Unit,
        onError: (String) -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(activity)

        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                val unlockedCipher = result.cryptoObject?.cipher
                if (unlockedCipher != null) {
                    onSucceeded(unlockedCipher)
                } else {
                    onError("Kein freigeschalteter Cipher im Ergebnis.")
                }
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                when (errorCode) {
                    BiometricPrompt.ERROR_USER_CANCELED,
                    BiometricPrompt.ERROR_NEGATIVE_BUTTON -> onCanceled()
                    BiometricPrompt.ERROR_LOCKOUT -> onError("Zu viele Fehlversuche. Bitte 30 Sekunden warten.")
                    BiometricPrompt.ERROR_LOCKOUT_PERMANENT -> onError("Biometrie dauerhaft gesperrt. Bitte Gerät erst per PIN entsperren.")
                    BiometricPrompt.ERROR_NO_BIOMETRICS -> onError("Kein Fingerabdruck am Gerät eingerichtet.")
                    else -> onError(errString.toString())
                }
            }

            override fun onAuthenticationFailed() {
                // Finger nicht erkannt – System-Dialog bleibt offen.
            }
        }

        val prompt = BiometricPrompt(activity, executor, callback)

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButtonText("Abbrechen")
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            .build()

        prompt.authenticate(promptInfo, BiometricPrompt.CryptoObject(cipher))
    }
}