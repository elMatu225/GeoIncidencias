package com.example.geoincidencias.datos // Paquete encargado del acceso y almacenamiento de datos.

import androidx.room.Dao // Permite identificar una interfaz como objeto de acceso a datos de Room.
import androidx.room.Insert // Permite insertar nuevos registros en la base de datos.
import androidx.room.Update // Permite actualizar registros existentes.
import androidx.room.Delete // Permite eliminar registros de la base de datos.
import androidx.room.Query // Permite ejecutar consultas SQL personalizadas.
import com.example.geoincidencias.modelo.Incidencia // Importa la entidad que representa una incidencia.
import kotlinx.coroutines.flow.Flow // Permite observar y recibir datos de forma asíncrona cuando se producen cambios.

// ==========================================
// INTERFAZ DE ACCESO A LA BASE DE DATOS
// ==========================================

/**
 * Interfaz que define las operaciones de acceso
 * a la tabla de incidencias.
 *
 * DAO significa Data Access Object (Objeto de Acceso a Datos).
 *
 * Permite separar las operaciones de la base de datos
 * del resto de la lógica de la aplicación.
 *
 * Room genera automáticamente la implementación de
 * las funciones declaradas en esta interfaz.
 */
@Dao // Indica a Room que esta interfaz es un objeto de acceso a datos.
interface IncidenciaDao {

    // ==========================================
    // INSERCIÓN DE INCIDENCIAS
    // ==========================================

    /**
     * Inserta una nueva incidencia.
     *
     * Room genera automáticamente la instrucción SQL
     * INSERT utilizando los datos de la entidad recibida.
     *
     * La función es suspendida para poder ejecutarse
     * desde una corrutina sin bloquear el hilo principal.
     */
    @Insert // Indica a Room que debe realizar una operación de inserción.
    suspend fun insertar( // Función suspendida que inserta una nueva incidencia.
        incidencia: Incidencia // Parámetro que contiene la incidencia que queremos almacenar.
    )

    // ==========================================
    // ACTUALIZACIÓN DE INCIDENCIAS
    // ==========================================

    /**
     * Actualiza una incidencia existente.
     *
     * Room utiliza la clave primaria de la incidencia
     * para identificar el registro que debe modificar.
     *
     * Genera automáticamente la instrucción SQL UPDATE.
     */
    @Update // Indica a Room que debe realizar una operación de actualización.
    suspend fun actualizar( // Función suspendida que modifica una incidencia almacenada.
        incidencia: Incidencia // Parámetro que contiene la incidencia con sus datos actualizados.
    )

    // ==========================================
    // ELIMINACIÓN DE INCIDENCIAS
    // ==========================================

    /**
     * Elimina una incidencia existente.
     *
     * Room utiliza la clave primaria de la incidencia
     * para localizar y eliminar el registro correspondiente.
     *
     * Genera automáticamente la instrucción SQL DELETE.
     */
    @Delete // Indica a Room que debe realizar una operación de eliminación.
    suspend fun eliminar( // Función suspendida que elimina una incidencia de la base de datos.
        incidencia: Incidencia // Parámetro que contiene la incidencia que queremos eliminar.
    )

    // ==========================================
    // CONSULTA DE TODAS LAS INCIDENCIAS
    // ==========================================

    /**
     * Obtiene todas las incidencias almacenadas.
     *
     * Las incidencias se ordenan por su identificador
     * de forma descendente, mostrando primero las
     * que tienen un identificador mayor.
     *
     * Utilizamos Flow para observar los cambios que
     * se producen en la tabla de incidencias.
     *
     * Cuando se inserta, modifica o elimina una incidencia,
     * Room vuelve a ejecutar la consulta y emite el resultado,
     * permitiendo actualizar automáticamente la interfaz.
     *
     * No necesita el modificador suspend porque devuelve
     * un Flow que se recoge de forma asíncrona.
     */
    @Query("SELECT * FROM incidencias ORDER BY id DESC") // Consulta SQL que obtiene todos los registros ordenados por identificador descendente.
    fun obtenerTodas(): Flow<List<Incidencia>> // Devuelve un flujo observable que contiene una lista de incidencias.

    // ==========================================
    // CONSULTA DE UNA INCIDENCIA POR ID
    // ==========================================

    /**
     * Obtiene una incidencia mediante su identificador.
     *
     * Se utiliza principalmente cuando queremos cargar
     * los datos de una incidencia para editarla.
     *
     * Si no existe ninguna incidencia con el identificador
     * proporcionado, la función devuelve null.
     *
     * A diferencia de obtenerTodas(), esta función realiza
     * una consulta puntual y no observa cambios posteriores.
     */
    @Query("SELECT * FROM incidencias WHERE id = :id") // Consulta SQL que busca una incidencia cuyo identificador coincida con el parámetro recibido.
    suspend fun obtenerPorId( // Función suspendida que busca una incidencia concreta.
        id: Int // Parámetro entero que contiene el identificador único de la incidencia.
    ): Incidencia? // Devuelve la incidencia encontrada o null si no existe.
}