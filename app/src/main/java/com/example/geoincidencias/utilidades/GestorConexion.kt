package com.example.geoincidencias.utilidades // Paquete que contiene las funcionalidades auxiliares de la aplicación.

import android.content.Context // Permite acceder al contexto y a los servicios del sistema Android.
import android.net.ConnectivityManager // Permite consultar las redes y el estado de conectividad del dispositivo.
import android.net.NetworkCapabilities // Permite consultar las características y capacidades de una conexión de red.

// ==========================================
// GESTOR DE CONEXIÓN A INTERNET
// ==========================================

/**
 * Permite consultar el estado de la conexión
 * a Internet del dispositivo.
 *
 * Comprueba que exista una red activa y que Android
 * haya validado su acceso a Internet.
 *
 * Se utiliza principalmente para informar al usuario
 * cuando el mapa no dispone de conexión a Internet.
 */
object GestorConexion { // Objeto Singleton que permite utilizar sus funciones sin crear instancias manualmente.

    // ==========================================
    // COMPROBACIÓN DE LA CONEXIÓN
    // ==========================================

    /**
     * Comprueba si el dispositivo dispone de una
     * conexión a Internet validada por Android.
     *
     * Devuelve false si no existe una red activa,
     * no podemos consultar sus capacidades o la red
     * no dispone de acceso a Internet validado.
     */
    fun hayConexionInternet( // Función encargada de comprobar la conexión.

        contexto: Context // Parámetro necesario para acceder al servicio de conectividad de Android.

    ): Boolean { // Devuelve true si existe una conexión validada o false en caso contrario.

        // Obtenemos el servicio de conectividad.
        val gestor = contexto.getSystemService( // Variable local que almacena el gestor de conectividad.

            Context.CONNECTIVITY_SERVICE // Identificador del servicio de conectividad de Android.

        ) as ConnectivityManager // Convierte el servicio obtenido al tipo ConnectivityManager.

        // Obtenemos la red activa.
        val red = gestor.activeNetwork // Variable local que almacena la red activa predeterminada del dispositivo.

            ?: return false // Si no existe ninguna red activa, finalizamos la función devolviendo false.

        // Consultamos las capacidades de la red.
        val capacidades = gestor.getNetworkCapabilities(red) // Variable local que contiene las características de la red activa.

            ?: return false // Si no podemos obtener sus capacidades, devolvemos false.

        // Comprobamos que exista acceso a Internet validado.
        return capacidades.hasCapability( // Comprueba si la red dispone de una determinada capacidad.

            NetworkCapabilities.NET_CAPABILITY_INTERNET // Comprueba si la red está configurada para proporcionar acceso a Internet.

        ) && capacidades.hasCapability( // El operador && exige que ambas condiciones sean verdaderas.

            NetworkCapabilities.NET_CAPABILITY_VALIDATED // Comprueba si Android ha validado que la red tiene acceso a Internet.
        )
    }
}