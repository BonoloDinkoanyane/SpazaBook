package com.example.spazabook.ui.stock

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.spazabook.R
import com.example.spazabook.databinding.FragmentBarcodeScannerBinding

/**
 * Stubbed for the Part 2 prototype. Real barcode scanning would use CameraX + ML Kit's
 * barcode-scanning API (Google, 2024) once camera permissions and hardware testing are in
 * scope for the POE. For now this screen still gives the user a working way forward — a
 * "New stock item" shortcut — rather than being a dead end.
 */
class BarcodeScannerFragment : Fragment() {

    private var _binding: FragmentBarcodeScannerBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentBarcodeScannerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnClose.setOnClickListener { findNavController().popBackStack() }
        binding.btnNewStockItem.setOnClickListener {
            findNavController().navigate(R.id.addEditStockItemFragment, bundleOf("itemId" to null))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

// Reference: Google (2024) ML Kit Barcode Scanning. Available at:
// https://developers.google.com/ml-kit/vision/barcode-scanning/android (Accessed: 22 September 2026).