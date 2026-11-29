package com.example.geoincidencias.sensores // Paquete que contiene las funcionalidades relacionadas con los sensores.

// ==========================================
// ESTADO DEL SENSOR DE ILUMINACIÓN
// ==========================================

/**
 * Representa el estado actual del sensor
 * de iluminación ambiental.
 *
 * Agrupa la información necesaria para actualizar
 * la interfaz según el funcionamiento del sensor
 * y las lecturas obtenidas.
 */
data class EstadoIluminacion( // Clase de datos que almacena el estado del sensor.

    val disponible: Boolean = false, // Indica si el dispositivo dispone de un sensor de iluminación.

    val activo: Boolean = false, // Indica si actualmente estamos escuchando las lecturas del sensor.

    val lux: Float? = null, // Almacena la intensidad luminosa en lux. Es null si todavía no existe una lectura.

    val errorInicio: Boolean = false, // Indica si se ha producido un error al intentar iniciar el sensor.

    val tiempoAgotado: Boolean = false // Indica si se ha superado el tiempo de espera de la primera lectura.

) {

    // ==========================================
    // CLASIFICACIÓN DE LA ILUMINACIÓN
    // ==========================================

    // Clasificamos la lectura actual.
    val nivel: NivelIluminacion? // Propiedad calculada que representa el nivel de iluminación actual.

        get() = lux?.let { // Getter que se ejecuta cada vez que consultamos la propiedad. Solo clasifica la lectura si lux no es null.

            NivelIluminacion.obtenerNivel(it) // Obtiene el nivel de iluminación correspondiente a la lectura actual.
        }
}