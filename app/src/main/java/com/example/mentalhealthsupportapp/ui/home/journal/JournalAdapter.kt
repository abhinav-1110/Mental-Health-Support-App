package com.example.mentalhealthsupportapp.ui.journal

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mentalhealthsupportapp.R

class JournalAdapter(
    private val journalList: List<JournalEntry>
) : RecyclerView.Adapter<JournalAdapter.JournalViewHolder>() {

    class JournalViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val title: TextView =
            itemView.findViewById(R.id.tvJournalTitle)

        val date: TextView =
            itemView.findViewById(R.id.tvJournalDate)

        val content: TextView =
            itemView.findViewById(R.id.tvJournalContent)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): JournalViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_journal_entry, parent, false)

        return JournalViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: JournalViewHolder,
        position: Int
    ) {
        val entry = journalList[position]

        holder.title.text = entry.title
        holder.date.text = entry.date
        holder.content.text = entry.content
    }

    override fun getItemCount(): Int {
        return journalList.size
    }
}
