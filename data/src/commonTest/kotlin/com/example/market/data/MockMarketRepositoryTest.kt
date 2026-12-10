package com.example.market.data

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MockMarketRepositoryTest {
    @Test
    fun emitsEquityAndBondSnapshot() = runTest {
        val snapshot = MockMarketRepository().observeTicks().first()
        assertEquals(2, snapshot.size)
        assertTrue(snapshot.any { it.symbol == "ACME" })
        assertTrue(snapshot.any { it.symbol == "US10Y" })
        assertTrue(snapshot.all { it.price > 0.0 })
    }

    @Test
    fun researchRepositoryReturnsStableSeedCalls() = runTest {
        val calls = MockResearchRepository().getResearchCalls()
        assertEquals(2, calls.size)
        assertTrue(calls.all { it.id.isNotBlank() && it.symbol.isNotBlank() })
    }
}
