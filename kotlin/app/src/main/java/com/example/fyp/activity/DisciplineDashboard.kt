//package com.example.fyp.activity
//
//import android.content.Intent
//import android.os.Bundle
//import android.widget.Toast
//import androidx.appcompat.app.AppCompatActivity
//import androidx.recyclerview.widget.GridLayoutManager
//import com.example.fyp.adapter.DCCameraAdapter
//import com.example.fyp.api.ApiClient
//import com.example.fyp.databinding.ActivityDisciplineDashboardBinding
//import com.example.fyp.model.AllCameraResponse
//import com.example.fyp.model.CameraStatsResponse
//import retrofit2.Call
//import retrofit2.Callback
//import retrofit2.Response
//
//class DisciplineDashboardActivity : AppCompatActivity() {
//
//    private lateinit var binding: ActivityDisciplineDashboardBinding
//    private lateinit var adapter: DCCameraAdapter
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//
//        binding = ActivityDisciplineDashboardBinding.inflate(layoutInflater)
//        setContentView(binding.root)
//
//        // RecyclerView setup
//        adapter = DCCameraAdapter()
//        binding.recyclerView.layoutManager = GridLayoutManager(this, 2)
//        binding.recyclerView.adapter = adapter
//
//        // Username
//        val username = intent.getStringExtra("username") ?: "Unknown User"
//        binding.tvUserName.text = username
//
//        // Loading state
//        binding.tvTotal.text = "..."
//        binding.tvActive.text = "..."
//        binding.tvInactive.text = "..."
//
//        // STEP 1: load stats first
//        fetchCameraStats()
//
//        // Buttons
//        binding.btnAlert.setOnClickListener {
//            startActivity(Intent(this, AlertActivity::class.java))
//        }
//
//        binding.btnHandleFines.setOnClickListener {
//            val intent = Intent(this, HandleFineActivity::class.java)
//            intent.putExtra("incident_id", 1)
//            startActivity(intent)
//        }
//
//        binding.btnUploadVideo.setOnClickListener {
//            startActivity(Intent(this, VideoAnalysisActivity::class.java))
//        }
//    }
//
//    // =========================
//    // API 1: CAMERA STATS
//    // =========================
//    private fun fetchCameraStats() {
//
//        ApiClient.apiService.getCameraStats()
//            .enqueue(object : Callback<CameraStatsResponse> {
//
//                override fun onResponse(
//                    call: Call<CameraStatsResponse>,
//                    response: Response<CameraStatsResponse>
//                ) {
//
//                    if (response.isSuccessful && response.body() != null) {
//
//                        val data = response.body()!!
//
//                        val active = data.active ?: 0
//                        val inactive = data.inactive ?: 0
//                        val total = data.total ?: (active + inactive)
//
//                        binding.tvActive.text = active.toString()
//                        binding.tvInactive.text = inactive.toString()
//                        binding.tvTotal.text = total.toString()
//
//                        // AFTER STATS → LOAD CAMERAS
//                        fetchCameras()
//
//                    } else {
//                        Toast.makeText(
//                            this@DisciplineDashboardActivity,
//                            "Failed to load stats",
//                            Toast.LENGTH_LONG
//                        ).show()
//                    }
//                }
//
//                override fun onFailure(call: Call<CameraStatsResponse>, t: Throwable) {
//                    Toast.makeText(
//                        this@DisciplineDashboardActivity,
//                        "Stats Error: ${t.message}",
//                        Toast.LENGTH_LONG
//                    ).show()
//                }
//            })
//    }
//
//    // =========================
//    // API 2: ALL CAMERAS
//    // =========================
//    private fun fetchCameras() {
//
//        ApiClient.apiService.getCameras()
//            .enqueue(object : Callback<AllCameraResponse> {
//
//                override fun onResponse(
//                    call: Call<AllCameraResponse>,
//                    response: Response<AllCameraResponse>
//                ) {
//
//                    if (response.isSuccessful && response.body() != null) {
//
//                        val data = response.body()!!
//
//                        // show camera list
//                        adapter.updateData(data.cameras)
//
//                    } else {
//                        Toast.makeText(
//                            this@DisciplineDashboardActivity,
//                            "Camera list empty",
//                            Toast.LENGTH_LONG
//                        ).show()
//                    }
//                }
//
//                override fun onFailure(call: Call<AllCameraResponse>, t: Throwable) {
//                    Toast.makeText(
//                        this@DisciplineDashboardActivity,
//                        "Camera API Error: ${t.message}",
//                        Toast.LENGTH_LONG
//                    ).show()
//                }
//            })
//    }
//    override fun onBackPressed() {
//        super.onBackPressed()
//        startActivity(Intent(this, LoginActivity::class.java))
//        finish()
//    }
//}

//
//package com.example.fyp.activity
//
//import android.content.Intent
//import android.os.Bundle
//import android.widget.Toast
//import androidx.appcompat.app.AppCompatActivity
//import androidx.recyclerview.widget.GridLayoutManager
//import com.example.fyp.adapter.DCCameraAdapter
//import com.example.fyp.api.ApiClient
//import com.example.fyp.databinding.ActivityDisciplineDashboardBinding
//import com.example.fyp.model.AllCameraResponse
//import com.example.fyp.model.CameraStatsResponse
//import retrofit2.Call
//import retrofit2.Callback
//import retrofit2.Response
//
//class DisciplineDashboardActivity : AppCompatActivity() {
//
//    private lateinit var binding: ActivityDisciplineDashboardBinding
//    private lateinit var adapter: DCCameraAdapter
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//
//        binding = ActivityDisciplineDashboardBinding.inflate(layoutInflater)
//        setContentView(binding.root)
//
//        // RecyclerView setup
//        adapter = DCCameraAdapter()
//        binding.recyclerView.layoutManager = GridLayoutManager(this, 2)
//        binding.recyclerView.adapter = adapter
//
//        // Username
//        val username = intent.getStringExtra("username") ?: "Unknown User"
//        binding.tvUserName.text = username
//
//        // Loading state
//        binding.tvTotal.text = "..."
//        binding.tvActive.text = "..."
//        binding.tvInactive.text = "..."
//
//        // Load stats
//        fetchCameraStats()
//
//        // ================= BUTTONS =================
//        binding.btnAlert.setOnClickListener {
//            startActivity(Intent(this, AlertActivity::class.java))
//        }
//
////        binding.btnHandleFines.setOnClickListener {
////            val intent = Intent(this, HandleFineActivity::class.java)
////            intent.putExtra("incident_id", 1)
////            startActivity(intent)
////        }
//
//
//
//
//        binding.btnUploadVideo.setOnClickListener {
//            startActivity(Intent(this, VideoAnalysisActivity::class.java))
//        }
//
//        // ================= NEW: NOTIFICATION BUTTON =================
//        binding.btnNotifications.setOnClickListener {
//            startActivity(Intent(this, DCNotificationActivity::class.java))
//        }
//    }
//
//    // ================= CAMERA STATS =================
//    private fun fetchCameraStats() {
//
//        ApiClient.apiService.getCameraStats()
//            .enqueue(object : Callback<CameraStatsResponse> {
//
//                override fun onResponse(
//                    call: Call<CameraStatsResponse>,
//                    response: Response<CameraStatsResponse>
//                ) {
//
//                    if (response.isSuccessful && response.body() != null) {
//
//                        val data = response.body()!!
//
//                        val active = data.active ?: 0
//                        val inactive = data.inactive ?: 0
//                        val total = data.total ?: (active + inactive)
//
//                        binding.tvActive.text = active.toString()
//                        binding.tvInactive.text = inactive.toString()
//                        binding.tvTotal.text = total.toString()
//
//                        fetchCameras()
//
//                    } else {
//                        Toast.makeText(
//                            this@DisciplineDashboardActivity,
//                            "Failed to load stats",
//                            Toast.LENGTH_LONG
//                        ).show()
//                    }
//                }
//
//                override fun onFailure(call: Call<CameraStatsResponse>, t: Throwable) {
//                    Toast.makeText(
//                        this@DisciplineDashboardActivity,
//                        "Stats Error: ${t.message}",
//                        Toast.LENGTH_LONG
//                    ).show()
//                }
//            })
//    }
//
//    // ================= CAMERAS =================
//    private fun fetchCameras() {
//
//        ApiClient.apiService.getCameras()
//            .enqueue(object : Callback<AllCameraResponse> {
//
//                override fun onResponse(
//                    call: Call<AllCameraResponse>,
//                    response: Response<AllCameraResponse>
//                ) {
//
//                    if (response.isSuccessful && response.body() != null) {
//
//                        adapter.updateData(response.body()!!.cameras)
//
//                    } else {
//                        Toast.makeText(
//                            this@DisciplineDashboardActivity,
//                            "Camera list empty",
//                            Toast.LENGTH_LONG
//                        ).show()
//                    }
//                }
//
//                override fun onFailure(call: Call<AllCameraResponse>, t: Throwable) {
//                    Toast.makeText(
//                        this@DisciplineDashboardActivity,
//                        "Camera API Error: ${t.message}",
//                        Toast.LENGTH_LONG
//                    ).show()
//                }
//            })
//    }
//
//    override fun onBackPressed() {
//        super.onBackPressed()
//        startActivity(Intent(this, LoginActivity::class.java))
//        finish()
//    }
//}



package com.example.fyp.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.example.fyp.adapter.DCCameraAdapter
import com.example.fyp.api.ApiClient
import com.example.fyp.databinding.ActivityDisciplineDashboardBinding
import com.example.fyp.model.AllCameraResponse
import com.example.fyp.model.CameraStatsResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DisciplineDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDisciplineDashboardBinding
    private lateinit var adapter: DCCameraAdapter

    private var userId: Int = 0
    private var username: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDisciplineDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ================= SAFE INTENT =================
        userId = intent.getIntExtra("user_id", 0)
        username = intent.getStringExtra("username") ?: ""

        binding.tvUserName.text = if (username.isNotEmpty()) username else "Unknown User"

        // ================= RECYCLER =================
        adapter = DCCameraAdapter()
        binding.recyclerView.layoutManager = GridLayoutManager(this, 2)
        binding.recyclerView.adapter = adapter

        // Loading state
        binding.tvTotal.text = "..."
        binding.tvActive.text = "..."
        binding.tvInactive.text = "..."

        // Load stats
        fetchCameraStats()

        // ================= ALERT =================
        binding.btnAlert.setOnClickListener {
            startActivity(Intent(this, AlertActivity::class.java))
        }

        // ================= HANDLE FINES =================
        binding.btnHandleFines.setOnClickListener {

            if (userId == 0) {
                Toast.makeText(this, "User ID missing", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intent = Intent(this, HandleFineActivity::class.java)
            intent.putExtra("user_id", userId)
            startActivity(intent)
        }

        // ================= VIDEO =================
        binding.btnUploadVideo.setOnClickListener {
            startActivity(Intent(this, VideoAnalysisActivity::class.java))
        }

        // ================= NOTIFICATIONS (FIXED CRASH) =================
        binding.btnNotifications.setOnClickListener {

            if (userId == 0 || username.isEmpty()) {
                Toast.makeText(this, "User session invalid", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intent = Intent(this, DCNotificationActivity::class.java)
            intent.putExtra("user_id", userId)
            intent.putExtra("username", username)
            startActivity(intent)
        }
    }

    // ================= CAMERA STATS =================
    private fun fetchCameraStats() {

        ApiClient.apiService.getCameraStats()
            .enqueue(object : Callback<CameraStatsResponse> {

                override fun onResponse(
                    call: Call<CameraStatsResponse>,
                    response: Response<CameraStatsResponse>
                ) {

                    if (response.isSuccessful && response.body() != null) {

                        val data = response.body()!!

                        val active = data.active ?: 0
                        val inactive = data.inactive ?: 0
                        val total = data.total ?: (active + inactive)

                        binding.tvActive.text = active.toString()
                        binding.tvInactive.text = inactive.toString()
                        binding.tvTotal.text = total.toString()

                        fetchCameras()

                    } else {
                        Toast.makeText(
                            this@DisciplineDashboardActivity,
                            "Failed to load stats",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onFailure(call: Call<CameraStatsResponse>, t: Throwable) {
                    Toast.makeText(
                        this@DisciplineDashboardActivity,
                        "Stats Error: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    // ================= CAMERAS =================
    private fun fetchCameras() {

        ApiClient.apiService.getCameras()
            .enqueue(object : Callback<AllCameraResponse> {

                override fun onResponse(
                    call: Call<AllCameraResponse>,
                    response: Response<AllCameraResponse>
                ) {

                    if (response.isSuccessful && response.body() != null) {
                        adapter.updateData(response.body()!!.cameras)
                    } else {
                        Toast.makeText(
                            this@DisciplineDashboardActivity,
                            "Camera list empty",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onFailure(call: Call<AllCameraResponse>, t: Throwable) {
                    Toast.makeText(
                        this@DisciplineDashboardActivity,
                        "Camera API Error: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    // ================= BACK PRESS =================
    override fun onBackPressed() {
        super.onBackPressed()
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}

//package com.example.fyp.activity
//
//import android.content.Intent
//import android.os.Bundle
//import android.widget.Toast
//import androidx.appcompat.app.AppCompatActivity
//import androidx.recyclerview.widget.GridLayoutManager
//import com.example.fyp.adapter.DCCameraAdapter
//import com.example.fyp.api.ApiClient
//import com.example.fyp.databinding.ActivityDisciplineDashboardBinding
//import com.example.fyp.model.AllCameraResponse
//import com.example.fyp.model.CameraStatsResponse
//import retrofit2.Call
//import retrofit2.Callback
//import retrofit2.Response
//
//class DisciplineDashboardActivity : AppCompatActivity() {
//
//    private lateinit var binding: ActivityDisciplineDashboardBinding
//    private lateinit var adapter: DCCameraAdapter
//
//    private var currentUserId: Int = -1
//    private var username: String = "Unknown User"
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//
//        binding = ActivityDisciplineDashboardBinding.inflate(layoutInflater)
//        setContentView(binding.root)
//
//        currentUserId = getCurrentUserId()
//        username = getCurrentUsername()
//
//        saveUserSession()
//
//        adapter = DCCameraAdapter()
//        binding.recyclerView.layoutManager = GridLayoutManager(this, 2)
//        binding.recyclerView.adapter = adapter
//
//        binding.tvUserName.text = username
//
//        binding.tvTotal.text = "..."
//        binding.tvActive.text = "..."
//        binding.tvInactive.text = "..."
//
//        fetchCameraStats()
//
//        binding.btnAlert.setOnClickListener {
//            val intent = Intent(this, AlertActivity::class.java)
//            intent.putExtra("user_id", currentUserId)
//            intent.putExtra("username", username)
//            startActivity(intent)
//        }
//
//        binding.btnHandleFines.setOnClickListener {
//            val intent = Intent(this, HandleFineActivity::class.java)
//            intent.putExtra("user_id", currentUserId)
//            intent.putExtra("username", username)
//            intent.putExtra("incident_id", 1)
//            startActivity(intent)
//        }
//
//        binding.btnUploadVideo.setOnClickListener {
//            val intent = Intent(this, VideoAnalysisActivity::class.java)
//            intent.putExtra("user_id", currentUserId)
//            intent.putExtra("username", username)
//            startActivity(intent)
//        }
//
//        binding.btnNotifications.setOnClickListener {
//            val intent = Intent(this, DCNotificationActivity::class.java)
//            intent.putExtra("user_id", currentUserId)
//            intent.putExtra("username", username)
//            startActivity(intent)
//        }
//    }
//
//    private fun getCurrentUserId(): Int {
//        val fromIntent = intent.getIntExtra("user_id", -1)
//
//        if (fromIntent != -1) {
//            return fromIntent
//        }
//
//        return getSharedPreferences("USER", MODE_PRIVATE)
//            .getInt("user_id", -1)
//    }
//
//    private fun getCurrentUsername(): String {
//        val fromIntent = intent.getStringExtra("username")
//
//        if (!fromIntent.isNullOrEmpty()) {
//            return fromIntent
//        }
//
//        return getSharedPreferences("USER", MODE_PRIVATE)
//            .getString("username", "Unknown User") ?: "Unknown User"
//    }
//
//    private fun saveUserSession() {
//        getSharedPreferences("USER", MODE_PRIVATE)
//            .edit()
//            .putInt("user_id", currentUserId)
//            .putString("username", username)
//            .apply()
//    }
//
//    private fun fetchCameraStats() {
//        ApiClient.apiService.getCameraStats()
//            .enqueue(object : Callback<CameraStatsResponse> {
//
//                override fun onResponse(
//                    call: Call<CameraStatsResponse>,
//                    response: Response<CameraStatsResponse>
//                ) {
//                    if (response.isSuccessful && response.body() != null) {
//                        val data = response.body()!!
//
//                        val active = data.active ?: 0
//                        val inactive = data.inactive ?: 0
//                        val total = data.total ?: (active + inactive)
//
//                        binding.tvActive.text = active.toString()
//                        binding.tvInactive.text = inactive.toString()
//                        binding.tvTotal.text = total.toString()
//
//                        fetchCameras()
//                    } else {
//                        Toast.makeText(
//                            this@DisciplineDashboardActivity,
//                            "Failed to load stats",
//                            Toast.LENGTH_LONG
//                        ).show()
//                    }
//                }
//
//                override fun onFailure(call: Call<CameraStatsResponse>, t: Throwable) {
//                    Toast.makeText(
//                        this@DisciplineDashboardActivity,
//                        "Stats Error: ${t.message}",
//                        Toast.LENGTH_LONG
//                    ).show()
//                }
//            })
//    }
//
//    private fun fetchCameras() {
//        ApiClient.apiService.getCameras()
//            .enqueue(object : Callback<AllCameraResponse> {
//
//                override fun onResponse(
//                    call: Call<AllCameraResponse>,
//                    response: Response<AllCameraResponse>
//                ) {
//                    if (response.isSuccessful && response.body() != null) {
//                        adapter.updateData(response.body()!!.cameras)
//                    } else {
//                        Toast.makeText(
//                            this@DisciplineDashboardActivity,
//                            "Camera list empty",
//                            Toast.LENGTH_LONG
//                        ).show()
//                    }
//                }
//
//                override fun onFailure(call: Call<AllCameraResponse>, t: Throwable) {
//                    Toast.makeText(
//                        this@DisciplineDashboardActivity,
//                        "Camera API Error: ${t.message}",
//                        Toast.LENGTH_LONG
//                    ).show()
//                }
//            })
//    }
//
//    override fun onBackPressed() {
//        super.onBackPressed()
//        startActivity(Intent(this, LoginActivity::class.java))
//        finish()
//    }
//}