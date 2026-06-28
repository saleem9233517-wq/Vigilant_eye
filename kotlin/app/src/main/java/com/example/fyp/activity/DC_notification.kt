package com.example.fyp.activity

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fyp.adapter.DCNotificationAdapter
import com.example.fyp.api.ApiClient
import com.example.fyp.databinding.ActivityDcNotificationBinding
import com.example.fyp.model.NotificationResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DCNotificationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDcNotificationBinding
    private lateinit var adapter: DCNotificationAdapter

    private var userId: Int = 0
    private var username: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDcNotificationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        try {

            // ================= SAFE INTENT =================
            userId = intent.getIntExtra("user_id", 0)
            username = intent.getStringExtra("username") ?: ""

            if (userId == 0 || username.isEmpty()) {
                Toast.makeText(this, "Invalid user session", Toast.LENGTH_SHORT).show()
                finish()
                return
            }

            // ================= RECYCLER =================
            adapter = DCNotificationAdapter(emptyList())

            binding.recyclerView.layoutManager =
                LinearLayoutManager(this)

            binding.recyclerView.adapter = adapter

            loadNotifications()

        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    // ================= API CALL =================
    private fun loadNotifications() {

        val request = mapOf("username" to username)

        ApiClient.apiService.getDCNotifications(request)
            .enqueue(object : Callback<NotificationResponse> {

                override fun onResponse(
                    call: Call<NotificationResponse>,
                    response: Response<NotificationResponse>
                ) {

                    try {

                        if (!response.isSuccessful) {
                            Toast.makeText(
                                this@DCNotificationActivity,
                                "Server error",
                                Toast.LENGTH_SHORT
                            ).show()
                            return
                        }

                        val data = response.body()?.notifications ?: emptyList()

                        if (data.isEmpty()) {
                            Toast.makeText(
                                this@DCNotificationActivity,
                                "No notifications",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        adapter.updateData(data)

                    } catch (e: Exception) {
                        Toast.makeText(
                            this@DCNotificationActivity,
                            "Parse error",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<NotificationResponse>, t: Throwable) {
                    Toast.makeText(
                        this@DCNotificationActivity,
                        t.message ?: "Network error",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }
}