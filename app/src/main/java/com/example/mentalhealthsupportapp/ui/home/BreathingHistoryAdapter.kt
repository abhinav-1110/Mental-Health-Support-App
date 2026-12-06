package com.example.mentalhealthsupportapp.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mentalhealthsupportapp.R

class BreathingHistoryAdapter(
    private val sessions: List<BreathingEntry>
) : RecyclerView.Adapter<BreathingHistoryAdapter.BreathingViewHolder>() {

    class BreathingViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val tvDuration: TextView =
            itemView.findViewById(R.id.tvBreathingDuration)

        val tvCycles: TextView =
            itemView.findViewById(R.id.tvBreathingCycles)

        val tvDate: TextView =
            itemView.findViewById(R.id.tvBreathingDate)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): BreathingViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_breathing_history, parent, false)

        return BreathingViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: BreathingViewHolder,
        position: Int
    ) {
        val session = sessions[position]

        holder.tvDuration.text =
            "Duration: ${session.duration} minute(s)"

        holder.tvCycles.text =
            "Completed cycles: ${session.cycles}"

        holder.tvDate.text = session.date
    }

    override fun getItemCount(): Int {
        return sessions.size
    }
}