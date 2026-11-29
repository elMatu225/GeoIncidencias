package com.example.geoincidencias.mapa // Paquete encargado de gestionar el mapa interactivo.

import com.example.geoincidencias.modelo.Incidencia // Importa la entidad que representa una incidencia.
import org.osmdroid.util.GeoPoint // Permite representar coordenadas geográficas.
import org.osmdroid.views.MapView // Importa el componente visual del mapa de osmdroid.
import org.osmdroid.views.overlay.Marker // Permite crear marcadores sobre el mapa.
import android.graphics.Bitmap // Permite crear y almacenar imágenes formadas por píxeles.
import android.graphics.Canvas // Proporciona un lienzo sobre el que podemos dibujar.
import android.graphics.Paint // Permite configurar los colores, estilos y grosores de los dibujos.
import android.graphics.Path // Permite crear formas personalizadas mediante líneas y curvas.
import android.graphics.drawable.BitmapDrawable // Permite convertir una imagen Bitmap en un Drawable.
import android.graphics.drawable.Drawable // Representa un recurso gráfico que puede dibujarse en Android.
import android.content.Context // Permite acceder al contexto y a los recursos de Android.

import com.example.geoincidencias.modelo.Prioridad // Importa la enumeración de prioridades.
import com.example.geoincidencias.modelo.Estado // Importa la enumeración de estados.

import com.example.geoincidencias.ui.theme.RojoUrgente // Color utilizado para las incidencias urgentes.
import com.example.geoincidencias.ui.theme.AmarilloPendiente // Color utilizado para las incidencias pendientes.
import com.example.geoincidencias.ui.theme.AzulEnProceso // Color utilizado para las incidencias en proceso.
import com.example.geoincidencias.ui.theme.VerdeResuelta // Color utilizado para las incidencias resueltas.

import androidx.compose.ui.graphics.toArgb // Permite convertir un color de Compose en un entero ARGB compatible con Android.

import com.example.geoincidencias.utilidades.ValidadorUbicacion // Importa la utilidad encargada de validar las coordenadas.

// ==========================================
// CREACIÓN DE MARCADORES
// ==========================================

/**
 * Crea un marcador personalizado a partir de
 * una incidencia geolocalizada.
 *
 * Configura su posición, título, descripción,
 * color e icono personalizado.
 *
 * Permite seleccionar la incidencia asociada
 * cuando el usuario pulsa sobre el marcador.
 *
 * Si la incidencia no tiene coordenadas o estas
 * no son válidas, devuelve null.
 */
fun crearMarcadorIncidencia( // Función encargada de generar un marcador individual.

    mapa: MapView, // Parámetro que contiene el mapa al que pertenece el marcador.

    incidencia: Incidencia, // Parámetro que contiene los datos de la incidencia que queremos representar.

    onSeleccionarIncidencia: (Incidencia) -> Unit // Callback que comunica qué incidencia ha seleccionado el usuario.

): Marker? { // Devuelve un marcador o null si no puede crearse.

    // Comprobamos que tenga coordenadas.
    val latitud = incidencia.latitud ?: return null // Variable local que almacena la latitud o finaliza la función si es nula.

    val longitud = incidencia.longitud ?: return null // Variable local que almacena la longitud o finaliza la función si es nula.

    // Evitamos crear marcadores con coordenadas incorrectas.
    if (!ValidadorUbicacion.coordenadasValidas(

            latitud, // Latitud que queremos comprobar.

            longitud // Longitud que queremos comprobar.
        )
    ) {

        return null // No creamos el marcador si las coordenadas son incorrectas.
    }

    // Determinamos el color correspondiente.
    val colorMarcador = obtenerColorMarcador(incidencia) // Variable local que almacena el color ARGB correspondiente a la incidencia.

    return Marker(mapa).apply { // Crea, configura y devuelve un nuevo marcador asociado al mapa.

        // ==========================================
        // POSICIÓN E INFORMACIÓN DEL MARCADOR
        // ==========================================

        // Posición geográfica.
        position = GeoPoint(latitud, longitud) // Establece la ubicación del marcador mediante sus coordenadas.

        // Información de la incidencia.
        title = incidencia.titulo // Asigna el título de la incidencia al marcador.

        snippet = incidencia.descripcion // Asigna la descripción de la incidencia como información adicional.

        // ==========================================
        // APARIENCIA DEL MARCADOR
        // ==========================================

        // Icono personalizado.
        icon = crearIconoMarcador( // Genera y asigna la imagen personalizada del marcador.

            contexto = mapa.context, // Contexto de Android asociado al mapa.

            color = colorMarcador // Color que utilizaremos para dibujar el marcador.
        )

        // Punto de anclaje.
        setAnchor( // Define qué parte de la imagen coincidirá con la posición geográfica.

            Marker.ANCHOR_CENTER, // Centra horizontalmente el marcador respecto a las coordenadas.

            Marker.ANCHOR_BOTTOM // Sitúa la parte inferior del marcador sobre las coordenadas.
        )

        // ==========================================
        // SELECCIÓN DEL MARCADOR
        // ==========================================

        // Detectamos la pulsación del marcador.
        setOnMarkerClickListener { _, _ -> // Listener que se ejecuta cuando el usuario pulsa el marcador.

            // Ignoramos los parámetros del marcador y del mapa
            // mediante _ porque ya tenemos acceso a la incidencia.

            // Comunicamos qué incidencia se ha pulsado.
            onSeleccionarIncidencia(incidencia) // Ejecuta el callback pasando la incidencia asociada al marcador.

            // Indicamos que hemos gestionado la pulsación.
            true // Evita que osmdroid ejecute su comportamiento predeterminado al pulsar el marcador.
        }
    }
}

// ==========================================
// ACTUALIZACIÓN DE LOS MARCADORES
// ==========================================

/**
 * Actualiza los marcadores del mapa y configura
 * la selección de las incidencias.
 *
 * Elimina los marcadores anteriores y genera
 * nuevos marcadores utilizando la lista actualizada.
 *
 * De esta manera, el mapa refleja los cambios
 * realizados sobre las incidencias.
 */
fun actualizarMarcadores( // Función encargada de regenerar los marcadores del mapa.

    mapa: MapView, // Instancia del mapa que queremos actualizar.

    incidencias: List<Incidencia>, // Lista de incidencias que queremos representar.

    onSeleccionarIncidencia: (Incidencia) -> Unit // Callback que se ejecutará al seleccionar cualquier marcador.

) {

    // Eliminamos los marcadores anteriores.
    mapa.overlays.removeAll { overlay -> // Recorre las capas del mapa y elimina aquellas que cumplen la condición.

        overlay is Marker // Comprueba si la capa es un marcador, conservando el resto de capas, como la atribución cartográfica.
    }

    // Recorremos todas las incidencias.
    incidencias.forEach { incidencia -> // Ejecuta el bloque de código una vez por cada incidencia de la lista.

        val marcador = crearMarcadorIncidencia( // Variable local que almacena el marcador generado o null.

            mapa = mapa, // Mapa al que pertenece el marcador.

            incidencia = incidencia, // Incidencia que estamos procesando.

            onSeleccionarIncidencia = onSeleccionarIncidencia // Callback que permite comunicar su selección.
        )

        // Añadimos únicamente los marcadores válidos.
        if (marcador != null) {

            mapa.overlays.add(marcador) // Añade el marcador a la colección de capas del mapa.
        }
    }

    // Actualizamos visualmente el mapa.
    mapa.invalidate() // Solicita que el mapa vuelva a dibujarse para mostrar los cambios realizados.
}

// ==========================================
// ASIGNACIÓN DEL COLOR DEL MARCADOR
// ==========================================

/**
 * Determina el color del marcador según
 * la prioridad y el estado de la incidencia.
 *
 * Las incidencias urgentes tienen preferencia
 * sobre cualquier estado y se representan en rojo.
 *
 * Las incidencias normales utilizan un color
 * diferente dependiendo de su estado.
 */
fun obtenerColorMarcador( // Función encargada de determinar el color del marcador.

    incidencia: Incidencia // Incidencia cuya prioridad y estado queremos comprobar.

): Int { // Devuelve un entero que representa un color en formato ARGB.

    // Las incidencias urgentes tienen preferencia.
    if (incidencia.prioridad == Prioridad.URGENTE.name) { // Compara la prioridad almacenada con el nombre interno de la enumeración.

        return RojoUrgente.toArgb() // Devuelve el color rojo convertido al formato utilizado por Android.
    }

    // Si no es urgente, utilizamos su estado.
    return when (incidencia.estado) { // Evalúa el estado de la incidencia y devuelve el color correspondiente.

        Estado.PENDIENTE.name -> // Si la incidencia está pendiente.

            AmarilloPendiente.toArgb() // Devuelve el color amarillo.

        Estado.EN_PROCESO.name -> // Si la incidencia está en proceso.

            AzulEnProceso.toArgb() // Devuelve el color azul.

        Estado.RESUELTA.name -> // Si la incidencia está resuelta.

            VerdeResuelta.toArgb() // Devuelve el color verde.

        else -> // Si el estado no coincide con ninguno de los anteriores.

            android.graphics.Color.GRAY // Devuelve un color gris como valor alternativo.
    }
}

// ==========================================
// DIBUJO DEL ICONO PERSONALIZADO
// ==========================================

/**
 * Dibuja un icono personalizado para el marcador.
 *
 * Utiliza Bitmap, Canvas, Paint y Path para crear
 * una imagen con forma de marcador geográfico.
 *
 * Adapta sus dimensiones a la densidad de la pantalla
 * para mantener un tamaño visual similar en diferentes
 * dispositivos.
 *
 * Finalmente, convierte la imagen en un Drawable
 * compatible con los marcadores de osmdroid.
 */
fun crearIconoMarcador( // Función encargada de dibujar el icono del marcador.

    contexto: Context, // Contexto necesario para acceder a los recursos y a la densidad de la pantalla.

    color: Int // Color ARGB que utilizaremos para rellenar el marcador.

): Drawable { // Devuelve el recurso gráfico que utilizará el marcador.

    // ==========================================
    // DIMENSIONES DE LA IMAGEN
    // ==========================================

    // Adaptamos el tamaño a la densidad de la pantalla.
    val densidad = contexto.resources.displayMetrics.density // Variable local que contiene el factor de conversión entre dp y píxeles.

    val ancho = (40 * densidad).toInt() // Calcula el ancho equivalente a 40 dp en píxeles y lo convierte a entero.

    val alto = (52 * densidad).toInt() // Calcula el alto equivalente a 52 dp en píxeles y lo convierte a entero.

    // ==========================================
    // CREACIÓN DEL BITMAP Y DEL LIENZO
    // ==========================================

    // Creamos una imagen con fondo transparente.
    val bitmap = Bitmap.createBitmap( // Variable local que almacena la imagen sobre la que dibujaremos.

        ancho, // Anchura de la imagen en píxeles.

        alto, // Altura de la imagen en píxeles.

        Bitmap.Config.ARGB_8888 // Configuración de 32 bits por píxel que permite representar colores y transparencias.
    )

    // Creamos el lienzo sobre el que dibujaremos.
    val canvas = Canvas(bitmap) // Variable local que contiene el lienzo asociado a la imagen Bitmap.

    // Adaptamos las coordenadas del dibujo al tamaño real.
    canvas.scale( // Escala el sistema de coordenadas del lienzo.

        ancho / 40f, // Factor de escala horizontal respecto al ancho original del diseño.

        alto / 52f // Factor de escala vertical respecto al alto original del diseño.
    )

    // Configuramos el pincel.
    val pincel = Paint(Paint.ANTI_ALIAS_FLAG) // Variable local que contiene el pincel con suavizado de bordes activado.

    // ==========================================
    // CREACIÓN DE LA SILUETA DEL MARCADOR
    // ==========================================

    // Creamos la silueta del marcador.
    val forma = Path().apply { // Variable local que contiene el trazado de la figura personalizada.

        moveTo(20f, 50f) // Establece el punto inicial del trazado en la punta inferior del marcador.

        // Dibujamos el lateral izquierdo del marcador.
        cubicTo( // Crea una curva de Bézier cúbica utilizando dos puntos de control y un punto final.

            15f, 40f, // Coordenadas X e Y del primer punto de control.

            2f, 29f, // Coordenadas X e Y del segundo punto de control.

            2f, 20f // Coordenadas X e Y del punto final de la curva.
        )

        // Dibujamos la parte superior redondeada.
        cubicTo(

            2f, -4f, // Primer punto de control que dirige la curva hacia arriba.

            38f, -4f, // Segundo punto de control que proporciona la curvatura superior.

            38f, 20f // Punto final situado en el lateral derecho del marcador.
        )

        // Dibujamos el lateral derecho del marcador.
        cubicTo(

            38f, 29f, // Primer punto de control del lateral derecho.

            25f, 40f, // Segundo punto de control que dirige la curva hacia la punta.

            20f, 50f // Punto final que coincide con el punto inicial del trazado.
        )

        close() // Cierra el trazado para formar una figura completa.
    }

    // ==========================================
    // RELLENO DEL MARCADOR
    // ==========================================

    // Dibujamos el cuerpo del marcador.
    pincel.color = color // Configura el color de relleno recibido como parámetro.

    pincel.style = Paint.Style.FILL // Establece el modo de dibujo para rellenar el interior de la figura.

    canvas.drawPath(forma, pincel) // Dibuja la silueta utilizando el color y el estilo configurados.

    // ==========================================
    // BORDE EXTERIOR
    // ==========================================

    // Dibujamos un borde blanco.
    pincel.color = android.graphics.Color.WHITE // Cambia el color del pincel a blanco.

    pincel.style = Paint.Style.STROKE // Configura el pincel para dibujar únicamente el contorno.

    pincel.strokeWidth = 2f // Establece el grosor del borde en dos unidades del sistema de coordenadas del dibujo.

    canvas.drawPath(forma, pincel) // Dibuja nuevamente la silueta, esta vez mostrando únicamente el borde blanco.

    // ==========================================
    // CÍRCULO INTERIOR
    // ==========================================

    // Dibujamos el círculo blanco interior.
    pincel.style = Paint.Style.FILL // Volvemos a configurar el pincel para rellenar figuras, conservando el color blanco.

    canvas.drawCircle( // Dibuja un círculo sobre el lienzo.

        20f, // Coordenada X del centro del círculo.

        20f, // Coordenada Y del centro del círculo.

        7f, // Radio del círculo.

        pincel // Pincel que contiene el color y el estilo del dibujo.
    )

    // ==========================================
    // CONVERSIÓN DE LA IMAGEN
    // ==========================================

    // Convertimos la imagen en un Drawable.
    return BitmapDrawable( // Crea y devuelve un recurso gráfico compatible con osmdroid.

        contexto.resources, // Recursos de Android necesarios para interpretar correctamente la imagen.

        bitmap // Imagen que contiene el marcador personalizado.
    )
}