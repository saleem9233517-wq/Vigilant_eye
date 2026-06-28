package com.example.fyp.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.fyp.R
import com.example.fyp.activity.NotificationDetailActivity
import com.example.fyp.model.NotificationModel

class NotificationAdapter(
    private val list: MutableList<NotificationModel>
) : RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvDate: TextView = itemView.findViewById(R.id.tvDateTime)
        val tvMessage: TextView = itemView.findViewById(R.id.tvMessage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.studentitem_notification, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item = list[position]

        holder.tvTitle.text = item.activity ?: "No Title"
        holder.tvDate.text = item.created_at ?: ""
        holder.tvMessage.text = item.notification_message ?: ""

        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, NotificationDetailActivity::class.java)

            intent.putExtra("title", item.activity ?: "")
            intent.putExtra("message", item.notification_message ?: "")
            intent.putExtra("date", item.created_at ?: "")

            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = list.size
}