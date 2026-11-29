package com.example.geoincidencias.modelo // Paquete encargado de definir los modelos de datos de la aplicación.

// Paquetes de Room para el almacenamiento de la información.
import androidx.room.Entity // Permite identificar una clase como una entidad de la base de datos.
import androidx.room.PrimaryKey // Permite definir la clave primaria de una entidad.

import java.time.LocalDate // Permite trabajar con fechas sin incluir la hora.

// ==========================================
// ENTIDAD DE INCIDENCIAS
// ==========================================

/**
 * Clase que representa una incidencia del centro educativo
 * y su correspondiente tabla en la base de datos.
 *
 * Almacena la información principal de la incidencia,
 * su prioridad, estado, fecha de creación, fotografía
 * y los datos relacionados con su ubicación geográfica.
 *
 * Se utiliza una data class porque su finalidad principal
 * es almacenar y transportar información.
 *
 * Kotlin genera automáticamente funciones como equals(),
 * hashCode(), toString() y copy() para esta clase.
 */
@Entity(tableName = "incidencias") // Indica a Room que esta clase representa una tabla llamada incidencias.
data class Incidencia( // Clase de datos que representa una incidencia individual.

    // ==========================================
    // IDENTIFICADOR DE LA INCIDENCIA
    // ==========================================

    // Identificador único de cada incidencia generado automáticamente.
    @PrimaryKey(autoGenerate = true) // Define la clave primaria y permite que Room genere automáticamente su valor.
    val id: Int = 0, // Propiedad que identifica de forma única cada incidencia. El valor 0 indica que Room debe generar el identificador al insertarla.

    // ==========================================
    // INFORMACIÓN PRINCIPAL
    // ==========================================

    // Información principal de la incidencia.
    val titulo: String, // Propiedad de texto que almacena el título de la incidencia.

    val descripcion: String, // Propiedad de texto que almacena una explicación detallada del problema registrado.

    val categoria: String, // Propiedad que almacena el nombre interno de la categoría seleccionada.

    // ==========================================
    // PRIORIDAD Y ESTADO
    // ==========================================

    // Prioridad y estado de la incidencia.
    val prioridad: String = Prioridad.NORMAL.name, // Almacena el nombre interno de la prioridad. Por defecto, la incidencia tiene prioridad NORMAL.

    val estado: String = Estado.PENDIENTE.name, // Almacena el nombre interno del estado. Por defecto, la incidencia se encuentra PENDIENTE.

    // ==========================================
    // FECHA DE CREACIÓN
    // ==========================================

    // Fecha de creación de la incidencia.
    val fecha: String = LocalDate.now().toString(), // Obtiene la fecha actual del dispositivo y la convierte en una cadena con formato ISO (AAAA-MM-DD).

    // ==========================================
    // EVIDENCIA FOTOGRÁFICA
    // ==========================================

    // Referencia a la fotografía de la incidencia.
    val fotografia: String? = null, // Almacena la referencia a la fotografía. Es anulable porque añadir una fotografía es opcional.

    // ==========================================
    // DATOS DE GEOLOCALIZACIÓN
    // ==========================================

    // Coordenadas geográficas de la incidencia.
    val latitud: Double? = null, // Almacena la posición geográfica de norte a sur en grados decimales. Es nula si no se ha registrado una ubicación.

    val longitud: Double? = null, // Almacena la posición geográfica de este a oeste en grados decimales. Es nula si no se ha registrado una ubicación.

    // Altitud expresada en metros.
    val altitud: Double? = null, // Almacena la altitud obtenida del dispositivo, si está disponible.

    // Precisión horizontal estimada en metros.
    val precision: Float? = null, // Almacena la precisión horizontal estimada de la ubicación. Un valor menor indica una menor incertidumbre estimada.

    // Fecha y hora de obtención de la ubicación.
    val fechaUbicacion: Long? = null // Almacena la fecha y hora de obtención de la ubicación en milisegundos desde el 1 de enero de 1970 (UTC).
)