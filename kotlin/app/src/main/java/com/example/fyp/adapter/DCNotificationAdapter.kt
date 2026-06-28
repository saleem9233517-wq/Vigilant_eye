package com.example.fyp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.fyp.R
import com.example.fyp.model.NotificationModel

class DCNotificationAdapter(
    private var list: List<NotificationModel>
) : RecyclerView.Adapter<DCNotificationAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val msg: TextView = view.findViewById(R.id.tvMessage)
        val activity: TextView = view.findViewById(R.id.tvActivity)
        val time: TextView = view.findViewById(R.id.tvTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_dc_notification, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        holder.msg.text = item.notification_message ?: ""
        holder.activity.text = "Activity: ${item.activity ?: ""}"
        holder.time.text = item.created_at ?: ""
    }

    override fun getItemCount() = list.size

    fun updateData(newList: List<NotificationModel>) {
        list = newList
        notifyDataSetChanged()
    }
}