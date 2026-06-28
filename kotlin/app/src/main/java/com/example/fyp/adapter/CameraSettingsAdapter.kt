package com.example.fyp.adapter

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.example.fyp.R
import com.example.fyp.api.ApiClient
import com.example.fyp.databinding.ItemCameraBinding
import com.example.fyp.model.CameraSettingModel
import com.example.fyp.model.LocationResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CameraSettingsAdapter(
    private var list: ArrayList<CameraSettingModel>
) : RecyclerView.Adapter<CameraSettingsAdapter.ViewHolder>() {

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

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(
        holder: ViewHolder,
        @SuppressLint("RecyclerView") position: Int
    ) {

        val item = list[position]
        val context = holder.itemView.context

        holder.binding.tvLocation.text = item.location ?: "No Location"
        holder.binding.tvStatus.text =
            if (item.isActive == true) "Active" else "Inactive"

        // =========================
        // 🔥 WEBVIEW LIVE STREAM (FIXED)
        // =========================

        val webView: WebView = holder.binding.webViewCamera

        val streamUrl = buildStreamUrl(item.ipAddress)

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.loadWithOverviewMode = true
        webView.settings.useWideViewPort = true
        webView.settings.mediaPlaybackRequiresUserGesture = false

        webView.webViewClient = WebViewClient()

        if (streamUrl.isNotEmpty()) {
            webView.loadUrl(streamUrl)
        }

        // =========================
        // EDIT BUTTON (UNCHANGED)
        // =========================
        holder.binding.btnEdit.setOnClickListener {

            val dialogView = LayoutInflater.from(context)
                .inflate(R.layout.dialog_edit_camera, null)

            val spLocation = dialogView.findViewById<Spinner>(R.id.spLocation)
            val etIp = dialogView.findViewById<EditText>(R.id.etCameraIp)

            etIp.setText(item.ipAddress ?: "")

            val dialog = AlertDialog.Builder(context)
                .setTitle("Edit Camera")
                .setView(dialogView)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create()

            dialog.show()

            // =========================
            // LOAD LOCATIONS
            // =========================
            ApiClient.apiService.getLocations()
                .enqueue(object : Callback<LocationResponse> {

                    override fun onResponse(
                        call: Call<LocationResponse>,
                        response: Response<LocationResponse>
                    ) {

                        val locations =
                            response.body()?.locations ?: emptyList()

                        val adapter = ArrayAdapter(
                            context,
                            android.R.layout.simple_spinner_dropdown_item,
                            locations
                        )

                        spLocation.adapter = adapter

                        val index = locations.indexOf(item.location)
                        if (index >= 0) {
                            spLocation.setSelection(index)
                        }
                    }

                    override fun onFailure(call: Call<LocationResponse>, t: Throwable) {
                        Toast.makeText(context, t.message, Toast.LENGTH_SHORT).show()
                    }
                })

            // =========================
            // SAVE BUTTON (UNCHANGED)
            // =========================
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {

                val selectedLocation =
                    spLocation.selectedItem?.toString() ?: ""

                val cameraIp =
                    etIp.text.toString().trim()

                item.location = selectedLocation
                item.ipAddress = cameraIp

                notifyItemChanged(position)

                Toast.makeText(
                    context,
                    "Updated: $selectedLocation",
                    Toast.LENGTH_SHORT
                ).show()

                dialog.dismiss()
            }
        }
    }

    // =========================
    // 🔥 STREAM URL BUILDER
    // =========================
    private fun buildStreamUrl(ip: String?): String {

        if (ip.isNullOrEmpty()) return ""

        return if (ip.startsWith("http")) {
            ip
        } else {
            "http://$ip:8080/video"
        }
    }

    fun updateData(newList: ArrayList<CameraSettingModel>?) {
        list = newList ?: arrayListOf()
        notifyDataSetChanged()
    }
}