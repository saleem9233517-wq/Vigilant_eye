package com.example.fyp.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fyp.R
import com.example.fyp.api.ApiClient
import com.example.fyp.model.LoginRequest
import com.example.fyp.model.LoginResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        btnLogin.setOnClickListener {

            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {

                Toast.makeText(
                    this,
                    "Enter username & password",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            btnLogin.isEnabled = false

            val request = LoginRequest(
                username,
                password
            )

            ApiClient.apiService.login(request)
                .enqueue(object : Callback<LoginResponse> {

                    override fun onResponse(
                        call: Call<LoginResponse>,
                        response: Response<LoginResponse>
                    ) {

                        btnLogin.isEnabled = true

                        Log.d("LOGIN_CODE", response.code().toString())
                        Log.d("LOGIN_BODY", response.body().toString())

                        if (response.isSuccessful && response.body() != null) {

                            val data = response.body()!!

                            val role = data.role.lowercase().trim()

                            val intent = when (role) {

                                "admin" -> Intent(
                                    this@LoginActivity,
                                    AdminDashboardActivity::class.java
                                )

                                "student" -> Intent(
                                    this@LoginActivity,
                                    DashboardActivity::class.java
                                )

                                "guard" -> Intent(
                                    this@LoginActivity,
                                    GuardDashboardActivity::class.java
                                )

                                "committee" -> Intent(
                                    this@LoginActivity,
                                    DisciplineDashboardActivity::class.java
                                )

                                else -> {

                                    Toast.makeText(
                                        this@LoginActivity,
                                        "Unknown role",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    return
                                }
                            }

                            intent.putExtra("user_id", data.user_id)
                            intent.putExtra("role", data.role)

                            // backend username nahi bhej raha
                            intent.putExtra("username", username)

                            val prefs = getSharedPreferences(
                                "USER",
                                MODE_PRIVATE
                            )

                            prefs.edit()
                                .putInt("user_id", data.user_id)
                                .putString("role", data.role)
                                .putString("username", username)
                                .apply()

                            startActivity(intent)
                            finish()

                        } else {

                            Toast.makeText(
                                this@LoginActivity,
                                "Login Failed : ${response.code()}",
                                Toast.LENGTH_LONG
                            ).show()

                            try {

                                Log.e(
                                    "LOGIN_ERROR_BODY",
                                    response.errorBody()?.string().toString()
                                )

                            } catch (e: Exception) {

                                e.printStackTrace()
                            }
                        }
                    }

                    override fun onFailure(
                        call: Call<LoginResponse>,
                        t: Throwable
                    ) {

                        btnLogin.isEnabled = true

                        Log.e("LOGIN_FAILURE", t.message.toString())

                        Toast.makeText(
                            this@LoginActivity,
                            "Network Error : ${t.localizedMessage}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                })
        }
    }
}