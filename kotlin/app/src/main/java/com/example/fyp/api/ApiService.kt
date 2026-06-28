package com.example.fyp.api

import retrofit2.http.GET
import retrofit2.http.Path




import PendingPenaltyResponse
import com.example.fyp.model.AddCameraRequest
import com.example.fyp.model.AddCameraResponse
import com.example.fyp.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.*

interface ApiService {

    // ================= LOGIN =================
    @POST("login")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    // ================= PASSWORD =================
    @POST("update-password")
    fun changePassword(
        @Body body: ChangePasswordRequest
    ): Call<ChangePasswordResponse>


    @POST("forgetPassword")
    fun forgetPassword(@Body request: ChangePasswordRequest): Call<Map<String, String>>

    // ================= PENALTIES =================
    @POST("penalties_by_user")
    fun getPenalties(@Body body: Map<String, Int>): Call<List<PenaltyModel>>

    @GET("get_fine_data")
    fun getFineData(): Call<FineResponse>


//    @GET("pending_penalties")
//    fun showAllPendingPenalties(): Call<PendingPenaltyResponse>

    @GET("pending_penalties/{user_id}")
    fun showAllPendingPenalties(
        @Path("user_id") userId: Int
    ): Call<PendingPenaltyResponse>

//    @PUT("update_pending_penalties")
//    fun updatePendingPenalty(
//        @Body request: UpdateFineRequest
//    ): Call<SimpleResponse>

    @Headers("Content-Type: application/json")
    @PUT("update_pending_penalties/{user_id}")
    fun updatePendingPenalty(
        @Path("user_id") userId: Int,
        @Body request: UpdateFineRequest
    ): Call<SimpleResponse>

//    @GET("detections_without_penalty_cases/{userId}")
//    suspend fun getDetectionsWithoutPenalty(
//        @Path("userId") userId: String
//    ): Response<ResponseBody>



    @POST("add_penalty")
    fun addPenalty(
        @Body body: PenaltyRequest
    ): Call<Void>

//    @POST("resolve_penalty")
//    fun resolvePenalty(
//        @Body request: ResolvePenaltyRequest
//    ): Call<SimpleResponse>

//    @GET("resolved_penalties")
//    fun getResolvedPenalties(): Call<List<PenaltyModel>>



    @PUT("resolve_penalty")
    fun resolvePenalty(
        @Body body: HashMap<String, Int>
    ): Call<Map<String, Any>>


    @POST("add_student_to_detection")
    fun addStudentToDetection(
        @Body request: AddStudentRequest
    ): Call<Map<String, Any>>

    @POST("detection/update_student_in_detection")
    fun updateDetectionPerson(
        @Body request: AddDetectionRequest
    ): Call<Void>


//    @PUT("resolve_penalty")
//    fun resolvePenalty(
//        @Body request: ResolvePenaltyRequest
//    ): Call<SimpleResponse>

    @Multipart
    @POST("detect_activity")
    fun analyzeVideo(
        @Part video: MultipartBody.Part,
        @Part("camera_id") cameraId: RequestBody
    ): Call<AnalysisResponse>




    @GET("student_activity/{aridno}")
    fun getStudentActivity(
        @Path("aridno") aridno: String,
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null
    ): Call<StudentActivityResponse>



    @POST("start_stream")
    fun startStream(
        @Body request: Map<String, String>
    ): Call<Map<String, String>>




    @GET("pending_penalties")
    fun getPendingPenalties(): Call<PendingPenaltyResponse>

    // ================= NOTIFICATIONS =================
//    @POST("notifications_by_user")
//    fun getStudentNotifications(@Body body: Map<String, String>): Call<NotificationResponse>

    @POST("notifications_by_user")
    fun getStudentNotifications(@Body body: Map<String, String>): Call<NotificationResponse>
    fun getDCNotifications(
        @Body body: Map<String, String>
    ): Call<NotificationResponse>


    // ================= EXIT CONTROL =================
    @GET("guard/detections")
    fun detections_pending_not_allowed(): Call<List<ExitControlModel>>


    @GET("show_ecl_record")
    fun showEclRecord(): Call<List<ExitControlModel>>

//    @POST("notifications_by_user")
//    fun getDCNotifications(
//        @Body body: Map<String, String>
//    ): Call<NotificationResponse>




    @GET("get_cameras")
    fun getCamerasLegacy(): Call<CameraResponse>

    @POST("live_camera")
    fun liveCamera(
        @Body request: LiveCameraRequest
    ): Call<Map<String, String>>



    @GET("get_cameras")
    fun getCameras(): Call<AllCameraResponse>


//    @GET("pending_or_not_allowed")
//    fun getPendingOrNotAllowed():
//            Call<List<CombinedModel>>




    // ================= DC =================
    @GET("discipline_dashboard")
    fun getDashboard(): Call<DCDashboardResponse>



    // ================= CAMERA / ANALYTICS =================


    @PUT("update_camera/{id}")
    fun updateCamera(
        @Path("id") id: Int,
        @Body request: AddCameraRequest
    ): Call<AddCameraResponse>

    @GET("get_locations")
    fun getLocations(): Call<LocationResponse>


    @GET("camera_stats")
    fun getCameraStats(): Call<CameraStatsResponse>

    @GET("camera_overview")
    fun getCameraOverview(): Call<CameraStatsResponse>

    @GET("all_camera")
    fun getAllCameras(): Call<AllCameraResponse>



    // ================= RESOLVE PENALTY =================
//    @POST("resolve-penalty")
//    fun resolvePenalty(
//        @Body request: Map<String, Int>
//    ): Call<SimpleResponse>

    @GET("all_penalties")
    fun getAllPenalties(): Call<List<PenaltyModel>>

//    @PUT("resolve_penalty")
//    fun resolvePenalty(
//        @Body body: Map<String, Any>
//    ): Call<Map<String, Any>>


//    @POST("resolvePenalty")
//    fun resolvePenalty(@Body data: ResolvePenaltyRequest)

//    @GET("show_all_pending_penalties")
//    fun showAllPendingPenalties(): Call<PendingPenaltyResponse>


//    @GET("all_penalties_grouped")
//    fun getGroupedPenalties(): Call<GroupedPenaltyResponse>

    // ================= DETECTIONS =================
    @POST("add_penalty_to_detection")
    fun addPenaltyToDetection(@Body request: AddPenaltyRequest): Call<SimpleResponse>

    @POST("remove_wrong_person")
    fun removeWrongPerson(
        @Body request: WrongDetectionRequest
    ): Call<Void>

    @POST("add_detection_person")
    fun addDetectionPerson(
        @Body request: AddDetectionRequest
    ): Call<Void>







        // ================= DETECTIONS =================
        @GET("detections_without_penalty_cases/{userId}")
        suspend fun getDetections(
            @Path("userId") userId: String
        ): Response<ResponseBody>




    // ================= VIDEO =================




    // ================= ADMIN =================
    @GET("admin/dashboard_counts")
    fun getAdminDashboardCounts(): Call<DashboardCountsResponse>

    @POST("create_admin")
    fun createAdmin(@Body request: CreateAdminRequest): Call<CreateAdminResponse>

    @POST("create_DC")
    fun addCommitteeMember(
        @Body request: AddDCRequest
    ): Call<AddDCResponse>


    @POST("remove_DC")
    fun removeCommitteeMember(
        @Body request: Map<String, String>
    ): Call<RemoveDCResponse>



    @GET("uploads/{filename}")
    fun getVideo(
        @Path("filename") filename: String
    ): Call<ResponseBody>



    @POST("remove_admin")
    fun removeAdmin(
        @Body body: Map<String, String>
    ): Call<RemoveResponse>
    // ================= CAMERA MANAGEMENT =================
    @POST("add_camera")
    fun addCamera(
        @Body request: AddCameraRequest
    ): Call<AddCameraResponse>


    @POST("/remove_camera")
    fun removeCamera(
        @Body request: RemoveCameraRequest
    ): Call<RemoveCameraResponse>




    // ================= USER =================
    @GET("user/fetchLoggedInUser")
    fun getLoggedInUser(): Call<UserResponse>






//    @GET("detections_without_penalty")
//    fun getDetectionsWithoutPenalty(userId: String): Call<List<DetectionItem>>

    @GET("detections_without_penalty_cases/{userId}")
    fun getDetectionsWithoutPenalty(
        @Path("userId") userId: String
    ): Call<List<DetectionItem>>

    @POST("add_penalty")
    fun addPenalty(
        @Body request: Map<String, Any?>
    ): Call<SimpleResponse>


    @POST("remove_wrong_person")
    fun deleteWrongDetection(
        @Body request: DeleteRequest
    ): Call<SimpleResponse>
}