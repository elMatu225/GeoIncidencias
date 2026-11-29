package com.example.geoincidencias.utilidades // Paquete que contiene las funcionalidades auxiliares de la aplicación.

import android.Manifest // Permite acceder a las constantes que identifican los permisos de Android.
import android.annotation.SuppressLint // Permite desactivar advertencias específicas del analizador estático de Android.
import android.content.Context // Permite acceder al contexto y a los servicios del sistema.
import android.content.pm.PackageManager // Proporciona constantes relacionadas con el estado de los permisos.
import android.location.LocationManager // Permite acceder a los servicios y proveedores de ubicación de Android.
import android.os.CancellationSignal // Permite cancelar operaciones que admiten señales de cancelación.
import androidx.core.content.ContextCompat // Proporciona métodos compatibles con diferentes versiones de Android para trabajar con el contexto.
import androidx.core.location.LocationManagerCompat // Proporciona métodos compatibles para gestionar los servicios de ubicación.
import com.example.geoincidencias.modelo.Ubicacion // Importa la clase de datos que representa una ubicación geográfica.
import kotlinx.coroutines.suspendCancellableCoroutine // Permite adaptar operaciones basadas en callbacks a corrutinas cancelables.
import kotlinx.coroutines.withTimeoutOrNull // Permite limitar el tiempo de ejecución de una operación suspendida.
import kotlin.coroutines.resume // Permite reanudar una corrutina suspendida proporcionando un resultado.

// ==========================================
// GESTOR DE GEOLOCALIZACIÓN
// ==========================================

/**
 * Gestiona la obtención de la ubicación del dispositivo.
 *
 * Comprueba los permisos de ubicación, el estado
 * de los servicios de localización y la disponibilidad
 * de los diferentes proveedores.
 *
 * Prioriza la obtención de la ubicación mediante GPS
 * y utiliza la red como alternativa cuando está disponible.
 *
 * Utiliza corrutinas cancelables y tiempos de espera
 * para evitar que las solicitudes permanezcan activas
 * indefinidamente.
 */
object GestorUbicacion { // Objeto Singleton que centraliza las operaciones relacionadas con la geolocalización.

    // ==========================================
    // PERMISO DE UBICACIÓN PRECISA
    // ==========================================

    /**
     * Comprueba si tenemos permiso de ubicación precisa.
     *
     * Este permiso permite solicitar información
     * de ubicación con mayor precisión, incluido el GPS.
     *
     * Devuelve true si el permiso está concedido
     * o false si no está concedido.
     */
    fun tienePermisoPreciso( // Función encargada de comprobar el permiso de ubicación precisa.

        contexto: Context // Parámetro necesario para consultar los permisos de la aplicación.

    ): Boolean { // Devuelve el resultado de la comprobación.

        return ContextCompat.checkSelfPermission( // Consulta el estado de un permiso de Android.

            contexto, // Contexto desde el que se comprueba el permiso.

            Manifest.permission.ACCESS_FINE_LOCATION // Identificador del permiso de ubicación precisa.

        ) == PackageManager.PERMISSION_GRANTED // Comprueba si el resultado corresponde a un permiso concedido.
    }

    // ==========================================
    // PERMISOS DE UBICACIÓN
    // ==========================================

    /**
     * Comprueba si tenemos algún permiso de ubicación.
     *
     * Acepta tanto el permiso de ubicación precisa
     * como el permiso de ubicación aproximada.
     *
     * Basta con que uno de los dos esté concedido
     * para devolver true.
     */
    fun tienePermisoUbicacion( // Función encargada de comprobar si podemos solicitar alguna ubicación.

        contexto: Context // Contexto necesario para consultar los permisos.

    ): Boolean {

        return tienePermisoPreciso(contexto) || // Comprueba primero si tenemos permiso de ubicación precisa.

                ContextCompat.checkSelfPermission( // Si no tenemos permiso preciso, comprueba el permiso aproximado.

                    contexto, // Contexto de Android.

                    Manifest.permission.ACCESS_COARSE_LOCATION // Identificador del permiso de ubicación aproximada.

                ) == PackageManager.PERMISSION_GRANTED // Comprueba si el permiso aproximado está concedido.
    }

    // ==========================================
    // ESTADO DE LOS SERVICIOS DE UBICACIÓN
    // ==========================================

    /**
     * Comprueba si la ubicación del dispositivo está activada.
     *
     * Aunque la aplicación tenga los permisos necesarios,
     * el usuario puede haber desactivado los servicios
     * de ubicación desde los ajustes del dispositivo.
     */
    fun ubicacionActivada( // Función encargada de consultar el estado de los servicios de ubicación.

        contexto: Context // Parámetro necesario para acceder al servicio de ubicación.

    ): Boolean {

        val gestor = contexto.getSystemService( // Variable local que almacena el servicio de ubicación del dispositivo.

            Context.LOCATION_SERVICE // Identificador del servicio de ubicación de Android.

        ) as LocationManager // Convierte el servicio obtenido al tipo LocationManager.

        return LocationManagerCompat.isLocationEnabled(gestor) // Devuelve true si los servicios de ubicación están activados.
    }

    // ==========================================
    // OBTENCIÓN DE LA UBICACIÓN
    // ==========================================

    /**
     * Obtiene la ubicación actual del dispositivo.
     *
     * Prioriza el GPS y utiliza la red como alternativa.
     *
     * Comprueba previamente los permisos y el estado
     * de los servicios de ubicación.
     *
     * Si ambos proveedores están disponibles, permite
     * esperar hasta 12 segundos al GPS y hasta 8 segundos
     * adicionales al proveedor de red.
     *
     * Si solamente existe un proveedor disponible,
     * le concede un tiempo de espera de 20 segundos.
     *
     * Devuelve null si no consigue obtener una ubicación.
     */
    suspend fun obtenerUbicacion( // Función suspendida encargada de obtener la ubicación del dispositivo.

        contexto: Context // Parámetro necesario para consultar los permisos y los servicios de ubicación.

    ): Ubicacion? { // Devuelve un objeto Ubicacion o null si no consigue obtenerlo.

        // ==========================================
        // COMPROBACIONES PREVIAS
        // ==========================================

        // Comprobamos los permisos.
        if (!tienePermisoUbicacion(contexto)) { // Comprueba si la aplicación no dispone de ningún permiso de ubicación.

            return null // Finaliza la función sin solicitar la ubicación.
        }

        // Comprobamos si la ubicación está activada.
        if (!ubicacionActivada(contexto)) { // Comprueba si los servicios de ubicación están desactivados.

            return null // Finaliza la función porque no podemos obtener la ubicación.
        }

        // Obtenemos el servicio de ubicación.
        val gestor = contexto.getSystemService( // Variable local que contiene el gestor de ubicación del dispositivo.

            Context.LOCATION_SERVICE // Identificador del servicio de ubicación.

        ) as LocationManager // Convierte el servicio al tipo LocationManager.

        // ==========================================
        // DISPONIBILIDAD DE LOS PROVEEDORES
        // ==========================================

        // Comprobamos si podemos utilizar el GPS.
        val gpsDisponible = // Variable local booleana que indica si podemos solicitar la ubicación mediante GPS.

            tienePermisoPreciso(contexto) && // Comprueba que disponemos del permiso de ubicación precisa.

                    gestor.isProviderEnabled( // Comprueba si el proveedor GPS está activado.

                        LocationManager.GPS_PROVIDER // Identificador del proveedor de ubicación mediante GPS.
                    )

        // Comprobamos si podemos utilizar la red.
        val redDisponible = // Variable local booleana que indica si el proveedor de ubicación mediante red está activado.

            gestor.isProviderEnabled(

                LocationManager.NETWORK_PROVIDER // Identificador del proveedor de ubicación basado en redes.
            )

        // ==========================================
        // OBTENCIÓN MEDIANTE GPS
        // ==========================================

        // Intentamos obtener la ubicación mediante GPS.
        if (gpsDisponible) { // Solo ejecutamos este bloque si podemos utilizar el proveedor GPS.

            val ubicacionGPS = obtenerDesdeProveedor( // Variable local que almacena la ubicación obtenida mediante GPS o null.

                contexto = contexto, // Contexto necesario para realizar la solicitud.

                gestor = gestor, // Gestor de ubicación que utilizará la solicitud.

                proveedor = LocationManager.GPS_PROVIDER, // Indica que queremos utilizar el proveedor GPS.

                tiempoEspera = if (redDisponible) { // Determina el tiempo máximo de espera según la disponibilidad de la red.

                    12_000L // Esperamos hasta 12 segundos si podemos utilizar posteriormente la red.

                } else {

                    20_000L // Esperamos hasta 20 segundos si el GPS es el único proveedor disponible.
                }
            )

            if (ubicacionGPS != null) { // Comprueba si hemos obtenido correctamente una ubicación mediante GPS.

                return ubicacionGPS // Devuelve la ubicación y finaliza la función sin utilizar el proveedor de red.
            }
        }

        // ==========================================
        // OBTENCIÓN MEDIANTE RED
        // ==========================================

        // Si falla el GPS o no está disponible, intentamos utilizar la red.
        if (redDisponible) { // Comprueba si podemos utilizar el proveedor de ubicación mediante red.

            val ubicacionRed = obtenerDesdeProveedor( // Variable local que almacena la ubicación obtenida mediante red o null.

                contexto = contexto, // Contexto necesario para realizar la solicitud.

                gestor = gestor, // Gestor de ubicación que utilizará la solicitud.

                proveedor = LocationManager.NETWORK_PROVIDER, // Indica que queremos utilizar el proveedor de ubicación mediante red.

                tiempoEspera = if (gpsDisponible) { // Determina el tiempo máximo de espera según la disponibilidad inicial del GPS.

                    8_000L // Esperamos hasta 8 segundos si anteriormente hemos intentado utilizar el GPS.

                } else {

                    20_000L // Esperamos hasta 20 segundos si la red es el único proveedor disponible.
                }
            )

            if (ubicacionRed != null) { // Comprueba si hemos obtenido correctamente una ubicación mediante red.

                return ubicacionRed // Devuelve la ubicación obtenida.
            }
        }

        // No se ha conseguido obtener ninguna ubicación.
        return null // Devuelve null si ninguno de los proveedores ha proporcionado una ubicación.
    }

    // ==========================================
    // SOLICITUD A UN PROVEEDOR CONCRETO
    // ==========================================

    /**
     * Intenta obtener la ubicación utilizando
     * un proveedor concreto.
     *
     * Adapta la solicitud de ubicación basada en callbacks
     * a una corrutina suspendida y cancelable.
     *
     * Establece un tiempo máximo de espera y cancela
     * la solicitud si la corrutina deja de estar activa.
     *
     * Convierte la ubicación proporcionada por Android
     * en un objeto de nuestra clase Ubicacion.
     */
    @SuppressLint("MissingPermission") // Desactiva la advertencia estática de permisos porque realizamos comprobaciones manuales.

    private suspend fun obtenerDesdeProveedor( // Función privada y suspendida que solicita una ubicación a un proveedor específico.

        contexto: Context, // Contexto necesario para comprobar los permisos y obtener el ejecutor principal.

        gestor: LocationManager, // Gestor de ubicación utilizado para realizar la solicitud.

        proveedor: String, // Identificador del proveedor que queremos utilizar, como GPS o red.

        tiempoEspera: Long // Tiempo máximo de espera expresado en milisegundos.

    ): Ubicacion? { // Devuelve la ubicación obtenida o null si no se consigue.

        // ==========================================
        // COMPROBACIÓN DE PERMISOS
        // ==========================================

        if (!tienePermisoUbicacion(contexto)) { // Volvemos a comprobar los permisos antes de realizar la solicitud.

            return null // Finaliza la función si no disponemos de ningún permiso de ubicación.
        }

        // ==========================================
        // TIEMPO DE ESPERA Y CORRUTINA
        // ==========================================

        return withTimeoutOrNull(tiempoEspera) { // Limita el tiempo de ejecución y devuelve null si se supera el tiempo establecido.

            suspendCancellableCoroutine<Ubicacion?> { continuacion -> // Suspende la corrutina hasta recibir un resultado y permite cancelarla.

                val cancelacion = CancellationSignal() // Variable local que contiene la señal utilizada para cancelar la solicitud de ubicación.

                // Cancelamos la solicitud si se cancela la corrutina.
                continuacion.invokeOnCancellation { // Registra un bloque que se ejecutará si la corrutina es cancelada.

                    cancelacion.cancel() // Comunica al servicio de ubicación que debe cancelar la solicitud.
                }

                // ==========================================
                // SOLICITUD DE UBICACIÓN A ANDROID
                // ==========================================

                try { // Intenta realizar la solicitud y permite gestionar determinadas excepciones.

                    LocationManagerCompat.getCurrentLocation( // Solicita una ubicación actual al proveedor indicado.

                        gestor, // Gestor de ubicación encargado de realizar la solicitud.

                        proveedor, // Identificador del proveedor que queremos utilizar.

                        cancelacion, // Señal que permite cancelar la solicitud si deja de ser necesaria.

                        ContextCompat.getMainExecutor(contexto) // Ejecuta el callback de respuesta en el hilo principal de Android.

                    ) { localizacion -> // Callback que recibe la ubicación proporcionada por Android o null.

                        // ==========================================
                        // CONVERSIÓN DE LOS DATOS
                        // ==========================================

                        val resultado = localizacion?.let { // Variable local que almacena nuestra ubicación convertida o null si Android no proporciona ninguna.

                            Ubicacion( // Crea un objeto de nuestra clase de datos Ubicacion.

                                latitud = it.latitude, // Obtiene la latitud proporcionada por Android en grados decimales.

                                longitud = it.longitude, // Obtiene la longitud proporcionada por Android en grados decimales.

                                altitud = if (it.hasAltitude()) { // Comprueba si la ubicación contiene información de altitud.

                                    it.altitude // Obtiene la altitud expresada en metros.

                                } else {

                                    null // Almacena null si la altitud no está disponible.
                                },

                                precision = if (it.hasAccuracy()) { // Comprueba si la ubicación contiene información sobre su precisión horizontal.

                                    it.accuracy // Obtiene la precisión horizontal estimada en metros.

                                } else {

                                    null // Almacena null si la precisión no está disponible.
                                },

                                fechaUbicacion = it.time // Obtiene la fecha y hora asociadas a la ubicación en milisegundos desde el 1 de enero de 1970.
                            )
                        }

                        // ==========================================
                        // REANUDACIÓN DE LA CORRUTINA
                        // ==========================================

                        if (continuacion.isActive) { // Comprueba que la corrutina siga activa antes de entregar el resultado.

                            continuacion.resume(resultado) // Reanuda la corrutina suspendida devolviendo la ubicación obtenida o null.
                        }
                    }

                    // ==========================================
                    // GESTIÓN DE EXCEPCIONES
                    // ==========================================

                } catch (e: SecurityException) { // Captura errores de seguridad, como la retirada de un permiso necesario.

                    if (continuacion.isActive) { // Comprueba que la corrutina todavía pueda recibir un resultado.

                        continuacion.resume(null) // Reanuda la corrutina indicando que no se ha podido obtener la ubicación.
                    }

                } catch (e: IllegalArgumentException) { // Captura errores relacionados con argumentos o proveedores de ubicación no válidos.

                    if (continuacion.isActive) { // Comprueba que la corrutina siga activa.

                        continuacion.resume(null) // Reanuda la corrutina sin proporcionar una ubicación.
                    }
                }
            }
        }
    }
}