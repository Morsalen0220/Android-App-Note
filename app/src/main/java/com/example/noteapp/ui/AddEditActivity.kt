package com.example.noteapp.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.noteapp.R
import com.example.noteapp.data.DatabaseHelper
import com.example.noteapp.data.Note

class AddEditActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private var noteId: Long = -1
    private var selectedEmotion: Int = Note.EMOTION_NEUTRAL

    private lateinit var etTitle: EditText
    private lateinit var etContent: EditText
    private lateinit var btnSave: Button
    private lateinit var btnBack: ImageButton

    companion object {
        const val EXTRA_NOTE_ID = "note_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit)

        dbHelper = DatabaseHelper(this)
        noteId = intent.getLongExtra(EXTRA_NOTE_ID, -1)

        setupViews()
        if (noteId != -1L) {
            loadNote()
        }
    }

    private fun setupViews() {
        etTitle = findViewById(R.id.etTitle)
        etContent = findViewById(R.id.etContent)
        btnSave = findViewById(R.id.btnSave)
        btnBack = findViewById(R.id.btnBack)

        btnBack.setOnClickListener { finish() }

        btnSave.setOnClickListener { saveNote() }

        val emotionButtons = mapOf(
            R.id.btnEmotionNeutral to Note.EMOTION_NEUTRAL,
            R.id.btnEmotionHappy to Note.EMOTION_HAPPY,
            R.id.btnEmotionSad to Note.EMOTION_SAD,
            R.id.btnEmotionAngry to Note.EMOTION_ANGRY,
            R.id.btnEmotionAnxious to Note.EMOTION_ANXIOUS
        )

        emotionButtons.forEach { (id, emotion) ->
            findViewById<TextView>(id).setOnClickListener {
                selectedEmotion = emotion
                updateEmotionSelection()
            }
        }
        updateEmotionSelection()
    }

    private fun updateEmotionSelection() {
        // Implementation for visual feedback (e.g., highlighting selected emoji)
    }

    private fun loadNote() {
        val note = dbHelper.getNoteById(noteId)
        note?.let {
            etTitle.setText(it.title)
            etContent.setText(it.content)
            selectedEmotion = it.emotion
            updateEmotionSelection()
        }
    }

    private fun saveNote() {
        val title = etTitle.text.toString().trim()
        val content = etContent.text.toString().trim()

        if (content.isEmpty()) {
            Toast.makeText(this, "Please write something", Toast.LENGTH_SHORT).show()
            return
        }

        val note = Note(
            id = if (noteId != -1L) noteId else 0,
            title = if (title.isEmpty()) "Untitled" else title,
            content = content,
            emotion = selectedEmotion,
            timestamp = System.currentTimeMillis()
        )

        if (noteId == -1L) {
            dbHelper.insertNote(note)
        } else {
            dbHelper.updateNote(note)
        }

        finish()
    }
}
