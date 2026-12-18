package com.example.spazabook.ui.credit

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.spazabook.R
import com.example.spazabook.data.Models.LedgerEntry
import com.example.spazabook.ui.utils.asRands
import com.example.spazabook.databinding.ItemLedgerEntryBinding

/**
 * Displays a customer's transaction history (sales and payments), one row per LedgerEntry.
 * Sales (positive amount) and payments (negative amount) are colour-coded so the direction of
 * money movement is visible at a glance, without the customer having to read the sign.
 */
class LedgerAdapter(private var entries: List<LedgerEntry> = emptyList()) :
    RecyclerView.Adapter<LedgerAdapter.ViewHolder>() {

    fun submit(newEntries: List<LedgerEntry>) {
        entries = newEntries
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemLedgerEntryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(entries[position])
    override fun getItemCount() = entries.size

    class ViewHolder(private val binding: ItemLedgerEntryBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(entry: LedgerEntry) {
            binding.entryDescription.text = entry.description
            binding.entryDate.text = entry.date
            val context = binding.root.context
            if (entry.amount >= 0) {
                // A sale — shown in the default text colour with a leading "+".
                binding.entryAmount.text = "+R${entry.amount.asRands()}"
                binding.entryAmount.setTextColor(ContextCompat.getColor(context, R.color.white))
            } else {
                // A payment — shown in the "status_ok" green with a leading "-", so a payment
                // reads as unambiguously good news for the customer's balance.
                binding.entryAmount.text = "-R${(-entry.amount).asRands()}"
                binding.entryAmount.setTextColor(ContextCompat.getColor(context, R.color.status_ok))
            }
        }
    }
}