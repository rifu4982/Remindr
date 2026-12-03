package com.remindr.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class UserProfile(
    val email: String,
    val displayName: String = "",
    val lastLoginMillis: Long = 0L,
    val loginCount: Int = 1
) {
    val normalizedKey: String
        get() = email.trim().lowercase().replace(Regex("[^a-z0-9._-]"), "_")

    val initial: String
        get() = (displayName.trim().firstOrNull() ?: email.trim().firstOrNull() ?: 'U')
            .uppercaseChar().toString()
}

class UserAccountStore(private val context: Context) {

    private val activeEmailKey = stringPreferencesKey("active_user_email_v1")
    private val profilesJsonKey = stringPreferencesKey("saved_user_profiles_v1")
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    val savedProfilesFlow: Flow<List<UserProfile>> = context.remindrDataStore.data.map { prefs ->
        val raw = prefs[profilesJsonKey] ?: return@map emptyList()
        runCatching { json.decodeFromString<List<UserProfile>>(raw) }
            .getOrElse { emptyList() }
            .sortedByDescending { it.lastLoginMillis }
    }

    val activeUserFlow: Flow<UserProfile?> = context.remindrDataStore.data.map { prefs ->
        val activeEmail = prefs[activeEmailKey]?.trim()?.lowercase()
        if (activeEmail.isNullOrBlank()) return@map null
        val profiles = prefs[profilesJsonKey]?.let { raw ->
            runCatching { json.decodeFromString<List<UserProfile>>(raw) }.getOrNull()
        }.orEmpty()
        profiles.firstOrNull { it.email.equals(activeEmail, ignoreCase = true) }
            ?: UserProfile(email = activeEmail, displayName = activeEmail.substringBefore("@"))
    }

    suspend fun getActiveEmailOnce(): String? {
        return context.remindrDataStore.data.first()[activeEmailKey]?.trim()?.lowercase()
            ?.takeIf { it.isNotBlank() }
    }

    suspend fun signIn(email: String, displayName: String = "") {
        val cleanEmail = email.trim().lowercase()
        val now = System.currentTimeMillis()

        context.remindrDataStore.edit { prefs ->
            val currentList = prefs[profilesJsonKey]?.let { raw ->
                runCatching { json.decodeFromString<List<UserProfile>>(raw) }.getOrNull()
            }.orEmpty().toMutableList()

            val existingIdx = currentList.indexOfFirst { it.email.equals(cleanEmail, ignoreCase = true) }
            if (existingIdx >= 0) {
                val prev = currentList[existingIdx]
                val updatedName = displayName.trim().ifBlank { prev.displayName.ifBlank { cleanEmail.substringBefore("@") } }
                currentList[existingIdx] = prev.copy(
                    displayName = updatedName,
                    lastLoginMillis = now,
                    loginCount = prev.loginCount + 1
                )
            } else {
                val cleanName = displayName.trim().ifBlank { cleanEmail.substringBefore("@") }
                currentList.add(
                    0,
                    UserProfile(
                        email = cleanEmail,
                        displayName = cleanName,
                        lastLoginMillis = now,
                        loginCount = 1
                    )
                )
            }

            prefs[profilesJsonKey] = json.encodeToString(currentList)
            prefs[activeEmailKey] = cleanEmail
        }
    }

    suspend fun signOut() {
        context.remindrDataStore.edit { prefs ->
            prefs.remove(activeEmailKey)
        }
    }
}
