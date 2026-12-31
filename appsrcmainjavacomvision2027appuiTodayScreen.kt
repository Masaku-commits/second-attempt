package com.vision2027.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vision2027.app.data.RecurringEntity
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun TodayScreen(state: UiState) {
    val balances = computeBalances(state)
    val totalCash = state.accounts.filter { it.isCash }.sumOf { balances[it.id] ?: 0L }
    val nextPayday = findNextRecurring(state.recurring.filter { it.kind == "income" && it.confirmed }, LocalDate.now())
    val nextBill = findNextRecurring(state.recurring.filter { it.kind == "bill" && it.confirmed }, LocalDate.now())

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Cash today", style = MaterialTheme.typography.labelMedium)
                Text(formatKes(totalCash), style = MaterialTheme.typography.headlineMedium)
                if (state.openingMinor == null || state.reserveMinor == null) {
                    Text(
                        "Provisional: opening cash or reserve not set",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Next payday", style = MaterialTheme.typography.labelMedium)
                if (nextPayday == null) {
                    Text("No confirmed income schedules", style = MaterialTheme.typography.bodyMedium)
                } else {
                    Text(
                        "${nextPayday.first.name} — ${formatKes(nextPayday.first.amountMinor)}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text("on ${nextPayday.second}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Next bill", style = MaterialTheme.typography.labelMedium)
                if (nextBill == null) {
                    Text("No confirmed bills", style = MaterialTheme.typography.bodyMedium)
                } else {
                    Text(
                        "${nextBill.first.name} — ${formatKes(nextBill.first.amountMinor)}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text("on ${nextBill.second}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Goals", style = MaterialTheme.typography.labelMedium)
                if (state.goals.isEmpty()) {
                    Text("No goals yet. Add one on the Vision tab.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    state.goals.take(4).forEach { g ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(g.name)
                            Text(if (g.targetMinor != null) formatKes(g.targetMinor) else "Get estimate")
                        }
                    }
                }
            }
        }
        Text(
            "Milestone A1 slice. Forecast engine, M-PESA import, reconciliation, loan wizard, " +
            "cost research, command bar and full Life modules are not built yet.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

fun findNextRecurring(
    recs: List<RecurringEntity>,
    today: LocalDate
): Pair<RecurringEntity, LocalDate>? {
    var best: Pair<RecurringEntity, LocalDate>? = null
    for (r in recs) {
        val ym = YearMonth.from(today)
        val d = minOf(r.dayOfMonth, ym.lengthOfMonth())
        var cand = LocalDate.of(ym.year, ym.monthValue, d)
        if (cand.isBefore(today)) {
            val nm = ym.plusMonths(1)
            cand = LocalDate.of(nm.year, nm.monthValue, minOf(r.dayOfMonth, nm.lengthOfMonth()))
        }
        if (best == null || cand.isBefore(best.second)) best = r to cand
    }
    return best
}