package com.example.redbooklite.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.redbooklite.data.repository.NoteRepository
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: NoteRepository) : ViewModel() {

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _navigateHome = MutableLiveData(false)
    val navigateHome: LiveData<Boolean> = _navigateHome

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun login(username: String, password: String) {
        _loading.value = true
        viewModelScope.launch {
            repository.login(username, password).fold(
                onSuccess = {
                    repository.saveAuth(it)
                    _navigateHome.value = true
                },
                onFailure = { _error.value = it.message ?: "登录失败" }
            )
            _loading.value = false
        }
    }

    fun register(username: String, password: String) {
        _loading.value = true
        viewModelScope.launch {
            repository.register(username, password).fold(
                onSuccess = {
                    repository.saveAuth(it)
                    _navigateHome.value = true
                },
                onFailure = { _error.value = it.message ?: "注册失败" }
            )
            _loading.value = false
        }
    }
}

class AuthViewModelFactory(private val repository: NoteRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return AuthViewModel(repository) as T
    }
}
