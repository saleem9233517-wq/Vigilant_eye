package com.example.fyp.activity

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.fyp.R
import com.example.fyp.api.ApiClient
import com.example.fyp.model.ChangePasswordRequest
import com.example.fyp.model.ChangePasswordResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import okhttp3.ResponseBody
import org.json.JSONObject

class ChangePasswordActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_change_password)

        val etOld = findViewById<EditText>(R.id.etOldPassword)
        val etNew = findViewById<EditText>(R.id.etNewPassword)
        val etConfirm = findViewById<EditText>(R.id.etConfirmPassword)
        val btnUpdate = findViewById<Button>(R.id.btnUpdatePassword)

        // ✅ Username get karo (user_id nahi)
        val username = intent.getStringExtra("username")

        if (username.isNullOrEmpty()) {
            Toast.makeText(this, "Username not found", Toast.LENGTH_SHORT).show()
            finish()
        }

        btnUpdate.setOnClickListener {

            val oldPass = etOld.text.toString().trim()
            val newPass = etNew.text.toString().trim()
            val confirmPass = etConfirm.text.toString().trim()

            if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                Toast.makeText(this, "Complete all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPass != confirmPass) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val request = ChangePasswordRequest(
                username = username!!,
                old_password = oldPass,
                new_password = newPass,
                confirm_password = confirmPass
            )

            ApiClient.apiService.changePassword(request)
                .enqueue(object : Callback<ChangePasswordResponse> {

                    override fun onResponse(
                        call: Call<ChangePasswordResponse>,
                        response: Response<ChangePasswordResponse>
                    ) {

                        if (response.isSuccessful && response.body() != null) {

                            Toast.makeText(
                                this@ChangePasswordActivity,
                                response.body()!!.message,
                                Toast.LENGTH_SHORT
                            ).show()

                            finish()

                        } else {

                            // Handle error JSON
                            val errorBody: ResponseBody? = response.errorBody()
                            var errorMessage = "Server Error: ${response.code()}"

                            errorBody?.string()?.let {
                                try {
                                    val json = JSONObject(it)
                                    errorMessage = json.optString("error", errorMessage)
                                } catch (e: Exception) { }
                            }

                            Toast.makeText(
                                this@ChangePasswordActivity,
                                errorMessage,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                    override fun onFailure(call: Call<ChangePasswordResponse>, t: Throwable) {

                        Toast.makeText(
                            this@ChangePasswordActivity,
                            "API Error: ${t.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                })
        }
    }
}