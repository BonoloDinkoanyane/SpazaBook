package com.example.spazabook.ui.sync

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.spazabook.R
import com.example.spazabook.data.sync.SyncResult
import com.example.spazabook.databinding.FragmentSyncBinding
import kotlinx.coroutines.launch

class SyncFragment : Fragment() {

    private var _binding: FragmentSyncBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SyncViewModel by viewModels {
        SyncViewModelFactory(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSyncBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSyncNow.setOnClickListener {
            viewModel.syncNow()
        }

        observeState()
        observeResults()

        // Fragment is recreated each time the Sync tab is selected, so this keeps
        // the count fresh on every visit.
        viewModel.refreshCount()
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collect { state ->
                binding.syncPendingCount.text = state.pendingCount.toString()

                binding.syncStatus.text =
                    if (state.pendingCount == 0) getString(R.string.sync_up_to_date)
                    else getString(R.string.sync_pending, state.pendingCount)

                binding.btnSyncNow.isEnabled = !state.syncing && state.pendingCount > 0
                binding.btnSyncNow.text =
                    if (state.syncing) getString(R.string.sync_syncing)
                    else getString(R.string.sync_now_btn)
            }
        }
    }

    private fun observeResults() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.results.collect { result ->
                Toast.makeText(requireContext(), messageFor(result), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun messageFor(result: SyncResult): String =
        if (result.stoppedOffline) {
            getString(R.string.sync_offline, result.remaining)
        } else {
            getString(R.string.sync_result, result.synced, result.remaining)
        }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}