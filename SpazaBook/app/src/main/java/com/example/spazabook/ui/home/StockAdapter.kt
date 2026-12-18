package com.example.spazabook.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.spazabook.R
import com.example.spazabook.databinding.ItemStockBinding

class StockAdapter(
    private val items: List<LowStockItem>,
) : RecyclerView.Adapter<StockAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemStockBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(items[position])

    override fun getItemCount(): Int = items.size

    class ViewHolder(private val binding: ItemStockBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: LowStockItem) {
            binding.stockNameText.text = item.name
            binding.leftText.text = item.leftLabel

            val context = binding.root.context
            val colorRes = if (item.isOut) R.color.status_overdue else R.color.white_60
            binding.leftText.setTextColor(ContextCompat.getColor(context, colorRes))
        }
    }
}