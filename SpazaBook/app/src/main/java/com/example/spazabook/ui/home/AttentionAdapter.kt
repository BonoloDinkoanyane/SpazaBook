package com.example.spazabook.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.spazabook.R
import com.example.spazabook.databinding.ItemAttentionBinding

class AttentionAdapter(
    private val items: List<AttentionCustomer>,
) : RecyclerView.Adapter<AttentionAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAttentionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(items[position])

    override fun getItemCount(): Int = items.size

    class ViewHolder(private val binding: ItemAttentionBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: AttentionCustomer) {
            binding.nameText.text = item.name
            binding.detailText.text = item.detail
            binding.amountText.text = item.amount

            val context = binding.root.context
            binding.statusText.text = context.getString(statusLabelRes(item.status))
            binding.statusText.setTextColor(ContextCompat.getColor(context, statusColorRes(item.status)))
        }

        private fun statusLabelRes(status: AttentionStatus): Int = when (status) {
            AttentionStatus.OVERDUE -> R.string.status_overdue
            AttentionStatus.NEAR_LIMIT -> R.string.status_near_limit
        }

        private fun statusColorRes(status: AttentionStatus): Int = when (status) {
            AttentionStatus.OVERDUE -> R.color.status_overdue
            AttentionStatus.NEAR_LIMIT -> R.color.status_near
        }
    }
}