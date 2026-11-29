package com.example.geoincidencias.sensores // Paquete que contiene las funcionalidades relacionadas con los sensores.

import android.content.Context // Permite acceder al contexto y a los servicios del sistema Android.
import android.hardware.Sensor // Representa un sensor del dispositivo.
import android.hardware.SensorEvent // Contiene los datos proporcionados por un sensor.
import android.hardware.SensorEventListener // Interfaz que permite recibir eventos y cambios de precisión de los sensores.
import android.hardware.SensorManager // Permite obtener los sensores y gestionar sus listeners.

// ==========================================
// GESTOR DEL SENSOR DE ILUMINACIÓN
// ==========================================

/**
 * Gestiona el acceso al sensor de iluminación ambiental
 * y comunica las lecturas obtenidas.
 *
 * Permite comprobar la disponibilidad del sensor,
 * iniciar y detener la recepción de lecturas
 * y descartar valores incorrectos.
 *
 * Las lecturas válidas se comunican mediante
 * un callback que recibe la intensidad luminosa en lux.
 */
class GestorIluminacion( // Clase encargada de gestionar el sensor de iluminación ambiental.

    contexto: Context, // Parámetro necesario para acceder al servicio de sensores.

    private val onLectura: (Float) -> Unit // Propiedad privada que almacena la función que recibirá cada lectura válida en lux.

) : SensorEventListener { // Implementa la interfaz necesaria para recibir los eventos del sensor.

    // ==========================================
    // ACCESO AL SENSOR
    // ==========================================

    // Obtenemos el servicio de sensores de Android.
    private val gestorSensores = contexto.applicationContext // Utiliza el contexto de la aplicación en lugar de conservar el de una Activity.

        .getSystemService(Context.SENSOR_SERVICE) as SensorManager // Obtiene el servicio de sensores y lo convierte al tipo SensorManager.

    // Obtenemos el sensor de iluminación del dispositivo.
    private val sensorIluminacion: Sensor? = // Propiedad privada que almacena el sensor de iluminación o null si no está disponible.

        gestorSensores.getDefaultSensor(Sensor.TYPE_LIGHT) // Obtiene el sensor predeterminado de iluminación ambiental.

    // Indica si estamos escuchando el sensor.
    private var escuchando = false // Propiedad privada mutable que indica si el listener está registrado.

    // ==========================================
    // DISPONIBILIDAD DEL SENSOR
    // ==========================================

    /**
     * Comprueba si el dispositivo dispone
     * de un sensor de iluminación.
     *
     * Devuelve true si el sensor está disponible
     * o false si no existe en el dispositivo.
     */
    fun sensorDisponible(): Boolean { // Función pública encargada de comprobar la disponibilidad del sensor.

        return sensorIluminacion != null // Comprueba si hemos obtenido una referencia válida al sensor.
    }

    // ==========================================
    // INICIO DE LA ESCUCHA
    // ==========================================

    /**
     * Inicia la recepción de lecturas del sensor.
     *
     * Comprueba que el sensor exista y evita
     * registrar varias veces el mismo listener.
     *
     * Devuelve true si la escucha está activa
     * o false si no se ha podido iniciar.
     */
    fun iniciarEscucha(): Boolean { // Función pública encargada de comenzar a recibir lecturas.

        // Evitamos registrar varias veces el listener.
        if (escuchando) { // Comprueba si ya estamos recibiendo eventos del sensor.

            return true // Finaliza la función indicando que la escucha ya está activa.
        }

        // Comprobamos que exista el sensor.
        val sensor = sensorIluminacion ?: return false // Variable local que almacena el sensor. Devuelve false si no está disponible.

        return try { // Intenta registrar el listener y devuelve el resultado de la operación.

            escuchando = gestorSensores.registerListener( // Registra el listener y almacena el resultado del registro.

                this, // Instancia actual de GestorIluminacion que recibirá los eventos.

                sensor, // Sensor del que queremos recibir las lecturas.

                SensorManager.SENSOR_DELAY_NORMAL // Solicita una frecuencia de muestreo normal, adecuada para actualizar la interfaz.
            )

            escuchando // Devuelve true si el listener se ha registrado correctamente.

        } catch (e: RuntimeException) { // Captura posibles excepciones producidas al registrar el listener.

            // Registramos el error para facilitar la depuración.
            android.util.Log.e( // Registra un mensaje de error en Logcat.

                "GestorIluminacion", // Etiqueta que identifica el origen del mensaje.

                "No se ha podido iniciar el sensor", // Mensaje descriptivo del error.

                e // Excepción capturada.
            )

            escuchando = false // Actualiza el estado indicando que la escucha no está activa.

            false // Devuelve false para comunicar que no se ha podido iniciar el sensor.
        }
    }

    // ==========================================
    // DETENCIÓN DE LA ESCUCHA
    // ==========================================

    /**
     * Detiene la recepción de lecturas del sensor.
     *
     * Elimina el registro del listener para evitar
     * recibir eventos cuando ya no son necesarios.
     */
    fun detenerEscucha() { // Función pública encargada de detener la escucha del sensor.

        if (escuchando) { // Comprueba si actualmente existe un listener registrado.

            gestorSensores.unregisterListener(this) // Elimina el registro de la instancia actual como listener.

            escuchando = false // Actualiza el estado indicando que la escucha está detenida.
        }
    }

    // ==========================================
    // RECEPCIÓN DE LECTURAS
    // ==========================================

    /**
     * Se ejecuta cuando el sensor proporciona
     * una nueva lectura.
     *
     * Comprueba que el evento corresponda al sensor
     * de iluminación y que la lectura sea válida
     * antes de comunicarla al observador.
     */
    override fun onSensorChanged( // Sobrescribe el método encargado de recibir los eventos de los sensores.

        evento: SensorEvent? // Parámetro anulable que contiene la información proporcionada por el sensor.

    ) {

        // Comprobamos que exista un evento válido.
        if (evento == null) { // Comprueba si el evento recibido es nulo.

            return // Finaliza el método si no existe ningún evento.
        }

        // Comprobamos que corresponda al sensor de luz.
        if (evento.sensor.type != Sensor.TYPE_LIGHT) { // Comprueba si el evento procede de un sensor diferente al de iluminación.

            return // Descarta los eventos procedentes de otros sensores.
        }

        // Obtenemos la intensidad luminosa.
        val lux = evento.values.firstOrNull() ?: return // Variable local que almacena el primer valor del evento, correspondiente a la intensidad luminosa en lux.

        // Descartamos lecturas incorrectas.
        if (NivelIluminacion.obtenerNivel(lux) == null) { // Comprueba si la lectura puede clasificarse dentro de un nivel de iluminación válido.

            return // Descarta las lecturas negativas, infinitas o NaN.
        }

        // Comunicamos la lectura obtenida.
        onLectura(lux) // Ejecuta el callback proporcionando la intensidad luminosa obtenida.
    }

    // ==========================================
    // CAMBIOS DE PRECISIÓN
    // ==========================================

    /**
     * Se ejecuta cuando cambia la precisión del sensor.
     *
     * No necesitamos realizar ninguna operación
     * adicional cuando se produce este evento.
     */
    override fun onAccuracyChanged( // Sobrescribe el método que recibe los cambios de precisión del sensor.

        sensor: Sensor?, // Parámetro anulable que contiene el sensor cuya precisión ha cambiado.

        precision: Int // Parámetro que contiene el nuevo estado de precisión.

    ) {

        // No necesitamos gestionar este evento.
    }
}