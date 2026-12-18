package com.example.spazabook.data.Models

enum class RiskLevel {
    OK,
    NEAR_LIMIT,
    OVERDUE
}

// Why a customer is on auto-hold. An enum (not a String) so the reason is
// localisable — the UI maps it to a string resource — and unit-testable
// without touching Android. Null (see autoHoldReason) means "not held".
enum class HoldReason {
    OVER_LIMIT,
    OVERDUE,
    OVER_LIMIT_AND_OVERDUE
}

data class Customer(
    val id: String,
    val name: String,
    val phone: String?,
    val address: String?,
    val creditLimit: Double,
    val balance: Double,
    val createdAt: String,

    val paymentTermDays: Int = 30,
    val overdueDays: Int = 0,
    val isOnHold: Boolean = false,
    val holdReason: String? = null
) {

    val risk: RiskLevel
        get() = when {
            overdueDays > 0 -> RiskLevel.OVERDUE
            balance >= creditLimit * 0.85 -> RiskLevel.NEAR_LIMIT
            else -> RiskLevel.OK
        }

    val limitRemaining: Double
        get() = (creditLimit - balance)
            .coerceAtLeast(0.0)

    // Auto-hold (client-side, computed). Held when the customer is at/over their
    // credit limit OR past due; returns the specific reason, or null when not held.
    // Computed from already-cached fields, so it works offline with no API or Room
    // schema change. Distinct from the stored isOnHold/holdReason above, which are
    // the server's own flag.
    val autoHoldReason: HoldReason?
        get() = when {
            balance >= creditLimit && overdueDays > 0 -> HoldReason.OVER_LIMIT_AND_OVERDUE
            balance >= creditLimit -> HoldReason.OVER_LIMIT
            overdueDays > 0 -> HoldReason.OVERDUE
            else -> null
        }

    val isAutoHeld: Boolean
        get() = autoHoldReason != null
}