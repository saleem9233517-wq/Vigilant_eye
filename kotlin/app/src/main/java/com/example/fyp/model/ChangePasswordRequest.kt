package com.example.fyp.model

data class ChangePasswordRequest(
    val username: String,
    val old_password: String,
    val new_password: String,
    val confirm_password: String
)