package com.force.fractals.feature.fractals.domain.geometry

/**
 * Resuelve el [FractalGenerator] correcto según el id del fractal. Permite añadir fractales
 * sumando un generador a la lista, sin tocar la presentación.
 */
class FractalGeneratorRegistry(
    private val generators: List<FractalGenerator>,
) {
    init {
        require(generators.isNotEmpty()) { "Se requiere al menos un generador" }
        require(generators.map { it.id }.toSet().size == generators.size) {
            "Hay ids de generador duplicados"
        }
    }

    /** Devuelve el generador para [id], o lanza si no hay uno registrado. */
    fun forId(id: String): FractalGenerator =
        generators.firstOrNull { it.id == id }
            ?: error("No hay generador registrado para $id")
}
