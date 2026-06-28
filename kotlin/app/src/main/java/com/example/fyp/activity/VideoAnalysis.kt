//package com.example.fyp.activity
//
//import android.app.Activity
//import android.content.Intent
//import android.net.Uri
//import android.os.Bundle
//import android.provider.OpenableColumns
//import android.view.View
//import android.widget.*
//import androidx.appcompat.app.AppCompatActivity
//import com.example.fyp.R
//import com.example.fyp.api.ApiClient
//import com.example.fyp.model.*
//import okhttp3.MediaType.Companion.toMediaTypeOrNull
//import okhttp3.MultipartBody
//import okhttp3.RequestBody.Companion.toRequestBody
//import retrofit2.Call
//import retrofit2.Callback
//import retrofit2.Response
//
//class VideoAnalysisActivity : AppCompatActivity() {
//
//    private lateinit var btnPickVideo: Button
//    private lateinit var btnAnalyze: Button
//    private lateinit var txtSelected: TextView
//    private lateinit var txtResult: TextView
//    private lateinit var txtLocation: TextView
//    private lateinit var txtStudents: TextView
//    private lateinit var progressBar: ProgressBar
//    private lateinit var cameraSpinner: Spinner
//
//    private var videoUri: Uri? = null
//    private var selectedCameraId: Int = -1
//    private var cameraList: List<CameraModel> = emptyList()
//
//    private val PICK_VIDEO_REQUEST = 1001
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_video_analysis)
//
//        initViews()
//        loadCameras()
//        setupListeners()
//    }
//
//    private fun initViews() {
//
//        btnPickVideo = findViewById(R.id.btnPickVideo)
//        btnAnalyze = findViewById(R.id.btnAnalyze)
//        txtSelected = findViewById(R.id.txtSelected)
//        txtResult = findViewById(R.id.txtResult)
//        txtLocation = findViewById(R.id.txtLocation)
//        txtStudents = findViewById(R.id.txtStudents)
//        progressBar = findViewById(R.id.progressBar)
//        cameraSpinner = findViewById(R.id.cameraSpinner)
//
//        progressBar.visibility = View.GONE
//    }
//
//    private fun setupListeners() {
//
//        btnPickVideo.setOnClickListener {
//            val intent = Intent(Intent.ACTION_GET_CONTENT)
//            intent.type = "video/*"
//            startActivityForResult(intent, PICK_VIDEO_REQUEST)
//        }
//
//        btnAnalyze.setOnClickListener {
//
//            if (videoUri == null) {
//                Toast.makeText(this, "Select video first", Toast.LENGTH_SHORT).show()
//                return@setOnClickListener
//            }
//
//            if (selectedCameraId == -1) {
//                Toast.makeText(this, "Select camera", Toast.LENGTH_SHORT).show()
//                return@setOnClickListener
//            }
//
//            uploadVideo()
//        }
//    }
//
//    // ================= CAMERA LOAD =================
//    private fun loadCameras() {
//
//        ApiClient.apiService.getCameras()
//            .enqueue(object : Callback<AllCameraResponse> {
//
//                override fun onResponse(
//                    call: Call<AllCameraResponse>,
//                    response: Response<AllCameraResponse>
//                ) {
//
//                    cameraList = response.body()?.cameras ?: emptyList()
//
//                    val names = cameraList.map { it.camera_name ?: "Camera" }
//
//                    val adapter = ArrayAdapter(
//                        this@VideoAnalysisActivity,
//                        android.R.layout.simple_spinner_item,
//                        names
//                    )
//
//                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
//                    cameraSpinner.adapter = adapter
//
//                    cameraSpinner.onItemSelectedListener =
//                        object : AdapterView.OnItemSelectedListener {
//
//                            override fun onItemSelected(
//                                parent: AdapterView<*>?,
//                                view: View?,
//                                position: Int,
//                                id: Long
//                            ) {
//                                val cam = cameraList[position]
//                                selectedCameraId = cam.camera_id ?: -1
//
//                                txtLocation.text =
//                                    "Location: ${cam.location ?: "Unknown"}"
//                            }
//
//                            override fun onNothingSelected(parent: AdapterView<*>?) {
//                                selectedCameraId = -1
//                            }
//                        }
//                }
//
//                override fun onFailure(call: Call<AllCameraResponse>, t: Throwable) {
//                    Toast.makeText(this@VideoAnalysisActivity, t.message, Toast.LENGTH_SHORT).show()
//                }
//            })
//    }
//
//    // ================= VIDEO PICK =================
//    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
//        super.onActivityResult(requestCode, resultCode, data)
//
//        if (requestCode == PICK_VIDEO_REQUEST && resultCode == Activity.RESULT_OK) {
//
//            videoUri = data?.data
//
//            videoUri?.let {
//                txtSelected.text = "Selected: ${getFileName(it)}"
//            }
//        }
//    }
//
//    private fun getFileName(uri: Uri): String {
//        var name = "video.mp4"
//
//        contentResolver.query(uri, null, null, null, null)?.use {
//            val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
//            if (it.moveToFirst() && index != -1) {
//                name = it.getString(index)
//            }
//        }
//
//        return name
//    }
//
//    // ================= UPLOAD VIDEO =================
//    private fun uploadVideo() {
//
//        progressBar.visibility = View.VISIBLE
//        txtResult.text = "Analyzing..."
//
//        val uri = videoUri ?: return
//
//        try {
//
//            val bytes = contentResolver.openInputStream(uri)?.readBytes()
//
//            val requestBody = bytes!!.toRequestBody("video/mp4".toMediaTypeOrNull())
//
//            val videoPart = MultipartBody.Part.createFormData(
//                "video",
//                getFileName(uri),
//                requestBody
//            )
//
//            val cameraIdPart = selectedCameraId.toString()
//                .toRequestBody("text/plain".toMediaTypeOrNull())
//
//            ApiClient.apiService.analyzeVideo(videoPart, cameraIdPart)
//                .enqueue(object : Callback<AnalysisResponse> {
//
//                    override fun onResponse(
//                        call: Call<AnalysisResponse>,
//                        response: Response<AnalysisResponse>
//                    ) {
//
//                        progressBar.visibility = View.GONE
//
//                        val res = response.body()
//
//                        // ✅ MAIN RESULT
//                        txtResult.text =
//                            "Activity: ${res?.activity}\nConfidence: ${res?.confidence}%"
//
//                        // ✅ LOCATION
//                        txtLocation.text = "Location: ${res?.location}"
//
//                        // ✅ STUDENTS LIST
//                        val studentsText = StringBuilder()
//
//                        res?.students?.forEach {
//                            studentsText.append(
//                                "• ${it.name} (${it.arid}) - ${it.semester} ${it.section}\n"
//                            )
//                        }
//
//                        txtStudents.text = studentsText.toString()
//                    }
//
//                    override fun onFailure(call: Call<AnalysisResponse>, t: Throwable) {
//                        progressBar.visibility = View.GONE
//                        txtResult.text = t.message
//                    }
//                })
//
//        } catch (e: Exception) {
//            progressBar.visibility = View.GONE
//            txtResult.text = e.message
//        }
//    }
//}



package com.example.fyp.activity

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.fyp.R
import com.example.fyp.api.ApiClient
import com.example.fyp.model.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class VideoAnalysisActivity : AppCompatActivity() {

    private lateinit var btnPickVideo: Button
    private lateinit var btnAnalyze: Button
    private lateinit var txtSelected: TextView
    private lateinit var txtResult: TextView
    private lateinit var txtLocation: TextView
    private lateinit var txtStudents: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var cameraSpinner: Spinner

    private var videoUri: Uri? = null
    private var selectedCameraId: Int = -1
    private var cameraList: List<CameraModel> = emptyList()

    private val PICK_VIDEO_REQUEST = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_analysis)

        initViews()
        setupListeners()
        loadCameras()
    }

    private fun initViews() {

        btnPickVideo = findViewById(R.id.btnPickVideo)
        btnAnalyze = findViewById(R.id.btnAnalyze)
        txtSelected = findViewById(R.id.txtSelected)
        txtResult = findViewById(R.id.txtResult)
        txtLocation = findViewById(R.id.txtLocation)
        txtStudents = findViewById(R.id.txtStudents)
        progressBar = findViewById(R.id.progressBar)
        cameraSpinner = findViewById(R.id.cameraSpinner)

        progressBar.visibility = View.GONE
    }

    private fun setupListeners() {

        btnPickVideo.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "video/*"
            startActivityForResult(intent, PICK_VIDEO_REQUEST)
        }

        btnAnalyze.setOnClickListener {

            if (videoUri == null) {
                Toast.makeText(this, "Select video first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (selectedCameraId == -1) {
                Toast.makeText(this, "Select camera first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            uploadVideo()
        }
    }

    // ================= CAMERA LOAD =================
    private fun loadCameras() {

        ApiClient.apiService.getCameras()
            .enqueue(object : Callback<AllCameraResponse> {

                override fun onResponse(
                    call: Call<AllCameraResponse>,
                    response: Response<AllCameraResponse>
                ) {

                    cameraList = response.body()?.cameras ?: emptyList()

                    val names = cameraList.map {
                        it.camera_name ?: "Camera"
                    }

                    val adapter = ArrayAdapter(
                        this@VideoAnalysisActivity,
                        android.R.layout.simple_spinner_item,
                        names
                    )

                    adapter.setDropDownViewResource(
                        android.R.layout.simple_spinner_dropdown_item
                    )

                    cameraSpinner.adapter = adapter

                    cameraSpinner.onItemSelectedListener =
                        object : AdapterView.OnItemSelectedListener {

                            override fun onItemSelected(
                                parent: AdapterView<*>?,
                                view: View?,
                                position: Int,
                                id: Long
                            ) {

                                if (position in cameraList.indices) {

                                    val cam = cameraList[position]

                                    selectedCameraId =
                                        cam.camera_id ?: -1

                                    val locationText =
                                        cam.location ?: "Unknown Location"

                                    txtLocation.text =
                                        "Location: $locationText"
                                }
                            }

                            override fun onNothingSelected(parent: AdapterView<*>?) {
                                selectedCameraId = -1
                                txtLocation.text = "Location: Not selected"
                            }
                        }

                    // AUTO SELECT FIRST CAMERA
                    if (cameraList.isNotEmpty()) {

                        selectedCameraId = cameraList[0].camera_id ?: -1

                        txtLocation.text =
                            "Location: ${cameraList[0].location ?: "Unknown Location"}"
                    }
                }

                override fun onFailure(
                    call: Call<AllCameraResponse>,
                    t: Throwable
                ) {

                    Toast.makeText(
                        this@VideoAnalysisActivity,
                        "Camera load error: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    // ================= VIDEO PICK =================
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_VIDEO_REQUEST &&
            resultCode == Activity.RESULT_OK
        ) {

            videoUri = data?.data

            videoUri?.let {
                txtSelected.text = "Selected: ${getFileName(it)}"
            }
        }
    }

    private fun getFileName(uri: Uri): String {

        var name = "video.mp4"

        contentResolver.query(uri, null, null, null, null)?.use {

            val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)

            if (it.moveToFirst() && index != -1) {
                name = it.getString(index)
            }
        }

        return name
    }

    // ================= UPLOAD =================
    private fun uploadVideo() {

        progressBar.visibility = View.VISIBLE
        txtResult.text = "Analyzing..."

        val uri = videoUri ?: return

        try {

            val bytes = contentResolver.openInputStream(uri)?.readBytes()

            val requestBody =
                bytes!!.toRequestBody("video/mp4".toMediaTypeOrNull())

            val videoPart = MultipartBody.Part.createFormData(
                "video",
                getFileName(uri),
                requestBody
            )

            val cameraIdPart =
                selectedCameraId.toString()
                    .toRequestBody("text/plain".toMediaTypeOrNull())

            ApiClient.apiService.analyzeVideo(videoPart, cameraIdPart)
                .enqueue(object : Callback<AnalysisResponse> {

                    override fun onResponse(
                        call: Call<AnalysisResponse>,
                        response: Response<AnalysisResponse>
                    ) {

                        progressBar.visibility = View.GONE

                        val res = response.body()

                        txtResult.text =
                            "Activity: ${res?.activity}\nConfidence: ${res?.confidence}%"

                        txtLocation.text =
                            "Location: ${res?.location ?: "Unknown"}"

                        val studentsText = StringBuilder()

                        res?.students?.forEach {
                            studentsText.append(
                                "• ${it.name} (${it.arid}) - ${it.semester} ${it.section}\n"
                            )
                        }

                        txtStudents.text = studentsText.toString()
                    }

                    override fun onFailure(
                        call: Call<AnalysisResponse>,
                        t: Throwable
                    ) {

                        progressBar.visibility = View.GONE
                        txtResult.text = t.message ?: "Error"
                    }
                })

        } catch (e: Exception) {

            progressBar.visibility = View.GONE
            txtResult.text = e.message
        }
    }
}