package com.example.noteapp.ui

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.noteapp.R
import com.example.noteapp.data.Note
import com.example.noteapp.repository.NoteRepository
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var repository: NoteRepository
    private lateinit var adapter: NotesAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var fabAdd: View
    private lateinit var tvEmptyState: View
    private lateinit var tvDate: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        repository = NoteRepository(this)

        setupViews()
        loadNotes()
        updateDate()
    }

    override fun onResume() {
        super.onResume()
        loadNotes()
    }

    private fun setupViews() {
        recyclerView = findViewById(R.id.recyclerView)
        fabAdd = findViewById(R.id.fabAdd)
        tvEmptyState = findViewById(R.id.tvEmptyState)
        tvDate = findViewById(R.id.tvDate)

        adapter = NotesAdapter(
            notes = emptyList(),
            onItemClick = { note ->
                openAddEditActivity(note.id)
            },
            onDeleteClick = { note ->
                showDeleteConfirmation(note)
            }
        )

        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }

        fabAdd.setOnClickListener {
            openAddEditActivity()
        }

        findViewById<View>(R.id.btnSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    private fun updateDate() {
        val sdf = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
        tvDate.text = sdf.format(Date())
    }

    private fun loadNotes() {
        val notes = repository.getAllNotes()
        adapter.updateNotes(notes)

        if (notes.isEmpty()) {
            tvEmptyState.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            tvEmptyState.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }

    private fun openAddEditActivity(noteId: Long? = null) {
        val intent = Intent(this, AddEditActivity::class.java)
        noteId?.let {
            intent.putExtra(AddEditActivity.EXTRA_NOTE_ID, it)
        }
        startActivity(intent)
    }

    private fun showDeleteConfirmation(note: Note) {
        AlertDialog.Builder(this)
            .setTitle("Delete Note")
            .setMessage("Are you sure you want to delete this note?")
            .setPositiveButton("Delete") { _, _ ->
                repository.deleteNote(note.id)
                loadNotes()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}