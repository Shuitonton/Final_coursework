package com.example.redbooklite.ui.market

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.redbooklite.data.repository.NoteRepository
import com.example.redbooklite.model.Note
import kotlinx.coroutines.launch

class MarketViewModel(private val repository: NoteRepository) : ViewModel() {

    private val _filteredNotes = MutableLiveData<List<Note>>(emptyList())
    val filteredNotes: LiveData<List<Note>> = _filteredNotes

    fun filter(category: String) {
        viewModelScope.launch {
            repository.fetchFeed(category).fold(
                onSuccess = { _filteredNotes.value = it },
                onFailure = { _filteredNotes.value = repository.getNotesByCategory(category) }
            )
        }
    }

    fun toggleLike(note: Note) {
        viewModelScope.launch {
            if (note.isLiked) repository.unlike(note.id)
            else repository.like(note.id)
            val current = _filteredNotes.value ?: return@launch
            filter(if (current.isNotEmpty()) current.first().category else "all")
        }
    }
}

class MarketViewModelFactory(private val repository: NoteRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return MarketViewModel(repository) as T
    }
}
