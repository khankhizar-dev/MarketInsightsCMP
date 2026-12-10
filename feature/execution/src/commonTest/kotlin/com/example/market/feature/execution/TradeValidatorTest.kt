package com.example.market.feature.execution

import com.example.market.domain.model.*
import com.example.market.domain.usecase.TradeValidator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class TradeValidatorTest {
    private val validator = TradeValidator(maxQuantity = 1_000)

    @Test fun rejectsBlankSymbol() {
        assertEquals(
            TradeValidation.Invalid("Instrument is required"),
            validator.validate(TradeOrder(" ", 1, 10.0, Side.BUY))
        )
    }

    @Test fun rejectsNonPositiveQuantity() {
        assertEquals(
            TradeValidation.Invalid("Quantity must be greater than zero"),
            validator.validate(TradeOrder("ACME", 0, 10.0, Side.BUY))
        )
    }

    @Test fun rejectsQuantityAboveClientLimit() {
        assertIs<TradeValidation.Invalid>(
            validator.validate(TradeOrder("ACME", 1_001, 10.0, Side.BUY))
        )
    }

    @Test fun rejectsNonPositivePrice() {
        assertIs<TradeValidation.Invalid>(
            validator.validate(TradeOrder("ACME", 10, 0.0, Side.BUY))
        )
    }

    @Test fun acceptsValidOrder() {
        assertEquals(
            TradeValidation.Valid,
            validator.validate(TradeOrder("ACME", 10, 10.0, Side.BUY))
        )
    }
}
