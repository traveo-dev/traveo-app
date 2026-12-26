package com.traveo.app.feature.profile.domain.model

data class SubscriptionPaymentMethod(
    val id: String,
    val provider: String,
    val lastFour: String?
)

data class SubscriptionReceipt(
    val id: String,
    val amount: Double,
    val currency: String,
    val description: String,
    val createdAt: String
)

data class SubscriptionSummary(
    val plan: String, // "free" | "pro_monthly" | "pro_yearly"
    val status: String, // "active" | "canceled" | "past_due"
    val currentPeriodEnd: String?,
    val tripsBooked: Int,
    val estimatedSavings: Int,
    val defaultPaymentMethod: SubscriptionPaymentMethod?,
    val receipts: List<SubscriptionReceipt>
) {
    val isProActive: Boolean
        get() = plan != "free" && status == "active"

    val isProPlan: Boolean
        get() = plan != "free"
}

data class PromoRedeemResult(
    val message: String,
    val subscription: SubscriptionSummary
)
