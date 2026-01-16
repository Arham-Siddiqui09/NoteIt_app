package com.example.noteit.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteit.data.NoteDatabase
import com.example.noteit.data.NoteEntity
import com.example.noteit.data.NoteRepository
import com.example.noteit.ui.screens.Note
import kotlinx.coroutines.launch
import java.util.UUID

class NoteViewModel : ViewModel() {



    var searchQuery = mutableStateOf("")
        private set
    val filteredNotes
        get() = if (searchQuery.value.isBlank()) {
            notes.value
        } else {
            notes.value.filter {
                it.title.contains(searchQuery.value, ignoreCase = true) ||
                        it.content.contains(searchQuery.value, ignoreCase = true)
            }
        }






    private val repository: NoteRepository

    var notes = mutableStateOf(listOf<Note>())
        private set

    init {
        val dao = NoteDatabase
            .getDatabase(com.example.noteit.NoteItApp.instance)
            .noteDao()

        repository = NoteRepository(dao)
        loadNotes()
    }

    private fun loadNotes() {
        viewModelScope.launch {
            notes.value = repository.getAllNotes().map { it.toNote() }
        }
    }

    fun getNoteById(id: String?): Note? {
        return notes.value.firstOrNull { it.id == id }
    }



    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }




    fun saveNote(id: String?, title: String, content: String) {
        val noteId = id ?: UUID.randomUUID().toString()

        viewModelScope.launch {
            repository.saveNote(
                NoteEntity(
                    id = noteId,
                    title = title,
                    content = content,
                    timestamp = System.currentTimeMillis(),
                    isPinned = false
                )
            )
            loadNotes()
        }
    }

    fun deleteNote(id: String?) {
        if (id == null) return
        val note = notes.value.firstOrNull { it.id == id } ?: return

        viewModelScope.launch {
            repository.deleteNote(note.toEntity())
            loadNotes()
        }
    }
}

/* ---------- MAPPERS ---------- */

private fun NoteEntity.toNote(): Note =
    Note(id, title, content, timestamp, isPinned)

private fun Note.toEntity(): NoteEntity =
    NoteEntity(id, title, content, timestamp, isPinned)
