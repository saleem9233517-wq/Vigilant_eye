package com.example.fyp.model

data class PenaltyRequest(
    val detection_id: Int,
    val penalty_message: String,
    val regno: String
)