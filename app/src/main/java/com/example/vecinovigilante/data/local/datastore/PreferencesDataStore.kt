package com.example.vecinovigilante.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.vecinovigilante.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class PreferencesDataStore(private val context: Context) {

    private object Keys {
        val SEARCH_RADIUS = doublePreferencesKey("search_radius_km")
        val SELECTED_CATEGORY = stringPreferencesKey("selected_category")
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val MAP_STYLE_NUMBER = intPreferencesKey("map_style_number")
    }

    val userPreferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            searchRadiusKm = prefs[Keys.SEARCH_RADIUS] ?: 5.0,
            selectedCategory = prefs[Keys.SELECTED_CATEGORY],
            isDarkMode = prefs[Keys.IS_DARK_MODE] ?: false,
            mapStyleNumber = prefs[Keys.MAP_STYLE_NUMBER] ?: 1
        )
    }

    suspend fun saveSearchRadius(radiusKm: Double) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SEARCH_RADIUS] = radiusKm
        }
    }

    suspend fun saveSelectedCategory(category: String?) {
        context.dataStore.edit { prefs ->
            if (category == null) {
                prefs.remove(Keys.SELECTED_CATEGORY)
            } else {
                prefs[Keys.SELECTED_CATEGORY] = category
            }
        }
    }

    suspend fun saveDarkMode(isDarkMode: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_DARK_MODE] = isDarkMode
        }
    }

    suspend fun saveMapStyleNumber(mapStyleNumber: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.MAP_STYLE_NUMBER] = mapStyleNumber
        }
    }
}
