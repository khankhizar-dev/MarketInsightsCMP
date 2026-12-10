package com.example.market.domain.usecase

import com.example.market.domain.model.TradeOrder
import com.example.market.domain.model.TradeValidation

/** Client-side pre-trade checks improve UX; server remains authoritative for risk, funds and market rules. */
class TradeValidator(private val maxQuantity: Long = 1_000_000L) {
    fun validate(order: TradeOrder): TradeValidation = when {
        order.symbol.isBlank() -> TradeValidation.Invalid("Instrument is required")
        order.quantity <= 0 -> TradeValidation.Invalid("Quantity must be greater than zero")
        order.quantity > maxQuantity -> TradeValidation.Invalid("Quantity exceeds client limit")
        !order.limitPrice.isFinite() || order.limitPrice <= 0.0 -> TradeValidation.Invalid("Limit price must be positive")
        else -> TradeValidation.Valid
    }
}
