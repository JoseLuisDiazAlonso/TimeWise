package com.timewise.app.domain.model

/**
 * Personalización de una categoría por defecto.
 * categoryId es el "DNI" (el mismo que guarda la tarea en Room) y NUNCA cambia.
 * name/colorHex == null -> se usa el valor por defecto.
 */
data class CategoryCustomization(
    val categoryId: Long,
    val name: String? = null,
    val colorHex: String? = null
)