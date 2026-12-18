package com.example.spazabook.ui.stock

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.spazabook.R
import com.example.spazabook.data.Models.StockItem
import com.example.spazabook.data.Models.StockStatus
import com.example.spazabook.ui.utils.asRands
import com.example.spazabook.databinding.ItemStockRowBinding

/**
 * RecyclerView adapter for the Stock list. Built on ListAdapter rather than a plain
 * RecyclerView.Adapter — ListAdapter uses a background DiffUtil calculation to compare the old
 * and new lists and only animate/update the rows that actually changed, instead of blindly
 * refreshing the whole list on every update (Google, 2024a). This is a step up from the
 * earlier prototype's manual `submit()` + `notifyDataSetChanged()` approach used elsewhere in
 * this app (e.g. BasketAdapter, LedgerAdapter), which redraws every row regardless of what
 * changed.
 */
class StockAdapter(
    private val onClick: (StockItem) -> Unit
) : ListAdapter<StockItem, StockAdapter.ViewHolder>(DiffCallback) {

    /**
     * Tells ListAdapter how to tell two StockItems apart. areItemsTheSame compares identity
     * (same id = same real-world item, even if its fields changed); areContentsTheSame compares
     * the full object (using StockItem's data class-generated equals()) to decide whether that
     * item's row actually needs to be redrawn (Google, 2024a; JetBrains, 2024).
     */
    object DiffCallback : DiffUtil.ItemCallback<StockItem>() {
        override fun areItemsTheSame(old: StockItem, new: StockItem) =
            old.id == new.id

        override fun areContentsTheSame(old: StockItem, new: StockItem) =
            old == new
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemStockRowBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    // getItem(position) comes from ListAdapter itself — no need to manage the backing list
    // manually here, unlike the earlier prototype's adapters.
    override fun onBindViewHolder(holder: ViewHolder, position: Int) =
        holder.bind(getItem(position), onClick)

    class ViewHolder(private val binding: ItemStockRowBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: StockItem, onClick: (StockItem) -> Unit) {

            val context = binding.root.context

            binding.stockName.text = item.name

            binding.stockSku.text =
                "${item.sku} · reorder at ${item.lowStockThreshold}"

            binding.stockQty.text =
                "${item.quantity} left"

            when {

                item.quantity <= 0 -> {

                    binding.stockStatus.text = context.getString(R.string.status_out)

                    binding.stockStatus.setTextColor(
                        ContextCompat.getColor(
                            context,
                            R.color.status_overdue
                        )
                    )
                }

                item.quantity <= item.lowStockThreshold -> {

                    binding.stockStatus.text = context.getString(R.string.status_low)

                    binding.stockStatus.setTextColor(
                        ContextCompat.getColor(
                            context,
                            R.color.status_near
                        )
                    )
                }

                else -> {

                    binding.stockStatus.text =
                        "R${item.sellingPrice.asRands()}"

                    binding.stockStatus.setTextColor(
                        ContextCompat.getColor(
                            context,
                            R.color.white_60
                        )
                    )
                }
            }

            binding.root.setOnClickListener {
                onClick(item)
            }
        }
    }
}

// References:
// Google (2024a) Create dynamic lists with RecyclerView — ListAdapter and DiffUtil. Available at:
// https://developer.android.com/develop/ui/views/layout/recyclerview (Accessed: 22 September 2026).
// JetBrains (2024) Data classes (equals() generation used by DiffUtil.ItemCallback). Available at:
// https://kotlinlang.org/docs/data-classes.html (Accessed: 22 September 2026).