package com.timewise.app.domain.usecase.category

import com.timewise.app.domain.repository.CategoryCustomizationRepository
import javax.inject.Inject

class ResetCategoryCustomizationUseCase @Inject constructor(
    private val repository: CategoryCustomizationRepository
) {
    suspend operator fun invoke(categoryId: Long) =
        repository.resetCustomization(categoryId)
}