package com.example.noteapp.ui

import android.os.Bundle
import android.view.View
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
    private lateinit var btnSave: View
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

        val emotionButtons = listOf(
            R.id.btnEmotionNeutral,
            R.id.btnEmotionHappy,
            R.id.btnEmotionSad,
            R.id.btnEmotionAngry,
            R.id.btnEmotionAnxious
        )

        emotionButtons.forEach { id ->
            findViewById<TextView>(id).setOnClickListener { view ->
                selectedEmotion = when (id) {
                    R.id.btnEmotionHappy -> Note.EMOTION_HAPPY
                    R.id.btnEmotionSad -> Note.EMOTION_SAD
                    R.id.btnEmotionAngry -> Note.EMOTION_ANGRY
                    R.id.btnEmotionAnxious -> Note.EMOTION_ANXIOUS
                    else -> Note.EMOTION_NEUTRAL
                }
                updateEmotionSelection()
            }
        }
        updateEmotionSelection()
    }

    private fun updateEmotionSelection() {
        val emotionButtons = mapOf(
            Note.EMOTION_NEUTRAL to R.id.btnEmotionNeutral,
            Note.EMOTION_HAPPY to R.id.btnEmotionHappy,
            Note.EMOTION_SAD to R.id.btnEmotionSad,
            Note.EMOTION_ANGRY to R.id.btnEmotionAngry,
            Note.EMOTION_ANXIOUS to R.id.btnEmotionAnxious
        )

        emotionButtons.forEach { (emotion, id) ->
            findViewById<TextView>(id).isSelected = (emotion == selectedEmotion)
        }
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