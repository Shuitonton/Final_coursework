package com.example.redbooklite.model

data class Note(
    val id: Long = 0,
    val title: String = "",
    val content: String = "",
    val coverUrl: String = "",
    val coverAspectRatio: Float = 0.75f,
    val category: String = "travel",
    val authorId: Long = 0,
    val authorName: String = "",
    val authorAvatar: String = "",
    var likeCount: Int = 0,
    var isLiked: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val isMine: Boolean = false  // derived: authorId == currentUserId
)
