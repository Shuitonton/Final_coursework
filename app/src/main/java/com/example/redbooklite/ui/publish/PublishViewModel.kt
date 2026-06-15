package com.example.redbooklite.ui.publish

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.redbooklite.data.repository.NoteRepository
import kotlinx.coroutines.launch
import java.io.File

class PublishViewModel(private val repository: NoteRepository) : ViewModel() {

    fun publish(title: String, body: String, category: String, coverFile: File) {
        viewModelScope.launch {
            repository.publish(title, body, category, coverFile)
        }
    }
}

class PublishViewModelFactory(private val repository: NoteRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return PublishViewModel(repository) as T
    }
}
