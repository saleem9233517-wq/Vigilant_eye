//package com.example.fyp.model
//data class LoginResponse(
//    val success: Boolean,
//    val message: String,
//    val user_id: Int,
//    val username: String,
//    val role: String,
//    val profile_image: String? = "" // optional
//)


//package com.example.fyp.model
//
//data class LoginResponse(
//    val message: String,
//    val username: String,
//    val user_id: Int,
//    val role: String
//)

package com.example.fyp.model

data class LoginResponse(

    val message: String,

    val user_id: Int,

    val role: String,

    val username: String? = null
)