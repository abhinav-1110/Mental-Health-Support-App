package com.example.mentalhealthsupportapp.ui.home.mood

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mentalhealthsupportapp.R
import com.example.mentalhealthsupportapp.ui.mood.MoodEntry

class MoodHistoryAdapter(
    private val moodList: List<MoodEntry>
) : RecyclerView.Adapter<MoodHistoryAdapter.MoodViewHolder>() {

    class MoodViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val mood: TextView = itemView.findViewById(R.id.tvHistoryMood)
        val date: TextView = itemView.findViewById(R.id.tvHistoryDate)
        val note: TextView = itemView.findViewById(R.id.tvHistoryNote)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MoodViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood_history, parent, false)

        return MoodViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: MoodViewHolder,
        position: Int
    ) {
        val entry = moodList[position]

        holder.mood.text = entry.mood
        holder.date.text = entry.date
        holder.note.text = entry.note.ifEmpty { "No note added" }
    }

    override fun getItemCount(): Int {
        return moodList.size
    }
}
