package com.example.market.feature.market

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.market.domain.model.MarketTick
import com.example.market.domain.model.ResearchCall
import com.example.market.domain.model.Side
import com.example.market.domain.model.TradeOrder
import com.example.market.domain.model.TradeValidation
import com.example.market.domain.repository.ResearchRepository
import com.example.market.domain.usecase.ObserveMarketUseCase
import com.example.market.domain.usecase.TradeValidator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.collect
import kotlin.time.TimeSource
import kotlin.time.Duration.Companion.milliseconds

data class MarketUiState(
    val ticks: List<MarketTick> = emptyList(),
    val history: Map<String, List<Float>> = emptyMap(),
    val research: List<ResearchCall> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null
)

/**
 * Screen-scoped state holder. The Compose owner controls its lifetime through
 * LaunchedEffect; cancelling that effect cancels the upstream Flow collection.
 */
class MarketPresenter(
    private val observeMarket: ObserveMarketUseCase,
    private val researchRepository: ResearchRepository
) {
    var state by mutableStateOf(MarketUiState())
        private set

    suspend fun start() {
        try {
            state = state.copy(research = researchRepository.getResearchCalls(), loading = false)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            state = state.copy(loading = false, error = error.message ?: "Research is temporarily unavailable")
        }

        val timeSource = TimeSource.Monotonic
        var mark = timeSource.markNow()
        val workingHistory = state.history.toMutableMap()

        try {
            observeMarket().conflate().collect { latest ->
                latest.forEach { tick ->
                    val previous = workingHistory[tick.symbol].orEmpty()
                    workingHistory[tick.symbol] = (previous + tick.price.toFloat()).takeLast(48)
                }
                val elapsed = mark.elapsedNow()
                if (state.ticks.isEmpty() || elapsed >= 200.milliseconds) {
                    mark = timeSource.markNow()
                    state = state.copy(ticks = latest, history = workingHistory.toMap())
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            state = state.copy(error = error.message ?: "Market feed error")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketScreen(presenter: MarketPresenter) {
    val state = presenter.state
    LaunchedEffect(presenter) { presenter.start() }

    Scaffold(topBar = { TopAppBar(title = { Text("Market Insights & Execution") }) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Text("LIVE MARKETS", style = MaterialTheme.typography.labelLarge) }
            items(state.ticks, key = { it.symbol }) { tick ->
                MarketTickCard(tick, state.history[tick.symbol].orEmpty())
            }
            item {
                Text("ANALYST RESEARCH", style = MaterialTheme.typography.labelLarge)
                if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
            items(state.research, key = { it.id }) { call -> ResearchCard(call) }
            item { TradeTicketCard() }
        }
    }
}

@Composable
private fun MarketTickCard(tick: MarketTick, history: List<Float>) {
    ElevatedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text(tick.symbol, style = MaterialTheme.typography.titleMedium)
                    Text(tick.displayName, style = MaterialTheme.typography.bodySmall)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(formatPrice(tick.price, if (tick.type.name == "BOND") 3 else 2) +
                        if (tick.type.name == "BOND") "%" else "")
                    Text(
                        formatPrice(tick.changePercent, 2) + "%",
                        color = if (tick.changePercent >= 0) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.error
                    )
                }
            }
            PriceSparkline(history, Modifier.fillMaxWidth().height(42.dp))
        }
    }
}

/** Small custom Canvas chart; rendering reads a bounded immutable history snapshot. */
@Composable
private fun PriceSparkline(values: List<Float>, modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.primary
    Canvas(modifier) {
        if (values.size < 2) return@Canvas
        val min = values.minOrNull() ?: return@Canvas
        val max = values.maxOrNull() ?: return@Canvas
        val range = (max - min).takeIf { it > 0f } ?: 1f
        val stepX = size.width / (values.size - 1)
        val path = Path()
        values.forEachIndexed { index, value ->
            val x = index * stepX
            val y = size.height - ((value - min) / range) * size.height
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, color = lineColor, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
private fun ResearchCard(call: ResearchCall) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(call.symbol, style = MaterialTheme.typography.labelLarge)
                Text(call.recommendation, style = MaterialTheme.typography.labelMedium)
            }
            Text(call.title, style = MaterialTheme.typography.titleSmall)
            Text("${call.analyst} · ${call.publishedAt}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun TradeTicketCard() {
    var symbol by remember { mutableStateOf("ACME") }
    var quantity by remember { mutableStateOf("10") }
    var limitPrice by remember { mutableStateOf("182.40") }
    var message by remember { mutableStateOf("Client-side checks only; server approval is authoritative.") }
    val validator = remember { TradeValidator() }

    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("TRADE TICKET", style = MaterialTheme.typography.labelLarge)
            OutlinedTextField(symbol, { symbol = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Symbol") }, singleLine = true)
            OutlinedTextField(quantity, { quantity = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Quantity") }, singleLine = true)
            OutlinedTextField(limitPrice, { limitPrice = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Limit price") }, singleLine = true)
            Button(onClick = {
                val order = TradeOrder(
                    symbol = symbol.trim(),
                    quantity = quantity.toLongOrNull() ?: 0L,
                    limitPrice = limitPrice.toDoubleOrNull() ?: 0.0,
                    side = Side.BUY
                )
                message = when (val result = validator.validate(order)) {
                    TradeValidation.Valid -> "Client checks passed. Submit through the authenticated order API."
                    is TradeValidation.Invalid -> result.reason
                }
            }) { Text("Validate buy order") }
            Text(message, style = MaterialTheme.typography.bodySmall)
        }
    }
}

private fun formatPrice(value: Double, decimals: Int): String {
    val factor = if (decimals == 3) 1000.0 else 100.0
    val rounded = kotlin.math.round(kotlin.math.abs(value) * factor).toLong()
    val whole = rounded / factor.toLong()
    val fraction = (rounded % factor.toLong()).toString().padStart(decimals, '0')
    val sign = if (value < 0) "-" else ""
    return "$sign$whole.$fraction"
}
