package com.traveo.app.feature.profile.domain.model

data class PaymentCardModel(
    val id: String,
    val provider: String,
    val lastFour: String?,
    val expiryDate: String?,
    val isDefault: Boolean
)

data class PaymentWalletModel(
    val id: String?,
    val provider: String,
    val connected: Boolean
)

data class PaymentMethodsData(
    val cards: List<PaymentCardModel> = emptyList(),
    val wallets: List<PaymentWalletModel> = emptyList(),
    val billingAddress: String? = null,
    val saveCardsForCheckout: Boolean = true
)
