package com.example.fyp.activity

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.fyp.R
import com.example.fyp.api.ApiClient
import com.example.fyp.model.AddPenaltyRequest
import com.example.fyp.model.SimpleResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AddFine : AppCompatActivity() {

    private lateinit var tvActivity: TextView
    private lateinit var tvLocation: TextView
    private lateinit var tvStudent: TextView
    private lateinit var tvSection: TextView

    private lateinit var etMessage: EditText
    private lateinit var btnSubmit: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvStatus: TextView

    private var detectionId: Int = -1
    private var regno: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_fine)

        initViews()

        // RECEIVE DATA
        detectionId = intent.getIntExtra("detection_id", -1)

        regno = intent.getStringExtra("regno") ?: ""

        tvActivity.text = intent.getStringExtra("activity") ?: ""
        tvLocation.text = intent.getStringExtra("location") ?: ""
        tvStudent.text = intent.getStringExtra("student") ?: ""
        tvSection.text = intent.getStringExtra("section") ?: ""

        if (detectionId == -1) {
            Toast.makeText(this, "Invalid Detection ID", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        if (regno.isEmpty()) {
            Toast.makeText(this, "Registration Number Missing", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        btnSubmit.setOnClickListener {
            submitFine()
        }
    }

    private fun initViews() {

        tvActivity = findViewById(R.id.tvActivity)
        tvLocation = findViewById(R.id.tvLocation)
        tvStudent = findViewById(R.id.tvStudent)
        tvSection = findViewById(R.id.tvSection)

        etMessage = findViewById(R.id.etMessage)
        btnSubmit = findViewById(R.id.btnSubmit)
        progressBar = findViewById(R.id.progressBar)
        tvStatus = findViewById(R.id.tvStatus)

        btnSubmit.isEnabled = true
    }

    private fun submitFine() {

        val message = etMessage.text.toString().trim()

        if (message.isEmpty()) {
            etMessage.error = "Enter fine message"
            return
        }

        progressBar.visibility = View.VISIBLE
        btnSubmit.isEnabled = false

        val request = AddPenaltyRequest(
            detection_id = detectionId,
            penalty_message = message,
            regno = regno
        )

        ApiClient.apiService.addPenaltyToDetection(request)
            .enqueue(object : Callback<SimpleResponse> {

                override fun onResponse(
                    call: Call<SimpleResponse>,
                    response: Response<SimpleResponse>
                ) {

                    progressBar.visibility = View.GONE
                    btnSubmit.isEnabled = true

                    if (response.isSuccessful) {

                        tvStatus.text = "✅ Fine Added Successfully"

                        Toast.makeText(
                            this@AddFine,
                            "Penalty Added Successfully",
                            Toast.LENGTH_SHORT
                        ).show()

                        finish()

                    } else {

                        tvStatus.text = "❌ Failed: ${response.code()}"

                        Toast.makeText(
                            this@AddFine,
                            "Failed: ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(
                    call: Call<SimpleResponse>,
                    t: Throwable
                ) {

                    progressBar.visibility = View.GONE
                    btnSubmit.isEnabled = true

                    tvStatus.text = "❌ Error: ${t.message}"

                    Toast.makeText(
                        this@AddFine,
                        t.message,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }
}