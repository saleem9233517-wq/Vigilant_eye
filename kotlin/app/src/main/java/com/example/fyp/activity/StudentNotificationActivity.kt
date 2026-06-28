package com.example.fyp.activity

import android.content.Context
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fyp.R
import com.example.fyp.adapter.NotificationAdapter
import com.example.fyp.api.ApiClient
import com.example.fyp.model.NotificationModel
import com.example.fyp.model.NotificationResponse
import com.google.android.material.bottomnavigation.BottomNavigationView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class NotificationActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: NotificationAdapter
    private val list = mutableListOf<NotificationModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_notification)

        recyclerView = findViewById(R.id.rvNotification)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = NotificationAdapter(list)
        recyclerView.adapter = adapter

        val prefs = getSharedPreferences("USER", Context.MODE_PRIVATE)
        val username = prefs.getString("username", "") ?: ""

        if (username.isBlank()) {
            Toast.makeText(this, "Login session expired", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        fetchNotifications(username)
    }

    private fun fetchNotifications(username: String) {

        val body = mapOf("username" to username)

        ApiClient.apiService.getStudentNotifications(body)
            .enqueue(object : Callback<NotificationResponse> {

                override fun onResponse(
                    call: Call<NotificationResponse>,
                    response: Response<NotificationResponse>
                ) {

                    if (!response.isSuccessful) {
                        Toast.makeText(this@NotificationActivity, "Server error", Toast.LENGTH_SHORT).show()
                        return
                    }

                    val data = response.body()?.notifications ?: emptyList()

                    list.clear()
                    list.addAll(data)
                    adapter.notifyDataSetChanged()

                    if (data.isEmpty()) {
                        Toast.makeText(this@NotificationActivity, "No notifications", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<NotificationResponse>, t: Throwable) {
                    Toast.makeText(this@NotificationActivity, t.message ?: "Network error", Toast.LENGTH_SHORT).show()
                }
            })
    }
}