package com.timewise.app.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.timewise.app.core.di.UserPreferenceDataStore
import com.timewise.app.data.local.datastore.CategoryPreferencesKeys
import com.timewise.app.domain.model.CategoryCustomization
import com.timewise.app.domain.repository.CategoryCustomizationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CategoryCustomizationRepositoryImpl @Inject constructor(
    @UserPreferenceDataStore private val dataStore: DataStore<Preferences>
) : CategoryCustomizationRepository {

    override fun observeCustomizations(): Flow<Map<Long, CategoryCustomization>> =
        dataStore.data
            .map { prefs -> prefs.toCustomizations() }
            .distinctUntilChanged()

    override suspend fun saveCustomization(categoryId: Long, name: String?, colorHex: String?) {
        dataStore.edit { prefs ->
            val nameKey = CategoryPreferencesKeys.nameKey(categoryId)
            val colorKey = CategoryPreferencesKeys.colorKey(categoryId)
            if (name != null) prefs[nameKey] = name else prefs.remove(nameKey)
            if (colorHex != null) prefs[colorKey] = colorHex else prefs.remove(colorKey)
        }
    }

    override suspend fun resetCustomization(categoryId: Long) {
        dataStore.edit { prefs ->
            prefs.remove(CategoryPreferencesKeys.nameKey(categoryId))
            prefs.remove(CategoryPreferencesKeys.colorKey(categoryId))
        }
    }

    private fun Preferences.toCustomizations(): Map<Long, CategoryCustomization> {
        val result = mutableMapOf<Long, CategoryCustomization>()
        asMap().forEach { (key, value) ->
            val keyName = key.name
            val text = value as? String ?: return@forEach
            when {
                keyName.startsWith(CategoryPreferencesKeys.NAME_PREFIX) -> {
                    val id = keyName.removePrefix(CategoryPreferencesKeys.NAME_PREFIX).toLongOrNull()
                        ?: return@forEach
                    val current = result[id] ?: CategoryCustomization(categoryId = id)
                    result[id] = current.copy(name = text)
                }
                keyName.startsWith(CategoryPreferencesKeys.COLOR_PREFIX) -> {
                    val id = keyName.removePrefix(CategoryPreferencesKeys.COLOR_PREFIX).toLongOrNull()
                        ?: return@forEach
                    val current = result[id] ?: CategoryCustomization(categoryId = id)
                    result[id] = current.copy(colorHex = text)
                }
            }
        }
        return result
    }
}