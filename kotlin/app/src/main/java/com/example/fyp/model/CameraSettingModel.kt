package com.example.fyp.model

data class CameraSettingModel(
    val isActive: Boolean?,
    var ipAddress: String?,
    val camera_id: Int,
    val name: String,
    val rtsp_url: String,
    val status: String,
    var location: String
)