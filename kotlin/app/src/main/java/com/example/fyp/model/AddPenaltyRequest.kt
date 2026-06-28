package com.example.fyp.model

data class AddPenaltyRequest(
    val detection_id: Int,
    val penalty_message: String,
    val regno: String
)