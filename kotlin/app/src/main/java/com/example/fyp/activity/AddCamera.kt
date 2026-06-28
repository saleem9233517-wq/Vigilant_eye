package com.example.fyp.activity

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatEditText
import com.example.fyp.R
import com.example.fyp.api.ApiClient
import com.example.fyp.model.AddCameraRequest
import com.example.fyp.model.AddCameraResponse
import com.example.fyp.model.LocationResponse
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AddCameraActivity : AppCompatActivity() {

    private lateinit var etName: AppCompatEditText
    private lateinit var etIp: AppCompatEditText
    private lateinit var etDirection: AppCompatEditText

    private lateinit var spLocation: Spinner

    private lateinit var switchStatus: SwitchMaterial
    private lateinit var btnAdd: MaterialButton
    private lateinit var btnBack: ImageButton

    private var locationList = listOf<String>()
    private var selectedLocation: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_camera)

        etName = findViewById(R.id.etName)
        etIp = findViewById(R.id.etIp)
        etDirection = findViewById(R.id.etDirection)

        spLocation = findViewById(R.id.spLocation)

        switchStatus = findViewById(R.id.switchStatus)
        btnAdd = findViewById(R.id.btnAddCamera)
        btnBack = findViewById(R.id.btnBack)

        btnBack.setOnClickListener { finish() }

        // ================= LOAD LOCATIONS =================
        loadLocations()

        spLocation.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: android.view.View?,
                position: Int,
                id: Long
            ) {
                selectedLocation = locationList[position]
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        // ================= ADD CAMERA =================
        btnAdd.setOnClickListener {

            val name = etName.text?.toString()?.trim().orEmpty()
            val ip = etIp.text?.toString()?.trim().orEmpty()
            val direction = etDirection.text?.toString()?.trim().orEmpty()

            if (name.isEmpty() || ip.isEmpty() || direction.isEmpty() || selectedLocation.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val request = AddCameraRequest(
                camera_name = name,
                ipAddress = ip,
                direction = direction,
                location_name = selectedLocation,
                linked_cameras = emptyList()
            )

            addCamera(request)
        }
    }

    // ================= LOAD LOCATIONS API =================
    private fun loadLocations() {

        ApiClient.apiService.getLocations()
            .enqueue(object : Callback<LocationResponse> {

                override fun onResponse(
                    call: Call<LocationResponse>,
                    response: Response<LocationResponse>
                ) {

                    val locations = response.body()?.locations ?: emptyList()

                    locationList = locations

                    val adapter = ArrayAdapter(
                        this@AddCameraActivity,
                        android.R.layout.simple_spinner_dropdown_item,
                        locations
                    )

                    spLocation.adapter = adapter
                }

                override fun onFailure(call: Call<LocationResponse>, t: Throwable) {

                    Toast.makeText(
                        this@AddCameraActivity,
                        "Failed to load locations",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    // ================= ADD CAMERA API =================
    private fun addCamera(request: AddCameraRequest) {

        btnAdd.isEnabled = false

        ApiClient.apiService.addCamera(request)
            .enqueue(object : Callback<AddCameraResponse> {

                override fun onResponse(
                    call: Call<AddCameraResponse>,
                    response: Response<AddCameraResponse>
                ) {

                    btnAdd.isEnabled = true

                    if (response.isSuccessful) {

                        Toast.makeText(
                            this@AddCameraActivity,
                            "Camera Added Successfully",
                            Toast.LENGTH_LONG
                        ).show()

                        finish()

                    } else {

                        Toast.makeText(
                            this@AddCameraActivity,
                            "Server Error",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onFailure(call: Call<AddCameraResponse>, t: Throwable) {

                    btnAdd.isEnabled = true

                    Toast.makeText(
                        this@AddCameraActivity,
                        "Network Error: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }
}