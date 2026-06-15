package com.example.redbooklite.ui.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.redbooklite.data.repository.NoteRepository
import com.example.redbooklite.model.Note
import kotlinx.coroutines.launch

class DetailViewModel(
    private val repository: NoteRepository, private val noteId: Long
) : ViewModel() {

    private val _note = MutableLiveData<Note?>()
    val note: LiveData<Note?> = _note

    private val _likedNote = MutableLiveData<Note?>()
    val likedNote: LiveData<Note?> = _likedNote

    init { loadNote() }

    private fun loadNote() {
        viewModelScope.launch {
            repository.fetchNoteDetail(noteId).fold(
                onSuccess = { _note.value = it },
                onFailure = { _note.value = repository.getNoteById(noteId) }
            )
        }
    }

    fun toggleLike() {
        viewModelScope.launch {
            val current = _note.value ?: return@launch
            if (current.isLiked) repository.unlike(noteId)
            else repository.like(noteId)
            val updated = repository.getNoteById(noteId)
            _likedNote.value = updated
        }
    }
}

class DetailViewModelFactory(
    private val repository: NoteRepository, private val noteId: Long
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return DetailViewModel(repository, noteId) as T
    }
}
