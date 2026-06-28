package com.example.fyp.model

data class CrossCameraResponse(
    val success: Boolean,
    val logs: List<CrossCameraLog>
)

data class CrossCameraLog(
    val regno: String,
    val name: String?,
    val camera_count: Int,
    val locations: String?,
    val last_detected: String?,
    val detect_img: String?,
    val detect_video: String?
)
