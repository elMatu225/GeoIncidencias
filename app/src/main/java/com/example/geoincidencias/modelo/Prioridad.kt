package com.example.geoincidencias.modelo // Paquete encargado de definir los modelos de datos de la aplicación.

import androidx.annotation.StringRes // Permite indicar que un entero representa un identificador de recurso de texto.
import com.example.geoincidencias.R // Proporciona acceso a los recursos de la aplicación.

// ==========================================
// PRIORIDADES DE LAS INCIDENCIAS
// ==========================================

/**
 * Niveles de prioridad de una incidencia.
 *
 * Permite diferenciar las incidencias normales
 * de aquellas que requieren una atención urgente.
 *
 * Se utiliza para clasificar, filtrar y diferenciar
 * visualmente las incidencias registradas.
 *
 * También se utiliza junto con el acelerómetro
 * para alternar la prioridad al agitar el dispositivo.
 *
 * Cada prioridad tiene asociado un recurso de texto
 * que permite mostrar su nombre traducido.
 */
enum class Prioridad( // Enumeración que define los niveles de prioridad disponibles.

    @StringRes // Indica que la propiedad almacena un identificador de recurso de texto.
    val nombreRes: Int // Propiedad pública e inmutable que contiene el identificador del texto traducible.

) {

    // ==========================================
    // NIVELES DE PRIORIDAD DISPONIBLES
    // ==========================================

    NORMAL(R.string.prioridad_normal), // Incidencia que puede gestionarse siguiendo el procedimiento habitual.

    URGENTE(R.string.prioridad_urgente) // Incidencia que requiere una atención prioritaria.
}