package com.example.geoincidencias.utilidades // Paquete que contiene las herramientas y funcionalidades auxiliares de la aplicación.

import androidx.annotation.StringRes // Permite indicar que un entero representa un identificador de recurso de texto.

// ==========================================
// MODELO DE ERRORES DE VALIDACIÓN
// ==========================================

/**
 * Representa un error de validación traducible.
 *
 * Almacena el identificador del mensaje de error
 * en lugar de almacenar directamente el texto.
 *
 * También permite incluir argumentos dinámicos,
 * como los límites mínimos y máximos de caracteres.
 *
 * De esta manera, podemos mostrar los errores
 * en el idioma actual del dispositivo.
 */
data class ErrorValidacion( // Clase de datos que agrupa la información de un error de validación.

    @StringRes // Indica que la propiedad debe contener un identificador de recurso de texto.
    val mensajeRes: Int, // Propiedad pública e inmutable que almacena el identificador del mensaje de error.

    val argumentos: List<Any> = emptyList() // Lista de argumentos que se introducirán en el mensaje. Por defecto, la lista está vacía.
)