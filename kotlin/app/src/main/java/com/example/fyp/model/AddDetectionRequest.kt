package com.example.fyp.model
//data class AddDetectionRequest(
//
//    val detection_id: Int,
//
//    val old_regno: String,
//
//    val student_name: String,
//
//    val regno: String,
//
//    val section: String,
//    val semester: String,
//    val location: String,
//    val accuracy: String
//)

//

//data class AddDetectionRequest(
//    val detection_id: Int,
//    val old_regno: String,
//    val student_name: String,
//    val regno: String,
//    val section: String,
//    val semester: String,
//    val location: String,
//    val accuracy: String
//)



import com.google.gson.annotations.SerializedName

data class AddDetectionRequest(
    @SerializedName("detection_id")
    val detection_id: Int,

    @SerializedName("old_regno")
    val old_regno: String,

    @SerializedName("student_name")
    val student_name: String,

    @SerializedName("regno")
    val regno: String,

    @SerializedName("section")
    val section: String,

    @SerializedName("semester")
    val semester: String,

    @SerializedName("location")
    val location: String,

    @SerializedName("accuracy")
    val accuracy: String
)