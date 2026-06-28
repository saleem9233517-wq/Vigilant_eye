package com.example.fyp.activity

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fyp.R
import com.example.fyp.api.ApiClient
import com.example.fyp.model.DashboardCountsResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var txtWelcomeName: TextView
    private lateinit var txtDcCount: TextView
    private lateinit var txtAdminCount: TextView

    private lateinit var btnAddDC: LinearLayout
    private lateinit var btnRemoveDC: LinearLayout
    private lateinit var btnAddAdmin: LinearLayout
    private lateinit var btnRemoveAdmin: LinearLayout
    private lateinit var btnSettings: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        initViews()
        setAdminName()
        fetchCountsFromAPI()
        setClickListeners()
    }

    private fun initViews() {
        txtWelcomeName = findViewById(R.id.txtWelcomeName)
        txtDcCount = findViewById(R.id.txtDcCount)
        txtAdminCount = findViewById(R.id.txtAdminCount)

        btnAddDC = findViewById(R.id.btnAddDC)
        btnRemoveDC = findViewById(R.id.btnRemoveDC)
        btnAddAdmin = findViewById(R.id.btnAddAdmin)
        btnRemoveAdmin = findViewById(R.id.btnRemoveAdmin)
        btnSettings = findViewById(R.id.btnCameraSettings)
    }

    private fun setAdminName() {
        val username = intent.getStringExtra("username").takeUnless { it.isNullOrEmpty() } ?: "Admin"
        txtWelcomeName.text = "Welcome, $username"
    }

    private fun fetchCountsFromAPI() {
        ApiClient.apiService.getAdminDashboardCounts()
            .enqueue(object : Callback<DashboardCountsResponse> {
                override fun onResponse(
                    call: Call<DashboardCountsResponse>,
                    response: Response<DashboardCountsResponse>
                ) {
                    if (response.isSuccessful) {
                        response.body()?.let { counts ->
                            txtDcCount.text = counts.dc_count.toString()
                            txtAdminCount.text = counts.admin_count.toString()
                        } ?: run {
                            showError("No data received from server.")
                        }
                    } else {
                        val errorMsg = response.errorBody()?.string()
                        showError("Server Error: $errorMsg")
                    }
                }

                override fun onFailure(call: Call<DashboardCountsResponse>, t: Throwable) {
                    showError("Connection Failed: ${t.localizedMessage}")
                }
            })
    }

    private fun showError(message: String) {
        txtDcCount.text = "0"
        txtAdminCount.text = "0"
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun setClickListeners() {
        btnAddDC.setOnClickListener { startActivity(Intent(this, AddDCMemberActivity::class.java)) }
        btnRemoveDC.setOnClickListener { startActivity(Intent(this, RemoveDCMemberActivity::class.java)) }
        btnAddAdmin.setOnClickListener { startActivity(Intent(this, AddAdminActivity::class.java)) }
        btnRemoveAdmin.setOnClickListener { startActivity(Intent(this, RemoveAdminActivity::class.java)) }
        btnSettings.setOnClickListener { startActivity(Intent(this, CameraSettingsActivity::class.java)) }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}