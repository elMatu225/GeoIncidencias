package com.example.geoincidencias

import android.os.Bundle // Contenedor del estado de la Activity.
import androidx.activity.ComponentActivity // Clase base de la Activity compatible con Compose.
import androidx.activity.compose.setContent // Establece la interfaz declarativa de Compose.
import androidx.activity.enableEdgeToEdge // Permite dibujar la interfaz de borde a borde.
import androidx.compose.foundation.layout.Column // Importa Column para utilizarlo en la interfaz de Compose.
import androidx.compose.foundation.layout.fillMaxSize // Importa fillMaxSize para utilizarlo en la interfaz de Compose.
import androidx.compose.foundation.layout.padding // Importa padding para utilizarlo en la interfaz de Compose.
import androidx.compose.material3.MaterialTheme // Importa MaterialTheme para utilizarlo en la interfaz de Compose.
import androidx.compose.material3.Scaffold // Importa Scaffold para utilizarlo en la interfaz de Compose.
import androidx.compose.material3.Text // Importa Text para utilizarlo en la interfaz de Compose.
import androidx.compose.runtime.Composable // Marca funciones que participan en la composición.
import androidx.compose.ui.Modifier // Configura el tamaño, diseño e interacción de los componentes.
import androidx.compose.ui.unit.dp // Unidad de medida independiente de la densidad.
import com.example.geoincidencias.ui.theme.GeoIncidenciasTheme // Aplica el tema visual de la aplicación.
import com.example.geoincidencias.datos.AppDatabase // Proporciona acceso a la base de datos Room.
import com.example.geoincidencias.datos.IncidenciaRepository // Intermedia entre la interfaz y el DAO.
import androidx.compose.runtime.collectAsState // Convierte un Flow en estado observable.
import androidx.compose.runtime.getValue // Permite leer estados mediante delegación by.
import com.example.geoincidencias.modelo.Incidencia // Modelo de datos de una incidencia.
import androidx.compose.runtime.remember // Conserva valores durante las recomposiciones.
import androidx.compose.material3.Card // Importa Card para utilizarlo en la interfaz de Compose.
import androidx.compose.material3.CardDefaults // Importa CardDefaults para utilizarlo en la interfaz de Compose.
import androidx.compose.foundation.layout.fillMaxWidth // Importa fillMaxWidth para utilizarlo en la interfaz de Compose.
import androidx.compose.foundation.layout.Arrangement // Importa Arrangement para utilizarlo en la interfaz de Compose.
import androidx.compose.foundation.lazy.LazyColumn // Importa LazyColumn para utilizarlo en la interfaz de Compose.
import androidx.compose.foundation.lazy.items // Importa items para utilizarlo en la interfaz de Compose.
import androidx.compose.foundation.layout.Box // Importa Box para utilizarlo en la interfaz de Compose.
import androidx.compose.ui.Alignment // Importa Alignment para utilizarlo en la interfaz de Compose.
import androidx.compose.material3.FabPosition // Importa FabPosition para utilizarlo en la interfaz de Compose.
import androidx.compose.material3.Icon // Importa Icon para utilizarlo en la interfaz de Compose.
import androidx.compose.material.icons.Icons // Importa Icons para utilizarlo en la interfaz de Compose.
import androidx.compose.material.icons.filled.Add // Importa el icono Add de Material Icons.
import androidx.compose.foundation.layout.PaddingValues // Importa PaddingValues para utilizarlo en la interfaz de Compose.
import android.content.Intent // Permite iniciar otra Activity y enviar datos.
import com.example.geoincidencias.modelo.Categoria // Enumeración de categorías.
import com.example.geoincidencias.modelo.Prioridad // Enumeración de prioridades.
import com.example.geoincidencias.modelo.Estado // Enumeración de estados.
import androidx.compose.foundation.layout.Row // Importa Row para utilizarlo en la interfaz de Compose.
import androidx.compose.material3.IconButton // Importa IconButton para utilizarlo en la interfaz de Compose.
import androidx.compose.material.icons.filled.Edit // Importa el icono Edit de Material Icons.
import androidx.compose.material.icons.filled.Delete // Importa el icono Delete de Material Icons.
import androidx.compose.material3.AlertDialog // Importa AlertDialog para utilizarlo en la interfaz de Compose.
import androidx.compose.material3.TextButton // Importa TextButton para utilizarlo en la interfaz de Compose.
import androidx.compose.runtime.mutableStateOf // Crea un estado observable por Compose.
import androidx.compose.runtime.setValue // Permite escribir estados mediante delegación by.
import androidx.lifecycle.lifecycleScope // Ámbito de corrutinas ligado al ciclo de vida.
import kotlinx.coroutines.launch // Inicia una corrutina sin devolver un resultado.
import kotlinx.coroutines.CancellationException // Excepción de cancelación de corrutinas.
import android.widget.Toast // Muestra mensajes breves al usuario.
import androidx.compose.material3.ExperimentalMaterial3Api // Identifica APIs experimentales de Material 3.
import androidx.compose.material3.ExposedDropdownMenuBox // Importa ExposedDropdownMenuBox para utilizarlo en la interfaz de Compose.
import androidx.compose.material3.ExposedDropdownMenuDefaults // Importa ExposedDropdownMenuDefaults para utilizarlo en la interfaz de Compose.
import androidx.compose.material3.ExposedDropdownMenuAnchorType // Importa ExposedDropdownMenuAnchorType para utilizarlo en la interfaz de Compose.
import androidx.compose.material3.OutlinedTextField // Importa OutlinedTextField para utilizarlo en la interfaz de Compose.
import androidx.compose.material3.DropdownMenuItem // Importa DropdownMenuItem para utilizarlo en la interfaz de Compose.
import androidx.compose.material3.HorizontalDivider // Importa HorizontalDivider para utilizarlo en la interfaz de Compose.
import androidx.compose.runtime.saveable.rememberSaveable // Conserva estados compatibles con el guardado de instancia.
import androidx.compose.material.icons.filled.Refresh // Importa el icono Refresh de Material Icons.
import androidx.compose.material3.OutlinedButton // Importa OutlinedButton para utilizarlo en la interfaz de Compose.
import androidx.compose.foundation.layout.Spacer // Importa Spacer para utilizarlo en la interfaz de Compose.
import androidx.compose.foundation.layout.width // Importa width para utilizarlo en la interfaz de Compose.
import coil3.compose.AsyncImage // Carga imágenes de forma asíncrona mediante Coil.
import androidx.compose.ui.layout.ContentScale // Define cómo se ajusta una imagen a su espacio.
import androidx.compose.foundation.clickable // Importa clickable para utilizarlo en la interfaz de Compose.
import androidx.compose.foundation.layout.height // Importa height para utilizarlo en la interfaz de Compose.
import androidx.compose.foundation.layout.heightIn // Importa heightIn para utilizarlo en la interfaz de Compose.
import androidx.compose.ui.window.Dialog // Importa Dialog para utilizarlo en la interfaz de Compose.
import androidx.compose.ui.window.DialogProperties // Importa DialogProperties para utilizarlo en la interfaz de Compose.
import androidx.compose.material3.Surface // Importa Surface para utilizarlo en la interfaz de Compose.
import androidx.compose.foundation.shape.RoundedCornerShape // Importa RoundedCornerShape para utilizarlo en la interfaz de Compose.
import androidx.compose.ui.res.stringResource // Obtiene textos traducidos desde los recursos.
import com.example.geoincidencias.utilidades.GestorFotografias // Gestiona los archivos de fotografías.
import androidx.compose.animation.AnimatedVisibility // Importa AnimatedVisibility para utilizarlo en la interfaz de Compose.
import androidx.compose.foundation.background // Importa background para utilizarlo en la interfaz de Compose.
import androidx.compose.foundation.isSystemInDarkTheme // Importa isSystemInDarkTheme para utilizarlo en la interfaz de Compose.
import androidx.compose.foundation.layout.size // Importa size para utilizarlo en la interfaz de Compose.
import androidx.compose.material3.ExtendedFloatingActionButton // Importa ExtendedFloatingActionButton para utilizarlo en la interfaz de Compose.
import androidx.compose.material3.TopAppBar // Importa TopAppBar para utilizarlo en la interfaz de Compose.
import androidx.compose.material3.TopAppBarDefaults // Importa TopAppBarDefaults para utilizarlo en la interfaz de Compose.
import androidx.compose.material.icons.filled.LocationOn // Importa el icono LocationOn de Material Icons.
import androidx.compose.material.icons.filled.Assignment // Importa el icono Assignment de Material Icons.
import androidx.compose.material.icons.filled.Warning // Importa el icono Warning de Material Icons.
import androidx.compose.material.icons.filled.CheckCircle // Importa el icono CheckCircle de Material Icons.
import androidx.compose.material.icons.filled.FilterList // Importa el icono FilterList de Material Icons.
import androidx.compose.material.icons.filled.ExpandMore // Importa el icono ExpandMore de Material Icons.
import androidx.compose.material.icons.filled.ExpandLess // Importa el icono ExpandLess de Material Icons.
import androidx.compose.ui.graphics.Color // Importa Color para utilizarlo en la interfaz de Compose.
import androidx.compose.ui.graphics.vector.ImageVector // Importa ImageVector para utilizarlo en la interfaz de Compose.
import com.example.geoincidencias.ui.theme.RojoUrgente // Importa el color RojoUrgente de la paleta propia.
import com.example.geoincidencias.ui.theme.RojoUrgenteOscuro // Importa el color RojoUrgenteOscuro de la paleta propia.
import com.example.geoincidencias.ui.theme.VerdeResuelta // Importa el color VerdeResuelta de la paleta propia.
import com.example.geoincidencias.ui.theme.VerdeResueltaOscuro // Importa el color VerdeResueltaOscuro de la paleta propia.
import androidx.compose.foundation.layout.FlowRow // Distribuye elementos en filas y permite saltos de línea.
import androidx.compose.foundation.layout.ExperimentalLayoutApi // Identifica APIs experimentales de diseño.
import androidx.compose.foundation.layout.IntrinsicSize // Permite medir según el tamaño intrínseco del contenido.
import androidx.compose.foundation.layout.fillMaxHeight // Importa fillMaxHeight para utilizarlo en la interfaz de Compose.
import androidx.compose.foundation.shape.CircleShape // Importa CircleShape para utilizarlo en la interfaz de Compose.
import androidx.compose.ui.draw.clip // Importa clip para utilizarlo en la interfaz de Compose.
import androidx.compose.material.icons.filled.Computer // Importa el icono Computer de Material Icons.
import androidx.compose.material.icons.filled.CleaningServices // Importa el icono CleaningServices de Material Icons.
import androidx.compose.material.icons.filled.Build // Importa el icono Build de Material Icons.
import androidx.compose.material.icons.filled.Bolt // Importa el icono Bolt de Material Icons.
import androidx.compose.material.icons.filled.Chair // Importa el icono Chair de Material Icons.
import androidx.compose.material.icons.filled.Security // Importa el icono Security de Material Icons.
import androidx.compose.material.icons.filled.MoreHoriz // Importa el icono MoreHoriz de Material Icons.
import androidx.compose.material.icons.filled.Schedule // Importa el icono Schedule de Material Icons.
import androidx.compose.material.icons.filled.Flag // Importa el icono Flag de Material Icons.
import androidx.compose.material.icons.filled.DateRange // Importa el icono DateRange de Material Icons.
import androidx.compose.material.icons.filled.Sync // Importa el icono Sync de Material Icons.
import com.example.geoincidencias.ui.theme.AmarilloPendiente // Importa el color AmarilloPendiente de la paleta propia.
import com.example.geoincidencias.ui.theme.AmarilloPendienteOscuro // Importa el color AmarilloPendienteOscuro de la paleta propia.
import com.example.geoincidencias.ui.theme.AzulEnProceso // Importa el color AzulEnProceso de la paleta propia.
import com.example.geoincidencias.ui.theme.AzulEnProcesoOscuro // Importa el color AzulEnProcesoOscuro de la paleta propia.
import androidx.compose.ui.text.font.FontWeight // Importa FontWeight para utilizarlo en la interfaz de Compose.
import org.osmdroid.config.Configuration // Gestiona la configuración de osmdroid.
import java.io.File // Representa rutas de archivos y directorios.
import androidx.compose.material3.SingleChoiceSegmentedButtonRow // Importa SingleChoiceSegmentedButtonRow para utilizarlo en la interfaz de Compose.
import androidx.compose.material3.SegmentedButton // Importa SegmentedButton para utilizarlo en la interfaz de Compose.
import androidx.compose.material3.SegmentedButtonDefaults // Importa SegmentedButtonDefaults para utilizarlo en la interfaz de Compose.
import androidx.compose.material.icons.filled.List // Importa el icono List de Material Icons.
import androidx.compose.material.icons.filled.Map // Importa el icono Map de Material Icons.
import androidx.compose.ui.text.style.TextAlign // Importa TextAlign para utilizarlo en la interfaz de Compose.
import com.example.geoincidencias.mapa.MapaIncidencias // Componente que representa las incidencias en el mapa.
import com.example.geoincidencias.mapa.TarjetaIncidenciaMapa // Muestra los detalles del marcador seleccionado.
import com.example.geoincidencias.utilidades.ValidadorUbicacion // Comprueba la validez de las coordenadas.
import androidx.compose.material.icons.filled.WifiOff // Importa el icono WifiOff de Material Icons.
import androidx.compose.runtime.LaunchedEffect // Ejecuta una corrutina cuando cambia su clave.
import androidx.compose.ui.platform.LocalContext // Proporciona el contexto Android actual en Compose.
import com.example.geoincidencias.utilidades.GestorConexion // Comprueba la conexión a Internet.

class MainActivity : ComponentActivity() { // Activity principal que conecta la interfaz con los datos y la navegación.

    override fun onCreate(savedInstanceState: Bundle?) { // Inicializa la Activity al crearse; recibe el estado anterior si existe.
        super.onCreate(savedInstanceState) // Ejecuta la inicialización de la clase base.
        enableEdgeToEdge() // Habilita el diseño de borde a borde.

        // Obtenemos la base de datos.
        val baseDatos = AppDatabase.obtenerBaseDatos(this) // Instancia de Room compartida por la aplicación.

        // Creamos el repositorio de incidencias.
        val repositorio = IncidenciaRepository( // Repositorio local creado a partir del DAO.
            baseDatos.incidenciaDao()
        )

        // Configuración de osmdroid.
        Configuration.getInstance().apply {

            osmdroidBasePath = File(filesDir, "osmdroid") // Directorio privado destinado a los archivos de osmdroid.

            osmdroidTileCache = File(osmdroidBasePath, "tiles") // Directorio donde se almacenan las teselas del mapa.

            // Cargamos la configuración de osmdroid.
            load(
                applicationContext,
                getSharedPreferences("osmdroid", MODE_PRIVATE)
            )

            // Identificamos nuestra aplicación.
            userAgentValue = "GeoIncidencias/1.0 ($packageName)"
        }

        setContent {
            GeoIncidenciasTheme {

                PantallaPrincipal(
                    repositorio = repositorio,

                    onNuevaIncidencia = {

                        // Abrimos el formulario de creación.
                        val intent = Intent( // Intent explícito dirigido a IncidenciaActivity.
                            this,
                            IncidenciaActivity::class.java
                        )

                        startActivity(intent) // Inicia la Activity indicada por el Intent.
                    },

                    onEditarIncidencia = { id ->

                        // Abrimos el formulario de edición.
                        val intent = Intent( // Intent explícito dirigido a IncidenciaActivity.
                            this,
                            IncidenciaActivity::class.java
                        )

                        intent.putExtra(
                            IncidenciaActivity.EXTRA_ID_INCIDENCIA,
                            id
                        )

                        startActivity(intent) // Inicia la Activity indicada por el Intent.
                    },

                    onEliminarIncidencia = { incidencia ->

                        lifecycleScope.launch { // Ejecuta la operación en una corrutina ligada a la Activity.

                            try {

                                // Primero eliminamos la incidencia de Room.
                                repositorio.eliminar(incidencia)

                                // Después eliminamos su fotografía.
                                try {

                                    GestorFotografias.eliminarFotografia(
                                        this@MainActivity,
                                        incidencia.fotografia
                                    )

                                } catch (e: CancellationException) {

                                    throw e // Propaga la cancelación en lugar de tratarla como un error normal.

                                } catch (e: Exception) {

                                    // Un error al eliminar el archivo no significa
                                    // que haya fallado la eliminación en Room.
                                }

                                Toast.makeText(

                                    this@MainActivity,

                                    getString(R.string.incidencia_eliminada),

                                    Toast.LENGTH_SHORT

                                ).show()

                            } catch (e: CancellationException) {

                                throw e // Propaga la cancelación en lugar de tratarla como un error normal.

                            } catch (e: Exception) {

                                Toast.makeText(

                                    this@MainActivity,

                                    getString(R.string.error_eliminar),

                                    Toast.LENGTH_SHORT

                                ).show()
                            }
                        }
                    }
                )
            }
        }
    }
}

/**
 * Pantalla principal de la aplicación.
 */
@Composable // Permite que la función genere interfaz y participe en la recomposición.
fun PantallaPrincipal(
    repositorio: IncidenciaRepository, // Repositorio que proporciona las operaciones sobre incidencias.
    onNuevaIncidencia: () -> Unit, // Callback para abrir el formulario de creación.
    onEditarIncidencia: (Int) -> Unit, // Callback que recibe el identificador de la incidencia a editar.
    onEliminarIncidencia: (Incidencia) -> Unit // Callback que recibe la incidencia que se eliminará.
) {

    // Obtenemos el flujo de incidencias.
    val flujoIncidencias = remember(repositorio) { // Flow recordado mientras no cambie el repositorio.
        repositorio.obtenerTodas()
    }

    // Convertimos el flujo en un estado observable.
    val incidencias by flujoIncidencias.collectAsState( // Lista observable que se actualiza al emitir Room nuevos datos.
        initial = emptyList() // Valor inicial antes de recibir datos del flujo.
    )

    // Incidencia que el usuario desea eliminar.
    var incidenciaAEliminar by remember { // Estado local nullable; null significa que no hay confirmación pendiente.
        mutableStateOf<Incidencia?>(null)
    }

    // Filtros independientes del idioma.
    var filtroCategoria by rememberSaveable { // Estado guardable del filtro de categoría; null incluye todas.
        mutableStateOf<Categoria?>(null)
    }

    var filtroPrioridad by rememberSaveable { // Estado guardable del filtro de prioridad; null incluye todas.
        mutableStateOf<Prioridad?>(null)
    }

    var filtroEstado by rememberSaveable { // Estado guardable del filtro de estado; null incluye todos.
        mutableStateOf<Estado?>(null)
    }

    // Indica si estamos mostrando el mapa o el listado.
    var mostrarMapa by rememberSaveable { // Estado guardable que alterna entre listado y mapa; inicialmente false.
        mutableStateOf(false)
    }

    // Identificador de la incidencia seleccionada en el mapa.
    var idIncidenciaSeleccionada by rememberSaveable { // ID guardable del marcador seleccionado; null indica ninguno.
        mutableStateOf<Int?>(null)
    }

    // Identificador de la incidencia que queremos localizar.
    var idIncidenciaLocalizar by rememberSaveable { // ID guardable de la solicitud de centrado del mapa.
        mutableStateOf<Int?>(null)
    }

    // Buscamos la incidencia seleccionada únicamente
    // si conserva una ubicación válida.
    val incidenciaSeleccionada = incidencias.find { // Incidencia encontrada por ID y con coordenadas válidas, o null.

        it.id == idIncidenciaSeleccionada &&

                ValidadorUbicacion.coordenadasValidas(
                    it.latitud,
                    it.longitud
                )
    }

    // Opciones disponibles en los desplegables.
    val opcionesCategoria = // Opciones de categoría, incluyendo null para todas.
        listOf(null) + Categoria.entries

    val opcionesPrioridad = // Opciones de prioridad, incluyendo null para todas.
        listOf(null) + Prioridad.entries

    val opcionesEstado = // Opciones de estado, incluyendo null para todos.
        listOf(null) + Estado.entries

    // Comprobamos si hay algún filtro aplicado.
    val filtrosActivos = // Booleano calculado que indica si algún filtro no es null.
        filtroCategoria != null ||
                filtroPrioridad != null ||
                filtroEstado != null

    // Filtramos las incidencias almacenadas.
    val incidenciasFiltradas = incidencias.filter { incidencia -> // Lista calculada que cumple simultáneamente los tres filtros.

        val coincideCategoria = // Comprueba si la categoría coincide o no hay filtro.
            filtroCategoria == null ||
                    incidencia.categoria == filtroCategoria?.name

        val coincidePrioridad = // Comprueba si la prioridad coincide o no hay filtro.
            filtroPrioridad == null ||
                    incidencia.prioridad == filtroPrioridad?.name

        val coincideEstado = // Comprueba si el estado coincide o no hay filtro.
            filtroEstado == null ||
                    incidencia.estado == filtroEstado?.name

        coincideCategoria &&
                coincidePrioridad &&
                coincideEstado
    }

    val contexto = LocalContext.current // Contexto Android obtenido desde la composición.

    // Estado de la conexión a Internet.
    var hayConexion by remember { // Estado observable de la última comprobación de conexión.

        mutableStateOf(
            GestorConexion.hayConexionInternet(contexto)
        )
    }

    // Comprobamos la conexión al acceder al mapa.
    LaunchedEffect(mostrarMapa) {

        if (mostrarMapa) {

            hayConexion = GestorConexion
                .hayConexionInternet(contexto)
        }
    }

    Scaffold( // Estructura principal con barra superior, contenido y botón flotante.

        modifier = Modifier.fillMaxSize(), // Ocupa todo el espacio disponible.

        containerColor = MaterialTheme.colorScheme.background, // Color de fondo del contenedor.

        // Barra superior personalizada.
        topBar = {

            BarraSuperiorPrincipal()
        },

        // Botón flotante extendido.
        floatingActionButton = {

            ExtendedFloatingActionButton( // Botón flotante con icono y texto.

                onClick = onNuevaIncidencia, // Acción ejecutada al pulsar el componente.

                icon = {

                    Icon(
                        imageVector = Icons.Default.Add, // Icono vectorial que se dibujará.
                        contentDescription = null // Descripción accesible del icono o imagen; null indica que es decorativo.
                    )
                },

                text = {

                    Text(
                        stringResource(R.string.nueva_incidencia)
                    )
                },

                containerColor = MaterialTheme.colorScheme.primary, // Color de fondo del contenedor.

                contentColor = MaterialTheme.colorScheme.onPrimary, // Color de contenido proporcionado a los elementos hijos.

                shape = RoundedCornerShape(16.dp) // Forma visual del componente.
            )
        },

        floatingActionButtonPosition = FabPosition.End

    ) { innerPadding ->

        Column( // Organiza sus elementos verticalmente.
            modifier = Modifier // Configura la distribución y apariencia del componente.
                .fillMaxSize() // Ocupa todo el espacio disponible.
                .padding(innerPadding) // Añade separación alrededor del contenido.
        ) {

            // ==========================================
            // SELECTOR DE VISTA
            // ==========================================

            Box( // Contenedor que permite superponer o alinear elementos.
                modifier = Modifier.padding( // Añade separación alrededor del contenido.
                    horizontal = 16.dp,
                    vertical = 8.dp
                )
            ) {

                SelectorVistaIncidencias(
                    mostrarMapa = mostrarMapa,
                    onCambiarVista = {
                        mostrarMapa = it
                    }
                )
            }

            if (mostrarMapa) {

                // ==========================================
                // VISTA DE MAPA
                // ==========================================

                Column( // Organiza sus elementos verticalmente.
                    modifier = Modifier // Configura la distribución y apariencia del componente.
                        .weight(1f) // Distribuye proporcionalmente el espacio disponible en el contenedor.
                        .fillMaxWidth() // Ocupa todo el ancho disponible.
                        .padding(horizontal = 16.dp) // Añade separación alrededor del contenido.
                        .padding(bottom = 80.dp) // Añade separación alrededor del contenido.
                ) {
                    // Mostramos un aviso si no hay conexión.
                    if (!hayConexion) {

                        AvisoConexionMapa(

                            onComprobarConexion = {

                                hayConexion = GestorConexion
                                    .hayConexionInternet(contexto)
                            }
                        )

                        Spacer(
                            modifier = Modifier.height(8.dp) // Establece la altura del componente.
                        )
                    }


                    // Comprobamos si existen incidencias con ubicación.
                    val hayUbicaciones = incidencias.any { // Indica si al menos una incidencia tiene coordenadas válidas.

                        ValidadorUbicacion.coordenadasValidas(
                            it.latitud,
                            it.longitud
                        )
                    }

                    // Aviso si no existen incidencias geolocalizadas.
                    if (!hayUbicaciones) {

                        Text(
                            text = stringResource(
                                R.string.sin_incidencias_geolocalizadas
                            ),
                            modifier = Modifier // Configura la distribución y apariencia del componente.
                                .fillMaxWidth() // Ocupa todo el ancho disponible.
                                .padding(12.dp), // Añade separación alrededor del contenido.
                            style = MaterialTheme.typography.bodyMedium, // Estilo tipográfico del tema.
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center // Alineación del texto.
                        )
                    }

                    // Mapa con selección y localización de incidencias.
                    MapaIncidencias(

                        incidencias = incidencias,

                        modifier = Modifier // Configura la distribución y apariencia del componente.
                            .weight(1f) // Distribuye proporcionalmente el espacio disponible en el contenedor.
                            .fillMaxWidth() // Ocupa todo el ancho disponible.
                            .clip(RoundedCornerShape(16.dp)), // Recorta el contenido con la forma indicada.

                        idIncidenciaLocalizar = idIncidenciaLocalizar,

                        onIncidenciaLocalizada = {

                            // Restablecemos la solicitud de localización.
                            idIncidenciaLocalizar = null
                        },

                        onSeleccionarIncidencia = { incidencia ->

                            idIncidenciaSeleccionada = incidencia.id
                        }
                    )

                    // Leyenda de colores.
                    LeyendaMapa()

                    // Mostramos la información de la incidencia seleccionada.
                    incidenciaSeleccionada?.let { incidencia ->

                        TarjetaIncidenciaMapa(

                            incidencia = incidencia,

                            onEditar = {

                                onEditarIncidencia(incidencia.id)
                            },

                            onCerrar = {

                                idIncidenciaSeleccionada = null
                            }
                        )
                    }
                }

            } else {

                // ==========================================
                // VISTA DE LISTADO
                // ==========================================

                LazyColumn( // Lista vertical que compone los elementos según se necesitan.

                    modifier = Modifier // Configura la distribución y apariencia del componente.
                        .weight(1f) // Distribuye proporcionalmente el espacio disponible en el contenedor.
                        .fillMaxWidth(), // Ocupa todo el ancho disponible.

                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 16.dp,
                        bottom = 100.dp
                    ),

                    verticalArrangement = Arrangement.spacedBy(16.dp) // Distribución vertical de los elementos.

                ) {

                    // ==========================================
                    // RESUMEN DE INCIDENCIAS
                    // ==========================================

                    item(key = "resumen") {

                        ResumenIncidencias(
                            incidencias = incidencias
                        )
                    }

                    // ==========================================
                    // CONTENEDOR DESPLEGABLE DE FILTROS
                    // ==========================================

                    item(key = "filtros") {

                        ContenedorFiltros(

                            filtrosActivos = filtrosActivos

                        ) {

                            // Filtro de categoría.
                            DesplegableFiltro(

                                etiqueta = stringResource(R.string.categoria),

                                opciones = opcionesCategoria,

                                seleccion = filtroCategoria,

                                obtenerNombre = { opcion ->

                                    if (opcion == null) {

                                        stringResource(R.string.todas)

                                    } else {

                                        stringResource(opcion.nombreRes)
                                    }
                                },

                                onSeleccionar = {

                                    filtroCategoria = it
                                },

                                modifier = Modifier.fillMaxWidth() // Ocupa todo el ancho disponible.
                            )

                            // Filtros de prioridad y estado.
                            Row( // Organiza sus elementos horizontalmente.

                                modifier = Modifier.fillMaxWidth(), // Ocupa todo el ancho disponible.

                                horizontalArrangement = // Distribución horizontal de los elementos.
                                    Arrangement.spacedBy(12.dp)

                            ) {

                                // Filtro de prioridad.
                                DesplegableFiltro(

                                    etiqueta = stringResource(
                                        R.string.prioridad
                                    ),

                                    opciones = opcionesPrioridad,

                                    seleccion = filtroPrioridad,

                                    obtenerNombre = { opcion ->

                                        if (opcion == null) {

                                            stringResource(R.string.todas)

                                        } else {

                                            stringResource(opcion.nombreRes)
                                        }
                                    },

                                    onSeleccionar = {

                                        filtroPrioridad = it
                                    },

                                    modifier = Modifier.weight(1f) // Distribuye proporcionalmente el espacio disponible en el contenedor.
                                )

                                // Filtro de estado.
                                DesplegableFiltro(

                                    etiqueta = stringResource(
                                        R.string.estado
                                    ),

                                    opciones = opcionesEstado,

                                    seleccion = filtroEstado,

                                    obtenerNombre = { opcion ->

                                        if (opcion == null) {

                                            stringResource(R.string.todos)

                                        } else {

                                            stringResource(opcion.nombreRes)
                                        }
                                    },

                                    onSeleccionar = {

                                        filtroEstado = it
                                    },

                                    modifier = Modifier.weight(1f) // Distribuye proporcionalmente el espacio disponible en el contenedor.
                                )
                            }

                            // Botón para restablecer los filtros.
                            OutlinedButton(

                                onClick = { // Acción ejecutada al pulsar el componente.

                                    filtroCategoria = null
                                    filtroPrioridad = null
                                    filtroEstado = null
                                },

                                enabled = filtrosActivos, // Controla si el usuario puede interactuar con el botón.

                                modifier = Modifier.fillMaxWidth() // Ocupa todo el ancho disponible.

                            ) {

                                Icon(
                                    imageVector = Icons.Default.Refresh, // Icono vectorial que se dibujará.
                                    contentDescription = null // Descripción accesible del icono o imagen; null indica que es decorativo.
                                )

                                Spacer(
                                    modifier = Modifier.width(8.dp) // Establece el ancho del componente.
                                )

                                Text(
                                    stringResource(R.string.limpiar_filtros)
                                )
                            }
                        }
                    }

                    // ==========================================
                    // ENCABEZADO DEL LISTADO
                    // ==========================================

                    item(key = "encabezado") {

                        Column( // Organiza sus elementos verticalmente.

                            verticalArrangement = // Distribución vertical de los elementos.
                                Arrangement.spacedBy(4.dp)

                        ) {

                            Text(

                                text = stringResource(
                                    R.string.incidencias_registradas
                                ),

                                style = MaterialTheme.typography.titleLarge, // Estilo tipográfico del tema.

                                color = MaterialTheme.colorScheme.onBackground
                            )

                            // Contador de incidencias visibles y totales.
                            Text(

                                text = stringResource(
                                    R.string.contador_listado,
                                    incidenciasFiltradas.size,
                                    incidencias.size
                                ),

                                style = MaterialTheme.typography.bodyMedium, // Estilo tipográfico del tema.

                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // ==========================================
                    // LISTADO DE INCIDENCIAS
                    // ==========================================

                    if (incidenciasFiltradas.isEmpty()) {

                        item(key = "lista_vacia") {

                            Box( // Contenedor que permite superponer o alinear elementos.

                                modifier = Modifier // Configura la distribución y apariencia del componente.
                                    .fillMaxWidth() // Ocupa todo el ancho disponible.
                                    .padding(vertical = 32.dp), // Añade separación alrededor del contenido.

                                contentAlignment = Alignment.Center // Alineación del contenido dentro del contenedor.

                            ) {

                                Text(

                                    text = if (incidencias.isEmpty()) {

                                        stringResource(
                                            R.string.sin_incidencias
                                        )

                                    } else {

                                        stringResource(
                                            R.string.sin_coincidencias
                                        )
                                    },

                                    color =
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                    } else {

                        // Mostramos las incidencias filtradas.
                        items(

                            items = incidenciasFiltradas,

                            key = { incidencia -> incidencia.id } // Identificador estable del elemento.

                        ) { incidencia ->

                            TarjetaIncidencia(

                                incidencia = incidencia,

                                onEditar = {

                                    onEditarIncidencia(incidencia.id)
                                },

                                onEliminar = {

                                    incidenciaAEliminar = incidencia
                                },

                                onVerMapa = {

                                    // Seleccionamos la incidencia.
                                    idIncidenciaSeleccionada = incidencia.id

                                    // Indicamos qué incidencia queremos localizar.
                                    idIncidenciaLocalizar = incidencia.id

                                    // Cambiamos a la vista de mapa.
                                    mostrarMapa = true
                                }
                            )
                        }

                    } // Cierre del condicional de incidencias.

                } // Cierre del LazyColumn.

            } // Cierre de la vista de listado.

        } // Cierre de la Column exterior.

    } // Cierre del Scaffold.

    // ==========================================
    // DIÁLOGO DE CONFIRMACIÓN DE ELIMINACIÓN
    // ==========================================

    incidenciaAEliminar?.let { incidencia ->

        AlertDialog( // Diálogo de confirmación de eliminación.

            onDismissRequest = { // Acción solicitada al cerrar el diálogo o menú.

                incidenciaAEliminar = null
            },

            icon = {

                Icon(

                    imageVector = Icons.Default.Delete, // Icono vectorial que se dibujará.

                    contentDescription = null, // Descripción accesible del icono o imagen; null indica que es decorativo.

                    tint = MaterialTheme.colorScheme.error // Color aplicado al icono.
                )
            },

            title = {

                Text(
                    stringResource(R.string.eliminar_incidencia)
                )
            },

            text = {

                Text(

                    stringResource(
                        R.string.confirmar_eliminacion,
                        incidencia.titulo
                    )
                )
            },

            confirmButton = {

                TextButton(

                    onClick = { // Acción ejecutada al pulsar el componente.

                        onEliminarIncidencia(incidencia)

                        incidenciaAEliminar = null
                    }

                ) {

                    Text(

                        text = stringResource(R.string.eliminar),

                        color = MaterialTheme.colorScheme.error
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = { // Acción ejecutada al pulsar el componente.

                        incidenciaAEliminar = null
                    }

                ) {

                    Text(
                        stringResource(R.string.cancelar)
                    )
                }
            }
        )
    }
}

/**
 * Componente visual que representa una incidencia.
 */
@OptIn(ExperimentalLayoutApi::class) // Acepta el uso de la API experimental indicada.
@Composable // Permite que la función genere interfaz y participe en la recomposición.
fun TarjetaIncidencia(
    incidencia: Incidencia, // Objeto que contiene los datos de la incidencia.
    onEditar: () -> Unit, // Callback para iniciar la edición.
    onEliminar: () -> Unit, // Callback para solicitar la eliminación.
    onVerMapa: () -> Unit // Callback para localizar la incidencia en el mapa.
) {

    // ==========================================
    // ESTADOS DE LA TARJETA
    // ==========================================

    // Controla el diálogo de fotografía ampliada.
    var mostrarFotografia by rememberSaveable { // Estado guardable que controla la apertura de la fotografía ampliada.

        mutableStateOf(false)
    }

    // ==========================================
    // TRADUCCIÓN DE LAS ENUMERACIONES
    // ==========================================

    val nombreCategoria = Categoria.entries.find { // Nombre traducido de la categoría, con el valor almacenado como alternativa.

        it.name == incidencia.categoria

    }?.let {

        stringResource(it.nombreRes)

    } ?: incidencia.categoria


    val nombrePrioridad = Prioridad.entries.find { // Nombre traducido de la prioridad, con el valor almacenado como alternativa.

        it.name == incidencia.prioridad

    }?.let {

        stringResource(it.nombreRes)

    } ?: incidencia.prioridad


    val nombreEstado = Estado.entries.find { // Nombre traducido del estado, con el valor almacenado como alternativa.

        it.name == incidencia.estado

    }?.let {

        stringResource(it.nombreRes)

    } ?: incidencia.estado

    // ==========================================
    // COLORES E ICONOS
    // ==========================================

    val colorPrioridad = // Color visual correspondiente a la prioridad.
        obtenerColorPrioridad(incidencia.prioridad)

    val colorEstado = // Color visual correspondiente al estado.
        obtenerColorEstado(incidencia.estado)

    // Las incidencias urgentes tienen preferencia
    // sobre el estado para elegir el color del borde.
    val colorBorde = if ( // Color lateral: la urgencia tiene preferencia sobre el estado.
        incidencia.prioridad == Prioridad.URGENTE.name
    ) {

        colorPrioridad

    } else {

        colorEstado
    }

    val iconoPrioridad = if ( // Icono de advertencia para urgentes o bandera para las demás.
        incidencia.prioridad == Prioridad.URGENTE.name
    ) {

        Icons.Default.Warning

    } else {

        Icons.Default.Flag
    }

    val iconoEstado = when (incidencia.estado) { // Icono elegido según el estado almacenado.

        Estado.PENDIENTE.name ->
            Icons.Default.Schedule

        Estado.EN_PROCESO.name ->
            Icons.Default.Sync

        Estado.RESUELTA.name ->
            Icons.Default.CheckCircle

        else ->
            Icons.Default.MoreHoriz
    }

    // ==========================================
    // CONTENEDOR PRINCIPAL
    // ==========================================

    Card( // Tarjeta visual de Material 3.

        modifier = Modifier.fillMaxWidth(), // Ocupa todo el ancho disponible.

        shape = RoundedCornerShape(20.dp), // Forma visual del componente.

        colors = CardDefaults.cardColors(

            containerColor = // Color de fondo del contenedor.
                MaterialTheme.colorScheme.surface
        ),

        elevation = CardDefaults.cardElevation(

            defaultElevation = 2.dp // Elevación visual predeterminada de la tarjeta.
        )

    ) {

        Row( // Organiza sus elementos horizontalmente.

            modifier = Modifier // Configura la distribución y apariencia del componente.
                .fillMaxWidth() // Ocupa todo el ancho disponible.
                .height(IntrinsicSize.Min) // Establece la altura del componente.

        ) {

            // ==================================
            // BORDE LATERAL
            // ==================================

            Box( // Contenedor que permite superponer o alinear elementos.

                modifier = Modifier // Configura la distribución y apariencia del componente.
                    .width(5.dp) // Establece el ancho del componente.
                    .fillMaxHeight() // Ocupa toda la altura disponible.
                    .background(colorBorde) // Aplica un fondo al componente.
            )

            // ==================================
            // CONTENIDO DE LA INCIDENCIA
            // ==================================

            Column( // Organiza sus elementos verticalmente.

                modifier = Modifier // Configura la distribución y apariencia del componente.
                    .weight(1f) // Distribuye proporcionalmente el espacio disponible en el contenedor.
                    .padding(16.dp), // Añade separación alrededor del contenido.

                verticalArrangement = // Distribución vertical de los elementos.
                    Arrangement.spacedBy(12.dp)

            ) {

                // ==============================
                // ENCABEZADO
                // ==============================

                Row( // Organiza sus elementos horizontalmente.

                    modifier = Modifier.fillMaxWidth(), // Ocupa todo el ancho disponible.

                    verticalAlignment = // Alineación vertical de los elementos.
                        Alignment.CenterVertically,

                    horizontalArrangement = // Distribución horizontal de los elementos.
                        Arrangement.spacedBy(12.dp)

                ) {

                    // Icono de la categoría.
                    Box( // Contenedor que permite superponer o alinear elementos.

                        modifier = Modifier // Configura la distribución y apariencia del componente.
                            .size(48.dp) // Establece el ancho y la altura.
                            .background( // Aplica un fondo al componente.

                                color = MaterialTheme
                                    .colorScheme
                                    .primaryContainer,

                                shape = // Forma visual del componente.
                                    RoundedCornerShape(14.dp)
                            ),

                        contentAlignment = Alignment.Center // Alineación del contenido dentro del contenedor.

                    ) {

                        Icon(

                            imageVector = // Icono vectorial que se dibujará.
                                obtenerIconoCategoria(
                                    incidencia.categoria
                                ),

                            contentDescription = null, // Descripción accesible del icono o imagen; null indica que es decorativo.

                            modifier = Modifier.size(26.dp), // Establece el ancho y la altura.

                            tint = MaterialTheme // Color aplicado al icono.
                                .colorScheme
                                .onPrimaryContainer
                        )
                    }

                    // Título y categoría.
                    Column( // Organiza sus elementos verticalmente.

                        modifier = Modifier.weight(1f), // Distribuye proporcionalmente el espacio disponible en el contenedor.

                        verticalArrangement = // Distribución vertical de los elementos.
                            Arrangement.spacedBy(4.dp)

                    ) {

                        Text(

                            text = incidencia.titulo,

                            style = MaterialTheme // Estilo tipográfico del tema.
                                .typography
                                .titleLarge,

                            color = MaterialTheme
                                .colorScheme
                                .onSurface
                        )

                        Text(

                            text = nombreCategoria,

                            style = MaterialTheme // Estilo tipográfico del tema.
                                .typography
                                .bodySmall,

                            color = MaterialTheme
                                .colorScheme
                                .onSurfaceVariant
                        )
                    }
                }

                // ==============================
                // DESCRIPCIÓN
                // ==============================

                Text(

                    text = incidencia.descripcion,

                    style = MaterialTheme // Estilo tipográfico del tema.
                        .typography
                        .bodyMedium,

                    color = MaterialTheme
                        .colorScheme
                        .onSurfaceVariant
                )

                // ==============================
                // FOTOGRAFÍA OPCIONAL
                // ==============================

                if (incidencia.fotografia != null) {

                    FotografiaSegura(

                        fotografia = incidencia.fotografia,

                        contentScale = ContentScale.Crop, // Modo de ajuste de la imagen al espacio disponible.

                        modifier = Modifier // Configura la distribución y apariencia del componente.
                            .fillMaxWidth() // Ocupa todo el ancho disponible.
                            .height(180.dp) // Establece la altura del componente.
                            .clip(RoundedCornerShape(14.dp)) // Recorta el contenido con la forma indicada.
                            .clickable( // Permite responder a pulsaciones.

                                onClickLabel = stringResource(
                                    R.string.ampliar_fotografia
                                )

                            ) {

                                mostrarFotografia = true
                            }
                    )
                }

                // ==============================
                // PRIORIDAD Y ESTADO
                // ==============================

                FlowRow( // Distribuye indicadores en varias filas si no caben.

                    horizontalArrangement = // Distribución horizontal de los elementos.
                        Arrangement.spacedBy(8.dp),

                    verticalArrangement = // Distribución vertical de los elementos.
                        Arrangement.spacedBy(8.dp)

                ) {

                    IndicadorIncidencia(

                        texto = nombrePrioridad,

                        icono = iconoPrioridad,

                        color = colorPrioridad
                    )

                    IndicadorIncidencia(

                        texto = nombreEstado,

                        icono = iconoEstado,

                        color = colorEstado
                    )
                }

                // Mostramos la ubicación de la incidencia.
                UbicacionTarjeta(incidencia = incidencia)

                // Solo mostramos el botón si existe una ubicación.
                if (
                    ValidadorUbicacion.coordenadasValidas(
                        incidencia.latitud,
                        incidencia.longitud
                    )
                ) {

                    OutlinedButton(

                        onClick = onVerMapa, // Acción ejecutada al pulsar el componente.

                        modifier = Modifier.fillMaxWidth() // Ocupa todo el ancho disponible.

                    ) {

                        Icon(
                            imageVector = Icons.Default.LocationOn, // Icono vectorial que se dibujará.
                            contentDescription = null // Descripción accesible del icono o imagen; null indica que es decorativo.
                        )

                        Spacer(
                            modifier = Modifier.width(8.dp) // Establece el ancho del componente.
                        )

                        Text(
                            text = stringResource(
                                R.string.ver_en_mapa
                            )
                        )
                    }
                }

                // Separador visual.
                HorizontalDivider(

                    color = MaterialTheme
                        .colorScheme
                        .outline
                        .copy(alpha = 0.25f)
                )

                // ==============================
                // FECHA Y BOTONES DE ACCIÓN
                // ==============================

                Row( // Organiza sus elementos horizontalmente.

                    modifier = Modifier.fillMaxWidth(), // Ocupa todo el ancho disponible.

                    verticalAlignment = // Alineación vertical de los elementos.
                        Alignment.CenterVertically

                ) {

                    Icon(

                        imageVector = Icons.Default.DateRange, // Icono vectorial que se dibujará.

                        contentDescription = null, // Descripción accesible del icono o imagen; null indica que es decorativo.

                        modifier = Modifier.size(18.dp), // Establece el ancho y la altura.

                        tint = MaterialTheme // Color aplicado al icono.
                            .colorScheme
                            .onSurfaceVariant
                    )

                    Spacer(
                        modifier = Modifier.width(6.dp) // Establece el ancho del componente.
                    )

                    Text(

                        text = incidencia.fecha,

                        modifier = Modifier.weight(1f), // Distribuye proporcionalmente el espacio disponible en el contenedor.

                        style = MaterialTheme // Estilo tipográfico del tema.
                            .typography
                            .bodySmall,

                        color = MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                    )

                    // Botón de edición.
                    IconButton(

                        onClick = onEditar // Acción ejecutada al pulsar el componente.

                    ) {

                        Icon(

                            imageVector = Icons.Default.Edit, // Icono vectorial que se dibujará.

                            contentDescription = stringResource( // Descripción accesible del elemento.
                                R.string.editar_incidencia
                            ),

                            tint = MaterialTheme // Color aplicado al icono.
                                .colorScheme
                                .primary
                        )
                    }

                    // Botón de eliminación.
                    IconButton(

                        onClick = onEliminar // Acción ejecutada al pulsar el componente.

                    ) {

                        Icon(

                            imageVector = Icons.Default.Delete, // Icono vectorial que se dibujará.

                            contentDescription = stringResource( // Descripción accesible del elemento.
                                R.string.eliminar_incidencia
                            ),

                            tint = MaterialTheme // Color aplicado al icono.
                                .colorScheme
                                .error
                        )
                    }
                }
            }
        }
    }

    // ==========================================
    // DIÁLOGO DE FOTOGRAFÍA AMPLIADA
    // ==========================================

    if (mostrarFotografia) {

        incidencia.fotografia?.let { referencia ->

            DialogoFotografia(

                fotografia = referencia,

                onCerrar = {

                    mostrarFotografia = false
                }
            )
        }
    }
}

/**
 * Desplegable reutilizable para diferentes tipos de filtros.
 */
@OptIn(ExperimentalMaterial3Api::class) // Acepta el uso de la API experimental indicada.
@Composable // Permite que la función genere interfaz y participe en la recomposición.
fun <T> DesplegableFiltro(

    etiqueta: String, // Texto identificativo del filtro.

    opciones: List<T>, // Lista de valores disponibles del tipo genérico T.

    seleccion: T, // Valor seleccionado actualmente.

    obtenerNombre: @Composable (T) -> String, // Función composable que transforma una opción en su texto visible.

    onSeleccionar: (T) -> Unit, // Callback que recibe la opción elegida.

    modifier: Modifier = Modifier // Modificador configurable desde el componente padre.

) {

    // Controla si el desplegable está abierto.
    var expandido by remember { // Estado observable que controla si el contenido está desplegado.
        mutableStateOf(false)
    }

    ExposedDropdownMenuBox( // Contenedor que coordina el campo y su menú.

        expanded = expandido, // Indica si el menú está abierto.

        onExpandedChange = {
            expandido = it
        },

        modifier = modifier // Configura la distribución y apariencia del componente.

    ) {

        OutlinedTextField( // Campo de texto con borde utilizado como selector.

            value = obtenerNombre(seleccion),

            onValueChange = {},

            readOnly = true, // Impide modificar directamente el texto del campo.

            singleLine = true, // Limita el campo a una línea.

            label = {
                Text(etiqueta)
            },

            trailingIcon = {

                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expandido // Indica si el menú está abierto.
                )
            },

            modifier = Modifier // Configura la distribución y apariencia del componente.
                .menuAnchor( // Vincula el campo con el menú desplegable.
                    ExposedDropdownMenuAnchorType.PrimaryNotEditable
                )
                .fillMaxWidth() // Ocupa todo el ancho disponible.
        )

        ExposedDropdownMenu( // Menú que muestra las opciones del filtro.

            expanded = expandido, // Indica si el menú está abierto.

            onDismissRequest = { // Acción solicitada al cerrar el diálogo o menú.
                expandido = false
            }

        ) {

            opciones.forEach { opcion ->

                DropdownMenuItem( // Opción seleccionable del menú.

                    text = {
                        Text(obtenerNombre(opcion))
                    },

                    onClick = { // Acción ejecutada al pulsar el componente.

                        onSeleccionar(opcion)

                        expandido = false
                    }
                )
            }
        }
    }
}

/**
 * Muestra una fotografía ampliada dentro de un diálogo.
 */
@Composable // Permite que la función genere interfaz y participe en la recomposición.
fun DialogoFotografia(
    fotografia: String, // Referencia de la imagen que se mostrará.
    onCerrar: () -> Unit // Callback para cerrar el diálogo.
) {

    Dialog( // Ventana modal para mostrar la fotografía.
        onDismissRequest = onCerrar, // Acción solicitada al cerrar el diálogo o menú.

        properties = DialogProperties(
            usePlatformDefaultWidth = false // Controla si el diálogo usa el ancho predeterminado de Android.
        )
    ) {

        Surface( // Superficie visual con forma y colores configurables.
            modifier = Modifier // Configura la distribución y apariencia del componente.
                .fillMaxWidth() // Ocupa todo el ancho disponible.
                .padding(16.dp), // Añade separación alrededor del contenido.

            shape = RoundedCornerShape(16.dp), // Forma visual del componente.

            color = MaterialTheme.colorScheme.surface
        ) {

            Column( // Organiza sus elementos verticalmente.
                modifier = Modifier.padding(16.dp), // Añade separación alrededor del contenido.

                horizontalAlignment = Alignment.CenterHorizontally, // Alineación horizontal de los elementos.

                verticalArrangement = Arrangement.spacedBy(12.dp) // Distribución vertical de los elementos.
            ) {

                // Título del diálogo.
                Text(

                    text = stringResource(
                        R.string.fotografia_incidencia
                    ),

                    style = MaterialTheme.typography.titleLarge // Estilo tipográfico del tema.
                )

                // Fotografía ampliada.
                AsyncImage(
                    model = fotografia,

                    contentDescription = "Fotografía ampliada", // Descripción accesible del elemento.

                    contentScale = ContentScale.Fit, // Modo de ajuste de la imagen al espacio disponible.

                    modifier = Modifier // Configura la distribución y apariencia del componente.
                        .fillMaxWidth() // Ocupa todo el ancho disponible.
                        .heightIn(max = 400.dp) // Limita la altura del componente.
                )

                // Botón para cerrar el diálogo.
                OutlinedButton(

                    onClick = onCerrar, // Acción ejecutada al pulsar el componente.

                    modifier = Modifier.fillMaxWidth() // Ocupa todo el ancho disponible.

                ) {

                    Text(
                        stringResource(R.string.cerrar)
                    )
                }
            }
        }
    }
}

/**
 * Barra superior de la pantalla principal.
 */
@OptIn(ExperimentalMaterial3Api::class) // Acepta el uso de la API experimental indicada.
@Composable // Permite que la función genere interfaz y participe en la recomposición.
fun BarraSuperiorPrincipal() {

    TopAppBar( // Barra superior de navegación e identificación.

        title = {

            Row( // Organiza sus elementos horizontalmente.

                verticalAlignment = Alignment.CenterVertically, // Alineación vertical de los elementos.

                horizontalArrangement = Arrangement.spacedBy(12.dp) // Distribución horizontal de los elementos.

            ) {

                // Icono identificativo de la aplicación.
                Box( // Contenedor que permite superponer o alinear elementos.

                    modifier = Modifier // Configura la distribución y apariencia del componente.
                        .size(48.dp) // Establece el ancho y la altura.
                        .background( // Aplica un fondo al componente.
                            color = MaterialTheme.colorScheme.onPrimary
                                .copy(alpha = 0.15f),

                            shape = RoundedCornerShape(12.dp) // Forma visual del componente.
                        ),

                    contentAlignment = Alignment.Center // Alineación del contenido dentro del contenedor.

                ) {

                    Icon(

                        imageVector = Icons.Default.LocationOn, // Icono vectorial que se dibujará.

                        contentDescription = null, // Descripción accesible del icono o imagen; null indica que es decorativo.

                        modifier = Modifier.size(30.dp) // Establece el ancho y la altura.
                    )
                }

                // Nombre y descripción de la aplicación.
                Column {

                    Text(

                        text = stringResource(R.string.app_name),

                        style = MaterialTheme.typography.titleLarge // Estilo tipográfico del tema.
                    )

                    Text(
                        text = stringResource(R.string.subtitulo_app),

                        style = MaterialTheme.typography.bodySmall // Estilo tipográfico del tema.
                    )
                }
            }
        },

        colors = TopAppBarDefaults.topAppBarColors(

            containerColor = MaterialTheme.colorScheme.primary, // Color de fondo del contenedor.

            titleContentColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}

/**
 * Tarjeta reutilizable para mostrar una estadística.
 */
@Composable // Permite que la función genere interfaz y participe en la recomposición.
fun TarjetaEstadistica(

    titulo: String, // Texto identificativo de la estadística.

    cantidad: Int, // Número de incidencias de la estadística.

    icono: ImageVector, // Vector gráfico que representa el indicador.

    color: Color, // Color asociado al elemento.

    modifier: Modifier = Modifier // Modificador configurable desde el componente padre.

) {

    Card( // Tarjeta visual de Material 3.

        modifier = modifier, // Configura la distribución y apariencia del componente.

        shape = RoundedCornerShape(16.dp), // Forma visual del componente.

        colors = CardDefaults.cardColors(

            containerColor = MaterialTheme.colorScheme.surface // Color de fondo del contenedor.
        ),

        elevation = CardDefaults.cardElevation(

            defaultElevation = 2.dp // Elevación visual predeterminada de la tarjeta.
        )

    ) {

        Column( // Organiza sus elementos verticalmente.

            modifier = Modifier.padding(12.dp), // Añade separación alrededor del contenido.

            verticalArrangement = Arrangement.spacedBy(8.dp) // Distribución vertical de los elementos.

        ) {

            // Fondo del icono.
            Box( // Contenedor que permite superponer o alinear elementos.

                modifier = Modifier // Configura la distribución y apariencia del componente.
                    .size(36.dp) // Establece el ancho y la altura.
                    .background( // Aplica un fondo al componente.

                        color = color.copy(alpha = 0.12f),

                        shape = RoundedCornerShape(10.dp) // Forma visual del componente.
                    ),

                contentAlignment = Alignment.Center // Alineación del contenido dentro del contenedor.

            ) {

                Icon(

                    imageVector = icono, // Icono vectorial que se dibujará.

                    contentDescription = null, // Descripción accesible del icono o imagen; null indica que es decorativo.

                    tint = color // Color aplicado al icono.
                )
            }

            // Cantidad de incidencias.
            Text(

                text = cantidad.toString(),

                style = MaterialTheme.typography.headlineMedium, // Estilo tipográfico del tema.

                color = color
            )

            // Nombre de la estadística.
            Text(

                text = titulo,

                style = MaterialTheme.typography.labelMedium, // Estilo tipográfico del tema.

                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Muestra un resumen de las incidencias almacenadas.
 */
@Composable // Permite que la función genere interfaz y participe en la recomposición.
fun ResumenIncidencias(

    incidencias: List<Incidencia> // Lista de incidencias que se van a contabilizar.

) {

    // Calculamos las estadísticas.
    val total = incidencias.size // Cantidad total de incidencias.

    val urgentes = incidencias.count { // Cantidad de incidencias con prioridad urgente.

        it.prioridad == Prioridad.URGENTE.name
    }

    val resueltas = incidencias.count { // Cantidad de incidencias en estado resuelto.

        it.estado == Estado.RESUELTA.name
    }

    // Adaptamos los colores al tema del dispositivo.
    val temaOscuro = isSystemInDarkTheme() // Indica si el dispositivo utiliza el tema oscuro.

    val colorUrgente = if (temaOscuro) { // Color rojo adaptado al tema del dispositivo.

        RojoUrgenteOscuro

    } else {

        RojoUrgente
    }

    val colorResuelta = if (temaOscuro) { // Color verde adaptado al tema del dispositivo.

        VerdeResueltaOscuro

    } else {

        VerdeResuelta
    }

    Column( // Organiza sus elementos verticalmente.

        verticalArrangement = Arrangement.spacedBy(12.dp) // Distribución vertical de los elementos.

    ) {

        Text(

            text = stringResource(R.string.resumen_general),

            style = MaterialTheme.typography.titleMedium // Estilo tipográfico del tema.
        )

        Row( // Organiza sus elementos horizontalmente.

            modifier = Modifier.fillMaxWidth(), // Ocupa todo el ancho disponible.

            horizontalArrangement = Arrangement.spacedBy(8.dp) // Distribución horizontal de los elementos.

        ) {

            TarjetaEstadistica(

                titulo = stringResource(R.string.total_incidencias),

                cantidad = total,

                icono = Icons.Default.Assignment,

                color = MaterialTheme.colorScheme.primary,

                modifier = Modifier.weight(1f) // Distribuye proporcionalmente el espacio disponible en el contenedor.
            )

            TarjetaEstadistica(

                titulo = stringResource(R.string.incidencias_urgentes),

                cantidad = urgentes,

                icono = Icons.Default.Warning,

                color = colorUrgente,

                modifier = Modifier.weight(1f) // Distribuye proporcionalmente el espacio disponible en el contenedor.
            )

            TarjetaEstadistica(

                titulo = stringResource(R.string.incidencias_resueltas),

                cantidad = resueltas,

                icono = Icons.Default.CheckCircle,

                color = colorResuelta,

                modifier = Modifier.weight(1f) // Distribuye proporcionalmente el espacio disponible en el contenedor.
            )
        }
    }
}

/**
 * Contenedor desplegable para los filtros.
 */
@Composable // Permite que la función genere interfaz y participe en la recomposición.
fun ContenedorFiltros(

    filtrosActivos: Boolean, // Indica si existe algún filtro aplicado.

    contenido: @Composable () -> Unit // Bloque composable que contiene los controles de filtrado.

) {

    // Controla si los filtros están visibles.
    var expandido by rememberSaveable { // Estado observable que controla si el contenido está desplegado.

        mutableStateOf(true)
    }

    Card( // Tarjeta visual de Material 3.

        modifier = Modifier.fillMaxWidth(), // Ocupa todo el ancho disponible.

        shape = RoundedCornerShape(16.dp), // Forma visual del componente.

        colors = CardDefaults.cardColors(

            containerColor = MaterialTheme.colorScheme.surface // Color de fondo del contenedor.
        ),

        elevation = CardDefaults.cardElevation(

            defaultElevation = 2.dp // Elevación visual predeterminada de la tarjeta.
        )

    ) {

        Column( // Organiza sus elementos verticalmente.

            modifier = Modifier.padding(16.dp) // Añade separación alrededor del contenido.

        ) {

            // Encabezado del contenedor.
            Row( // Organiza sus elementos horizontalmente.

                modifier = Modifier.fillMaxWidth(), // Ocupa todo el ancho disponible.

                verticalAlignment = Alignment.CenterVertically // Alineación vertical de los elementos.

            ) {

                Icon(

                    imageVector = Icons.Default.FilterList, // Icono vectorial que se dibujará.

                    contentDescription = null, // Descripción accesible del icono o imagen; null indica que es decorativo.

                    tint = MaterialTheme.colorScheme.primary // Color aplicado al icono.
                )

                Spacer(
                    modifier = Modifier.width(8.dp) // Establece el ancho del componente.
                )

                Text(

                    text = stringResource(R.string.filtros),

                    style = MaterialTheme.typography.titleMedium // Estilo tipográfico del tema.
                )

                Spacer(
                    modifier = Modifier.weight(1f) // Distribuye proporcionalmente el espacio disponible en el contenedor.
                )

                // Indicamos si hay filtros aplicados.
                if (filtrosActivos) {

                    Text(

                        text = stringResource(
                            R.string.filtros_activos
                        ),

                        style = MaterialTheme.typography.labelMedium, // Estilo tipográfico del tema.

                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Botón para desplegar o plegar.
                IconButton(

                    onClick = { // Acción ejecutada al pulsar el componente.

                        expandido = !expandido
                    }

                ) {

                    Icon(

                        imageVector = if (expandido) { // Icono vectorial que se dibujará.

                            Icons.Default.ExpandLess

                        } else {

                            Icons.Default.ExpandMore
                        },

                        contentDescription = stringResource( // Descripción accesible del elemento.

                            if (expandido) {

                                R.string.contraer_filtros

                            } else {

                                R.string.expandir_filtros
                            }
                        )
                    )
                }
            }

            // Contenido animado.
            AnimatedVisibility( // Anima la aparición y desaparición del contenido.

                visible = expandido // Determina si se muestra el contenido animado.

            ) {

                Column( // Organiza sus elementos verticalmente.

                    verticalArrangement = // Distribución vertical de los elementos.
                        Arrangement.spacedBy(12.dp)

                ) {

                    HorizontalDivider()

                    contenido()
                }
            }
        }
    }
}

/**
 * Devuelve el icono correspondiente a la categoría
 * de una incidencia.
 */
fun obtenerIconoCategoria(categoria: String): ImageVector {

    return when (categoria) {

        Categoria.INFORMATICA.name ->
            Icons.Default.Computer

        Categoria.LIMPIEZA.name ->
            Icons.Default.CleaningServices

        Categoria.MANTENIMIENTO.name ->
            Icons.Default.Build

        Categoria.ELECTRICIDAD.name ->
            Icons.Default.Bolt

        Categoria.MOBILIARIO.name ->
            Icons.Default.Chair

        Categoria.SEGURIDAD.name ->
            Icons.Default.Security

        else ->
            Icons.Default.MoreHoriz
    }
}

/**
 * Devuelve el color asociado a la prioridad
 * teniendo en cuenta el tema del dispositivo.
 */
@Composable // Permite que la función genere interfaz y participe en la recomposición.
fun obtenerColorPrioridad(prioridad: String): Color {

    val temaOscuro = isSystemInDarkTheme() // Indica si el dispositivo utiliza el tema oscuro.

    return when (prioridad) {

        Prioridad.URGENTE.name -> {

            if (temaOscuro) {

                RojoUrgenteOscuro

            } else {

                RojoUrgente
            }
        }

        else -> {

            MaterialTheme.colorScheme.onSurfaceVariant
        }
    }
}

/**
 * Devuelve el color asociado al estado
 * teniendo en cuenta el tema del dispositivo.
 */
@Composable // Permite que la función genere interfaz y participe en la recomposición.
fun obtenerColorEstado(estado: String): Color {

    val temaOscuro = isSystemInDarkTheme() // Indica si el dispositivo utiliza el tema oscuro.

    return when (estado) {

        Estado.PENDIENTE.name -> {

            if (temaOscuro) {

                AmarilloPendienteOscuro

            } else {

                AmarilloPendiente
            }
        }

        Estado.EN_PROCESO.name -> {

            if (temaOscuro) {

                AzulEnProcesoOscuro

            } else {

                AzulEnProceso
            }
        }

        Estado.RESUELTA.name -> {

            if (temaOscuro) {

                VerdeResueltaOscuro

            } else {

                VerdeResuelta
            }
        }

        else -> {

            MaterialTheme.colorScheme.onSurfaceVariant
        }
    }
}

/**
 * Indicador visual reutilizable para representar
 * la prioridad o el estado de una incidencia.
 */
@Composable // Permite que la función genere interfaz y participe en la recomposición.
fun IndicadorIncidencia(

    texto: String, // Texto visible del indicador.

    icono: ImageVector, // Vector gráfico que representa el indicador.

    color: Color // Color asociado al elemento.

) {

    Surface( // Superficie visual con forma y colores configurables.

        shape = RoundedCornerShape(50), // Forma visual del componente.

        color = color.copy(alpha = 0.12f),

        contentColor = color // Color de contenido proporcionado a los elementos hijos.

    ) {

        Row( // Organiza sus elementos horizontalmente.

            modifier = Modifier.padding( // Añade separación alrededor del contenido.
                horizontal = 12.dp,
                vertical = 6.dp
            ),

            verticalAlignment = Alignment.CenterVertically, // Alineación vertical de los elementos.

            horizontalArrangement = Arrangement.spacedBy(6.dp) // Distribución horizontal de los elementos.

        ) {

            Icon(

                imageVector = icono, // Icono vectorial que se dibujará.

                contentDescription = null, // Descripción accesible del icono o imagen; null indica que es decorativo.

                modifier = Modifier.size(16.dp), // Establece el ancho y la altura.

                tint = color // Color aplicado al icono.
            )

            Text(

                text = texto,

                style = MaterialTheme.typography.labelMedium, // Estilo tipográfico del tema.

                color = color
            )
        }
    }
}

/**
 * Muestra un apartado desplegable con los datos
 * de geolocalización de una incidencia.
 */
@Composable // Permite que la función genere interfaz y participe en la recomposición.
fun UbicacionTarjeta(incidencia: Incidencia) {

    // Si no existe ubicación, no mostramos el componente.
    if (incidencia.latitud == null ||
        incidencia.longitud == null
    ) {
        return
    }

    // Controla si los detalles están desplegados.
    var expandido by rememberSaveable(incidencia.id) { // Estado observable que controla si el contenido está desplegado.
        mutableStateOf(false)
    }

    Surface( // Superficie visual con forma y colores configurables.

        modifier = Modifier.fillMaxWidth(), // Ocupa todo el ancho disponible.

        shape = RoundedCornerShape(12.dp), // Forma visual del componente.

        color = MaterialTheme.colorScheme.primaryContainer
            .copy(alpha = 0.4f)

    ) {

        Column {

            // Encabezado desplegable.
            Row( // Organiza sus elementos horizontalmente.

                modifier = Modifier // Configura la distribución y apariencia del componente.
                    .fillMaxWidth() // Ocupa todo el ancho disponible.
                    .clip(RoundedCornerShape(12.dp)) // Recorta el contenido con la forma indicada.
                    .clickable {
                        expandido = !expandido
                    }
                    .padding(12.dp), // Añade separación alrededor del contenido.

                verticalAlignment = Alignment.CenterVertically, // Alineación vertical de los elementos.

                horizontalArrangement = Arrangement.spacedBy(10.dp) // Distribución horizontal de los elementos.

            ) {

                Icon(

                    imageVector = Icons.Default.LocationOn, // Icono vectorial que se dibujará.

                    contentDescription = null, // Descripción accesible del icono o imagen; null indica que es decorativo.

                    tint = MaterialTheme.colorScheme.primary // Color aplicado al icono.
                )

                Column( // Organiza sus elementos verticalmente.
                    modifier = Modifier.weight(1f) // Distribuye proporcionalmente el espacio disponible en el contenedor.
                ) {

                    Text(

                        text = stringResource(
                            R.string.ubicacion_registrada
                        ),

                        fontWeight = FontWeight.Medium, // Grosor de la fuente.

                        style = MaterialTheme.typography.bodyMedium // Estilo tipográfico del tema.
                    )

                    Text(

                        text = stringResource(

                            if (expandido) {

                                R.string.ocultar_detalles_ubicacion

                            } else {

                                R.string.consultar_coordenadas
                            }
                        ),

                        style = MaterialTheme.typography.bodySmall, // Estilo tipográfico del tema.

                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Icon(

                    imageVector = if (expandido) { // Icono vectorial que se dibujará.

                        Icons.Default.ExpandLess

                    } else {

                        Icons.Default.ExpandMore
                    },

                    contentDescription = null, // Descripción accesible del icono o imagen; null indica que es decorativo.

                    tint = MaterialTheme.colorScheme.primary // Color aplicado al icono.
                )
            }

            // Contenido desplegable.
            AnimatedVisibility(visible = expandido) { // Anima la aparición y desaparición del contenido.

                Column( // Organiza sus elementos verticalmente.

                    modifier = Modifier.padding( // Añade separación alrededor del contenido.
                        start = 12.dp,
                        end = 12.dp,
                        bottom = 12.dp
                    ),

                    verticalArrangement = Arrangement.spacedBy(12.dp) // Distribución vertical de los elementos.

                ) {

                    HorizontalDivider()

                    VistaUbicacion(

                        latitud = incidencia.latitud,

                        longitud = incidencia.longitud,

                        altitud = incidencia.altitud,

                        precision = incidencia.precision,

                        fechaUbicacion = incidencia.fechaUbicacion
                    )
                }
            }
        }
    }
}

/**
 * Permite alternar entre la vista de listado
 * y la vista de mapa.
 */
@OptIn(ExperimentalMaterial3Api::class) // Acepta el uso de la API experimental indicada.
@Composable // Permite que la función genere interfaz y participe en la recomposición.
fun SelectorVistaIncidencias(
    mostrarMapa: Boolean, // Indica si está seleccionada la vista de mapa.
    onCambiarVista: (Boolean) -> Unit // Callback que recibe la vista elegida.
) {

    SingleChoiceSegmentedButtonRow( // Agrupa botones con una única selección.
        modifier = Modifier.fillMaxWidth() // Ocupa todo el ancho disponible.
    ) {

        // Opción de listado.
        SegmentedButton( // Opción seleccionable de la vista.
            selected = !mostrarMapa, // Indica si esta opción está seleccionada.
            onClick = { // Acción ejecutada al pulsar el componente.
                onCambiarVista(false)
            },
            shape = SegmentedButtonDefaults.itemShape( // Forma visual del componente.
                index = 0, // Posición del botón dentro del grupo.
                count = 2 // Número total de botones del grupo.
            )
        ) {

            Row( // Organiza sus elementos horizontalmente.
                verticalAlignment = Alignment.CenterVertically, // Alineación vertical de los elementos.
                horizontalArrangement = Arrangement.spacedBy(8.dp) // Distribución horizontal de los elementos.
            ) {

                Icon(
                    imageVector = Icons.Default.List, // Icono vectorial que se dibujará.
                    contentDescription = null // Descripción accesible del icono o imagen; null indica que es decorativo.
                )

                Text(
                    text = stringResource(R.string.vista_listado)
                )
            }
        }

        // Opción de mapa.
        SegmentedButton( // Opción seleccionable de la vista.
            selected = mostrarMapa, // Indica si esta opción está seleccionada.
            onClick = { // Acción ejecutada al pulsar el componente.
                onCambiarVista(true)
            },
            shape = SegmentedButtonDefaults.itemShape( // Forma visual del componente.
                index = 1, // Posición del botón dentro del grupo.
                count = 2 // Número total de botones del grupo.
            )
        ) {

            Row( // Organiza sus elementos horizontalmente.
                verticalAlignment = Alignment.CenterVertically, // Alineación vertical de los elementos.
                horizontalArrangement = Arrangement.spacedBy(8.dp) // Distribución horizontal de los elementos.
            ) {

                Icon(
                    imageVector = Icons.Default.Map, // Icono vectorial que se dibujará.
                    contentDescription = null // Descripción accesible del icono o imagen; null indica que es decorativo.
                )

                Text(
                    text = stringResource(R.string.vista_mapa)
                )
            }
        }
    }
}

/**
 * Representa un elemento de la leyenda del mapa.
 */
@Composable // Permite que la función genere interfaz y participe en la recomposición.
fun ElementoLeyenda(
    texto: String, // Texto visible del indicador.
    color: Color // Color asociado al elemento.
) {

    Row( // Organiza sus elementos horizontalmente.
        verticalAlignment = Alignment.CenterVertically, // Alineación vertical de los elementos.
        horizontalArrangement = Arrangement.spacedBy(6.dp) // Distribución horizontal de los elementos.
    ) {

        Box( // Contenedor que permite superponer o alinear elementos.
            modifier = Modifier // Configura la distribución y apariencia del componente.
                .size(12.dp) // Establece el ancho y la altura.
                .background( // Aplica un fondo al componente.
                    color = color,
                    shape = CircleShape // Forma visual del componente.
                )
        )

        Text(
            text = texto,
            style = MaterialTheme.typography.labelMedium // Estilo tipográfico del tema.
        )
    }
}

/**
 * Muestra el significado de los colores
 * de los marcadores del mapa.
 */
@OptIn(ExperimentalLayoutApi::class) // Acepta el uso de la API experimental indicada.
@Composable // Permite que la función genere interfaz y participe en la recomposición.
fun LeyendaMapa() {

    FlowRow( // Distribuye indicadores en varias filas si no caben.
        modifier = Modifier // Configura la distribución y apariencia del componente.
            .fillMaxWidth() // Ocupa todo el ancho disponible.
            .padding(12.dp), // Añade separación alrededor del contenido.
        horizontalArrangement = Arrangement.spacedBy(16.dp), // Distribución horizontal de los elementos.
        verticalArrangement = Arrangement.spacedBy(8.dp) // Distribución vertical de los elementos.
    ) {

        ElementoLeyenda(
            texto = stringResource(R.string.prioridad_urgente),
            color = RojoUrgente
        )

        ElementoLeyenda(
            texto = stringResource(R.string.estado_pendiente),
            color = AmarilloPendiente
        )

        ElementoLeyenda(
            texto = stringResource(R.string.estado_en_proceso),
            color = AzulEnProceso
        )

        ElementoLeyenda(
            texto = stringResource(R.string.estado_resuelta),
            color = VerdeResuelta
        )
    }
}

/**
 * Informa al usuario de que algunas zonas
 * del mapa podrían no estar disponibles.
 */
@Composable // Permite que la función genere interfaz y participe en la recomposición.
fun AvisoConexionMapa(
    onComprobarConexion: () -> Unit // Callback para volver a consultar la conexión.
) {

    Surface( // Superficie visual con forma y colores configurables.
        modifier = Modifier.fillMaxWidth(), // Ocupa todo el ancho disponible.
        shape = RoundedCornerShape(12.dp), // Forma visual del componente.
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer // Color de contenido proporcionado a los elementos hijos.
    ) {

        Column( // Organiza sus elementos verticalmente.
            modifier = Modifier.padding(12.dp), // Añade separación alrededor del contenido.
            verticalArrangement = Arrangement.spacedBy(8.dp) // Distribución vertical de los elementos.
        ) {

            Row( // Organiza sus elementos horizontalmente.
                verticalAlignment = Alignment.CenterVertically, // Alineación vertical de los elementos.
                horizontalArrangement = Arrangement.spacedBy(8.dp) // Distribución horizontal de los elementos.
            ) {

                Icon(
                    imageVector = Icons.Default.WifiOff, // Icono vectorial que se dibujará.
                    contentDescription = null // Descripción accesible del icono o imagen; null indica que es decorativo.
                )

                Text(
                    text = stringResource(
                        R.string.mapa_sin_conexion
                    ),
                    style = MaterialTheme.typography.titleSmall, // Estilo tipográfico del tema.
                    fontWeight = FontWeight.Bold // Grosor de la fuente.
                )
            }

            Text(
                text = stringResource(
                    R.string.mapa_sin_conexion_descripcion
                ),
                style = MaterialTheme.typography.bodySmall // Estilo tipográfico del tema.
            )

            TextButton(
                onClick = onComprobarConexion // Acción ejecutada al pulsar el componente.
            ) {

                Text(
                    text = stringResource(
                        R.string.comprobar_conexion
                    )
                )
            }
        }
    }
}