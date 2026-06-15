package com.example.redbooklite.ui.market

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.example.redbooklite.RedBookApp
import com.example.redbooklite.databinding.FragmentMarketBinding
import com.example.redbooklite.ui.feed.NoteAdapter
import com.example.redbooklite.ui.detail.DetailActivity

class MarketFragment : Fragment() {

    private var _binding: FragmentMarketBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: MarketViewModel
    private lateinit var adapter: NoteAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMarketBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val repository = RedBookApp.instance.repository
        viewModel = ViewModelProvider(this, MarketViewModelFactory(repository))[MarketViewModel::class.java]

        adapter = NoteAdapter(
            onItemClick = { note -> DetailActivity.start(requireContext(), note.id) },
            onLikeClick = { note -> viewModel.toggleLike(note) }
        )

        binding.rvMarket.layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        binding.rvMarket.adapter = adapter

        binding.btnCategoryAll.setOnClickListener { viewModel.filter("all") }
        binding.btnCategoryTravel.setOnClickListener { viewModel.filter("travel") }
        binding.btnCategoryFood.setOnClickListener { viewModel.filter("food") }
        binding.btnCategoryFashion.setOnClickListener { viewModel.filter("fashion") }

        viewModel.filteredNotes.observe(viewLifecycleOwner) { adapter.submitList(it) }
        viewModel.filter("all")
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
