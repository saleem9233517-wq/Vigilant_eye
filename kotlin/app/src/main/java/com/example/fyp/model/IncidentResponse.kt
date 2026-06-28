package com.example.fyp.model

data class IncidentResponse(
    val id: Int,
    val title: String,
    val location: String,
    val date_time: String,
    val persons: List<Person>
)

