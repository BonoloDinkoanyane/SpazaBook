package com.example.spazabook.ui.utils

import androidx.annotation.StringRes
import com.example.spazabook.R
import com.example.spazabook.data.Models.HoldReason

// Maps the domain HoldReason enum to a localised string resource. Kept out of the
// adapters/fragments so the row pill and the ledger banner always show the same
// wording, and so the domain layer stays free of Android string references.
@StringRes
fun HoldReason.labelRes(): Int = when (this) {
    HoldReason.OVER_LIMIT -> R.string.hold_reason_over_limit
    HoldReason.OVERDUE -> R.string.hold_reason_overdue
    HoldReason.OVER_LIMIT_AND_OVERDUE -> R.string.hold_reason_both
}