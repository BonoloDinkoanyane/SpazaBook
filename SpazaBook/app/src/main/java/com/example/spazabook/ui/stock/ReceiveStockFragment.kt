package com.example.spazabook.ui.stock

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.spazabook.databinding.FragmentReceiveStockBinding

/** POE screen (post barcode-scan). Kept simple since scanning itself is stubbed until POE. */
class ReceiveStockFragment : Fragment() {

    private var _binding: FragmentReceiveStockBinding? = null
    private val binding get() = _binding!!

    private val itemId: String? by lazy { requireArguments().getString("itemId") }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentReceiveStockBinding.inflate(inflater, container, false)
        return binding.root
    }



    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
