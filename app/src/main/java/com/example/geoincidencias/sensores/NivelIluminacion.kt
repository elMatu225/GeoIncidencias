package com.example.geoincidencias.sensores // Paquete que contiene las funcionalidades relacionadas con los sensores.

import androidx.annotation.StringRes // Permite indicar que un entero representa un identificador de recurso de texto.
import com.example.geoincidencias.R // Proporciona acceso a los recursos de texto de la aplicación.

// ==========================================
// NIVELES DE ILUMINACIÓN AMBIENTAL
// ==========================================

/**
 * Representa los distintos niveles de iluminación
 * ambiental que puede detectar la aplicación.
 *
 * Cada nivel contiene un identificador de recurso
 * de texto para poder mostrar su nombre traducido
 * al idioma actual del dispositivo.
 *
 * También contiene las reglas necesarias para
 * clasificar una lectura expresada en lux.
 */
enum class NivelIluminacion( // Enumeración que define los niveles de iluminación disponibles.

    @StringRes val nombreRes: Int // Propiedad pública e inmutable que contiene el identificador del nombre traducible del nivel.

) {

    // ==========================================
    // NIVELES DISPONIBLES
    // ==========================================

    BAJA(R.string.iluminacion_baja), // Representa una intensidad luminosa inferior a 100 lux.

    NORMAL(R.string.iluminacion_normal), // Representa una intensidad luminosa igual o superior a 100 lux e inferior a 1000 lux.

    ALTA(R.string.iluminacion_alta); // Representa una intensidad luminosa igual o superior a 1000 lux.

    // ==========================================
    // CLASIFICACIÓN DE LAS LECTURAS
    // ==========================================

    companion object { // Permite acceder a las constantes y funciones de clasificación desde la propia enumeración.

        // Límites de iluminación expresados en lux.
        private const val LIMITE_BAJA = 100f // Constante privada que establece el límite entre iluminación baja y normal.

        private const val LIMITE_ALTA = 1000f // Constante privada que establece el límite entre iluminación normal y alta.

        /**
         * Clasifica una lectura del sensor según
         * su intensidad luminosa.
         *
         * Descarta las lecturas negativas o no finitas
         * antes de realizar la clasificación.
         *
         * Devuelve el nivel de iluminación correspondiente
         * o null si la lectura no es válida.
         */
        fun obtenerNivel( // Función pública encargada de clasificar una lectura.

            lux: Float // Parámetro que contiene la intensidad luminosa expresada en lux.

        ): NivelIluminacion? { // Devuelve un nivel de iluminación o null si la lectura es incorrecta.

            // Descartamos lecturas incorrectas.
            if (!lux.isFinite() || lux < 0f) { // Comprueba si el valor es infinito, NaN o negativo.

                return null // Finaliza la función indicando que la lectura no es válida.
            }

            return when { // Evalúa las condiciones en orden y devuelve el nivel correspondiente.

                lux < LIMITE_BAJA -> BAJA // Clasifica como baja cualquier lectura válida inferior a 100 lux.

                lux < LIMITE_ALTA -> NORMAL // Clasifica como normal las lecturas comprendidas entre 100 y menos de 1000 lux.

                else -> ALTA // Clasifica como alta cualquier lectura válida igual o superior a 1000 lux.
            }
        }
    }
}