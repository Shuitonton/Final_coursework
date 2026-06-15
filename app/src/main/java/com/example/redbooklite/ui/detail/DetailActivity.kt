package com.example.redbooklite.ui.detail

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import coil.load
import com.example.redbooklite.R
import com.example.redbooklite.RedBookApp
import com.example.redbooklite.databinding.ActivityDetailBinding
import com.example.redbooklite.model.Note
import com.example.redbooklite.ui.author.AuthorProfileActivity

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private lateinit var viewModel: DetailViewModel
    private var noteId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 隐藏系统标题栏，用自定义悬浮返回按钮
        supportActionBar?.hide()

        noteId = intent.getLongExtra(EXTRA_NOTE_ID, 0)
        if (noteId == 0L) { finish(); return }

        val repository = RedBookApp.instance.repository
        viewModel = ViewModelProvider(this, DetailViewModelFactory(repository, noteId))[DetailViewModel::class.java]

        viewModel.note.observe(this) { note -> note?.let { bindNote(it) } }
        viewModel.likedNote.observe(this) { note -> note?.let { bindNote(it) } }

        binding.btnBack.setOnClickListener { finish() }
        binding.btnLike.setOnClickListener { viewModel.toggleLike() }
        binding.tvDetailAuthor.setOnClickListener { goToAuthor() }
        binding.ivDetailAvatar.setOnClickListener { goToAuthor() }
    }

    private fun bindNote(note: Note) {
        binding.ivDetailCover.load(note.coverUrl) { crossfade(true); placeholder(R.color.divider_light) }
        binding.tvDetailTitle.text = note.title
        binding.tvDetailAuthor.text = note.authorName.ifEmpty { "匿名" }
        binding.tvDetailBody.text = note.content
        binding.tvDetailLikeCount.text = note.likeCount.toString()

        if (note.authorAvatar.isNotEmpty()) {
            binding.ivDetailAvatar.load(note.authorAvatar) { crossfade(true) }
        }

        binding.ivDetailLike.setImageResource(if (note.isLiked) R.drawable.ic_like_filled else R.drawable.ic_like)
        binding.tvDetailLikeCount.setTextColor(
            ContextCompat.getColor(this, if (note.isLiked) R.color.red_primary else R.color.text_secondary)
        )
    }

    private fun goToAuthor() {
        val author = viewModel.note.value?.authorName ?: return
        if (author != "我" && author.isNotEmpty()) AuthorProfileActivity.start(this, author)
    }

    companion object {
        private const val EXTRA_NOTE_ID = "note_id"
        fun start(context: Context, noteId: Long) {
            context.startActivity(Intent(context, DetailActivity::class.java).apply {
                putExtra(EXTRA_NOTE_ID, noteId)
            })
        }
    }
}
