////package com.example.fyp.activity
////
////import PendingPenaltyResponse
////import android.content.Intent
////import android.os.Bundle
////import android.view.View
////import android.widget.Toast
////import androidx.appcompat.app.AppCompatActivity
////import androidx.recyclerview.widget.LinearLayoutManager
////import com.example.fyp.adapter.PersonAdapter
////import com.example.fyp.api.ApiClient
////import com.example.fyp.databinding.ActivityHandleFineBinding
////import com.example.fyp.model.PendingPenaltyItem
////import com.example.fyp.model.SimpleResponse
////import com.example.fyp.model.UpdateFineRequest
////import retrofit2.Call
////import retrofit2.Callback
////import retrofit2.Response
////
////class HandleFineActivity : AppCompatActivity() {
////
////    private lateinit var binding: ActivityHandleFineBinding
////    private lateinit var adapter: PersonAdapter
////
////    private val personList = mutableListOf<PendingPenaltyItem>()
////
////    override fun onCreate(savedInstanceState: Bundle?) {
////        super.onCreate(savedInstanceState)
////
////        binding = ActivityHandleFineBinding.inflate(layoutInflater)
////        setContentView(binding.root)
////
////        setupRecycler()
////        setupClicks()
////        fetchPendingPenalties()
////    }
////
////    private fun setupRecycler() {
////        adapter = PersonAdapter(personList)
////
////        binding.rvPersons.layoutManager = LinearLayoutManager(this)
////        binding.rvPersons.adapter = adapter
////    }
////
////    private fun setupClicks() {
////
////        binding.btnUpdate.setOnClickListener {
////            updatePenalty()
////        }
////
////        binding.btnResolve.setOnClickListener {
////            startActivity(Intent(this, ResolvedCases::class.java))
////        }
////
////        binding.btnCancel.setOnClickListener {
////            finish()
////        }
////    }
////
////    // ================= LOAD DATA =================
////    private fun fetchPendingPenalties() {
////
////        binding.progressBar.visibility = View.VISIBLE
////
////        ApiClient.apiService.showAllPendingPenalties()
////            .enqueue(object : Callback<PendingPenaltyResponse> {
////
////                override fun onResponse(
////                    call: Call<PendingPenaltyResponse>,
////                    response: Response<PendingPenaltyResponse>
////                ) {
////
////                    binding.progressBar.visibility = View.GONE
////
////                    if (response.isSuccessful) {
////
////                        personList.clear()
////
////                        val data: Collection<PendingPenaltyItem> =
////                            (response.body()?.pending_penalties ?: emptyList()) as Collection<PendingPenaltyItem>
////
////                        personList.addAll(data)
////
////                        adapter.notifyDataSetChanged()
////
////                    } else {
////
////                        Toast.makeText(
////                            this@HandleFineActivity,
////                            "No data found",
////                            Toast.LENGTH_SHORT
////                        ).show()
////                    }
////                }
////
////                override fun onFailure(
////                    call: Call<PendingPenaltyResponse>,
////                    t: Throwable
////                ) {
////
////                    binding.progressBar.visibility = View.GONE
////
////                    Toast.makeText(
////                        this@HandleFineActivity,
////                        t.message ?: "Error",
////                        Toast.LENGTH_SHORT
////                    ).show()
////                }
////            })
////    }
////
////    // ================= UPDATE PENALTY =================
////    private fun updatePenalty() {
////
////        val selected = personList.filter { it.isSelected }
////
////        if (selected.isEmpty()) {
////            Toast.makeText(this, "Select records first", Toast.LENGTH_SHORT).show()
////            return
////        }
////
////        val message = binding.etPenaltyInput.text.toString().trim()
////
////        if (message.isEmpty()) {
////            Toast.makeText(this, "Enter message", Toast.LENGTH_SHORT).show()
////            return
////        }
////
////        binding.progressBar.visibility = View.VISIBLE
////
////        var index = 0
////
////        fun sendNext() {
////
////            if (index >= selected.size) {
////
////                binding.progressBar.visibility = View.GONE
////
////                Toast.makeText(this, "Updated Successfully", Toast.LENGTH_SHORT).show()
////
////                adapter.notifyDataSetChanged()
////                return
////            }
////
////            val item = selected[index]
////
////            val request = UpdateFineRequest(
////                penalty_id = item.penalty_id,
////                penalty_message = message,
////                status = "Pending"
////            )
////
////            ApiClient.apiService.updatePendingPenalty(request)
////                .enqueue(object : Callback<SimpleResponse> {
////
////                    override fun onResponse(
////                        call: Call<SimpleResponse>,
////                        response: Response<SimpleResponse>
////                    ) {
////
////                        if (response.isSuccessful) {
////
////                            // ✅ SAFE UPDATE (immutable-safe)
////                            val pos = personList.indexOf(item)
////
////                            if (pos != -1) {
////                                personList[pos] =
////                                    item.copy(penalty_message = message)
////                            }
////
////                            adapter.notifyDataSetChanged()
////
////                            index++
////                            sendNext()
////
////                        } else {
////
////                            binding.progressBar.visibility = View.GONE
////
////                            Toast.makeText(
////                                this@HandleFineActivity,
////                                "Failed to update",
////                                Toast.LENGTH_SHORT
////                            ).show()
////                        }
////                    }
////
////                    override fun onFailure(
////                        call: Call<SimpleResponse>,
////                        t: Throwable
////                    ) {
////
////                        binding.progressBar.visibility = View.GONE
////
////                        Toast.makeText(
////                            this@HandleFineActivity,
////                            t.message ?: "Error",
////                            Toast.LENGTH_SHORT
////                        ).show()
////                    }
////                })
////        }
////
////        sendNext()
////    }
////}
//
//
//package com.example.fyp.activity
//
//import PendingPenaltyResponse
//import android.annotation.SuppressLint
//import android.content.Intent
//import android.os.Bundle
//import android.view.View
//import android.widget.Toast
//import androidx.appcompat.app.AppCompatActivity
//import androidx.recyclerview.widget.LinearLayoutManager
//import com.example.fyp.adapter.PersonAdapter
//import com.example.fyp.api.ApiClient
//import com.example.fyp.databinding.ActivityHandleFineBinding
//import com.example.fyp.model.PenaltyModel
//import com.example.fyp.model.SimpleResponse
//import com.example.fyp.model.UpdateFineRequest
//import retrofit2.Call
//import retrofit2.Callback
//import retrofit2.Response
//
//class HandleFineActivity : AppCompatActivity() {
//
//    private lateinit var binding: ActivityHandleFineBinding
//    private lateinit var adapter: PersonAdapter
//
//    private val personList = mutableListOf<PenaltyModel>()
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//
//        binding = ActivityHandleFineBinding.inflate(layoutInflater)
//        setContentView(binding.root)
//
//        setupRecycler()
//        setupClicks()
//        fetchPendingPenalties()
//    }
//
//    private fun setupRecycler() {
//
//        adapter = PersonAdapter(personList)
//
//        binding.rvPersons.layoutManager = LinearLayoutManager(this)
//        binding.rvPersons.adapter = adapter
//    }
//
//    private fun setupClicks() {
//
//        binding.btnUpdate.setOnClickListener {
//            updatePenalty()
//        }
//
//        binding.btnResolve.setOnClickListener {
//            startActivity(Intent(this, ResolvedCases::class.java))
//        }
//
//        binding.btnCancel.setOnClickListener {
//            finish()
//        }
//    }
//
//    // ================= LOAD DATA =================
//
//    private fun fetchPendingPenalties() {
//
//        binding.progressBar.visibility = View.VISIBLE
//
//        ApiClient.apiService.showAllPendingPenalties()
//            .enqueue(object : Callback<PendingPenaltyResponse> {
//
//                @SuppressLint("NotifyDataSetChanged")
//                override fun onResponse(
//                    call: Call<PendingPenaltyResponse>,
//                    response: Response<PendingPenaltyResponse>
//                ) {
//
//                    binding.progressBar.visibility = View.GONE
//
//                    if (response.isSuccessful) {
//
//                        personList.clear()
//
//                        val data = response.body()?.pending_penalties ?: emptyList()
//
//                        personList.addAll(data)
//
//                        adapter.notifyDataSetChanged()
//
//                    } else {
//
//                        Toast.makeText(
//                            this@HandleFineActivity,
//                            "No data found",
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    }
//                }
//
//                override fun onFailure(
//                    call: Call<PendingPenaltyResponse>,
//                    t: Throwable
//                ) {
//
//                    binding.progressBar.visibility = View.GONE
//
//                    Toast.makeText(
//                        this@HandleFineActivity,
//                        t.message ?: "Error",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                }
//            })
//    }
//
//    // ================= UPDATE PENALTY =================
//
//    private fun updatePenalty() {
//
//        val selected = personList.filter { it.isSelected }
//
//        if (selected.isEmpty()) {
//
//            Toast.makeText(
//                this,
//                "Select records first",
//                Toast.LENGTH_SHORT
//            ).show()
//
//            return
//        }
//
//        val message = binding.etPenaltyInput.text.toString().trim()
//
//        if (message.isEmpty()) {
//
//            Toast.makeText(
//                this,
//                "Enter message",
//                Toast.LENGTH_SHORT
//            ).show()
//
//            return
//        }
//
//        binding.progressBar.visibility = View.VISIBLE
//
//        var index = 0
//
//        fun sendNext() {
//
//            if (index >= selected.size) {
//
//                binding.progressBar.visibility = View.GONE
//
//                Toast.makeText(
//                    this,
//                    "Updated Successfully",
//                    Toast.LENGTH_SHORT
//                ).show()
//
//                adapter.notifyDataSetChanged()
//                return
//            }
//
//            val item = selected[index]
//
//            val request = UpdateFineRequest(
//                penalty_id = item.penalty_id,
//                penalty_message = message,
//                status = "Pending"
//            )
//
//            ApiClient.apiService.updatePendingPenalty(request)
//                .enqueue(object : Callback<SimpleResponse> {
//
//                    override fun onResponse(
//                        call: Call<SimpleResponse>,
//                        response: Response<SimpleResponse>
//                    ) {
//
//                        if (response.isSuccessful) {
//
//                            val pos = personList.indexOf(item)
//
//                            if (pos != -1) {
//                                personList[pos].penalty_message = message
//                            }
//
//                            adapter.notifyDataSetChanged()
//
//                            index++
//                            sendNext()
//
//                        } else {
//
//                            binding.progressBar.visibility = View.GONE
//
//                            Toast.makeText(
//                                this@HandleFineActivity,
//                                "Failed to update",
//                                Toast.LENGTH_SHORT
//                            ).show()
//                        }
//                    }
//
//                    override fun onFailure(
//                        call: Call<SimpleResponse>,
//                        t: Throwable
//                    ) {
//
//                        binding.progressBar.visibility = View.GONE
//
//                        Toast.makeText(
//                            this@HandleFineActivity,
//                            t.message ?: "Error",
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    }
//                })
//        }
//
//        sendNext()
//    }
//}

package com.example.fyp.activity

import PendingPenaltyResponse
import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fyp.adapter.PersonAdapter
import com.example.fyp.api.ApiClient
import com.example.fyp.databinding.ActivityHandleFineBinding
import com.example.fyp.model.PenaltyModel
import com.example.fyp.model.SimpleResponse
import com.example.fyp.model.UpdateFineRequest
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HandleFineActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHandleFineBinding
    private lateinit var adapter: PersonAdapter

    private val personList = mutableListOf<PenaltyModel>()

    // =========================
    // USER ID
    // =========================
    private var userId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityHandleFineBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // =========================
        // GET USER ID FROM INTENT
        // =========================
        userId = intent.getIntExtra("user_id", 0)

        if (userId == 0) {
            Toast.makeText(this, "Invalid User ID", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupRecycler()
        setupClicks()
        fetchPendingPenalties()
    }

    private fun setupRecycler() {

        adapter = PersonAdapter(personList)

        binding.rvPersons.layoutManager =
            LinearLayoutManager(this)

        binding.rvPersons.adapter = adapter
    }

    private fun setupClicks() {

        binding.btnUpdate.setOnClickListener {
            updatePenalty()
        }

        binding.btnResolve.setOnClickListener {

            val intent =
                Intent(this, ResolvedCases::class.java)

            intent.putExtra("user_id", userId)

            startActivity(intent)
        }

        binding.btnCancel.setOnClickListener {
            finish()
        }
    }

    private fun fetchPendingPenalties() {

        binding.progressBar.visibility = View.VISIBLE

        ApiClient.apiService
            .showAllPendingPenalties(userId)
            .enqueue(object : Callback<PendingPenaltyResponse> {

                @SuppressLint("NotifyDataSetChanged")
                override fun onResponse(
                    call: Call<PendingPenaltyResponse>,
                    response: Response<PendingPenaltyResponse>
                ) {

                    binding.progressBar.visibility = View.GONE

                    if (response.isSuccessful) {

                        personList.clear()

                        val data =
                            response.body()?.pending_penalties
                                ?: emptyList()

                        personList.addAll(data)

                        adapter.notifyDataSetChanged()

                    } else {

                        val error =
                            response.errorBody()?.string()

                        Log.e("API_ERROR", error ?: "Unknown")

                        Toast.makeText(
                            this@HandleFineActivity,
                            error ?: "No data found",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(
                    call: Call<PendingPenaltyResponse>,
                    t: Throwable
                ) {

                    binding.progressBar.visibility = View.GONE

                    Toast.makeText(
                        this@HandleFineActivity,
                        t.message ?: "Error",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun updatePenalty() {

        val selected =
            personList.filter { it.isSelected }

        if (selected.isEmpty()) {

            Toast.makeText(
                this,
                "Select records first",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val message =
            binding.etPenaltyInput.text.toString().trim()

        if (message.isEmpty()) {

            Toast.makeText(
                this,
                "Enter message",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        binding.progressBar.visibility = View.VISIBLE

        var index = 0

        fun sendNext() {

            if (index >= selected.size) {

                binding.progressBar.visibility = View.GONE

                Toast.makeText(
                    this,
                    "Updated Successfully",
                    Toast.LENGTH_SHORT
                ).show()

                adapter.notifyDataSetChanged()

                return
            }

            val item = selected[index]

            val request = UpdateFineRequest(
                penalty_id = item.penalty_id,
                penalty_message = message,
                status = "Pending"
            )

            ApiClient.apiService
                .updatePendingPenalty(
                    userId,
                    request
                )
                .enqueue(object : Callback<SimpleResponse> {

                    override fun onResponse(
                        call: Call<SimpleResponse>,
                        response: Response<SimpleResponse>
                    ) {

                        if (response.isSuccessful) {

                            val pos =
                                personList.indexOf(item)

                            if (pos != -1) {

                                personList[pos]
                                    .penalty_message = message
                            }

                            adapter.notifyDataSetChanged()

                            index++

                            sendNext()

                        } else {

                            binding.progressBar.visibility =
                                View.GONE

                            val error =
                                response.errorBody()?.string()

                            Log.e(
                                "UPDATE_ERROR",
                                error ?: "Unknown"
                            )

                            Toast.makeText(
                                this@HandleFineActivity,
                                error ?: "Failed",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                    override fun onFailure(
                        call: Call<SimpleResponse>,
                        t: Throwable
                    ) {

                        binding.progressBar.visibility =
                            View.GONE

                        Toast.makeText(
                            this@HandleFineActivity,
                            t.message ?: "Error",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                })
        }

        sendNext()
    }
}