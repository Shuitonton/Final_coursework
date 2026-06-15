package com.example.redbooklite

import android.app.Application
import com.example.redbooklite.data.local.NoteLocalStore
import com.example.redbooklite.data.remote.RetrofitClient
import com.example.redbooklite.data.repository.NoteRepository
import com.example.redbooklite.util.TokenManager

class RedBookApp : Application() {

    val store: NoteLocalStore by lazy { NoteLocalStore(this) }
    val repository: NoteRepository by lazy { NoteRepository(store) }

    companion object {
        lateinit var instance: RedBookApp
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        RetrofitClient.setTokenProvider { TokenManager.token }
    }
}
