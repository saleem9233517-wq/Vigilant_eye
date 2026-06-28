package com.example.fyp.activity

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.fyp.R
import com.example.fyp.api.ApiClient
import com.example.fyp.model.RemoveResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RemoveAdminActivity : AppCompatActivity() {

    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnRemove: Button
    private lateinit var btnCancel: Button
    private lateinit var btnBack: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_remove_admin)

        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        btnRemove = findViewById(R.id.btnRemove)
        btnCancel = findViewById(R.id.btnCancel)
        btnBack = findViewById(R.id.btnBack)

        btnBack.setOnClickListener { finish() }
        btnCancel.setOnClickListener { finish() }

        btnRemove.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (username.isEmpty()) {
                etUsername.error = "Enter Username"
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                etPassword.error = "Enter Password"
                return@setOnClickListener
            }

            removeAdmin(username, password)
        }
    }

    private fun removeAdmin(username: String, password: String) {

        btnRemove.isEnabled = false

        val request = mapOf(
            "username" to username,
            "password" to password
        )

        ApiClient.apiService.removeAdmin(request)
            .enqueue(object : Callback<RemoveResponse> {

                override fun onResponse(
                    call: Call<RemoveResponse>,
                    response: Response<RemoveResponse>
                ) {

                    btnRemove.isEnabled = true

                    try {

                        val body = response.body()

                        if (response.isSuccessful) {

                            // ❌ Flask error response handle
                            if (!body?.error.isNullOrEmpty()) {

                                Toast.makeText(
                                    this@RemoveAdminActivity,
                                    body?.error,
                                    Toast.LENGTH_LONG
                                ).show()

                            } else {

                                Toast.makeText(
                                    this@RemoveAdminActivity,
                                    body?.message ?: "Admin Removed Successfully",
                                    Toast.LENGTH_LONG
                                ).show()

                                finish()
                            }

                        } else {

                            val errorMsg = response.errorBody()?.string()

                            Toast.makeText(
                                this@RemoveAdminActivity,
                                errorMsg ?: "Server Error: ${response.code()}",
                                Toast.LENGTH_LONG
                            ).show()
                        }

                    } catch (e: Exception) {

                        Toast.makeText(
                            this@RemoveAdminActivity,
                            "Parsing Error: ${e.localizedMessage}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onFailure(call: Call<RemoveResponse>, t: Throwable) {

                    btnRemove.isEnabled = true

                    Toast.makeText(
                        this@RemoveAdminActivity,
                        "Connection Failed: ${t.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }
}