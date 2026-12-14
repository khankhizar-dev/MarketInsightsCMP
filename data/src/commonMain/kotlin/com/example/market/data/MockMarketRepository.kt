package com.example.market.data

import com.example.market.domain.model.InstrumentType
import com.example.market.domain.model.MarketTick
import com.example.market.domain.model.ResearchCall
import com.example.market.domain.repository.MarketRepository
import com.example.market.domain.repository.ResearchRepository
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.isActive
import kotlin.random.Random

/** Demo source emits at 20 Hz. Production transport should ingest the full feed separately. */
class MockMarketRepository : MarketRepository {
    override fun observeTicks(): Flow<List<MarketTick>> = flow {
        var equity = 182.40
        var bond = 4.215
        var sequence = 0L
        while (currentCoroutineContext().isActive) {
            equity += Random.nextDouble(-0.18, 0.18)
            bond += Random.nextDouble(-0.006, 0.006)
            val timestamp = sequence * 50L // synthetic feed-relative timestamp for the demo
            emit(listOf(
                MarketTick("ACME", "Acme Technologies", InstrumentType.EQUITY, equity, Random.nextDouble(-1.2, 1.2), timestampMillis = timestamp),
                MarketTick("US10Y", "US Treasury 10Y", InstrumentType.BOND, bond, Random.nextDouble(-0.4, 0.4), timestampMillis = timestamp)
            ))
            sequence++
            delay(50)
        }
    }
}

class MockResearchRepository : ResearchRepository {
    override suspend fun getResearchCalls() = listOf(
        ResearchCall("r-101", "A. Mehta", "ACME", "Cloud margin expansion remains intact", "BUY", "09:42 UTC"),
        ResearchCall("r-102", "J. Williams", "US10Y", "Duration risk rises ahead of CPI", "HOLD", "Yesterday")
    )
}
