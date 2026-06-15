package com.example.redbooklite.data.remote

import com.example.redbooklite.util.TokenManager
import com.google.gson.Gson
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    const val BASE_URL = "http://47.103.206.81:8000/"

    // 设为 true 启用 Mock 拦截器（服务器不可用时）
    var useMock = true

    private var tokenProvider: (() -> String?)? = null

    fun setTokenProvider(provider: () -> String?) {
        tokenProvider = provider
    }

    // ── Mock 数据 ──
    private val gson = Gson()

    private val mockAuthor = AuthorDto(id = 1, username = "旅行阿杰", avatar_url = "/static/avatars/default.png")

    private val mockNotes: List<NoteDto> = listOf(
        NoteDto(id = 1, title = "外滩打卡！和好友的魔都夏日", content = "陆家嘴天际线太绝了，傍晚的灯光秀更是震撼。沿着外滩走了一圈，江风吹得特别舒服。", cover_url = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=400&h=533&fit=crop", cover_aspect_ratio = 0.75f, category = "travel", author = mockAuthor, like_count = 328, is_liked = false, created_at = 1717234567890),
        NoteDto(id = 2, title = "周末Brunch | 牛油果吐司", content = "做了超简单的牛油果吐司，配上一杯美式，周末就这么完美。", cover_url = "https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=400&h=533&fit=crop", cover_aspect_ratio = 0.75f, category = "food", author = AuthorDto(id = 2, username = "美食猎人", avatar_url = "/static/avatars/default.png"), like_count = 156, is_liked = true, created_at = 1717233567890),
        NoteDto(id = 3, title = "今日穿搭 | 秋日卡其风", content = "卡其色风衣 + 白色针织衫 + 直筒牛仔裤，秋天最舒服的搭配就是它了。", cover_url = "https://images.unsplash.com/photo-1445205170230-053b83016050?w=400&h=533&fit=crop", cover_aspect_ratio = 0.75f, category = "fashion", author = AuthorDto(id = 3, username = "穿搭博主Amber", avatar_url = "/static/avatars/default.png"), like_count = 256, is_liked = false, created_at = 1717232567890),
        NoteDto(id = 4, title = "健身房打卡 Day30", content = "坚持健身一个月了，从最开始只能跑1公里到现在轻松5公里，体重减了8公斤！", cover_url = "https://images.unsplash.com/photo-1571019613454-1cb2f99b2d8b?w=400&h=533&fit=crop", cover_aspect_ratio = 0.75f, category = "fitness", author = AuthorDto(id = 4, username = "健身小白逆袭中", avatar_url = "/static/avatars/default.png"), like_count = 432, is_liked = true, created_at = 1717231567890),
        NoteDto(id = 5, title = "深夜厨房：番茄意面", content = "半夜饿了，用冰箱里仅剩的番茄、大蒜和意面做了份简单又美味的宵夜。秘密是多放黑胡椒和帕玛森芝士。", cover_url = "https://images.unsplash.com/photo-1473093295043-cdd812d0e601?w=400&h=533&fit=crop", cover_aspect_ratio = 0.75f, category = "food", author = AuthorDto(id = 5, username = "深夜食堂主厨", avatar_url = "/static/avatars/default.png"), like_count = 167, is_liked = false, created_at = 1717230567890),
        NoteDto(id = 6, title = "山间徒步日记", content = "从清晨出发，穿过竹林和小溪，最终在日落前登顶。山顶的风景让一切疲惫都值得了。", cover_url = "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=400&h=533&fit=crop", cover_aspect_ratio = 0.75f, category = "travel", author = AuthorDto(id = 6, username = "户外达人Leo", avatar_url = "/static/avatars/default.png"), like_count = 203, is_liked = false, created_at = 1717229567890),
        NoteDto(id = 7, title = "一束花的仪式感", content = "路过花店买了一束洋甘菊，插在窗边的玻璃瓶里。阳光透过花瓣，整个房间都温柔了起来。", cover_url = "https://images.unsplash.com/photo-1490750967868-88aa4f44baee?w=400&h=533&fit=crop", cover_aspect_ratio = 0.75f, category = "fashion", author = AuthorDto(id = 7, username = "花艺师小雨", avatar_url = "/static/avatars/default.png"), like_count = 89, is_liked = false, created_at = 1717228567890),
        NoteDto(id = 8, title = "老街的记忆", content = "青石板路，斑驳的墙壁，老奶奶坐在门口摇着蒲扇。这条老街承载了几代人的回忆。", cover_url = "https://images.unsplash.com/photo-1449824913935-59a10b8d2000?w=400&h=533&fit=crop", cover_aspect_ratio = 0.75f, category = "travel", author = AuthorDto(id = 8, username = "城市漫游者", avatar_url = "/static/avatars/default.png"), like_count = 145, is_liked = false, created_at = 1717227567890),
        NoteDto(id = 9, title = "云朵收藏家", content = "今天下午的云特别好看，像一团团棉花糖飘在蓝天上。用手机随手拍了几张，分享给你们。", cover_url = "https://images.unsplash.com/photo-1534088568595-a066f410bcda?w=400&h=533&fit=crop", cover_aspect_ratio = 0.75f, category = "travel", author = mockAuthor, like_count = 312, is_liked = true, created_at = 1717226567890),
        NoteDto(id = 10, title = "新手养猫指南", content = "接回小猫咪之前，猫砂盆、猫抓板、猫粮、食碗水碗、指甲剪都要提前准备好。", cover_url = "https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?w=400&h=533&fit=crop", cover_aspect_ratio = 0.75f, category = "travel", author = AuthorDto(id = 9, username = "铲屎官小陈", avatar_url = "/static/avatars/default.png"), like_count = 345, is_liked = false, created_at = 1717225567890),
        NoteDto(id = 11, title = "高效学习法 | 番茄工作法", content = "25分钟专注 + 5分钟休息，今天用这个方法刷了3小时算法题，效率翻倍！", cover_url = "https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=400&h=533&fit=crop", cover_aspect_ratio = 0.75f, category = "study", author = AuthorDto(id = 10, username = "学霸小王", avatar_url = "/static/avatars/default.png"), like_count = 198, is_liked = false, created_at = 1717224567890),
        NoteDto(id = 12, title = "海边日出", content = "凌晨四点半起床，驱车一小时到海边。当太阳从海平面升起的那一刻，所有的困意都消失了。", cover_url = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=400&h=533&fit=crop", cover_aspect_ratio = 0.75f, category = "travel", author = mockAuthor, like_count = 189, is_liked = false, created_at = 1717223567890),
    )

    // ── Mock 拦截器 ──
    private val mockInterceptor = Interceptor { chain ->
        val request = chain.request()
        val path = request.url.encodedPath
        val method = request.method

        val mockJson = when {
            // 登录 / 注册
            path == "/api/auth/login" || path == "/api/auth/register" -> {
                """{"id":1,"username":"xiaohong","avatar_url":"/static/avatars/default.png","token":"mock_token_abc123"}"""
            }
            // Feed 列表
            path == "/api/notes" && method == "GET" -> {
                val category = request.url.queryParameter("category")
                val filtered = if (category.isNullOrEmpty() || category == "all") mockNotes
                else mockNotes.filter { it.category == category }
                gson.toJson(filtered)
            }
            // 笔记详情  /api/notes/{id}
            path.matches(Regex("/api/notes/\\d+")) && method == "GET" -> {
                val id = path.substringAfterLast("/").toLongOrNull()
                val note = mockNotes.find { it.id == id } ?: mockNotes.first()
                gson.toJson(note)
            }
            // 发布笔记
            path == "/api/notes" && method == "POST" -> {
                """{"id":99,"title":"新笔记","content":"Mock发布的内容","cover_url":"https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=400&h=533&fit=crop","cover_aspect_ratio":0.75,"category":"travel","author":{"id":1,"username":"我","avatar_url":"/static/avatars/default.png"},"like_count":0,"is_liked":false,"created_at":1717299999999}"""
            }
            // 点赞
            path.matches(Regex("/api/notes/\\d+/like")) && method == "POST" -> {
                val id = path.split("/")[3].toLongOrNull()
                val note = mockNotes.find { it.id == id } ?: mockNotes.first()
                """{"note_id":$id,"like_count":${note.like_count + 1},"is_liked":true}"""
            }
            // 取消点赞
            path.matches(Regex("/api/notes/\\d+/like")) && method == "DELETE" -> {
                val id = path.split("/")[3].toLongOrNull()
                val note = mockNotes.find { it.id == id } ?: mockNotes.first()
                """{"note_id":$id,"like_count":${note.like_count - 1},"is_liked":false}"""
            }
            // 我的 Profile
            path == "/api/me" -> {
                """{"id":1,"username":"xiaohong","avatar_url":"/static/avatars/default.png","note_count":3,"like_received_count":45}"""
            }
            // 我发布的笔记
            path == "/api/me/notes" -> {
                gson.toJson(mockNotes.filter { it.author?.username == "旅行阿杰" })
            }
            // 我赞过的笔记
            path == "/api/me/liked-notes" -> {
                gson.toJson(mockNotes.filter { it.is_liked })
            }
            else -> null
        }

        if (mockJson != null) {
            val responseBody = mockJson.toResponseBody("application/json".toMediaTypeOrNull())
            return@Interceptor Response.Builder()
                .code(200)
                .message("OK (Mock)")
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .body(responseBody)
                .build()
        }

        chain.proceed(request)
    }

    // ── OkHttp & Retrofit ──
    private val authInterceptor = Interceptor { chain ->
        val original = chain.request()
        val token = tokenProvider?.invoke()
        val request = if (!token.isNullOrEmpty()) {
            original.newBuilder().header("Authorization", "Bearer $token").build()
        } else original
        chain.proceed(request)
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .apply { if (useMock) addInterceptor(mockInterceptor) }
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
