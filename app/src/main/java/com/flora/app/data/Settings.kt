package com.flora.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "flora_settings")

object Settings {
    val NAME = stringPreferencesKey("name")
    val CITY = stringPreferencesKey("city")
    val NOTIF = booleanPreferencesKey("notif")
}
