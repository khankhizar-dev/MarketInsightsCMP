package com.example.market.domain

import com.example.market.domain.model.*
import com.example.market.domain.usecase.TradeValidator
import kotlin.test.Test
import kotlin.test.assertEquals

class TradeValidatorTest {
    @Test
    fun rejectsInvalidPrice() {
        assertEquals(
            TradeValidation.Invalid("Limit price must be positive"),
            TradeValidator().validate(TradeOrder("ACME", 2, -1.0, Side.BUY))
        )
    }

    @Test
    fun rejectsNonFinitePrice() {
        assertEquals(
            TradeValidation.Invalid("Limit price must be positive"),
            TradeValidator().validate(TradeOrder("ACME", 2, Double.NaN, Side.BUY))
        )
    }
}
