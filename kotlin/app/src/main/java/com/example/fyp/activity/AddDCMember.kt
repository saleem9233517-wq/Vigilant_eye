//package com.example.fyp.activity
//
//import android.os.Bundle
//import android.widget.*
//import androidx.appcompat.app.AppCompatActivity
//import com.example.fyp.R
//import com.example.fyp.api.ApiClient
//import com.example.fyp.model.AddDCRequest
//import com.example.fyp.model.AddDCResponse
//import retrofit2.Call
//import retrofit2.Callback
//import retrofit2.Response
//
//class AddDCMemberActivity : AppCompatActivity() {
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_add_dc_member)
//
//        val btnBack = findViewById<ImageView>(R.id.btnBack)
//        val btnCreate = findViewById<Button>(R.id.btnCreate)
//        val btnCancel = findViewById<TextView>(R.id.btnCancel)
//
//        val etName = findViewById<EditText>(R.id.etName)
//        val etUsername = findViewById<EditText>(R.id.etUsername)
//        val etEmail = findViewById<EditText>(R.id.etEmail)
//        val etPassword = findViewById<EditText>(R.id.etPassword)
//
//        val cbFighting = findViewById<CheckBox>(R.id.cbFighting)
//        val cbSmoking = findViewById<CheckBox>(R.id.cbSmoking)
//        val cbHarassment = findViewById<CheckBox>(R.id.cbHarassment)
////
//        btnBack.setOnClickListener { finish() }
//        btnCancel.setOnClickListener { finish() }
//
//        btnCreate.setOnClickListener {
//
//            val name = etName.text.toString().trim()
//            val username = etUsername.text.toString().trim()
//            val email = etEmail.text.toString().trim()
//            val password = etPassword.text.toString().trim()
//
//            val selectedCases = ArrayList<String>()
//
//            if (cbFighting.isChecked) {
//                selectedCases.add("Fighting")
//            }
//
//            if (cbSmoking.isChecked) {
//                selectedCases.add("Smoking")
//            }
//
//            if (cbHarassment.isChecked) {
//                selectedCases.add("Harassment")
//            }
//
//            val caseSolving = selectedCases.joinToString(",")
//
//            if (name.isEmpty() ||
//                username.isEmpty() ||
//                email.isEmpty() ||
//                password.isEmpty()
//            ) {
//
//                Toast.makeText(
//                    this,
//                    "All fields are required",
//                    Toast.LENGTH_SHORT
//                ).show()
//
//                return@setOnClickListener
//            }
//
//            if (caseSolving.isEmpty()) {
//
//                Toast.makeText(
//                    this,
//                    "Select at least one activity",
//                    Toast.LENGTH_SHORT
//                ).show()
//
//                return@setOnClickListener
//            }
//
//            btnCreate.isEnabled = false
//
//            val requestBody = AddDCRequest(
//                name = name,
//                username = username,
//                email = email,
//                password = password,
//                case_solving = caseSolving
//            )
//
//            ApiClient.apiService.addCommitteeMember(requestBody)
//                .enqueue(object : Callback<AddDCResponse> {
//
//                    override fun onResponse(
//                        call: Call<AddDCResponse>,
//                        response: Response<AddDCResponse>
//                    ) {
//
//                        btnCreate.isEnabled = true
//
//                        if (response.isSuccessful) {
//
//                            Toast.makeText(
//                                this@AddDCMemberActivity,
//                                response.body()?.message
//                                    ?: "Committee Member Added",
//                                Toast.LENGTH_LONG
//                            ).show()
//
//                            finish()
//
//                        } else {
//
//                            Toast.makeText(
//                                this@AddDCMemberActivity,
//                                response.errorBody()?.string()
//                                    ?: "Server Error",
//                                Toast.LENGTH_LONG
//                            ).show()
//                        }
//                    }
//
//                    override fun onFailure(
//                        call: Call<AddDCResponse>,
//                        t: Throwable
//                    ) {
//
//                        btnCreate.isEnabled = true
//
//                        Toast.makeText(
//                            this@AddDCMemberActivity,
//                            t.localizedMessage,
//                            Toast.LENGTH_LONG
//                        ).show()
//                    }
//                })
//        }
//    }
//}


package com.example.fyp.activity

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.fyp.R
import com.example.fyp.api.ApiClient
import com.example.fyp.model.AddDCRequest
import com.example.fyp.model.AddDCResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AddDCMemberActivity : AppCompatActivity() {

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_dc_member)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnCreate = findViewById<Button>(R.id.btnCreate)
        val btnCancel = findViewById<TextView>(R.id.btnCancel)

        val etName = findViewById<EditText>(R.id.etName)
        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)

        val cbFighting = findViewById<CheckBox>(R.id.cbFighting)
        val cbSmoking = findViewById<CheckBox>(R.id.cbSmoking)
        val cbHarassment = findViewById<CheckBox>(R.id.cbHarassment)
        val cdHarassment = findViewById<CheckBox>(R.id.cdHarassment)
//
        btnBack.setOnClickListener { finish() }
        btnCancel.setOnClickListener { finish() }

        btnCreate.setOnClickListener {

            val name = etName.text.toString().trim()
            val username = etUsername.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            val selectedCases = ArrayList<String>()

            if (cbFighting.isChecked) {
                selectedCases.add("Fighting")
            }

            if (cbSmoking.isChecked) {
                selectedCases.add("Smoking")
            }

            if (cbHarassment.isChecked) {
                selectedCases.add("Male Harassment")
            }

            if (cdHarassment.isChecked) {
                selectedCases.add("Female Harassment")
            }



            val caseSolving = selectedCases.joinToString(",")

            if (name.isEmpty() ||
                username.isEmpty() ||
                email.isEmpty() ||
                password.isEmpty()
            ) {

                Toast.makeText(
                    this,
                    "All fields are required",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            if (caseSolving.isEmpty()) {

                Toast.makeText(
                    this,
                    "Select at least one activity",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            btnCreate.isEnabled = false

            val requestBody = AddDCRequest(
                name = name,
                username = username,
                email = email,
                password = password,
                case_solving = caseSolving
            )

            ApiClient.apiService.addCommitteeMember(requestBody)
                .enqueue(object : Callback<AddDCResponse> {

                    override fun onResponse(
                        call: Call<AddDCResponse>,
                        response: Response<AddDCResponse>
                    ) {

                        btnCreate.isEnabled = true

                        if (response.isSuccessful) {

                            Toast.makeText(
                                this@AddDCMemberActivity,
                                response.body()?.message
                                    ?: "Committee Member Added",
                                Toast.LENGTH_LONG
                            ).show()

                            finish()

                        } else {

                            Toast.makeText(
                                this@AddDCMemberActivity,
                                response.errorBody()?.string()
                                    ?: "Server Error",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }

                    override fun onFailure(
                        call: Call<AddDCResponse>,
                        t: Throwable
                    ) {

                        btnCreate.isEnabled = true

                        Toast.makeText(
                            this@AddDCMemberActivity,
                            t.localizedMessage,
                            Toast.LENGTH_LONG
                        ).show()
                    }
                })
        }
    }
}