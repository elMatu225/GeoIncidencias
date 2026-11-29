package com.example.geoincidencias.sensores // Paquete que contiene las funcionalidades relacionadas con los sensores.

import androidx.compose.foundation.Canvas // Permite dibujar elementos gráficos personalizados.
import androidx.compose.foundation.background // Permite establecer el fondo de un componente mediante Modifier.
import androidx.compose.foundation.isSystemInDarkTheme // Permite comprobar si el dispositivo utiliza el tema oscuro.
import androidx.compose.foundation.layout.* // Importa los componentes y modificadores de distribución, como Column, Row, Box, padding y size.
import androidx.compose.foundation.shape.RoundedCornerShape // Permite crear formas con esquinas redondeadas.
import androidx.compose.material.icons.Icons // Proporciona acceso a los iconos de Material Design.
import androidx.compose.material.icons.filled.Brightness2 // Icono utilizado para representar una iluminación baja.
import androidx.compose.material.icons.filled.Brightness5 // Icono utilizado para representar una iluminación normal.
import androidx.compose.material.icons.filled.Brightness7 // Icono utilizado para representar una iluminación alta.
import androidx.compose.material.icons.filled.LightMode // Icono utilizado en el aviso de sensor no disponible.
import androidx.compose.material3.* // Importa los componentes de Material Design 3, como Text, Surface, Icon y CircularProgressIndicator.
import androidx.compose.runtime.Composable // Permite declarar funciones composables.
import androidx.compose.ui.Alignment // Permite establecer la alineación de los componentes.
import androidx.compose.ui.Modifier // Permite modificar el tamaño, posición, apariencia y comportamiento de los componentes.
import androidx.compose.ui.geometry.Offset // Permite representar una posición mediante coordenadas X e Y.
import androidx.compose.ui.geometry.Size // Permite representar las dimensiones de un elemento gráfico.
import androidx.compose.ui.graphics.Color // Permite representar y utilizar colores.
import androidx.compose.ui.graphics.StrokeCap // Permite definir la forma de los extremos de un trazo.
import androidx.compose.ui.graphics.drawscope.Stroke // Permite dibujar figuras utilizando únicamente su contorno.
import androidx.compose.ui.graphics.vector.ImageVector // Representa una imagen vectorial, como los iconos de Material Design.
import androidx.compose.ui.res.stringResource // Permite obtener recursos de texto traducidos desde Compose.
import androidx.compose.ui.text.font.FontWeight // Permite establecer el grosor de los textos.
import androidx.compose.ui.text.style.TextAlign // Permite establecer la alineación del contenido de un texto.
import androidx.compose.ui.unit.dp // Permite expresar dimensiones independientes de la densidad de pantalla.
import com.example.geoincidencias.R // Proporciona acceso a los recursos de la aplicación.
import com.example.geoincidencias.ui.theme.* // Importa los colores y elementos del tema personalizado de GeoIncidencias.
import androidx.compose.ui.tooling.preview.Preview // Permite visualizar componentes composables desde Android Studio.
import com.example.geoincidencias.ui.theme.GeoIncidenciasTheme // Importa específicamente el tema personalizado de la aplicación.
import androidx.compose.material.icons.filled.Warning // Icono utilizado para representar errores del sensor.
import androidx.compose.material.icons.filled.Schedule // Icono utilizado para representar el tiempo de espera agotado.
import androidx.compose.material.icons.filled.PauseCircle // Icono utilizado para representar el sensor detenido.

// ==========================================
// COLORES DE ILUMINACIÓN
// ==========================================

/**
 * Devuelve el color correspondiente al nivel
 * de iluminación y al tema actual.
 *
 * Utiliza diferentes colores según el dispositivo
 * esté utilizando el tema claro o el tema oscuro.
 *
 * De esta manera, los indicadores mantienen
 * una apariencia coherente con el tema de la aplicación.
 */
@Composable // Permite consultar el tema actual desde la composición.

fun obtenerColorIluminacion( // Función encargada de obtener el color de un nivel de iluminación.

    nivel: NivelIluminacion // Parámetro que contiene el nivel de iluminación que queremos representar.

): Color { // Devuelve el color correspondiente.

    val temaOscuro = isSystemInDarkTheme() // Variable local que indica si el dispositivo utiliza el tema oscuro.

    return when (nivel) { // Selecciona el color según el nivel de iluminación recibido.

        NivelIluminacion.BAJA -> { // Colores utilizados para representar una iluminación baja.

            if (temaOscuro) // Comprueba si está activo el tema oscuro.

                TextoSecundarioOscuro // Utiliza el color secundario de texto del tema oscuro.

            else

                TextoSecundario // Utiliza el color secundario de texto del tema claro.
        }

        NivelIluminacion.NORMAL -> { // Colores utilizados para representar una iluminación normal.

            if (temaOscuro)

                VerdeResueltaOscuro // Utiliza el color verde adaptado al tema oscuro.

            else

                VerdeResuelta // Utiliza el color verde del tema claro.
        }

        NivelIluminacion.ALTA -> { // Colores utilizados para representar una iluminación alta.

            if (temaOscuro)

                AmarilloPendienteOscuro // Utiliza el color amarillo adaptado al tema oscuro.

            else

                AmarilloPendiente // Utiliza el color amarillo del tema claro.
        }
    }
}

// ==========================================
// ICONOS DE ILUMINACIÓN
// ==========================================

/**
 * Devuelve el icono correspondiente
 * al nivel de iluminación ambiental.
 *
 * Permite distinguir visualmente los tres
 * niveles de iluminación disponibles.
 */
fun obtenerIconoIluminacion( // Función encargada de seleccionar el icono de iluminación.

    nivel: NivelIluminacion // Parámetro que contiene el nivel de iluminación.

): ImageVector { // Devuelve una imagen vectorial correspondiente al nivel.

    return when (nivel) { // Selecciona el icono según el nivel recibido.

        NivelIluminacion.BAJA -> // Representación de una iluminación baja.

            Icons.Default.Brightness2 // Icono con forma de luna.

        NivelIluminacion.NORMAL -> // Representación de una iluminación normal.

            Icons.Default.Brightness5 // Icono de brillo utilizado para el nivel normal.

        NivelIluminacion.ALTA -> // Representación de una iluminación alta.

            Icons.Default.Brightness7 // Icono de brillo intenso.
    }
}

// ==========================================
// INDICADOR SEMICIRCULAR DE ILUMINACIÓN
// ==========================================

/**
 * Representa gráficamente la intensidad
 * de iluminación ambiental.
 *
 * Utiliza un Canvas para dibujar un arco de fondo
 * y un arco de progreso proporcional a la lectura.
 *
 * El indicador se completa al alcanzar los 1000 lux,
 * aunque el texto continúa mostrando el valor real
 * proporcionado por el sensor.
 */
@Composable // Indica que esta función representa un componente visual de Compose.

fun IndicadorIluminacion( // Función encargada de dibujar el indicador semicircular.

    lux: Float, // Parámetro que contiene la intensidad luminosa actual.

    color: Color, // Parámetro que contiene el color del arco de progreso.

    modifier: Modifier = Modifier // Parámetro opcional que permite aplicar modificadores externos al componente.

) {

    // ==========================================
    // CÁLCULO DEL PROGRESO
    // ==========================================

    // Calculamos el progreso entre 0 y 1.
    val progreso = (lux / 1000f) // Variable local que representa la proporción de iluminación respecto a los 1000 lux.

        .coerceIn(0f, 1f) // Limita el progreso al intervalo comprendido entre 0 y 1.

    // Color del fondo del indicador.
    val colorFondo = // Variable local que almacena el color del arco de fondo.

        MaterialTheme.colorScheme.surfaceVariant // Obtiene un color de superficie secundario adaptado al tema actual.

    // ==========================================
    // CONTENEDOR DEL INDICADOR
    // ==========================================

    Box( // Contenedor que permite superponer el dibujo del indicador y el texto de la medición.

        modifier = modifier.size( // Conserva los modificadores externos y establece el tamaño solicitado del componente.

            width = 220.dp, // Anchura solicitada de 220 dp.

            height = 135.dp // Altura solicitada de 135 dp.
        ),

        contentAlignment = Alignment.BottomCenter // Alinea los elementos en la parte inferior central del contenedor.

    ) {

        // ==========================================
        // DIBUJO DEL INDICADOR
        // ==========================================

        Canvas( // Componente que permite dibujar figuras personalizadas mediante operaciones gráficas.

            modifier = Modifier.fillMaxSize() // Hace que el Canvas ocupe todo el espacio disponible dentro del Box.

        ) {

            // Grosor de los arcos.
            val grosor = 12.dp.toPx() // Variable local que convierte el grosor de 12 dp a píxeles para utilizarlo en el Canvas.

            // Diámetro del indicador.
            val diametro = minOf( // Variable local que calcula el diámetro utilizando la menor de las dos dimensiones disponibles.

                size.width - grosor, // Anchura disponible descontando el grosor del trazo.

                (size.height - grosor) * 2f // Diámetro máximo que permite dibujar el semicírculo dentro de la altura disponible.
            )

            // Posición inicial del arco.
            val posicion = Offset( // Variable local que contiene la posición superior izquierda del rectángulo que delimita el arco.

                x = (size.width - diametro) / 2f, // Centra horizontalmente el arco dentro del Canvas.

                y = grosor / 2f // Desplaza el arco verticalmente para evitar recortar la parte superior del trazo.
            )

            // Tamaño del círculo.
            val dimensiones = Size( // Variable local que contiene las dimensiones del círculo utilizado para dibujar los arcos.

                width = diametro, // Establece la anchura del círculo.

                height = diametro // Establece la altura del círculo.
            )

            // ==========================================
            // ARCO DE FONDO
            // ==========================================

            // Dibujamos el arco de fondo.
            drawArc( // Dibuja el semicírculo que representa el recorrido completo del indicador.

                color = colorFondo, // Color utilizado para dibujar el fondo.

                startAngle = 180f, // Establece el punto inicial del arco en el extremo izquierdo del círculo.

                sweepAngle = 180f, // Dibuja un recorrido de 180 grados correspondiente a la mitad superior del círculo.

                useCenter = false, // Evita cerrar el arco utilizando el centro del círculo.

                topLeft = posicion, // Establece la posición superior izquierda del arco.

                size = dimensiones, // Establece las dimensiones del círculo utilizado para dibujarlo.

                style = Stroke( // Indica que únicamente queremos dibujar el trazo del arco.

                    width = grosor, // Establece el grosor del trazo en píxeles.

                    cap = StrokeCap.Round // Redondea los extremos del arco.
                )
            )

            // ==========================================
            // ARCO DE PROGRESO
            // ==========================================

            // Dibujamos el arco de progreso.
            if (progreso > 0f) { // Comprueba si existe una cantidad de iluminación que representar.

                drawArc( // Dibuja el arco que representa la intensidad luminosa actual.

                    color = color, // Utiliza el color correspondiente al nivel de iluminación.

                    startAngle = 180f, // Comienza en el mismo punto que el arco de fondo.

                    sweepAngle = 180f * progreso, // Calcula el ángulo del arco proporcionalmente al progreso actual.

                    useCenter = false, // Evita cerrar el arco utilizando el centro del círculo.

                    topLeft = posicion, // Utiliza la misma posición que el arco de fondo.

                    size = dimensiones, // Utiliza las mismas dimensiones que el arco de fondo.

                    style = Stroke( // Dibuja únicamente el trazo del arco de progreso.

                        width = grosor, // Utiliza el mismo grosor que el arco de fondo.

                        cap = StrokeCap.Round // Redondea los extremos del arco de progreso.
                    )
                )
            }
        }

        // ==========================================
        // TEXTO DE LA MEDICIÓN
        // ==========================================

        // Mostramos la medición en el interior.
        Text( // Componente que muestra la intensidad luminosa actual.

            text = stringResource( // Obtiene el recurso de texto traducido y formatea la lectura.

                R.string.formato_lux, // Identificador del recurso utilizado para mostrar la medición en lux.

                lux // Argumento dinámico que contiene el valor real de la lectura.
            ),

            modifier = Modifier.padding( // Añade un espacio interior al componente de texto.

                bottom = 32.dp // Separa el texto de la parte inferior del Box para situarlo dentro del indicador.
            ),

            style = MaterialTheme.typography.headlineMedium, // Aplica el estilo tipográfico de encabezado mediano.

            fontWeight = FontWeight.Bold, // Muestra la medición en negrita.

            color = MaterialTheme.colorScheme.onSurface // Utiliza el color de contenido correspondiente a la superficie actual.
        )
    }
}

// ==========================================
// VISTA PRINCIPAL DE ILUMINACIÓN
// ==========================================

/**
 * Muestra el estado actual del sensor
 * de iluminación ambiental.
 *
 * Representa diferentes componentes según
 * la disponibilidad del sensor, su funcionamiento,
 * los posibles errores y las lecturas recibidas.
 *
 * Cuando existe una lectura válida, muestra
 * el indicador semicircular, la clasificación
 * de la iluminación y el estado de la escucha.
 */
@Composable // Indica que esta función representa un componente visual.

fun VistaIluminacion( // Función encargada de representar el estado completo del sensor.

    estado: EstadoIluminacion, // Parámetro que contiene la información actual del sensor.

    modifier: Modifier = Modifier // Parámetro opcional que permite aplicar modificadores externos.

) {

    // ==========================================
    // DATOS DE LA LECTURA
    // ==========================================

    val lux = estado.lux // Variable local que contiene la intensidad luminosa actual o null si no existe una lectura.

    val nivel = estado.nivel // Variable local que contiene la clasificación de la lectura actual.

    // ==========================================
    // CONTENEDOR PRINCIPAL
    // ==========================================

    Column( // Organiza verticalmente los componentes relacionados con el sensor.

        modifier = modifier.fillMaxWidth(), // Hace que la columna ocupe toda la anchura disponible conservando los modificadores externos.

        horizontalAlignment = Alignment.CenterHorizontally, // Centra horizontalmente los componentes de la columna.

        verticalArrangement = Arrangement.spacedBy(12.dp) // Establece una separación vertical de 12 dp entre los componentes.

    ) {

        when { // Determina qué contenido mostrar según el estado actual del sensor.

            // ==========================================
            // SENSOR NO DISPONIBLE
            // ==========================================

            !estado.disponible -> { // Comprueba si el dispositivo no dispone de un sensor de iluminación.

                AvisoIluminacion( // Muestra un aviso informando de que el sensor no está disponible.

                    titulo = stringResource( // Obtiene el título traducido del aviso.

                        R.string.sensor_iluminacion_no_disponible
                    ),

                    descripcion = stringResource( // Obtiene la descripción traducida del aviso.

                        R.string.descripcion_sensor_iluminacion_no_disponible
                    ),

                    icono = Icons.Default.LightMode, // Utiliza un icono relacionado con la iluminación.

                    color = MaterialTheme // Accede al tema actual de Material Design.

                        .colorScheme.onSurfaceVariant // Utiliza un color secundario para representar el aviso.
                )
            }

            // ==========================================
            // ERROR AL INICIAR EL SENSOR
            // ==========================================

            estado.errorInicio -> { // Comprueba si se ha producido un error al intentar iniciar la escucha.

                AvisoIluminacion( // Muestra un aviso informando del error de inicio.

                    titulo = stringResource( // Obtiene el título traducido del error.

                        R.string.error_iniciar_sensor_iluminacion
                    ),

                    descripcion = stringResource( // Obtiene la descripción traducida del error.

                        R.string.descripcion_error_sensor_iluminacion
                    ),

                    icono = Icons.Default.Warning, // Utiliza un icono de advertencia.

                    color = MaterialTheme.colorScheme.error // Utiliza el color de error definido en el tema actual.
                )
            }

            // ==========================================
            // TIEMPO DE ESPERA AGOTADO
            // ==========================================

            estado.tiempoAgotado -> { // Comprueba si se ha superado el tiempo de espera de la primera lectura.

                AvisoIluminacion( // Muestra un aviso indicando que todavía no se han recibido lecturas.

                    titulo = stringResource( // Obtiene el título traducido del aviso.

                        R.string.sin_lecturas_iluminacion
                    ),

                    descripcion = stringResource( // Obtiene la descripción traducida del aviso.

                        R.string.descripcion_sin_lecturas_iluminacion
                    ),

                    icono = Icons.Default.Schedule, // Utiliza un icono de reloj para representar el tiempo de espera.

                    color = obtenerColorIluminacion( // Obtiene el color amarillo adaptado al tema actual.

                        NivelIluminacion.ALTA // Reutiliza el color correspondiente a una iluminación alta.
                    )
                )
            }

            // ==========================================
            // SENSOR DETENIDO
            // ==========================================

            !estado.activo -> { // Comprueba si la escucha del sensor está detenida.

                AvisoIluminacion( // Muestra un aviso indicando que el sensor no está siendo escuchado.

                    titulo = stringResource( // Obtiene el título traducido del aviso.

                        R.string.sensor_iluminacion_detenido
                    ),

                    descripcion = "", // No proporciona una descripción adicional.

                    icono = Icons.Default.PauseCircle, // Utiliza un icono de pausa.

                    color = MaterialTheme

                        .colorScheme.onSurfaceVariant // Utiliza un color secundario adaptado al tema actual.
                )
            }

            // ==========================================
            // ESPERA DE LA PRIMERA LECTURA
            // ==========================================

            // Esperamos una lectura válida.
            lux == null || nivel == null -> { // Comprueba si todavía no existe una lectura válida o no puede clasificarse.

                Column( // Organiza verticalmente el indicador de carga y el mensaje de espera.

                    modifier = Modifier // Permite establecer las dimensiones y los espacios interiores de la columna.

                        .fillMaxWidth() // Hace que la columna ocupe toda la anchura disponible.

                        .padding(24.dp), // Añade un espacio interior de 24 dp en todos los lados.

                    horizontalAlignment =

                        Alignment.CenterHorizontally, // Centra horizontalmente los componentes.

                    verticalArrangement =

                        Arrangement.spacedBy(12.dp) // Establece una separación vertical de 12 dp.

                ) {

                    CircularProgressIndicator( // Muestra un indicador circular de carga indeterminada.

                        modifier = Modifier.size(32.dp), // Establece un tamaño de 32 dp para el indicador.

                        strokeWidth = 3.dp // Establece un grosor de 3 dp para el trazo del indicador.
                    )

                    Text( // Muestra un mensaje informando de que estamos esperando una lectura.

                        text = stringResource( // Obtiene el mensaje traducido.

                            R.string.esperando_lectura_iluminacion
                        ),

                        style = MaterialTheme.typography.bodyMedium, // Aplica el estilo tipográfico de texto mediano.

                        textAlign = TextAlign.Center // Centra el contenido del texto.
                    )
                }
            }

            // ==========================================
            // LECTURA VÁLIDA
            // ==========================================

            // Disponemos de una lectura válida.
            else -> { // Se ejecuta cuando el sensor está activo y existe una lectura válida.

                val color = obtenerColorIluminacion(nivel) // Variable local que contiene el color correspondiente al nivel de iluminación.

                // Indicador semicircular.
                IndicadorIluminacion( // Muestra gráficamente la intensidad luminosa actual.

                    lux = lux, // Proporciona la lectura real del sensor.

                    color = color // Proporciona el color correspondiente al nivel.
                )

                // ==========================================
                // ETIQUETA DEL NIVEL DE ILUMINACIÓN
                // ==========================================

                // Clasificación de la iluminación.
                Surface( // Contenedor de Material Design utilizado para representar la etiqueta del nivel.

                    shape = RoundedCornerShape(50), // Redondea las esquinas utilizando un porcentaje del 50 %, creando una forma de cápsula.

                    color = color.copy(alpha = 0.12f) // Utiliza el color del nivel con una opacidad del 12 % como fondo.

                ) {

                    Row( // Organiza horizontalmente el icono y el nombre del nivel.

                        modifier = Modifier.padding( // Añade espacios interiores a la fila.

                            horizontal = 16.dp, // Establece un espacio interior horizontal de 16 dp.

                            vertical = 8.dp // Establece un espacio interior vertical de 8 dp.
                        ),

                        verticalAlignment =

                            Alignment.CenterVertically, // Centra verticalmente los elementos de la fila.

                        horizontalArrangement =

                            Arrangement.spacedBy(8.dp) // Establece una separación horizontal de 8 dp entre los elementos.

                    ) {

                        Icon( // Muestra el icono correspondiente al nivel de iluminación.

                            imageVector =

                                obtenerIconoIluminacion(nivel), // Obtiene el icono vectorial asociado al nivel actual.

                            contentDescription = null, // Considera el icono decorativo porque el texto contiguo ya comunica el nivel.

                            tint = color // Aplica el color correspondiente al nivel de iluminación.
                        )

                        Text( // Muestra el nombre del nivel de iluminación.

                            text = stringResource( // Obtiene el nombre traducido del nivel.

                                nivel.nombreRes // Identificador del recurso de texto almacenado en la enumeración.
                            ),

                            color = color, // Aplica el color correspondiente al nivel.

                            fontWeight = FontWeight.Medium // Utiliza un grosor de texto intermedio.
                        )
                    }
                }

                // ==========================================
                // INDICADOR DE SENSOR ACTIVO
                // ==========================================

                // Indicamos que el sensor está activo.
                if (estado.activo) { // Comprueba si actualmente estamos escuchando el sensor.

                    Row( // Organiza horizontalmente el indicador de actividad y su texto descriptivo.

                        verticalAlignment =

                            Alignment.CenterVertically, // Centra verticalmente los componentes.

                        horizontalArrangement =

                            Arrangement.spacedBy(6.dp) // Establece una separación horizontal de 6 dp.

                    ) {

                        Box( // Contenedor utilizado para representar un pequeño indicador circular de actividad.

                            modifier = Modifier // Permite modificar el tamaño y la apariencia del indicador.

                                .size(8.dp) // Establece un tamaño de 8 dp.

                                .background( // Establece el color y la forma del fondo.

                                    color =

                                        obtenerColorIluminacion( // Obtiene el color verde adaptado al tema actual.

                                            NivelIluminacion.NORMAL // Reutiliza el color correspondiente a una iluminación normal.
                                        ),

                                    shape = RoundedCornerShape(50) // Redondea completamente las esquinas para formar un círculo.
                                )
                        )

                        Text( // Muestra un mensaje indicando que las lecturas se reciben en tiempo real.

                            text = stringResource( // Obtiene el texto traducido que indica que el sensor está activo.

                                R.string.sensor_iluminacion_activo

                            ) + " · " + stringResource( // Concatena un separador y el texto traducido de lectura en tiempo real.

                                R.string.lectura_tiempo_real
                            ),

                            style = MaterialTheme.typography.labelSmall, // Aplica el estilo tipográfico de etiqueta pequeña.

                            color = MaterialTheme

                                .colorScheme.onSurfaceVariant // Utiliza un color secundario para el texto informativo.
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// PREVIEW DE LA VISTA DE ILUMINACIÓN
// ==========================================

/**
 * Permite visualizar el componente de iluminación
 * desde la herramienta Preview de Android Studio.
 *
 * Utiliza un estado de ejemplo con el sensor
 * disponible, activo y una lectura de 350 lux.
 *
 * No necesita acceder a un sensor real.
 */
@Preview(showBackground = true) // Habilita la vista previa y solicita mostrar un fondo.

@Composable // Indica que la función representa contenido visual de Compose.

fun VistaIluminacionPreview() { // Función utilizada exclusivamente para previsualizar el componente.

    GeoIncidenciasTheme { // Aplica el tema personalizado de GeoIncidencias a la vista previa.

        Surface { // Proporciona una superficie de Material Design para representar el contenido.

            VistaIluminacion( // Muestra la vista de iluminación utilizando datos de ejemplo.

                estado = EstadoIluminacion( // Crea un estado simulado del sensor.

                    disponible = true, // Simula que el dispositivo dispone de un sensor de iluminación.

                    activo = true, // Simula que la escucha del sensor está activa.

                    lux = 350f // Simula una lectura de 350 lux, correspondiente a una iluminación normal.
                ),

                modifier = Modifier.padding(16.dp) // Añade un espacio interior de 16 dp alrededor del componente.
            )
        }
    }
}

// ==========================================
// AVISOS DEL SENSOR DE ILUMINACIÓN
// ==========================================

/**
 * Muestra un aviso relacionado con el sensor
 * de iluminación ambiental.
 *
 * Permite reutilizar un mismo diseño para representar
 * diferentes situaciones, como la ausencia del sensor,
 * errores de inicio o tiempos de espera agotados.
 *
 * Recibe el título, la descripción, el icono y el color
 * que debe utilizar para representar el aviso.
 */
@Composable // Indica que esta función representa un componente visual de Compose.

fun AvisoIluminacion( // Función encargada de mostrar un aviso relacionado con el sensor.

    titulo: String, // Parámetro que contiene el título del aviso.

    descripcion: String, // Parámetro que contiene la descripción adicional del aviso.

    icono: ImageVector, // Parámetro que contiene el icono vectorial que queremos mostrar.

    color: Color // Parámetro que contiene el color utilizado para representar el aviso.

) {

    Column( // Organiza verticalmente el icono, el título y la descripción del aviso.

        modifier = Modifier // Permite modificar las dimensiones y la apariencia de la columna.

            .fillMaxWidth() // Hace que el aviso ocupe toda la anchura disponible.

            .background( // Establece el fondo y la forma del aviso.

                color = color.copy(alpha = 0.08f), // Utiliza el color del aviso con una opacidad del 8 %.

                shape = RoundedCornerShape(16.dp) // Redondea las esquinas del fondo con un radio de 16 dp.
            )

            .padding(24.dp), // Añade un espacio interior de 24 dp en todos los lados.

        horizontalAlignment =

            Alignment.CenterHorizontally, // Centra horizontalmente todos los componentes del aviso.

        verticalArrangement =

            Arrangement.spacedBy(8.dp) // Establece una separación vertical de 8 dp entre los componentes.

    ) {

        // ==========================================
        // ICONO DEL AVISO
        // ==========================================

        Icon( // Muestra el icono asociado al aviso.

            imageVector = icono, // Utiliza el icono recibido como parámetro.

            contentDescription = null, // Considera el icono decorativo porque el título ya comunica la información del aviso.

            modifier = Modifier.size(40.dp), // Establece un tamaño de 40 dp para el icono.

            tint = color // Aplica el color recibido como parámetro.
        )

        // ==========================================
        // TÍTULO DEL AVISO
        // ==========================================

        Text( // Muestra el título del aviso.

            text = titulo, // Utiliza el título recibido como parámetro.

            style = MaterialTheme.typography.titleMedium, // Aplica el estilo tipográfico de título mediano.

            fontWeight = FontWeight.Medium, // Establece un grosor de texto intermedio.

            color = color, // Utiliza el color correspondiente al aviso.

            textAlign = TextAlign.Center // Centra el contenido del texto.
        )

        // ==========================================
        // DESCRIPCIÓN DEL AVISO
        // ==========================================

        if (descripcion.isNotBlank()) { // Comprueba si la descripción contiene algún carácter que no sea un espacio en blanco.

            Text( // Muestra la descripción adicional del aviso.

                text = descripcion, // Utiliza la descripción recibida como parámetro.

                style = MaterialTheme.typography.bodySmall, // Aplica el estilo tipográfico de texto pequeño.

                color = MaterialTheme

                    .colorScheme.onSurfaceVariant, // Utiliza un color secundario adaptado al tema actual.

                textAlign = TextAlign.Center // Centra el contenido de la descripción.
            )
        }
    }
}