package com.example.market.domain.repository

import com.example.market.domain.model.MarketTick
import com.example.market.domain.model.ResearchCall
import kotlinx.coroutines.flow.Flow

interface MarketRepository { fun observeTicks(): Flow<List<MarketTick>> }
interface ResearchRepository { suspend fun getResearchCalls(): List<ResearchCall> }
