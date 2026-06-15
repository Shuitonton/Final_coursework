package com.example.redbooklite.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.redbooklite.data.repository.NoteRepository
import com.example.redbooklite.model.Note
import kotlinx.coroutines.launch

data class ProfileInfo(
    val noteCount: Int = 0,
    val likeReceived: Int = 0
)

class ProfileViewModel(private val repository: NoteRepository) : ViewModel() {

    private val _profile = MutableLiveData(ProfileInfo())
    val profile: LiveData<ProfileInfo> = _profile

    private val _myNotes = MutableLiveData<List<Note>>(emptyList())
    val myNotes: LiveData<List<Note>> = _myNotes

    private val _likedNotes = MutableLiveData<List<Note>>(emptyList())
    val likedNotes: LiveData<List<Note>> = _likedNotes

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _loggedOut = MutableLiveData<Unit>()
    val loggedOut: LiveData<Unit> = _loggedOut

    init { loadAll() }

    fun loadAll() {
        _loading.value = true
        viewModelScope.launch {
            // Profile info
            repository.fetchProfile().fold(
                onSuccess = { _profile.value = ProfileInfo(it.note_count, it.like_received_count) },
                onFailure = { _profile.value = ProfileInfo(0, 0) }
            )
            // My notes
            repository.fetchMyNotes().fold(
                onSuccess = { _myNotes.value = it },
                onFailure = { _myNotes.value = repository.getMineNotes() }
            )
            // Liked notes
            repository.fetchLikedNotes().fold(
                onSuccess = { _likedNotes.value = it },
                onFailure = { _likedNotes.value = repository.getLikedNotes() }
            )
            _loading.value = false
        }
    }

    fun toggleLike(note: Note) {
        viewModelScope.launch {
            if (note.isLiked) repository.unlike(note.id)
            else repository.like(note.id)
            loadAll()
        }
    }

    fun logout() {
        repository.logout()
        _loggedOut.value = Unit
    }
}

class ProfileViewModelFactory(private val repository: NoteRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return ProfileViewModel(repository) as T
    }
}
