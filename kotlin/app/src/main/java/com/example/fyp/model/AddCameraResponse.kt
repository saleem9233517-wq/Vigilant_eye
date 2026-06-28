package com.example.fyp.model

data class AddCameraResponse(
    val message: String? = null,
    val new_camera_id: Int? = null,
    val location: String? = null,
    val linked_with: List<Int>? = null,
    val error: String? = null
)