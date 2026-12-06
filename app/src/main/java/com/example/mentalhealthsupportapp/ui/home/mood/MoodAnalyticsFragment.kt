package com.example.mentalhealthsupportapp.ui.mood

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import android.graphics.Color
import com.example.mentalhealthsupportapp.R
import com.google.android.material.button.MaterialButtonToggleGroup

class MoodAnalyticsFragment : Fragment() {

    private lateinit var moodAnalytics: MoodAnalytics
    private lateinit var tvTotalMoodEntries: TextView
    private lateinit var tvMostFrequentMood: TextView
    private lateinit var tvPositiveMoodPercentage: TextView
    private lateinit var tvMoodInsights: TextView
    private lateinit var moodPieChart: PieChart
    private lateinit var moodBarChart: BarChart

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_mood_analytics,
            container,
            false
        )
    }

    private fun setupWeeklyBarChart(
        barChart: BarChart,
        filteredEntries: List<MoodEntry>
    ) {

        val distribution = filteredEntries
            .groupingBy { it.mood }
            .eachCount()

        val entries = distribution.entries.mapIndexed { index, entry ->
            BarEntry(index.toFloat(), entry.value.toFloat())
        }

        val labels = distribution.keys.toList()

        val dataSet = BarDataSet(entries, "Mood Distribution")

        dataSet.color = Color.rgb(156, 136, 255)
        dataSet.valueTextSize = 12f

        barChart.data = BarData(dataSet)

        barChart.xAxis.valueFormatter =
            IndexAxisValueFormatter(labels)

        barChart.xAxis.granularity = 1f
        barChart.xAxis.position =
            com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM

        barChart.axisRight.isEnabled = false
        barChart.description.isEnabled = false

        if (entries.isEmpty()) {
            barChart.clear()
            barChart.setNoDataText("No mood data available")
        } else {
            barChart.data = BarData(dataSet)
            barChart.animateY(1000)
        }

        barChart.invalidate()
    }


    private fun setupMoodPieChart(
        pieChart: PieChart,
        filteredEntries: List<MoodEntry>
    ) {

        val distribution = filteredEntries
            .groupingBy { it.mood }
            .eachCount()

        val entries = distribution.map { (mood, count) ->
            PieEntry(count.toFloat(), mood)
        }

        val dataSet = PieDataSet(entries, "Mood Distribution")

        dataSet.colors = listOf(
            Color.rgb(156, 136, 255),
            Color.rgb(100, 181, 246),
            Color.rgb(129, 199, 132),
            Color.rgb(255, 183, 77),
            Color.rgb(239, 154, 154),
            Color.rgb(186, 104, 200)
        )

        dataSet.valueTextSize = 14f
        dataSet.valueTextColor = Color.BLACK

        pieChart.data = PieData(dataSet)
        pieChart.description.isEnabled = false
        pieChart.centerText = "Your Moods"
        pieChart.setCenterTextSize(16f)

        if (entries.isEmpty()) {
            pieChart.clear()
            pieChart.setNoDataText("No mood data available")
        } else {
            pieChart.data = PieData(dataSet)
            pieChart.animateY(1000)
        }

        pieChart.invalidate()
    }


    private fun refreshDashboard(days: Int?) {

        val filteredEntries =
            moodAnalytics.getFilteredMoodHistory(days)

        // Total entries
        tvTotalMoodEntries.text = filteredEntries.size.toString()

        // Most frequent mood
        val mostFrequentMood = filteredEntries
            .groupingBy { it.mood }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key ?: "No mood recorded"

        tvMostFrequentMood.text = mostFrequentMood

        // Positive mood percentage
        val positiveCount = filteredEntries.count {
            it.mood.trim().startsWith("Happy") ||
                    it.mood.trim().startsWith("Good")
        }

        val percentage = if (filteredEntries.isEmpty()) {
            0
        } else {
            positiveCount * 100 / filteredEntries.size
        }

        tvPositiveMoodPercentage.text = "$percentage%"

        // Update charts
        setupMoodPieChart(moodPieChart, filteredEntries)
        setupWeeklyBarChart(moodBarChart, filteredEntries)

        // Update insights according to selected date range
        val periodLabel = when (days) {
            7 -> "in the last 7 days"
            30 -> "in the last 30 days"
            else -> "across all time"
        }

        tvMoodInsights.text = if (filteredEntries.isEmpty()) {
            "No mood entries found for this period. Start recording your moods to discover your patterns."
        } else {
            """
        • Your most frequently recorded mood $periodLabel is $mostFrequentMood.

        • You recorded ${filteredEntries.size} moods $periodLabel.

        • $percentage% of your recorded moods $periodLabel are positive.
        """.trimIndent()
        }
    }


    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val moodRepository = MoodRepository(requireContext())
        moodAnalytics = MoodAnalytics(moodRepository)


        tvTotalMoodEntries =
            view.findViewById<TextView>(R.id.tvTotalMoodEntries)

        tvMostFrequentMood =
            view.findViewById<TextView>(R.id.tvMostFrequentMood)
        tvPositiveMoodPercentage =
            view.findViewById<TextView>(
                R.id.tvPositiveMoodPercentage
            )

//        tvPositiveMoodPercentage.text =
//            "${moodAnalytics.getPositiveMoodPercentage()}%"
        tvMoodInsights =
            view.findViewById<TextView>(R.id.tvMoodInsights)
//
//        tvMoodInsights.text =
//            moodAnalytics.getMoodInsights()
        moodPieChart =
            view.findViewById<PieChart>(R.id.moodPieChart)
        moodBarChart =
            view.findViewById<BarChart>(R.id.moodBarChart)


        val moodDateRangeGroup =
            view.findViewById<MaterialButtonToggleGroup>(
                R.id.moodDateRangeGroup
            )

        moodDateRangeGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->

            if (isChecked) {

                val selectedDays = when (checkedId) {
                    R.id.btnLast7Days -> 7
                    R.id.btnLast30Days -> 30
                    R.id.btnAllTime -> null
                    else -> 7
                }

                refreshDashboard(selectedDays)

            }
        }
        refreshDashboard(7)

    }


}