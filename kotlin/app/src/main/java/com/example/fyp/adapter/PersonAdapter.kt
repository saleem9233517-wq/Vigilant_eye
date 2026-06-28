//package com.example.fyp.adapter
//
//import android.view.LayoutInflater
//import android.view.ViewGroup
//import androidx.recyclerview.widget.RecyclerView
//import com.example.fyp.databinding.ItemPersonFineBinding
//import com.example.fyp.model.PenaltyModel
//
//class PersonAdapter(
//    private val personList: MutableList<PenaltyModel>
//) : RecyclerView.Adapter<PersonAdapter.PersonViewHolder>() {
//
//    inner class PersonViewHolder(val binding: ItemPersonFineBinding) :
//        RecyclerView.ViewHolder(binding.root)
//
//    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PersonViewHolder {
//
//        val binding = ItemPersonFineBinding.inflate(
//            LayoutInflater.from(parent.context),
//            parent,
//            false
//        )
//
//        return PersonViewHolder(binding)
//    }
//
//    override fun onBindViewHolder(holder: PersonViewHolder, position: Int) {
//
//        val item = personList[position]
//
//        holder.binding.tvName.text = item.student_name ?: "Unknown"
//        holder.binding.tvReg.text = item.regno ?: "N/A"
//        holder.binding.tvSection.text = item.activity ?: "N/A"
//        holder.binding.tvPenaltyMessage.text = item.penalty_message ?: "No Message"
//
//        holder.binding.cbSelect.setOnCheckedChangeListener(null)
//        holder.binding.cbSelect.isChecked = item.isSelected
//
//        holder.binding.cbSelect.setOnCheckedChangeListener { _, isChecked ->
//            item.isSelected = isChecked
//        }
//    }
//
//    override fun getItemCount(): Int = personList.size
//}


package com.example.fyp.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.fyp.databinding.ItemPersonFineBinding
import com.example.fyp.model.PenaltyModel

class PersonAdapter(
    private val personList: MutableList<PenaltyModel>
) : RecyclerView.Adapter<PersonAdapter.PersonViewHolder>() {

    inner class PersonViewHolder(val binding: ItemPersonFineBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PersonViewHolder {

        val binding = ItemPersonFineBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return PersonViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PersonViewHolder, position: Int) {

        val item = personList[position]

        holder.binding.tvName.text = item.student_name ?: "Unknown"
        holder.binding.tvReg.text = item.regno ?: "N/A"

        // ✅ SECTION FIX (IMPORTANT)
        holder.binding.tvSection.text =
            item.section?.takeIf { it.isNotBlank() } ?: "N/A"

        holder.binding.tvPenaltyMessage.text =
            item.penalty_message ?: "No Message"

        holder.binding.cbSelect.setOnCheckedChangeListener(null)
        holder.binding.cbSelect.isChecked = item.isSelected

        holder.binding.cbSelect.setOnCheckedChangeListener { _, isChecked ->
            item.isSelected = isChecked
        }
    }

    override fun getItemCount(): Int = personList.size
}