package com.example.fyp.model
data class Penalty(
    val incident: String,
    val location: String,
    val date: String,
    val time: String,
    val status: String,
    val description: String,
    val userId: Int   // 🔴 THIS MUST BE Int
)
