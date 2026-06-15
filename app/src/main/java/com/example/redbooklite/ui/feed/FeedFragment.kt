package com.example.redbooklite.ui.feed

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.example.redbooklite.R
import com.example.redbooklite.RedBookApp
import com.example.redbooklite.databinding.FragmentFeedBinding
import com.example.redbooklite.ui.detail.DetailActivity

class FeedFragment : Fragment() {

    private var _binding: FragmentFeedBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: FeedViewModel
    private lateinit var adapter: NoteAdapter

    private val categories = listOf(
        "all" to "全部", "travel" to "旅行", "fashion" to "穿搭",
        "fitness" to "健身", "food" to "美食", "study" to "学习"
    )

    private val chipViews = mutableListOf<TextView>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFeedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val repository = RedBookApp.instance.repository
        viewModel = ViewModelProvider(this, FeedViewModelFactory(repository))[FeedViewModel::class.java]

        adapter = NoteAdapter(
            onItemClick = { note -> DetailActivity.start(requireContext(), note.id) },
            onLikeClick = { note -> viewModel.toggleLike(note) }
        )

        binding.rvFeed.layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        binding.rvFeed.adapter = adapter

        // Build styled text chips
        val activeColor = ContextCompat.getColor(requireContext(), R.color.red_primary)
        val inactiveColor = ContextCompat.getColor(requireContext(), R.color.text_secondary)

        categories.forEachIndexed { index, (key, label) ->
            val chip = TextView(requireContext()).apply {
                text = label
                textSize = 14f
                setPadding(0, 8, 0, 12)
                setTextColor(if (index == 0) activeColor else inactiveColor)
                paintFlags = if (index == 0) paintFlags or android.graphics.Paint.FAKE_BOLD_TEXT_FLAG
                             else paintFlags and android.graphics.Paint.FAKE_BOLD_TEXT_FLAG.inv()
                setOnClickListener {
                    viewModel.loadFeed(key)
                    updateChipStyle(key, activeColor, inactiveColor)
                }
            }
            val params = ViewGroup.MarginLayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { marginEnd = 24 }
            binding.chipGroup.addView(chip, params)
            chipViews.add(chip)
        }

        binding.swipeRefresh.setOnRefreshListener { viewModel.refresh() }
        binding.btnRetry.setOnClickListener { viewModel.refresh() }

        viewModel.filteredNotes.observe(viewLifecycleOwner) { notes -> adapter.submitList(notes) }

        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            binding.progressLoading.visibility = if (state.isLoading) View.VISIBLE else View.GONE
            binding.swipeRefresh.isRefreshing = false
            binding.tvError.visibility = if (state.error != null) View.VISIBLE else View.GONE
            state.error?.let { binding.tvError.text = it }
            val showEmpty = state.isEmpty && !state.isLoading
            binding.layoutEmpty.visibility = if (showEmpty) View.VISIBLE else View.GONE
            binding.btnRetry.visibility = if (state.error != null) View.VISIBLE else View.GONE
        }
    }

    private fun updateChipStyle(selectedKey: String, activeColor: Int, inactiveColor: Int) {
        chipViews.forEachIndexed { index, chip ->
            val (key, _) = categories[index]
            if (key == selectedKey) {
                chip.setTextColor(activeColor)
                chip.paintFlags = chip.paintFlags or android.graphics.Paint.FAKE_BOLD_TEXT_FLAG
            } else {
                chip.setTextColor(inactiveColor)
                chip.paintFlags = chip.paintFlags and android.graphics.Paint.FAKE_BOLD_TEXT_FLAG.inv()
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
