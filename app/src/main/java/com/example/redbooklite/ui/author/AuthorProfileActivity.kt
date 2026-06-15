package com.example.redbooklite.ui.author

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.example.redbooklite.RedBookApp
import com.example.redbooklite.databinding.ActivityAuthorProfileBinding
import com.example.redbooklite.ui.feed.NoteAdapter
import com.example.redbooklite.ui.detail.DetailActivity
import kotlinx.coroutines.launch

class AuthorProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthorProfileBinding
    private lateinit var adapter: NoteAdapter
    private var authorName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthorProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        authorName = intent.getStringExtra(EXTRA_AUTHOR) ?: run { finish(); return }
        binding.tvAuthorTitle.text = "${authorName}的笔记"

        adapter = NoteAdapter(
            onItemClick = { note -> DetailActivity.start(this, note.id) },
            onLikeClick = { }
        )

        binding.rvAuthor.layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        binding.rvAuthor.adapter = adapter
        binding.ivBack.setOnClickListener { finish() }
        binding.swipeRefresh.setOnRefreshListener { load() }
        load()
    }

    private fun load() {
        val repository = RedBookApp.instance.repository
        lifecycleScope.launch {
            binding.swipeRefresh.isRefreshing = true
            repository.fetchFeedByAuthor(authorName).fold(
                onSuccess = { adapter.submitList(it) },
                onFailure = { e ->
                    val local = repository.getNotesByAuthor(authorName)
                    adapter.submitList(local)
                    if (local.isEmpty()) Toast.makeText(this@AuthorProfileActivity, e.message, Toast.LENGTH_SHORT).show()
                }
            )
            binding.swipeRefresh.isRefreshing = false
        }
    }

    companion object {
        private const val EXTRA_AUTHOR = "author_name"
        fun start(context: Context, author: String) {
            context.startActivity(Intent(context, AuthorProfileActivity::class.java).apply {
                putExtra(EXTRA_AUTHOR, author)
            })
        }
    }
}
