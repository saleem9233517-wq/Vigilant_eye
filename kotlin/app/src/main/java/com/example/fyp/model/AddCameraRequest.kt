package com.example.fyp.model

data class AddCameraRequest(
    val camera_name: String,
    val ipAddress: String,
    val direction: String,
    val location_name: String,
    val linked_cameras: List<Int> = emptyList()
)