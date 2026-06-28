package com.example.fyp.activity

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.fyp.R
import com.example.fyp.api.ApiClient
import com.example.fyp.model.CreateAdminRequest
import com.example.fyp.model.CreateAdminResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AddAdminActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var etEmail: EditText
    private lateinit var btnCreate: Button
    private lateinit var btnCancel: Button

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_admin)

        etName = findViewById(R.id.etName)
        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        etEmail = findViewById(R.id.etEmail)

        btnCreate = findViewById(R.id.btnCreate)
        btnCancel = findViewById(R.id.btnCancel)

        btnCreate.setOnClickListener { createAdmin() }
        btnCancel.setOnClickListener { finish() }
    }

    private fun createAdmin() {

        val name = etName.text.toString().trim()
        val username = etUsername.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val email = etEmail.text.toString().trim()

        if (name.isEmpty() || username.isEmpty() || password.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show()
            return
        }

        btnCreate.isEnabled = false

        val request = CreateAdminRequest(
            name = name,
            username = username,
            password = password,
            email = email
        )

        ApiClient.apiService.createAdmin(request)
            .enqueue(object : Callback<CreateAdminResponse> {

                override fun onResponse(
                    call: Call<CreateAdminResponse>,
                    response: Response<CreateAdminResponse>
                ) {

                    btnCreate.isEnabled = true

                    try {

                        val body = response.body()

                        if (response.isSuccessful) {

                            // 🔥 Flask error response check
                            if (!body?.error.isNullOrEmpty()) {

                                Toast.makeText(
                                    this@AddAdminActivity,
                                    body?.error,
                                    Toast.LENGTH_LONG
                                ).show()

                            } else {

                                Toast.makeText(
                                    this@AddAdminActivity,
                                    body?.message ?: "Admin Created Successfully",
                                    Toast.LENGTH_LONG
                                ).show()

                                finish()
                            }

                        } else {

                            val errorMsg = response.errorBody()?.string()

                            Toast.makeText(
                                this@AddAdminActivity,
                                errorMsg ?: "Server Error: ${response.code()}",
                                Toast.LENGTH_LONG
                            ).show()
                        }

                    } catch (e: Exception) {

                        Toast.makeText(
                            this@AddAdminActivity,
                            "Parsing Error: ${e.localizedMessage}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onFailure(call: Call<CreateAdminResponse>, t: Throwable) {

                    btnCreate.isEnabled = true

                    Toast.makeText(
                        this@AddAdminActivity,
                        "Connection Failed: ${t.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }
}