package com.example.fyp.model


data class DCDashboardResponse(
    val total_cameras: Int? = 0,
    val active_cameras: Int? = 0,
    val inactive_cameras: Int? = 0,
    val cameras: List<CameraModel>? = listOf()
)
