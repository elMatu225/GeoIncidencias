package com.example.geoincidencias.datos // Paquete encargado del acceso y almacenamiento de datos.

import com.example.geoincidencias.modelo.Incidencia // Importa la entidad que representa una incidencia.
import kotlinx.coroutines.flow.Flow // Permite recibir datos de forma asíncrona y observar los cambios de la base de datos.

// ==========================================
// REPOSITORIO DE INCIDENCIAS
// ==========================================

/**
 * Repositorio encargado de gestionar el acceso
 * a los datos de las incidencias.
 *
 * Actúa como intermediario entre las actividades
 * de la aplicación y el DAO de incidencias.
 *
 * Centraliza las operaciones de consulta, inserción,
 * actualización y eliminación de incidencias.
 *
 * Permite separar la lógica de acceso a los datos
 * de la lógica de presentación de la aplicación.
 */
class IncidenciaRepository( // Clase encargada de gestionar las operaciones relacionadas con los datos.

    private val incidenciaDao: IncidenciaDao // Propiedad privada e inmutable recibida mediante el constructor que permite acceder a las operaciones del DAO.

) {

    // ==========================================
    // CONSULTA DE TODAS LAS INCIDENCIAS
    // ==========================================

    /**
     * Obtiene todas las incidencias.
     *
     * Delega la consulta al DAO y devuelve un flujo
     * observable que contiene la lista de incidencias.
     *
     * Permite que la interfaz se actualice automáticamente
     * cuando se producen cambios en la tabla de incidencias.
     */
    fun obtenerTodas(): Flow<List<Incidencia>> { // Función pública que devuelve un flujo de listas de incidencias.

        return incidenciaDao.obtenerTodas() // Solicita todas las incidencias al DAO y devuelve el flujo obtenido.
    }

    // ==========================================
    // CONSULTA DE UNA INCIDENCIA POR ID
    // ==========================================

    /**
     * Obtiene una incidencia mediante su identificador.
     *
     * Se utiliza principalmente para recuperar los datos
     * de una incidencia antes de editarla.
     *
     * Si no existe ninguna incidencia con el identificador
     * proporcionado, devuelve null.
     */
    suspend fun obtenerPorId( // Función suspendida que permite consultar una incidencia desde una corrutina.

        id: Int // Parámetro entero que contiene el identificador de la incidencia que queremos buscar.

    ): Incidencia? { // Devuelve una incidencia o null si no se encuentra.

        return incidenciaDao.obtenerPorId(id) // Delega la búsqueda al DAO utilizando el identificador recibido.
    }

    // ==========================================
    // INSERCIÓN DE INCIDENCIAS
    // ==========================================

    /**
     * Inserta una nueva incidencia.
     *
     * Recibe un objeto de tipo Incidencia y delega
     * su almacenamiento al DAO.
     *
     * Se declara como función suspendida para poder
     * realizar la operación desde una corrutina.
     */
    suspend fun insertar( // Función suspendida que permite almacenar una nueva incidencia.

        incidencia: Incidencia // Parámetro que contiene los datos de la incidencia que queremos insertar.

    ) {

        incidenciaDao.insertar(incidencia) // Llama al método de inserción del DAO para guardar la incidencia en Room.
    }

    // ==========================================
    // ACTUALIZACIÓN DE INCIDENCIAS
    // ==========================================

    /**
     * Actualiza una incidencia existente.
     *
     * Recibe una incidencia con sus datos modificados
     * y delega la operación de actualización al DAO.
     *
     * Room utiliza el identificador de la incidencia
     * para localizar el registro correspondiente.
     */
    suspend fun actualizar( // Función suspendida que permite modificar una incidencia almacenada.

        incidencia: Incidencia // Parámetro que contiene la incidencia con sus nuevos datos.

    ) {

        incidenciaDao.actualizar(incidencia) // Llama al método de actualización del DAO para guardar los cambios.
    }

    // ==========================================
    // ELIMINACIÓN DE INCIDENCIAS
    // ==========================================

    /**
     * Elimina una incidencia existente.
     *
     * Recibe la incidencia que queremos eliminar
     * y delega la operación al DAO.
     *
     * Room utiliza su identificador para localizar
     * y eliminar el registro de la base de datos.
     */
    suspend fun eliminar( // Función suspendida que permite eliminar una incidencia almacenada.

        incidencia: Incidencia // Parámetro que contiene la incidencia que queremos eliminar.

    ) {

        incidenciaDao.eliminar(incidencia) // Llama al método de eliminación del DAO para borrar el registro.
    }
}