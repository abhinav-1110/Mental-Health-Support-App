package com.example.mentalhealthsupportapp.ui.mood

class MoodAnalytics(
    private val moodRepository: MoodRepository
) {

    fun getTotalEntries(): Int {
        return moodRepository.getMoodHistory().size
    }

    fun getMoodDistribution(): Map<String, Int> {

        val entries = moodRepository.getMoodHistory()

        return entries
            .groupingBy { it.mood }
            .eachCount()
    }

    fun getMostFrequentMood(): String {

        val distribution = getMoodDistribution()

        return distribution.maxByOrNull { it.value }?.key
            ?: "No mood recorded"
    }
    fun getWeeklyMoodDistribution(): Map<String, Int> {

        val calendar = java.util.Calendar.getInstance()

        // Find Monday of the current week
        val dayOfWeek = calendar.get(
            java.util.Calendar.DAY_OF_WEEK
        )

        val daysSinceMonday = (dayOfWeek + 5) % 7

        calendar.add(
            java.util.Calendar.DAY_OF_YEAR,
            -daysSinceMonday
        )

        // Reset time to midnight
        calendar.set(
            java.util.Calendar.HOUR_OF_DAY, 0
        )
        calendar.set(
            java.util.Calendar.MINUTE, 0
        )
        calendar.set(
            java.util.Calendar.SECOND, 0
        )
        calendar.set(
            java.util.Calendar.MILLISECOND, 0
        )

        val weekStart = calendar.time
        val now = java.util.Date()

        val entries = moodRepository.getMoodHistory()

        return entries
            .filter { entry ->
                val moodDate =
                    moodRepository.getMoodDate(entry.date)

                moodDate != null &&
                        !moodDate.before(weekStart) &&
                        !moodDate.after(now)
            }
            .groupingBy { it.mood }
            .eachCount()
    }

    fun getPositiveMoodPercentage(): Int {

        val entries = moodRepository.getMoodHistory()

        if (entries.isEmpty()) {
            return 0
        }

        val positiveCount = entries.count { entry ->
            val moodName = entry.mood.trim()

            moodName.startsWith("Happy") ||
                    moodName.startsWith("Good")
        }

        return (positiveCount * 100) / entries.size
    }

    fun debugMoodValues(): List<String> {
        return moodRepository.getMoodHistory().map {
            it.mood
        }
    }

    fun getMoodInsights(): String {

        val totalEntries = getTotalEntries()

        if (totalEntries == 0) {
            return "Start recording your moods to discover your emotional patterns."
        }

        val mostFrequentMood = getMostFrequentMood()
        val positivePercentage = getPositiveMoodPercentage()

        val weeklyEntries =
            getWeeklyMoodDistribution().values.sum()

        return """
        • Your most frequently recorded mood is $mostFrequentMood.
        • You have recorded $weeklyEntries mood entries this week.
        • $positivePercentage% of your recorded moods are positive.
        • You have recorded $totalEntries moods in total.
    """.trimIndent()
    }

    fun getFilteredMoodHistory(days: Int?): List<MoodEntry> {

        val entries = moodRepository.getMoodHistory()

        // null means All Time
        if (days == null) {
            return entries
        }

        val calendar = java.util.Calendar.getInstance()

        // Include today in the selected date range
        calendar.add(
            java.util.Calendar.DAY_OF_YEAR,
            -(days - 1)
        )

        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)

        val startDate = calendar.time
        val now = java.util.Date()

        return entries.filter { entry ->
            val moodDate = moodRepository.getMoodDate(entry.date)

            moodDate != null &&
                    !moodDate.before(startDate) &&
                    !moodDate.after(now)
        }
    }


}