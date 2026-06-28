package com.example.fyp.model

data class UpdateFineRequest(

    val penalty_id: Int?,

    val status: String,

    val penalty_message: String
)