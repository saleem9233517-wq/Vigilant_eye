package com.example.fyp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.fyp.R
import com.example.fyp.model.PenaltyModel

class PenaltyAdapter(private val list: MutableList<PenaltyModel>) :
    RecyclerView.Adapter<PenaltyAdapter.ViewHolder>(){

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val incident: TextView = view.findViewById(R.id.tvIncident)
        val dateTime: TextView = view.findViewById(R.id.tvDateTime)
        val location: TextView = view.findViewById(R.id.tvLocation)
        val status: TextView = view.findViewById(R.id.tvStatus)
        val description: TextView = view.findViewById(R.id.tvDescription)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_penalty, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item = list[position]

        holder.incident.text = item.activity ?: ""
        holder.dateTime.text = "${item.date ?: ""} • ${item.time ?: ""}"
        holder.location.text = item.location ?: ""
        holder.status.text = item.status ?: ""
        holder.description.text = item.penalty_message ?: ""
    }

    override fun getItemCount() = list.size
}
