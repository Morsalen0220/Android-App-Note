package com.example.noteapp.repository

import android.content.Context
import com.example.noteapp.data.DatabaseHelper
import com.example.noteapp.data.Note

class NoteRepository(context: Context) {
    private val dbHelper = DatabaseHelper(context.applicationContext)

    fun getAllNotes(): List<Note> {
        return dbHelper.getAllNotes()
    }

    fun getNoteById(id: Long): Note? {
        return dbHelper.getNoteById(id)
    }

    fun insertNote(note: Note): Long {
        return dbHelper.insertNote(note)
    }

    fun updateNote(note: Note): Boolean {
        return dbHelper.updateNote(note) > 0
    }

    fun deleteNote(id: Long): Boolean {
        return dbHelper.deleteNote(id) > 0
    }

    fun deleteAllNotes() {
        dbHelper.deleteAllNotes()
    }
}