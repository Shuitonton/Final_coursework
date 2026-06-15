package com.example.redbooklite.ui.search

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.example.redbooklite.RedBookApp
import com.example.redbooklite.databinding.ActivitySearchBinding
import com.example.redbooklite.ui.feed.NoteAdapter
import com.example.redbooklite.ui.detail.DetailActivity

class SearchActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchBinding
    private lateinit var adapter: NoteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        adapter = NoteAdapter(
            onItemClick = { note -> DetailActivity.start(this, note.id) },
            onLikeClick = { }
        )

        binding.rvSearchResult.layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        binding.rvSearchResult.adapter = adapter

        binding.btnSearch.setOnClickListener { performSearch() }
        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) { performSearch(); true } else false
        }
    }

    private fun performSearch() {
        val keyword = binding.etSearch.text.toString().trim()
        if (keyword.isEmpty()) return
        val results = RedBookApp.instance.repository.searchNotes(keyword)
        binding.tvSearchEmpty.visibility = View.GONE
        binding.rvSearchResult.visibility = View.VISIBLE
        adapter.submitList(results)
        if (results.isEmpty()) {
            binding.tvSearchEmpty.text = "未找到「$keyword」相关笔记"
            binding.tvSearchEmpty.visibility = View.VISIBLE
            binding.rvSearchResult.visibility = View.GONE
        }
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }

    companion object {
        fun start(context: Context) { context.startActivity(Intent(context, SearchActivity::class.java)) }
    }
}
