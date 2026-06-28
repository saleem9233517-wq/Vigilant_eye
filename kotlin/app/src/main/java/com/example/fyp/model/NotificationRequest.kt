package com.example.fyp.model

data class NotificationRequest(
    val date: String,
    val user_id: Int,

    val notifications: List<NotificationModel>?
)