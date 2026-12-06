package com.example.mentalhealthsupportapp.ui.mood

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.fragment.app.Fragment
import com.example.mentalhealthsupportapp.R
import com.example.mentalhealthsupportapp.ui.home.mood.MoodHistoryAdapter

class MoodFragment : Fragment() {

    private lateinit var moodRadioGroup: RadioGroup
    private lateinit var tvSelectedMood: TextView
    private lateinit var etMoodNote: EditText
    private lateinit var btnSaveMood: Button

    private lateinit var moodRepository: MoodRepository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_mood,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        moodRepository = MoodRepository(requireContext())
        val rvMoodHistory = view.findViewById<RecyclerView>(R.id.rvMoodHistory)

        rvMoodHistory.layoutManager = LinearLayoutManager(requireContext())

        rvMoodHistory.adapter = MoodHistoryAdapter(
            moodRepository.getMoodHistory()
        )

        moodRadioGroup = view.findViewById(R.id.moodRadioGroup)
        tvSelectedMood = view.findViewById(R.id.tvSelectedMood)
        etMoodNote = view.findViewById(R.id.etMoodNote)
        btnSaveMood = view.findViewById(R.id.btnSaveMood)

        moodRadioGroup.setOnCheckedChangeListener { _, checkedId ->

            val selectedMood = when (checkedId) {
                R.id.moodHappy -> "Happy 😄"
                R.id.moodGood -> "Good 😊"
                R.id.moodNeutral -> "Neutral 😐"
                R.id.moodSad -> "Sad 😔"
                R.id.moodAnxious -> "Anxious 😰"
                R.id.moodAngry -> "Angry 😡"
                else -> ""
            }

            tvSelectedMood.text = selectedMood
        }

        btnSaveMood.setOnClickListener {

            val checkedId = moodRadioGroup.checkedRadioButtonId

            if (checkedId == -1) {
                Toast.makeText(
                    requireContext(),
                    "Please select your mood",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val selectedMood = tvSelectedMood.text.toString()
            val moodNote = etMoodNote.text.toString().trim()

            moodRepository.saveMood(selectedMood, moodNote)
            rvMoodHistory.adapter = MoodHistoryAdapter(
                moodRepository.getMoodHistory()
            )

            Toast.makeText(
                requireContext(),
                "Mood saved successfully!",
                Toast.LENGTH_SHORT
            ).show()

            etMoodNote.text.clear()
            moodRadioGroup.clearCheck()
            tvSelectedMood.text = "Choose your mood"
        }
        val btnMoodAnalytics =
            view.findViewById<Button>(R.id.btnMoodAnalytics)

        btnMoodAnalytics.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(
                    R.id.fragment_container,
                    MoodAnalyticsFragment()
                )
                .addToBackStack(null)
                .commit()
        }
    }
}
