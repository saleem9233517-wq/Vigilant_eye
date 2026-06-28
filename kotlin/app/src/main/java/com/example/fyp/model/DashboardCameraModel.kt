package com.example.fyp.model

data class DashboardCameraModel(
    val boxId: Int,
    var selectedCameraId: String = "",
    var cameraName: String = "",
    var location: String = "",
    var streamUrl: String = ""
)