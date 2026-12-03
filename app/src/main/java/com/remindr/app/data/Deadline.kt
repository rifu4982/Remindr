package com.remindr.app.data

import kotlinx.serialization.Serializable

@Serializable
enum class DeadlineCategory(val label: String) {
    QUIZ("Quiz"),
    EXAM("Exam"),
    PRESENTATION("Presentation"),
    ASSIGNMENT("Assignment"),
    MIDTERM("Midterm"),
    FINAL("Final")
}

@Serializable
data class Deadline(
    val id: String,
    val title: String,
    val course: String = "",
    val category: DeadlineCategory = DeadlineCategory.EXAM,
    val dueAtMillis: Long,
    val reminderOffsetMinutes: Int = 30,
    val notes: String = "",
    val completed: Boolean = false
) {
    val triggerAtMillis: Long
        get() = dueAtMillis - reminderOffsetMinutes * 60_000L
}
