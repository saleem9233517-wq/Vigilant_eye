//package com.example.fyp.model
//
//data class CameraModel(
//    val cameras: String? = null,
//    val id: Int? = null,
//    val rtsp_url: String? = null,
//    val placeno: String? = null,
//    var name: String? = null,
//    val ipAddress: String? = null,
//    val status: String? = null,
//    val location_id: Int? = null,
//    val camera_name: String? = null,
//    val active_time: String? = null,
//    val image_url: String? = null,
//    val time: String? = null,
//    val camera_id: Int? = null,
//    var ip: String? = null,
//    val location: String? = null,
//    val camera_name: String?,
//    val location: String?,
//    val rtsp_url: String?
//
//)



package com.example.fyp.model

data class CameraModel(

    val camera_id: Int? = null,
    val camera_name: String? = null,
    var location: String? = null,
    val status: String? = null,
    var rtsp_url: String? = null,
    val time: String? = null

)

