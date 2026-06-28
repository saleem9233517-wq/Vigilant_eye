package com.example.fyp.model


data class AlertModel(
    val user_id: Int,
    val student_name: String,
    val reg_no: String,
    val section: String,
    val semester: String,
    val activity: String,
    val location: String
)