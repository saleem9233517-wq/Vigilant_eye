package com.example.fyp.activity

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.fyp.R
import com.example.fyp.api.ApiClient
import com.example.fyp.model.RemoveDCResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RemoveDCMemberActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_remove_dc_member)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnRemove = findViewById<Button>(R.id.btnRemove)
        val btnCancel = findViewById<TextView>(R.id.btnCancel)

        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)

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

            btnRemove.isEnabled = false

            val params = mapOf(
                "username" to username,
                "password" to password
            )

            ApiClient.apiService.removeCommitteeMember(params)
                .enqueue(object : Callback<RemoveDCResponse> {

                    override fun onResponse(
                        call: Call<RemoveDCResponse>,
                        response: Response<RemoveDCResponse>
                    ) {

                        btnRemove.isEnabled = true

                        try {

                            val result = response.body()

                            if (response.isSuccessful) {

                                // ❌ Flask Error
                                if (!result?.error.isNullOrEmpty()) {

                                    Toast.makeText(
                                        this@RemoveDCMemberActivity,
                                        result.error,
                                        Toast.LENGTH_LONG
                                    ).show()

                                } else {

                                    // ✅ Success
                                    Toast.makeText(
                                        this@RemoveDCMemberActivity,
                                        result?.message ?: "Removed Successfully",
                                        Toast.LENGTH_LONG
                                    ).show()

                                    etUsername.text.clear()
                                    etPassword.text.clear()

                                    finish()
                                }

                            } else {

                                val errorBody = response.errorBody()?.string()

                                Toast.makeText(
                                    this@RemoveDCMemberActivity,
                                    errorBody ?: "Server Error: ${response.code()}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }

                        } catch (e: Exception) {

                            Toast.makeText(
                                this@RemoveDCMemberActivity,
                                "Parsing Error: ${e.localizedMessage}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }

                    override fun onFailure(
                        call: Call<RemoveDCResponse>,
                        t: Throwable
                    ) {

                        btnRemove.isEnabled = true

                        Toast.makeText(
                            this@RemoveDCMemberActivity,
                            "Connection Failed: ${t.localizedMessage}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                })
        }
    }
}