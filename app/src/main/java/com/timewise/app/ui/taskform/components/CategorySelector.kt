package com.timewise.app.ui.taskform.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.timewise.app.ui.category.displayColor
import com.timewise.app.ui.category.displayName
import com.timewise.app.ui.taskform.CategoryOption
import com.timewise.app.ui.taskform.availableCategories

@Composable
fun CategorySelector(
    selected: CategoryOption,
    onCategorySelected: (CategoryOption) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(count = availableCategories.size) { index ->
            val category = availableCategories[index]
            FilterChip(
                modifier = Modifier.testTag("category_option_$index"),
                selected = category.id == selected.id,
                onClick = { onCategorySelected(category) },
                label = { Text(text = category.displayName()) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = category.displayColor()
                )
            )
        }
    }
}