package com.example.noteapp.util


import com.example.noteapp.data.Note
import org.json.JSONArray
import org.json.JSONObject

object JsonConverter {

    fun notesToJson(notes: List<Note>): String {
        val jsonArray = JSONArray()
        notes.forEach { note ->
            val jsonObject = JSONObject().apply {
                put("id", note.id)
                put("title", note.title)
                put("content", note.content)
                put("emotion", note.emotion)
                put("timestamp", note.timestamp)
            }
            jsonArray.put(jsonObject)
        }
        return jsonArray.toString()
    }

    fun jsonToNotes(json: String): List<Note> {
        val notes = mutableListOf<Note>()
        val jsonArray = JSONArray(json)

        for (i in 0 until jsonArray.length()) {
            val jsonObject = jsonArray.getJSONObject(i)
            val note = Note(
                id = jsonObject.getLong("id"),
                title = jsonObject.optString("title", ""),
                content = jsonObject.getString("content"),
                emotion = jsonObject.getInt("emotion"),
                timestamp = jsonObject.getLong("timestamp")
            )
            notes.add(note)
        }

        return notes
    }
}