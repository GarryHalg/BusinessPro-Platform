package com.businesspro.platform.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class DataStoreManager @Inject constructor(private val context: Context) {

    companion object {
        private val COMPANY_ID = stringPreferencesKey("company_id")
        private val AUTH_TOKEN = stringPreferencesKey("auth_token")
    }

    val companyId: Flow<String?> = context.dataStore.data.map { it[COMPANY_ID] }

    suspend fun saveCompanyId(id: String) {
        context.dataStore.edit { it[COMPANY_ID] = id }
    }

    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }
}
