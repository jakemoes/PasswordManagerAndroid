package com.example.passwordmanager.crypto

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.PrivateKey
import java.security.PublicKey
import java.security.spec.MGF1ParameterSpec
import javax.crypto.Cipher
import javax.crypto.spec.OAEPParameterSpec
import javax.crypto.spec.PSource

data class EncryptedPayload(
    val ciphertext: ByteArray,
    val iv: ByteArray = ByteArray(0) // RSA braucht keinen IV
)

class PasswordCrypto {

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "password_manager_rsa_key"
        private const val TRANSFORMATION = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding"

        // Wichtig für Android KeyStore: MGF1 muss explizit auf SHA-1 gesetzt werden
        private val OAEP_SPEC = OAEPParameterSpec(
            "SHA-256",
            "MGF1",
            MGF1ParameterSpec.SHA1,
            PSource.PSpecified.DEFAULT
        )
    }

    private fun getKeyStore(): KeyStore {
        return KeyStore.getInstance(ANDROID_KEYSTORE).apply {
            load(null)
        }
    }

    private fun ensureKeyPairExists() {
        val keyStore = getKeyStore()
        if (keyStore.containsAlias(KEY_ALIAS)) return

        val generator = KeyPairGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_RSA,
            ANDROID_KEYSTORE
        )

        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setKeySize(2048)
            .setDigests(KeyProperties.DIGEST_SHA256, KeyProperties.DIGEST_SHA1)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_RSA_OAEP)
            .setUserAuthenticationRequired(true)
            .setUserAuthenticationParameters(
                0,
                KeyProperties.AUTH_BIOMETRIC_STRONG
            )
            .setInvalidatedByBiometricEnrollment(true)
            .build()

        generator.initialize(spec)
        generator.generateKeyPair()
    }

    private fun getPublicKey(): PublicKey {
        ensureKeyPairExists()
        return getKeyStore().getCertificate(KEY_ALIAS).publicKey
    }

    private fun getPrivateKey(): PrivateKey {
        ensureKeyPairExists()
        return getKeyStore().getKey(KEY_ALIAS, null) as PrivateKey
    }

    fun deleteKey() {
        val keyStore = getKeyStore()
        if (keyStore.containsAlias(KEY_ALIAS)) {
            keyStore.deleteEntry(KEY_ALIAS)
        }
    }


     //Verschlüsselt direkt mit dem Public Key – OHNE Fingerabdruck.

    fun encrypt(plaintext: String): EncryptedPayload {
        try {
            // Prüft nur die Gültigkeit des Private Keys
            initDecryptCipher()
        } catch (e: android.security.keystore.KeyPermanentlyInvalidatedException) {
            // Alter Schlüssel ist tot -> löschen, getPublicKey() erzeugt dann einen neuen
            deleteKey()
        }

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getPublicKey(), OAEP_SPEC)
        val ciphertext = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
        return EncryptedPayload(ciphertext = ciphertext)
    }


     //Bereitet den Cipher mit dem geschützten Private Key für BiometricPrompt vor.

    fun initDecryptCipher(): Cipher {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getPrivateKey(), OAEP_SPEC)
        return cipher
    }

    fun decrypt(ciphertext: ByteArray, unlockedCipher: Cipher): String {
        val plainBytes = unlockedCipher.doFinal(ciphertext)
        return String(plainBytes, Charsets.UTF_8)
    }
}