package com.vision2027.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vision2027.app.data.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class UiState(
    val accounts: List<AccountEntity> = emptyList(),
    val entries: List<JournalEntryEntity> = emptyList(),
    val postings: List<PostingEntity> = emptyList(),
    val goals: List<GoalEntity> = emptyList(),
    val events: List<EventEntity> = emptyList(),
    val recurring: List<RecurringEntity> = emptyList(),
    val onboardingDone: Boolean? = null,
    val openingMinor: Long? = null,
    val reserveMinor: Long? = null
)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repo: LedgerRepository,
    private val onboarding: OnboardingStore
) : ViewModel() {

    val state: StateFlow<UiState> = combine(
        combine(repo.accountsFlow(), repo.entriesFlow(), repo.postingsFlow()) { a, e, p -> Triple(a, e, p) },
        combine(repo.goalsFlow(), repo.eventsFlow(), repo.recurringFlow()) { g, ev, r -> Triple(g, ev, r) },
        combine(onboarding.onboardingDone, onboarding.openingCashMinor, onboarding.reserveMinor) { d, o, r -> Triple(d, o, r) }
    ) { t1, t2, t3 ->
        UiState(
            accounts = t1.first,
            entries = t1.second,
            postings = t1.third,
            goals = t2.first,
            events = t2.second,
            recurring = t2.third,
            onboardingDone = t3.first,
            openingMinor = t3.second,
            reserveMinor = t3.third
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState())

    fun completeOnboarding(applySeed: Boolean, openingMinor: Long?, reserveMinor: Long?) {
        viewModelScope.launch {
            if (applySeed) repo.applySeed(FictionalSeed.build())
            onboarding.setOpeningCash(openingMinor)
            onboarding.setReserve(reserveMinor)
            onboarding.setOnboardingDone(true)
        }
    }

    fun addGoal(name: String, targetMinor: Long?, deadline: String?, kind: String = "savings") {
        viewModelScope.launch {
            repo.saveGoal(
                GoalEntity(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    category = "General",
                    kind = kind,
                    targetMinor = targetMinor,
                    deadline = deadline,
                    status = "Active",
                    allocatedMinor = 0L,
                    notes = ""
                )
            )
        }
    }

    fun deleteGoal(id: String) {
        viewModelScope.launch { repo.deleteGoal(id) }
    }

    fun addEvent(title: String, dateIso: String, costMinor: Long) {
        viewModelScope.launch {
            repo.saveEvent(EventEntity(UUID.randomUUID().toString(), title, dateIso, costMinor))
        }
    }

    fun deleteEvent(id: String) {
        viewModelScope.launch { repo.deleteEvent(id) }
    }

    fun addIncome(amountMinor: Long, cashAccountId: String, incomeName: String, date: String, desc: String) {
        viewModelScope.launch { repo.postIncome(amountMinor, cashAccountId, incomeName, date, desc) }
    }

    fun addExpense(amountMinor: Long, cashAccountId: String, expenseName: String, date: String, desc: String) {
        viewModelScope.launch { repo.postExpense(amountMinor, cashAccountId, expenseName, date, desc) }
    }

    fun addTransfer(
        amountMinor: Long, feeMinor: Long,
        fromId: String, toId: String,
        date: String, desc: String
    ) {
        viewModelScope.launch { repo.postTransfer(amountMinor, feeMinor, fromId, toId, date, desc) }
    }
}