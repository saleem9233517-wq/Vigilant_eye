package com.example.fyp.model

import com.google.gson.annotations.SerializedName

data class DetectionItem(

    @SerializedName("detection_id")
    val detectionId: Int?,

    @SerializedName("detected_activity")
    val detectedActivity: String?,

    @SerializedName("location")
    val location: String?,

    @SerializedName("date")
    val date: String?,

    @SerializedName("time")
    val time: String?,

    @SerializedName("accuracy")
    val accuracy: Double?,

    @SerializedName("video_path")
    val videoPath: String?,

    @SerializedName("video_url")   // 🔥 ADD THIS
    val videoUrl: String?,

    @SerializedName("students")
    var students: List<Student>?,

    var isSelected: Boolean = false
)

data class Student(

//    @SerializedName("student_name")
//    var studentName: String?,
//
//    @SerializedName("registration_number")
//    var registrationNumber: String?,
//
//    @SerializedName("section")
//    var section: String?,
//
//    @SerializedName("semester")
//    var semester: String? ,  // ✅ FIX
//
//
//    var isSelected: Boolean = false
//
// ✅ MUST BE HERE


    @SerializedName("student_name")
    var studentName: String? = null,
    val name: String? = null,

    val aridno: String?,
    @SerializedName("registration_number")
    var registrationNumber: String? = null,

    @SerializedName("section")
    var section: String? = null,

    @SerializedName("semester")
    var semester: String? = null,

    @SerializedName("location")
    var location: String? = null,

    @SerializedName("accuracy")
    var accuracy: String? = null,

    var isSelected: Boolean = false
)




data class StudentModel(
    val student_name: String? = null,
    val registration_number: String? = null,
    val section: String? = null,
    val semester: String? = null,
    var isSelected: Boolean = false   // ✅ ADD THIS
)