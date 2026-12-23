package com.timewise.app.domain.usecase.category

import com.timewise.app.domain.model.CategoryCustomization
import com.timewise.app.domain.repository.CategoryCustomizationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveCategoryCustomizationsUseCase @Inject constructor(
    private val repository: CategoryCustomizationRepository
) {
    operator fun invoke(): Flow<Map<Long, CategoryCustomization>> =
        repository.observeCustomizations()
}