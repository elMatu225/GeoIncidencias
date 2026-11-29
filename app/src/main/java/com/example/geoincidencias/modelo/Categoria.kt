package com.example.geoincidencias.modelo // Paquete encargado de definir los modelos de datos de la aplicación.

import androidx.annotation.StringRes // Permite indicar que un valor entero representa un identificador de un recurso de texto.
import com.example.geoincidencias.R // Proporciona acceso a los recursos de la aplicación, incluidos los textos traducidos.

// ==========================================
// CATEGORÍAS DE LAS INCIDENCIAS
// ==========================================

/**
 * Categorías disponibles para las incidencias.
 *
 * Define un conjunto cerrado de categorías que
 * permiten clasificar las incidencias del centro educativo.
 *
 * Cada categoría tiene asociado un identificador de recurso
 * de texto para mostrar su nombre en el idioma del dispositivo.
 *
 * El nombre interno de la enumeración permanece independiente
 * del idioma utilizado en la interfaz.
 */
enum class Categoria( // Enumeración que define las categorías disponibles.

    @StringRes // Indica que la propiedad debe contener un identificador de recurso de texto.
    val nombreRes: Int // Propiedad pública e inmutable que almacena el identificador del texto traducible.

) {

    // ==========================================
    // CATEGORÍAS DISPONIBLES
    // ==========================================

    INFORMATICA(R.string.categoria_informatica), // Incidencias relacionadas con equipos informáticos, software y dispositivos tecnológicos.

    LIMPIEZA(R.string.categoria_limpieza), // Incidencias relacionadas con la limpieza de las instalaciones.

    MANTENIMIENTO(R.string.categoria_mantenimiento), // Incidencias relacionadas con reparaciones y mantenimiento general.

    ELECTRICIDAD(R.string.categoria_electricidad), // Incidencias relacionadas con instalaciones y problemas eléctricos.

    MOBILIARIO(R.string.categoria_mobiliario), // Incidencias relacionadas con mesas, sillas y otros elementos del mobiliario.

    SEGURIDAD(R.string.categoria_seguridad), // Incidencias relacionadas con la seguridad del centro educativo.

    OTROS(R.string.categoria_otros) // Incidencias que no pertenecen a ninguna de las categorías anteriores.
}