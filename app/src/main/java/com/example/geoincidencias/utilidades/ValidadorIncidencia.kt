package com.example.geoincidencias.utilidades // Paquete que contiene las funcionalidades auxiliares de la aplicación.

import com.example.geoincidencias.R // Proporciona acceso a los recursos de texto utilizados para mostrar los errores de validación.
import com.example.geoincidencias.modelo.Categoria // Importa la enumeración que contiene las categorías disponibles.

// ==========================================
// VALIDADOR DE INCIDENCIAS
// ==========================================

/**
 * Contiene las reglas de validación de las incidencias.
 *
 * Comprueba que el título, la descripción y la categoría
 * cumplan los requisitos establecidos por la aplicación.
 *
 * Si un campo no es válido, devuelve un objeto
 * ErrorValidacion con el recurso de texto correspondiente.
 *
 * Si el campo cumple todos los requisitos, devuelve null.
 *
 * Centraliza las reglas de validación para evitar
 * duplicar comprobaciones en los componentes visuales.
 */
object ValidadorIncidencia { // Objeto Singleton que contiene las reglas de validación del formulario.

    // ==========================================
    // LÍMITES DE CARACTERES
    // ==========================================

    // Límites de caracteres.
    const val MIN_TITULO = 3 // Constante pública que establece el número mínimo de caracteres del título.

    const val MAX_TITULO = 80 // Constante pública que establece el número máximo de caracteres del título.

    const val MIN_DESCRIPCION = 10 // Constante pública que establece el número mínimo de caracteres de la descripción.

    const val MAX_DESCRIPCION = 500 // Constante pública que establece el número máximo de caracteres de la descripción.

    // ==========================================
    // VALIDACIÓN DEL TÍTULO
    // ==========================================

    /**
     * Comprueba que el título cumple los requisitos.
     *
     * Elimina los espacios en blanco situados al principio
     * y al final del texto antes de realizar las comprobaciones.
     *
     * Comprueba que el título no esté vacío y que su longitud
     * se encuentre entre los límites mínimo y máximo.
     *
     * Devuelve un ErrorValidacion si detecta algún problema
     * o null si el título es válido.
     */
    fun validarTitulo( // Función encargada de validar el título de una incidencia.

        titulo: String // Parámetro que contiene el título introducido por el usuario.

    ): ErrorValidacion? { // Devuelve un error de validación o null si el título es correcto.

        val texto = titulo.trim() // Variable local que almacena el título sin espacios en blanco al principio ni al final.

        return when { // Evalúa las condiciones en orden y devuelve el resultado de la primera que se cumpla.

            // ==========================================
            // TÍTULO VACÍO
            // ==========================================

            texto.isEmpty() -> { // Comprueba si el título está vacío después de eliminar los espacios exteriores.

                ErrorValidacion( // Crea un objeto que representa el error de validación.

                    R.string.error_titulo_vacio // Identificador del mensaje traducible que indica que el título está vacío.
                )
            }

            // ==========================================
            // TÍTULO DEMASIADO CORTO
            // ==========================================

            texto.length < MIN_TITULO -> { // Comprueba si el título tiene menos caracteres de los permitidos.

                ErrorValidacion(

                    R.string.error_titulo_minimo, // Identificador del mensaje que indica que el título es demasiado corto.

                    listOf(MIN_TITULO) // Lista de argumentos que permite introducir el límite mínimo dentro del mensaje traducido.
                )
            }

            // ==========================================
            // TÍTULO DEMASIADO LARGO
            // ==========================================

            texto.length > MAX_TITULO -> { // Comprueba si el título supera el número máximo de caracteres permitido.

                ErrorValidacion(

                    R.string.error_titulo_maximo, // Identificador del mensaje que indica que el título es demasiado largo.

                    listOf(MAX_TITULO) // Lista de argumentos que contiene el límite máximo de caracteres.
                )
            }

            // ==========================================
            // TÍTULO VÁLIDO
            // ==========================================

            else -> null // Devuelve null si el título cumple todos los requisitos.
        }
    }

    // ==========================================
    // VALIDACIÓN DE LA DESCRIPCIÓN
    // ==========================================

    /**
     * Comprueba que la descripción cumple los requisitos.
     *
     * Elimina los espacios en blanco situados al principio
     * y al final del texto.
     *
     * Comprueba que la descripción no esté vacía y que
     * su longitud se encuentre entre los límites establecidos.
     *
     * Devuelve un ErrorValidacion si detecta algún problema
     * o null si la descripción es válida.
     */
    fun validarDescripcion( // Función encargada de validar la descripción de una incidencia.

        descripcion: String // Parámetro que contiene la descripción introducida por el usuario.

    ): ErrorValidacion? { // Devuelve un error de validación o null si la descripción es correcta.

        val texto = descripcion.trim() // Variable local que almacena la descripción sin espacios en blanco al principio ni al final.

        return when { // Evalúa las diferentes condiciones de validación en orden.

            // ==========================================
            // DESCRIPCIÓN VACÍA
            // ==========================================

            texto.isEmpty() -> { // Comprueba si la descripción está vacía después de eliminar los espacios exteriores.

                ErrorValidacion(

                    R.string.error_descripcion_vacia // Identificador del mensaje que indica que la descripción está vacía.
                )
            }

            // ==========================================
            // DESCRIPCIÓN DEMASIADO CORTA
            // ==========================================

            texto.length < MIN_DESCRIPCION -> { // Comprueba si la descripción tiene menos caracteres de los permitidos.

                ErrorValidacion(

                    R.string.error_descripcion_minima, // Identificador del mensaje que indica que la descripción es demasiado corta.

                    listOf(MIN_DESCRIPCION) // Lista de argumentos que contiene el límite mínimo de caracteres.
                )
            }

            // ==========================================
            // DESCRIPCIÓN DEMASIADO LARGA
            // ==========================================

            texto.length > MAX_DESCRIPCION -> { // Comprueba si la descripción supera el límite máximo de caracteres.

                ErrorValidacion(

                    R.string.error_descripcion_maxima, // Identificador del mensaje que indica que la descripción es demasiado larga.

                    listOf(MAX_DESCRIPCION) // Lista de argumentos que contiene el límite máximo de caracteres.
                )
            }

            // ==========================================
            // DESCRIPCIÓN VÁLIDA
            // ==========================================

            else -> null // Devuelve null si la descripción cumple todos los requisitos.
        }
    }

    // ==========================================
    // VALIDACIÓN DE LA CATEGORÍA
    // ==========================================

    /**
     * Comprueba que se ha seleccionado una categoría.
     *
     * La categoría es un campo obligatorio del formulario.
     *
     * Si el usuario todavía no ha seleccionado ninguna,
     * devuelve el error de validación correspondiente.
     *
     * Si existe una categoría seleccionada, devuelve null.
     */
    fun validarCategoria( // Función encargada de comprobar la categoría seleccionada.

        categoria: Categoria? // Parámetro anulable que contiene la categoría seleccionada por el usuario.

    ): ErrorValidacion? { // Devuelve un error de validación o null si existe una categoría seleccionada.

        return if (categoria == null) { // Comprueba si el usuario todavía no ha seleccionado ninguna categoría.

            ErrorValidacion(

                R.string.error_categoria // Identificador del mensaje que indica que es obligatorio seleccionar una categoría.
            )

        } else {

            null // Devuelve null si existe una categoría seleccionada.
        }
    }
}