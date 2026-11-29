package com.example.geoincidencias.utilidades // Paquete que contiene las funcionalidades auxiliares de la aplicación.

// ==========================================
// VALIDADOR DE COORDENADAS GEOGRÁFICAS
// ==========================================

/**
 * Comprueba que las coordenadas geográficas
 * sean válidas para su representación en el mapa.
 *
 * Verifica que existan tanto la latitud como la longitud
 * y que ambas se encuentren dentro de los límites admitidos
 * por la proyección cartográfica Web Mercator.
 *
 * Evita generar marcadores o centrar el mapa utilizando
 * coordenadas incorrectas o que no puedan representarse
 * adecuadamente mediante dicha proyección.
 */
object ValidadorUbicacion { // Objeto Singleton que centraliza las comprobaciones de coordenadas geográficas.

    // ==========================================
    // VALIDACIÓN DE COORDENADAS
    // ==========================================

    /**
     * Comprueba si una pareja de coordenadas geográficas
     * puede representarse correctamente en el mapa.
     *
     * La latitud debe encontrarse aproximadamente entre
     * -85.05112878 y 85.05112878 grados.
     *
     * La longitud debe encontrarse entre -180 y 180 grados.
     *
     * Devuelve true si ambas coordenadas existen y son válidas,
     * o false si alguna es nula o está fuera de los límites.
     */
    fun coordenadasValidas( // Función encargada de comprobar la validez de unas coordenadas.

        latitud: Double?, // Parámetro anulable que contiene la latitud expresada en grados decimales.

        longitud: Double? // Parámetro anulable que contiene la longitud expresada en grados decimales.

    ): Boolean { // Devuelve true si las coordenadas son válidas o false en caso contrario.

        // Comprobamos que existan ambas coordenadas.
        if (latitud == null || longitud == null) { // El operador || permite detectar si alguna de las dos coordenadas es nula.

            return false // Finaliza la función si no disponemos de ambas coordenadas.
        }

        // Comprobamos que estén dentro de los límites
        // admitidos por la proyección del mapa.
        return latitud in -85.05112878..85.05112878 && // Comprueba que la latitud esté dentro de los límites de Web Mercator.

                longitud in -180.0..180.0 // Comprueba que la longitud esté dentro de los límites geográficos permitidos.
    }
}