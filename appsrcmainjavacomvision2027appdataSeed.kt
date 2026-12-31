package com.vision2027.app.data

import java.util.UUID

data class SeedData(
    val accounts: List<AccountEntity>,
    val recurring: List<RecurringEntity>,
    val goals: List<GoalEntity>
)

/**
 * FICTIONAL defaults. Safe to commit. The user's real figures are NOT here.
 * Every number is editable after onboarding; every field is provisional.
 */
object FictionalSeed {
    fun build(): SeedData {
        fun acc(name: String, type: String, isCash: Boolean = false) =
            AccountEntity(UUID.randomUUID().toString(), name, type, 0L, isCash)

        val cash = acc("Cash", "asset", isCash = true)
        val savings = acc("Savings", "asset", isCash = true)
        val income1 = acc("Income: Salary", "income")
        val income2 = acc("Income: Side work", "income")
        val exp = listOf(
            "Expense: Rent", "Expense: Food", "Expense: Transport", "Expense: Utilities",
            "Expense: Other", "Expense: Interest", "Expense: Fees"
        ).map { acc(it, "expense") }
        val loans = listOf("Loan: Sample A", "Loan: Sample B").map { acc(it, "liability") }
        val equity = acc("Equity: Opening", "equity")

        val recurring = listOf(
            RecurringEntity(UUID.randomUUID().toString(), "Salary", 6000000L, "income", 15, true, "Fictional example"),
            RecurringEntity(UUID.randomUUID().toString(), "Side work", 4500000L, "income", 25, true, "Fictional example"),
            RecurringEntity(UUID.randomUUID().toString(), "Rent", 1200000L, "bill", 1, true, ""),
            RecurringEntity(UUID.randomUUID().toString(), "Food", 800000L, "bill", 10, true, ""),
            RecurringEntity(UUID.randomUUID().toString(), "Transport", 500000L, "bill", 20, true, ""),
            RecurringEntity(UUID.randomUUID().toString(), "Utilities", 300000L, "bill", 5, true, "")
        )

        val goals = listOf(
            GoalEntity(
                UUID.randomUUID().toString(), "Emergency fund", "Savings", "savings",
                10000000L, null, "Active", 0L, "Fictional 3-month essentials"
            ),
            GoalEntity(
                UUID.randomUUID().toString(), "Clear Sample A", "Debt", "savings",
                5000000L, "2027-06-30", "Active", 0L, "Fictional loan"
            ),
            GoalEntity(
                UUID.randomUUID().toString(), "Weekend trip", "Travel", "trip",
                2000000L, "2027-04-01", "Active", 0L, "Fictional example"
            )
        )

        return SeedData(
            accounts = listOf(cash, savings, equity, income1, income2) + exp + loans,
            recurring = recurring,
            goals = goals
        )
    }
}