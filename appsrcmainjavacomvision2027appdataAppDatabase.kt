package com.vision2027.app.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        AccountEntity::class,
        JournalEntryEntity::class,
        PostingEntity::class,
        GoalEntity::class,
        EventEntity::class,
        RecurringEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun accounts(): AccountDao
    abstract fun journal(): JournalDao
    abstract fun goals(): GoalDao
    abstract fun events(): EventDao
    abstract fun recurring(): RecurringDao
}