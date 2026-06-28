package com.example.fyp.activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fyp.R
import com.example.fyp.api.ApiClient
import com.example.fyp.model.CameraStatsResponse
import com.google.android.material.button.MaterialButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CameraSettingsActivity : AppCompatActivity() {

    private lateinit var txtTotal: TextView
    private lateinit var txtActive: TextView
    private lateinit var txtInactive: TextView
    private lateinit var txtMessage: TextView
    private lateinit var progressBar: ProgressBar

    private lateinit var btnAddCamera: MaterialButton
    private lateinit var btnDeleteCamera: MaterialButton

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_camera_settings)

        txtTotal = findViewById(R.id.txtTotal)
        txtActive = findViewById(R.id.txtActive)
        txtInactive = findViewById(R.id.txtInactive)
        txtMessage = findViewById(R.id.txtSystemMessage)
        progressBar = findViewById(R.id.progressBar)

        btnAddCamera = findViewById(R.id.btnAddCamera)
        btnDeleteCamera = findViewById(R.id.btnDeleteCamera)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        btnAddCamera.setOnClickListener {
            startActivity(Intent(this, AddCameraActivity::class.java))
        }

        btnDeleteCamera.setOnClickListener {
            try {
                val intent = Intent(this, DeleteCameraActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(
                    this,
                    "Delete screen not found (Activity issue)",
                    Toast.LENGTH_LONG
                ).show()

                Log.e("NAVIGATION_ERROR", e.message ?: "Unknown")
            }
        }

        fetchOverviewData()
    }

    private fun fetchOverviewData() {

        progressBar.visibility = View.VISIBLE

        ApiClient.apiService.getCameraOverview()
            .enqueue(object : Callback<CameraStatsResponse> {

                override fun onResponse(
                    call: Call<CameraStatsResponse>,
                    response: Response<CameraStatsResponse>
                ) {

                    progressBar.visibility = View.GONE

                    if (response.isSuccessful && response.body() != null) {

                        val data = response.body()!!

                        val active = data.active ?: 0
                        val inactive = data.inactive ?: 0
                        val total = data.total ?: (active + inactive)

                        txtTotal.text = total.toString()
                        txtActive.text = active.toString()
                        txtInactive.text = inactive.toString()

                        txtMessage.text = "Camera monitoring system running"

                    } else {
                        showToast("Server Error")
                    }
                }

                override fun onFailure(call: Call<CameraStatsResponse>, t: Throwable) {

                    progressBar.visibility = View.GONE
                    Log.d("API_ERROR", t.message ?: "Unknown")
                    showToast("Connection Failed")
                }
            })
    }

    private fun showToast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
    }

    override fun onResume() {
        super.onResume()
        fetchOverviewData()
    }
}