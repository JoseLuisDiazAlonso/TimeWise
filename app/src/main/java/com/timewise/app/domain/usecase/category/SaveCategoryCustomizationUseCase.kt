package com.timewise.app.domain.usecase.category

import com.timewise.app.domain.repository.CategoryCustomizationRepository
import javax.inject.Inject

class SaveCategoryCustomizationUseCase @Inject constructor(
    private val repository: CategoryCustomizationRepository
) {
    suspend operator fun invoke(categoryId: Long, name: String?, colorHex: String?) {
        val cleanName = name?.trim()
        require(cleanName == null || cleanName.isNotEmpty()) {
            "El nombre de la categoría no puede estar vacío"
        }
        if (cleanName == null && colorHex == null) {
            repository.resetCustomization(categoryId)
        } else {
            repository.saveCustomization(categoryId, cleanName, colorHex)
        }
    }
}