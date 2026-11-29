package com.example.geoincidencias.sensores // Paquete que contiene las funcionalidades relacionadas con los sensores.

import androidx.compose.runtime.Composable // Permite declarar funciones que forman parte de la composición de Jetpack Compose.
import androidx.compose.runtime.DisposableEffect // Permite ejecutar efectos secundarios que requieren liberar recursos al finalizar.
import androidx.compose.runtime.getValue // Permite obtener el valor de un estado mediante la delegación by.
import androidx.compose.runtime.mutableStateOf // Permite crear estados observables y mutables en Compose.
import androidx.compose.runtime.remember // Permite conservar valores entre recomposiciones.
import androidx.compose.runtime.rememberUpdatedState // Permite acceder a la versión actualizada de un valor sin recrear un efecto u objeto.
import androidx.compose.runtime.setValue // Permite modificar el valor de un estado mediante la delegación by.
import androidx.compose.ui.platform.LocalContext // Permite acceder al contexto de Android desde una función composable.
import androidx.lifecycle.Lifecycle // Proporciona los estados y eventos del ciclo de vida.
import androidx.lifecycle.LifecycleEventObserver // Permite observar los eventos del ciclo de vida.
import androidx.lifecycle.compose.LocalLifecycleOwner // Permite obtener el propietario del ciclo de vida desde Jetpack Compose.

// ==========================================
// OBSERVADOR DEL ACELERÓMETRO
// ==========================================

/**
 * Gestiona el acelerómetro desde Jetpack Compose.
 *
 * Conserva una instancia del gestor del acelerómetro
 * entre recomposiciones y controla su funcionamiento
 * según el ciclo de vida de la pantalla.
 *
 * Permite habilitar o deshabilitar la detección
 * de agitaciones según el estado del formulario.
 *
 * Devuelve un valor booleano que indica si
 * la escucha del acelerómetro está activa.
 */
@Composable // Indica que esta función forma parte de la composición y puede utilizar estados y efectos de Compose.

fun observarAcelerometro( // Función composable encargada de observar y gestionar el acelerómetro.

    habilitado: Boolean = true, // Parámetro que indica si queremos permitir la detección de agitaciones. Por defecto está habilitada.

    onAgitacion: () -> Unit // Callback que se ejecutará cuando se detecte una agitación válida.

): Boolean { // Devuelve true si la escucha del acelerómetro está activa.

    // ==========================================
    // CONTEXTO Y CICLO DE VIDA
    // ==========================================

    val contexto = LocalContext.current.applicationContext // Variable local que contiene el contexto de la aplicación.

    val cicloVida = LocalLifecycleOwner.current // Variable local que contiene el propietario del ciclo de vida actual.

    // ==========================================
    // ACTUALIZACIÓN DE LOS CALLBACKS
    // ==========================================

    // Conservamos la versión actualizada del callback.
    val callbackActualizado = rememberUpdatedState(onAgitacion) // Permite acceder a la versión más reciente del callback sin recrear el gestor.

    // Conservamos el estado actual de habilitación.
    val habilitadoActualizado = rememberUpdatedState(habilitado) // Permite consultar el valor actualizado de habilitado desde el callback del sensor.

    // ==========================================
    // ESTADO DEL ACELERÓMETRO
    // ==========================================

    var activo by remember { // Variable local observable que indica si la escucha está activa y conserva su valor entre recomposiciones.

        mutableStateOf(false) // Inicializa el estado indicando que el acelerómetro todavía no está siendo escuchado.
    }

    // ==========================================
    // CREACIÓN DEL GESTOR
    // ==========================================

    // Creamos el gestor del acelerómetro.
    val gestor = remember(contexto) { // Conserva la instancia del gestor mientras el contexto no cambie.

        GestorAcelerometro( // Crea una instancia de la clase encargada de gestionar el acelerómetro.

            contexto = contexto, // Proporciona el contexto necesario para acceder al servicio de sensores.

            onAgitacion = { // Callback que se ejecutará cuando el gestor detecte una agitación.

                if (habilitadoActualizado.value) { // Comprueba si la detección continúa habilitada en ese momento.

                    callbackActualizado.value() // Ejecuta la versión más reciente del callback proporcionado por el formulario.
                }
            }
        )
    }

    // ==========================================
    // GESTIÓN DEL CICLO DE VIDA
    // ==========================================

    // Gestionamos el ciclo de vida del sensor.
    DisposableEffect(gestor, cicloVida, habilitado) { // Ejecuta el efecto al entrar en la composición y lo reinicia si cambia alguna de sus claves.

        activo = false // Reinicia el estado antes de registrar el observador del ciclo de vida.

        val observador = LifecycleEventObserver { _, evento -> // Variable local que contiene el observador de los eventos del ciclo de vida. El primer parámetro no se utiliza.

            when (evento) { // Determina qué operación realizar según el evento recibido.

                // ==========================================
                // PANTALLA ACTIVA
                // ==========================================

                Lifecycle.Event.ON_RESUME -> { // Se ejecuta cuando el propietario del ciclo de vida entra en el estado RESUMED.

                    activo = habilitado && // Comprueba que la detección de agitaciones esté habilitada.

                            gestor.iniciarEscucha() // Inicia la escucha si está habilitada y almacena el resultado.
                }

                // ==========================================
                // PANTALLA PAUSADA
                // ==========================================

                Lifecycle.Event.ON_PAUSE -> { // Se ejecuta cuando el propietario del ciclo de vida abandona el estado RESUMED.

                    gestor.detenerEscucha() // Detiene la recepción de eventos del acelerómetro.

                    activo = false // Actualiza el estado indicando que la escucha está detenida.
                }

                else -> Unit // No realiza ninguna operación para los demás eventos del ciclo de vida.
            }
        }

        cicloVida.lifecycle.addObserver(observador) // Registra el observador para comenzar a recibir los eventos del ciclo de vida.

        // ==========================================
        // LIBERACIÓN DE RECURSOS
        // ==========================================

        onDispose { // Se ejecuta cuando el efecto abandona la composición o cambia alguna de sus claves.

            cicloVida.lifecycle.removeObserver(observador) // Elimina el observador para dejar de recibir eventos del ciclo de vida.

            gestor.detenerEscucha() // Detiene el acelerómetro para evitar mantener un listener innecesario.
        }
    }

    // ==========================================
    // RESULTADO DEL OBSERVADOR
    // ==========================================

    return activo // Devuelve el estado actual de la escucha del acelerómetro.
}