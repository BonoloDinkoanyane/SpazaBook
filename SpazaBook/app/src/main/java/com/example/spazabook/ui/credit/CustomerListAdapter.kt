package com.example.spazabook.ui.credit

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.spazabook.R
import com.example.spazabook.data.Models.*
import com.example.spazabook.ui.utils.asRands
import com.example.spazabook.databinding.ItemCustomerBinding
import com.example.spazabook.databinding.ItemSectionHeaderBinding
import com.example.spazabook.ui.utils.labelRes

private const val TYPE_HEADER = 0
private const val TYPE_CUSTOMER = 1

/**
 * A row in the Credit book list is either a section header ("Flagged" / "All customers") or an
 * actual customer. Modelled as a Kotlin `sealed class` rather than, say, a boolean flag on a
 * shared row type — sealed classes let the `when` blocks below be checked exhaustively by the
 * compiler, so a new row type can't silently be missed (JetBrains, 2024).
 */
sealed class CreditBookRow {
    data class Header(val title: String) : CreditBookRow()
    data class Row(val customer: Customer) : CreditBookRow()
}

/**
 * A "multiple view types" RecyclerView adapter (Google, 2024a) — headers and customer rows use
 * different layouts, so getItemViewType tells RecyclerView which layout/ViewHolder to inflate
 * for each position.
 */
class CustomerListAdapter(
    private val onClick: (Customer) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var rows: List<CreditBookRow> = emptyList()

    fun submit(newRows: List<CreditBookRow>) {
        rows = newRows
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int) = when (rows[position]) {
        is CreditBookRow.Header -> TYPE_HEADER
        is CreditBookRow.Row -> TYPE_CUSTOMER
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER) {
            HeaderViewHolder(ItemSectionHeaderBinding.inflate(inflater, parent, false))
        } else {
            CustomerViewHolder(ItemCustomerBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val row = rows[position]) {
            is CreditBookRow.Header -> (holder as HeaderViewHolder).bind(row.title)
            is CreditBookRow.Row -> (holder as CustomerViewHolder).bind(row.customer, onClick)
        }
    }

    override fun getItemCount() = rows.size

    /** ItemSectionHeaderBinding's root is a plain TextView, so binding is just setting its text. */
    class HeaderViewHolder(private val binding: ItemSectionHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(text: String) {
            binding.root.text = text
        }
    }

    class CustomerViewHolder(private val binding: ItemCustomerBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(customer: Customer, onClick: (Customer) -> Unit) {
            val context = binding.root.context
            // Builds initials from up to the first two words of the name, e.g. "Bheki Ndlovu" -> "BN".
            binding.avatarInitial.text =
                customer.name.trim().split(" ").mapNotNull { it.firstOrNull() }.take(2).joinToString("")
            binding.customerName.text = customer.name
            binding.customerAmount.text = "R${customer.balance.asRands()}"

            // Auto-hold is a harder signal than the risk gradient, so when the
            // customer is held it takes over the status pill; otherwise fall back
            // to the existing risk colouring.
            if (customer.isAutoHeld) {
                binding.customerSubtitle.text =
                    context.getString(customer.autoHoldReason!!.labelRes())
                binding.customerStatus.text = context.getString(R.string.status_on_hold)
                binding.customerStatus.setTextColor(
                    ContextCompat.getColor(context, R.color.status_overdue)
                )
            } else when (customer.risk) {
                RiskLevel.OVERDUE -> {
                    binding.customerSubtitle.text =
                        context.getString(R.string.customer_overdue_days, customer.overdueDays)
                    binding.customerStatus.text = context.getString(R.string.filter_overdue)
                    binding.customerStatus.setTextColor(ContextCompat.getColor(context, R.color.status_overdue))
                }
                RiskLevel.NEAR_LIMIT -> {
                    binding.customerSubtitle.text = customer.phone
                    binding.customerStatus.text = context.getString(R.string.filter_near_limit)
                    binding.customerStatus.setTextColor(ContextCompat.getColor(context, R.color.status_near))
                }
                RiskLevel.OK -> {
                    binding.customerSubtitle.text = customer.phone
                    binding.customerStatus.text = context.getString(R.string.status_ok)
                    binding.customerStatus.setTextColor(ContextCompat.getColor(context, R.color.status_ok))
                }
            }

            binding.root.setOnClickListener { onClick(customer) }
        }
    }
}

// References:
// JetBrains (2024) Sealed classes and interfaces. Available at: https://kotlinlang.org/docs/sealed-classes.html (Accessed: 22 September 2026).
// Google (2024a) Create dynamic lists with RecyclerView (multiple view types). Available at:
// https://developer.android.com/develop/ui/views/layout/recyclerview (Accessed: 22 September 2026).