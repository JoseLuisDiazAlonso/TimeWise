package com.timewise.app.ui.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.timewise.app.domain.usecase.category.ResetCategoryCustomizationUseCase
import com.timewise.app.domain.usecase.category.SaveCategoryCustomizationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoryEditorViewModel @Inject constructor(
    private val saveCategoryCustomization: SaveCategoryCustomizationUseCase,
    private val resetCategoryCustomization: ResetCategoryCustomizationUseCase
) : ViewModel() {

    fun onSave(categoryId: Long, name: String?, colorHex: String?) {
        viewModelScope.launch { saveCategoryCustomization(categoryId, name, colorHex) }
    }

    fun onReset(categoryId: Long) {
        viewModelScope.launch { resetCategoryCustomization(categoryId) }
    }
}