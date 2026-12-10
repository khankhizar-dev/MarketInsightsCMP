package com.example.market.feature.execution

import com.example.market.domain.model.*
import com.example.market.domain.usecase.TradeValidator
import kotlin.test.Test
import kotlin.test.assertEquals

class TradeValidatorTest {
    @Test fun rejectsNonPositiveQuantity() {
        assertEquals(TradeValidation.Invalid("Quantity must be greater than zero"), TradeValidator().validate(TradeOrder("ACME", 0, 10.0, Side.BUY)))
    }
    @Test fun acceptsValidOrder() {
        assertEquals(TradeValidation.Valid, TradeValidator().validate(TradeOrder("ACME", 10, 10.0, Side.BUY)))
    }
}
