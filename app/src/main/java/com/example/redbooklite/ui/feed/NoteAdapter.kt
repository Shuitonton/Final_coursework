package com.example.redbooklite.ui.feed

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.redbooklite.R
import com.example.redbooklite.databinding.ItemNoteBinding
import com.example.redbooklite.model.Note

class NoteAdapter(
    private val onItemClick: (Note) -> Unit,
    private val onLikeClick: (Note) -> Unit
) : ListAdapter<Note, NoteAdapter.ViewHolder>(NoteDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemNoteBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(note: Note) {
            binding.ivCover.load(note.coverUrl) {
                crossfade(true)
                placeholder(R.color.divider_light)
            }
            binding.tvTitle.text = note.title
            binding.tvAuthor.text = note.authorName.ifEmpty { "匿名" }
            binding.tvLikeCount.text = note.likeCount.toString()

            if (note.authorAvatar.isNotEmpty()) {
                binding.ivAuthorAvatar.load(note.authorAvatar) {
                    crossfade(true)
                    placeholder(R.drawable.ic_launcher_foreground)
                }
            }

            binding.ivLike.setImageResource(
                if (note.isLiked) R.drawable.ic_like_filled else R.drawable.ic_like
            )

            binding.root.setOnClickListener { onItemClick(note) }
            binding.ivLike.setOnClickListener { onLikeClick(note) }
        }
    }

    private class NoteDiffCallback : DiffUtil.ItemCallback<Note>() {
        override fun areItemsTheSame(oldItem: Note, newItem: Note): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Note, newItem: Note): Boolean = oldItem == newItem
    }
}
