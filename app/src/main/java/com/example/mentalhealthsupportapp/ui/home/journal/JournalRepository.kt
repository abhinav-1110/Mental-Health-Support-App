package com.example.mentalhealthsupportapp.ui.journal

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class JournalRepository(context: Context) {

    private val sharedPreferences = context.getSharedPreferences(
        "JournalData",
        Context.MODE_PRIVATE
    )

    fun saveEntry(title: String, content: String) {

        val entries = getEntries()

        val date = SimpleDateFormat(
            "dd MMM yyyy, hh:mm a",
            Locale.getDefault()
        ).format(Date())

        val newEntry = JournalEntry(
            title = title,
            content = content,
            date = date
        )

        entries.add(0, newEntry)

        val jsonArray = JSONArray()

        for (entry in entries) {
            val jsonObject = JSONObject()
            jsonObject.put("title", entry.title)
            jsonObject.put("content", entry.content)
            jsonObject.put("date", entry.date)

            jsonArray.put(jsonObject)
        }

        sharedPreferences.edit()
            .putString("journal_entries", jsonArray.toString())
            .apply()
    }

    fun getEntries(): MutableList<JournalEntry> {

        val entries = mutableListOf<JournalEntry>()

        val jsonString = sharedPreferences.getString(
            "journal_entries",
            null
        ) ?: return entries

        val jsonArray = JSONArray(jsonString)

        for (i in 0 until jsonArray.length()) {

            val jsonObject = jsonArray.getJSONObject(i)

            entries.add(
                JournalEntry(
                    title = jsonObject.getString("title"),
                    content = jsonObject.getString("content"),
                    date = jsonObject.getString("date")
                )
            )
        }

        return entries
    }
}
