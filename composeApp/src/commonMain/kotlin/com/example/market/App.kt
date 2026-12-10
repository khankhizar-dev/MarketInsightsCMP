package com.example.market

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.market.data.MockMarketRepository
import com.example.market.data.MockResearchRepository
import com.example.market.domain.usecase.ObserveMarketUseCase
import com.example.market.feature.market.MarketPresenter
import com.example.market.feature.market.MarketScreen

/** Composition root: production app replaces mock implementations with DI-provided repositories. */
@Composable
fun App() {
    val presenter = remember {
        MarketPresenter(
            observeMarket = ObserveMarketUseCase(MockMarketRepository()),
            researchRepository = MockResearchRepository()
        )
    }
    MaterialTheme { MarketScreen(presenter) }
}
