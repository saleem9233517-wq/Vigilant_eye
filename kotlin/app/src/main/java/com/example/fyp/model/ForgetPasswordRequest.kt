package com.example.fyp.model

import com.google.gson.annotations.SerializedName

data class ForgetPasswordRequest(

    @SerializedName("username")
    val username: String,

    @SerializedName("new_password")
    val newPassword: String
)
