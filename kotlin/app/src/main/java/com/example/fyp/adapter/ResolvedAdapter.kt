package com.example.fyp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.fyp.R
import com.example.fyp.model.PenaltyModel

class ResolvedAdapter(
    private val list: MutableList<PenaltyModel>,
    private val listener: OnResolveClickListener
) : RecyclerView.Adapter<ResolvedAdapter.VH>() {

    interface OnResolveClickListener {
        fun onResolveClick(position: Int, item: PenaltyModel)
    }

    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val txtName: TextView = itemView.findViewById(R.id.txtName)
        val txtSection: TextView = itemView.findViewById(R.id.txtSection)
        val txtActivity: TextView = itemView.findViewById(R.id.txtActivity)
        val txtStatus: TextView = itemView.findViewById(R.id.txtStatus)
        val btnResolve: Button = itemView.findViewById(R.id.btnResolve)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_resolved_case, parent, false)

        return VH(view)
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: VH, position: Int) {

        val item = list[position]

        // ================= SAFE BINDING =================
        holder.txtName.text = "Name: ${item.student_name ?: "N/A"}"
        holder.txtSection.text = "Section: ${item.section ?: "N/A"}"
        holder.txtActivity.text = "Penalty: ${item.penalty_message ?: "N/A"}"

        val status = item.status?.trim()?.lowercase() ?: "pending"

        holder.txtStatus.text =
            "Status: ${status.replaceFirstChar { it.uppercase() }}"

        // ================= BUTTON LOGIC =================
        holder.btnResolve.visibility =
            if (status == "resolved") View.GONE else View.VISIBLE

        // ================= CLICK HANDLING (SAFE) =================
        holder.btnResolve.setOnClickListener {

            val pos = holder.bindingAdapterPosition

            if (pos != RecyclerView.NO_POSITION && pos < list.size) {
                listener.onResolveClick(pos, list[pos])
            }
        }
    }

    // ================= SAFE REMOVE =================
    fun removeItem(item: PenaltyModel) {

        val index = list.indexOf(item)

        if (index != -1) {
            list.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    // ================= OPTIONAL: REFRESH =================
    fun updateList(newList: List<PenaltyModel>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }
}