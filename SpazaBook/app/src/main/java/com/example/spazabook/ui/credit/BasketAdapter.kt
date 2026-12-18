package com.example.spazabook.ui.credit

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.spazabook.data.Models.BasketItem
import com.example.spazabook.ui.utils.asRands
import com.example.spazabook.databinding.ItemBasketLineBinding
import com.example.spazabook.R


/**
 * RecyclerView adapter for the basket list on the New credit sale screen (Google, 2024).
 * Each row has its own +/- quantity steppers, which is why it needs a callback (`onChanged`)
 * to tell the parent fragment "something changed, please recalculate the totals" — the adapter
 * itself only knows about the list, not the customer's credit limit or the ViewModel's totals.
 */
class BasketAdapter(
    private val onChanged: () -> Unit
) : RecyclerView.Adapter<BasketAdapter.ViewHolder>() {

    private val items = mutableListOf<BasketItem>()

    fun submit(newItems: List<BasketItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    fun currentItems(): List<BasketItem> = items

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemBasketLineBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(items[position]) {
        onChanged()
        notifyItemChanged(position) // only re-bind the one row that changed, not the whole list
    }

    override fun getItemCount() = items.size

    class ViewHolder(private val binding: ItemBasketLineBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: BasketItem, onChanged: () -> Unit) {
            binding.lineName.text = item.name
            binding.lineUnitPrice.text =
                binding.root.context.getString(R.string.basket_each, item.unitPrice.asRands())
            binding.lineQty.text = item.quantity.toString()
            binding.lineTotal.text = "R${item.lineTotal.asRands()}"


            binding.btnIncrease.setOnClickListener {
                item.quantity += 1
                onChanged()
            }

            binding.btnDecrease.setOnClickListener {
                if (item.quantity > 1) {
                    item.quantity -= 1
                    onChanged()
                }
            }
        }
    }
}

// Reference: Google (2024) Create dynamic lists with RecyclerView. Available at:
// https://developer.android.com/develop/ui/views/layout/recyclerview (Accessed: 22 September 2026).