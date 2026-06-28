//package com.example.fyp.model
//import com.google.gson.annotations.SerializedName
//data class Person(
//    val penalty_id: Int? = null,
//    val student_name: String? = null,
//    val regno: String? = null,
//    val section: String? = null,
//    val semester: String? = null,
//    var isSelected: Boolean = false
//)
//
//

package com.example.fyp.model

data class Person(
    val penalty_id: Int?,
    val name: String?,
    val registration_number: String?,
    val section: String?,
    var isSelected: Boolean = false
)