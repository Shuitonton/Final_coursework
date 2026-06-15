package com.example.redbooklite.data.local

import android.content.Context
import com.example.redbooklite.model.Note
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class NoteLocalStore(context: Context) {

    private val gson = Gson()
    private val jsonFile: File = File(context.filesDir, "notes.json")
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _notes = MutableStateFlow<List<Note>>(emptyList())
    val notes: StateFlow<List<Note>> = _notes.asStateFlow()

    init { loadFromFile() }

    private fun loadFromFile() {
        scope.launch {
            try {
                if (jsonFile.exists()) {
                    val json = jsonFile.readText()
                    val type = object : TypeToken<List<Note>>() {}.type
                    _notes.value = gson.fromJson(json, type) ?: emptyList()
                }
            } catch (_: Exception) { }
        }
    }

    private fun saveToFile(list: List<Note>) {
        try { jsonFile.writeText(gson.toJson(list)); _notes.value = list }
        catch (_: Exception) { }
    }

    fun setNotes(list: List<Note>) { saveToFile(list) }

    fun getAll(): StateFlow<List<Note>> = notes

    fun getById(id: Long): Note? = _notes.value.find { it.id == id }

    fun getByAuthor(authorName: String): List<Note> = _notes.value.filter { it.authorName == authorName }

    fun getByCategory(category: String): List<Note> =
        if (category == "all") _notes.value else _notes.value.filter { it.category == category }

    fun search(keyword: String): List<Note> =
        _notes.value.filter { it.title.contains(keyword, ignoreCase = true) }

    fun getMine(): List<Note> = _notes.value.filter { it.isMine }

    fun getLiked(): List<Note> = _notes.value.filter { it.isLiked }

    fun updateLikeState(noteId: Long, likeCount: Int, isLiked: Boolean) {
        _notes.value = _notes.value.map { if (it.id == noteId) it.copy(likeCount = likeCount, isLiked = isLiked) else it }
    }

    fun addNote(note: Note) {
        _notes.value = listOf(note) + _notes.value
    }
}
