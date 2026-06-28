//package com.example.fyp.model
//
//import com.google.gson.annotations.SerializedName
//
//data class AnalysisResponse(
//    val camera: String?,
//    val location: String?,
//    val activity: String?,
//    val confidence: Double?,
//    val students: List<Student>?
//)
//
//data class StudentItem(
//
//    @SerializedName("student_name")
//    val name: String,
//
//    @SerializedName("registration_number")
//    val regno: String
//)
//
////data class StudentItem(
////    val arid: String?,
////    val student_name: String?,
////    val semester: String?,
////    val section: String?
////)





//data class AnalysisResponse(
//    @SerializedName("camera")
//    val camera: String? = null,
//
//    @SerializedName("location")
//    val location: String? = null,
//
//    @SerializedName("activity")
//    val activity: String? = null,
//
//    @SerializedName("confidence")
//    val confidence: Double? = null,
//
//    @SerializedName("students")
//    val students: List<AnalysisStudent>? = null
//)
//
//data class AnalysisStudent(
//    @SerializedName("student_name")
//    val name: String? = null,
//
//    @SerializedName("registration_number")
//    val regno: String? = null,
//
//    @SerializedName("section")
//    val section: String? = null,
//
//    @SerializedName("semester")
//    val semester: Any? = null
//)

//
//package com.example.fyp.model
//
//import com.google.gson.annotations.SerializedName
//
//data class AnalysisResponse(
//
//    @SerializedName("camera_id")
//    val cameraId: Int?,
//
//    @SerializedName("camera_name")
//    val cameraName: String?,
//
//    @SerializedName("camera_ip")
//    val cameraIp: String?,
//
//    @SerializedName("camera_status")
//    val cameraStatus: String?,
//
//    @SerializedName("camera_direction")
//    val cameraDirection: String?,
//
//    @SerializedName("location_id")
//    val locationId: Int?,
//
//    @SerializedName("location_name")
//    val locationName: String?,
//
//    @SerializedName("activity")
//    val activity: String?,
//
//    @SerializedName("confidence")
//    val confidence: Double?,
//
//    @SerializedName("students")
//    val students: List<StudentItem>?
//)
//
//data class StudentItem(
//
//    @SerializedName("student_name")
//    val studentName: String?,
//
//    @SerializedName("registration_number")
//    val registrationNumber: String?,
//
//    @SerializedName("section")
//    val section: String?,
//
//    @SerializedName("semester")
//    val semester: String?
//)
//data class Student(
//
//    @SerializedName("student_name")
//    val studentName: String?,
//
//    @SerializedName("registration_number")
//    val registrationNumber: String?,
//
//    @SerializedName("section")
//    val section: String?,
//
//    @SerializedName("semester")
//    val semester: String?   // ✅ FIX
//)

package com.example.fyp.model

import com.google.gson.annotations.SerializedName

data class AnalysisResponse(

    @SerializedName("camera")
    val camera: String?,

    @SerializedName("location")
    val location: String?,

    @SerializedName("activity")
    val activity: String?,

    @SerializedName("confidence")
    val confidence: Double?,

    @SerializedName("students")
    val students: List<StudentItem>?
)

data class StudentItem(

    @SerializedName("arid")
    val arid: String?,

    @SerializedName("name")
    val name: String?,

    @SerializedName("semester")
    val semester: String?,

    @SerializedName("section")
    val section: String?,
    var isSelected: Boolean = false   // ✅ ADD THIS



)