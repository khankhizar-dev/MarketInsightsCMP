package com.example.market.domain.usecase

import com.example.market.domain.model.Side
import com.example.market.domain.model.TradeOrder
import com.example.market.domain.model.TradeValidation

/**
 * Stable primitive-only API for Swift callers. Returning a nullable message avoids
 * requiring Swift to pattern-match Kotlin sealed classes or nested singleton objects.
 */
class TradeValidatorBridge {
    private val validator = TradeValidator()

    /** Returns null when client-side validation passes; otherwise a user-safe message. */
    fun validateMessage(symbol: String, quantity: Long, limitPrice: Double): String? {
        val result = validator.validate(
            TradeOrder(symbol = symbol, quantity = quantity, limitPrice = limitPrice, side = Side.BUY)
        )
        return when (result) {
            TradeValidation.Valid -> null
            is TradeValidation.Invalid -> result.reason
        }
    }
}
