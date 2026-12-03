package com.remindr.app.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class DeadlineRepository(private val context: Context) {

    private val legacyKey = stringPreferencesKey("deadlines_json_v2")
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private fun keyForEmail(email: String?): Preferences.Key<String> {
        val clean = email?.trim()?.lowercase()?.replace(Regex("[^a-z0-9._-]"), "_")
        return if (clean.isNullOrBlank()) {
            legacyKey
        } else {
            stringPreferencesKey("deadlines_user_${clean}_v2")
        }
    }

    fun deadlinesFlowForUser(email: String?): Flow<List<Deadline>> {
        val userKey = keyForEmail(email)
        return context.remindrDataStore.data.map { prefs ->
            val raw = prefs[userKey]
            if (raw == null) {
                // Migrate legacy local deadlines on first login if present, otherwise sample starter items
                val legacy = prefs[legacyKey]
                if (legacy != null && email != null) {
                    runCatching { json.decodeFromString<List<Deadline>>(legacy) }
                        .getOrElse { defaultSampleDeadlines() }
                } else {
                    defaultSampleDeadlines()
                }
            } else {
                runCatching { json.decodeFromString<List<Deadline>>(raw) }
                    .getOrElse { emptyList() }
            }
        }
    }

    suspend fun getDeadlinesOnce(email: String? = null): List<Deadline> {
        val activeEmail = email ?: UserAccountStore(context).getActiveEmailOnce()
        return deadlinesFlowForUser(activeEmail).first()
    }

    suspend fun saveDeadlines(list: List<Deadline>, email: String? = null) {
        val activeEmail = email ?: UserAccountStore(context).getActiveEmailOnce()
        val encoded = json.encodeToString(list)
        context.remindrDataStore.edit { prefs ->
            prefs[keyForEmail(activeEmail)] = encoded
        }
    }

    suspend fun upsertDeadline(item: Deadline, email: String? = null): List<Deadline> {
        val activeEmail = email ?: UserAccountStore(context).getActiveEmailOnce()
        val current = getDeadlinesOnce(activeEmail).toMutableList()
        val idx = current.indexOfFirst { it.id == item.id }
        if (idx >= 0) {
            current[idx] = item
        } else {
            current.add(item)
        }
        saveDeadlines(current, activeEmail)
        return current
    }

    suspend fun deleteDeadline(id: String, email: String? = null): List<Deadline> {
        val activeEmail = email ?: UserAccountStore(context).getActiveEmailOnce()
        val updated = getDeadlinesOnce(activeEmail).filterNot { it.id == id }
        saveDeadlines(updated, activeEmail)
        return updated
    }

    suspend fun toggleCompleted(id: String, email: String? = null): Deadline? {
        val activeEmail = email ?: UserAccountStore(context).getActiveEmailOnce()
        val current = getDeadlinesOnce(activeEmail).toMutableList()
        val idx = current.indexOfFirst { it.id == id }
        if (idx < 0) return null
        val updated = current[idx].copy(completed = !current[idx].completed)
        current[idx] = updated
        saveDeadlines(current, activeEmail)
        return updated
    }

    suspend fun markCompleted(id: String, email: String? = null): Deadline? {
        val activeEmail = email ?: UserAccountStore(context).getActiveEmailOnce()
        val current = getDeadlinesOnce(activeEmail).toMutableList()
        val idx = current.indexOfFirst { it.id == id }
        if (idx < 0) return null
        val updated = current[idx].copy(completed = true)
        current[idx] = updated
        saveDeadlines(current, activeEmail)
        return updated
    }

    private fun defaultSampleDeadlines(): List<Deadline> {
        val now = System.currentTimeMillis()
        return listOf(
            Deadline(
                id = "d1",
                title = "Software Testing Quiz",
                course = "SWE-412",
                category = DeadlineCategory.QUIZ,
                dueAtMillis = now + 18L * 3600_000L,
                reminderOffsetMinutes = 30,
                notes = "White-box, cyclomatic complexity & path testing",
                completed = false
            ),
            Deadline(
                id = "d2",
                title = "Mobile App UI Assignment",
                course = "SWE-324",
                category = DeadlineCategory.ASSIGNMENT,
                dueAtMillis = now + 42L * 3600_000L,
                reminderOffsetMinutes = 60,
                notes = "Submit APK + documentation on BLC",
                completed = false
            ),
            Deadline(
                id = "d3",
                title = "Capstone Project Presentation",
                course = "SWE-499",
                category = DeadlineCategory.PRESENTATION,
                dueAtMillis = now + 4L * 86_400_000L,
                reminderOffsetMinutes = 180,
                notes = "Room 704 · Bring slides backup",
                completed = false
            )
        )
    }
}
