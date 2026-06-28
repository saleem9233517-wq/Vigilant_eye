package com.example.fyp.model

data class PendingPenaltyItem(
    val penalty_id: Int? = null,
    val student_name: String? = null,
    val regno: String? = null,
    val activity: String? = null,
    var penalty_message: String? = null,
    var isSelected: Boolean = false
)