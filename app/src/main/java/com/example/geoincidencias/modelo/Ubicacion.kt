package com.example.geoincidencias.modelo // Paquete encargado de definir los modelos de datos de la aplicación.

// ==========================================
// MODELO DE DATOS DE GEOLOCALIZACIÓN
// ==========================================

/**
 * Representa la ubicación obtenida del dispositivo.
 *
 * Agrupa las coordenadas geográficas, la altitud,
 * la precisión horizontal y la fecha de obtención
 * de la ubicación.
 *
 * Permite transportar conjuntamente todos los datos
 * obtenidos por los servicios de localización de Android.
 *
 * No representa una entidad de Room, ya que sus datos
 * se incorporan posteriormente al modelo Incidencia
 * cuando se guarda una incidencia con ubicación.
 */
data class Ubicacion( // Clase de datos que representa una ubicación geográfica.

    // ==========================================
    // COORDENADAS GEOGRÁFICAS
    // ==========================================

    val latitud: Double, // Propiedad obligatoria que almacena la posición geográfica de norte a sur en grados decimales.

    val longitud: Double, // Propiedad obligatoria que almacena la posición geográfica de este a oeste en grados decimales.

    // ==========================================
    // ALTITUD Y PRECISIÓN
    // ==========================================

    val altitud: Double?, // Propiedad anulable que almacena la altitud en metros. Puede ser null si el proveedor de ubicación no proporciona este dato.

    val precision: Float?, // Propiedad anulable que almacena la precisión horizontal estimada en metros. Puede ser null si no está disponible.

    // ==========================================
    // FECHA DE OBTENCIÓN
    // ==========================================

    val fechaUbicacion: Long // Propiedad obligatoria que almacena la fecha y hora de obtención de la ubicación en milisegundos desde el 1 de enero de 1970 (UTC).

)