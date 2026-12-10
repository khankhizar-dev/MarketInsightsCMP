package com.example.market.domain.usecase

import com.example.market.domain.repository.MarketRepository

class ObserveMarketUseCase(private val repository: MarketRepository) { operator fun invoke() = repository.observeTicks() }
