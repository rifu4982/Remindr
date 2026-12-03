package com.remindr.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

object CloudSyncService {

    private const val BASE_URL = "https://remindr-29379-default-rtdb.firebaseio.com"
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private fun keyFor(email: String): String =
        email.trim().lowercase().replace(Regex("[^a-z0-9_-]"), "_")

    suspend fun reportUserLogin(email: String, displayName: String) = withContext(Dispatchers.IO) {
        runCatching {
            val key = keyFor(email)
            val endpoint = "$BASE_URL/users/$key.json"
            val existing = getJson(endpoint)?.let {
                runCatching { json.decodeFromString<UserProfile>(it) }.getOrNull()
            }
            val now = System.currentTimeMillis()
            val cleanEmail = email.trim().lowercase()
            val cleanName = displayName.trim().ifBlank {
                existing?.displayName?.ifBlank { cleanEmail.substringBefore("@") }
                    ?: cleanEmail.substringBefore("@")
            }
            val updated = UserProfile(
                email = cleanEmail,
                displayName = cleanName,
                lastLoginMillis = now,
                loginCount = (existing?.loginCount ?: 0) + 1
            )
            putJson(endpoint, json.encodeToString(updated))
        }
    }

    suspend fun fetchAllUsers(): List<UserProfile>? = withContext(Dispatchers.IO) {
        runCatching {
            val raw = getJson("$BASE_URL/users.json") ?: return@withContext emptyList()
            if (raw.trim() == "null" || raw.isBlank()) return@withContext emptyList()
            val map = json.decodeFromString<Map<String, UserProfile>>(raw)
            map.values.sortedByDescending { it.lastLoginMillis }
        }.getOrNull()
    }

    suspend fun pushUserDeadlines(email: String, list: List<Deadline>) = withContext(Dispatchers.IO) {
        runCatching {
            val key = keyFor(email)
            putJson("$BASE_URL/deadlines/$key.json", json.encodeToString(list))
        }
    }

    suspend fun pullUserDeadlines(email: String): List<Deadline>? = withContext(Dispatchers.IO) {
        runCatching {
            val key = keyFor(email)
            val raw = getJson("$BASE_URL/deadlines/$key.json") ?: return@withContext null
            if (raw.trim() == "null" || raw.isBlank()) return@withContext null
            json.decodeFromString<List<Deadline>>(raw)
        }.getOrNull()
    }

    private fun getJson(urlStr: String): String? {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 6_000
            readTimeout = 6_000
            setRequestProperty("Accept", "application/json")
        }
        return try {
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun putJson(urlStr: String, body: String): Boolean {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "PUT"
            doOutput = true
            connectTimeout = 6_000
            readTimeout = 6_000
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
        }
        return try {
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            conn.responseCode in 200..299
        } finally {
            conn.disconnect()
        }
    }
}
