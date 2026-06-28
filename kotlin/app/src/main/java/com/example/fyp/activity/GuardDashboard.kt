package com.example.fyp.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fyp.R
import com.example.fyp.adapter.ExitControlAdapter
import com.example.fyp.api.ApiClient
import com.example.fyp.model.ExitControlModel
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class GuardDashboardActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var exitAdapter: ExitControlAdapter
    private lateinit var tvGuardHeader: TextView
    private lateinit var tvWelcome: TextView
    private lateinit var progressBar: ProgressBar

    private val list = ArrayList<ExitControlModel>()
    private var username: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_guard_dashboard)

        tvGuardHeader = findViewById(R.id.tvGuardHeader)
        tvWelcome = findViewById(R.id.tvWelcome)
        progressBar = findViewById(R.id.progressBar)
        recyclerView = findViewById(R.id.rvExitControl)

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.setHasFixedSize(true)

        exitAdapter = ExitControlAdapter(list)
        recyclerView.adapter = exitAdapter

        username = intent.getStringExtra("username") ?: ""

        if (username.isEmpty()) {
            username = getSharedPreferences("USER", MODE_PRIVATE)
                .getString("username", "") ?: ""
        }

        tvGuardHeader.text = username
        tvWelcome.text = "Welcome back 👋"

        fetchGuardDetections()
    }

    // ==========================
    // API CALL (FIXED)
    // ==========================
    private fun fetchGuardDetections() {

        progressBar.visibility = View.VISIBLE

        ApiClient.apiService.showEclRecord()
            .enqueue(object : Callback<List<ExitControlModel>> {

                override fun onResponse(
                    call: Call<List<ExitControlModel>>,
                    response: Response<List<ExitControlModel>>
                ) {

                    progressBar.visibility = View.GONE

                    if (response.isSuccessful) {

                        list.clear()
                        response.body()?.let {
                            list.addAll(it)
                        }

                        exitAdapter.notifyDataSetChanged()

                    } else {

                        Toast.makeText(
                            this@GuardDashboardActivity,
                            "Server Error: ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()

                        Log.e("GUARD_API", response.errorBody()?.string().toString())
                    }
                }

                override fun onFailure(call: Call<List<ExitControlModel>>, t: Throwable) {

                    progressBar.visibility = View.GONE

                    Toast.makeText(
                        this@GuardDashboardActivity,
                        "Network Error: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()

                    Log.e("GUARD_API", "Failure", t)
                }
            })
    }

    override fun onBackPressed() {
        super.onBackPressed()
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}