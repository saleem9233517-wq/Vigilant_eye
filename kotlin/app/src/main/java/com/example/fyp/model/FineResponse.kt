//package com.example.fyp.model
//
//import com.google.gson.annotations.SerializedName
//
//
//
//data class FineResponse(
//    val incident_title: String? = null,
//    val location: String? = null,
//    val persons: List<Person>? = null
//)
//
//
//

package com.example.fyp.model

data class FineResponse(
    val incident_title: String?,
    val location: String?,
    val persons: List<Person>?
)