package com.example.redbooklite.ui.feed

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.redbooklite.data.repository.NoteRepository
import com.example.redbooklite.model.Note
import kotlinx.coroutines.launch

class FeedViewModel(private val repository: NoteRepository) : ViewModel() {

    private val _uiState = MutableLiveData(FeedUiState())
    val uiState: LiveData<FeedUiState> = _uiState

    private val _filteredNotes = MutableLiveData<List<Note>>(emptyList())
    val filteredNotes: LiveData<List<Note>> = _filteredNotes

    private var currentCategory = "all"

    init { loadFeed() }

    fun loadFeed(category: String = "all") {
        currentCategory = category
        _uiState.value = _uiState.value!!.copy(isLoading = true, error = null)

        viewModelScope.launch {
            repository.fetchFeed(category).fold(
                onSuccess = { notes ->
                    _filteredNotes.value = notes
                    _uiState.value = FeedUiState(isLoading = false, isEmpty = notes.isEmpty())
                },
                onFailure = { e ->
                    val local = repository.getNotesByCategory(category)
                    _filteredNotes.value = local
                    _uiState.value = FeedUiState(
                        isLoading = false, isEmpty = local.isEmpty(),
                        error = e.message ?: "网络异常，已降级到本地数据"
                    )
                }
            )
        }
    }

    fun refresh() = loadFeed(currentCategory)

    fun toggleLike(note: Note) {
        viewModelScope.launch {
            if (note.isLiked) repository.unlike(note.id)
            else repository.like(note.id)
            // Refresh list
            loadFeed(currentCategory)
        }
    }
}

data class FeedUiState(
    val isLoading: Boolean = true,
    val isEmpty: Boolean = false,
    val error: String? = null
)

class FeedViewModelFactory(private val repository: NoteRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return FeedViewModel(repository) as T
    }
}
