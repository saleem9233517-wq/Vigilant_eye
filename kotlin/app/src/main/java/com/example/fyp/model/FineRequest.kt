package com.example.fyp.model

data class FineRequest(
    val detection_ids: List<Int>,
    val fine_amount: Int
)