package com.example.redbooklite.data.repository

import com.example.redbooklite.data.local.NoteLocalStore
import com.example.redbooklite.data.remote.*
import com.example.redbooklite.model.Note
import com.example.redbooklite.util.TokenManager
import kotlinx.coroutines.flow.StateFlow
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class NoteRepository(private val store: NoteLocalStore) {

    private val api = RetrofitClient.apiService

    // ── local queries ──
    fun getAllNotes(): StateFlow<List<Note>> = store.getAll()
    fun getNoteById(id: Long): Note? = store.getById(id)
    fun getNotesByCategory(category: String): List<Note> = store.getByCategory(category)
    fun getNotesByAuthor(authorName: String): List<Note> = store.getByAuthor(authorName)
    fun searchNotes(keyword: String): List<Note> = store.search(keyword)
    fun getMineNotes(): List<Note> = store.getMine()
    fun getLikedNotes(): List<Note> = store.getLiked()

    // ── auth ──
    suspend fun register(username: String, password: String): Result<AuthResponse> = runCatching {
        api.register(RegisterRequest(username, password))
    }

    suspend fun login(username: String, password: String): Result<AuthResponse> = runCatching {
        api.login(LoginRequest(username, password))
    }

    fun saveAuth(resp: AuthResponse) {
        TokenManager.token = resp.token
        TokenManager.userId = resp.id
        TokenManager.username = resp.username
        TokenManager.avatarUrl = resolveMediaUrl(resp.avatar_url)
    }

    fun logout() = TokenManager.clear()

    // ── feed ──
    suspend fun fetchFeed(category: String? = null): Result<List<Note>> = runCatching {
        api.getNotes(category.takeUnless { it == "all" }).map { it.toNote() }.also {
            store.setNotes(it)
        }
    }

    suspend fun fetchFeedByAuthor(authorName: String): Result<List<Note>> = runCatching {
        // V1 API doesn't have author filter; fetch all and filter locally
        api.getNotes(null).map { it.toNote() }.filter { it.authorName == authorName }
    }
    suspend fun fetchNoteDetail(id: Long): Result<Note> = runCatching {
        api.getNoteDetail(id).toNote()
    }

    // ── publish (multipart) ──
    suspend fun publish(
        title: String, content: String, category: String, coverFile: File
    ): Result<Note> = runCatching {
        val titleBody = title.toRequestBody("text/plain".toMediaTypeOrNull())
        val contentBody = content.toRequestBody("text/plain".toMediaTypeOrNull())
        val categoryBody = category.toRequestBody("text/plain".toMediaTypeOrNull())
        val coverPart = MultipartBody.Part.createFormData(
            "cover", coverFile.name,
            coverFile.asRequestBody("image/*".toMediaTypeOrNull())
        )
        api.publishNote(titleBody, contentBody, categoryBody, coverPart).toNote().also { store.addNote(it) }
    }

    // ── like / unlike ──
    suspend fun like(noteId: Long): Result<LikeResponse> = runCatching {
        val resp = api.likeNote(noteId)
        store.updateLikeState(noteId, resp.like_count, resp.is_liked)
        resp
    }

    suspend fun unlike(noteId: Long): Result<LikeResponse> = runCatching {
        val resp = api.unlikeNote(noteId)
        store.updateLikeState(noteId, resp.like_count, resp.is_liked)
        resp
    }

    // ── me ──
    suspend fun fetchProfile(): Result<UserProfileDto> = runCatching { api.getProfile() }

    suspend fun fetchMyNotes(): Result<List<Note>> = runCatching {
        api.getMyNotes().map { it.toNote().copy(isMine = true) }
    }

    suspend fun fetchLikedNotes(): Result<List<Note>> = runCatching {
        api.getLikedNotes().map { it.toNote() }
    }
}
