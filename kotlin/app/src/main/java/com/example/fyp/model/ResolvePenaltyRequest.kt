package com.example.fyp.model

data class ResolvePenaltyRequest(
    val detection_id: Int,
    val status: String,
    val remark: String
)