package com.timewise.app.ui.category

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import com.timewise.app.domain.model.CategoryCustomization
import com.timewise.app.ui.taskform.CategoryOption
import com.timewise.app.ui.taskform.availableCategories
import com.timewise.app.ui.timeblocking.toHexString

/** Se rellena una vez en MainActivity y queda disponible en todo Compose. */
val LocalCategoryCustomizations = compositionLocalOf<Map<Long, CategoryCustomization>> { emptyMap() }

@Composable
fun CategoryOption.displayName(): String =
    LocalCategoryCustomizations.current[id.toLong()]?.name ?: stringResource(labelRes)

@Composable
fun CategoryOption.displayColor(): Color =
    LocalCategoryCustomizations.current[id.toLong()]?.colorHex?.toComposeColorOrNull() ?: color

/** Para TimeBlocks: el hex guardado es el color POR DEFECTO (el "DNI"). */
@Composable
fun resolveCategoryColor(storedHex: String): Color {
    val option = categoryOptionForHexOrNull(storedHex)
    return option?.displayColor() ?: storedHex.toComposeColorOrNull() ?: Color.Gray
}

fun categoryOptionForHexOrNull(hex: String): CategoryOption? =
    availableCategories.find { it.toHexString().equals(hex, ignoreCase = true) }

fun String.toComposeColorOrNull(): Color? =
    runCatching { Color(android.graphics.Color.parseColor(this)) }.getOrNull()

fun Color.toHex(): String = String.format("#%06X", 0xFFFFFF and toArgb())