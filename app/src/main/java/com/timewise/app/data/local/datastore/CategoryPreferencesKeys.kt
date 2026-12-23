package com.timewise.app.data.local.datastore

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey

object CategoryPreferencesKeys {
    const val NAME_PREFIX = "category_name_"
    const val COLOR_PREFIX = "category_color_"

    fun nameKey(categoryId: Long): Preferences.Key<String> =
        stringPreferencesKey("$NAME_PREFIX$categoryId")

    fun colorKey(categoryId: Long): Preferences.Key<String> =
        stringPreferencesKey("$COLOR_PREFIX$categoryId")
}