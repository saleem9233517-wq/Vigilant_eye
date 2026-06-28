package com.example.fyp.activity

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.fyp.R

class StudentDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.item_student_activity)

        findViewById<TextView>(R.id.tvName).text =
            intent.getStringExtra("name")

        findViewById<TextView>(R.id.tvReg).text =
            intent.getStringExtra("regno")

        findViewById<TextView>(R.id.tvActivity).text =
            intent.getStringExtra("activity")

        findViewById<TextView>(R.id.tvDate).text =
            intent.getStringExtra("date")

        findViewById<TextView>(R.id.tvTime).text =
            intent.getStringExtra("time")

        findViewById<TextView>(R.id.tvLocation).text =
            intent.getStringExtra("location")
    }
}