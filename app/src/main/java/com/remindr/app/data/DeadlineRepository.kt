package com.remindr.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class DeadlineRepository(private val context: Context) {

    private val deadlinesKey = stringPreferencesKey("deadlines_json_v2")
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    val deadlinesFlow: Flow<List<Deadline>> = context.remindrDataStore.data.map { prefs ->
        val raw = prefs[deadlinesKey]
        if (raw == null) {
            defaultSampleDeadlines()
        } else {
            runCatching { json.decodeFromString<List<Deadline>>(raw) }
                .getOrElse { emptyList() }
        }
    }

    suspend fun getDeadlinesOnce(): List<Deadline> = deadlinesFlow.first()

    suspend fun saveDeadlines(list: List<Deadline>) {
        val encoded = json.encodeToString(list)
        context.remindrDataStore.edit { prefs ->
            prefs[deadlinesKey] = encoded
        }
    }

    suspend fun upsertDeadline(item: Deadline): List<Deadline> {
        val current = getDeadlinesOnce().toMutableList()
        val idx = current.indexOfFirst { it.id == item.id }
        if (idx >= 0) {
            current[idx] = item
        } else {
            current.add(item)
        }
        saveDeadlines(current)
        return current
    }

    suspend fun deleteDeadline(id: String): List<Deadline> {
        val updated = getDeadlinesOnce().filterNot { it.id == id }
        saveDeadlines(updated)
        return updated
    }

    suspend fun toggleCompleted(id: String): Deadline? {
        val current = getDeadlinesOnce().toMutableList()
        val idx = current.indexOfFirst { it.id == id }
        if (idx < 0) return null
        val updated = current[idx].copy(completed = !current[idx].completed)
        current[idx] = updated
        saveDeadlines(current)
        return updated
    }

    suspend fun markCompleted(id: String): Deadline? {
        val current = getDeadlinesOnce().toMutableList()
        val idx = current.indexOfFirst { it.id == id }
        if (idx < 0) return null
        val updated = current[idx].copy(completed = true)
        current[idx] = updated
        saveDeadlines(current)
        return updated
    }

    private fun defaultSampleDeadlines(): List<Deadline> {
        val now = System.currentTimeMillis()
        return listOf(
            Deadline(
                id = "d1",
                title = "Software Testing Final Exam",
                course = "SWE-412",
                category = DeadlineCategory.EXAM,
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
