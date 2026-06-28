package com.example.fyp.model

import com.google.gson.annotations.SerializedName

data class DeleteRequest(
    @SerializedName("detection_id")
    val detection_id: Int,
    val regno: String?
)