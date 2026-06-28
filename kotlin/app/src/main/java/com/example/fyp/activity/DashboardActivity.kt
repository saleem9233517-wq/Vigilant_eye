//package com.example.fyp.activity
//
//import android.annotation.SuppressLint
//import android.content.Intent
//import android.os.Bundle
//import android.text.Editable
//import android.text.TextWatcher
//import android.util.Log
//import android.widget.EditText
//import android.widget.ImageView
//import android.widget.TextView
//import android.widget.Toast
//import androidx.appcompat.app.AppCompatActivity
//import androidx.recyclerview.widget.LinearLayoutManager
//import androidx.recyclerview.widget.RecyclerView
//import com.example.fyp.R
//import com.example.fyp.adapter.PenaltyAdapter
//import com.example.fyp.api.ApiClient
//import com.example.fyp.model.PenaltyModel
//import com.google.android.material.bottomnavigation.BottomNavigationView
//import com.squareup.picasso.Picasso
//import retrofit2.Call
//import retrofit2.Callback
//import retrofit2.Response
//import java.util.*
//
//class DashboardActivity : AppCompatActivity() {
//
//    private lateinit var adapter: PenaltyAdapter
//    private val fullList = ArrayList<PenaltyModel>()
//    private val showList = ArrayList<PenaltyModel>()
//    private var currentQuery = ""
//
//    private var username: String = ""
//    private var userId: Int = -1
//
//    @SuppressLint("MissingInflatedId")
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_dashboard)
//
//        val imgProfile = findViewById<ImageView>(R.id.imgProfile)
//        val tvUsername = findViewById<TextView>(R.id.tvUsername)
//        val rv = findViewById<RecyclerView>(R.id.rvPenalty)
//        val etSearch = findViewById<EditText>(R.id.etSearch)
//        val btnNotification = findViewById<ImageView>(R.id.btnNotification)
//        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
//
//        // ===============================
//        // USER DATA
//        // ===============================
//        username = intent.getStringExtra("username") ?: ""
//
//        if (username.isEmpty()) {
//            username = getSharedPreferences("USER", MODE_PRIVATE)
//                .getString("username", "") ?: ""
//        }
//
//        userId = intent.getIntExtra("user_id", -1)
//
//        // fallback from SharedPreferences
//        if (userId == -1) {
//            userId = getSharedPreferences("USER", MODE_PRIVATE)
//                .getInt("user_id", -1)
//        }
//
//        val profileImage = intent.getStringExtra("profile_image") ?: ""
//
//        tvUsername.text = if (username.isNotEmpty()) "Hi $username" else "Hi User"
//
//        // Save user data
//        getSharedPreferences("USER", MODE_PRIVATE)
//            .edit()
//            .putString("username", username)
//            .putInt("user_id", userId)
//            .apply()
//
//        Log.d("DASHBOARD", "Username = $username")
//        Log.d("DASHBOARD", "UserID = $userId")
//
//        // ===============================
//        // PROFILE IMAGE
//        // ===============================
//        if (profileImage.isNotEmpty()) {
//            Picasso.get()
//                .load(profileImage)
//                .placeholder(R.drawable.ic_profile)
//                .error(R.drawable.ic_profile)
//                .into(imgProfile)
//        } else {
//            imgProfile.setImageResource(R.drawable.ic_profile)
//        }
//
//        // ===============================
//        // RECYCLER VIEW
//        // ===============================
//        rv.layoutManager = LinearLayoutManager(this)
//        adapter = PenaltyAdapter(showList)
//        rv.adapter = adapter
//
//        if (userId != -1) {
//            fetchPenalties(userId)
//        } else {
//            Toast.makeText(this, "Invalid User ID", Toast.LENGTH_SHORT).show()
//        }
//
//        // ===============================
//        // NOTIFICATION
//        // ===============================
//        btnNotification.setOnClickListener {
//
//            startActivity(Intent(this, NotificationActivity::class.java).apply {
//                putExtra("username", username)
//                putExtra("user_id", userId)
//            })
//        }
//
//        // ===============================
//        // SEARCH
//        // ===============================
//        etSearch.addTextChangedListener(object : TextWatcher {
//
//            override fun afterTextChanged(s: Editable?) {
//                currentQuery = s.toString()
//                applySearch()
//            }
//
//            override fun beforeTextChanged(
//                s: CharSequence?,
//                start: Int,
//                count: Int,
//                after: Int
//            ) {
//            }
//
//            override fun onTextChanged(
//                s: CharSequence?,
//                start: Int,
//                before: Int,
//                count: Int
//            ) {
//            }
//        })
//
//        // ===============================
//        // BOTTOM NAV
//        // ===============================
//        bottomNav.selectedItemId = R.id.menu_penalty
//
//        bottomNav.setOnItemSelectedListener {
//
//            when (it.itemId) {
//
//                R.id.menu_penalty -> true
//
//                R.id.menu_password -> {
//
//                    startActivity(Intent(this, ChangePasswordActivity::class.java).apply {
//                        putExtra("username", username)
//                        putExtra("user_id", userId)
//                    })
//
//                    true
//                }
//
//                else -> false
//            }
//        }
//    }
//
//    // ===============================
//    // SEARCH FILTER
//    // ===============================
//    @SuppressLint("NotifyDataSetChanged")
//    private fun applySearch() {
//
//        val query = currentQuery.trim().lowercase(Locale.getDefault())
//
//        showList.clear()
//
//        if (query.isEmpty()) {
//
//            showList.addAll(fullList)
//
//        } else {
//
//            showList.addAll(fullList.filter { item ->
//
//                listOf(
//                    item.activity,
//                    item.location,
//                    item.date,
//                    item.time,
//                    item.status,
//                    item.penalty_message
//                ).any {
//                    it?.lowercase(Locale.getDefault())?.contains(query) == true
//                }
//            })
//        }
//
//        adapter.notifyDataSetChanged()
//    }
//
//    // ===============================
//    // FETCH PENALTIES
//    // ===============================
//    private fun fetchPenalties(userId: Int) {
//
//        val body = mapOf("user_id" to userId)
//
//        Log.d("API_CALL", "Sending user_id = $userId")
//
//        ApiClient.apiService.getPenalties(body)
//            .enqueue(object : Callback<List<PenaltyModel>> {
//
//                override fun onResponse(
//                    call: Call<List<PenaltyModel>>,
//                    response: Response<List<PenaltyModel>>
//                ) {
//
//                    Log.d("API_RESPONSE", "Code = ${response.code()}")
//
//                    if (response.isSuccessful) {
//
//                        val penalties = response.body()
//
//                        if (!penalties.isNullOrEmpty()) {
//
//                            fullList.clear()
//                            fullList.addAll(penalties)
//
//                            showList.clear()
//                            showList.addAll(fullList)
//
//                            adapter.notifyDataSetChanged()
//
//                        } else {
//
//                            Toast.makeText(
//                                this@DashboardActivity,
//                                "No penalties found",
//                                Toast.LENGTH_SHORT
//                            ).show()
//                        }
//
//                    } else {
//
//                        Toast.makeText(
//                            this@DashboardActivity,
//                            "Server Error: ${response.code()}",
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    }
//                }
//
//                override fun onFailure(
//                    call: Call<List<PenaltyModel>>,
//                    t: Throwable
//                ) {
//
//                    Toast.makeText(
//                        this@DashboardActivity,
//                        "API Error: ${t.message}",
//                        Toast.LENGTH_SHORT
//                    ).show()
//
//                    Log.e("API_FAIL", t.message.toString())
//                }
//            })
//    }
//    override fun onBackPressed() {
//        super.onBackPressed()
//        startActivity(Intent(this, LoginActivity::class.java))
//        finish()
//    }



package com.example.fyp.activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fyp.R
import com.example.fyp.adapter.PenaltyAdapter
import com.example.fyp.api.ApiClient
import com.example.fyp.model.PenaltyModel
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.squareup.picasso.Picasso
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*

class DashboardActivity : AppCompatActivity() {

    private lateinit var adapter: PenaltyAdapter
    private val fullList = ArrayList<PenaltyModel>()
    private val showList = ArrayList<PenaltyModel>()
    private var currentQuery = ""

    private var username: String = ""
    private var userId: Int = -1

    private var selectedFilter = "ALL"   // ✅ FILTER STATE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        val imgProfile = findViewById<ImageView>(R.id.imgProfile)
        val tvUsername = findViewById<TextView>(R.id.tvUsername)
        val rv = findViewById<RecyclerView>(R.id.rvPenalty)
        val etSearch = findViewById<EditText>(R.id.etSearch)
        val btnNotification = findViewById<ImageView>(R.id.btnNotification)
        val btnFilter = findViewById<ImageView>(R.id.btnFilter)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)

        // ================= USER =================
        username = intent.getStringExtra("username") ?: ""
        if (username.isEmpty()) {
            username = getSharedPreferences("USER", MODE_PRIVATE)
                .getString("username", "") ?: ""
        }

        userId = intent.getIntExtra("user_id", -1)

        if (userId == -1) {
            userId = getSharedPreferences("USER", MODE_PRIVATE)
                .getInt("user_id", -1)
        }

        val profileImage = intent.getStringExtra("profile_image") ?: ""

        tvUsername.text = if (username.isNotEmpty()) "Hi $username" else "Hi User"

        // ================= PROFILE =================
        if (profileImage.isNotEmpty()) {
            Picasso.get()
                .load(profileImage)
                .placeholder(R.drawable.ic_profile)
                .error(R.drawable.ic_profile)
                .into(imgProfile)
        }

        // ================= RECYCLER =================
        rv.layoutManager = LinearLayoutManager(this)
        adapter = PenaltyAdapter(showList)
        rv.adapter = adapter

        if (userId != -1) fetchPenalties(userId)

        // ================= FILTER BUTTON =================
        btnFilter.setOnClickListener {
            showFilterDialog()
        }

        // ================= SEARCH =================
        etSearch.addTextChangedListener(object : android.text.TextWatcher {

            override fun afterTextChanged(s: android.text.Editable?) {
                currentQuery = s.toString()
                applySearch()
            }

            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?, start: Int, before: Int, count: Int
            ) {}
        })

        // ================= NOTIFICATION =================
        btnNotification.setOnClickListener {
            startActivity(Intent(this, NotificationActivity::class.java).apply {
                putExtra("username", username)
                putExtra("user_id", userId)
            })
        }

        // ================= BOTTOM NAV =================
        bottomNav.selectedItemId = R.id.menu_penalty

        bottomNav.setOnItemSelectedListener {
            when (it.itemId) {

                R.id.menu_penalty -> true

                R.id.menu_password -> {
                    startActivity(Intent(this, ChangePasswordActivity::class.java).apply {
                        putExtra("username", username)
                        putExtra("user_id", userId)
                    })
                    true
                }

                else -> false
            }
        }
    }

    // ================= FILTER DIALOG =================
    private fun showFilterDialog() {

        val options = arrayOf("ALL", "PENDING", "RESOLVED")

        android.app.AlertDialog.Builder(this)
            .setTitle("Select Filter")
            .setItems(options) { _, which ->

                selectedFilter = options[which]
                applySearch()
            }
            .show()
    }

    // ================= SEARCH + FILTER =================
    @SuppressLint("NotifyDataSetChanged")
    private fun applySearch() {

        val query = currentQuery.trim().lowercase(Locale.getDefault())

        showList.clear()

        var tempList = when (selectedFilter) {

            "PENDING" -> fullList.filter {
                it.status?.lowercase() == "pending"
            }

            "RESOLVED" -> fullList.filter {
                it.status?.lowercase() == "resolved"
            }

            else -> fullList
        }

        if (query.isNotEmpty()) {

            tempList = tempList.filter { item ->
                listOf(
                    item.activity,
                    item.location,
                    item.date,
                    item.time,
                    item.status,
                    item.penalty_message
                ).any {
                    it?.lowercase(Locale.getDefault())?.contains(query) == true
                }
            }
        }

        showList.addAll(tempList)
        adapter.notifyDataSetChanged()
    }

    // ================= API =================
    private fun fetchPenalties(userId: Int) {

        val body = mapOf("user_id" to userId)

        ApiClient.apiService.getPenalties(body)
            .enqueue(object : Callback<List<PenaltyModel>> {

                override fun onResponse(
                    call: Call<List<PenaltyModel>>,
                    response: Response<List<PenaltyModel>>
                ) {

                    if (response.isSuccessful) {

                        val penalties = response.body()

                        if (!penalties.isNullOrEmpty()) {

                            fullList.clear()
                            fullList.addAll(penalties)

                            applySearch()   // ✅ IMPORTANT

                        } else {
                            Toast.makeText(
                                this@DashboardActivity,
                                "No penalties found",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }

                override fun onFailure(call: Call<List<PenaltyModel>>, t: Throwable) {
                    Toast.makeText(
                        this@DashboardActivity,
                        t.message ?: "Error",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    override fun onBackPressed() {
        super.onBackPressed()
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}