package com.lron.model

import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

enum class Priority {
    Low, Medium, High, Vital
}

enum class Status {
    NotStarted, InProgress, Completed
}

@Serializable
data class Task(
    @SerialName("_id") val id: String? = null,
    val title: String,
    val description: String,
    val priority: Priority = Priority.Low,
    val status: Status = Status.NotStarted,
    val dueDate: LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault()).plus(7, DateTimeUnit.DAY),
)