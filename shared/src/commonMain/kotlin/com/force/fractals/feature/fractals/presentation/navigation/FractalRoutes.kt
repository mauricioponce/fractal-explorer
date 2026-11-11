package com.force.fractals.feature.fractals.presentation.navigation

import kotlinx.serialization.Serializable

/** Ruta type-safe de la lista de fractales (skill `navigation-compose`). */
@Serializable
data object FractalListRoute

/** Ruta type-safe del detalle; lleva solo el id (argumento mínimo). */
@Serializable
data class FractalDetailRoute(val id: String)
