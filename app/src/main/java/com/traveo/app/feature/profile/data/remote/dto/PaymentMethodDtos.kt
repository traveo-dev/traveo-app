package com.traveo.app.feature.profile.data.remote.dto

import com.traveo.app.feature.profile.domain.model.PaymentCardModel
import com.traveo.app.feature.profile.domain.model.PaymentMethodsData
import com.traveo.app.feature.profile.domain.model.PaymentWalletModel
import kotlinx.serialization.Serializable

@Serializable
data class PaymentCardDto(
    val id: String,
    val provider: String,
    val lastFour: String? = null,
    val expiryDate: String? = null,
    val isDefault: Boolean = false
)

@Serializable
data class PaymentWalletDto(
    val id: String? = null,
    val provider: String,
    val connected: Boolean = false
)

@Serializable
data class PaymentMethodsResponseDto(
    val cards: List<PaymentCardDto> = emptyList(),
    val wallets: List<PaymentWalletDto> = emptyList(),
    val billingAddress: String? = null,
    val saveCardsForCheckout: Boolean = true
)

@Serializable
data class AddPaymentMethodRequestDto(
    val provider: String,
    val lastFour: String? = null,
    val expiryDate: String? = null,
    val isDefault: Boolean = false
)

@Serializable
data class UpdateBillingRequestDto(
    val billingAddress: String? = null,
    val saveCardsForCheckout: Boolean? = null
)

fun PaymentCardDto.toDomain() = PaymentCardModel(
    id = id,
    provider = provider,
    lastFour = lastFour,
    expiryDate = expiryDate,
    isDefault = isDefault
)

fun PaymentWalletDto.toDomain() = PaymentWalletModel(
    id = id,
    provider = provider,
    connected = connected
)

fun PaymentMethodsResponseDto.toDomain() = PaymentMethodsData(
    cards = cards.map { it.toDomain() },
    wallets = wallets.map { it.toDomain() },
    billingAddress = billingAddress,
    saveCardsForCheckout = saveCardsForCheckout
)
