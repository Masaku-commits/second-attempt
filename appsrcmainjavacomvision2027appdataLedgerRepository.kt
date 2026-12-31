package com.vision2027.app.data

import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LedgerRepository @Inject constructor(private val db: AppDatabase) {

    fun accountsFlow() = db.accounts().all()
    fun entriesFlow() = db.journal().entries()
    fun postingsFlow() = db.journal().postings()
    fun goalsFlow() = db.goals().all()
    fun eventsFlow() = db.events().all()
    fun recurringFlow() = db.recurring().all()

    private suspend fun ensureAccount(name: String, type: String): AccountEntity {
        db.accounts().findByName(name)?.let { return it }
        val a = AccountEntity(UUID.randomUUID().toString(), name, type)
        db.accounts().insert(a)
        return a
    }

    suspend fun postIncome(amountMinor: Long, cashAccountId: String, incomeName: String, date: String, desc: String) {
        val inc = ensureAccount(incomeName, "income")
        val entryId = UUID.randomUUID().toString()
        db.journal().post(
            JournalEntryEntity(entryId, date, desc),
            listOf(
                PostingEntity(UUID.randomUUID().toString(), entryId, cashAccountId, "debit", amountMinor),
                PostingEntity(UUID.randomUUID().toString(), entryId, inc.id, "credit", amountMinor)
            )
        )
    }

    suspend fun postExpense(amountMinor: Long, cashAccountId: String, expenseName: String, date: String, desc: String) {
        val exp = ensureAccount(expenseName, "expense")
        val entryId = UUID.randomUUID().toString()
        db.journal().post(
            JournalEntryEntity(entryId, date, desc),
            listOf(
                PostingEntity(UUID.randomUUID().toString(), entryId, exp.id, "debit", amountMinor),
                PostingEntity(UUID.randomUUID().toString(), entryId, cashAccountId, "credit", amountMinor)
            )
        )
    }

    suspend fun postTransfer(
        amountMinor: Long, feeMinor: Long,
        fromAccountId: String, toAccountId: String,
        date: String, desc: String
    ) {
        val fees = ensureAccount("Expense: Fees", "expense")
        val entryId = UUID.randomUUID().toString()
        val postings = mutableListOf(
            PostingEntity(UUID.randomUUID().toString(), entryId, toAccountId, "debit", amountMinor),
            PostingEntity(UUID.randomUUID().toString(), entryId, fromAccountId, "credit", amountMinor + feeMinor)
        )
        if (feeMinor > 0) {
            postings.add(PostingEntity(UUID.randomUUID().toString(), entryId, fees.id, "debit", feeMinor))
        }
        db.journal().post(JournalEntryEntity(entryId, date, desc), postings)
    }

    suspend fun saveGoal(g: GoalEntity) = db.goals().insert(g)
    suspend fun deleteGoal(id: String) = db.goals().delete(id)
    suspend fun saveEvent(e: EventEntity) = db.events().insert(e)
    suspend fun deleteEvent(id: String) = db.events().delete(id)

    suspend fun applySeed(seed: SeedData) {
        db.accounts().insertAll(seed.accounts)
        db.recurring().insertAll(seed.recurring)
        seed.goals.forEach { db.goals().insert(it) }
    }
}