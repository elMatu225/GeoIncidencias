package com.example.geoincidencias.sensores // Paquete que contiene las funcionalidades relacionadas con los sensores.

import android.content.Context // Permite acceder al contexto y a los servicios del sistema Android.
import android.hardware.Sensor // Representa un sensor físico o virtual del dispositivo.
import android.hardware.SensorEvent // Contiene los datos proporcionados por un sensor.
import android.hardware.SensorEventListener // Interfaz que permite recibir eventos y cambios de precisión de los sensores.
import android.hardware.SensorManager // Permite acceder a los sensores y gestionar sus listeners.
import android.os.SystemClock // Permite obtener referencias temporales del sistema independientes de la hora configurada.
import android.util.Log // Permite registrar mensajes y errores en Logcat.
import kotlin.math.sqrt // Importa la función matemática que calcula la raíz cuadrada.

// ==========================================
// GESTOR DEL ACELERÓMETRO
// ==========================================

/**
 * Gestiona el acelerómetro y detecta
 * agitaciones del dispositivo.
 *
 * Analiza la aceleración registrada en los tres ejes
 * del dispositivo para detectar movimientos intensos.
 *
 * Utiliza un umbral de detección, un umbral de rearme
 * y un intervalo mínimo entre agitaciones para evitar
 * detecciones consecutivas no deseadas.
 *
 * Cuando detecta una agitación válida, ejecuta
 * el callback proporcionado desde el formulario.
 */
class GestorAcelerometro( // Clase encargada de gestionar el acelerómetro.

    contexto: Context, // Parámetro que permite acceder al servicio de sensores de Android.

    private val onAgitacion: () -> Unit // Propiedad privada que almacena la función que se ejecutará cuando se detecte una agitación.

) : SensorEventListener { // Implementa la interfaz necesaria para recibir eventos del sensor.

    // ==========================================
    // CONSTANTES DE DETECCIÓN
    // ==========================================

    companion object { // Contiene las constantes compartidas por todas las instancias de la clase.

        // Intensidad necesaria para detectar una agitación.
        private const val UMBRAL_AGITACION = 2.7f // Aceleración mínima expresada en múltiplos de la gravedad terrestre.

        // Intensidad necesaria para rearmar la detección.
        private const val UMBRAL_REARME = 1.5f // La aceleración debe bajar de este valor antes de permitir otra detección.

        // Tiempo mínimo entre agitaciones.
        private const val INTERVALO_AGITACION = 1500L // Intervalo mínimo de 1500 milisegundos entre agitaciones aceptadas.
    }

    // ==========================================
    // ACCESO AL SENSOR
    // ==========================================

    // Servicio de sensores de Android.
    private val gestorSensores = contexto.applicationContext // Utiliza el contexto de la aplicación para evitar conservar referencias innecesarias a una Activity.

        .getSystemService(Context.SENSOR_SERVICE) as SensorManager // Obtiene el servicio de sensores y lo convierte al tipo SensorManager.

    // Obtenemos el acelerómetro.
    private val acelerometro: Sensor? = // Propiedad privada que almacena el acelerómetro o null si no está disponible.

        gestorSensores.getDefaultSensor( // Obtiene el sensor predeterminado del tipo indicado.

            Sensor.TYPE_ACCELEROMETER // Identificador del sensor de aceleración.
        )

    // ==========================================
    // ESTADO DE LA DETECCIÓN
    // ==========================================

    private var escuchando = false // Propiedad privada mutable que indica si el listener está registrado correctamente.

    private var ultimaAgitacion: Long? = null // Almacena el instante de la última agitación aceptada. Inicialmente no existe ninguna.

    private var preparado = true // Indica si el sistema está preparado para detectar una nueva agitación.

    // ==========================================
    // DISPONIBILIDAD DEL SENSOR
    // ==========================================

    /**
     * Comprueba si existe el acelerómetro.
     *
     * Devuelve true si el dispositivo dispone del sensor
     * o false si no está disponible.
     */
    fun sensorDisponible(): Boolean { // Función pública que comprueba la disponibilidad del acelerómetro.

        return acelerometro != null // Devuelve true si hemos obtenido una referencia al sensor.
    }

    // ==========================================
    // INICIO DE LA ESCUCHA
    // ==========================================

    /**
     * Inicia la escucha del acelerómetro.
     *
     * Evita registrar varias veces el mismo listener
     * y comprueba que el sensor esté disponible.
     *
     * Devuelve true si la escucha está activa
     * o false si no se ha podido iniciar.
     */
    fun iniciarEscucha(): Boolean { // Función pública encargada de comenzar a recibir eventos del acelerómetro.

        if (escuchando) { // Comprueba si el sensor ya está siendo escuchado.

            return true // Evita registrar nuevamente el listener.
        }

        val sensor = acelerometro ?: return false // Variable local que contiene el acelerómetro. Si no existe, finaliza devolviendo false.

        preparado = true // Rearma la detección al iniciar la escucha.

        return try { // Intenta registrar el listener y devuelve el resultado de la operación.

            escuchando = gestorSensores.registerListener( // Registra el listener y almacena si la operación ha sido satisfactoria.

                this, // Instancia actual de GestorAcelerometro, que implementa SensorEventListener.

                sensor, // Sensor del que queremos recibir eventos.

                SensorManager.SENSOR_DELAY_GAME // Solicita una frecuencia de muestreo adecuada para detectar movimientos rápidos.
            )

            escuchando // Devuelve el resultado del registro del listener.

        } catch (e: RuntimeException) { // Captura posibles excepciones durante el registro del sensor.

            Log.e( // Registra el error en Logcat para facilitar su depuración.

                "GestorAcelerometro", // Etiqueta que permite identificar el origen del mensaje.

                "Error al iniciar el acelerómetro", // Mensaje que describe el error producido.

                e // Excepción capturada, incluyendo información sobre su origen.
            )

            escuchando = false // Indica que no se ha podido iniciar la escucha.

            false // Devuelve false para comunicar que la operación ha fallado.
        }
    }

    // ==========================================
    // DETENCIÓN DE LA ESCUCHA
    // ==========================================

    /**
     * Detiene la escucha del acelerómetro.
     *
     * Elimina el registro del listener para dejar
     * de recibir eventos y evitar un consumo
     * innecesario de recursos y batería.
     */
    fun detenerEscucha() { // Función pública encargada de detener la recepción de eventos.

        if (escuchando) { // Comprueba si actualmente existe un listener registrado.

            gestorSensores.unregisterListener(this) // Elimina el registro de la instancia actual como listener.

            escuchando = false // Actualiza el estado para indicar que la escucha está detenida.
        }
    }

    // ==========================================
    // RECEPCIÓN Y ANÁLISIS DE MOVIMIENTOS
    // ==========================================

    /**
     * Recibe y analiza los movimientos del dispositivo.
     *
     * Comprueba que los datos recibidos sean válidos,
     * calcula la magnitud de la aceleración y determina
     * si se ha producido una agitación.
     *
     * Controla el rearme y el intervalo mínimo entre
     * detecciones para reducir activaciones involuntarias.
     */
    override fun onSensorChanged( // Sobrescribe el método de SensorEventListener que recibe las nuevas lecturas.

        evento: SensorEvent? // Parámetro anulable que contiene los datos proporcionados por el sensor.

    ) {

        // ==========================================
        // VALIDACIÓN DEL EVENTO
        // ==========================================

        if (!escuchando || evento == null) { // Comprueba si la escucha está detenida o si no existe un evento válido.

            return // Finaliza el método sin analizar el evento.
        }

        if (evento.sensor.type != Sensor.TYPE_ACCELEROMETER) { // Comprueba que el evento proceda del acelerómetro.

            return // Descarta los eventos procedentes de otros sensores.
        }

        if (evento.values.size < 3) { // Comprueba que existan datos correspondientes a los tres ejes.

            return // Descarta el evento si no contiene suficientes valores.
        }

        // ==========================================
        // OBTENCIÓN DE LOS EJES
        // ==========================================

        // Aceleración de cada eje.
        val x = evento.values[0] // Variable local que contiene la aceleración del eje X en metros por segundo al cuadrado.

        val y = evento.values[1] // Variable local que contiene la aceleración del eje Y en metros por segundo al cuadrado.

        val z = evento.values[2] // Variable local que contiene la aceleración del eje Z en metros por segundo al cuadrado.

        // Descartamos valores incorrectos.
        if (!x.isFinite() || !y.isFinite() || !z.isFinite()) { // Comprueba si alguno de los valores es infinito o NaN.

            return // Finaliza el método si existe algún valor incorrecto.
        }

        // ==========================================
        // CÁLCULO DE LA ACELERACIÓN
        // ==========================================

        // Calculamos la magnitud de la aceleración en g.
        val aceleracion = sqrt( // Variable local que contiene la magnitud total de la aceleración.

            x * x + y * y + z * z // Suma los cuadrados de las aceleraciones de los tres ejes.

        ) / SensorManager.GRAVITY_EARTH // Divide el resultado entre la gravedad terrestre para expresarlo en unidades g.

        // ==========================================
        // REARME DE LA DETECCIÓN
        // ==========================================

        // Rearmamos la detección al reducirse el movimiento.
        if (aceleracion < UMBRAL_REARME) { // Comprueba si la magnitud de la aceleración ha descendido por debajo del umbral de rearme.

            preparado = true // Permite detectar una nueva agitación.

            return // Finaliza el análisis de esta lectura porque no representa una agitación.
        }

        // ==========================================
        // DETECCIÓN DE UNA AGITACIÓN
        // ==========================================

        // Comprobamos si existe una agitación.
        if (aceleracion >= UMBRAL_AGITACION && preparado) { // Comprueba si se supera el umbral de detección y el sistema está preparado.

            preparado = false // Bloquea nuevas detecciones hasta que la aceleración descienda por debajo del umbral de rearme.

            val tiempoActual = SystemClock.elapsedRealtime() // Variable local que contiene los milisegundos transcurridos desde el arranque del dispositivo, incluyendo la suspensión.

            val anterior = ultimaAgitacion // Variable local que contiene el instante de la última agitación aceptada.

            // ==========================================
            // CONTROL DEL INTERVALO ENTRE AGITACIONES
            // ==========================================

            // Evitamos detectar agitaciones consecutivas demasiado próximas.
            if (
                anterior != null && // Comprueba si ya se ha registrado anteriormente una agitación.

                tiempoActual - anterior < INTERVALO_AGITACION // Comprueba si todavía no ha transcurrido el intervalo mínimo.
            ) {

                return // Descarta la agitación si se ha producido demasiado pronto.
            }

            ultimaAgitacion = tiempoActual // Actualiza el instante de la última agitación aceptada.

            // Comunicamos la agitación detectada.
            onAgitacion() // Ejecuta el callback que permite al formulario reaccionar ante la agitación.
        }
    }

    // ==========================================
    // CAMBIOS DE PRECISIÓN
    // ==========================================

    /**
     * Se ejecuta cuando cambia la precisión
     * del acelerómetro.
     *
     * No necesitamos realizar ninguna operación
     * cuando se produce este evento.
     */
    override fun onAccuracyChanged( // Método de SensorEventListener que recibe los cambios de precisión.

        sensor: Sensor?, // Parámetro anulable que contiene el sensor cuya precisión ha cambiado.

        precision: Int // Parámetro que contiene el nuevo estado de precisión del sensor.

    ) {

        // No necesitamos gestionar este evento.
    }
}