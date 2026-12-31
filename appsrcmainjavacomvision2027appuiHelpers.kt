package com.vision2027.app.ui

import java.util.Locale

fun formatKes(minor: Long): String {
    val negative = minor < 0
    val abs = kotlin.math.abs(minor)
    val units = abs / 100
    val cents = abs % 100
    val base = String.format(Locale("en", "KE"), "%,d", units)
    val s = if (cents == 0L) "KES $base" else "KES $base.%02d".format(cents)
    return if (negative) "-$s" else s
}

fun computeBalances(state: UiState): Map<String, Long> {
    val accById = state.accounts.associateBy { it.id }
    val out = mutableMapOf<String, Long>()
    state.accounts.forEach { out[it.id] = it.openingMinor }
    for (p in state.postings) {
        val acc = accById[p.accountId] ?: continue
        val debitNormal = acc.type in listOf("asset", "expense")
        val delta = when {
            debitNormal && p.side == "debit" -> p.amountMinor
            debitNormal -> -p.amountMinor
            p.side == "credit" -> p.amountMinor
            else -> -p.amountMinor
        }
        out[acc.id] = (out[acc.id] ?: 0L) + delta
    }
    return out
}