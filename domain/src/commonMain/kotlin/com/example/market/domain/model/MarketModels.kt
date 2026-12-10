package com.example.market.domain.model

enum class InstrumentType { EQUITY, BOND }
data class MarketTick(val symbol: String, val displayName: String, val type: InstrumentType, val price: Double, val changePercent: Double, val timestampMillis: Long)
data class ResearchCall(val id: String, val analyst: String, val symbol: String, val title: String, val recommendation: String, val publishedAt: String)
data class TradeOrder(val symbol: String, val quantity: Long, val limitPrice: Double, val side: Side)
enum class Side { BUY, SELL }
sealed interface TradeValidation { data object Valid : TradeValidation; data class Invalid(val reason: String) : TradeValidation }
