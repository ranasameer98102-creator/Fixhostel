package com.example.fixhostel

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Locale

class ComplaintAdapter : RecyclerView.Adapter<ComplaintAdapter.ComplaintViewHolder>() {

    private val complaints = mutableListOf<Complaint>()

    @SuppressLint("NotifyDataSetChanged")
    fun submitList(newList: List<Complaint>) {
        complaints.clear()
        complaints.addAll(newList)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ComplaintViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_complaint, parent, false)
        return ComplaintViewHolder(view)
    }

    override fun onBindViewHolder(holder: ComplaintViewHolder, position: Int) {
        holder.bind(complaints[position])
    }

    override fun getItemCount(): Int = complaints.size

    class ComplaintViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tv_item_title)
        private val tvStatus: TextView = itemView.findViewById(R.id.tv_item_status)
        private val tvRoom: TextView = itemView.findViewById(R.id.tv_item_room)
        private val tvDescription: TextView = itemView.findViewById(R.id.tv_item_description)
        private val tvTime: TextView = itemView.findViewById(R.id.tv_item_time)

        fun bind(complaint: Complaint) {
            val context = itemView.context
            tvTitle.text = complaint.title
            tvStatus.text = complaint.status
            tvRoom.text = context.getString(R.string.room_label, complaint.roomNumber)
            tvDescription.text = complaint.description

            if (complaint.createdAt != null) {
                val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                tvTime.text = sdf.format(complaint.createdAt.toDate())
                tvTime.visibility = View.VISIBLE
            } else {
                tvTime.visibility = View.GONE
            }
        }
    }
}