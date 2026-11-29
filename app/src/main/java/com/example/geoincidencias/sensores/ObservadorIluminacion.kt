package com.example.geoincidencias.sensores // Paquete que contiene las funcionalidades relacionadas con los sensores.

import androidx.compose.runtime.Composable // Permite declarar funciones composables.
import androidx.compose.runtime.DisposableEffect // Permite gestionar efectos secundarios que requieren liberar recursos.
import androidx.compose.runtime.getValue // Permite leer estados mediante la delegación by.
import androidx.compose.runtime.mutableStateOf // Permite crear estados observables y mutables.
import androidx.compose.runtime.remember // Permite conservar valores entre recomposiciones.
import androidx.compose.runtime.setValue // Permite modificar estados mediante la delegación by.
import androidx.compose.ui.platform.LocalContext // Permite acceder al contexto de Android desde Compose.
import androidx.lifecycle.Lifecycle // Proporciona los estados y eventos del ciclo de vida.
import androidx.lifecycle.LifecycleEventObserver // Permite observar los eventos del ciclo de vida.
import androidx.lifecycle.compose.LocalLifecycleOwner // Permite obtener el propietario del ciclo de vida actual.
import androidx.compose.runtime.LaunchedEffect // Permite ejecutar corrutinas asociadas a la composición.
import kotlinx.coroutines.delay // Permite suspender una corrutina durante un tiempo determinado sin bloquear el hilo.

// ==========================================
// OBSERVADOR DEL SENSOR DE ILUMINACIÓN
// ==========================================

/**
 * Observa el sensor de iluminación y gestiona
 * automáticamente su ciclo de vida.
 *
 * Conserva el estado actual del sensor y actualiza
 * la información cuando recibe nuevas lecturas.
 *
 * Inicia y detiene la escucha según los eventos
 * del ciclo de vida de la pantalla.
 *
 * También controla el tiempo de espera de la
 * primera lectura para informar al usuario si
 * el sensor no proporciona ningún valor.
 */
@Composable // Indica que esta función forma parte de la composición de Jetpack Compose.

fun observarIluminacion(): EstadoIluminacion { // Función composable que observa el sensor y devuelve su estado actual.

    // ==========================================
    // CONTEXTO Y CICLO DE VIDA
    // ==========================================

    // Obtenemos el contexto de la aplicación.
    val contexto = LocalContext.current.applicationContext // Variable local que contiene el contexto necesario para acceder al servicio de sensores.

    // Obtenemos el propietario del ciclo de vida.
    val cicloVida = LocalLifecycleOwner.current // Variable local que permite acceder al ciclo de vida de la pantalla actual.

    // ==========================================
    // ESTADO DEL SENSOR
    // ==========================================

    // Estado actual del sensor.
    var estado by remember { // Variable local observable que conserva el estado del sensor entre recomposiciones.

        mutableStateOf(EstadoIluminacion()) // Inicializa el estado utilizando los valores predeterminados de EstadoIluminacion.
    }

    // ==========================================
    // CREACIÓN DEL GESTOR
    // ==========================================

    // Creamos y conservamos el gestor del sensor.
    val gestor = remember(contexto) { // Conserva la instancia del gestor mientras el contexto no cambie.

        GestorIluminacion( // Crea una instancia de la clase encargada de gestionar el sensor de iluminación.

            contexto = contexto, // Proporciona el contexto necesario para acceder al sensor.

            onLectura = { lux -> // Callback que recibe una lectura válida expresada en lux.

                estado = estado.copy( // Crea una copia del estado actual modificando únicamente las propiedades indicadas.

                    lux = lux, // Actualiza la intensidad luminosa con la nueva lectura.

                    tiempoAgotado = false // Elimina el aviso de tiempo agotado porque se ha recibido una lectura válida.
                )
            }
        )
    }

    // ==========================================
    // GESTIÓN DEL CICLO DE VIDA
    // ==========================================

    // Gestionamos el ciclo de vida del sensor.
    DisposableEffect(gestor, cicloVida) { // Ejecuta el efecto y permite liberar los recursos cuando deja de ser necesario.

        // Comprobamos si existe el sensor.
        estado = estado.copy( // Actualiza el estado conservando las propiedades que no se modifican.

            disponible = gestor.sensorDisponible() // Almacena si el dispositivo dispone de un sensor de iluminación.
        )

        // ==========================================
        // ACTIVACIÓN DEL SENSOR
        // ==========================================

        /**
         * Inicia la escucha del sensor.
         *
         * Reinicia su estado, comprueba la disponibilidad
         * e intenta registrar el listener.
         */
        fun activarSensor() { // Función local encargada de activar el sensor dentro del efecto.

            // Comprobamos que exista el sensor.
            val disponible = gestor.sensorDisponible() // Variable local que indica si el sensor está disponible.

            // Reiniciamos el estado.
            estado = EstadoIluminacion( // Crea un nuevo estado utilizando los valores predeterminados.

                disponible = disponible // Conserva la información sobre la disponibilidad del sensor.
            )

            // Si no existe el sensor, no intentamos iniciarlo.
            if (!disponible) { // Comprueba si el dispositivo no dispone del sensor.

                return // Finaliza la función sin intentar registrar el listener.
            }

            // Intentamos iniciar la escucha.
            val activo = gestor.iniciarEscucha() // Variable local que almacena el resultado del registro del listener.

            estado = estado.copy( // Actualiza el estado del sensor después del intento de activación.

                activo = activo, // Indica si la escucha se ha iniciado correctamente.

                errorInicio = !activo // Indica que existe un error de inicio si no se ha podido activar la escucha.
            )
        }

        // ==========================================
        // DESACTIVACIÓN DEL SENSOR
        // ==========================================

        /**
         * Detiene la escucha del sensor.
         *
         * Elimina el registro del listener y reinicia
         * los datos asociados a la lectura actual.
         */
        fun desactivarSensor() { // Función local encargada de desactivar el sensor dentro del efecto.

            gestor.detenerEscucha() // Detiene la recepción de eventos del sensor de iluminación.

            estado = estado.copy( // Actualiza el estado conservando la información de disponibilidad.

                activo = false, // Indica que la escucha está detenida.

                lux = null, // Elimina la última lectura para evitar mostrarla como una medición actual.

                errorInicio = false, // Reinicia el indicador de error de inicio.

                tiempoAgotado = false // Reinicia el indicador de tiempo de espera agotado.
            )
        }

        // ==========================================
        // OBSERVACIÓN DEL CICLO DE VIDA
        // ==========================================

        // Observamos los eventos del ciclo de vida.
        val observador = LifecycleEventObserver { _, evento -> // Variable local que contiene el observador encargado de recibir los eventos del ciclo de vida.

            when (evento) { // Determina qué operación realizar según el evento recibido.

                Lifecycle.Event.ON_RESUME -> { // Se ejecuta cuando el propietario del ciclo de vida entra en el estado RESUMED.

                    activarSensor() // Inicia la recepción de lecturas del sensor.
                }

                Lifecycle.Event.ON_PAUSE -> { // Se ejecuta cuando el propietario del ciclo de vida abandona el estado RESUMED.

                    desactivarSensor() // Detiene la recepción de lecturas y reinicia el estado correspondiente.
                }

                else -> Unit // No realiza ninguna operación para los demás eventos del ciclo de vida.
            }
        }

        // Registramos el observador.
        cicloVida.lifecycle.addObserver(observador) // Registra el observador para recibir los eventos del ciclo de vida.

        // ==========================================
        // LIBERACIÓN DE RECURSOS
        // ==========================================

        // Liberamos los recursos al abandonar la composición.
        onDispose { // Se ejecuta cuando el efecto abandona la composición o cambia alguna de sus claves.

            cicloVida.lifecycle.removeObserver(observador) // Elimina el observador del ciclo de vida.

            gestor.detenerEscucha() // Detiene la escucha para evitar mantener recursos innecesarios.
        }
    }

    // ==========================================
    // CONTROL DEL TIEMPO DE ESPERA
    // ==========================================

    // Controlamos el tiempo de espera de la primera lectura.
    LaunchedEffect(estado.activo, estado.lux) { // Ejecuta una corrutina que se cancela y reinicia si cambia el estado activo o la lectura.

        if (estado.activo && estado.lux == null) { // Comprueba si el sensor está activo pero todavía no ha proporcionado ninguna lectura.

            // Esperamos un máximo de cinco segundos antes de mostrar el aviso.
            delay(5000L) // Suspende la corrutina durante 5000 milisegundos sin bloquear el hilo principal.

            // Comprobamos si seguimos sin recibir lecturas.
            if (estado.activo && estado.lux == null) { // Comprueba nuevamente el estado después del tiempo de espera.

                estado = estado.copy( // Actualiza el estado del sensor.

                    tiempoAgotado = true // Indica que se ha superado el tiempo de espera de la primera lectura.
                )
            }
        }
    }

    // ==========================================
    // RESULTADO DEL OBSERVADOR
    // ==========================================

    // Devolvemos el estado actual del sensor.
    return estado // Devuelve toda la información necesaria para representar el sensor en la interfaz.
}