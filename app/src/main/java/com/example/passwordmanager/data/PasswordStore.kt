package com.example.passwordmanager.data

import android.content.Context
import android.util.Base64
import com.example.passwordmanager.ui.PasswordListItem
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class StoredPasswordEntry(
    val id: String,
    val title: String,
    val username: String,
    val ciphertext: ByteArray,
    val iv: ByteArray
) {
    fun toListItem(): PasswordListItem = PasswordListItem(
        id = id,
        title = title,
        username = username
    )
}

class PasswordStore(context: Context) {

    companion object {
        private const val PREFS_NAME = "password_vault"
        private const val KEY_ENTRIES = "entries"
    }

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /**
     * Liefert alle gespeicherten Einträge (Passwörter bleiben verschlüsselt).
     */
    fun getAll(): List<StoredPasswordEntry> {
        val rawJson = prefs.getString(KEY_ENTRIES, null) ?: return emptyList()
        val array = JSONArray(rawJson)
        val result = mutableListOf<StoredPasswordEntry>()

        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            result.add(
                StoredPasswordEntry(
                    id = obj.getString("id"),
                    title = obj.getString("title"),
                    username = obj.getString("username"),
                    ciphertext = Base64.decode(obj.getString("ciphertext"), Base64.NO_WRAP),
                    iv = Base64.decode(obj.getString("iv"), Base64.NO_WRAP)
                )
            )
        }
        return result
    }

    fun getById(id: String): StoredPasswordEntry? {
        return getAll().find { it.id == id }
    }

    /**
     * Speichert einen neuen Eintrag (nur Chiffrat + IV, niemals Klartext).
     */
    fun add(
        title: String,
        username: String,
        ciphertext: ByteArray,
        iv: ByteArray
    ): StoredPasswordEntry {
        val entry = StoredPasswordEntry(
            id = UUID.randomUUID().toString(),
            title = title,
            username = username,
            ciphertext = ciphertext,
            iv = iv
        )
        val updated = getAll() + entry
        saveAll(updated)
        return entry
    }

    fun delete(id: String) {
        val updated = getAll().filterNot { it.id == id }
        saveAll(updated)
    }

    private fun saveAll(entries: List<StoredPasswordEntry>) {
        val array = JSONArray()
        for (entry in entries) {
            val obj = JSONObject().apply {
                put("id", entry.id)
                put("title", entry.title)
                put("username", entry.username)
                put("ciphertext", Base64.encodeToString(entry.ciphertext, Base64.NO_WRAP))
                put("iv", Base64.encodeToString(entry.iv, Base64.NO_WRAP))
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_ENTRIES, array.toString()).apply()
    }
}