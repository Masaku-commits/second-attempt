package com.vision2027.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String, // asset | liability | income | expense | equity
    val openingMinor: Long = 0L,
    val isCash: Boolean = false
)

@Entity(tableName = "entries")
data class JournalEntryEntity(
    @PrimaryKey val id: String,
    val dateIso: String,
    val description: String,
    val externalId: String? = null
)

@Entity(
    tableName = "postings",
    foreignKeys = [
        ForeignKey(
            entity = JournalEntryEntity::class,
            parentColumns = ["id"],
            childColumns = ["entryId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("entryId"), Index("accountId")]
)
data class PostingEntity(
    @PrimaryKey val id: String,
    val entryId: String,
    val accountId: String,
    val side: String, // debit | credit
    val amountMinor: Long,
    val currency: String = "KES"
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String = "General",
    val kind: String = "savings", // savings | trip | gift
    val targetMinor: Long? = null,
    val deadline: String? = null,
    val status: String = "Active",
    val allocatedMinor: Long = 0L,
    val notes: String = ""
)

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey val id: String,
    val title: String,
    val dateIso: String,
    val costMinor: Long = 0L,
    val status: String = "planned",
    val notes: String = ""
)

@Entity(tableName = "recurring")
data class RecurringEntity(
    @PrimaryKey val id: String,
    val name: String,
    val amountMinor: Long,
    val kind: String, // income | bill
    val dayOfMonth: Int,
    val confirmed: Boolean = true,
    val note: String = ""
)