package com.example.fyp.activity

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fyp.R
import com.example.fyp.api.ApiClient
import com.example.fyp.model.RemoveCameraRequest
import com.example.fyp.model.RemoveCameraResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DeleteCameraActivity : AppCompatActivity() {

    private lateinit var etIp: EditText
    private lateinit var btnDelete: Button
    private lateinit var btnBack: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_delete_camera)

        etIp = findViewById(R.id.etIp)
        btnDelete = findViewById(R.id.btnDelete)
        btnBack = findViewById(R.id.btnBack)

        btnBack.setOnClickListener {
            finish()
        }

        btnDelete.setOnClickListener {

            val ip = etIp.text.toString().trim()

            if (ip.isEmpty()) {
                etIp.error = "Enter IP Address"
                return@setOnClickListener
            }

            deleteCamera(ip)
        }
    }

    private fun deleteCamera(ip: String) {

        val request = RemoveCameraRequest(
            ipAddress = ip
        )

        ApiClient.apiService.removeCamera(request)
            .enqueue(object : Callback<RemoveCameraResponse> {

                override fun onResponse(
                    call: Call<RemoveCameraResponse>,
                    response: Response<RemoveCameraResponse>
                ) {

                    if (response.isSuccessful) {

                        Toast.makeText(
                            this@DeleteCameraActivity,
                            response.body()?.message ?: "Camera Deleted",
                            Toast.LENGTH_LONG
                        ).show()

                        finish()

                    } else {

                        val error = response.errorBody()?.string()

                        Toast.makeText(
                            this@DeleteCameraActivity,
                            error ?: "Server Error",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onFailure(call: Call<RemoveCameraResponse>, t: Throwable) {

                    Toast.makeText(
                        this@DeleteCameraActivity,
                        "Network Error: ${t.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }
}