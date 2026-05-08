package com.dttrn.moneyflow.presentation.screen.reports

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dttrn.moneyflow.presentation.component.MoneyText
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStart
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.common.ProvideVicoTheme
import com.patrykandpatrick.vico.compose.m3.common.rememberM3VicoTheme
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.columnSeries
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import java.text.NumberFormat
import java.util.Locale

private val chartColorPalette = listOf(
    Color(0xFF6750A4), Color(0xFF625B71), Color(0xFF7D5260),
    Color(0xFF006874), Color(0xFF3F6212), Color(0xFF92400E),
    Color(0xFF1D4ED8), Color(0xFF065F46), Color(0xFF831843), Color(0xFF78350F)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    viewModel: ReportsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val tabs = listOf("Tổng quan", "Danh mục", "Xu hướng", "So sánh")

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Báo cáo 📊", fontWeight = FontWeight.Bold) })
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = uiState.selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = uiState.selectedTab == index,
                        onClick = { viewModel.selectTab(index) },
                        text = { Text(title, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }

            if (uiState.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                when (uiState.selectedTab) {
                    0 -> OverviewTab(uiState)
                    1 -> CategoryTab(uiState)
                    2 -> TrendsTab(uiState)
                    3 -> CompareTab(uiState)
                }
            }
        }
    }
}

// ═══════════════════════════════════════════
//  Tab 0 – Tổng quan
// ═══════════════════════════════════════════
@Composable
private fun OverviewTab(state: ReportsUiState) {
    val balance = state.monthlyIncome - state.monthlyExpense

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Số dư tháng này", style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(Modifier.height(8.dp))
                    MoneyText(
                        amount = balance,
                        style = MaterialTheme.typography.displaySmall,
                        color = if (balance >= 0) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (balance >= 0) "✅ Thu nhiều hơn chi" else "⚠️ Chi nhiều hơn thu",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(Modifier.weight(1f), "Thu nhập", state.monthlyIncome, "📈", MaterialTheme.colorScheme.primary)
                StatCard(Modifier.weight(1f), "Chi tiêu", state.monthlyExpense, "📉", MaterialTheme.colorScheme.error)
            }
        }
        item {
            val rate = if (state.monthlyIncome > 0)
                ((state.monthlyIncome - state.monthlyExpense).toFloat() / state.monthlyIncome * 100f).coerceIn(-100f, 100f)
            else 0f
            SavingsRateCard(rate)
        }
    }
}

@Composable
private fun StatCard(modifier: Modifier, label: String, amount: Long, emoji: String, color: Color) {
    Card(modifier = modifier, shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(emoji, fontSize = 24.sp)
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            MoneyText(amount = amount, style = MaterialTheme.typography.titleMedium, color = color)
        }
    }
}

@Composable
private fun SavingsRateCard(rate: Float) {
    val animated by animateFloatAsState(rate.coerceAtLeast(0f) / 100f, tween(1000), label = "rate")
    Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Tỷ lệ tiết kiệm", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text("${rate.toInt()}%", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold,
                    color = if (rate >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { animated },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                color = if (rate >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
            Spacer(Modifier.height(6.dp))
            Text(
                when {
                    rate >= 30 -> "🎉 Xuất sắc! Tiết kiệm ${rate.toInt()}% thu nhập"
                    rate >= 10 -> "👍 Tốt! Hãy cố gắng tiết kiệm thêm"
                    rate >= 0 -> "⚠️ Chi tiêu gần bằng thu nhập"
                    else -> "🔴 Chi tiêu vượt thu nhập"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ═══════════════════════════════════════════
//  Tab 1 – Danh mục (Donut + List)
// ═══════════════════════════════════════════
@Composable
private fun CategoryTab(state: ReportsUiState) {
    if (state.categoryShares.isEmpty()) {
        EmptyTab("Chưa có giao dịch nào\ntrong tháng này"); return
    }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Chi tiêu theo danh mục", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(16.dp))
                    DonutChart(shares = state.categoryShares, modifier = Modifier.size(200.dp))
                }
            }
        }
        items(state.categoryShares) { share -> CategoryShareRow(share) }
    }
}

@Composable
private fun DonutChart(shares: List<CategoryShare>, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeWidth = 40.dp.toPx()
        val radius = (size.minDimension - strokeWidth) / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        var startAngle = -90f
        shares.forEachIndexed { i, share ->
            val sweep = share.percentage / 100f * 360f
            drawArc(
                color = chartColorPalette[i % chartColorPalette.size],
                startAngle = startAngle, sweepAngle = sweep, useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidth)
            )
            startAngle += sweep
        }
    }
}

@Composable
private fun CategoryShareRow(share: CategoryShare) {
    val color = chartColorPalette[share.colorIndex]
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(color))
            Spacer(Modifier.width(8.dp))
            Text(share.category?.icon ?: "❓", fontSize = 16.sp)
            Spacer(Modifier.width(6.dp))
            Text(share.category?.name ?: "Khác", style = MaterialTheme.typography.bodyMedium)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            MoneyText(share.amount, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.width(8.dp))
            Text("${share.percentage.toInt()}%", style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// ═══════════════════════════════════════════
//  Tab 2 – Xu hướng (Line Charts Vico 2.x)
// ═══════════════════════════════════════════
@Composable
private fun TrendsTab(state: ReportsUiState) {
    if (state.trendBars.isEmpty()) { EmptyTab("Chưa có đủ dữ liệu"); return }

    val incomeProducer = remember { CartesianChartModelProducer() }
    val expenseProducer = remember { CartesianChartModelProducer() }

    LaunchedEffect(state.trendBars) {
        val incomeValues = state.trendBars.map { it.income / 1000.0 }
        val expenseValues = state.trendBars.map { it.expense / 1000.0 }
        incomeProducer.runTransaction { lineSeries { series(incomeValues) } }
        expenseProducer.runTransaction { lineSeries { series(expenseValues) } }
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Text("6 tháng gần nhất", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }

        item {
            ChartCard(title = "📈 Thu nhập (nghìn ₫)", color = MaterialTheme.colorScheme.primary) {
                ProvideVicoTheme(rememberM3VicoTheme()) {
                    CartesianChartHost(
                        chart = rememberCartesianChart(
                            rememberLineCartesianLayer(),
                            startAxis = VerticalAxis.rememberStart(),
                            bottomAxis = HorizontalAxis.rememberBottom(
                                valueFormatter = { _, x, _ ->
                                    state.trendBars.getOrNull(x.toInt())?.label ?: ""
                                }
                            )
                        ),
                        modelProducer = incomeProducer,
                        modifier = Modifier.fillMaxWidth().height(180.dp)
                    )
                }
            }
        }

        item {
            ChartCard(title = "📉 Chi tiêu (nghìn ₫)", color = MaterialTheme.colorScheme.error) {
                ProvideVicoTheme(rememberM3VicoTheme()) {
                    CartesianChartHost(
                        chart = rememberCartesianChart(
                            rememberLineCartesianLayer(),
                            startAxis = VerticalAxis.rememberStart(),
                            bottomAxis = HorizontalAxis.rememberBottom(
                                valueFormatter = { _, x, _ ->
                                    state.trendBars.getOrNull(x.toInt())?.label ?: ""
                                }
                            )
                        ),
                        modelProducer = expenseProducer,
                        modifier = Modifier.fillMaxWidth().height(180.dp)
                    )
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Chi tiết", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    state.trendBars.reversed().forEach { bar ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(bar.label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.width(32.dp))
                            MoneyText(bar.income, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            MoneyText(bar.expense, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

// ═══════════════════════════════════════════
//  Tab 3 – So sánh (Column Chart Vico 2.x)
// ═══════════════════════════════════════════
@Composable
private fun CompareTab(state: ReportsUiState) {
    val thisMonth = state.compareThisMonth ?: return
    val lastMonth = state.compareLastMonth ?: return

    val producer = remember { CartesianChartModelProducer() }

    LaunchedEffect(state.compareThisMonth, state.compareLastMonth) {
        val incomes = listOf(lastMonth.income / 1000.0, thisMonth.income / 1000.0)
        val expenses = listOf(lastMonth.expense / 1000.0, thisMonth.expense / 1000.0)
        producer.runTransaction { columnSeries { series(incomes); series(expenses) } }
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Text("Tháng này vs Tháng trước", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }

        item {
            Card(shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    ProvideVicoTheme(rememberM3VicoTheme()) {
                        CartesianChartHost(
                            chart = rememberCartesianChart(
                                rememberColumnCartesianLayer(),
                                startAxis = VerticalAxis.rememberStart(),
                                bottomAxis = HorizontalAxis.rememberBottom(
                                    valueFormatter = { _, x, _ ->
                                        if (x.toInt() == 0) lastMonth.label else thisMonth.label
                                    }
                                )
                            ),
                            modelProducer = producer,
                            modifier = Modifier.fillMaxWidth().height(220.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        LegendDot(chartColorPalette[0], "Thu nhập")
                        LegendDot(chartColorPalette[1], "Chi tiêu")
                    }
                }
            }
        }

        item { CompareCard("📈 Thu nhập", lastMonth.income, thisMonth.income) }
        item { CompareCard("📉 Chi tiêu", lastMonth.expense, thisMonth.expense) }
    }
}

// ─────────────────────────────────────────
//  Shared composables
// ─────────────────────────────────────────
@Composable
private fun ChartCard(title: String, color: Color, content: @Composable () -> Unit) {
    Card(shape = RoundedCornerShape(20.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = color)
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun CompareCard(title: String, lastAmount: Long, thisAmount: Long) {
    val diff = thisAmount - lastAmount
    val pct = if (lastAmount > 0L) diff.toFloat() / lastAmount * 100f else 0f
    Card(shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Tháng trước", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    MoneyText(lastAmount, style = MaterialTheme.typography.bodyLarge)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Tháng này", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    MoneyText(thisAmount, style = MaterialTheme.typography.bodyLarge)
                }
            }
            Spacer(Modifier.height(6.dp))
            val sign = if (diff >= 0) "+" else ""
            Text(
                "$sign${pct.toInt()}% so với tháng trước",
                style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold,
                color = if (diff >= 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun EmptyTab(text: String) {
    Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(text, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
