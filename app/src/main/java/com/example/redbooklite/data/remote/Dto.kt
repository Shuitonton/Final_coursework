package com.example.redbooklite.data.remote

data class RegisterRequest(val username: String, val password: String)
data class LoginRequest(val username: String, val password: String)

data class AuthResponse(
    val id: Long = 0,
    val username: String = "",
    val avatar_url: String = "",
    val token: String = ""
)

data class AuthorDto(
    val id: Long = 0,
    val username: String = "",
    val avatar_url: String = ""
)

data class NoteDto(
    val id: Long = 0,
    val title: String = "",
    val content: String = "",
    val cover_url: String = "",
    val cover_aspect_ratio: Float = 0.75f,
    val category: String = "travel",
    val author: AuthorDto? = null,
    val like_count: Int = 0,
    val is_liked: Boolean = false,
    val created_at: Long = 0
)

data class LikeResponse(
    val note_id: Long = 0,
    val like_count: Int = 0,
    val is_liked: Boolean = false
)

data class UserProfileDto(
    val id: Long = 0,
    val username: String = "",
    val avatar_url: String = "",
    val note_count: Int = 0,
    val like_received_count: Int = 0
)

fun resolveMediaUrl(relativePath: String?): String {
    if (relativePath.isNullOrEmpty()) return ""
    return if (relativePath.startsWith("http")) relativePath
    else "${RetrofitClient.BASE_URL.removeSuffix("/")}$relativePath"
}

fun NoteDto.toNote(): com.example.redbooklite.model.Note = com.example.redbooklite.model.Note(
    id = id,
    title = title,
    content = content,
    coverUrl = resolveMediaUrl(cover_url),
    coverAspectRatio = cover_aspect_ratio,
    category = category,
    authorId = author?.id ?: 0,
    authorName = author?.username ?: "匿名",
    authorAvatar = resolveMediaUrl(author?.avatar_url),
    likeCount = like_count,
    isLiked = is_liked,
    createdAt = created_at
)
