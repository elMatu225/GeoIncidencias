package com.example.geoincidencias.modelo // Paquete encargado de definir los modelos de datos de la aplicación.

import androidx.annotation.StringRes // Permite identificar propiedades que almacenan identificadores de recursos de texto.
import com.example.geoincidencias.R // Proporciona acceso a los recursos de la aplicación.

// ==========================================
// ESTADOS DE LAS INCIDENCIAS
// ==========================================

/**
 * Estados posibles de una incidencia.
 *
 * Define las diferentes situaciones en las que
 * puede encontrarse una incidencia registrada.
 *
 * Permite realizar un seguimiento de su resolución,
 * filtrar las incidencias y diferenciarlas visualmente.
 *
 * Cada estado tiene asociado un recurso de texto
 * para permitir su traducción a diferentes idiomas.
 */
enum class Estado( // Enumeración que define los estados disponibles.

    @StringRes // Indica que el valor entero corresponde a un recurso de texto.
    val nombreRes: Int // Propiedad pública e inmutable que almacena el identificador del texto traducible.

) {

    // ==========================================
    // ESTADOS DISPONIBLES
    // ==========================================

    PENDIENTE(R.string.estado_pendiente), // La incidencia está registrada, pero todavía no se ha resuelto ni se está gestionando.

    EN_PROCESO(R.string.estado_en_proceso), // La incidencia está siendo gestionada o se está trabajando en su resolución.

    RESUELTA(R.string.estado_resuelta) // La incidencia ha sido solucionada.
}