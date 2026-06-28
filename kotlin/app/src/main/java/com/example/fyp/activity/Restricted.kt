//////package com.example.fyp.activity
//////
//////import android.app.DatePickerDialog
//////import android.os.Bundle
//////import android.util.Log
//////import android.widget.*
//////import androidx.appcompat.app.AppCompatActivity
//////import androidx.cardview.widget.CardView
//////import com.example.fyp.R
//////import com.example.fyp.api.ApiClient
//////import com.example.fyp.model.StudentActivityResponse
//////import retrofit2.Call
//////import retrofit2.Callback
//////import retrofit2.Response
//////import java.text.SimpleDateFormat
//////import java.util.*
//////
//////class Restricted : AppCompatActivity() {
//////
//////    private lateinit var etAridNo: EditText
//////    private lateinit var etFromDate: EditText
//////    private lateinit var etToDate: EditText
//////    private lateinit var btnShow: Button
//////    private lateinit var containerLayout: LinearLayout
//////
//////    private var aridno: String = ""
//////
//////    override fun onCreate(savedInstanceState: Bundle?) {
//////        super.onCreate(savedInstanceState)
//////        setContentView(R.layout.activity_restricted)
//////
//////        // INIT VIEWS
//////        etAridNo = findViewById(R.id.etAridNo)
//////        etFromDate = findViewById(R.id.etFromDate)
//////        etToDate = findViewById(R.id.etToDate)
//////        btnShow = findViewById(R.id.btnShow)
//////        containerLayout = findViewById(R.id.containerLayout)
//////
//////        // optional intent
//////        aridno = intent.getStringExtra("aridno") ?: ""
//////        if (aridno.isNotEmpty()) {
//////            etAridNo.setText(aridno)
//////        }
//////
//////        // date pickers
//////        etFromDate.setOnClickListener { showDatePicker(etFromDate) }
//////        etToDate.setOnClickListener { showDatePicker(etToDate) }
//////
//////        btnShow.setOnClickListener {
//////
//////            val input = etAridNo.text.toString().trim()
//////
//////            if (input.isEmpty()) {
//////                Toast.makeText(this, "Enter ARID", Toast.LENGTH_SHORT).show()
//////                return@setOnClickListener
//////            }
//////
//////            aridno = input
//////
//////            val start = etFromDate.text.toString().trim().ifBlank { null }
//////            val end = etToDate.text.toString().trim().ifBlank { null }
//////
//////            fetchStudentActivity(start, end)
//////        }
//////    }
//////
//////    // ================= API =================
//////    private fun fetchStudentActivity(startDate: String?, endDate: String?) {
//////
//////        containerLayout.removeAllViews()
//////
//////        ApiClient.apiService.getStudentActivity(
//////            aridno = aridno,
//////            startDate = startDate,
//////            endDate = endDate
//////        ).enqueue(object : Callback<StudentActivityResponse> {
//////
//////            override fun onResponse(
//////                call: Call<StudentActivityResponse>,
//////                response: Response<StudentActivityResponse>
//////            ) {
//////
//////                if (!response.isSuccessful) {
//////                    Toast.makeText(this@Restricted, "Server Error", Toast.LENGTH_SHORT).show()
//////                    return
//////                }
//////
//////                val body = response.body()
//////
//////                if (body == null || body.student == null) {
//////                    Toast.makeText(this@Restricted, "No Data Found", Toast.LENGTH_SHORT).show()
//////                    return
//////                }
//////
//////                // student card
//////                addCard(
//////                    body.student.name ?: "Unknown",
//////                    body.student.aridno ?: "",
//////                    body.counts?.total ?: 0
//////                )
//////
//////                // activities
//////                body.activities?.forEach {
//////                    addCard(
//////                        it.activity ?: "Activity",
//////                        body.student.aridno ?: "",
//////                        body.counts?.total ?: 0
//////                    )
//////                }
//////            }
//////
//////            override fun onFailure(call: Call<StudentActivityResponse>, t: Throwable) {
//////                Log.e("Restricted", t.message.toString())
//////                Toast.makeText(this@Restricted, "Network Error", Toast.LENGTH_SHORT).show()
//////            }
//////        })
//////    }
//////
//////    // ================= DATE PICKER =================
//////    private fun showDatePicker(editText: EditText) {
//////
//////        val calendar = Calendar.getInstance()
//////
//////        DatePickerDialog(
//////            this,
//////            { _, year, month, day ->
//////
//////                val c = Calendar.getInstance()
//////                c.set(year, month, day)
//////
//////                val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
//////                editText.setText(format.format(c.time))
//////            },
//////            calendar.get(Calendar.YEAR),
//////            calendar.get(Calendar.MONTH),
//////            calendar.get(Calendar.DAY_OF_MONTH)
//////        ).show()
//////    }
//////
//////    // ================= UI CARD =================
//////    private fun addCard(name: String, regno: String, cases: Int) {
//////
//////        val card = layoutInflater.inflate(
//////            R.layout.item_student,
//////            containerLayout,
//////            false
//////        ) as CardView
//////
//////        val tvLetter = card.findViewById<TextView>(R.id.tvLetter)
//////        val tvName = card.findViewById<TextView>(R.id.tvName)
//////        val tvReg = card.findViewById<TextView>(R.id.tvReg)
//////        val tvCases = card.findViewById<TextView>(R.id.tvCases)
//////
//////        tvLetter.text = name.firstOrNull()?.toString() ?: "?"
//////        tvName.text = name
//////        tvReg.text = regno
//////        tvCases.text = "$cases Cases"
//////
//////        containerLayout.addView(card)
//////    }
//////}
////
////
////package com.example.fyp.activity
////
////import android.app.DatePickerDialog
////import android.content.Intent
////import android.os.Bundle
////import android.util.Log
////import android.widget.*
////import androidx.appcompat.app.AppCompatActivity
////import androidx.cardview.widget.CardView
////import com.example.fyp.R
////import com.example.fyp.api.ApiClient
////import com.example.fyp.model.StudentActivityResponse
////import retrofit2.Call
////import retrofit2.Callback
////import retrofit2.Response
////import java.text.SimpleDateFormat
////import java.util.*
////
////class Restricted : AppCompatActivity() {
////
////    private lateinit var etAridNo: EditText
////    private lateinit var etFromDate: EditText
////    private lateinit var etToDate: EditText
////    private lateinit var btnShow: Button
////    private lateinit var containerLayout: LinearLayout
////
////    private var aridno: String = ""
////
////    override fun onCreate(savedInstanceState: Bundle?) {
////        super.onCreate(savedInstanceState)
////        setContentView(R.layout.activity_restricted)
////
////        etAridNo = findViewById(R.id.etAridNo)
////        etFromDate = findViewById(R.id.etFromDate)
////        etToDate = findViewById(R.id.etToDate)
////        btnShow = findViewById(R.id.btnShow)
////        containerLayout = findViewById(R.id.containerLayout)
////
////        etFromDate.setOnClickListener { showDate(etFromDate) }
////        etToDate.setOnClickListener { showDate(etToDate) }
////
////        btnShow.setOnClickListener {
////
////            val input = etAridNo.text.toString().trim()
////
////            if (input.isEmpty()) {
////                Toast.makeText(this, "Enter ARID", Toast.LENGTH_SHORT).show()
////                return@setOnClickListener
////            }
////
////            aridno = input
////
////            fetchData(
////                etFromDate.text.toString().ifBlank { null },
////                etToDate.text.toString().ifBlank { null }
////            )
////        }
////    }
////
////    // ================= API =================
////    private fun fetchData(start: String?, end: String?) {
////
////        containerLayout.removeAllViews()
////
////        ApiClient.apiService.getStudentActivity(
////            aridno = aridno,
////            startDate = start,
////            endDate = end
////        ).enqueue(object : Callback<StudentActivityResponse> {
////
////            override fun onResponse(
////                call: Call<StudentActivityResponse>,
////                response: Response<StudentActivityResponse>
////            ) {
////
////                val body = response.body()
////
////                if (body?.student == null) {
////                    Toast.makeText(this@Restricted, "No Data", Toast.LENGTH_SHORT).show()
////                    return
////                }
////
////                body.activities?.forEach { act ->
////
////                    addCard(
////                        name = body.student.name ?: "Unknown",
////                        regno = body.student.aridno ?: "",
////                        activity = act.activity ?: "",
////                        date = act.date ?: "",
////                        time = act.time ?: "",
////                        location = act.location ?: ""
////                    )
////                }
////            }
////
////            override fun onFailure(call: Call<StudentActivityResponse>, t: Throwable) {
////                Log.e("Restricted", t.message.toString())
////            }
////        })
////    }
////
////    // ================= CARD =================
////    private fun addCard(
////        name: String,
////        regno: String,
////        activity: String,
////        date: String,
////        time: String,
////        location: String
////    ) {
////
////        val card = layoutInflater.inflate(
////            R.layout.item_student,
////            containerLayout,
////            false
////        ) as CardView
////
////        val tvLetter = card.findViewById<TextView>(R.id.tvLetter)
////        val tvName = card.findViewById<TextView>(R.id.tvName)
////        val tvReg = card.findViewById<TextView>(R.id.tvReg)
////        val tvCases = card.findViewById<TextView>(R.id.tvCases)
////        val btnView = card.findViewById<Button>(R.id.btnViewDetails)
////
////        tvLetter.text = name.firstOrNull()?.toString() ?: "?"
////        tvName.text = name
////        tvReg.text = regno
////        tvCases.text = activity
////
////        // 🔥 VIEW DETAILS CLICK
////        btnView.setOnClickListener {
////
////            val intent = Intent(this, StudentDetailActivity::class.java)
////
////            intent.putExtra("name", name)
////            intent.putExtra("regno", regno)
////            intent.putExtra("activity", activity)
////            intent.putExtra("date", date)
////            intent.putExtra("time", time)
////            intent.putExtra("location", location)
////
////            startActivity(intent)
////        }
////
////        containerLayout.addView(card)
////    }
////
////    // ================= DATE PICKER =================
////    private fun showDate(editText: EditText) {
////
////        val c = Calendar.getInstance()
////
////        DatePickerDialog(
////            this,
////            { _, y, m, d ->
////
////                val cal = Calendar.getInstance()
////                cal.set(y, m, d)
////
////                val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
////                editText.setText(format.format(cal.time))
////            },
////            c.get(Calendar.YEAR),
////            c.get(Calendar.MONTH),
////            c.get(Calendar.DAY_OF_MONTH)
////        ).show()
////    }
//
////}
//
//package com.example.fyp.activity
//
//import android.app.DatePickerDialog
//import android.os.Bundle
//import android.view.View
//import android.widget.*
//import androidx.appcompat.app.AppCompatActivity
//import com.example.fyp.R
//import java.text.SimpleDateFormat
//import java.util.*
//
//class Restricted : AppCompatActivity() {
//
//    private lateinit var etAridNo: EditText
//    private lateinit var etFromDate: EditText
//    private lateinit var etToDate: EditText
//    private lateinit var btnShow: Button
//    private lateinit var containerLayout: LinearLayout
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_restricted)
//
//        etAridNo = findViewById(R.id.etAridNo)
//        etFromDate = findViewById(R.id.etFromDate)
//        etToDate = findViewById(R.id.etToDate)
//        btnShow = findViewById(R.id.btnShow)
//        containerLayout = findViewById(R.id.containerLayout)
//
//        etFromDate.setOnClickListener { pickDate(etFromDate) }
//        etToDate.setOnClickListener { pickDate(etToDate) }
//
//        btnShow.setOnClickListener {
//            loadDummyData() // API laga lena yahan
//        }
//    }
//
//    // ---------------- DATE PICKER ----------------
//    private fun pickDate(editText: EditText) {
//        val c = Calendar.getInstance()
//
//        DatePickerDialog(this, { _, y, m, d ->
//            val cal = Calendar.getInstance()
//            cal.set(y, m, d)
//
//            val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
//            editText.setText(format.format(cal.time))
//        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
//    }
//
//    // ---------------- LOAD DATA ----------------
//    private fun loadDummyData() {
//
//        containerLayout.removeAllViews()
//
//        // 🔥 Example list (API se replace kar dena)
//        val list = listOf(
//            Triple("Ali", "22-arid-001", "Absent in class"),
//            Triple("Usman", "22-arid-002", "Late entry"),
//            Triple("Ahmed", "22-arid-003", "Mobile usage")
//        )
//
//        for (item in list) {
//            addCard(
//                name = item.first,
//                regno = item.second,
//                activity = item.third,
//                date = "2026-05-18",
//                time = "10:30 AM",
//                location = "Lab 1"
//            )
//        }
//    }
//
//    // ---------------- CARD ----------------
//    private fun addCard(
//        name: String,
//        regno: String,
//        activity: String,
//        date: String,
//        time: String,
//        location: String
//    ) {
//
//        val view = layoutInflater.inflate(R.layout.item_student_activity, containerLayout, false)
//
//        val tvName = view.findViewById<TextView>(R.id.tvName)
//        val tvReg = view.findViewById<TextView>(R.id.tvReg)
//        val tvActivity = view.findViewById<TextView>(R.id.tvActivity)
//
//        val btn = view.findViewById<Button>(R.id.btnShowDetails)
//        val details = view.findViewById<LinearLayout>(R.id.detailsLayout)
//
//        val tvDate = view.findViewById<TextView>(R.id.tvDate)
//        val tvTime = view.findViewById<TextView>(R.id.tvTime)
//        val tvLocation = view.findViewById<TextView>(R.id.tvLocation)
//
//        // set data
//        tvName.text = name
//        tvReg.text = regno
//        tvActivity.text = activity
//
//        tvDate.text = "Date: $date"
//        tvTime.text = "Time: $time"
//        tvLocation.text = "Location: $location"
//
//        // toggle details
//        btn.setOnClickListener {
//            if (details.visibility == View.GONE) {
//                details.visibility = View.VISIBLE
//                btn.text = "Hide Details"
//            } else {
//                details.visibility = View.GONE
//                btn.text = "Show Details"
//            }
//        }
//
//        containerLayout.addView(view)
//    }
//}


package com.example.fyp.activity

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.fyp.R
import com.example.fyp.api.ApiClient
import com.example.fyp.model.StudentActivityResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*

class Restricted : AppCompatActivity() {

    private lateinit var etAridNo: EditText
    private lateinit var etFromDate: EditText
    private lateinit var etToDate: EditText
    private lateinit var btnShow: Button
    private lateinit var containerLayout: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_restricted)

        etAridNo = findViewById(R.id.etAridNo)
        etFromDate = findViewById(R.id.etFromDate)
        etToDate = findViewById(R.id.etToDate)
        btnShow = findViewById(R.id.btnShow)
        containerLayout = findViewById(R.id.containerLayout)

        etFromDate.setOnClickListener { pickDate(etFromDate) }
        etToDate.setOnClickListener { pickDate(etToDate) }

        btnShow.setOnClickListener {
            val arid = etAridNo.text.toString().trim()

            if (arid.isEmpty()) {
                Toast.makeText(this, "Enter ARID", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            fetchData(
                arid,
                etFromDate.text.toString().ifBlank { null },
                etToDate.text.toString().ifBlank { null }
            )
        }
    }

    // ================= API CALL =================
    private fun fetchData(arid: String, start: String?, end: String?) {

        containerLayout.removeAllViews()

        ApiClient.apiService.getStudentActivity(
            aridno = arid,
            startDate = start,
            endDate = end
        ).enqueue(object : Callback<StudentActivityResponse> {

            override fun onResponse(
                call: Call<StudentActivityResponse>,
                response: Response<StudentActivityResponse>
            ) {

                if (!response.isSuccessful) {
                    Toast.makeText(this@Restricted, "Server Error", Toast.LENGTH_SHORT).show()
                    return
                }

                val body = response.body()

                if (body == null || body.activities.isNullOrEmpty()) {
                    Toast.makeText(this@Restricted, "No Data Found", Toast.LENGTH_SHORT).show()
                    return
                }

                val student = body.student

                body.activities.forEach { act ->

                    addCard(
                        name = student?.name ?: "Unknown",
                        regno = student?.aridno ?: "",
                        activity = act.activity ?: "",
                        date = act.date ?: "",
                        time = act.time ?: "",
                        location = act.location ?: ""
                    )
                }
            }

            override fun onFailure(call: Call<StudentActivityResponse>, t: Throwable) {
                Log.e("Restricted", t.message.toString())
                Toast.makeText(this@Restricted, "Network Error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    // ================= CARD UI =================
    private fun addCard(
        name: String,
        regno: String,
        activity: String,
        date: String,
        time: String,
        location: String
    ) {

        val view = layoutInflater.inflate(R.layout.item_student_activity, containerLayout, false)

        val tvName = view.findViewById<TextView>(R.id.tvName)
        val tvReg = view.findViewById<TextView>(R.id.tvReg)
        val tvActivity = view.findViewById<TextView>(R.id.tvActivity)

        val btn = view.findViewById<Button>(R.id.btnShowDetails)
        val details = view.findViewById<LinearLayout>(R.id.detailsLayout)

        val tvDate = view.findViewById<TextView>(R.id.tvDate)
        val tvTime = view.findViewById<TextView>(R.id.tvTime)
        val tvLocation = view.findViewById<TextView>(R.id.tvLocation)

        tvName.text = name
        tvReg.text = regno
        tvActivity.text = activity

        tvDate.text = "Date: $date"
        tvTime.text = "Time: $time"
        tvLocation.text = "Location: $location"

        // toggle details
        btn.setOnClickListener {
            if (details.visibility == View.GONE) {
                details.visibility = View.VISIBLE
                btn.text = "Hide Details"
            } else {
                details.visibility = View.GONE
                btn.text = "Show Details"
            }
        }

        containerLayout.addView(view)
    }

    // ================= DATE PICKER =================
    private fun pickDate(editText: EditText) {

        val c = Calendar.getInstance()

        DatePickerDialog(this, { _, y, m, d ->

            val cal = Calendar.getInstance()
            cal.set(y, m, d)

            val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            editText.setText(format.format(cal.time))

        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
    }
}