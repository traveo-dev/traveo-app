package com.traveo.app.feature.profile.data.remote.dto

import com.traveo.app.feature.profile.domain.model.PromoRedeemResult
import com.traveo.app.feature.profile.domain.model.SubscriptionPaymentMethod
import com.traveo.app.feature.profile.domain.model.SubscriptionReceipt
import com.traveo.app.feature.profile.domain.model.SubscriptionSummary
import kotlinx.serialization.Serializable

@Serializable
data class SubscriptionPaymentMethodDto(
    val id: String,
    val provider: String,
    val lastFour: String? = null
)

@Serializable
data class SubscriptionReceiptDto(
    val id: String,
    val amount: Double,
    val currency: String = "USD",
    val description: String,
    val createdAt: String
)

@Serializable
data class SubscriptionResponseDto(
    val plan: String,
    val status: String,
    val currentPeriodEnd: String? = null,
    val tripsBooked: Int = 0,
    val estimatedSavings: Int = 0,
    val defaultPaymentMethod: SubscriptionPaymentMethodDto? = null,
    val receipts: List<SubscriptionReceiptDto> = emptyList()
)

@Serializable
data class SubscribePlanRequestDto(
    val plan: String
)

@Serializable
data class RedeemPromoRequestDto(
    val code: String
)

@Serializable
data class RedeemPromoResponseDto(
    val message: String,
    val subscription: SubscriptionResponseDto
)

fun SubscriptionPaymentMethodDto.toDomain() = SubscriptionPaymentMethod(
    id = id,
    provider = provider,
    lastFour = lastFour
)

fun SubscriptionReceiptDto.toDomain() = SubscriptionReceipt(
    id = id,
    amount = amount,
    currency = currency,
    description = description,
    createdAt = createdAt
)

fun SubscriptionResponseDto.toDomain() = SubscriptionSummary(
    plan = plan,
    status = status,
    currentPeriodEnd = currentPeriodEnd,
    tripsBooked = tripsBooked,
    estimatedSavings = estimatedSavings,
    defaultPaymentMethod = defaultPaymentMethod?.toDomain(),
    receipts = receipts.map { it.toDomain() }
)

fun RedeemPromoResponseDto.toDomain() = PromoRedeemResult(
    message = message,
    subscription = subscription.toDomain()
)
