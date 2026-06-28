//package com.example.fyp.model
//
//data class SimpleResponse(
//    val message: String,
//    val detection_id: Int,
//    val penalty_status: String,
//    val ecl_status: String,
//    val error: String,
//    val deleted_count: Int
//)

package com.example.fyp.model

data class SimpleResponse(
//    val message: String?,
    val penalty_id: Int?,
    val status: String?,
    val penalty_message: String?,
    val message: String

)