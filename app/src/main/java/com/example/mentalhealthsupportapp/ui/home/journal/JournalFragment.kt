package com.example.mentalhealthsupportapp.ui.journal

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.app.AlertDialog
import android.widget.Button
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.TextView
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.mentalhealthsupportapp.R

class JournalFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_journal,
            container,
            false
        )
    }
    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val btnNewEntry = view.findViewById<Button>(
            R.id.btn_new_entry
        )

        val journalRepository = JournalRepository(requireContext())

        val rvJournalEntries = view.findViewById<RecyclerView>(
            R.id.rvJournalEntries
        )

        val tvEmptyJournal = view.findViewById<TextView>(
            R.id.tv_empty_journal
        )

        rvJournalEntries.layoutManager = LinearLayoutManager(requireContext())

        fun refreshJournalEntries() {
            val entries = journalRepository.getEntries()

            rvJournalEntries.adapter = JournalAdapter(entries)

            tvEmptyJournal.visibility = if (entries.isEmpty()) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }

        refreshJournalEntries()

        btnNewEntry.setOnClickListener {

            val dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_journal_entry, null)

            val etTitle = dialogView.findViewById<EditText>(
                R.id.etJournalTitle
            )

            val etContent = dialogView.findViewById<EditText>(
                R.id.etJournalContent
            )

            val dialog = AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .create()

            dialogView.findViewById<Button>(
                R.id.btnSaveJournal
            ).setOnClickListener {

                val title = etTitle.text.toString().trim()
                val content = etContent.text.toString().trim()

                if (title.isEmpty() || content.isEmpty()) {
                    Toast.makeText(
                        requireContext(),
                        "Please enter both title and content",
                        Toast.LENGTH_SHORT
                    ).show()

                    return@setOnClickListener
                }

                journalRepository.saveEntry(title, content)
                refreshJournalEntries()

                Toast.makeText(
                    requireContext(),
                    "Journal entry saved!",
                    Toast.LENGTH_SHORT
                ).show()

                dialog.dismiss()
            }

            dialog.show()
        }
    }
}
