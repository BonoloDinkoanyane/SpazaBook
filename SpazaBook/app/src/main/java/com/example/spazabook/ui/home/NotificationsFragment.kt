package com.example.spazabook.ui.home

import android.os.Bundle
import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.spazabook.R
import com.example.spazabook.databinding.FragmentNotificationsBinding
import com.example.spazabook.databinding.ItemNotificationBinding
import com.example.spazabook.ui.Models.AppNotification
import com.example.spazabook.ui.utils.NotificationManager

class NotificationsFragment : Fragment() {
    private var _binding: FragmentNotificationsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentNotificationsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.backButton.setOnClickListener { findNavController().navigateUp() }
        binding.clearAllButton.setOnClickListener {
            NotificationManager.clearAll(requireContext())
            loadNotifications()
        }

        binding.notificationsRecycler.layoutManager = LinearLayoutManager(requireContext())
        
        loadNotifications()
        NotificationManager.markAllAsRead(requireContext())
    }

    private fun loadNotifications() {
        val notifications = NotificationManager.getNotifications(requireContext())
        binding.notificationsRecycler.adapter = NotificationsAdapter(notifications)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    inner class NotificationsAdapter(private val items: List<AppNotification>) :
        RecyclerView.Adapter<NotificationsAdapter.ViewHolder>() {

        inner class ViewHolder(val binding: ItemNotificationBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val b = ItemNotificationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(b)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.binding.notificationTitle.text = item.title
            holder.binding.notificationMessage.text = item.message
            holder.binding.notificationTime.text = DateUtils.getRelativeTimeSpanString(item.timestamp)
            holder.binding.unreadIndicator.visibility = if (item.isRead) View.GONE else View.VISIBLE
            
            holder.binding.root.setOnClickListener {
                if (item.targetType != null && item.targetId != null) {
                    val bundle = Bundle()
                    when (item.targetType) {
                        "CUSTOMER" -> {
                            bundle.putString("customerId", item.targetId)
                            findNavController().navigate(R.id.customerLedgerFragment, bundle)
                        }
                        "STOCK" -> {
                            bundle.putString("itemId", item.targetId)
                            findNavController().navigate(R.id.addEditStockItemFragment, bundle)
                        }
                    }
                }
            }
        }

        override fun getItemCount() = items.size
    }
}