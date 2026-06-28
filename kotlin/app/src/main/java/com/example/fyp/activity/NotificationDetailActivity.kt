package com.example.fyp.activity

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.fyp.R

class NotificationDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification_detail)

        val tvTitle = findViewById<TextView>(R.id.tvTitle)
        val tvDate = findViewById<TextView>(R.id.tvDate)
        val tvLocation = findViewById<TextView>(R.id.tvLocation)
        val tvMessage = findViewById<TextView>(R.id.tvMessage)

        tvTitle.text = intent.getStringExtra("title") ?: "Activity"
        tvMessage.text = intent.getStringExtra("message") ?: ""
        tvLocation.text = intent.getStringExtra("location") ?: ""
        tvDate.text = intent.getStringExtra("date") ?: ""
    }
}