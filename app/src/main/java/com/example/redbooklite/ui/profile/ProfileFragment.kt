package com.example.redbooklite.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import coil.load
import com.example.redbooklite.R
import com.example.redbooklite.RedBookApp
import com.example.redbooklite.databinding.FragmentProfileBinding
import com.example.redbooklite.ui.auth.LoginActivity
import com.example.redbooklite.ui.feed.NoteAdapter
import com.example.redbooklite.ui.detail.DetailActivity
import com.example.redbooklite.util.TokenManager

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: ProfileViewModel
    private lateinit var adapter: NoteAdapter
    private var showLiked = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val repository = RedBookApp.instance.repository
        viewModel = ViewModelProvider(this, ProfileViewModelFactory(repository))[ProfileViewModel::class.java]

        adapter = NoteAdapter(
            onItemClick = { note -> DetailActivity.start(requireContext(), note.id) },
            onLikeClick = { note -> viewModel.toggleLike(note) }
        )

        binding.rvProfile.layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        binding.rvProfile.adapter = adapter

        // ── User info ──
        binding.tvProfileName.text = TokenManager.username ?: "未登录"
        binding.tvProfileId.text = "ID: ${TokenManager.userId}"

        TokenManager.avatarUrl?.let { url ->
            if (url.isNotEmpty()) binding.ivProfileAvatar.load(url) { crossfade(true) }
        }

        viewModel.profile.observe(viewLifecycleOwner) { profile ->
            binding.tvNoteCount.text = profile.noteCount.toString()
            binding.tvLikeReceived.text = profile.likeReceived.toString()
        }

        viewModel.myNotes.observe(viewLifecycleOwner) { notes ->
            if (!showLiked) {
                adapter.submitList(notes)
                showEmpty(notes.isEmpty())
            }
        }

        viewModel.likedNotes.observe(viewLifecycleOwner) { notes ->
            if (showLiked) {
                adapter.submitList(notes)
                showEmpty(notes.isEmpty())
            }
            binding.tvLikedCount.text = notes.size.toString()
        }

        viewModel.loading.observe(viewLifecycleOwner) {
            binding.progressProfile.visibility = if (it) View.VISIBLE else View.GONE
        }

        // ── Logout ──
        binding.btnLogout.setOnClickListener {
            viewModel.logout()
        }

        viewModel.loggedOut.observe(viewLifecycleOwner) {
            val intent = Intent(requireContext(), LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            requireActivity().finish()
        }

        // ── Tab switch ──
        val activeColor = ContextCompat.getColor(requireContext(), R.color.text_primary)
        val inactiveColor = ContextCompat.getColor(requireContext(), R.color.text_secondary)

        binding.tabMyNotes.setOnClickListener {
            showLiked = false
            setTabStyle(binding.tabMyNotes, binding.tabLiked, activeColor, inactiveColor)
            val notes = viewModel.myNotes.value ?: emptyList()
            adapter.submitList(notes)
            showEmpty(notes.isEmpty())
        }

        binding.tabLiked.setOnClickListener {
            showLiked = true
            setTabStyle(binding.tabLiked, binding.tabMyNotes, activeColor, inactiveColor)
            val notes = viewModel.likedNotes.value ?: emptyList()
            adapter.submitList(notes)
            showEmpty(notes.isEmpty())
        }
    }

    private fun showEmpty(empty: Boolean) {
        binding.tvEmpty.visibility = if (empty) View.VISIBLE else View.GONE
        binding.rvProfile.visibility = if (empty) View.GONE else View.VISIBLE
    }

    private fun setTabStyle(active: TextView, inactive: TextView, activeColor: Int, inactiveColor: Int) {
        active.setTextColor(activeColor)
        active.paintFlags = active.paintFlags or android.graphics.Paint.FAKE_BOLD_TEXT_FLAG
        inactive.setTextColor(inactiveColor)
        inactive.paintFlags = inactive.paintFlags and android.graphics.Paint.FAKE_BOLD_TEXT_FLAG.inv()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
