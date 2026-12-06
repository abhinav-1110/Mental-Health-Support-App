package com.example.mentalhealthsupportapp.ui.home

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BreathingRepository(context: Context) {

    private val sharedPreferences = context.getSharedPreferences(
        "BreathingData",
        Context.MODE_PRIVATE
    )

    fun saveSession(duration: Int, cycles: Int) {

        val entries = getSessions()

        val date = SimpleDateFormat(
            "dd MMM yyyy, hh:mm a",
            Locale.getDefault()
        ).format(Date())

        val newEntry = BreathingEntry(
            duration = duration,
            cycles = cycles,
            date = date
        )

        entries.add(0, newEntry)

        val jsonArray = JSONArray()

        entries.forEach { entry ->
            val jsonObject = JSONObject()

            jsonObject.put("duration", entry.duration)
            jsonObject.put("cycles", entry.cycles)
            jsonObject.put("date", entry.date)

            jsonArray.put(jsonObject)
        }

        sharedPreferences.edit()
            .putString("breathing_history", jsonArray.toString())
            .apply()
    }

    fun getSessions(): MutableList<BreathingEntry> {

        val entries = mutableListOf<BreathingEntry>()

        val jsonString = sharedPreferences.getString(
            "breathing_history",
            null
        ) ?: return entries

        val jsonArray = JSONArray(jsonString)

        for (i in 0 until jsonArray.length()) {

            val jsonObject = jsonArray.getJSONObject(i)

            entries.add(
                BreathingEntry(
                    duration = jsonObject.getInt("duration"),
                    cycles = jsonObject.getInt("cycles"),
                    date = jsonObject.getString("date")
                )
            )
        }

        return entries
    }
}
