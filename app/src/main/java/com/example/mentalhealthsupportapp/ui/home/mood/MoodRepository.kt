package com.example.mentalhealthsupportapp.ui.mood

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MoodRepository(context: Context) {

    private val preferences = context.getSharedPreferences(
        "MoodData",
        Context.MODE_PRIVATE
    )

    fun saveMood(mood: String, note: String) {

        val entries = getMoodHistory().toMutableList()

        val date = SimpleDateFormat(
            "dd MMM yyyy, hh:mm a",
            Locale.getDefault()
        ).format(Date())

        val newEntry = MoodEntry(
            mood = mood,
            note = note,
            date = date
        )

        entries.add(0, newEntry)

        val jsonArray = JSONArray()

        entries.forEach { entry ->
            val jsonObject = JSONObject()
            jsonObject.put("mood", entry.mood)
            jsonObject.put("note", entry.note)
            jsonObject.put("date", entry.date)

            jsonArray.put(jsonObject)
        }

        preferences.edit()
            .putString("mood_history", jsonArray.toString())
            .apply()
    }

    fun getMoodHistory(): List<MoodEntry> {

        val jsonString = preferences.getString(
            "mood_history",
            "[]"
        ) ?: "[]"

        val jsonArray = JSONArray(jsonString)
        val entries = mutableListOf<MoodEntry>()

        for (i in 0 until jsonArray.length()) {

            val jsonObject = jsonArray.getJSONObject(i)

            entries.add(
                MoodEntry(
                    mood = jsonObject.getString("mood"),
                    note = jsonObject.getString("note"),
                    date = jsonObject.getString("date")
                )
            )
        }

        return entries
    }
    fun getMoodDate(dateString: String): Date? {
        return try {
            SimpleDateFormat(
                "dd MMM yyyy, hh:mm a",
                Locale.getDefault()
            ).parse(dateString)
        } catch (e: Exception) {
            null
        }
    }
}

