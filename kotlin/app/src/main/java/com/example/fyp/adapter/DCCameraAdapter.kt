//////package com.example.fyp.adapter
//////
//////import android.app.AlertDialog
//////import android.content.Intent
//////import android.view.LayoutInflater
//////import android.view.ViewGroup
//////import android.widget.*
//////import androidx.recyclerview.widget.RecyclerView
//////import com.bumptech.glide.Glide
//////import com.example.fyp.R
//////import com.example.fyp.activity.LiveFeedActivity
//////import com.example.fyp.api.ApiClient
//////import com.example.fyp.databinding.ItemCameraBinding
//////import com.example.fyp.model.CameraModel
//////import com.example.fyp.model.LocationResponse
//////import retrofit2.Call
//////import retrofit2.Callback
//////import retrofit2.Response
//////import java.text.SimpleDateFormat
//////import java.util.*
//////
//////class DCCameraAdapterdapter(
//////    private var list: List<CameraModel> = listOf()
//////) : RecyclerView.Adapter<DCCameraAdapter.ViewHolder>() {
//////
//////    inner class ViewHolder(val binding: ItemCameraBinding) :
//////        RecyclerView.ViewHolder(binding.root)
//////
//////    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
//////        val binding = ItemCameraBinding.inflate(
//////            LayoutInflater.from(parent.context),
//////            parent,
//////            false
//////        )
//////        return ViewHolder(binding)
//////    }
//////
//////    override fun getItemCount(): Int = list.size
//////
//////    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
//////
//////        val item = list[position]
//////        val context = holder.itemView.context
//////
//////        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
//////        val currentTime = sdf.format(Date())
//////
//////        // ================= CAMERA DATA =================
//////        holder.binding.tvLocation.text = item.camera_name ?: "Unknown"
//////        holder.binding.tvStatus.text = item.status ?: "NORMAL"
//////        holder.binding.tvTime.text = item.time ?: currentTime
//////
//////        // 🔥 IMPORTANT FIX: IP Webcam stream must be URL
//////        val webView = holder.binding.webViewCamera
//////        val liveUrl = "${ApiClient.BASE_URL}video_feed/${item.camera_name}"
//////
//////        webView.settings.javaScriptEnabled = true
//////        webView.settings.domStorageEnabled = true
//////        webView.settings.loadWithOverviewMode = true
//////        webView.settings.useWideViewPort = true
//////
//////        webView.loadUrl(liveUrl)
//////
//////        // ================= LIVE FEED =================
//////        holder.itemView.setOnClickListener {
//////            val intent = Intent(context, LiveFeedActivity::class.java)
//////
//////            intent.putExtra("camera_name", item.camera_name ?: "Camera")
//////            intent.putExtra("camera_location", item.location ?: "Unknown")
//////            intent.putExtra("camera_image", liveUrl)
//////            intent.putExtra("camera_status", item.status ?: "UNKNOWN")
//////            intent.putExtra("camera_time", item.time ?: currentTime)
//////
//////            context.startActivity(intent)
//////        }
//////
//////        // ================= EDIT DIALOG =================
//////        holder.binding.btnEdit.setOnClickListener {
//////
//////            val dialogView = LayoutInflater.from(context)
//////                .inflate(R.layout.dialog_edit_camera, null)
//////
//////            val spLocation = dialogView.findViewById<Spinner>(R.id.spLocation)
//////            val etIp = dialogView.findViewById<EditText>(R.id.etCameraIp)
//////
//////            // 🔥 prefill IP (clean)
//////            etIp.setText(item.rtsp_url ?: "")
//////
//////            val dialog = AlertDialog.Builder(context)
//////                .setTitle("Edit Camera")
//////                .setView(dialogView)
//////                .setPositiveButton("Save", null)
//////                .setNegativeButton("Cancel", null)
//////                .create()
//////
//////            dialog.show()
//////
//////            // ================= SAVE BUTTON =================
//////            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
//////
//////                val selectedLocation =
//////                    spLocation.selectedItem?.toString() ?: ""
//////
//////                val cameraIp = etIp.text.toString().trim()
//////
//////                if (cameraIp.isEmpty()) {
//////                    etIp.error = "Enter IP"
//////                    return@setOnClickListener
//////                }
//////
//////                // 🔥 FIX: build IP Webcam URL automatically
//////                val finalStreamUrl =
//////                    if (cameraIp.startsWith("http")) {
//////                        cameraIp
//////                    } else {
//////                        "http://$cameraIp:8080/video"
//////                    }
//////
//////                val request = mapOf(
//////                    "camera_id" to item.camera_id.toString(),
//////                    "rtsp_url" to finalStreamUrl
//////                )
//////
//////                ApiClient.apiService.startStream(request)
//////                    .enqueue(object : Callback<Map<String, String>> {
//////
//////                        override fun onResponse(
//////                            call: Call<Map<String, String>>,
//////                            response: Response<Map<String, String>>
//////                        ) {
//////                            Toast.makeText(
//////                                context,
//////                                "Live Stream Started",
//////                                Toast.LENGTH_SHORT
//////                            ).show()
//////                        }
//////
//////                        override fun onFailure(call: Call<Map<String, String>>, t: Throwable) {
//////                            Toast.makeText(
//////                                context,
//////                                t.message ?: "Error",
//////                                Toast.LENGTH_SHORT
//////                            ).show()
//////                        }
//////                    })
//////
//////                Toast.makeText(
//////                    context,
//////                    "Updated: $selectedLocation | $finalStreamUrl",
//////                    Toast.LENGTH_SHORT
//////                ).show()
//////
//////                dialog.dismiss()
//////            }
//////
//////            // ================= LOAD LOCATIONS API =================
//////            ApiClient.apiService.getLocations()
//////                .enqueue(object : Callback<LocationResponse> {
//////
//////                    override fun onResponse(
//////                        call: Call<LocationResponse>,
//////                        response: Response<LocationResponse>
//////                    ) {
//////
//////                        val locations =
//////                            response.body()?.locations ?: emptyList()
//////
//////                        val adapter = ArrayAdapter(
//////                            context,
//////                            android.R.layout.simple_spinner_dropdown_item,
//////                            locations
//////                        )
//////
//////                        spLocation.adapter = adapter
//////
//////                        val index = locations.indexOf(item.location)
//////                        if (index >= 0) {
//////                            spLocation.setSelection(index)
//////                        }
//////                    }
//////
//////                    override fun onFailure(
//////                        call: Call<LocationResponse>,
//////                        t: Throwable
//////                    ) {
//////                        Toast.makeText(
//////                            context,
//////                            "Failed to load locations",
//////                            Toast.LENGTH_SHORT
//////                        ).show()
//////                    }
//////                })
//////        }
//////    }
//////
//////    fun updateData(newList: List<CameraModel>?) {
//////        list = newList ?: listOf()
//////        notifyDataSetChanged()
//////    }
//////}
////
//////
//////package com.example.fyp.adapter
//////
//////import android.annotation.SuppressLint
//////import android.app.AlertDialog
//////import android.content.Intent
//////import android.view.LayoutInflater
//////import android.view.ViewGroup
//////import android.widget.*
//////import androidx.recyclerview.widget.RecyclerView
//////import com.example.fyp.R
//////import com.example.fyp.activity.LiveFeedActivity
//////import com.example.fyp.api.ApiClient
//////import com.example.fyp.databinding.ItemCameraBinding
//////import com.example.fyp.model.CameraModel
//////import com.example.fyp.model.LocationResponse
//////import retrofit2.Call
//////import retrofit2.Callback
//////import retrofit2.Response
//////import java.text.SimpleDateFormat
//////import java.util.*
//////
//////class DCCameraAdapter(
//////    private var list: List<CameraModel> = listOf()
//////) : RecyclerView.Adapter<DCCameraAdapter.ViewHolder>() {
//////
//////    inner class ViewHolder(val binding: ItemCameraBinding) :
//////        RecyclerView.ViewHolder(binding.root)
//////
//////    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
//////        val binding = ItemCameraBinding.inflate(
//////            LayoutInflater.from(parent.context),
//////            parent,
//////            false
//////        )
//////        return ViewHolder(binding)
//////    }
//////
//////    override fun getItemCount(): Int = list.size
//////
//////    override fun onBindViewHolder(holder: ViewHolder, @SuppressLint("RecyclerView") position: Int) {
//////
//////        val item = list[position]
//////        val context = holder.itemView.context
//////
//////        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
//////        val currentTime = sdf.format(Date())
//////
//////        // ================= CAMERA DATA =================
//////        holder.binding.tvLocation.text = item.camera_name ?: "Unknown"
//////        holder.binding.tvStatus.text = item.status ?: "NORMAL"
//////        holder.binding.tvTime.text = item.time ?: currentTime
//////
//////        // ================= LIVE STREAM =================
//////        val webView = holder.binding.webViewCamera
//////        val liveUrl = buildStreamUrl(item.rtsp_url ?: item.camera_name ?: "")
//////
//////        loadStreamInWebView(webView, liveUrl)
//////
//////        // ================= LIVE FEED CLICK =================
//////        holder.itemView.setOnClickListener {
//////            val intent = Intent(context, LiveFeedActivity::class.java)
//////
//////            intent.putExtra("camera_name", item.camera_name ?: "Camera")
//////            intent.putExtra("camera_location", item.location ?: "Unknown")
//////            intent.putExtra("camera_image", liveUrl)
//////            intent.putExtra("camera_status", item.status ?: "UNKNOWN")
//////            intent.putExtra("camera_time", item.time ?: currentTime)
//////
//////            context.startActivity(intent)
//////        }
//////
//////        // ================= EDIT DIALOG =================
//////        holder.binding.btnEdit.setOnClickListener {
//////
//////            val dialogView = LayoutInflater.from(context)
//////                .inflate(R.layout.dialog_edit_camera, null)
//////
//////            val spLocation = dialogView.findViewById<Spinner>(R.id.spLocation)
//////            val etIp = dialogView.findViewById<EditText>(R.id.etCameraIp)
//////
//////            etIp.setText(item.rtsp_url ?: "")
//////
//////            val dialog = AlertDialog.Builder(context)
//////                .setTitle("Edit Camera")
//////                .setView(dialogView)
//////                .setPositiveButton("Save", null)
//////                .setNegativeButton("Cancel", null)
//////                .create()
//////
//////            dialog.show()
//////
//////            // ================= LOAD LOCATIONS =================
//////            ApiClient.apiService.getLocations()
//////                .enqueue(object : Callback<LocationResponse> {
//////
//////                    override fun onResponse(
//////                        call: Call<LocationResponse>,
//////                        response: Response<LocationResponse>
//////                    ) {
//////
//////                        val locations =
//////                            response.body()?.locations ?: emptyList()
//////
//////                        val adapter = ArrayAdapter(
//////                            context,
//////                            android.R.layout.simple_spinner_dropdown_item,
//////                            locations
//////                        )
//////
//////                        spLocation.adapter = adapter
//////
//////                        val index = locations.indexOf(item.location)
//////                        if (index >= 0) {
//////                            spLocation.setSelection(index)
//////                        }
//////                    }
//////
//////                    override fun onFailure(
//////                        call: Call<LocationResponse>,
//////                        t: Throwable
//////                    ) {
//////                        Toast.makeText(
//////                            context,
//////                            "Failed to load locations",
//////                            Toast.LENGTH_SHORT
//////                        ).show()
//////                    }
//////                })
//////
//////            // ================= SAVE BUTTON =================
//////            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
//////
//////                val selectedLocation =
//////                    spLocation.selectedItem?.toString() ?: ""
//////
//////                val cameraIp = etIp.text.toString().trim()
//////
//////                if (cameraIp.isEmpty()) {
//////                    etIp.error = "Enter IP"
//////                    return@setOnClickListener
//////                }
//////
//////                val finalStreamUrl =
//////                    if (cameraIp.startsWith("http")) cameraIp
//////                    else "http://$cameraIp:8080/video"
//////
//////                item.rtsp_url = finalStreamUrl
//////                item.location = selectedLocation
//////
//////                // Start stream API call (optional)
//////                val request = mapOf(
//////                    "camera_id" to item.camera_id.toString(),
//////                    "rtsp_url" to finalStreamUrl
//////                )
//////
//////                ApiClient.apiService.startStream(request)
//////                    .enqueue(object : Callback<Map<String, String>> {
//////                        override fun onResponse(
//////                            call: Call<Map<String, String>>,
//////                            response: Response<Map<String, String>>
//////                        ) {
//////                            Toast.makeText(
//////                                context,
//////                                "Live Stream Started",
//////                                Toast.LENGTH_SHORT
//////                            ).show()
//////                        }
//////
//////                        override fun onFailure(call: Call<Map<String, String>>, t: Throwable) {
//////                            Toast.makeText(
//////                                context,
//////                                t.message ?: "Error",
//////                                Toast.LENGTH_SHORT
//////                            ).show()
//////                        }
//////                    })
//////
//////                notifyItemChanged(position)
//////
//////                Toast.makeText(
//////                    context,
//////                    "Updated: $selectedLocation | $finalStreamUrl",
//////                    Toast.LENGTH_SHORT
//////                ).show()
//////
//////                dialog.dismiss()
//////            }
//////        }
//////    }
//////
//////    // =========================
//////    // 🔥 BUILD STREAM URL
//////    // =========================
//////    private fun buildStreamUrl(ipOrName: String): String {
//////        if (ipOrName.isEmpty()) return ""
//////        return if (ipOrName.startsWith("http")) ipOrName
//////        else "http://$ipOrName:8080/video"
//////    }
//////
//////    // =========================
//////    // 🔥 LOAD STREAM IN WEBVIEW
//////    // =========================
//////    @SuppressLint("SetJavaScriptEnabled")
//////    private fun loadStreamInWebView(webView: android.webkit.WebView, liveUrl: String) {
//////
//////        webView.settings.javaScriptEnabled = true
//////        webView.settings.domStorageEnabled = true
//////        webView.settings.loadWithOverviewMode = true
//////        webView.settings.useWideViewPort = true
//////        webView.settings.mediaPlaybackRequiresUserGesture = false
//////
//////        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
//////            webView.settings.mixedContentMode =
//////                android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
//////        }
//////
//////        webView.webViewClient = android.webkit.WebViewClient()
//////
//////        val html = """
//////            <html>
//////            <head>
//////                <meta name="viewport" content="width=device-width, initial-scale=1.0">
//////                <style>
//////                    html, body {
//////                        margin: 0;
//////                        padding: 0;
//////                        width: 100%;
//////                        height: 100%;
//////                        background: #999999;
//////                        overflow: hidden;
//////                    }
//////                    img {
//////                        width: 100%;
//////                        height: 100%;
//////                        object-fit: cover;
//////                    }
//////                </style>
//////            </head>
//////            <body>
//////                <img src="$liveUrl" />
//////            </body>
//////            </html>
//////        """.trimIndent()
//////
//////        webView.loadDataWithBaseURL(
//////            ApiClient.BASE_URL,
//////            html,
//////            "text/html",
//////            "UTF-8",
//////            null
//////        )
//////    }
//////
//////    fun updateData(newList: List<CameraModel>?) {
//////        list = newList ?: listOf()
//////        notifyDataSetChanged()
//////    }
//////}
////package com.example.fyp.adapter
////
////import android.app.AlertDialog
////import android.content.Intent
////import android.view.LayoutInflater
////import android.view.ViewGroup
////import android.widget.*
////import androidx.recyclerview.widget.RecyclerView
////import com.bumptech.glide.Glide
////import com.example.fyp.R
////import com.example.fyp.activity.LiveFeedActivity
////import com.example.fyp.api.ApiClient
////import com.example.fyp.databinding.ItemCameraBinding
////import com.example.fyp.model.CameraModel
////import com.example.fyp.model.LocationResponse
////import retrofit2.Call
////import retrofit2.Callback
////import retrofit2.Response
////import java.text.SimpleDateFormat
////import java.util.*
////
////class DCCameraAdapter(
////    private var list: List<CameraModel> = listOf()
////) : RecyclerView.Adapter<DCCameraAdapter.ViewHolder>() {
////
////    inner class ViewHolder(val binding: ItemCameraBinding) :
////        RecyclerView.ViewHolder(binding.root)
////
////    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
////        val binding = ItemCameraBinding.inflate(
////            LayoutInflater.from(parent.context),
////            parent,
////            false
////        )
////        return ViewHolder(binding)
////    }
////
////    override fun getItemCount(): Int = list.size
////
////    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
////
////        val item = list[position]
////        val context = holder.itemView.context
////
////        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
////        val currentTime = sdf.format(Date())
////
////        // ================= CAMERA DATA =================
////        holder.binding.tvLocation.text = item.camera_name ?: "Unknown"
////        holder.binding.tvStatus.text = item.status ?: "NORMAL"
////        holder.binding.tvTime.text = item.time ?: currentTime
////
////        // 🔥 IMPORTANT FIX: IP Webcam stream must be URL
////        val webView = holder.binding.webViewCamera
////        val liveUrl = "${ApiClient.BASE_URL}video_feed/${item.camera_name}"
////
////        webView.settings.javaScriptEnabled = true
////        webView.settings.domStorageEnabled = true
////        webView.settings.loadWithOverviewMode = true
////        webView.settings.useWideViewPort = true
////
////        webView.loadUrl(liveUrl)
////
////        // ================= LIVE FEED =================
////        holder.itemView.setOnClickListener {
////            val intent = Intent(context, LiveFeedActivity::class.java)
////
////            intent.putExtra("camera_name", item.camera_name ?: "Camera")
////            intent.putExtra("camera_location", item.location ?: "Unknown")
////            intent.putExtra("camera_image", liveUrl)
////            intent.putExtra("camera_status", item.status ?: "UNKNOWN")
////            intent.putExtra("camera_time", item.time ?: currentTime)
////
////            context.startActivity(intent)
////        }
////
////        // ================= EDIT DIALOG =================
////        holder.binding.btnEdit.setOnClickListener {
////
////            val dialogView = LayoutInflater.from(context)
////                .inflate(R.layout.dialog_edit_camera, null)
////
////            val spLocation = dialogView.findViewById<Spinner>(R.id.spLocation)
////            val etIp = dialogView.findViewById<EditText>(R.id.etCameraIp)
////
////            // 🔥 prefill IP (clean)
////            etIp.setText(item.rtsp_url ?: "")
////
////            val dialog = AlertDialog.Builder(context)
////                .setTitle("Edit Camera")
////                .setView(dialogView)
////                .setPositiveButton("Save", null)
////                .setNegativeButton("Cancel", null)
////                .create()
////
////            dialog.show()
////
////            // ================= SAVE BUTTON =================
////            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
////
////                val selectedLocation =
////                    spLocation.selectedItem?.toString() ?: ""
////
////                val cameraIp = etIp.text.toString().trim()
////
////                if (cameraIp.isEmpty()) {
////                    etIp.error = "Enter IP"
////                    return@setOnClickListener
////                }
////
////                // 🔥 FIX: build IP Webcam URL automatically
////                val finalStreamUrl =
////                    if (cameraIp.startsWith("http")) {
////                        cameraIp
////                    } else {
////                        "http://$cameraIp:8080/video"
////                    }
////
////                val request = mapOf(
////                    "camera_id" to item.camera_id.toString(),
////                    "rtsp_url" to finalStreamUrl
////                )
////
////                ApiClient.apiService.startStream(request)
////                    .enqueue(object : Callback<Map<String, String>> {
////
////                        override fun onResponse(
////                            call: Call<Map<String, String>>,
////                            response: Response<Map<String, String>>
////                        ) {
////                            Toast.makeText(
////                                context,
////                                "Live Stream Started",
////                                Toast.LENGTH_SHORT
////                            ).show()
////                        }
////
////                        override fun onFailure(call: Call<Map<String, String>>, t: Throwable) {
////                            Toast.makeText(
////                                context,
////                                t.message ?: "Error",
////                                Toast.LENGTH_SHORT
////                            ).show()
////                        }
////                    })
////
////                Toast.makeText(
////                    context,
////                    "Updated: $selectedLocation | $finalStreamUrl",
////                    Toast.LENGTH_SHORT
////                ).show()
////
////                dialog.dismiss()
////            }
////
////            // ================= LOAD LOCATIONS API =================
////            ApiClient.apiService.getLocations()
////                .enqueue(object : Callback<LocationResponse> {
////
////                    override fun onResponse(
////                        call: Call<LocationResponse>,
////                        response: Response<LocationResponse>
////                    ) {
////
////                        val locations =
////                            response.body()?.locations ?: emptyList()
////
////                        val adapter = ArrayAdapter(
////                            context,
////                            android.R.layout.simple_spinner_dropdown_item,
////                            locations
////                        )
////
////                        spLocation.adapter = adapter
////
////                        val index = locations.indexOf(item.location)
////                        if (index >= 0) {
////                            spLocation.setSelection(index)
////                        }
////                    }
////
////                    override fun onFailure(
////                        call: Call<LocationResponse>,
////                        t: Throwable
////                    ) {
////                        Toast.makeText(
////                            context,
////                            "Failed to load locations",
////                            Toast.LENGTH_SHORT
////                        ).show()
////                    }
////                })
////        }
////    }
////
////    fun updateData(newList: List<CameraModel>?) {
////        list = newList ?: listOf()
////        notifyDataSetChanged()
////    }
////}
//
//
//package com.example.fyp.adapter
//
//import android.annotation.SuppressLint
//import android.app.AlertDialog
//import android.content.Intent
//import android.graphics.Color
//import android.view.LayoutInflater
//import android.view.ViewGroup
//import android.webkit.WebChromeClient
//import android.webkit.WebSettings
//import android.webkit.WebView
//import android.webkit.WebViewClient
//import android.widget.ArrayAdapter
//import android.widget.EditText
//import android.widget.Spinner
//import android.widget.Toast
//import androidx.recyclerview.widget.RecyclerView
//import com.example.fyp.R
//import com.example.fyp.activity.LiveFeedActivity
//import com.example.fyp.api.ApiClient
//import com.example.fyp.databinding.ItemCameraBinding
//import com.example.fyp.model.CameraModel
//import com.example.fyp.model.LocationResponse
//import retrofit2.Call
//import retrofit2.Callback
//import retrofit2.Response
//import java.net.URLEncoder
//import java.text.SimpleDateFormat
//import java.util.Date
//import java.util.Locale
//
//class DCCameraAdapter(
//    private var list: List<CameraModel> = listOf()
//) : RecyclerView.Adapter<DCCameraAdapter.ViewHolder>() {
//
//    inner class ViewHolder(val binding: ItemCameraBinding) :
//        RecyclerView.ViewHolder(binding.root)
//
//    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
//        val binding = ItemCameraBinding.inflate(
//            LayoutInflater.from(parent.context),
//            parent,
//            false
//        )
//
//        return ViewHolder(binding)
//    }
//
//    override fun getItemCount(): Int {
//        return list.size
//    }
//
//    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
//        val item = list[position]
//        val context = holder.itemView.context
//
//        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
//        val currentTime = sdf.format(Date())
//
//        holder.binding.tvLocation.text = item.camera_name ?: "Unknown"
//        holder.binding.tvStatus.text = item.status ?: "NORMAL"
//        holder.binding.tvTime.text = item.time ?: currentTime
//
//        val liveUrl = buildLiveStreamUrl(item)
//
//        loadLiveStreamInDashboardBlock(
//            webView = holder.binding.webViewCamera,
//            liveUrl = liveUrl
//        )
//
//        holder.itemView.setOnClickListener {
//            val intent = Intent(context, LiveFeedActivity::class.java)
//
//            intent.putExtra("camera_name", item.camera_name ?: "Camera")
//            intent.putExtra("camera_location", item.location ?: "Unknown")
//            intent.putExtra("camera_status", item.status ?: "UNKNOWN")
//            intent.putExtra("camera_time", item.time ?: currentTime)
//
//            // LiveFeedActivity reads "camera_url", so this key is important.
//            intent.putExtra("camera_url", liveUrl)
//
//            // Keeping old key also, in case another screen uses it.
//            intent.putExtra("camera_image", liveUrl)
//
//            context.startActivity(intent)
//        }
//
//        holder.binding.btnEdit.setOnClickListener {
//            val dialogView = LayoutInflater.from(context)
//                .inflate(R.layout.dialog_edit_camera, null)
//
//            val spLocation = dialogView.findViewById<Spinner>(R.id.spLocation)
//            val etIp = dialogView.findViewById<EditText>(R.id.etCameraIp)
//
//            etIp.setText(item.rtsp_url ?: "")
//
//            val dialog = AlertDialog.Builder(context)
//                .setTitle("Edit Camera")
//                .setView(dialogView)
//                .setPositiveButton("Save", null)
//                .setNegativeButton("Cancel", null)
//                .create()
//
//            dialog.show()
//
//            loadLocationsIntoSpinner(
//                spinner = spLocation,
//                currentLocation = item.location,
//                context = context
//            )
//
//            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
//                val selectedLocation = spLocation.selectedItem?.toString() ?: ""
//                val cameraIp = etIp.text.toString().trim()
//
//                if (cameraIp.isEmpty()) {
//                    etIp.error = "Enter IP"
//                    return@setOnClickListener
//                }
//
//                val finalStreamUrl = buildCameraInputUrl(cameraIp)
//
//                val request = mapOf(
//                    "camera_id" to item.camera_id.toString(),
//                    "rtsp_url" to finalStreamUrl
//                )
//
//                ApiClient.apiService.startStream(request)
//                    .enqueue(object : Callback<Map<String, String>> {
//
//                        override fun onResponse(
//                            call: Call<Map<String, String>>,
//                            response: Response<Map<String, String>>
//                        ) {
//                            if (response.isSuccessful) {
//                                item.rtsp_url = finalStreamUrl
//                                item.location = selectedLocation
//
//                                val updatedLiveUrl = buildLiveStreamUrl(item)
//
//                                loadLiveStreamInDashboardBlock(
//                                    webView = holder.binding.webViewCamera,
//                                    liveUrl = updatedLiveUrl
//                                )
//
//                                notifyItemChanged(holder.adapterPosition)
//
//                                Toast.makeText(
//                                    context,
//                                    "Live Stream Started",
//                                    Toast.LENGTH_SHORT
//                                ).show()
//
//                                dialog.dismiss()
//                            } else {
//                                Toast.makeText(
//                                    context,
//                                    "Server error: ${response.code()}",
//                                    Toast.LENGTH_SHORT
//                                ).show()
//                            }
//                        }
//
//                        override fun onFailure(
//                            call: Call<Map<String, String>>,
//                            t: Throwable
//                        ) {
//                            Toast.makeText(
//                                context,
//                                t.message ?: "Error",
//                                Toast.LENGTH_SHORT
//                            ).show()
//                        }
//                    })
//            }
//        }
//    }
//
//    private fun buildCameraInputUrl(cameraIp: String): String {
//        val cleanInput = cameraIp.trim()
//
//        return if (
//            cleanInput.startsWith("http://") ||
//            cleanInput.startsWith("https://") ||
//            cleanInput.startsWith("rtsp://")
//        ) {
//            cleanInput
//        } else {
//            "http://$cleanInput:8080/video"
//        }
//    }
//
//    private fun buildLiveStreamUrl(item: CameraModel): String {
//        val cameraName = item.camera_name?.trim()
//
//        if (!cameraName.isNullOrEmpty()) {
//            val encodedName = URLEncoder.encode(cameraName, "UTF-8")
//                .replace("+", "%20")
//
//            return ApiClient.BASE_URL.removeSuffix("/") + "/video_feed/$encodedName"
//        }
//
//        val directUrl = item.rtsp_url?.trim()
//
//        if (!directUrl.isNullOrEmpty()) {
//            return directUrl
//        }
//
//        return ""
//    }
//
//    @SuppressLint("SetJavaScriptEnabled")
//    private fun loadLiveStreamInDashboardBlock(webView: WebView, liveUrl: String) {
//        webView.setBackgroundColor(Color.BLACK)
//
//        webView.settings.javaScriptEnabled = true
//        webView.settings.domStorageEnabled = true
//        webView.settings.loadsImagesAutomatically = true
//        webView.settings.loadWithOverviewMode = true
//        webView.settings.useWideViewPort = true
//        webView.settings.mediaPlaybackRequiresUserGesture = false
//        webView.settings.cacheMode = WebSettings.LOAD_NO_CACHE
//
//        webView.settings.builtInZoomControls = false
//        webView.settings.displayZoomControls = false
//
//        webView.settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
//
//        webView.webViewClient = WebViewClient()
//        webView.webChromeClient = WebChromeClient()
//
//        if (liveUrl.isEmpty()) {
//            webView.loadDataWithBaseURL(
//                ApiClient.BASE_URL,
//                getPlaceholderHtml("Camera not connected"),
//                "text/html",
//                "UTF-8",
//                null
//            )
//            return
//        }
//
//        val html = """
//            <!DOCTYPE html>
//            <html>
//            <head>
//                <meta name="viewport" content="width=device-width, initial-scale=1.0">
//                <style>
//                    html, body {
//                        margin: 0;
//                        padding: 0;
//                        width: 100%;
//                        height: 100%;
//                        background: #000000;
//                        overflow: hidden;
//                    }
//                    .stream-container {
//                        width: 100%;
//                        height: 100%;
//                        background: #000000;
//                        display: flex;
//                        align-items: center;
//                        justify-content: center;
//                    }
//                    img {
//                        width: 100%;
//                        height: 100%;
//                        object-fit: cover;
//                        background: #000000;
//                    }
//                </style>
//            </head>
//            <body>
//                <div class="stream-container">
//                    <img src="$liveUrl" />
//                </div>
//            </body>
//            </html>
//        """.trimIndent()
//
//        webView.loadDataWithBaseURL(
//            ApiClient.BASE_URL,
//            html,
//            "text/html",
//            "UTF-8",
//            null
//        )
//    }
//
//    private fun getPlaceholderHtml(message: String): String {
//        return """
//            <!DOCTYPE html>
//            <html>
//            <head>
//                <meta name="viewport" content="width=device-width, initial-scale=1.0">
//                <style>
//                    html, body {
//                        margin: 0;
//                        padding: 0;
//                        width: 100%;
//                        height: 100%;
//                        background: #000000;
//                        overflow: hidden;
//                        font-family: sans-serif;
//                    }
//                    .box {
//                        width: 100%;
//                        height: 100%;
//                        display: flex;
//                        align-items: center;
//                        justify-content: center;
//                        color: #ffffff;
//                        font-size: 14px;
//                        text-align: center;
//                    }
//                </style>
//            </head>
//            <body>
//                <div class="box">$message</div>
//            </body>
//            </html>
//        """.trimIndent()
//    }
//
//    private fun loadLocationsIntoSpinner(
//        spinner: Spinner,
//        currentLocation: String?,
//        context: android.content.Context
//    ) {
//        ApiClient.apiService.getLocations()
//            .enqueue(object : Callback<LocationResponse> {
//
//                override fun onResponse(
//                    call: Call<LocationResponse>,
//                    response: Response<LocationResponse>
//                ) {
//                    val locations = response.body()?.locations ?: emptyList()
//
//                    val adapter = ArrayAdapter(
//                        context,
//                        android.R.layout.simple_spinner_dropdown_item,
//                        locations
//                    )
//
//                    spinner.adapter = adapter
//
//                    val index = locations.indexOf(currentLocation)
//
//                    if (index >= 0) {
//                        spinner.setSelection(index)
//                    }
//                }
//
//                override fun onFailure(
//                    call: Call<LocationResponse>,
//                    t: Throwable
//                ) {
//                    Toast.makeText(
//                        context,
//                        "Failed to load locations",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                }
//            })
//    }
//
//    fun updateData(newList: List<CameraModel>?) {
//        list = newList ?: listOf()
//        notifyDataSetChanged()
//    }
//}

package com.example.fyp.adapter

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.fyp.R
import com.example.fyp.activity.LiveFeedActivity
import com.example.fyp.api.ApiClient
import com.example.fyp.databinding.ItemCameraBinding
import com.example.fyp.model.CameraModel
import com.example.fyp.model.LocationResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DCCameraAdapter(
    private var list: List<CameraModel> = listOf()
) : RecyclerView.Adapter<DCCameraAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemCameraBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCameraBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        val context = holder.itemView.context

        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val currentTime = sdf.format(Date())

        holder.binding.tvLocation.text = item.camera_name ?: "Unknown"
        holder.binding.tvStatus.text = item.status ?: "NORMAL"
        holder.binding.tvTime.text = item.time ?: currentTime

        val liveUrl = getDashboardLiveUrl(item)

        loadLiveStreamInWebView(
            webView = holder.binding.webViewCamera,
            liveUrl = liveUrl
        )

        holder.itemView.setOnClickListener {
            val intent = Intent(context, LiveFeedActivity::class.java)

            intent.putExtra("camera_name", item.camera_name ?: "Camera")
            intent.putExtra("camera_location", item.location ?: "Unknown")
            intent.putExtra("camera_status", item.status ?: "UNKNOWN")
            intent.putExtra("camera_time", item.time ?: currentTime)

            // IMPORTANT: LiveFeedActivity reads this key.
            intent.putExtra("camera_url", liveUrl)

            // Keeping this old key too, in case some old code uses it.
            intent.putExtra("camera_image", liveUrl)

            context.startActivity(intent)
        }

        holder.binding.btnEdit.setOnClickListener {
            val dialogView = LayoutInflater.from(context)
                .inflate(R.layout.dialog_edit_camera, null)

            val spLocation = dialogView.findViewById<Spinner>(R.id.spLocation)
            val etIp = dialogView.findViewById<EditText>(R.id.etCameraIp)

            etIp.setText(item.rtsp_url ?: "")

            val dialog = AlertDialog.Builder(context)
                .setTitle("Edit Camera")
                .setView(dialogView)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create()

            dialog.show()

            loadLocationsIntoSpinner(
                spinner = spLocation,
                currentLocation = item.location,
                context = context
            )

            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val selectedLocation = spLocation.selectedItem?.toString() ?: ""
                val cameraInput = etIp.text.toString().trim()

                if (cameraInput.isEmpty()) {
                    etIp.error = "Enter IP Webcam address"
                    return@setOnClickListener
                }

                val finalStreamUrl = buildIpWebcamStreamUrl(cameraInput)

                item.rtsp_url = finalStreamUrl
                item.location = selectedLocation

                loadLiveStreamInWebView(
                    webView = holder.binding.webViewCamera,
                    liveUrl = finalStreamUrl
                )

                val request = mapOf(
                    "camera_id" to item.camera_id.toString(),
                    "rtsp_url" to finalStreamUrl
                )

                ApiClient.apiService.startStream(request)
                    .enqueue(object : Callback<Map<String, String>> {

                        override fun onResponse(
                            call: Call<Map<String, String>>,
                            response: Response<Map<String, String>>
                        ) {
                            if (response.isSuccessful) {
                                Toast.makeText(
                                    context,
                                    "Camera connected",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                Toast.makeText(
                                    context,
                                    "Server error: ${response.code()}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }

                        override fun onFailure(
                            call: Call<Map<String, String>>,
                            t: Throwable
                        ) {
                            Toast.makeText(
                                context,
                                t.message ?: "Camera connection error",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    })

                val adapterPosition = holder.bindingAdapterPosition

                if (adapterPosition != RecyclerView.NO_POSITION) {
                    notifyItemChanged(adapterPosition)
                }

                dialog.dismiss()
            }
        }
    }

    private fun getDashboardLiveUrl(item: CameraModel): String {
        val directCameraUrl = item.rtsp_url?.trim()

        if (!directCameraUrl.isNullOrEmpty()) {
            val normalizedUrl = buildIpWebcamStreamUrl(directCameraUrl)

            // WebView cannot play rtsp:// directly.
            // For RTSP, use backend proxy fallback.
            if (!normalizedUrl.startsWith("rtsp://", ignoreCase = true)) {
                return normalizedUrl
            }
        }

        val cameraName = item.camera_name?.trim()

        if (!cameraName.isNullOrEmpty()) {
            val encodedName = URLEncoder.encode(cameraName, "UTF-8")
                .replace("+", "%20")

            return ApiClient.BASE_URL.removeSuffix("/") + "/video_feed/$encodedName"
        }

        return ""
    }

    private fun buildIpWebcamStreamUrl(input: String): String {
        val cleanInput = input.trim()

        if (cleanInput.isEmpty()) {
            return ""
        }

        if (cleanInput.startsWith("rtsp://", ignoreCase = true)) {
            return cleanInput
        }

        if (
            cleanInput.startsWith("http://", ignoreCase = true) ||
            cleanInput.startsWith("https://", ignoreCase = true)
        ) {
            val noSlash = cleanInput.trimEnd('/')

            return when {
                noSlash.endsWith("/video", ignoreCase = true) -> {
                    noSlash
                }

                noSlash.endsWith("/shot.jpg", ignoreCase = true) -> {
                    noSlash
                }

                noSlash.endsWith(".mjpg", ignoreCase = true) -> {
                    noSlash
                }

                noSlash.endsWith(".mjpeg", ignoreCase = true) -> {
                    noSlash
                }

                noSlash.contains("/video?", ignoreCase = true) -> {
                    noSlash
                }

                else -> {
                    "$noSlash/video"
                }
            }
        }

        val cleanHost = cleanInput
            .removePrefix("http://")
            .removePrefix("https://")
            .trimEnd('/')

        val baseUrl = if (cleanHost.contains(":")) {
            "http://$cleanHost"
        } else {
            "http://$cleanHost:8080"
        }

        return "$baseUrl/video"
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun loadLiveStreamInWebView(webView: WebView, liveUrl: String) {
        webView.setBackgroundColor(Color.BLACK)

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.loadsImagesAutomatically = true
        webView.settings.loadWithOverviewMode = true
        webView.settings.useWideViewPort = true
        webView.settings.mediaPlaybackRequiresUserGesture = false
        webView.settings.cacheMode = WebSettings.LOAD_NO_CACHE
        webView.settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        webView.settings.blockNetworkImage = false
        webView.settings.blockNetworkLoads = false
        webView.settings.builtInZoomControls = false
        webView.settings.displayZoomControls = false

        webView.webViewClient = WebViewClient()
        webView.webChromeClient = WebChromeClient()

        if (liveUrl.isBlank()) {
            webView.loadDataWithBaseURL(
                ApiClient.BASE_URL,
                getPlaceholderHtml("Camera not connected"),
                "text/html",
                "UTF-8",
                null
            )
            return
        }

        if (liveUrl.startsWith("rtsp://", ignoreCase = true)) {
            webView.loadDataWithBaseURL(
                ApiClient.BASE_URL,
                getPlaceholderHtml("RTSP stream needs backend proxy"),
                "text/html",
                "UTF-8",
                null
            )
            return
        }

        val safeUrl = escapeHtml(liveUrl)

        val html = """
            <!DOCTYPE html>
            <html>
            <head>
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>
                    html, body {
                        margin: 0;
                        padding: 0;
                        width: 100%;
                        height: 100%;
                        background: #000000;
                        overflow: hidden;
                    }
                    .camera-box {
                        width: 100vw;
                        height: 100vh;
                        background: #000000;
                        display: flex;
                        align-items: center;
                        justify-content: center;
                    }
                    img {
                        width: 100%;
                        height: 100%;
                        object-fit: cover;
                        background: #000000;
                    }
                    .msg {
                        color: white;
                        font-family: sans-serif;
                        font-size: 13px;
                        text-align: center;
                        padding: 10px;
                    }
                </style>
            </head>
            <body>
                <div class="camera-box">
                    <img src="$safeUrl" onerror="document.body.innerHTML='<div class=&quot;camera-box&quot;><div class=&quot;msg&quot;>Live stream not reachable<br>Check same WiFi / IP / port</div></div>';" />
                </div>
            </body>
            </html>
        """.trimIndent()

        webView.loadDataWithBaseURL(
            liveUrl,
            html,
            "text/html",
            "UTF-8",
            null
        )
    }

    private fun getPlaceholderHtml(message: String): String {
        val safeMessage = escapeHtml(message)

        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>
                    html, body {
                        margin: 0;
                        padding: 0;
                        width: 100%;
                        height: 100%;
                        background: #000000;
                        overflow: hidden;
                        font-family: sans-serif;
                    }
                    .box {
                        width: 100vw;
                        height: 100vh;
                        display: flex;
                        align-items: center;
                        justify-content: center;
                        color: #ffffff;
                        font-size: 13px;
                        text-align: center;
                        padding: 10px;
                        box-sizing: border-box;
                    }
                </style>
            </head>
            <body>
                <div class="box">$safeMessage</div>
            </body>
            </html>
        """.trimIndent()
    }

    private fun escapeHtml(value: String): String {
        return value
            .replace("&", "&amp;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
    }

    private fun loadLocationsIntoSpinner(
        spinner: Spinner,
        currentLocation: String?,
        context: android.content.Context
    ) {
        ApiClient.apiService.getLocations()
            .enqueue(object : Callback<LocationResponse> {

                override fun onResponse(
                    call: Call<LocationResponse>,
                    response: Response<LocationResponse>
                ) {
                    val locations = response.body()?.locations ?: emptyList()

                    val adapter = ArrayAdapter(
                        context,
                        android.R.layout.simple_spinner_dropdown_item,
                        locations
                    )

                    spinner.adapter = adapter

                    val index = locations.indexOf(currentLocation)

                    if (index >= 0) {
                        spinner.setSelection(index)
                    }
                }

                override fun onFailure(
                    call: Call<LocationResponse>,
                    t: Throwable
                ) {
                    Toast.makeText(
                        context,
                        "Failed to load locations",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    fun updateData(newList: List<CameraModel>?) {
        list = newList ?: listOf()
        notifyDataSetChanged()
    }
}