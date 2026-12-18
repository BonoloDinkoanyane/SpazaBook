package com.example.spazabook.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.fragment.app.viewModels
import com.example.spazabook.R
import com.example.spazabook.data.Models.StockItem
import com.example.spazabook.data.remote.dto.DashboardResponse
import com.example.spazabook.databinding.FragmentHomeBinding
import com.example.spazabook.repository.ShopProfileRepository
import com.example.spazabook.ui.utils.NotificationManager
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!



    private val viewModel: HomeViewModel by viewModels {
        HomeViewModelFactory(requireContext())
    }
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        showDate()

        // Load dashboard from API
        viewModel.loadDashboard()

        // Observe dashboard
        viewModel.dashboard.observe(viewLifecycleOwner) { dash ->
            showSummary(dash)
            setUpLowStockList(dash)
        }



        binding.logCreditSaleButton.setOnClickListener {
            requireActivity().findViewById<BottomNavigationView>(R.id.bottomNav)
                ?.selectedItemId = R.id.creditFragment
        }

        binding.takePaymentButton.setOnClickListener {
            requireActivity().findViewById<BottomNavigationView>(R.id.bottomNav)
                ?.selectedItemId = R.id.creditFragment
        }

        binding.notificationBell.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_notifications)
        }
    }

    private fun showDate() {
        val formatter = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
        binding.dateText.text = formatter.format(Date())
    }

    private fun showSummary(dash: DashboardResponse) {
        binding.paidLabel.text = dash.period

        binding.paidAmount.text = "R${dash.totalRepaid}"
        binding.paidSub.text = "Issued: R${dash.totalCreditIssued} | Outstanding: R${dash.outstandingBalance}"

        binding.shopNameText.text =
            dash.shopName?.takeIf {
                it.isNotBlank()
            } ?: getString(R.string.default_shop_name)

        binding.outstandingAmountText.text =
            "R${dash.outstandingBalance}"

        binding.customerCountText.text =
            dash.customerCount.toString()

        binding.stockValueText.text =
            "R${dash.stockValue}"

        binding.stockCountText.text =
            dash.stockCount.toString()

        binding.lowStockCountText.text =
            dash.alerts.lowStockCount.toString() ?: "0"
    }

    private fun setUpLowStockList(dash: DashboardResponse) {
        val lowStock = dash.lowStockItems.map { it.toLowStockItem() }

        binding.stockRunningOutRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.stockRunningOutRecycler.adapter = StockAdapter(lowStock)

        // Check for stock notifications
        dash.lowStockItems.forEach { item ->
            NotificationManager.checkStockLogic(
                requireContext(),
                item.id,
                item.name,
                item.quantity,
                item.lowStockThreshold
            )
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun StockItem.toLowStockItem(): LowStockItem {
        return LowStockItem(
            name = this.name,
            leftLabel = getString(R.string.stock_left, this.quantity),
            isOut = this.quantity <= 0
        )
    }

}
