package com.example.geoincidencias.mapa // Paquete encargado de gestionar el mapa interactivo.

import androidx.compose.foundation.layout.* // Importa los componentes de distribución y modificadores de tamaño y espaciado.
import androidx.compose.foundation.shape.RoundedCornerShape // Permite crear formas con esquinas redondeadas.
import androidx.compose.material.icons.Icons // Proporciona acceso a las colecciones de iconos de Material Design.
import androidx.compose.material.icons.filled.Close // Importa el icono utilizado para cerrar la tarjeta.
import androidx.compose.material.icons.filled.Edit // Importa el icono utilizado para editar la incidencia.
import androidx.compose.material.icons.filled.LocationOn // Importa el icono de ubicación geográfica.
import androidx.compose.material3.* // Importa los componentes visuales y las herramientas de Material Design 3.
import androidx.compose.runtime.Composable // Permite declarar funciones que generan interfaces mediante Compose.
import androidx.compose.ui.Alignment // Permite establecer la alineación de los componentes.
import androidx.compose.ui.Modifier // Permite modificar el tamaño, comportamiento y apariencia de los componentes.
import androidx.compose.ui.graphics.Color // Permite representar y utilizar colores dentro de Compose.
import androidx.compose.ui.res.stringResource // Permite obtener textos traducidos desde los recursos de Android.
import androidx.compose.ui.text.font.FontWeight // Permite configurar el grosor de la fuente.
import androidx.compose.ui.text.style.TextOverflow // Permite controlar qué ocurre cuando un texto supera el espacio disponible.
import androidx.compose.ui.unit.dp // Permite utilizar unidades de tamaño independientes de la densidad de pantalla.
import com.example.geoincidencias.R // Proporciona acceso a los recursos de la aplicación.
import com.example.geoincidencias.modelo.Categoria // Importa la enumeración de categorías de las incidencias.
import com.example.geoincidencias.modelo.Estado // Importa la enumeración de estados de las incidencias.
import com.example.geoincidencias.modelo.Incidencia // Importa la entidad que representa una incidencia.
import com.example.geoincidencias.modelo.Prioridad // Importa la enumeración de prioridades de las incidencias.

// ==========================================
// TARJETA INFORMATIVA DEL MAPA
// ==========================================

/**
 * Muestra la información de la incidencia
 * seleccionada en el mapa.
 *
 * Presenta el título, la categoría, la descripción,
 * la prioridad y el estado de la incidencia.
 *
 * Utiliza el mismo color que su marcador para
 * mantener una relación visual entre ambos componentes.
 *
 * Permite cerrar la tarjeta o acceder directamente
 * al formulario de edición de la incidencia.
 */
@Composable // Indica que esta función genera un componente visual de Compose.
fun TarjetaIncidenciaMapa(

    incidencia: Incidencia, // Parámetro que contiene los datos de la incidencia seleccionada.

    onEditar: () -> Unit, // Callback que se ejecuta cuando el usuario pulsa el botón de edición.

    onCerrar: () -> Unit // Callback que se ejecuta cuando el usuario pulsa el botón de cerrar.

) {

    // ==========================================
    // OBTENCIÓN DEL COLOR DEL MARCADOR
    // ==========================================

    // Obtenemos el color del marcador.
    val colorMarcador = Color( // Variable local que almacena el color del marcador en un formato compatible con Compose.

        obtenerColorMarcador(incidencia) // Obtiene el color ARGB correspondiente a la prioridad y estado de la incidencia.
    )

    // ==========================================
    // TRADUCCIÓN DE LOS DATOS
    // ==========================================

    // Obtenemos los nombres traducidos.
    val categoria = Categoria.entries // Variable local que almacenará el nombre traducido de la categoría.

        .find { it.name == incidencia.categoria } // Busca la categoría cuyo nombre interno coincide con el valor almacenado.

        ?.let { stringResource(it.nombreRes) } // Si encuentra la categoría, obtiene su texto traducido desde los recursos.

        ?: incidencia.categoria // Si no encuentra ninguna coincidencia, utiliza el valor original almacenado.

    val prioridad = Prioridad.entries // Variable local que almacenará el nombre traducido de la prioridad.

        .find { it.name == incidencia.prioridad } // Busca la prioridad correspondiente al valor almacenado.

        ?.let { stringResource(it.nombreRes) } // Obtiene el texto traducido de la prioridad encontrada.

        ?: incidencia.prioridad // Utiliza el valor original si no encuentra ninguna coincidencia.

    val estado = Estado.entries // Variable local que almacenará el nombre traducido del estado.

        .find { it.name == incidencia.estado } // Busca el estado correspondiente al valor almacenado.

        ?.let { stringResource(it.nombreRes) } // Obtiene el texto traducido del estado encontrado.

        ?: incidencia.estado // Utiliza el valor original si no encuentra ninguna coincidencia.

    // ==========================================
    // CONTENEDOR PRINCIPAL DE LA TARJETA
    // ==========================================

    Card( // Componente de Material Design 3 que agrupa la información de la incidencia.

        modifier = Modifier // Permite modificar las dimensiones de la tarjeta.
            .fillMaxWidth(), // Hace que la tarjeta ocupe todo el ancho disponible.

        shape = RoundedCornerShape(16.dp), // Redondea las esquinas de la tarjeta con un radio de 16 dp.

        colors = CardDefaults.cardColors( // Configura los colores utilizados por la tarjeta.

            containerColor = MaterialTheme.colorScheme.surface // Utiliza el color de superficie del tema actual, adaptándose al modo claro u oscuro.
        ),

        elevation = CardDefaults.cardElevation( // Configura la elevación visual de la tarjeta.

            defaultElevation = 4.dp // Establece una elevación de 4 dp para diferenciar la tarjeta de su fondo.
        )
    ) {

        Column( // Contenedor que distribuye sus componentes verticalmente.

            modifier = Modifier // Permite modificar el espacio interior del contenedor.
                .padding(12.dp), // Añade un margen interior de 12 dp en todos los lados.

            verticalArrangement = Arrangement.spacedBy(8.dp) // Establece una separación vertical de 8 dp entre los componentes.
        ) {

            // ==========================================
            // ENCABEZADO DE LA INCIDENCIA
            // ==========================================

            // Encabezado de la incidencia.
            Row( // Contenedor que distribuye horizontalmente el icono, los textos y el botón de cerrar.

                modifier = Modifier // Permite modificar las dimensiones de la fila.
                    .fillMaxWidth(), // Hace que la fila ocupe todo el ancho disponible.

                verticalAlignment = Alignment.CenterVertically, // Centra verticalmente los componentes de la fila.

                horizontalArrangement = Arrangement.spacedBy(8.dp) // Establece una separación horizontal de 8 dp entre los componentes.
            ) {

                // Icono representativo de la ubicación.
                Icon( // Componente encargado de mostrar un icono.

                    imageVector = Icons.Default.LocationOn, // Utiliza el icono de ubicación geográfica.

                    contentDescription = null, // No proporciona una descripción de accesibilidad porque el icono es decorativo.

                    tint = colorMarcador, // Aplica el mismo color que utiliza el marcador de la incidencia.

                    modifier = Modifier // Permite modificar las dimensiones del icono.
                        .size(32.dp) // Establece un ancho y alto de 32 dp.
                )

                // ==========================================
                // TÍTULO Y CATEGORÍA
                // ==========================================

                Column( // Distribuye verticalmente el título y la categoría de la incidencia.

                    modifier = Modifier // Permite controlar el espacio ocupado por la columna.
                        .weight(1f) // Hace que la columna ocupe el espacio horizontal restante de la fila.
                ) {

                    // Título de la incidencia.
                    Text( // Componente encargado de mostrar texto.

                        text = incidencia.titulo, // Texto que contiene el título almacenado de la incidencia.

                        style = MaterialTheme.typography.titleMedium, // Aplica el estilo tipográfico de título mediano del tema.

                        fontWeight = FontWeight.Bold, // Establece el texto en negrita.

                        maxLines = 1, // Limita el título a una única línea.

                        overflow = TextOverflow.Ellipsis // Muestra puntos suspensivos si el título supera el espacio disponible.
                    )

                    // Categoría de la incidencia.
                    Text(

                        text = categoria, // Muestra el nombre traducido de la categoría.

                        style = MaterialTheme.typography.bodySmall, // Aplica el estilo tipográfico de texto pequeño.

                        color = MaterialTheme.colorScheme.onSurfaceVariant // Utiliza un color de texto secundario adaptado al tema actual.
                    )
                }

                // ==========================================
                // BOTÓN DE CERRAR
                // ==========================================

                // Botón para cerrar la tarjeta.
                IconButton( // Botón interactivo que contiene un icono.

                    onClick = onCerrar // Ejecuta el callback recibido cuando el usuario pulsa el botón.
                ) {

                    Icon(

                        imageVector = Icons.Default.Close, // Utiliza el icono de cerrar representado mediante una X.

                        contentDescription = stringResource( // Obtiene la descripción traducida del icono para los servicios de accesibilidad.

                            R.string.cerrar_detalles // Identificador del recurso de texto correspondiente a cerrar los detalles.
                        )
                    )
                }
            }

            // ==========================================
            // DESCRIPCIÓN DE LA INCIDENCIA
            // ==========================================

            // Descripción de la incidencia.
            Text(

                text = incidencia.descripcion, // Muestra la descripción almacenada de la incidencia.

                style = MaterialTheme.typography.bodyMedium, // Aplica el estilo tipográfico de texto mediano.

                maxLines = 2, // Limita la descripción a un máximo de dos líneas.

                overflow = TextOverflow.Ellipsis // Muestra puntos suspensivos si la descripción supera el espacio disponible.
            )

            // ==========================================
            // PRIORIDAD Y ESTADO
            // ==========================================

            // Prioridad y estado.
            Text(

                text = "$prioridad · $estado", // Combina los textos traducidos de prioridad y estado mediante interpolación de cadenas.

                color = colorMarcador, // Aplica el color asociado al marcador de la incidencia.

                style = MaterialTheme.typography.labelLarge, // Aplica el estilo tipográfico de etiqueta grande.

                fontWeight = FontWeight.Medium // Establece un grosor de fuente intermedio.
            )

            HorizontalDivider() // Añade una línea horizontal que separa la información del botón de edición.

            // ==========================================
            // BOTÓN DE EDICIÓN
            // ==========================================

            // Acceso a la edición.
            Button( // Botón principal que permite acceder al formulario de edición.

                onClick = onEditar, // Ejecuta el callback recibido cuando el usuario pulsa el botón.

                modifier = Modifier // Permite modificar las dimensiones del botón.
                    .fillMaxWidth() // Hace que el botón ocupe todo el ancho disponible de la tarjeta.
            ) {

                Icon(

                    imageVector = Icons.Default.Edit, // Utiliza el icono de edición representado mediante un lápiz.

                    contentDescription = null // El icono es decorativo porque el texto del botón ya describe su función.
                )

                Spacer( // Componente vacío utilizado para establecer una separación entre otros componentes.

                    modifier = Modifier // Permite configurar las dimensiones del espacio.
                        .width(8.dp) // Establece una separación horizontal de 8 dp entre el icono y el texto.
                )

                Text(

                    stringResource(R.string.editar_incidencia) // Muestra el texto traducido del botón de edición.
                )
            }
        }
    }
}