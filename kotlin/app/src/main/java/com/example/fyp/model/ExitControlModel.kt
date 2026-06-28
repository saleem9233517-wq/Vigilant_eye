package com.example.fyp.model

data class ExitControlModel(
    val detection_id: Int? = null,
    val detected_activity: String? = null,
    val location: String? = null,
    val date: String? = null,
    val time: String? = null,
    val accuracy: Double? = null,
    val video_path: String? = null,
    val penalty_status: String? = null, // optional if you send it later

    val students: List<StudentModel>? = null
)