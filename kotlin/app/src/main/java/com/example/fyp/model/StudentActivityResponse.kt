package com.example.fyp.model

data class StudentActivityResponse(

    val aridno: String?,
    val student: Student?,
    val filter: Filter?,
    val counts: Counts?,
    val activities: List<ActivityItem>?
)

//data class Student(
//    val aridno: String?,
//    val name: String?,
//    val semester: String?,
//    val section: String?,
//    val phone: String?
//)

data class Filter(
    val start_date: String?,
    val end_date: String?
)

data class Counts(
    val total: Int?,
    val pending: Int?,
    val resolved: Int?
)

data class ActivityItem(
    val detection_id: Int?,
    val activity: String?,
    val status: String?,
    val date: String?,
    val time: String?,
    val accuracy: Double?,
    val location: String?,
    val detect_image: String?,
    val detect_video: String?
)