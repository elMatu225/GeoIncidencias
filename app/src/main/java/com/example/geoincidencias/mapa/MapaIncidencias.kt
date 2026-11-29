package com.example.geoincidencias.mapa // Paquete encargado de gestionar el mapa interactivo.

import androidx.compose.foundation.layout.fillMaxSize // Permite ocupar todo el espacio disponible.
import androidx.compose.runtime.Composable // Permite declarar funciones que generan interfaces mediante Compose.
import androidx.compose.runtime.DisposableEffect // Permite ejecutar efectos y liberar recursos cuando desaparece un componente.
import androidx.compose.runtime.remember // Permite conservar objetos y valores entre recomposiciones.
import androidx.compose.ui.Modifier // Permite modificar el tamaño, comportamiento y apariencia de los componentes.
import androidx.compose.ui.platform.LocalContext // Permite obtener el contexto actual de Android desde Compose.
import androidx.compose.ui.viewinterop.AndroidView // Permite integrar vistas tradicionales de Android dentro de Compose.
import androidx.lifecycle.Lifecycle // Contiene los estados y eventos del ciclo de vida.
import androidx.lifecycle.LifecycleEventObserver // Permite observar los eventos del ciclo de vida.
import androidx.lifecycle.compose.LocalLifecycleOwner // Permite obtener el propietario del ciclo de vida desde Compose.
import org.osmdroid.tileprovider.tilesource.XYTileSource // Permite configurar una fuente de imágenes cartográficas.
import org.osmdroid.util.GeoPoint // Representa una posición geográfica mediante latitud y longitud.
import org.osmdroid.views.MapView // Componente visual del mapa proporcionado por osmdroid.
import org.osmdroid.views.overlay.CopyrightOverlay // Permite mostrar la atribución de la fuente cartográfica.
import androidx.compose.runtime.LaunchedEffect // Permite ejecutar corrutinas vinculadas a la composición.
import com.example.geoincidencias.modelo.Incidencia // Importa la entidad que representa una incidencia.
import androidx.compose.runtime.rememberUpdatedState // Permite conservar la versión actualizada de un valor o callback.
import androidx.compose.runtime.mutableStateOf // Permite crear estados observables por Compose.
import androidx.compose.runtime.getValue // Permite obtener el valor de un estado mediante el operador by.
import androidx.compose.runtime.setValue // Permite modificar el valor de un estado mediante el operador by.
import com.example.geoincidencias.utilidades.ValidadorUbicacion // Importa la utilidad que comprueba la validez de las coordenadas.

// ==========================================
// COMPONENTE PRINCIPAL DEL MAPA
// ==========================================

/**
 * Componente encargado de mostrar el mapa interactivo
 * de las incidencias registradas.
 *
 * Permite visualizar los marcadores, seleccionar incidencias,
 * localizar una incidencia concreta y gestionar correctamente
 * los recursos del mapa durante el ciclo de vida.
 */
@Composable // Indica que esta función forma parte de la interfaz de Compose.
fun MapaIncidencias(

    incidencias: List<Incidencia>, // Lista de incidencias que utilizaremos para generar los marcadores.

    modifier: Modifier = Modifier, // Permite recibir modificaciones visuales desde el componente padre.

    idIncidenciaLocalizar: Int? = null, // Identificador opcional de la incidencia que queremos localizar en el mapa.

    onIncidenciaLocalizada: () -> Unit = {}, // Callback que comunica que se ha procesado la solicitud de localización.

    onSeleccionarIncidencia: (Incidencia) -> Unit = {} // Callback que devuelve la incidencia seleccionada al pulsar un marcador.

) {

    // ==========================================
    // CONTEXTO Y CICLO DE VIDA
    // ==========================================

    // Obtenemos el contexto actual de Android.
    val contexto = LocalContext.current // Variable local que permite acceder a los recursos y servicios de Android.

    // Obtenemos el propietario del ciclo de vida.
    val cicloVida = LocalLifecycleOwner.current // Variable local que permite observar los eventos del ciclo de vida.

    // ==========================================
    // CREACIÓN Y CONFIGURACIÓN DEL MAPA
    // ==========================================

    // Creamos el mapa y conservamos su instancia.
    val mapa = remember(contexto) { // Conserva la instancia del mapa entre recomposiciones mientras no cambie el contexto.

        MapView(contexto).apply { // Creamos una vista de osmdroid y configuramos sus propiedades mediante apply.

            // Configuramos la fuente cartográfica de OpenStreetMap.
            setTileSource( // Establece el proveedor de imágenes que utilizará el mapa.

                XYTileSource( // Define las características de las imágenes cartográficas.

                    "OpenStreetMap", // Nombre identificativo de la fuente cartográfica.

                    0, // Nivel mínimo de zoom disponible en la fuente.

                    19, // Nivel máximo de zoom disponible en la fuente.

                    256, // Tamaño de cada imagen cartográfica en píxeles.

                    ".png", // Extensión de las imágenes descargadas.

                    arrayOf("https://tile.openstreetmap.org/"), // Array que contiene las direcciones del servidor cartográfico.

                    "© OpenStreetMap contributors" // Texto de atribución de los datos cartográficos.
                )
            )

            // Permitimos realizar zoom mediante gestos táctiles.
            setMultiTouchControls(true) // Habilita los controles multitáctiles, como ampliar y reducir el mapa con dos dedos.

            // Establecemos el zoom inicial.
            controller.setZoom(14.0) // Configura el nivel inicial de ampliación del mapa.

            // Centramos inicialmente el mapa en Murcia.
            controller.setCenter( // Modifica la posición central del mapa.

                GeoPoint(
                    37.9922, // Latitud inicial.
                    -1.1307 // Longitud inicial.
                )
            )

            // Mostramos la atribución cartográfica.
            overlays.add(
                CopyrightOverlay(contexto) // Añade una capa que muestra la atribución de la fuente cartográfica.
            )
        }
    }

    // ==========================================
    // ESTADOS Y CALLBACKS DEL MAPA
    // ==========================================

    // Conservamos la versión actual del callback.
    val seleccionActualizada = rememberUpdatedState(

        onSeleccionarIncidencia // Callback actualizado que se ejecutará al seleccionar una incidencia.
    )

    // Controla si ya hemos establecido la posición inicial.
    var posicionInicialEstablecida by remember(mapa) { // Variable de estado local asociada a la instancia del mapa.

        mutableStateOf(false) // Inicialmente todavía no hemos establecido la posición basada en las incidencias.
    }

    // ==========================================
    // ACTUALIZACIÓN DE LOS MARCADORES
    // ==========================================

    // Actualizamos los marcadores cuando cambia la lista.
    LaunchedEffect(mapa, incidencias) { // Ejecuta el bloque inicialmente y cuando cambia alguna de sus claves.

        actualizarMarcadores( // Llama a la función encargada de eliminar y regenerar los marcadores.

            mapa = mapa, // Instancia del mapa sobre la que trabajaremos.

            incidencias = incidencias, // Lista actualizada de incidencias.

            onSeleccionarIncidencia = { incidencia -> // Lambda que recibe la incidencia asociada al marcador pulsado.

                seleccionActualizada.value(incidencia) // Ejecuta la versión más reciente del callback de selección.
            }
        )
    }

    // ==========================================
    // POSICIÓN INICIAL DEL MAPA
    // ==========================================

    // Establecemos la posición inicial del mapa.
    LaunchedEffect(mapa, incidencias, idIncidenciaLocalizar) {

        // Evitamos centrar repetidamente el mapa.
        if (posicionInicialEstablecida) {

            return@LaunchedEffect // Finaliza únicamente la ejecución de este efecto.
        }

        // Si existe una solicitud de localización,
        // dejamos que la gestione su propio LaunchedEffect.
        if (idIncidenciaLocalizar != null) {

            posicionInicialEstablecida = true // Evita que el centrado automático interfiera con la localización solicitada.

            return@LaunchedEffect
        }

        // Buscamos la primera incidencia con ubicación válida.
        val primeraIncidencia = incidencias.firstOrNull { // Variable local que almacena la primera incidencia que cumple la condición o null.

            ValidadorUbicacion.coordenadasValidas( // Comprueba que las coordenadas puedan representarse correctamente en el mapa.

                it.latitud, // Latitud de la incidencia que estamos comprobando.

                it.longitud // Longitud de la incidencia que estamos comprobando.
            )
        }

        if (primeraIncidencia != null) { // Comprobamos que se haya encontrado una incidencia válida.

            val latitud = primeraIncidencia.latitud
                ?: return@LaunchedEffect // Obtiene la latitud o finaliza el efecto si es nula.

            val longitud = primeraIncidencia.longitud
                ?: return@LaunchedEffect // Obtiene la longitud o finaliza el efecto si es nula.

            mapa.controller.setCenter( // Centramos el mapa en la ubicación encontrada.

                GeoPoint(latitud, longitud) // Creamos el punto geográfico mediante sus coordenadas.
            )

            posicionInicialEstablecida = true // Indicamos que ya hemos establecido la posición inicial.
        }
    }

    // ==========================================
    // LOCALIZACIÓN DE UNA INCIDENCIA CONCRETA
    // ==========================================

    // Localizamos una incidencia concreta en el mapa.
    LaunchedEffect(mapa, idIncidenciaLocalizar, incidencias) {

        // Si no hay ninguna solicitud, no hacemos nada.
        val id = idIncidenciaLocalizar
            ?: return@LaunchedEffect // Obtiene el identificador solicitado o finaliza el efecto si es nulo.

        // Buscamos la incidencia correspondiente.
        val incidencia = incidencias.find { // Recorre la lista hasta encontrar la primera incidencia que cumple la condición.

            it.id == id // Compara el identificador de cada incidencia con el solicitado.

        } ?: return@LaunchedEffect // Finaliza el efecto si no encuentra ninguna coincidencia.

        // Comprobamos que sus coordenadas no sean nulas.
        val latitud = incidencia.latitud
            ?: return@LaunchedEffect

        val longitud = incidencia.longitud
            ?: return@LaunchedEffect

        // Comprobamos si las coordenadas se encuentran dentro de los límites permitidos.
        if (!ValidadorUbicacion.coordenadasValidas(

                latitud, // Latitud que queremos validar.

                longitud // Longitud que queremos validar.
            )
        ) {

            onIncidenciaLocalizada() // Notifica nuevamente que la solicitud ha sido procesada si las coordenadas no son válidas.

            return@LaunchedEffect // Finaliza la ejecución del efecto.
        }

        // Creamos el punto geográfico de destino.
        val destino = GeoPoint( // Variable local que representa la posición geográfica de la incidencia.

            latitud, // Coordenada de latitud.

            longitud // Coordenada de longitud.
        )

        // Centramos el mapa y aumentamos el zoom.
        mapa.controller.setZoom(18.0) // Aumenta el nivel de ampliación para mostrar la ubicación con mayor detalle.

        mapa.controller.setCenter(destino) // Desplaza el centro del mapa hasta la ubicación de la incidencia.

        posicionInicialEstablecida = true // Evita que el centrado automático vuelva a modificar la posición.

        // Indicamos que hemos procesado la localización.
        onIncidenciaLocalizada() // Ejecuta el callback que informa al componente padre.

    }

    // ==========================================
    // GESTIÓN DEL CICLO DE VIDA
    // ==========================================

    // Gestionamos el ciclo de vida del mapa.
    DisposableEffect(mapa, cicloVida) { // Registra un efecto que permite liberar recursos cuando desaparece el componente.

        val observador = LifecycleEventObserver { _, evento -> // Variable local que contiene el observador de eventos del ciclo de vida.

            // El primer parámetro se ignora mediante _ porque no necesitamos utilizarlo.

            when (evento) { // Evalúa el evento recibido para realizar la acción correspondiente.

                Lifecycle.Event.ON_RESUME -> mapa.onResume() // Reanuda el funcionamiento del mapa cuando la actividad vuelve a estar activa.

                Lifecycle.Event.ON_PAUSE -> mapa.onPause() // Pausa el funcionamiento del mapa cuando la actividad deja de estar activa.

                else -> Unit // No realiza ninguna operación para el resto de eventos.
            }
        }

        // Registramos el observador.
        cicloVida.lifecycle.addObserver(observador) // Permite comenzar a recibir los eventos del ciclo de vida.

        // Liberamos los recursos cuando desaparece el componente.
        onDispose { // Se ejecuta cuando el efecto abandona la composición o cambian sus claves.

            cicloVida.lifecycle.removeObserver(observador) // Elimina el observador para dejar de recibir eventos.

            mapa.onPause() // Pausa el mapa antes de liberar sus recursos.

            mapa.onDetach() // Desvincula el mapa y libera los recursos utilizados por osmdroid.
        }
    }

    // ==========================================
    // INTEGRACIÓN DEL MAPA EN COMPOSE
    // ==========================================

    // Integramos la vista tradicional dentro de Compose.
    AndroidView( // Componente que permite mostrar una View tradicional de Android en una interfaz Compose.

        factory = { mapa }, // Lambda que devuelve la instancia del mapa que queremos mostrar.

        modifier = modifier // Aplica las modificaciones recibidas desde el componente padre.
            .fillMaxSize() // Hace que el mapa ocupe todo el espacio disponible dentro de su contenedor.
    )
}