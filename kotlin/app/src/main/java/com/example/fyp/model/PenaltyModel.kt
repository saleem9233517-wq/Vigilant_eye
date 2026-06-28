//package com.example.fyp.model
//
//import com.google.gson.annotations.SerializedName
//
//data class PenaltyModel(
//    val student_name: String?,
//    val PenaltyID: Int?,
//    var penalty_message: String?,
//    @SerializedName("Status")
//    val status: String?,
//    val activity: String?,
//    val detection_date: String?,
//    val location: String?,
//    val date: String?,
//    val time: String?,
//    val userId: Int?,
//    val penalty_id: Int,
//
//    val detection_id: Int,
//    val regno: String,
//    val section: String,
//    var isSelected: Boolean = false
//
//
//
//
//)
//
//
//data class PenaltyModel(
//
//    @SerializedName("penalty_id")
//    val penalty_id: Int? = null,
//
//    @SerializedName("student_name")
//    val student_name: String? = null,
//
//    @SerializedName("registration_number")
//    val regno: String? = null,
//
//    @SerializedName("section")
//    val section: String? = null,
//
//    @SerializedName("penalty_message")
//    var penalty_message: String? = null,
//
//    var isSelected: Boolean = false
//)
//
package com.example.fyp.model

import com.google.gson.annotations.SerializedName

data class PenaltyModel(

    @SerializedName("penalty_id")
    val penalty_id: Int? = null,

    @SerializedName("student_name")
    val student_name: String? = null,

    @SerializedName("registration_number")
    val regno: String? = null,



    @SerializedName("section")
    val section: String? = null,

    @SerializedName("activity")
    val activity: String? = null,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("penalty_message")
    var penalty_message: String? = null,

    @SerializedName("detection_date")
    val detection_date: String? = null,

    @SerializedName("location")
    val location: String? = null,

    @SerializedName("date")
    val date: String? = null,

    @SerializedName("time")
    val time: String? = null,

    @SerializedName("userId")
    val userId: Int? = null,

    @SerializedName("detection_id")
    val detection_id: Int? = null,

//    @SerializedName("class_section")
//    val section: String? = null,


    var isSelected: Boolean = false
)