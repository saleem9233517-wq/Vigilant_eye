package com.example.fyp.model

data class CreateAdminRequest(
    val name: String,
    val username: String,
    val password: String,
    val email: String
)