package com.vision2027.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Query("SELECT * FROM accounts ORDER BY name")
    fun all(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts WHERE id = :id")
    suspend fun find(id: String): AccountEntity?

    @Query("SELECT * FROM accounts WHERE name = :name LIMIT 1")
    suspend fun findByName(name: String): AccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(a: AccountEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<AccountEntity>)
}

@Dao
interface JournalDao {
    @Query("SELECT * FROM entries ORDER BY dateIso DESC, id DESC")
    fun entries(): Flow<List<JournalEntryEntity>>

    @Query("SELECT * FROM postings")
    fun postings(): Flow<List<PostingEntity>>

    @Query("SELECT * FROM entries WHERE externalId = :ext LIMIT 1")
    suspend fun findByExternal(ext: String): JournalEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(e: JournalEntryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPostings(p: List<PostingEntity>)

    @Transaction
    suspend fun post(entry: JournalEntryEntity, postings: List<PostingEntity>) {
        if (entry.externalId != null && findByExternal(entry.externalId) != null) return
        insertEntry(entry)
        insertPostings(postings)
    }
}

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals ORDER BY status, name")
    fun all(): Flow<List<GoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(g: GoalEntity)

    @Query("DELETE FROM goals WHERE id = :id")
    suspend fun delete(id: String)
}

@Dao
interface EventDao {
    @Query("SELECT * FROM events ORDER BY dateIso")
    fun all(): Flow<List<EventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(e: EventEntity)

    @Query("DELETE FROM events WHERE id = :id")
    suspend fun delete(id: String)
}

@Dao
interface RecurringDao {
    @Query("SELECT * FROM recurring ORDER BY kind, dayOfMonth")
    fun all(): Flow<List<RecurringEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(r: RecurringEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<RecurringEntity>)
}