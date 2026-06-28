package com.example.fyp.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.fyp.databinding.ItemExitControlBinding
import com.example.fyp.model.ExitControlModel

class ExitControlAdapter(
    private val exitList: List<ExitControlModel>
) : RecyclerView.Adapter<ExitControlAdapter.ExitViewHolder>() {

    inner class ExitViewHolder(val binding: ItemExitControlBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExitViewHolder {
        val binding = ItemExitControlBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ExitViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ExitViewHolder, position: Int) {

        val item = exitList[position]

        // =========================
        // DETECTION INFO
        // =========================
        holder.binding.tvActivity.text = item.detected_activity ?: "-"
        holder.binding.tvLocation.text = item.location ?: "-"
        holder.binding.tvDate.text = item.date ?: "-"
        holder.binding.tvTime.text = item.time ?: "-"
        holder.binding.tvAccuracy.text = "${item.accuracy ?: 0}%"

        // =========================
        // VIDEO (OPTIONAL TEXT)
        // =========================
        holder.binding.tvVideo.text = item.video_path ?: "No Video"

        // =========================
        // STUDENTS LIST (IMPORTANT FIX)
        // =========================
        val studentText = StringBuilder()

        item.students?.forEach {
            studentText.append(
                "${it.student_name} (${it.registration_number})\n"
            )
        }

        holder.binding.tvStudents.text =
            if (studentText.isNotEmpty()) studentText.toString()
            else "No Students"

        // =========================
        // STATUS (IF YOU USE PENALTY)
        // =========================
        val status = item.penalty_status?.trim()?.lowercase()

        holder.binding.tvECLStatus.text = item.penalty_status ?: "-"

        when (status) {

            "pending" -> {
                holder.binding.tvECLStatus.setBackgroundColor(Color.parseColor("#FFF3CD"))
                holder.binding.tvECLStatus.setTextColor(Color.parseColor("#856404"))
            }

            "approved" -> {
                holder.binding.tvECLStatus.setBackgroundColor(Color.parseColor("#D4EDDA"))
                holder.binding.tvECLStatus.setTextColor(Color.parseColor("#155724"))
            }

            else -> {
                holder.binding.tvECLStatus.setBackgroundColor(Color.TRANSPARENT)
                holder.binding.tvECLStatus.setTextColor(Color.BLACK)
            }
        }
    }

    override fun getItemCount(): Int = exitList.size
}