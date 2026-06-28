//package com.example.fyp.activity
//
//import android.annotation.SuppressLint
//import android.os.Bundle
//import android.widget.Button
//import android.widget.EditText
//import android.widget.Toast
//import androidx.appcompat.app.AppCompatActivity
//import com.example.fyp.R
//import com.example.fyp.api.ApiClient
//import com.example.fyp.model.ChangePasswordRequest
//import retrofit2.Call
//import retrofit2.Callback
//import retrofit2.Response
//
//class ForgetPasswordActivity : AppCompatActivity() {
//
//    @SuppressLint("MissingInflatedId")
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_forget_password)
//
//        val etUsername = findViewById<EditText>(R.id.etUsername)
//        val etNew = findViewById<EditText>(R.id.etNewPassword)
//        val etConfirm = findViewById<EditText>(R.id.etConfirmPassword)
//        val btnChange = findViewById<Button>(R.id.btnChangePassword)
//
//        btnChange.setOnClickListener {
//
//            val username = etUsername.text.toString().trim()
//            val newPass = etNew.text.toString().trim()
//            val confirmPass = etConfirm.text.toString().trim()
//
//            // ✅ EMPTY FIELD CHECK
//            if (username.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
//                Toast.makeText(
//                    this,
//                    "Complete all fields",
//                    Toast.LENGTH_SHORT
//                ).show()
//                return@setOnClickListener
//            }
//
//            // ✅ PASSWORD MATCH CHECK
//            if (newPass != confirmPass) {
//                Toast.makeText(
//                    this,
//                    "Passwords do not match",
//                    Toast.LENGTH_SHORT
//                ).show()
//                return@setOnClickListener
//            }
//
//            ApiClient.apiService.forgetPassword(
//                ChangePasswordRequest(username, null, newPass)
//            ).enqueue(object : Callback<Map<String, String>> {
//
//                override fun onResponse(
//                    call: Call<Map<String, String>>,
//                    response: Response<Map<String, String>>
//                ) {
//                    Toast.makeText(
//                        this@ForgetPasswordActivity,
//                        response.body()?.get("message") ?: "Password updated",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                    finish()
//                }
//
//                override fun onFailure(call: Call<Map<String, String>>, t: Throwable) {
//                    Toast.makeText(
//                        this@ForgetPasswordActivity,
//                        t.message,
//                        Toast.LENGTH_SHORT
//                    ).show()
//                }
//            })
//        }
//    }
//}
