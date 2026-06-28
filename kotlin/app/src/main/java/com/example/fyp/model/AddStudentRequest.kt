package com.example.fyp.model

data class AddStudentRequest(

    val detection_id: Int,

    val name: String,

    val regno: String,

    val semester: String,

    val section: String
)