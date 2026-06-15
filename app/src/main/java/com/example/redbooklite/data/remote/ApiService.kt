package com.example.redbooklite.data.remote

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // Auth
    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    // Notes
    @GET("api/notes")
    suspend fun getNotes(
        @Query("category") category: String? = null
    ): List<NoteDto>

    @GET("api/notes/{id}")
    suspend fun getNoteDetail(@Path("id") id: Long): NoteDto

    @Multipart
    @POST("api/notes")
    suspend fun publishNote(
        @Part("title") title: RequestBody,
        @Part("content") content: RequestBody,
        @Part("category") category: RequestBody,
        @Part cover: MultipartBody.Part
    ): NoteDto

    // Like
    @POST("api/notes/{id}/like")
    suspend fun likeNote(@Path("id") id: Long): LikeResponse

    @DELETE("api/notes/{id}/like")
    suspend fun unlikeNote(@Path("id") id: Long): LikeResponse

    // Me
    @GET("api/me")
    suspend fun getProfile(): UserProfileDto

    @GET("api/me/notes")
    suspend fun getMyNotes(): List<NoteDto>

    @GET("api/me/liked-notes")
    suspend fun getLikedNotes(): List<NoteDto>
}
