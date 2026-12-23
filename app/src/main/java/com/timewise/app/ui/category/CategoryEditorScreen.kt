package com.timewise.app.ui.category

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.timewise.app.R
import com.timewise.app.ui.common.ResponsiveScrollableScreen
import com.timewise.app.ui.taskform.CategoryOption
import com.timewise.app.ui.taskform.availableCategories
import com.timewise.app.ui.timeblocking.toHexString

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryEditorScreen(
    onNavigateBack: () -> Unit,
    viewModel: CategoryEditorViewModel = hiltViewModel()
) {
    var editingCategoryId by rememberSaveable { mutableStateOf<Int?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.category_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        ResponsiveScrollableScreen(modifier = Modifier.padding(padding)) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.category_editor_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                )
                availableCategories.forEach { option ->
                    CategoryRow(option = option, onClick = { editingCategoryId = option.id })
                    HorizontalDivider()
                }
            }
        }
    }

    val editingOption = availableCategories.find { it.id == editingCategoryId }
    if (editingOption != null) {
        CategoryEditDialog(
            option = editingOption,
            onDismiss = { editingCategoryId = null },
            onSave = { name, colorHex ->
                viewModel.onSave(editingOption.id.toLong(), name, colorHex)
                editingCategoryId = null
            },
            onReset = {
                viewModel.onReset(editingOption.id.toLong())
                editingCategoryId = null
            }
        )
    }
}

@Composable
private fun CategoryRow(option: CategoryOption, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .testTag("category_editor_row_${option.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(option.displayColor(), CircleShape)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = option.displayName(),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Filled.Edit,
            contentDescription = stringResource(R.string.category_edit),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryEditDialog(
    option: CategoryOption,
    onDismiss: () -> Unit,
    onSave: (name: String?, colorHex: String?) -> Unit,
    onReset: () -> Unit
) {
    val defaultName = stringResource(option.labelRes)
    val defaultHex = option.toHexString()
    val currentName = option.displayName()
    val currentHex = option.displayColor().toHex()

    var name by rememberSaveable(option.id) { mutableStateOf(currentName) }
    var selectedHex by rememberSaveable(option.id) { mutableStateOf(currentHex) }
    var nameError by rememberSaveable(option.id) { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.category_edit)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        nameError = false
                    },
                    label = { Text(stringResource(R.string.category_name_label)) },
                    placeholder = { Text(stringResource(R.string.category_name_hint)) },
                    isError = nameError,
                    supportingText = if (nameError) {
                        { Text(stringResource(R.string.error_category_name_empty)) }
                    } else null,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("category_name_field")
                )
                Text(
                    text = stringResource(R.string.category_color_label),
                    style = MaterialTheme.typography.labelMedium
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    categoryColorPalette.forEach { color ->
                        val hex = color.toHex()
                        ColorSwatch(
                            color = color,
                            selected = hex.equals(selectedHex, ignoreCase = true),
                            onClick = { selectedHex = hex }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val trimmed = name.trim()
                if (trimmed.isEmpty()) {
                    nameError = true
                    return@TextButton
                }
                // null = "valor por defecto": así una categoría no renombrada sigue traducida
                val nameToSave = if (trimmed == defaultName) null else trimmed
                val hexToSave = if (selectedHex.equals(defaultHex, ignoreCase = true)) null else selectedHex
                onSave(nameToSave, hexToSave)
            }) {
                Text(stringResource(R.string.btn_save))
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onReset) { Text(stringResource(R.string.category_reset)) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
            }
        }
    )
}

@Composable
private fun ColorSwatch(color: Color, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .background(color, CircleShape)
            .border(
                width = if (selected) 3.dp else 0.dp,
                color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(imageVector = Icons.Filled.Check, contentDescription = null, tint = Color.White)
        }
    }
}