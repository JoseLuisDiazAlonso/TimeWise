package com.timewise.app.ui.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.timewise.app.domain.model.CategoryCustomization
import com.timewise.app.domain.usecase.category.ObserveCategoryCustomizationsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class CategoryCustomizationsViewModel @Inject constructor(
    observeCategoryCustomizations: ObserveCategoryCustomizationsUseCase
) : ViewModel() {

    val customizations: StateFlow<Map<Long, CategoryCustomization>> =
        observeCategoryCustomizations()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyMap()
            )
}