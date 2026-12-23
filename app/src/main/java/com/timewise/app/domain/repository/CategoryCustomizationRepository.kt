package com.timewise.app.domain.repository

import com.timewise.app.domain.model.CategoryCustomization
import kotlinx.coroutines.flow.Flow

interface CategoryCustomizationRepository {
    fun observeCustomizations(): Flow<Map<Long, CategoryCustomization>>
    suspend fun saveCustomization(categoryId: Long, name: String?, colorHex: String?)
    suspend fun resetCustomization(categoryId: Long)
}