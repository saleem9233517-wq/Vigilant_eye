////////////package com.example.fyp.activity
////////////
////////////import android.os.Bundle
////////////import android.util.Log
////////////import android.view.View
////////////import android.widget.Button
////////////import android.widget.EditText
////////////import android.widget.Toast
////////////import androidx.appcompat.app.AppCompatActivity
////////////import androidx.recyclerview.widget.LinearLayoutManager
////////////import androidx.recyclerview.widget.RecyclerView
////////////import com.example.fyp.R
////////////import com.example.fyp.adapter.DetectionAdapter
////////////import com.example.fyp.api.ApiClient
////////////import com.example.fyp.model.DetectionItem
////////////import com.example.fyp.model.PenaltyRequest
////////////import com.example.fyp.model.WrongDetectionRequest
////////////import retrofit2.Call
////////////import retrofit2.Callback
////////////import retrofit2.Response
////////////
////////////class AlertActivity : AppCompatActivity() {
////////////
////////////    private lateinit var recyclerDetections: RecyclerView
////////////    private lateinit var adapter: DetectionAdapter
////////////
////////////    private lateinit var etPenaltyMessage: EditText
////////////    private lateinit var btnSubmitPenalty: Button
////////////
////////////    private lateinit var btnWrongDetection: Button
////////////    private lateinit var btnAddDetection: Button
////////////
////////////    private var detectionList = ArrayList<DetectionItem>()
////////////
////////////    private var selectionMode = false
////////////    private var isWrongDetectionMode = false
////////////
////////////    override fun onCreate(savedInstanceState: Bundle?) {
////////////        super.onCreate(savedInstanceState)
////////////        setContentView(R.layout.activity_alert)
////////////
////////////        recyclerDetections = findViewById(R.id.recyclerDetections)
////////////        etPenaltyMessage = findViewById(R.id.etPenaltyMessage)
////////////        btnSubmitPenalty = findViewById(R.id.btnSubmitPenalty)
////////////
////////////        btnWrongDetection = findViewById(R.id.btnWrongDetection)
////////////        btnAddDetection = findViewById(R.id.btnAddDetection)
////////////
////////////        recyclerDetections.layoutManager = LinearLayoutManager(this)
////////////
////////////        adapter = DetectionAdapter(
////////////            detectionList,
////////////            selectionMode
////////////        ) { detectionItem, studentItem, isChecked ->
////////////
////////////            studentItem.isSelected = isChecked
////////////        }
////////////
////////////        recyclerDetections.adapter = adapter
////////////
////////////        loadDetections()
////////////
////////////        // =========================
////////////        // WRONG DETECTION
////////////        // =========================
////////////        btnWrongDetection.setOnClickListener {
////////////
////////////            isWrongDetectionMode = true
////////////
////////////            selectionMode = true
////////////            adapter.selectionMode = true
////////////            adapter.notifyDataSetChanged()
////////////
////////////            Toast.makeText(
////////////                this,
////////////                "Select Wrong Person",
////////////                Toast.LENGTH_SHORT
////////////            ).show()
////////////
////////////            etPenaltyMessage.visibility = View.GONE
////////////            btnSubmitPenalty.visibility = View.VISIBLE
////////////        }
////////////
////////////        // =========================
////////////        // ADD FINE / DETECTION
////////////        // =========================
////////////        btnAddDetection.setOnClickListener {
////////////
////////////            isWrongDetectionMode = false
////////////
////////////            selectionMode = true
////////////            adapter.selectionMode = true
////////////            adapter.notifyDataSetChanged()
////////////
////////////            etPenaltyMessage.visibility = View.VISIBLE
////////////            btnSubmitPenalty.visibility = View.VISIBLE
////////////
////////////            etPenaltyMessage.hint = "Enter penalty message"
////////////        }
////////////
////////////        // =========================
////////////        // SUBMIT
////////////        // =========================
////////////        btnSubmitPenalty.setOnClickListener {
////////////
////////////            // ==========================================
////////////            // WRONG DETECTION FLOW
////////////            // ==========================================
////////////            if (isWrongDetectionMode) {
////////////
////////////                detectionList.forEach { detection ->
////////////
////////////                    val selectedStudents =
////////////                        detection.students?.filter { it.isSelected } ?: emptyList()
////////////
////////////                    selectedStudents.forEach { student ->
////////////
////////////                        val regno = student.registrationNumber ?: return@forEach
////////////                        val detectionId = detection.detectionId ?: return@forEach
////////////
////////////                        val request = WrongDetectionRequest(
////////////                            detection_id = detectionId,
////////////                            regno = regno
////////////                        )
////////////
////////////                        ApiClient.apiService.removeWrongPerson(request)
////////////                            .enqueue(object : Callback<Void> {
////////////
////////////                                override fun onResponse(
////////////                                    call: Call<Void>,
////////////                                    response: Response<Void>
////////////                                ) {
////////////
////////////                                    if (response.isSuccessful) {
////////////
////////////                                        runOnUiThread {
////////////
////////////                                            Toast.makeText(
////////////                                                this@AlertActivity,
////////////                                                "$regno removed",
////////////                                                Toast.LENGTH_SHORT
////////////                                            ).show()
////////////                                        }
////////////
////////////                                        val index =
////////////                                            detectionList.indexOfFirst {
////////////                                                it.detectionId == detectionId
////////////                                            }
////////////
////////////                                        if (index != -1) {
////////////
////////////                                            val updatedStudents =
////////////                                                detectionList[index]
////////////                                                    .students
////////////                                                    ?.filter {
////////////                                                        it.registrationNumber != regno
////////////                                                    }
////////////
////////////                                            detectionList[index].students =
////////////                                                updatedStudents
////////////
////////////                                            // ✅ if no students remain remove full card
////////////                                            if (updatedStudents.isNullOrEmpty()) {
////////////                                                detectionList.removeAt(index)
////////////                                            }
////////////
////////////                                            runOnUiThread {
////////////                                                adapter.notifyDataSetChanged()
////////////                                            }
////////////                                        }
////////////                                    }
////////////                                }
////////////
////////////                                override fun onFailure(
////////////                                    call: Call<Void>,
////////////                                    t: Throwable
////////////                                ) {
////////////                                    Log.e("WRONG_DETECTION", t.message.toString())
////////////                                }
////////////                            })
////////////                    }
////////////                }
////////////
////////////                resetSelection()
////////////                return@setOnClickListener
////////////            }
////////////
////////////            // ==========================================
////////////            // NORMAL PENALTY FLOW
////////////            // ==========================================
////////////
////////////            val message = etPenaltyMessage.text.toString().trim()
////////////
////////////            if (message.isEmpty()) {
////////////                Toast.makeText(this, "Enter message", Toast.LENGTH_SHORT).show()
////////////                return@setOnClickListener
////////////            }
////////////
////////////            detectionList.forEach { item ->
////////////
////////////                val selectedStudents =
////////////                    item.students?.filter { it.isSelected } ?: emptyList()
////////////
////////////                selectedStudents.forEach { student ->
////////////
////////////                    val regno = student.registrationNumber ?: return@forEach
////////////                    val detectionId = item.detectionId ?: return@forEach
////////////
////////////                    val request = PenaltyRequest(
////////////                        detection_id = detectionId,
////////////                        penalty_message = message,
////////////                        regno = regno
////////////                    )
////////////
////////////                    ApiClient.apiService.addPenalty(request)
////////////                        .enqueue(object : Callback<Void> {
////////////
////////////                            override fun onResponse(
////////////                                call: Call<Void>,
////////////                                response: Response<Void>
////////////                            ) {
////////////
////////////                                if (response.isSuccessful) {
////////////
////////////                                    val index =
////////////                                        detectionList.indexOfFirst {
////////////                                            it.detectionId == detectionId
////////////                                        }
////////////
////////////                                    if (index != -1) {
////////////
////////////                                        val updatedStudents =
////////////                                            detectionList[index]
////////////                                                .students
////////////                                                ?.filter {
////////////                                                    it.registrationNumber != regno
////////////                                                }
////////////
////////////                                        detectionList[index].students =
////////////                                            updatedStudents
////////////
////////////                                        if (updatedStudents.isNullOrEmpty()) {
////////////                                            detectionList.removeAt(index)
////////////                                        }
////////////
////////////                                        runOnUiThread {
////////////                                            adapter.notifyDataSetChanged()
////////////                                        }
////////////                                    }
////////////                                }
////////////                            }
////////////
////////////                            override fun onFailure(
////////////                                call: Call<Void>,
////////////                                t: Throwable
////////////                            ) {
////////////                                Log.e("API_ERROR", t.message.toString())
////////////                            }
////////////                        })
////////////                }
////////////            }
////////////
////////////            resetSelection()
////////////        }
////////////    }
////////////
////////////    // ==========================================
////////////    // RESET
////////////    // ==========================================
////////////    private fun resetSelection() {
////////////
////////////        etPenaltyMessage.text.clear()
////////////
////////////        etPenaltyMessage.visibility = View.GONE
////////////        btnSubmitPenalty.visibility = View.GONE
////////////
////////////        detectionList.forEach { detection ->
////////////            detection.students?.forEach {
////////////                it.isSelected = false
////////////            }
////////////        }
////////////
////////////        selectionMode = false
////////////        adapter.selectionMode = false
////////////
////////////        adapter.notifyDataSetChanged()
////////////    }
////////////
////////////    // ==========================================
////////////    // LOAD
////////////    // ==========================================
////////////    private fun loadDetections() {
////////////
////////////        ApiClient.apiService.getDetectionsWithoutPenalty()
////////////            .enqueue(object : Callback<List<DetectionItem>> {
////////////
////////////                override fun onResponse(
////////////                    call: Call<List<DetectionItem>>,
////////////                    response: Response<List<DetectionItem>>
////////////                ) {
////////////
////////////                    if (response.isSuccessful) {
////////////
////////////                        detectionList.clear()
////////////
////////////                        detectionList.addAll(
////////////                            response.body() ?: emptyList()
////////////                        )
////////////
////////////                        adapter.notifyDataSetChanged()
////////////                    }
////////////                }
////////////
////////////                override fun onFailure(
////////////                    call: Call<List<DetectionItem>>,
////////////                    t: Throwable
////////////                ) {
////////////                    Log.e("ALERT_API", t.message.toString())
////////////                }
////////////            })
////////////    }
////////////}
//////////
////////////
////////////package com.example.fyp.activity
////////////
////////////import android.os.Bundle
////////////import android.util.Log
////////////import android.view.View
////////////import android.widget.*
////////////import androidx.appcompat.app.AppCompatActivity
////////////import androidx.recyclerview.widget.LinearLayoutManager
////////////import androidx.recyclerview.widget.RecyclerView
////////////import com.example.fyp.R
////////////import com.example.fyp.adapter.DetectionAdapter
////////////import com.example.fyp.api.ApiClient
////////////import com.example.fyp.model.*
////////////import retrofit2.Call
////////////import retrofit2.Callback
////////////import retrofit2.Response
////////////
////////////class AlertActivity : AppCompatActivity() {
////////////
////////////    private lateinit var recyclerDetections: RecyclerView
////////////    private lateinit var adapter: DetectionAdapter
////////////
////////////    private lateinit var etPenaltyMessage: EditText
////////////    private lateinit var btnSubmitPenalty: Button
////////////    private lateinit var btnWrongDetection: Button
////////////    private lateinit var btnAddDetection: Button
////////////    private lateinit var btnSelect: Button
////////////    private lateinit var btnAddFine: Button   // ✅ NEW BUTTON
////////////
////////////    private var detectionList = ArrayList<DetectionItem>()
////////////
////////////    private var selectionMode = false
////////////    private var isWrongDetectionMode = false
////////////
////////////    override fun onCreate(savedInstanceState: Bundle?) {
////////////        super.onCreate(savedInstanceState)
////////////        setContentView(R.layout.activity_alert)
////////////
////////////        recyclerDetections = findViewById(R.id.recyclerDetections)
////////////        etPenaltyMessage = findViewById(R.id.etPenaltyMessage)
////////////        btnSubmitPenalty = findViewById(R.id.btnSubmitPenalty)
////////////        btnWrongDetection = findViewById(R.id.btnWrongDetection)
////////////        btnAddDetection = findViewById(R.id.btnAddDetection)
////////////        btnSelect = findViewById(R.id.btnSelect)
////////////        btnAddFine = findViewById(R.id.btnAddFine) // ✅ INIT
////////////
////////////        recyclerDetections.layoutManager = LinearLayoutManager(this)
////////////
////////////        adapter = DetectionAdapter(detectionList, selectionMode) { _, student, isChecked ->
////////////            student.isSelected = isChecked
////////////        }
////////////
////////////        recyclerDetections.adapter = adapter
////////////
////////////        loadDetections()
////////////
////////////        // ================= SELECT =================
////////////        btnSelect.setOnClickListener {
////////////            selectionMode = true
////////////            adapter.selectionMode = true
////////////            adapter.notifyDataSetChanged()
////////////        }
////////////
////////////        // ================= ADD FINE (NEW FIXED FLOW) =================
////////////        btnAddFine.setOnClickListener {
////////////
////////////            if (!hasAnySelection()) {
////////////                Toast.makeText(this, "Select Student First", Toast.LENGTH_SHORT).show()
////////////                return@setOnClickListener
////////////            }
////////////
////////////            isWrongDetectionMode = false
////////////
////////////            // show input
////////////            etPenaltyMessage.visibility = View.VISIBLE
////////////            btnSubmitPenalty.visibility = View.VISIBLE
////////////
////////////            etPenaltyMessage.requestFocus()
////////////        }
////////////
////////////        // ================= WRONG DETECTION =================
////////////        btnWrongDetection.setOnClickListener {
////////////
////////////            if (!hasAnySelection()) {
////////////                Toast.makeText(this, "First Select Student", Toast.LENGTH_SHORT).show()
////////////                return@setOnClickListener
////////////            }
////////////
////////////            isWrongDetectionMode = true
////////////
////////////            etPenaltyMessage.visibility = View.GONE
////////////            btnSubmitPenalty.visibility = View.VISIBLE
////////////        }
////////////
////////////        // ================= SUBMIT =================
////////////        btnSubmitPenalty.setOnClickListener {
////////////
////////////            val message = etPenaltyMessage.text.toString().trim()
////////////
////////////            // ================= ADD FINE =================
////////////            if (!isWrongDetectionMode) {
////////////
////////////                if (message.isEmpty()) {
////////////                    Toast.makeText(this, "Enter penalty message", Toast.LENGTH_SHORT).show()
////////////                    return@setOnClickListener
////////////                }
////////////
////////////                detectionList.forEach { d ->
////////////                    d.students?.filter { it.isSelected }?.forEach { s ->
////////////
////////////                        val req = PenaltyRequest(
////////////                            detection_id = d.detectionId ?: return@forEach,
////////////                            regno = s.registrationNumber ?: return@forEach,
////////////                            penalty_message = message
////////////                        )
////////////
////////////                        ApiClient.apiService.addPenalty(req)
////////////                            .enqueue(object : Callback<Void> {
////////////
////////////                                override fun onResponse(call: Call<Void>, response: Response<Void>) {
////////////
////////////                                    if (response.isSuccessful) {
////////////
////////////                                        d.students = d.students?.filter {
////////////                                            it.registrationNumber != s.registrationNumber
////////////                                        }
////////////
////////////                                        if (d.students.isNullOrEmpty()) {
////////////                                            detectionList.remove(d)
////////////                                        }
////////////
////////////                                        adapter.notifyDataSetChanged()
////////////                                    }
////////////                                }
////////////
////////////                                override fun onFailure(call: Call<Void>, t: Throwable) {
////////////                                    Log.e("PENALTY", t.message.toString())
////////////                                }
////////////                            })
////////////                    }
////////////                }
////////////
////////////                resetSelection()
////////////                return@setOnClickListener
////////////            }
////////////
////////////            // ================= WRONG FLOW =================
////////////            detectionList.forEach { d ->
////////////                d.students?.filter { it.isSelected }?.forEach { s ->
////////////
////////////                    val req = WrongDetectionRequest(
////////////                        detection_id = d.detectionId ?: return@forEach,
////////////                        regno = s.registrationNumber ?: return@forEach
////////////                    )
////////////
////////////                    ApiClient.apiService.removeWrongPerson(req)
////////////                        .enqueue(object : Callback<Void> {
////////////
////////////                            override fun onResponse(call: Call<Void>, response: Response<Void>) {
////////////
////////////                                if (response.isSuccessful) {
////////////
////////////                                    d.students = d.students?.filter {
////////////                                        it.registrationNumber != s.registrationNumber
////////////                                    }
////////////
////////////                                    if (d.students.isNullOrEmpty()) {
////////////                                        detectionList.remove(d)
////////////                                    }
////////////
////////////                                    adapter.notifyDataSetChanged()
////////////                                }
////////////                            }
////////////
////////////                            override fun onFailure(call: Call<Void>, t: Throwable) {
////////////                                Log.e("WRONG", t.message.toString())
////////////                            }
////////////                        })
////////////                }
////////////            }
////////////
////////////            resetSelection()
////////////        }
////////////    }
////////////
////////////    // ================= HELPERS =================
////////////    private fun hasAnySelection(): Boolean {
////////////        return detectionList.any { d ->
////////////            d.students?.any { it.isSelected } == true
////////////        }
////////////    }
////////////
////////////    private fun resetSelection() {
////////////
////////////        detectionList.forEach { d ->
////////////            d.students?.forEach { it.isSelected = false }
////////////        }
////////////
////////////        selectionMode = false
////////////        adapter.selectionMode = false
////////////        adapter.notifyDataSetChanged()
////////////
////////////        etPenaltyMessage.text.clear()
////////////        etPenaltyMessage.visibility = View.GONE
////////////        btnSubmitPenalty.visibility = View.GONE
////////////    }
////////////
////////////    // ================= LOAD =================
////////////    private fun loadDetections() {
////////////
////////////        ApiClient.apiService.getDetectionsWithoutPenalty()
////////////            .enqueue(object : Callback<List<DetectionItem>> {
////////////
////////////                override fun onResponse(
////////////                    call: Call<List<DetectionItem>>,
////////////                    response: Response<List<DetectionItem>>
////////////                ) {
////////////                    if (response.isSuccessful) {
////////////                        detectionList.clear()
////////////                        detectionList.addAll(response.body() ?: emptyList())
////////////                        adapter.notifyDataSetChanged()
////////////                    }
////////////                }
////////////
////////////                override fun onFailure(call: Call<List<DetectionItem>>, t: Throwable) {
////////////                    Log.e("ALERT_API", t.message.toString())
////////////                }
////////////            })
////////////    }
////////////}
//////////
//////////
//////////package com.example.fyp.activity
//////////
//////////import android.content.Intent
//////////import android.os.Bundle
//////////import android.util.Log
//////////import android.view.View
//////////import android.widget.*
//////////import androidx.appcompat.app.AppCompatActivity
//////////import androidx.recyclerview.widget.LinearLayoutManager
//////////import androidx.recyclerview.widget.RecyclerView
//////////import com.example.fyp.R
//////////import com.example.fyp.adapter.DetectionAdapter
//////////import com.example.fyp.api.ApiClient
//////////import com.example.fyp.model.*
//////////import retrofit2.Call
//////////import retrofit2.Callback
//////////import retrofit2.Response
//////////
//////////class AlertActivity : AppCompatActivity() {
//////////
//////////    private lateinit var recyclerDetections: RecyclerView
//////////    private lateinit var adapter: DetectionAdapter
//////////
//////////    private lateinit var etPenaltyMessage: EditText
//////////    private lateinit var btnSubmitPenalty: Button
//////////    private lateinit var btnWrongDetection: Button
//////////    private lateinit var btnAddDetection: Button
//////////    private lateinit var btnSelect: Button
//////////    private lateinit var btnAddFine: Button
//////////    private lateinit var btnRestricted: Button   // ✅ NEW
//////////
//////////    private var detectionList = ArrayList<DetectionItem>()
//////////
//////////    private var selectionMode = false
//////////    private var isWrongDetectionMode = false
//////////
//////////    override fun onCreate(savedInstanceState: Bundle?) {
//////////        super.onCreate(savedInstanceState)
//////////        setContentView(R.layout.activity_alert)
//////////
//////////        recyclerDetections = findViewById(R.id.recyclerDetections)
//////////        etPenaltyMessage = findViewById(R.id.etPenaltyMessage)
//////////        btnSubmitPenalty = findViewById(R.id.btnSubmitPenalty)
//////////        btnWrongDetection = findViewById(R.id.btnWrongDetection)
//////////        btnAddDetection = findViewById(R.id.btnAddDetection)
//////////        btnSelect = findViewById(R.id.btnSelect)
//////////        btnAddFine = findViewById(R.id.btnAddFine)
//////////        btnRestricted = findViewById(R.id.btnRestricted) // ✅ INIT
//////////
//////////        recyclerDetections.layoutManager = LinearLayoutManager(this)
//////////
//////////        adapter = DetectionAdapter(detectionList, selectionMode) { _, student, isChecked ->
//////////            student.isSelected = isChecked
//////////        }
//////////
//////////        recyclerDetections.adapter = adapter
//////////
//////////        loadDetections()
//////////
//////////        // ================= SELECT =================
//////////        btnSelect.setOnClickListener {
//////////            selectionMode = true
//////////            adapter.selectionMode = true
//////////            adapter.notifyDataSetChanged()
//////////        }
//////////
//////////        // ================= ADD FINE =================
//////////        btnAddFine.setOnClickListener {
//////////
//////////            if (!hasAnySelection()) {
//////////                Toast.makeText(this, "Select Student First", Toast.LENGTH_SHORT).show()
//////////                return@setOnClickListener
//////////            }
//////////
//////////            isWrongDetectionMode = false
//////////
//////////            etPenaltyMessage.visibility = View.VISIBLE
//////////            btnSubmitPenalty.visibility = View.VISIBLE
//////////            etPenaltyMessage.requestFocus()
//////////        }
//////////
//////////        // ================= WRONG DETECTION =================
//////////        btnWrongDetection.setOnClickListener {
//////////
//////////            if (!hasAnySelection()) {
//////////                Toast.makeText(this, "First Select Student", Toast.LENGTH_SHORT).show()
//////////                return@setOnClickListener
//////////            }
//////////
//////////            isWrongDetectionMode = true
//////////
//////////            etPenaltyMessage.visibility = View.GONE
//////////            btnSubmitPenalty.visibility = View.VISIBLE
//////////        }
//////////
//////////        // ================= RESTRICTED BUTTON (NEW) =================
//////////        btnRestricted.setOnClickListener {
//////////            startActivity(Intent(this, Restricted ::class.java))
//////////        }
//////////
//////////        // ================= SUBMIT =================
//////////        btnSubmitPenalty.setOnClickListener {
//////////
//////////            val message = etPenaltyMessage.text.toString().trim()
//////////
//////////            if (!isWrongDetectionMode) {
//////////
//////////                if (message.isEmpty()) {
//////////                    Toast.makeText(this, "Enter penalty message", Toast.LENGTH_SHORT).show()
//////////                    return@setOnClickListener
//////////                }
//////////
//////////                detectionList.forEach { d ->
//////////                    d.students?.filter { it.isSelected }?.forEach { s ->
//////////
//////////                        val req = PenaltyRequest(
//////////                            detection_id = d.detectionId ?: return@forEach,
//////////                            regno = s.registrationNumber ?: return@forEach,
//////////                            penalty_message = message
//////////                        )
//////////
//////////                        ApiClient.apiService.addPenalty(req)
//////////                            .enqueue(object : Callback<Void> {
//////////                                override fun onResponse(call: Call<Void>, response: Response<Void>) {
//////////
//////////                                    if (response.isSuccessful) {
//////////
//////////                                        d.students = d.students?.filter {
//////////                                            it.registrationNumber != s.registrationNumber
//////////                                        }
//////////
//////////                                        if (d.students.isNullOrEmpty()) {
//////////                                            detectionList.remove(d)
//////////                                        }
//////////
//////////                                        adapter.notifyDataSetChanged()
//////////                                    }
//////////                                }
//////////
//////////                                override fun onFailure(call: Call<Void>, t: Throwable) {
//////////                                    Log.e("PENALTY", t.message.toString())
//////////                                }
//////////                            })
//////////                    }
//////////                }
//////////
//////////                resetSelection()
//////////                return@setOnClickListener
//////////            }
//////////
//////////            // WRONG FLOW
//////////            detectionList.forEach { d ->
//////////                d.students?.filter { it.isSelected }?.forEach { s ->
//////////
//////////                    val req = WrongDetectionRequest(
//////////                        detection_id = d.detectionId ?: return@forEach,
//////////                        regno = s.registrationNumber ?: return@forEach
//////////                    )
//////////
//////////                    ApiClient.apiService.removeWrongPerson(req)
//////////                        .enqueue(object : Callback<Void> {
//////////                            override fun onResponse(call: Call<Void>, response: Response<Void>) {
//////////
//////////                                if (response.isSuccessful) {
//////////
//////////                                    d.students = d.students?.filter {
//////////                                        it.registrationNumber != s.registrationNumber
//////////                                    }
//////////
//////////                                    if (d.students.isNullOrEmpty()) {
//////////                                        detectionList.remove(d)
//////////                                    }
//////////
//////////                                    adapter.notifyDataSetChanged()
//////////                                }
//////////                            }
//////////
//////////                            override fun onFailure(call: Call<Void>, t: Throwable) {
//////////                                Log.e("WRONG", t.message.toString())
//////////                            }
//////////                        })
//////////                }
//////////            }
//////////
//////////            resetSelection()
//////////        }
//////////    }
//////////
//////////    private fun hasAnySelection(): Boolean {
//////////        return detectionList.any { d ->
//////////            d.students?.any { it.isSelected } == true
//////////        }
//////////    }
//////////
//////////    private fun resetSelection() {
//////////
//////////        detectionList.forEach { d ->
//////////            d.students?.forEach { it.isSelected = false }
//////////        }
//////////
//////////        selectionMode = false
//////////        adapter.selectionMode = false
//////////        adapter.notifyDataSetChanged()
//////////
//////////        etPenaltyMessage.text.clear()
//////////        etPenaltyMessage.visibility = View.GONE
//////////        btnSubmitPenalty.visibility = View.GONE
//////////    }
//////////
//////////    private fun loadDetections() {
//////////
//////////        ApiClient.apiService.getDetectionsWithoutPenalty()
//////////            .enqueue(object : Callback<List<DetectionItem>> {
//////////
//////////                override fun onResponse(
//////////                    call: Call<List<DetectionItem>>,
//////////                    response: Response<List<DetectionItem>>
//////////                ) {
//////////                    if (response.isSuccessful) {
//////////                        detectionList.clear()
//////////                        detectionList.addAll(response.body() ?: emptyList())
//////////                        adapter.notifyDataSetChanged()
//////////                    }
//////////                }
//////////
//////////                override fun onFailure(call: Call<List<DetectionItem>>, t: Throwable) {
//////////                    Log.e("ALERT_API", t.message.toString())
//////////                }
//////////            })
//////////    }
//////////}
////////
//////////
//////////package com.example.fyp.activity
//////////
//////////import android.net.Uri
//////////import android.os.Bundle
//////////import android.util.Log
//////////import android.view.View
//////////import android.widget.*
//////////import androidx.appcompat.app.AlertDialog
//////////import androidx.appcompat.app.AppCompatActivity
//////////import androidx.recyclerview.widget.LinearLayoutManager
//////////import androidx.recyclerview.widget.RecyclerView
//////////import com.example.fyp.R
//////////import com.example.fyp.adapter.DetectionAdapter
//////////import com.example.fyp.api.ApiClient
//////////import com.example.fyp.model.*
//////////import retrofit2.Call
//////////import retrofit2.Callback
//////////import retrofit2.Response
//////////
//////////class AlertActivity : AppCompatActivity() {
//////////
//////////    private lateinit var recyclerDetections: RecyclerView
//////////    private lateinit var adapter: DetectionAdapter
//////////
//////////    private lateinit var etPenaltyMessage: EditText
//////////    private lateinit var btnSubmitPenalty: Button
//////////
//////////    private lateinit var btnWrongDetection: Button
//////////    private lateinit var btnAddDetection: Button
//////////    private lateinit var btnSelect: Button
//////////
//////////    private var detectionList = ArrayList<DetectionItem>()
//////////
//////////    private var selectionMode = false
//////////    private var isWrongDetectionMode = false
//////////
//////////    override fun onCreate(savedInstanceState: Bundle?) {
//////////        super.onCreate(savedInstanceState)
//////////        setContentView(R.layout.activity_alert)
//////////
//////////        recyclerDetections = findViewById(R.id.recyclerDetections)
//////////        etPenaltyMessage = findViewById(R.id.etPenaltyMessage)
//////////        btnSubmitPenalty = findViewById(R.id.btnSubmitPenalty)
//////////
//////////        btnWrongDetection = findViewById(R.id.btnWrongDetection)
//////////        btnAddDetection = findViewById(R.id.btnAddDetection)
//////////        btnSelect = findViewById(R.id.btnSelect)
//////////
//////////        recyclerDetections.layoutManager = LinearLayoutManager(this)
//////////
//////////        adapter = DetectionAdapter(detectionList, selectionMode) { _, student, isChecked ->
//////////            student.isSelected = isChecked
//////////        }
//////////
//////////        recyclerDetections.adapter = adapter
//////////
//////////        loadDetections()
//////////
//////////        // ================= SELECT =================
//////////        btnSelect.setOnClickListener {
//////////            selectionMode = true
//////////            adapter.selectionMode = true
//////////            adapter.notifyDataSetChanged()
//////////        }
//////////
//////////        // ================= WRONG =================
//////////        btnWrongDetection.setOnClickListener {
//////////
//////////            isWrongDetectionMode = true
//////////
//////////            if (!hasAnySelection()) {
//////////                Toast.makeText(this, "First Select Student", Toast.LENGTH_SHORT).show()
//////////                return@setOnClickListener
//////////            }
//////////
//////////            btnSubmitPenalty.visibility = View.VISIBLE
//////////            etPenaltyMessage.visibility = View.GONE
//////////        }
//////////
//////////        // ================= ADD / UPDATE =================
//////////        btnAddDetection.setOnClickListener {
//////////
//////////            var selectedStudent: Student? = null
//////////            var selectedDetection: DetectionItem? = null
//////////
//////////            detectionList.forEach { d ->
//////////                d.students?.forEach { s ->
//////////                    if (s.isSelected) {
//////////                        selectedStudent = s
//////////                        selectedDetection = d
//////////                    }
//////////                }
//////////            }
//////////
//////////            if (selectedStudent == null) {
//////////                Toast.makeText(this, "Select Student", Toast.LENGTH_SHORT).show()
//////////                return@setOnClickListener
//////////            }
//////////
//////////            val dialog = layoutInflater.inflate(R.layout.dialog_add_detection, null)
//////////
//////////            val name = dialog.findViewById<EditText>(R.id.etStudentName)
//////////            val reg = dialog.findViewById<EditText>(R.id.etAridNo)
//////////            val sec = dialog.findViewById<EditText>(R.id.etSection)
//////////
//////////            name.setText(selectedStudent!!.studentName)
//////////            reg.setText(selectedStudent!!.registrationNumber)
//////////            sec.setText(selectedStudent!!.section)
//////////
//////////            AlertDialog.Builder(this)
//////////                .setTitle("Update Student")
//////////                .setView(dialog)
//////////                .setPositiveButton("Save") { _, _ ->
//////////
//////////                    val req = AddDetectionRequest(
//////////                        detection_id = selectedDetection!!.detectionId ?: 0,
//////////                        old_regno = selectedStudent!!.registrationNumber ?: "",
//////////                        student_name = name.text.toString(),
//////////                        regno = reg.text.toString(),
//////////                        section = sec.text.toString()
//////////                    )
//////////
//////////                    ApiClient.apiService.addDetectionPerson(req)
//////////                        .enqueue(object : Callback<Void> {
//////////
//////////                            override fun onResponse(call: Call<Void>, response: Response<Void>) {
//////////
//////////                                if (response.isSuccessful) {
//////////
//////////                                    // 🔥 ONLY UPDATE LOCAL DATA (NO RELOAD)
//////////                                    selectedStudent!!.studentName = name.text.toString()
//////////                                    selectedStudent!!.registrationNumber = reg.text.toString()
//////////                                    selectedStudent!!.section = sec.text.toString()
//////////
//////////                                    adapter.notifyDataSetChanged()
//////////
//////////                                    Toast.makeText(
//////////                                        this@AlertActivity,
//////////                                        "Updated Successfully",
//////////                                        Toast.LENGTH_SHORT
//////////                                    ).show()
//////////                                }
//////////                            }
//////////
//////////                            override fun onFailure(call: Call<Void>, t: Throwable) {
//////////                                Log.e("UPDATE", t.message.toString())
//////////                            }
//////////                        })
//////////                }
//////////                .setNegativeButton("Cancel", null)
//////////                .show()
//////////        }
//////////
//////////        // ================= SUBMIT =================
//////////        btnSubmitPenalty.setOnClickListener {
//////////
//////////            if (isWrongDetectionMode) {
//////////
//////////                detectionList.forEach { d ->
//////////                    d.students?.filter { it.isSelected }?.forEach { s ->
//////////
//////////                        val req = WrongDetectionRequest(
//////////                            detection_id = d.detectionId ?: return@forEach,
//////////                            regno = s.registrationNumber ?: return@forEach
//////////                        )
//////////
//////////                        ApiClient.apiService.removeWrongPerson(req)
//////////                            .enqueue(object : Callback<Void> {
//////////                                override fun onResponse(call: Call<Void>, response: Response<Void>) {
//////////
//////////                                    if (response.isSuccessful) {
//////////
//////////                                        // 🔥 REMOVE ONLY FROM LIST
//////////                                        d.students = d.students?.filter {
//////////                                            it.registrationNumber != s.registrationNumber
//////////                                        }
//////////
//////////                                        if (d.students.isNullOrEmpty()) {
//////////                                            detectionList.remove(d)
//////////                                        }
//////////
//////////                                        adapter.notifyDataSetChanged()
//////////                                    }
//////////                                }
//////////
//////////                                override fun onFailure(call: Call<Void>, t: Throwable) {
//////////                                    Log.e("WRONG", t.message.toString())
//////////                                }
//////////                            })
//////////                    }
//////////                }
//////////
//////////                resetSelection()
//////////                return@setOnClickListener
//////////            }
//////////        }
//////////    }
//////////
//////////    // ================= HELPERS =================
//////////    private fun hasAnySelection(): Boolean {
//////////        return detectionList.any { d ->
//////////            d.students?.any { it.isSelected } == true
//////////        }
//////////    }
//////////
//////////    private fun resetSelection() {
//////////        detectionList.forEach { d ->
//////////            d.students?.forEach { it.isSelected = false }
//////////        }
//////////
//////////        selectionMode = false
//////////        adapter.selectionMode = false
//////////        adapter.notifyDataSetChanged()
//////////    }
//////////
//////////    // ================= LOAD =================
//////////    private fun loadDetections() {
//////////
//////////        ApiClient.apiService.getDetectionsWithoutPenalty()
//////////            .enqueue(object : Callback<List<DetectionItem>> {
//////////
//////////                override fun onResponse(
//////////                    call: Call<List<DetectionItem>>,
//////////                    response: Response<List<DetectionItem>>
//////////                ) {
//////////                    if (response.isSuccessful) {
//////////                        detectionList.clear()
//////////                        detectionList.addAll(response.body() ?: emptyList())
//////////                        adapter.notifyDataSetChanged()
//////////                    }
//////////                }
//////////
////////////                override fun onFailure(call: Call<List<DetectionItem>>, t: Throwable) {
////////////                    Log.e("ALERT_API", t.message.toString())
////////////                }
////////////            })
////////////    }
////////////}
////////////
////
////package com.example.fyp.activity
////
////import android.annotation.SuppressLint
////import android.content.Intent
////import android.os.Bundle
////import android.util.Log
////import android.view.View
////import android.widget.*
////import androidx.appcompat.app.AlertDialog
////import androidx.appcompat.app.AppCompatActivity
////import androidx.recyclerview.widget.LinearLayoutManager
////import androidx.recyclerview.widget.RecyclerView
////import com.example.fyp.R
////import com.example.fyp.adapter.DetectionAdapter
////import com.example.fyp.api.ApiClient
////import com.example.fyp.model.*
////import retrofit2.Call
////import retrofit2.Callback
////import retrofit2.Response
////
////class AlertActivity : AppCompatActivity() {
////
////    private lateinit var recyclerDetections: RecyclerView
////    private lateinit var adapter: DetectionAdapter
////
////    private lateinit var etPenaltyMessage: EditText
////    private lateinit var btnSubmitPenalty: Button
////
////    private lateinit var btnWrongDetection: Button
////    private lateinit var btnAddDetection: Button
////    private lateinit var btnSelect: Button
////    private lateinit var btnAddFine: Button
////
////    // ✅ NEW BUTTON
////    private lateinit var btnRestricted: Button
////
////    private var detectionList = ArrayList<DetectionItem>()
////
////    private var selectionMode = false
////    private var isWrongDetectionMode = false
////
////    @SuppressLint("MissingInflatedId")
////    override fun onCreate(savedInstanceState: Bundle?) {
////        super.onCreate(savedInstanceState)
////        setContentView(R.layout.activity_alert)
////
////        recyclerDetections = findViewById(R.id.recyclerDetections)
////
////        etPenaltyMessage = findViewById(R.id.etPenaltyMessage)
////        btnSubmitPenalty = findViewById(R.id.btnSubmitPenalty)
////
////        btnWrongDetection = findViewById(R.id.btnWrongDetection)
////        btnAddDetection = findViewById(R.id.btnAddDetection)
////        btnSelect = findViewById(R.id.btnSelect)
////        btnAddFine = findViewById(R.id.btnAddFine)
////
////        // ✅ INIT NEW BUTTON
////        btnRestricted = findViewById(R.id.btnRestricted)
////
////        recyclerDetections.layoutManager = LinearLayoutManager(this)
////
////        adapter = DetectionAdapter(detectionList, selectionMode) { _, student, isChecked ->
////            student.isSelected = isChecked
////        }
////
////        recyclerDetections.adapter = adapter
////
////        loadDetections()
////
////        // ================= SELECT =================
////        btnSelect.setOnClickListener {
////            selectionMode = true
////            adapter.selectionMode = true
////            adapter.notifyDataSetChanged()
////        }
////
////        // ================= ADD FINE =================
////        btnAddFine.setOnClickListener {
////
////            if (!hasAnySelection()) {
////                Toast.makeText(this, "Select Student First", Toast.LENGTH_SHORT).show()
////                return@setOnClickListener
////            }
////
////            isWrongDetectionMode = false
////
////            etPenaltyMessage.visibility = View.VISIBLE
////            btnSubmitPenalty.visibility = View.VISIBLE
////
////            etPenaltyMessage.requestFocus()
////        }
////
////        // ================= WRONG DETECTION =================
////        btnWrongDetection.setOnClickListener {
////
////            isWrongDetectionMode = true
////
////            if (!hasAnySelection()) {
////                Toast.makeText(this, "First Select Student", Toast.LENGTH_SHORT).show()
////                return@setOnClickListener
////            }
////
////            btnSubmitPenalty.visibility = View.VISIBLE
////            etPenaltyMessage.visibility = View.GONE
////        }
////
////        // ================= UPDATE STUDENT =================
////        btnAddDetection.setOnClickListener {
////            var selectedStudent: Student? = null
////            var selectedDetection: DetectionItem? = null
////
////            detectionList.forEach { d ->
////                d.students?.forEach { s ->
////                    if (s.isSelected) {
////                        selectedStudent = s
////                        selectedDetection = d
////                    }
////                }
////            }
////
////            if (selectedStudent == null) {
////                Toast.makeText(this, "Select Student", Toast.LENGTH_SHORT).show()
////                return@setOnClickListener
////            }
////
////            val dialog = layoutInflater.inflate(R.layout.dialog_add_detection, null)
////
////            val etName = dialog.findViewById<EditText>(R.id.etStudentName)
////            val etReg = dialog.findViewById<EditText>(R.id.etAridNo)
////            val etSection = dialog.findViewById<EditText>(R.id.etSection)
////            val etSemester = dialog.findViewById<EditText>(R.id.etSemester)
////            val etLocation = dialog.findViewById<EditText>(R.id.etLocation)
////            val etAccuracy = dialog.findViewById<EditText>(R.id.etAccuracy)
////
////            etName.setText(selectedStudent!!.studentName)
////            etReg.setText(selectedStudent!!.registrationNumber)
////            etSection.setText(selectedStudent!!.section)
////            etSemester.setText(selectedStudent!!.semester)
////            etLocation.setText(selectedStudent!!.location)
////            etAccuracy.setText(selectedStudent!!.accuracy)
////
////            AlertDialog.Builder(this)
////                .setTitle("Update Student")
////                .setView(dialog)
////                .setPositiveButton("Update") { _, _ ->
////
////                    val req = AddDetectionRequest(
////                        detection_id = selectedDetection!!.detectionId ?: 0,
////                        old_regno = selectedStudent!!.registrationNumber ?: "",
////                        student_name = etName.text.toString(),
////                        regno = etReg.text.toString(),
////                        section = etSection.text.toString(),
////                        semester = etSemester.text.toString(),
////                        location = etLocation.text.toString(),
////                        accuracy = etAccuracy.text.toString()
////                    )
////
////                    ApiClient.apiService.addDetectionPerson(req)
////                        .enqueue(object : Callback<Void> {
////                            override fun onResponse(call: Call<Void>, response: Response<Void>) {
////
////                                if (response.isSuccessful) {
////
////                                    selectedStudent!!.studentName = etName.text.toString()
////                                    selectedStudent!!.registrationNumber = etReg.text.toString()
////                                    selectedStudent!!.section = etSection.text.toString()
////                                    selectedStudent!!.semester = etSemester.text.toString()
////                                    selectedStudent!!.location = etLocation.text.toString()
////                                    selectedStudent!!.accuracy = etAccuracy.text.toString()
////
////                                    adapter.notifyDataSetChanged()
////
////                                    Toast.makeText(
////                                        this@AlertActivity,
////                                        "Student Updated Successfully",
////                                        Toast.LENGTH_SHORT
////                                    ).show()
////                                }
////                            }
////
////                            override fun onFailure(call: Call<Void>, t: Throwable) {
////                                Log.e("UPDATE", t.message.toString())
////                            }
////                        })
////                }
////                .setNegativeButton("Cancel", null)
////                .show()
////        }
////
////
////
////
////        // ================= SUBMIT =================
////        btnSubmitPenalty.setOnClickListener {
////
////            if (!isWrongDetectionMode) {
////
////                val message = etPenaltyMessage.text.toString().trim()
////
////                if (message.isEmpty()) {
////                    Toast.makeText(this, "Enter penalty message", Toast.LENGTH_SHORT).show()
////                    return@setOnClickListener
////                }
////
////                detectionList.forEach { d ->
////                    d.students?.filter { it.isSelected }?.forEach { s ->
////
////                        val req = PenaltyRequest(
////                            detection_id = d.detectionId ?: return@forEach,
////                            regno = s.registrationNumber ?: return@forEach,
////                            penalty_message = message
////                        )
////
////                        ApiClient.apiService.addPenalty(req)
////                            .enqueue(object : Callback<Void> {
////                                override fun onResponse(call: Call<Void>, response: Response<Void>) {
////                                    if (response.isSuccessful) {
////
////                                        d.students = d.students?.filter {
////                                            it.registrationNumber != s.registrationNumber
////                                        }
////
////                                        if (d.students.isNullOrEmpty()) {
////                                            detectionList.remove(d)
////                                        }
////
////                                        adapter.notifyDataSetChanged()
////
////                                        Toast.makeText(this@AlertActivity, "Penalty Added", Toast.LENGTH_SHORT).show()
////                                    }
////                                }
////
////                                override fun onFailure(call: Call<Void>, t: Throwable) {
////                                    Log.e("PENALTY", t.message.toString())
////                                }
////                            })
////                    }
////                }
////
////                resetSelection()
////                return@setOnClickListener
////            }
////
////            detectionList.forEach { d ->
////                d.students?.filter { it.isSelected }?.forEach { s ->
////
////                    val req = WrongDetectionRequest(
////                        detection_id = d.detectionId ?: return@forEach,
////                        regno = s.registrationNumber ?: return@forEach
////                    )
////
////                    ApiClient.apiService.removeWrongPerson(req)
////                        .enqueue(object : Callback<Void> {
////                            override fun onResponse(call: Call<Void>, response: Response<Void>) {
////                                if (response.isSuccessful) {
////                                    d.students = d.students?.filter {
////                                        it.registrationNumber != s.registrationNumber
////                                    }
////
////                                    if (d.students.isNullOrEmpty()) {
////                                        detectionList.remove(d)
////                                    }
////
////                                    adapter.notifyDataSetChanged()
////                                }
////                            }
////
////                            override fun onFailure(call: Call<Void>, t: Throwable) {
////                                Log.e("WRONG", t.message.toString())
////                            }
////                        })
////                }
////            }
////
////            resetSelection()
////        }
////
////        // ================= 🔥 NEW: RESTRICTED BUTTON =================
////        btnRestricted.setOnClickListener {
////            val intent = Intent(this, Restricted::class.java)
////            startActivity(intent)
////        }
////    }
////
////    // ================= HELPERS =================
////    private fun hasAnySelection(): Boolean {
////        return detectionList.any { d ->
////            d.students?.any { it.isSelected } == true
////        }
////    }
////
////    private fun resetSelection() {
////        detectionList.forEach { d ->
////            d.students?.forEach { it.isSelected = false }
////        }
////
////        selectionMode = false
////        adapter.selectionMode = false
////        adapter.notifyDataSetChanged()
////
////        etPenaltyMessage.text.clear()
////        etPenaltyMessage.visibility = View.GONE
////        btnSubmitPenalty.visibility = View.GONE
////    }
////
////
////    // ================= LOAD =================
////    private fun loadDetections() {
////
////        ApiClient.apiService.getDetectionsWithoutPenalty()
////            .enqueue(object : Callback<List<DetectionItem>> {
////
////                override fun onResponse(
////                    call: Call<List<DetectionItem>>,
////                    response: Response<List<DetectionItem>>
////                ) {
////
////                    if (response.isSuccessful) {
////                        detectionList.clear()
////                        detectionList.addAll(response.body() ?: emptyList())
////                        adapter.notifyDataSetChanged()
////                    }
////                }
////
////                override fun onFailure(call: Call<List<DetectionItem>>, t: Throwable) {
////                    Log.e("ALERT_API", t.message.toString())
////                }
////            })
////    }
////}
//////
//////
//////
//////package com.example.fyp.activity
//////
//////import android.annotation.SuppressLint
//////import android.content.Intent
//////import android.os.Bundle
//////import android.util.Log
//////import android.view.View
//////import android.widget.*
//////import androidx.appcompat.app.AlertDialog
//////import androidx.appcompat.app.AppCompatActivity
//////import androidx.recyclerview.widget.LinearLayoutManager
//////import androidx.recyclerview.widget.RecyclerView
//////import com.example.fyp.R
//////import com.example.fyp.adapter.DetectionAdapter
//////import com.example.fyp.api.ApiClient
//////import com.example.fyp.model.*
//////import retrofit2.Call
//////import retrofit2.Callback
//////import retrofit2.Response
//////
//////class AlertActivity : AppCompatActivity() {
//////
//////    private lateinit var recyclerDetections: RecyclerView
//////    private lateinit var adapter: DetectionAdapter
//////
//////    private lateinit var etPenaltyMessage: EditText
//////    private lateinit var btnSubmitPenalty: Button
//////
//////    private lateinit var btnWrongDetection: Button
//////    private lateinit var btnAddDetection: Button
//////    private lateinit var btnSelect: Button
//////    private lateinit var btnAddFine: Button
//////
//////    // ✅ NEW BUTTON
//////    private lateinit var btnRestricted: Button
//////
//////    private var detectionList = ArrayList<DetectionItem>()
//////
//////    private var selectionMode = false
//////    private var isWrongDetectionMode = false
//////
//////    @SuppressLint("MissingInflatedId")
//////    override fun onCreate(savedInstanceState: Bundle?) {
//////        super.onCreate(savedInstanceState)
//////        setContentView(R.layout.activity_alert)
//////
//////        recyclerDetections = findViewById(R.id.recyclerDetections)
//////
//////        etPenaltyMessage = findViewById(R.id.etPenaltyMessage)
//////        btnSubmitPenalty = findViewById(R.id.btnSubmitPenalty)
//////
//////        btnWrongDetection = findViewById(R.id.btnWrongDetection)
//////        btnAddDetection = findViewById(R.id.btnAddDetection)
//////        btnSelect = findViewById(R.id.btnSelect)
//////        btnAddFine = findViewById(R.id.btnAddFine)
//////
//////        // ✅ INIT NEW BUTTON
//////        btnRestricted = findViewById(R.id.btnRestricted)
//////
//////        recyclerDetections.layoutManager = LinearLayoutManager(this)
//////
//////        adapter = DetectionAdapter(detectionList, selectionMode) { _, student, isChecked ->
//////            student.isSelected = isChecked
//////        }
//////
//////        recyclerDetections.adapter = adapter
//////
//////        loadDetections()
//////
//////        // ================= SELECT =================
//////        btnSelect.setOnClickListener {
//////            selectionMode = true
//////            adapter.selectionMode = true
//////            adapter.notifyDataSetChanged()
//////        }
//////
//////        // ================= ADD FINE =================
//////        btnAddFine.setOnClickListener {
//////
//////            if (!hasAnySelection()) {
//////                Toast.makeText(this, "Select Student First", Toast.LENGTH_SHORT).show()
//////                return@setOnClickListener
//////            }
//////
//////            isWrongDetectionMode = false
//////
//////            etPenaltyMessage.visibility = View.VISIBLE
//////            btnSubmitPenalty.visibility = View.VISIBLE
//////
//////            etPenaltyMessage.requestFocus()
//////        }
//////
//////        // ================= WRONG DETECTION =================
//////        btnWrongDetection.setOnClickListener {
//////
//////            isWrongDetectionMode = true
//////
//////            if (!hasAnySelection()) {
//////                Toast.makeText(this, "First Select Student", Toast.LENGTH_SHORT).show()
//////                return@setOnClickListener
//////            }
//////
//////            btnSubmitPenalty.visibility = View.VISIBLE
//////            etPenaltyMessage.visibility = View.GONE
//////        }
//////
//////        // ================= UPDATE STUDENT =================
//////        btnAddDetection.setOnClickListener {
//////            var selectedStudent: Student? = null
//////            var selectedDetection: DetectionItem? = null
//////
//////            detectionList.forEach { d ->
//////                d.students?.forEach { s ->
//////                    if (s.isSelected) {
//////                        selectedStudent = s
//////                        selectedDetection = d
//////                    }
//////                }
//////            }
//////
//////            if (selectedStudent == null) {
//////                Toast.makeText(this, "Select Student", Toast.LENGTH_SHORT).show()
//////                return@setOnClickListener
//////            }
//////
//////            val dialog = layoutInflater.inflate(R.layout.dialog_add_detection, null)
//////
//////            val etName = dialog.findViewById<EditText>(R.id.etStudentName)
//////            val etReg = dialog.findViewById<EditText>(R.id.etAridNo)
//////            val etSection = dialog.findViewById<EditText>(R.id.etSection)
//////            val etSemester = dialog.findViewById<EditText>(R.id.etSemester)
//////            val etLocation = dialog.findViewById<EditText>(R.id.etLocation)
//////            val etAccuracy = dialog.findViewById<EditText>(R.id.etAccuracy)
//////
//////            etName.setText(selectedStudent!!.studentName)
//////            etReg.setText(selectedStudent!!.registrationNumber)
//////            etSection.setText(selectedStudent!!.section)
//////            etSemester.setText(selectedStudent!!.semester)
//////            etLocation.setText(selectedStudent!!.location)
//////            etAccuracy.setText(selectedStudent!!.accuracy)
//////
//////            AlertDialog.Builder(this)
//////                .setTitle("Update Student")
//////                .setView(dialog)
//////                .setPositiveButton("Update") { _, _ ->
//////
//////                    val req = AddDetectionRequest(
//////                        detection_id = selectedDetection!!.detectionId ?: 0,
//////                        old_regno = selectedStudent!!.registrationNumber ?: "",
//////                        student_name = etName.text.toString(),
//////                        regno = etReg.text.toString(),
//////                        section = etSection.text.toString(),
////////                        semester = etSemester.text.toString(),
////////                        location = etLocation.text.toString(),
////////                        accuracy = etAccuracy.text.toString()
//////                    )
//////
//////                    ApiClient.apiService.addDetectionPerson(req)
//////                        .enqueue(object : Callback<Void> {
//////                            override fun onResponse(call: Call<Void>, response: Response<Void>) {
//////
//////                                if (response.isSuccessful) {
//////
//////                                    selectedStudent!!.studentName = etName.text.toString()
//////                                    selectedStudent!!.registrationNumber = etReg.text.toString()
//////                                    selectedStudent!!.section = etSection.text.toString()
//////                                    selectedStudent!!.semester = etSemester.text.toString()
//////                                    selectedStudent!!.location = etLocation.text.toString()
//////                                    selectedStudent!!.accuracy = etAccuracy.text.toString()
//////
//////                                    adapter.notifyDataSetChanged()
//////
//////                                    Toast.makeText(
//////                                        this@AlertActivity,
//////                                        "Student Updated Successfully",
//////                                        Toast.LENGTH_SHORT
//////                                    ).show()
//////                                }
//////                            }
//////
//////                            override fun onFailure(call: Call<Void>, t: Throwable) {
//////                                Log.e("UPDATE", t.message.toString())
//////                            }
//////                        })
//////                }
//////                .setNegativeButton("Cancel", null)
//////                .show()
//////        }
//////
//////
//////
//////
//////        // ================= SUBMIT =================
//////        btnSubmitPenalty.setOnClickListener {
//////
//////            if (!isWrongDetectionMode) {
//////
//////                val message = etPenaltyMessage.text.toString().trim()
//////
//////                if (message.isEmpty()) {
//////                    Toast.makeText(this, "Enter penalty message", Toast.LENGTH_SHORT).show()
//////                    return@setOnClickListener
//////                }
//////
//////                detectionList.forEach { d ->
//////                    d.students?.filter { it.isSelected }?.forEach { s ->
//////
//////                        val req = PenaltyRequest(
//////                            detection_id = d.detectionId ?: return@forEach,
//////                            regno = s.registrationNumber ?: return@forEach,
//////                            penalty_message = message
//////                        )
//////
//////                        ApiClient.apiService.addPenalty(req)
//////                            .enqueue(object : Callback<Void> {
//////                                override fun onResponse(call: Call<Void>, response: Response<Void>) {
//////                                    if (response.isSuccessful) {
//////
//////                                        d.students = d.students?.filter {
//////                                            it.registrationNumber != s.registrationNumber
//////                                        }
//////
//////                                        if (d.students.isNullOrEmpty()) {
//////                                            detectionList.remove(d)
//////                                        }
//////
//////                                        adapter.notifyDataSetChanged()
//////
//////                                        Toast.makeText(this@AlertActivity, "Penalty Added", Toast.LENGTH_SHORT).show()
//////                                    }
//////                                }
//////
//////                                override fun onFailure(call: Call<Void>, t: Throwable) {
//////                                    Log.e("PENALTY", t.message.toString())
//////                                }
//////                            })
//////                    }
//////                }
//////
//////                resetSelection()
//////                return@setOnClickListener
//////            }
//////
//////            detectionList.forEach { d ->
//////                d.students?.filter { it.isSelected }?.forEach { s ->
//////
//////                    val req = WrongDetectionRequest(
//////                        detection_id = d.detectionId ?: return@forEach,
//////                        regno = s.registrationNumber ?: return@forEach
//////                    )
//////
//////                    ApiClient.apiService.removeWrongPerson(req)
//////                        .enqueue(object : Callback<Void> {
//////                            override fun onResponse(call: Call<Void>, response: Response<Void>) {
//////                                if (response.isSuccessful) {
//////                                    d.students = d.students?.filter {
//////                                        it.registrationNumber != s.registrationNumber
//////                                    }
//////
//////                                    if (d.students.isNullOrEmpty()) {
//////                                        detectionList.remove(d)
//////                                    }
//////
//////                                    adapter.notifyDataSetChanged()
//////                                }
//////                            }
//////
//////                            override fun onFailure(call: Call<Void>, t: Throwable) {
//////                                Log.e("WRONG", t.message.toString())
//////                            }
//////                        })
//////                }
//////            }
//////
//////            resetSelection()
//////        }
//////
//////        // ================= 🔥 NEW: RESTRICTED BUTTON =================
//////        btnRestricted.setOnClickListener {
//////
//////            // safest extraction (selected student se ya fallback)
//////            var aridno: String? = null
//////
//////            detectionList.forEach { d ->
//////                d.students?.forEach { s ->
//////                    if (s.isSelected) {
//////                        aridno = s.registrationNumber
//////                    }
//////                }
//////            }
//////
//////            if (aridno.isNullOrEmpty()) {
//////                Toast.makeText(this, "Select a student first", Toast.LENGTH_SHORT).show()
//////                return@setOnClickListener
//////            }
//////
//////            val intent = Intent(this, Restricted::class.java)
//////            intent.putExtra("aridno", aridno)
//////            startActivity(intent)
//////        }
//////    }
//////
//////    // ================= HELPERS =================
//////    private fun hasAnySelection(): Boolean {
//////        return detectionList.any { d ->
//////            d.students?.any { it.isSelected } == true
//////        }
//////    }
//////
//////    private fun resetSelection() {
//////        detectionList.forEach { d ->
//////            d.students?.forEach { it.isSelected = false }
//////        }
//////
//////        selectionMode = false
//////        adapter.selectionMode = false
//////        adapter.notifyDataSetChanged()
//////
//////        etPenaltyMessage.text.clear()
//////        etPenaltyMessage.visibility = View.GONE
//////        btnSubmitPenalty.visibility = View.GONE
//////    }
//////
//////
//////    // ================= LOAD =================
//////    private fun loadDetections() {
//////
//////        ApiClient.apiService.getDetectionsWithoutPenalty()
//////            .enqueue(object : Callback<List<DetectionItem>> {
//////
//////                override fun onResponse(
//////                    call: Call<List<DetectionItem>>,
//////                    response: Response<List<DetectionItem>>
//////                ) {
//////
//////                    if (response.isSuccessful) {
//////                        detectionList.clear()
//////                        detectionList.addAll(response.body() ?: emptyList())
//////                        adapter.notifyDataSetChanged()
//////                    }
//////                }
//////
//////                override fun onFailure(call: Call<List<DetectionItem>>, t: Throwable) {
//////                    Log.e("ALERT_API", t.message.toString())
//////                }
//////            })
//////    }
//////}
//
//package com.example.fyp.activity
//
//import android.annotation.SuppressLint
//import android.content.Intent
//import android.os.Bundle
//import android.util.Log
//import android.view.View
//import android.widget.*
//import androidx.appcompat.app.AlertDialog
//import androidx.appcompat.app.AppCompatActivity
//import androidx.recyclerview.widget.LinearLayoutManager
//import androidx.recyclerview.widget.RecyclerView
//import com.example.fyp.R
//import com.example.fyp.adapter.DetectionAdapter
//import com.example.fyp.api.ApiClient
//import com.example.fyp.model.*
//import retrofit2.Call
//import retrofit2.Callback
//import retrofit2.Response
//
//class AlertActivity : AppCompatActivity() {
//
//    private lateinit var recyclerDetections: RecyclerView
//    private lateinit var adapter: DetectionAdapter
//
//    private lateinit var etPenaltyMessage: EditText
//    private lateinit var btnSubmitPenalty: Button
//
//    private lateinit var btnWrongDetection: Button
//    private lateinit var btnAddDetection: Button
//    private lateinit var btnSelect: Button
//    private lateinit var btnAddFine: Button
//    private lateinit var btnRestricted: Button
//
//    private var detectionList = ArrayList<DetectionItem>()
//
//    private var selectionMode = false
//    private var isWrongDetectionMode = false
//
//    @SuppressLint("MissingInflatedId")
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_alert)
//
//        recyclerDetections = findViewById(R.id.recyclerDetections)
//        etPenaltyMessage = findViewById(R.id.etPenaltyMessage)
//        btnSubmitPenalty = findViewById(R.id.btnSubmitPenalty)
//
//        btnWrongDetection = findViewById(R.id.btnWrongDetection)
//        btnAddDetection = findViewById(R.id.btnAddDetection)
//        btnSelect = findViewById(R.id.btnSelect)
//        btnAddFine = findViewById(R.id.btnAddFine)
//        btnRestricted = findViewById(R.id.btnRestricted)
//
//        recyclerDetections.layoutManager = LinearLayoutManager(this)
//
//        adapter = DetectionAdapter(detectionList, selectionMode) { _, student, isChecked ->
//            student.isSelected = isChecked
//        }
//
//        recyclerDetections.adapter = adapter
//
//        loadDetections()
//
//        // ================= SELECT =================
//        btnSelect.setOnClickListener {
//            selectionMode = true
//            adapter.selectionMode = true
//            adapter.notifyDataSetChanged()
//        }
//
//        // ================= ADD FINE =================
//        btnAddFine.setOnClickListener {
//            if (!hasAnySelection()) {
//                Toast.makeText(this, "Select Student First", Toast.LENGTH_SHORT).show()
//                return@setOnClickListener
//            }
//
//            isWrongDetectionMode = false
//
//            etPenaltyMessage.visibility = View.VISIBLE
//            btnSubmitPenalty.visibility = View.VISIBLE
//
//            etPenaltyMessage.requestFocus()
//        }
//
//        // ================= WRONG DETECTION =================
//        btnWrongDetection.setOnClickListener {
//            isWrongDetectionMode = true
//
//            if (!hasAnySelection()) {
//                Toast.makeText(this, "First Select Student", Toast.LENGTH_SHORT).show()
//                return@setOnClickListener
//            }
//
//            btnSubmitPenalty.visibility = View.VISIBLE
//            etPenaltyMessage.visibility = View.GONE
//        }
//
//        // ================= ADD / UPDATE DETECTION =================
//        btnAddDetection.setOnClickListener {
//
//            var selectedStudent: Student? = null
//            var selectedDetection: DetectionItem? = null
//
//            detectionList.forEach { d ->
//                d.students?.forEach { s ->
//                    if (s.isSelected) {
//                        selectedStudent = s
//                        selectedDetection = d
//                    }
//                }
//            }
//
//            if (selectedStudent == null || selectedDetection == null) {
//                Toast.makeText(this, "Select Student", Toast.LENGTH_SHORT).show()
//                return@setOnClickListener
//            }
//
//            val dialog = layoutInflater.inflate(R.layout.dialog_add_detection, null)
//
//            val etName = dialog.findViewById<EditText>(R.id.etStudentName)
//            val etReg = dialog.findViewById<EditText>(R.id.etAridNo)
//            val etSection = dialog.findViewById<EditText>(R.id.etSection)
//            val etSemester = dialog.findViewById<EditText>(R.id.etSemester)
//            val etLocation = dialog.findViewById<EditText>(R.id.etLocation)
//            val etAccuracy = dialog.findViewById<EditText>(R.id.etAccuracy)
//
//            etName.setText(selectedStudent!!.studentName)
//            etReg.setText(selectedStudent!!.registrationNumber)
//            etSection.setText(selectedStudent!!.section)
//            etSemester.setText(selectedStudent!!.semester)
//            etLocation.setText(selectedStudent!!.location)
//            etAccuracy.setText(selectedStudent!!.accuracy)
//
//            AlertDialog.Builder(this)
//                .setTitle("Update Student")
//                .setView(dialog)
//                .setPositiveButton("Update") { _, _ ->
//
//                    val req = AddDetectionRequest(
//                        detection_id = selectedDetection!!.detectionId ?: 0,
//                        old_regno = selectedStudent!!.registrationNumber ?: "",
//                        student_name = etName.text.toString(),
//                        regno = etReg.text.toString(),
//                        section = etSection.text.toString(),
//                        semester = etSemester.text.toString(),
//                        location = etLocation.text.toString(),
//                        accuracy = etAccuracy.text.toString()
//                    )
//
//                    // 🔥 FIXED API CALL (UPDATE)
//                    ApiClient.apiService.updateDetectionPerson(req)
//                        .enqueue(object : Callback<Void> {
//
//                            override fun onResponse(call: Call<Void>, response: Response<Void>) {
//
//                                if (response.isSuccessful) {
//
//                                    selectedStudent!!.studentName = etName.text.toString()
//                                    selectedStudent!!.registrationNumber = etReg.text.toString()
//                                    selectedStudent!!.section = etSection.text.toString()
//                                    selectedStudent!!.semester = etSemester.text.toString()
//                                    selectedStudent!!.location = etLocation.text.toString()
//                                    selectedStudent!!.accuracy = etAccuracy.text.toString()
//
//                                    adapter.notifyDataSetChanged()
//
//                                    Toast.makeText(
//                                        this@AlertActivity,
//                                        "Student Updated Successfully",
//                                        Toast.LENGTH_SHORT
//                                    ).show()
//                                }
//                            }
//
//                            override fun onFailure(call: Call<Void>, t: Throwable) {
//                                Log.e("UPDATE_ERROR", t.message.toString())
//                            }
//                        })
//                }
//                .setNegativeButton("Cancel", null)
//                .show()
//        }
//
//        // ================= SUBMIT PENALTY / WRONG =================
//        btnSubmitPenalty.setOnClickListener {
//
//            if (!isWrongDetectionMode) {
//
//                val message = etPenaltyMessage.text.toString().trim()
//
//                if (message.isEmpty()) {
//                    Toast.makeText(this, "Enter penalty message", Toast.LENGTH_SHORT).show()
//                    return@setOnClickListener
//                }
//
//                detectionList.forEach { d ->
//                    d.students?.filter { it.isSelected }?.forEach { s ->
//
//                        val req = PenaltyRequest(
//                            detection_id = d.detectionId ?: return@forEach,
//                            regno = s.registrationNumber ?: return@forEach,
//                            penalty_message = message
//                        )
//
//                        ApiClient.apiService.addPenalty(req)
//                            .enqueue(object : Callback<Void> {
//                                override fun onResponse(call: Call<Void>, response: Response<Void>) {
//                                    if (response.isSuccessful) {
//
//                                        d.students = d.students?.filter {
//                                            it.registrationNumber != s.registrationNumber
//                                        }
//
//                                        if (d.students.isNullOrEmpty()) {
//                                            detectionList.remove(d)
//                                        }
//
//                                        adapter.notifyDataSetChanged()
//
//                                        Toast.makeText(
//                                            this@AlertActivity,
//                                            "Penalty Added",
//                                            Toast.LENGTH_SHORT
//                                        ).show()
//                                    }
//                                }
//
//                                override fun onFailure(call: Call<Void>, t: Throwable) {
//                                    Log.e("PENALTY_ERROR", t.message.toString())
//                                }
//                            })
//                    }
//                }
//
//                resetSelection()
//                return@setOnClickListener
//            }
//
//            // ================= WRONG DETECTION =================
//            detectionList.forEach { d ->
//                d.students?.filter { it.isSelected }?.forEach { s ->
//
//                    val req = WrongDetectionRequest(
//                        detection_id = d.detectionId ?: return@forEach,
//                        regno = s.registrationNumber ?: return@forEach
//                    )
//
//                    ApiClient.apiService.removeWrongPerson(req)
//                        .enqueue(object : Callback<Void> {
//                            override fun onResponse(call: Call<Void>, response: Response<Void>) {
//                                if (response.isSuccessful) {
//
//                                    d.students = d.students?.filter {
//                                        it.registrationNumber != s.registrationNumber
//                                    }
//
//                                    if (d.students.isNullOrEmpty()) {
//                                        detectionList.remove(d)
//                                    }
//
//                                    adapter.notifyDataSetChanged()
//                                }
//                            }
//
//                            override fun onFailure(call: Call<Void>, t: Throwable) {
//                                Log.e("WRONG_ERROR", t.message.toString())
//                            }
//                        })
//                }
//            }
//
//            resetSelection()
//        }
//
//        // ================= RESTRICTED SCREEN =================
//        btnRestricted.setOnClickListener {
//            startActivity(Intent(this, Restricted::class.java))
//        }
//    }
//
//    // ================= HELPERS =================
//    private fun hasAnySelection(): Boolean {
//        return detectionList.any { d ->
//            d.students?.any { it.isSelected } == true
//        }
//    }
//
//    private fun resetSelection() {
//        detectionList.forEach { d ->
//            d.students?.forEach { it.isSelected = false }
//        }
//
//        selectionMode = false
//        adapter.selectionMode = false
//        adapter.notifyDataSetChanged()
//
//        etPenaltyMessage.text.clear()
//        etPenaltyMessage.visibility = View.GONE
//        btnSubmitPenalty.visibility = View.GONE
//    }
//
//    // ================= LOAD =================
//    private fun loadDetections() {
//
//        ApiClient.apiService.getDetectionsWithoutPenalty()
//            .enqueue(object : Callback<List<DetectionItem>> {
//
//                override fun onResponse(
//                    call: Call<List<DetectionItem>>,
//                    response: Response<List<DetectionItem>>
//                ) {
//                    if (response.isSuccessful) {
//                        detectionList.clear()
//                        detectionList.addAll(response.body() ?: emptyList())
//                        adapter.notifyDataSetChanged()
//                    }
//                }
//
//                override fun onFailure(call: Call<List<DetectionItem>>, t: Throwable) {
//                    Log.e("LOAD_ERROR", t.message.toString())
//                }
//            })
//    }
//}
//
//useri
//
//package com.example.fyp.activity
//
//import android.content.Intent
//import android.os.Bundle
//import android.util.Log
//import android.view.View
//import android.widget.Button
//import android.widget.EditText
//import android.widget.Toast
//import androidx.appcompat.app.AlertDialog
//import androidx.appcompat.app.AppCompatActivity
//import androidx.recyclerview.widget.LinearLayoutManager
//import androidx.recyclerview.widget.RecyclerView
//import com.example.fyp.R
//import com.example.fyp.adapter.DetectionAdapter
//import com.example.fyp.api.ApiClient
//import com.example.fyp.model.AddDetectionRequest
//import com.example.fyp.model.DetectionItem
//import com.example.fyp.model.Student
//import com.example.fyp.model.WrongDetectionRequest
//import retrofit2.Call
//import retrofit2.Callback
//import retrofit2.Response
//
//class AlertActivity : AppCompatActivity() {
//
//    private lateinit var recyclerDetections: RecyclerView
//    private lateinit var adapter: DetectionAdapter
//
//    private lateinit var etPenaltyMessage: EditText
//    private lateinit var btnSubmitPenalty: Button
//
//    private lateinit var btnWrongDetection: Button
//    private lateinit var btnAddDetection: Button
//    private lateinit var btnSelect: Button
//    private lateinit var btnRestricted: Button
//
//    private var detectionList = ArrayList<DetectionItem>()
//
//    private var selectionMode = false
//    private var isWrongDetectionMode = false
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_alert)
//
//        recyclerDetections = findViewById(R.id.recyclerDetections)
//        etPenaltyMessage = findViewById(R.id.etPenaltyMessage)
//        btnSubmitPenalty = findViewById(R.id.btnSubmitPenalty)
//
//        btnWrongDetection = findViewById(R.id.btnWrongDetection)
//        btnAddDetection = findViewById(R.id.btnAddDetection)
//        btnSelect = findViewById(R.id.btnSelect)
//        btnRestricted = findViewById(R.id.btnRestricted)
//
//        recyclerDetections.layoutManager = LinearLayoutManager(this)
//
//        adapter = DetectionAdapter(detectionList, selectionMode) { _, student, isChecked ->
//            student.isSelected = isChecked
//        }
//
//        recyclerDetections.adapter = adapter
//
//        loadDetections()
//
//        // ================= SELECT =================
//        btnSelect.setOnClickListener {
//            selectionMode = true
//            adapter.selectionMode = true
//            adapter.notifyDataSetChanged()
//        }
//
//        // ================= RESTRICTED =================
//        // Direct open. No report/video/case selection required.
//        btnRestricted.setOnClickListener {
//            startActivity(Intent(this@AlertActivity, Restricted::class.java))
//        }
//
//        // ================= WRONG =================
//        btnWrongDetection.setOnClickListener {
//            isWrongDetectionMode = true
//
//            if (!hasAnySelection()) {
//                Toast.makeText(this, "First Select Student", Toast.LENGTH_SHORT).show()
//                return@setOnClickListener
//            }
//
//            btnSubmitPenalty.visibility = View.VISIBLE
//            etPenaltyMessage.visibility = View.GONE
//        }
//
//        // ================= ADD / UPDATE =================
//        btnAddDetection.setOnClickListener {
//
//            var selectedStudent: Student? = null
//            var selectedDetection: DetectionItem? = null
//
//            detectionList.forEach { detection ->
//                detection.students?.forEach { student ->
//                    if (student.isSelected) {
//                        selectedStudent = student
//                        selectedDetection = detection
//                    }
//                }
//            }
//
//            if (selectedStudent == null || selectedDetection == null) {
//                Toast.makeText(this, "Select Student", Toast.LENGTH_SHORT).show()
//                return@setOnClickListener
//            }
//
//            val dialogView = layoutInflater.inflate(R.layout.dialog_add_detection, null)
//
//            val etName = dialogView.findViewById<EditText>(R.id.etStudentName)
//            val etReg = dialogView.findViewById<EditText>(R.id.etAridNo)
//            val etSection = dialogView.findViewById<EditText>(R.id.etSection)
//            val etSemester = dialogView.findViewById<EditText>(R.id.etSemester)
//            val etLocation = dialogView.findViewById<EditText>(R.id.etLocation)
//            val etAccuracy = dialogView.findViewById<EditText>(R.id.etAccuracy)
//
//            etName.setText(selectedStudent?.studentName ?: "")
//            etReg.setText(selectedStudent?.registrationNumber ?: "")
//            etSection.setText(selectedStudent?.section ?: "")
//            etSemester.setText("")
//            etLocation.setText(selectedDetection?.location ?: "")
//            etAccuracy.setText((selectedDetection?.accuracy ?: "").toString())
//
//            AlertDialog.Builder(this)
//                .setTitle("Update Student")
//                .setView(dialogView)
//                .setPositiveButton("Save") { _, _ ->
//
//                    val studentName = etName.text.toString().trim()
//                    val regNo = etReg.text.toString().trim()
//                    val section = etSection.text.toString().trim()
//                    val semester = etSemester.text.toString().trim()
//                    val location = etLocation.text.toString().trim()
//                    val accuracy = etAccuracy.text.toString().trim()
//
//                    if (studentName.isEmpty()) {
//                        Toast.makeText(this, "Enter student name", Toast.LENGTH_SHORT).show()
//                        return@setPositiveButton
//                    }
//
//                    if (regNo.isEmpty()) {
//                        Toast.makeText(this, "Enter registration number", Toast.LENGTH_SHORT).show()
//                        return@setPositiveButton
//                    }
//
//                    if (section.isEmpty()) {
//                        Toast.makeText(this, "Enter section", Toast.LENGTH_SHORT).show()
//                        return@setPositiveButton
//                    }
//
//                    val req = AddDetectionRequest(
//                        detection_id = selectedDetection?.detectionId ?: 0,
//                        old_regno = selectedStudent?.registrationNumber ?: "",
//                        student_name = studentName,
//                        regno = regNo,
//                        section = section,
//                        semester = semester,
//                        location = location,
//                        accuracy = accuracy
//                    )
//
//                    ApiClient.apiService.addDetectionPerson(req)
//                        .enqueue(object : Callback<Void> {
//
//                            override fun onResponse(
//                                call: Call<Void>,
//                                response: Response<Void>
//                            ) {
//                                if (response.isSuccessful) {
//
//                                    selectedStudent?.studentName = studentName
//                                    selectedStudent?.registrationNumber = regNo
//                                    selectedStudent?.section = section
//
//                                    adapter.notifyDataSetChanged()
//
//                                    Toast.makeText(
//                                        this@AlertActivity,
//                                        "Updated Successfully",
//                                        Toast.LENGTH_SHORT
//                                    ).show()
//
//                                    // Reload list so location / accuracy / semester also refresh from server
//                                    loadDetections()
//                                } else {
//                                    Toast.makeText(
//                                        this@AlertActivity,
//                                        "Update failed: ${response.code()}",
//                                        Toast.LENGTH_SHORT
//                                    ).show()
//                                }
//                            }
//
//                            override fun onFailure(call: Call<Void>, t: Throwable) {
//                                Log.e("UPDATE", t.message.toString())
//
//                                Toast.makeText(
//                                    this@AlertActivity,
//                                    t.message ?: "Update error",
//                                    Toast.LENGTH_SHORT
//                                ).show()
//                            }
//                        })
//                }
//                .setNegativeButton("Cancel", null)
//                .show()
//        }
//
//        // ================= SUBMIT =================
//        btnSubmitPenalty.setOnClickListener {
//
//            if (isWrongDetectionMode) {
//
//                val selectedItems = mutableListOf<Pair<DetectionItem, Student>>()
//
//                detectionList.forEach { detection ->
//                    detection.students?.filter { it.isSelected }?.forEach { student ->
//                        selectedItems.add(Pair(detection, student))
//                    }
//                }
//
//                if (selectedItems.isEmpty()) {
//                    Toast.makeText(this, "First Select Student", Toast.LENGTH_SHORT).show()
//                    return@setOnClickListener
//                }
//
//                selectedItems.forEach { pair ->
//
//                    val detection = pair.first
//                    val student = pair.second
//
//                    val detectionId = detection.detectionId
//                    val regNo = student.registrationNumber
//
//                    if (detectionId == null || regNo.isNullOrEmpty()) {
//                        return@forEach
//                    }
//
//                    val req = WrongDetectionRequest(
//                        detection_id = detectionId,
//                        regno = regNo
//                    )
//
//                    ApiClient.apiService.removeWrongPerson(req)
//                        .enqueue(object : Callback<Void> {
//
//                            override fun onResponse(
//                                call: Call<Void>,
//                                response: Response<Void>
//                            ) {
//                                if (response.isSuccessful) {
//
//                                    detection.students = detection.students?.filter {
//                                        it.registrationNumber != regNo
//                                    }
//
//                                    if (detection.students.isNullOrEmpty()) {
//                                        detectionList.remove(detection)
//                                    }
//
//                                    adapter.notifyDataSetChanged()
//                                } else {
//                                    Toast.makeText(
//                                        this@AlertActivity,
//                                        "Failed: ${response.code()}",
//                                        Toast.LENGTH_SHORT
//                                    ).show()
//                                }
//                            }
//
//                            override fun onFailure(call: Call<Void>, t: Throwable) {
//                                Log.e("WRONG", t.message.toString())
//
//                                Toast.makeText(
//                                    this@AlertActivity,
//                                    t.message ?: "Wrong detection error",
//                                    Toast.LENGTH_SHORT
//                                ).show()
//                            }
//                        })
//                }
//
//                resetSelection()
//                return@setOnClickListener
//            }
//        }
//    }
//
//    // ================= HELPERS =================
//    private fun hasAnySelection(): Boolean {
//        return detectionList.any { detection ->
//            detection.students?.any { it.isSelected } == true
//        }
//    }
//
//    private fun resetSelection() {
//        detectionList.forEach { detection ->
//            detection.students?.forEach { student ->
//                student.isSelected = false
//            }
//        }
//
//        selectionMode = false
//        adapter.selectionMode = false
//        adapter.notifyDataSetChanged()
//    }
//
//    // ================= LOAD =================
//    private fun loadDetections() {
//
//        ApiClient.apiService.getDetectionsWithoutPenalty()
//            .enqueue(object : Callback<List<DetectionItem>> {
//
//                override fun onResponse(
//                    call: Call<List<DetectionItem>>,
//                    response: Response<List<DetectionItem>>
//                ) {
//                    if (response.isSuccessful) {
//                        detectionList.clear()
//                        detectionList.addAll(response.body() ?: emptyList())
//                        adapter.notifyDataSetChanged()
//                    } else {
//                        Toast.makeText(
//                            this@AlertActivity,
//                            "Failed to load detections: ${response.code()}",
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    }
//                }
//
//                override fun onFailure(call: Call<List<DetectionItem>>, t: Throwable) {
//                    Log.e("ALERT_API", t.message.toString())
//
//                    Toast.makeText(
//                        this@AlertActivity,
//                        t.message ?: "Alert API error",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                }
//            })
//    }
//}
package com.example.fyp.activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fyp.R
import com.example.fyp.adapter.DetectionAdapter
import com.example.fyp.api.ApiClient
import com.example.fyp.model.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AlertActivity : AppCompatActivity() {

    private lateinit var recyclerDetections: RecyclerView
    private lateinit var adapter: DetectionAdapter

    private lateinit var etPenaltyMessage: EditText
    private lateinit var btnSubmitPenalty: Button

    private lateinit var btnWrongDetection: Button
    private lateinit var btnAddDetection: Button
    private lateinit var btnSelect: Button
    private lateinit var btnAddFine: Button
    private lateinit var btnRestricted: Button

    private var detectionList = ArrayList<DetectionItem>()

    private var selectionMode = false
    private var isWrongDetectionMode = false

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_alert)

        recyclerDetections = findViewById(R.id.recyclerDetections)
        etPenaltyMessage = findViewById(R.id.etPenaltyMessage)
        btnSubmitPenalty = findViewById(R.id.btnSubmitPenalty)

        btnWrongDetection = findViewById(R.id.btnWrongDetection)
        btnAddDetection = findViewById(R.id.btnAddDetection)
        btnSelect = findViewById(R.id.btnSelect)
        btnAddFine = findViewById(R.id.btnAddFine)
        btnRestricted = findViewById(R.id.btnRestricted)

        recyclerDetections.layoutManager = LinearLayoutManager(this)

        adapter = DetectionAdapter(detectionList, selectionMode) { _, student, isChecked ->
            student.isSelected = isChecked
        }

        recyclerDetections.adapter = adapter

        loadDetections()

        // ================= SELECT =================
        btnSelect.setOnClickListener {

            selectionMode = true

            adapter.selectionMode = true

            adapter.notifyDataSetChanged()
        }

        // ================= ADD FINE =================
        btnAddFine.setOnClickListener {

            if (!hasAnySelection()) {

                Toast.makeText(
                    this,
                    "Select Student First",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            isWrongDetectionMode = false

            etPenaltyMessage.visibility = View.VISIBLE
            btnSubmitPenalty.visibility = View.VISIBLE

            etPenaltyMessage.requestFocus()
        }

        // ================= WRONG DETECTION =================
        btnWrongDetection.setOnClickListener {

            isWrongDetectionMode = true

            if (!hasAnySelection()) {

                Toast.makeText(
                    this,
                    "First Select Student",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            btnSubmitPenalty.visibility = View.VISIBLE
            etPenaltyMessage.visibility = View.GONE
        }

        // ================= ADD / UPDATE DETECTION =================
        btnAddDetection.setOnClickListener {

            var selectedStudent: Student? = null
            var selectedDetection: DetectionItem? = null

            detectionList.forEach { d ->

                d.students?.forEach { s ->

                    if (s.isSelected) {

                        selectedStudent = s
                        selectedDetection = d
                    }
                }
            }

            if (selectedStudent == null || selectedDetection == null) {

                Toast.makeText(
                    this,
                    "Select Student",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val dialog = layoutInflater.inflate(
                R.layout.dialog_add_detection,
                null
            )

            val etName = dialog.findViewById<EditText>(R.id.etStudentName)
            val etReg = dialog.findViewById<EditText>(R.id.etAridNo)
            val etSection = dialog.findViewById<EditText>(R.id.etSection)
            val etSemester = dialog.findViewById<EditText>(R.id.etSemester)
            val etLocation = dialog.findViewById<EditText>(R.id.etLocation)
            val etAccuracy = dialog.findViewById<EditText>(R.id.etAccuracy)

            etName.setText(selectedStudent!!.studentName)
            etReg.setText(selectedStudent!!.registrationNumber)
            etSection.setText(selectedStudent!!.section)
            etSemester.setText(selectedStudent!!.semester)
            etLocation.setText(selectedStudent!!.location)
            etAccuracy.setText(selectedStudent!!.accuracy)

            AlertDialog.Builder(this)
                .setTitle("Update Student")
                .setView(dialog)

                .setPositiveButton("Update") { _, _ ->

                    val req = AddDetectionRequest(

                        detection_id = selectedDetection!!.detectionId ?: 0,

                        old_regno = selectedStudent!!.registrationNumber ?: "",

                        student_name = etName.text.toString(),

                        regno = etReg.text.toString(),

                        section = etSection.text.toString(),

                        semester = etSemester.text.toString(),

                        location = etLocation.text.toString(),

                        accuracy = etAccuracy.text.toString()
                    )

                    ApiClient.apiService.updateDetectionPerson(req)

                        .enqueue(object : Callback<Void> {

                            override fun onResponse(
                                call: Call<Void>,
                                response: Response<Void>
                            ) {

                                if (response.isSuccessful) {

                                    selectedStudent!!.studentName =
                                        etName.text.toString()

                                    selectedStudent!!.registrationNumber =
                                        etReg.text.toString()

                                    selectedStudent!!.section =
                                        etSection.text.toString()

                                    selectedStudent!!.semester =
                                        etSemester.text.toString()

                                    selectedStudent!!.location =
                                        etLocation.text.toString()

                                    selectedStudent!!.accuracy =
                                        etAccuracy.text.toString()

                                    adapter.notifyDataSetChanged()

                                    Toast.makeText(
                                        this@AlertActivity,
                                        "Student Updated Successfully",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }

                            override fun onFailure(
                                call: Call<Void>,
                                t: Throwable
                            ) {

                                Log.e(
                                    "UPDATE_ERROR",
                                    t.message.toString()
                                )
                            }
                        })
                }

                .setNegativeButton("Cancel", null)
                .show()
        }

        // ================= SUBMIT PENALTY / WRONG =================
        btnSubmitPenalty.setOnClickListener {

            if (!isWrongDetectionMode) {

                val message = etPenaltyMessage.text.toString().trim()

                if (message.isEmpty()) {

                    Toast.makeText(
                        this,
                        "Enter penalty message",
                        Toast.LENGTH_SHORT
                    ).show()

                    return@setOnClickListener
                }

                detectionList.forEach { d ->

                    d.students?.filter { it.isSelected }?.forEach { s ->

                        val req = PenaltyRequest(

                            detection_id = d.detectionId ?: return@forEach,

                            regno = s.registrationNumber ?: return@forEach,

                            penalty_message = message
                        )

                        ApiClient.apiService.addPenalty(req)

                            .enqueue(object : Callback<Void> {

                                override fun onResponse(
                                    call: Call<Void>,
                                    response: Response<Void>
                                ) {

                                    if (response.isSuccessful) {

                                        d.students = d.students?.filter {

                                            it.registrationNumber != s.registrationNumber
                                        }

                                        if (d.students.isNullOrEmpty()) {

                                            detectionList.remove(d)
                                        }

                                        adapter.notifyDataSetChanged()

                                        Toast.makeText(
                                            this@AlertActivity,
                                            "Penalty Added",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }

                                override fun onFailure(
                                    call: Call<Void>,
                                    t: Throwable
                                ) {

                                    Log.e(
                                        "PENALTY_ERROR",
                                        t.message.toString()
                                    )
                                }
                            })
                    }
                }

                resetSelection()

                return@setOnClickListener
            }

            // ================= WRONG DETECTION =================
            detectionList.forEach { d ->

                d.students?.filter { it.isSelected }?.forEach { s ->

                    val req = WrongDetectionRequest(

                        detection_id = d.detectionId ?: return@forEach,

                        regno = s.registrationNumber ?: return@forEach
                    )

                    ApiClient.apiService.removeWrongPerson(req)

                        .enqueue(object : Callback<Void> {

                            override fun onResponse(
                                call: Call<Void>,
                                response: Response<Void>
                            ) {

                                if (response.isSuccessful) {

                                    d.students = d.students?.filter {

                                        it.registrationNumber != s.registrationNumber
                                    }

                                    if (d.students.isNullOrEmpty()) {

                                        detectionList.remove(d)
                                    }

                                    adapter.notifyDataSetChanged()
                                }
                            }

                            override fun onFailure(
                                call: Call<Void>,
                                t: Throwable
                            ) {

                                Log.e(
                                    "WRONG_ERROR",
                                    t.message.toString()
                                )
                            }
                        })
                }
            }

            resetSelection()
        }

        // ================= RESTRICTED SCREEN =================
        btnRestricted.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    Restricted::class.java
                )
            )
        }
    }

    // ================= HELPERS =================
    private fun hasAnySelection(): Boolean {

        return detectionList.any { d ->

            d.students?.any { it.isSelected } == true
        }
    }

    private fun resetSelection() {

        detectionList.forEach { d ->

            d.students?.forEach {

                it.isSelected = false
            }
        }

        selectionMode = false

        adapter.selectionMode = false

        adapter.notifyDataSetChanged()

        etPenaltyMessage.text.clear()

        etPenaltyMessage.visibility = View.GONE

        btnSubmitPenalty.visibility = View.GONE
    }

    // ================= LOAD =================
    private fun loadDetections() {

        val sharedPref = getSharedPreferences(
            "USER",
            MODE_PRIVATE
        )

        val userId = sharedPref.getInt(
            "user_id",
            0
        )

        Log.e("USER_ID", userId.toString())

        ApiClient.apiService
            .getDetectionsWithoutPenalty(userId.toString())

            .enqueue(object : Callback<List<DetectionItem>> {

                override fun onResponse(
                    call: Call<List<DetectionItem>>,
                    response: Response<List<DetectionItem>>
                ) {

                    Log.e(
                        "API_CODE",
                        response.code().toString()
                    )

                    Log.e(
                        "API_BODY",
                        response.body().toString()
                    )

                    if (response.isSuccessful) {

                        detectionList.clear()

                        detectionList.addAll(
                            response.body() ?: emptyList()
                        )

                        adapter.notifyDataSetChanged()
                    }
                }

                override fun onFailure(
                    call: Call<List<DetectionItem>>,
                    t: Throwable
                ) {

                    Log.e(
                        "LOAD_ERROR",
                        t.message.toString()
                    )
                }
            })
    }
}