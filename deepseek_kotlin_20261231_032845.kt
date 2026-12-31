package com.vision2027.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("vision2027_prefs")

class OnboardingStore(private val ctx: Context) {
    private val KEY_DONE = booleanPreferencesKey("onboarding_done")
    private val KEY_OPENING = stringPreferencesKey("opening_cash_minor")
    private val KEY_RESERVE = stringPreferencesKey("reserve_minor")

    val onboardingDone: Flow<Boolean> = ctx.dataStore.data.map { it[KEY_DONE] ?: false }
    val openingCashMinor: Flow<Long?> = ctx.dataStore.data.map { it[KEY_OPENING]?.toLongOrNull() }
    val reserveMinor: Flow<Long?> = ctx.dataStore.data.map { it[KEY_RESERVE]?.toLongOrNull() }

    suspend fun setOnboardingDone(v: Boolean) {
        ctx.dataStore.edit { it[KEY_DONE] = v }
    }

    suspend fun setOpeningCash(v: Long?) {
        ctx.dataStore.edit { prefs ->
            if (v == null) prefs.remove(KEY_OPENING) else prefs[KEY_OPENING] = v.toString()
        }
    }

    suspend fun setReserve(v: Long?) {
        ctx.dataStore.edit { prefs ->
            if (v == null) prefs.remove(KEY_RESERVE) else prefs[KEY_RESERVE] = v.toString()
        }
    }
}