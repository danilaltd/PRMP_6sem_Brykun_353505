package com.example.prmp_labs.presentation

import HistoryRepository
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.prmp_labs.R
import com.example.prmp_labs.databinding.FragmentHistoryBinding
import com.example.prmp_labs.domain.HistoryItem
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.GenericTypeIndicator
import kotlinx.coroutines.launch

class HistoryFragment : Fragment(R.layout.fragment_history) {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!

    private val repository by lazy { HistoryRepository(requireContext()) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentHistoryBinding.bind(view)

        val historyAdapter = HistoryAdapter()

        binding.rvHistory.apply {
            adapter = historyAdapter
            layoutManager = LinearLayoutManager(requireContext())
            setHasFixedSize(true)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                repository.historyUpdates.collect { updatedList ->
                    historyAdapter.submitList(updatedList)
                }
            }
        }

        binding.buttonClear.setOnClickListener {
            repository.clearHistory()
        }

        binding.buttonPush.setOnClickListener {
            repository.uploadToCloud(::notify)
        }

        binding.buttonFetch.setOnClickListener {
            repository.fetchFromCloud(::notify)
        }
        val currentHistory = repository.getHistory()
        historyAdapter.submitList(currentHistory)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    fun notify(s: String) {
        Toast.makeText(requireContext(), s, Toast.LENGTH_SHORT).show()
    }
}