package com.example.geoincidencias

import android.os.Bundle // Contiene el estado guardado de la actividad.
import androidx.activity.ComponentActivity // Clase base de la actividad compatible con Compose.
import androidx.activity.compose.setContent // Establece la interfaz de Compose de la actividad.
import androidx.activity.enableEdgeToEdge // Permite extender la interfaz hasta los bordes de la pantalla.
import com.example.geoincidencias.ui.theme.GeoIncidenciasTheme // Aplica el tema propio de la aplicación.
import androidx.compose.runtime.Composable // Identifica funciones que forman parte de la composición.
import androidx.compose.runtime.getValue // Permite leer estados mediante delegación con by.
import androidx.compose.runtime.setValue // Permite modificar estados mediante delegación con by.
import androidx.compose.runtime.mutableStateOf // Crea un estado observable por Compose.
import androidx.compose.runtime.saveable.rememberSaveable // Conserva estados compatibles con el guardado de la actividad.
import androidx.compose.foundation.layout.* // Importa los contenedores y modificadores de distribución de Compose.
import androidx.compose.foundation.rememberScrollState // Conserva el estado del desplazamiento.
import androidx.compose.foundation.verticalScroll // Habilita el desplazamiento vertical.
import androidx.compose.material3.* // Importa los componentes visuales de Material 3.
import androidx.compose.ui.Modifier // Permite configurar el tamaño, aspecto y comportamiento de los componentes.
import androidx.compose.ui.Alignment // Define la alineación de los componentes.
import androidx.compose.ui.unit.dp // Expresa dimensiones independientes de la densidad de pantalla.
import androidx.lifecycle.lifecycleScope // Proporciona un ámbito de corrutinas ligado al ciclo de vida.
import com.example.geoincidencias.datos.AppDatabase // Permite acceder a la base de datos Room.
import com.example.geoincidencias.datos.IncidenciaRepository // Centraliza las operaciones de acceso a las incidencias.
import com.example.geoincidencias.modelo.Incidencia // Representa los datos de una incidencia.
import kotlinx.coroutines.launch // Inicia una corrutina en un ámbito existente.
import android.widget.Toast // Muestra mensajes breves al usuario.
import kotlinx.coroutines.CancellationException // Identifica la cancelación de una corrutina.
import com.example.geoincidencias.modelo.Categoria // Define las categorías disponibles.
import com.example.geoincidencias.modelo.Prioridad // Define las prioridades disponibles.
import com.example.geoincidencias.modelo.Estado // Define los estados disponibles.
import android.net.Uri // Representa referencias a recursos y archivos.
import androidx.activity.compose.rememberLauncherForActivityResult // Registra lanzadores de actividades y recibe sus resultados.
import androidx.activity.result.PickVisualMediaRequest // Configura una solicitud al selector multimedia.
import androidx.activity.result.contract.ActivityResultContracts // Define los contratos para permisos, cámara y galería.
import androidx.compose.ui.layout.ContentScale // Define cómo se ajusta una imagen a su contenedor.
import androidx.compose.foundation.border // Añade un borde a un componente.
import androidx.compose.foundation.shape.RoundedCornerShape // Define formas con esquinas redondeadas.
import androidx.compose.ui.draw.clip // Recorta el contenido según una forma.
import androidx.compose.material.icons.Icons // Proporciona acceso a los iconos de Material.
import androidx.compose.material.icons.filled.PhotoLibrary // Importa el icono de galería.
import androidx.compose.material.icons.filled.Delete // Importa el icono de eliminación.
import android.Manifest // Contiene las constantes de permisos de Android.
import android.content.Context // Permite acceder a recursos y servicios de Android.
import android.content.pm.PackageManager // Proporciona constantes para comprobar permisos.
import androidx.core.content.ContextCompat // Facilita operaciones compatibles con distintas versiones de Android.
import androidx.core.content.FileProvider // Genera URI de contenido para compartir archivos.
import androidx.compose.ui.platform.LocalContext // Proporciona el contexto actual dentro de Compose.
import androidx.compose.material.icons.filled.CameraAlt // Importa el icono de cámara.
import java.io.File // Permite gestionar archivos y directorios.
import com.example.geoincidencias.utilidades.GestorFotografias // Gestiona el almacenamiento y la limpieza de fotografías.
import androidx.compose.runtime.rememberCoroutineScope // Crea un ámbito de corrutinas asociado a la composición.
import com.example.geoincidencias.utilidades.ValidadorIncidencia // Comprueba los campos del formulario.
import androidx.activity.compose.BackHandler // Intercepta la acción de retroceso de Android.
import androidx.compose.foundation.background // Aplica un fondo a un componente.
import androidx.compose.material.icons.automirrored.filled.ArrowBack // Importa el icono de retroceso.
import androidx.compose.material.icons.filled.AddPhotoAlternate // Importa el icono de añadir fotografía.
import androidx.compose.ui.graphics.vector.ImageVector // Representa un icono vectorial.
import coil3.compose.SubcomposeAsyncImage // Carga imágenes con contenido alternativo durante la carga o ante errores.
import androidx.compose.ui.res.stringResource // Recupera textos traducidos de los recursos.
import com.example.geoincidencias.utilidades.ErrorValidacion // Representa un error de validación y sus argumentos.
import androidx.compose.foundation.BorderStroke // Define el grosor y color de un borde.
import androidx.compose.foundation.selection.selectable // Convierte un componente en una opción seleccionable.
import androidx.compose.foundation.selection.selectableGroup // Agrupa opciones seleccionables para accesibilidad.
import androidx.compose.ui.graphics.Color // Representa un color de Compose.
import androidx.compose.ui.semantics.Role // Define el rol semántico de un componente.
import androidx.compose.material.icons.filled.Assignment // Importa el icono de formulario.
import androidx.compose.material.icons.filled.CalendarToday // Importa el icono de calendario.
import androidx.compose.material.icons.filled.Flag // Importa el icono de prioridad.
import androidx.compose.material.icons.filled.Warning // Importa el icono de advertencia.
import androidx.compose.material.icons.filled.Schedule // Importa el icono de pendiente.
import androidx.compose.material.icons.filled.Sync // Importa el icono de sincronización.
import androidx.compose.material.icons.filled.CheckCircle // Importa el icono de confirmación.
import androidx.compose.material.icons.filled.RadioButtonUnchecked // Importa el icono de opción sin seleccionar.
import androidx.compose.material.icons.filled.Check // Importa el icono de selección.
import androidx.compose.material.icons.filled.Save // Importa el icono de guardado.
import androidx.compose.material.icons.filled.Close // Importa el icono de cierre.
import androidx.compose.material.icons.filled.GpsFixed // Importa el icono de GPS.
import androidx.compose.material.icons.filled.LocationOff // Importa el icono de ubicación ausente.
import androidx.compose.runtime.remember // Conserva un valor durante las recomposiciones.
import com.example.geoincidencias.modelo.Ubicacion // Agrupa los datos de geolocalización.
import com.example.geoincidencias.utilidades.GestorUbicacion // Gestiona los permisos y la obtención de ubicación.
import androidx.compose.material.icons.filled.LocationOn // Importa el icono de ubicación.
import androidx.compose.material.icons.filled.MyLocation // Importa el icono de ubicación actual.
import androidx.compose.material.icons.filled.Public // Importa el icono de globo terrestre.
import androidx.compose.material.icons.filled.Terrain // Importa el icono de terreno.
import androidx.compose.ui.platform.LocalConfiguration // Proporciona la configuración actual del dispositivo.
import androidx.compose.ui.text.font.FontWeight // Define el grosor de la fuente.
import androidx.compose.ui.text.style.TextAlign // Define la alineación del texto.
import java.text.DateFormat // Formatea fechas y horas según la configuración regional.
import java.util.Date // Representa un instante temporal.
import com.example.geoincidencias.sensores.observarIluminacion // Observa el estado del sensor de iluminación.
import com.example.geoincidencias.sensores.VistaIluminacion // Muestra las lecturas del sensor de iluminación.
import androidx.compose.material.icons.filled.LightMode // Importa el icono de iluminación.
import com.example.geoincidencias.sensores.observarAcelerometro // Observa las agitaciones del dispositivo.
import androidx.compose.material.icons.filled.Vibration // Importa el icono de vibración.


/**
 * Activity encargada de crear y editar incidencias.
 */
class IncidenciaActivity : ComponentActivity() {

    companion object {

        // Clave para enviar el identificador.
        const val EXTRA_ID_INCIDENCIA = "ID_INCIDENCIA"
    }

    // Estados de carga y guardado.
    private var guardando by mutableStateOf(false) // Estado observable de guardado, inicialmente inactivo.
    private var cargando by mutableStateOf(false) // Estado observable de carga, inicialmente inactivo.

    // Incidencia original recuperada desde Room.
    private var incidenciaOriginal by // Estado observable que contiene la incidencia original o null.
    mutableStateOf<Incidencia?>(null)

    //====================
    // CICLO DE VIDA Y CARGA DE LA INCIDENCIA
    //====================
    override fun onCreate(savedInstanceState: Bundle?) { // Inicializa la actividad y su interfaz.
        super.onCreate(savedInstanceState) // Ejecuta la inicialización de la clase base.
        enableEdgeToEdge() // Activa la presentación de borde a borde.

        // Obtenemos la base de datos.
        val baseDatos = AppDatabase.obtenerBaseDatos(this)

        // Creamos el repositorio.
        val repositorio = IncidenciaRepository(
            baseDatos.incidenciaDao()
        )

        // Recuperamos el identificador enviado.
        val idIncidencia = intent.getIntExtra( // Identificador recibido mediante el Intent; -1 indica creación.
            EXTRA_ID_INCIDENCIA,
            -1
        )

        // Determinamos el modo del formulario.
        val modoEdicion = idIncidencia != -1 // Determina si el identificador corresponde al modo de edición.

        // Recuperamos la incidencia si estamos editando.
        if (modoEdicion) {

            cargando = true

            lifecycleScope.launch {

                try {

                    incidenciaOriginal =
                        repositorio.obtenerPorId(idIncidencia)

                    if (incidenciaOriginal == null) {

                        Toast.makeText(

                            this@IncidenciaActivity,

                            getString(R.string.incidencia_no_encontrada),

                            Toast.LENGTH_SHORT

                        ).show()

                        finish()
                    }

                } catch (e: CancellationException) {

                    throw e

                } catch (e: Exception) {

                    Toast.makeText(

                        this@IncidenciaActivity,

                        getString(R.string.error_cargar),

                        Toast.LENGTH_SHORT

                    ).show()

                    finish()

                } finally {

                    cargando = false
                }
            }
        }

        //====================
        // INTERFAZ Y PERSISTENCIA EN ROOM
        //====================
        setContent {
            GeoIncidenciasTheme {

                if (cargando) {

                    // Mostramos un indicador de carga.
                    Box(
                        modifier = Modifier.fillMaxSize(), // Ocupa todo el espacio disponible.
                        contentAlignment = Alignment.Center // Alinea el contenido dentro del contenedor.
                    ) {
                        CircularProgressIndicator()
                    }

                } else if (
                    !modoEdicion || incidenciaOriginal != null
                ) {

                    PantallaIncidencia(
                        modoEdicion = modoEdicion,
                        incidenciaOriginal = incidenciaOriginal,
                        guardando = guardando,

                        onGuardar = { incidencia ->

                            // Evitamos guardados simultáneos.
                            if (!guardando) {

                                guardando = true

                                lifecycleScope.launch {

                                    // Fotografía almacenada anteriormente.
                                    val fotografiaAnterior =
                                        incidenciaOriginal?.fotografia

                                    // Nueva copia creada durante el guardado.
                                    var nuevaFotografia: String? = null

                                    // Indica si Room ha guardado correctamente.
                                    var guardadoCorrecto = false

                                    try {

                                        val fotografiaSeleccionada = // Referencia de la fotografía incluida en el formulario.
                                            incidencia.fotografia

                                        // Determinamos qué fotografía guardar.
                                        val fotografiaDefinitiva = when { // Referencia que se almacenará en Room.

                                            // No hay fotografía seleccionada.
                                            fotografiaSeleccionada == null -> {
                                                null
                                            }

                                            // La fotografía no ha cambiado.
                                            fotografiaSeleccionada == fotografiaAnterior -> {
                                                fotografiaAnterior
                                            }

                                            // Tenemos una fotografía nueva.
                                            else -> {

                                                nuevaFotografia =
                                                    GestorFotografias.guardarFotografia(
                                                        this@IncidenciaActivity,
                                                        fotografiaSeleccionada
                                                    )

                                                nuevaFotografia
                                            }
                                        }

                                        // Creamos la incidencia definitiva.
                                        val incidenciaDefinitiva = incidencia.copy( // Copia de la incidencia con la referencia definitiva de la fotografía.
                                            fotografia = fotografiaDefinitiva
                                        )

                                        // Guardamos la incidencia en Room.
                                        if (modoEdicion) {

                                            repositorio.actualizar(
                                                incidenciaDefinitiva
                                            )

                                        } else {

                                            repositorio.insertar(
                                                incidenciaDefinitiva
                                            )
                                        }

                                        guardadoCorrecto = true

                                        // Eliminamos la captura temporal si existe.
                                        try {

                                            GestorFotografias.eliminarFotografiaTemporal(
                                                this@IncidenciaActivity,
                                                fotografiaSeleccionada
                                            )

                                        } catch (e: CancellationException) {

                                            throw e

                                        } catch (e: Exception) {

                                            // La incidencia ya se ha guardado correctamente.
                                            // Un fallo de limpieza no invalida el guardado.
                                        }

                                        // Eliminamos la fotografía anterior si ha cambiado.
                                        if (
                                            fotografiaAnterior != null &&
                                            fotografiaAnterior != fotografiaDefinitiva
                                        ) {

                                            try {

                                                GestorFotografias.eliminarFotografia(
                                                    this@IncidenciaActivity,
                                                    fotografiaAnterior
                                                )

                                            } catch (e: CancellationException) {

                                                throw e

                                            } catch (e: Exception) {

                                                // La incidencia ya está guardada.
                                                // No deshacemos el guardado por un fallo
                                                // al limpiar el archivo anterior.
                                            }
                                        }

                                        // Mensaje de confirmación.
                                        val mensaje = if (modoEdicion) { // Texto de confirmación correspondiente a la operación.

                                            getString(R.string.incidencia_actualizada)

                                        } else {

                                            getString(R.string.incidencia_guardada)
                                        }

                                        Toast.makeText(

                                            this@IncidenciaActivity,

                                            mensaje,

                                            Toast.LENGTH_SHORT

                                        ).show()

                                        // Volvemos a la pantalla principal.
                                        finish()

                                    } catch (e: CancellationException) {

                                        throw e

                                    } catch (e: Exception) {

                                        // Si Room falla, eliminamos la nueva copia.
                                        if (!guardadoCorrecto) {

                                            try {

                                                GestorFotografias.eliminarFotografia(
                                                    this@IncidenciaActivity,
                                                    nuevaFotografia
                                                )

                                            } catch (e: CancellationException) {

                                                throw e

                                            } catch (e: Exception) {

                                                // Evitamos que un fallo de limpieza
                                                // oculte el error original.
                                            }
                                        }

                                        Toast.makeText(

                                            this@IncidenciaActivity,

                                            getString(R.string.error_guardar),

                                            Toast.LENGTH_LONG

                                        ).show()

                                    } finally {

                                        guardando = false
                                    }
                                }
                            }
                        },

                        onCancelar = {
                            finish()
                        }
                    )
                }
            }
        }
    }
}


/**
 * Formulario de creación y edición de incidencias.
 */
@OptIn(ExperimentalLayoutApi::class) // Autoriza el uso de la API experimental indicada.
@Composable // Permite utilizar la función dentro de la composición de Compose.
fun PantallaIncidencia(
    modoEdicion: Boolean, // Indica si se está editando una incidencia existente.
    incidenciaOriginal: Incidencia?, // Incidencia recuperada de Room; puede ser nula.
    guardando: Boolean, // Indica si hay una operación de guardado en curso.
    onGuardar: (Incidencia) -> Unit, // Acción que recibe la incidencia preparada para guardar.
    onCancelar: () -> Unit // Acción que cierra el formulario.
) {

    //====================
    // ESTADOS DEL FORMULARIO
    //====================
    // Título inicial del formulario.
    var titulo by rememberSaveable(incidenciaOriginal?.id) { // Estado local del título, restaurable y asociado al identificador original.
        mutableStateOf(incidenciaOriginal?.titulo ?: "")
    }

    // Descripción inicial del formulario.
    var descripcion by rememberSaveable(incidenciaOriginal?.id) { // Estado local de la descripción, restaurable y asociado al identificador original.
        mutableStateOf(incidenciaOriginal?.descripcion ?: "")
    }

    // Categoría inicial del formulario.
    var categoria by rememberSaveable(incidenciaOriginal?.id) { // Estado local de la categoría seleccionada; puede ser nulo.

        mutableStateOf<Categoria?>(
            Categoria.entries.find {
                it.name == incidenciaOriginal?.categoria
            }
        )
    }

    // Prioridad inicial del formulario.
    var prioridad by rememberSaveable(incidenciaOriginal?.id) { // Estado local de la prioridad; inicialmente normal si no hay valor original válido.

        mutableStateOf(
            Prioridad.entries.find {
                it.name == incidenciaOriginal?.prioridad
            } ?: Prioridad.NORMAL
        )
    }

    // Estado inicial del formulario.
    var estado by rememberSaveable(incidenciaOriginal?.id) { // Estado local del estado de la incidencia; inicialmente pendiente si no hay valor original válido.

        mutableStateOf(
            Estado.entries.find {
                it.name == incidenciaOriginal?.estado
            } ?: Estado.PENDIENTE
        )
    }

    // Referencia a la fotografía seleccionada.
    var fotografia by rememberSaveable(incidenciaOriginal?.id) { // Estado local de la referencia fotográfica, restaurable.

        mutableStateOf<String?>(
            incidenciaOriginal?.fotografia
        )
    }

    // ==========================================
    // ESTADOS DE GEOLOCALIZACIÓN
    // ==========================================

    // Latitud de la incidencia.
    var latitud by rememberSaveable(incidenciaOriginal?.id) { // Estado restaurable de la latitud original o nula.
        mutableStateOf(incidenciaOriginal?.latitud)
    }

    // Longitud de la incidencia.
    var longitud by rememberSaveable(incidenciaOriginal?.id) { // Estado restaurable de la longitud original o nula.
        mutableStateOf(incidenciaOriginal?.longitud)
    }

    // Altitud de la incidencia.
    var altitud by rememberSaveable(incidenciaOriginal?.id) { // Estado restaurable de la altitud original o nula.
        mutableStateOf(incidenciaOriginal?.altitud)
    }

    // Precisión horizontal.
    var precision by rememberSaveable(incidenciaOriginal?.id) { // Estado restaurable de la precisión original o nula.
        mutableStateOf(incidenciaOriginal?.precision)
    }

    // Fecha de obtención de la ubicación.
    var fechaUbicacion by rememberSaveable(incidenciaOriginal?.id) { // Estado restaurable del instante de obtención de la ubicación.
        mutableStateOf(incidenciaOriginal?.fechaUbicacion)
    }

    // Indica si estamos obteniendo la ubicación.
    var obteniendoUbicacion by remember {
        mutableStateOf(false)
    }

    // Corrutinas asociadas al formulario.
    val scopeUbicacion = rememberCoroutineScope()

    //====================
    // VALIDACIÓN Y DETECCIÓN DE CAMBIOS
    //====================
    // Controla cuándo se muestran los errores.
    var mostrarErrores by rememberSaveable {
        mutableStateOf(false)
    }

    // Validaciones de los campos.
    val errorTitulo = // Resultado de validar el título actual.
        ValidadorIncidencia.validarTitulo(titulo)

    val errorDescripcion = // Resultado de validar la descripción actual.
        ValidadorIncidencia.validarDescripcion(descripcion)

    val errorCategoria = // Resultado de validar la categoría actual.
        ValidadorIncidencia.validarCategoria(categoria)

    // Controla el diálogo de confirmación.
    var mostrarDialogoCancelar by rememberSaveable {
        mutableStateOf(false)
    }

    // Comprobamos si el formulario ha cambiado.
    val hayCambios =

        titulo != (incidenciaOriginal?.titulo ?: "") ||

                descripcion != (incidenciaOriginal?.descripcion ?: "") ||

                categoria?.name != incidenciaOriginal?.categoria ||

                prioridad.name !=
                (incidenciaOriginal?.prioridad ?: Prioridad.NORMAL.name) ||

                estado.name !=
                (incidenciaOriginal?.estado ?: Estado.PENDIENTE.name) ||

                fotografia != incidenciaOriginal?.fotografia ||

                // Comprobamos los cambios de geolocalización.
                latitud != incidenciaOriginal?.latitud ||

                longitud != incidenciaOriginal?.longitud ||

                altitud != incidenciaOriginal?.altitud ||

                precision != incidenciaOriginal?.precision ||

                fechaUbicacion != incidenciaOriginal?.fechaUbicacion


    // Comprobamos si todo el formulario es válido.
    val formularioValido =
        errorTitulo == null &&
                errorDescripcion == null &&
                errorCategoria == null

    // Obtenemos el contexto de Android.
    val contexto = LocalContext.current

    // Obtenemos el estado actual del sensor de iluminación.
    val estadoIluminacion = observarIluminacion()

    // Mensajes traducidos relacionados con la cámara.
    val mensajeErrorCamara = stringResource(R.string.error_camara)

    val mensajePermisoCamara = stringResource(R.string.permiso_camara)

    // Mensajes relacionados con la geolocalización.

    val mensajePermisoUbicacion = stringResource(
        R.string.permiso_ubicacion_denegado
    )

    val mensajeUbicacionDesactivada = stringResource(
        R.string.ubicacion_desactivada
    )

    val mensajeErrorUbicacion = stringResource(
        R.string.error_obtener_ubicacion
    )

    val mensajeUbicacionObtenida = stringResource(
        R.string.ubicacion_obtenida
    )

    //====================
    // OBTENCIÓN DE UBICACIÓN Y PERMISOS
    //====================
    /**
     * Actualiza los datos de ubicación del formulario.
     *
     * Si recibe null, elimina la ubicación existente.
     */
    fun cambiarUbicacion(ubicacion: Ubicacion?) { // Recibe los datos de ubicación o null para eliminarlos.

        latitud = ubicacion?.latitud

        longitud = ubicacion?.longitud

        altitud = ubicacion?.altitud

        precision = ubicacion?.precision

        fechaUbicacion = ubicacion?.fechaUbicacion
    }

    /**
     * Solicita la ubicación actual del dispositivo.
     */
    fun solicitarUbicacion() {

        // Evitamos realizar varias solicitudes simultáneas.
        if (obteniendoUbicacion || guardando) {
            return
        }

        // Comprobamos que la ubicación está activada.
        if (!GestorUbicacion.ubicacionActivada(contexto)) {

            Toast.makeText(
                contexto,
                mensajeUbicacionDesactivada,
                Toast.LENGTH_LONG
            ).show()

            return
        }

        // Indicamos que ha comenzado la solicitud.
        obteniendoUbicacion = true

        // Ejecutamos la obtención en una corrutina.
        scopeUbicacion.launch {

            try {

                val ubicacion = GestorUbicacion.obtenerUbicacion( // Resultado de solicitar la ubicación al gestor.
                    contexto
                )

                if (ubicacion != null) {

                    // Actualizamos los datos del formulario.
                    cambiarUbicacion(ubicacion)

                    Toast.makeText(
                        contexto,
                        mensajeUbicacionObtenida,
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    Toast.makeText(
                        contexto,
                        mensajeErrorUbicacion,
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: CancellationException) {

                // Respetamos la cancelación de la corrutina.
                throw e

            } catch (e: Exception) {

                Toast.makeText(
                    contexto,
                    mensajeErrorUbicacion,
                    Toast.LENGTH_LONG
                ).show()

            } finally {

                // Finalizamos el estado de carga.
                obteniendoUbicacion = false
            }
        }
    }

    // Lanzador de permisos de geolocalización.
    val lanzadorPermisosUbicacion =
        rememberLauncherForActivityResult(

            contract = ActivityResultContracts.RequestMultiplePermissions() // Define el tipo de solicitud y resultado del lanzador.

        ) { permisos ->

            val permisoPreciso = // Indica si se ha concedido el permiso de ubicación precisa.
                permisos[Manifest.permission.ACCESS_FINE_LOCATION] == true

            val permisoAproximado = // Indica si se ha concedido el permiso de ubicación aproximada.
                permisos[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            // Comprobamos si se ha concedido algún permiso.
            if (permisoPreciso || permisoAproximado) {

                solicitarUbicacion()

            } else {

                Toast.makeText(
                    contexto,
                    mensajePermisoUbicacion,
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    /**
     * Comprueba los permisos antes de obtener la ubicación.
     */
    fun comprobarPermisosUbicacion() {

        // Evitamos solicitudes durante el guardado o la carga.
        if (guardando || obteniendoUbicacion) {
            return
        }

        if (GestorUbicacion.tienePermisoUbicacion(contexto)) {

            // Ya tenemos permisos.
            solicitarUbicacion()

        } else {

            // Solicitamos ambos permisos simultáneamente.
            lanzadorPermisosUbicacion.launch(

                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    //====================
    // CANCELACIÓN Y GESTIÓN DE FOTOGRAFÍAS
    //====================
    // Mensaje traducido del formulario incorrecto.
    val mensajeFormularioIncorrecto =
        stringResource(R.string.revisar_formulario)

    // Ámbito de corrutinas asociado al composable.
    val scope = rememberCoroutineScope()

    // Cancela el formulario y limpia las capturas temporales.
    fun cancelarFormulario() {

        scope.launch {

            try {

                GestorFotografias.eliminarFotografiaTemporal(
                    contexto,
                    fotografia
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                // Permitimos cancelar aunque falle la limpieza.
            }

            onCancelar()
        }
    }

    // Comprueba si debemos pedir confirmación.
    fun solicitarCancelacion() {

        if (!guardando && !obteniendoUbicacion) {

            if (hayCambios) {

                mostrarDialogoCancelar = true

            } else {

                cancelarFormulario()
            }
        }
    }

    // Sustituye la fotografía y limpia la captura temporal anterior.
    fun cambiarFotografia(nuevaReferencia: String?) { // Recibe la nueva referencia o null para quitar la fotografía.

        val referenciaAnterior = fotografia // Referencia fotográfica anterior al cambio.

        fotografia = nuevaReferencia

        if (referenciaAnterior != nuevaReferencia) {

            scope.launch {

                try {

                    GestorFotografias.eliminarFotografiaTemporal(
                        contexto,
                        referenciaAnterior
                    )

                } catch (e: CancellationException) {

                    throw e

                } catch (e: Exception) {

                    // Un fallo de limpieza no impide cambiar la foto.
                }
            }
        }
    }

    // Referencia temporal de la fotografía que vamos a capturar.
    var fotografiaTemporal by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    // Selector de imágenes de Android.
    val selectorGaleria = rememberLauncherForActivityResult(

        contract = ActivityResultContracts.PickVisualMedia() // Define el tipo de solicitud y resultado del lanzador.

    ) { uri ->

        // Comprobamos que el usuario haya seleccionado una imagen.
        if (uri != null) {

            // Guardamos temporalmente su referencia.
            cambiarFotografia(uri.toString())
        }
    }

    // Launcher para capturar fotografías.
    val capturarFotografia = rememberLauncherForActivityResult(

        contract = ActivityResultContracts.TakePicture() // Define el tipo de solicitud y resultado del lanzador.

    ) { resultado ->

        // Comprobamos si se ha capturado correctamente.
        if (resultado) {

            cambiarFotografia(fotografiaTemporal)

        } else {

            // Eliminamos el archivo temporal si se cancela.
            fotografiaTemporal?.let { referencia ->

                runCatching {
                    contexto.contentResolver.delete(
                        Uri.parse(referencia),
                        null,
                        null
                    )
                }
            }
        }

        // Limpiamos la referencia temporal.
        fotografiaTemporal = null
    }

    // Abre la aplicación de cámara.
    fun abrirCamara() {

        try {

            // Creamos el archivo temporal.
            val uri = crearArchivoFotografia(contexto) // URI del archivo temporal creado para la cámara.

            // Guardamos su referencia.
            fotografiaTemporal = uri.toString()

            // Abrimos la cámara.
            capturarFotografia.launch(uri)

        } catch (e: Exception) {

            // Limpiamos el archivo si no se pudo abrir la cámara.
            fotografiaTemporal?.let { referencia ->
                runCatching {
                    contexto.contentResolver.delete(
                        Uri.parse(referencia),
                        null,
                        null
                    )
                }
            }

            fotografiaTemporal = null

            Toast.makeText(

                contexto,

                mensajeErrorCamara,

                Toast.LENGTH_SHORT

            ).show()
        }
    }

    // Launcher para solicitar el permiso de cámara.
    val solicitarPermisoCamara = rememberLauncherForActivityResult(

        contract = ActivityResultContracts.RequestPermission() // Define el tipo de solicitud y resultado del lanzador.

    ) { concedido ->

        if (concedido) {

            // Si se concede el permiso, abrimos la cámara.
            abrirCamara()

        } else {

            // Informamos al usuario.
            Toast.makeText(

                contexto,

                mensajePermisoCamara,

                Toast.LENGTH_LONG

            ).show()
        }
    }

    // Comprueba el permiso antes de abrir la cámara.
    fun comprobarPermisoCamara() {

        val permiso = ContextCompat.checkSelfPermission( // Resultado de comprobar el permiso de cámara.
            contexto,
            Manifest.permission.CAMERA
        )

        if (permiso == PackageManager.PERMISSION_GRANTED) {

            // Ya tenemos permiso.
            abrirCamara()

        } else {

            // Solicitamos el permiso.
            solicitarPermisoCamara.launch(
                Manifest.permission.CAMERA
            )
        }
    }

    //====================
    // NAVEGACIÓN Y ACELERÓMETRO
    //====================
    // Controlamos la navegación hacia atrás de Android.
    BackHandler {

        solicitarCancelacion()
    }

    // Mensajes del acelerómetro.
    val mensajePrioridadNormal = stringResource(
        R.string.prioridad_cambiada_normal
    )

    val mensajePrioridadUrgente = stringResource(
        R.string.prioridad_cambiada_urgente
    )

    // Comprobamos si podemos utilizar el acelerómetro.
    val acelerometroHabilitado =
        !guardando &&
                !obteniendoUbicacion &&
                !mostrarDialogoCancelar

    // Observamos las agitaciones del dispositivo.
    val acelerometroActivo = observarAcelerometro(

        habilitado = acelerometroHabilitado, // Controla si se permite seleccionar la opción.

        onAgitacion = {

            // Alternamos entre las dos prioridades.
            prioridad = if (prioridad == Prioridad.NORMAL) {

                Prioridad.URGENTE

            } else {

                Prioridad.NORMAL
            }

            // Mostramos la nueva prioridad.
            val mensaje = if (prioridad == Prioridad.URGENTE) { // Texto de confirmación correspondiente a la operación.

                mensajePrioridadUrgente

            } else {

                mensajePrioridadNormal
            }

            Toast.makeText(
                contexto,
                mensaje,
                Toast.LENGTH_SHORT
            ).show()
        }
    )

    //====================
    // INTERFAZ DEL FORMULARIO
    //====================
    Scaffold(

        modifier = Modifier.fillMaxSize(), // Ocupa todo el espacio disponible.

        containerColor = MaterialTheme.colorScheme.background, // Define el color de fondo del contenedor.

        topBar = { // Contenido de la barra superior del formulario.

            BarraSuperiorFormulario(

                modoEdicion = modoEdicion,

                guardando = guardando || obteniendoUbicacion,

                onVolver = {
                    solicitarCancelacion()
                }
            )
        }

    ) { innerPadding ->

        Column(

            modifier = Modifier // Inicia la cadena de modificadores del componente.
                .fillMaxSize() // Ocupa todo el espacio disponible.
                .padding(innerPadding) // Añade espacio interior o exterior según el orden de los modificadores.
                .imePadding() // Reserva espacio para el teclado en pantalla.
                .verticalScroll(rememberScrollState()) // Permite desplazar verticalmente el contenido.
                .padding(16.dp), // Añade espacio interior o exterior según el orden de los modificadores.

            verticalArrangement = Arrangement.spacedBy(16.dp) // Define la distribución vertical de los elementos.

        ) {

            // ==========================================
            // SECCIÓN 1: INFORMACIÓN GENERAL
            // ==========================================

            SeccionFormulario(

                titulo = stringResource(R.string.informacion_general),

                icono = Icons.Default.Assignment

            ) {

                // Campo de título.
                OutlinedTextField(

                    value = titulo,

                    onValueChange = { // Actualiza el estado cuando cambia el texto.
                        titulo = it
                    },

                    label = { // Contenido de la etiqueta visible.

                        Text(
                            stringResource(R.string.titulo_obligatorio)
                        )
                    },

                    singleLine = true, // Limita el campo a una sola línea.

                    enabled = !guardando, // Controla si se permite interactuar con el componente.

                    shape = RoundedCornerShape(12.dp), // Define la forma del componente.

                    isError = mostrarErrores && errorTitulo != null, // Activa el aspecto de error cuando corresponde.

                    supportingText = { // Contenido auxiliar para errores y contador de caracteres.

                        Row(

                            modifier = Modifier.fillMaxWidth(), // Ocupa todo el ancho disponible.

                            horizontalArrangement = // Define la distribución horizontal de los elementos.
                                Arrangement.SpaceBetween

                        ) {

                            Text(

                                text = if (
                                    mostrarErrores && errorTitulo != null
                                ) {

                                    obtenerMensajeError(errorTitulo)

                                } else {

                                    ""
                                },

                                modifier = Modifier.weight(1f) // Distribuye el espacio restante según el peso indicado.
                            )

                            Text(

                                text = stringResource(
                                    R.string.contador_caracteres,
                                    titulo.length,
                                    ValidadorIncidencia.MAX_TITULO
                                )
                            )
                        }
                    },

                    modifier = Modifier.fillMaxWidth() // Ocupa todo el ancho disponible.
                )

                // Campo de descripción.
                OutlinedTextField(

                    value = descripcion,

                    onValueChange = { // Actualiza el estado cuando cambia el texto.
                        descripcion = it
                    },

                    label = { // Contenido de la etiqueta visible.

                        Text(
                            stringResource(
                                R.string.descripcion_obligatoria
                            )
                        )
                    },

                    minLines = 3, // Establece el número mínimo de líneas visibles.

                    enabled = !guardando, // Controla si se permite interactuar con el componente.

                    shape = RoundedCornerShape(12.dp), // Define la forma del componente.

                    isError = // Activa el aspecto de error cuando corresponde.
                        mostrarErrores && errorDescripcion != null,

                    supportingText = { // Contenido auxiliar para errores y contador de caracteres.

                        Row(

                            modifier = Modifier.fillMaxWidth(), // Ocupa todo el ancho disponible.

                            horizontalArrangement = // Define la distribución horizontal de los elementos.
                                Arrangement.SpaceBetween

                        ) {

                            Text(

                                text = if (
                                    mostrarErrores &&
                                    errorDescripcion != null
                                ) {

                                    obtenerMensajeError(errorDescripcion)

                                } else {

                                    ""
                                },

                                modifier = Modifier.weight(1f) // Distribuye el espacio restante según el peso indicado.
                            )

                            Text(

                                text = stringResource(
                                    R.string.contador_caracteres,
                                    descripcion.length,
                                    ValidadorIncidencia.MAX_DESCRIPCION
                                )
                            )
                        }
                    },

                    modifier = Modifier.fillMaxWidth() // Ocupa todo el ancho disponible.
                )

                // Selección de categoría.
                Text(

                    text = stringResource(
                        R.string.categoria_obligatoria
                    ),

                    style = MaterialTheme.typography.titleSmall // Aplica el estilo tipográfico del tema.
                )

                FlowRow(

                    horizontalArrangement = Arrangement.spacedBy(8.dp), // Define la distribución horizontal de los elementos.

                    verticalArrangement = Arrangement.spacedBy(4.dp) // Define la distribución vertical de los elementos.

                ) {

                    Categoria.entries.forEach { opcion ->

                        FilterChip(

                            selected = categoria == opcion, // Indica si la opción está seleccionada.

                            onClick = { // Acción ejecutada al pulsar el componente.
                                categoria = opcion
                            },

                            enabled = !guardando, // Controla si se permite interactuar con el componente.

                            shape = RoundedCornerShape(12.dp), // Define la forma del componente.

                            label = { // Contenido de la etiqueta visible.

                                Text(
                                    stringResource(opcion.nombreRes)
                                )
                            },

                            leadingIcon = { // Icono situado al inicio de la opción.

                                Icon(

                                    imageVector = // Icono vectorial que se muestra.
                                        obtenerIconoCategoria(opcion.name),

                                    contentDescription = null, // Icono decorativo sin descripción independiente.

                                    modifier = Modifier.size(18.dp) // Establece el tamaño del componente.
                                )
                            },

                            trailingIcon = if (categoria == opcion) { // Icono situado al final de la opción.

                                {

                                    Icon(

                                        imageVector = Icons.Default.Check, // Icono vectorial que se muestra.

                                        contentDescription = null, // Icono decorativo sin descripción independiente.

                                        modifier = Modifier.size(16.dp) // Establece el tamaño del componente.
                                    )
                                }

                            } else {

                                null
                            },

                            colors = FilterChipDefaults.filterChipColors(

                                selectedContainerColor = // Color de fondo de la opción seleccionada.
                                    MaterialTheme.colorScheme
                                        .primaryContainer,

                                selectedLabelColor = // Color del texto de la opción seleccionada.
                                    MaterialTheme.colorScheme
                                        .onPrimaryContainer,

                                selectedLeadingIconColor = // Color del icono inicial seleccionado.
                                    MaterialTheme.colorScheme
                                        .onPrimaryContainer,

                                selectedTrailingIconColor = // Color del icono final seleccionado.
                                    MaterialTheme.colorScheme
                                        .onPrimaryContainer
                            )
                        )
                    }
                }

                // Mostramos el error de categoría.
                if (mostrarErrores && errorCategoria != null) {

                    Text(

                        text = obtenerMensajeError(errorCategoria),

                        color = MaterialTheme.colorScheme.error,

                        style = MaterialTheme.typography.bodySmall // Aplica el estilo tipográfico del tema.
                    )
                }
            }

            // Sección de iluminación ambiental.
            SeccionFormulario(

                titulo = stringResource(
                    R.string.iluminacion_ambiental
                ),

                icono = Icons.Default.LightMode

            ) {

                // Mostramos las lecturas actuales del sensor.
                VistaIluminacion(
                    estado = estadoIluminacion
                )
            }

            // ==========================================
            // SECCIÓN 2: PRIORIDAD Y ESTADO
            // ==========================================

            SeccionFormulario(

                titulo = stringResource(R.string.prioridad_y_estado),

                icono = Icons.Default.Flag

            ) {

                // Encabezado de prioridad.
                Text(

                    text = stringResource(R.string.prioridad),

                    style = MaterialTheme.typography.titleSmall // Aplica el estilo tipográfico del tema.
                )

                // Opciones de prioridad.
                Column(

                    modifier = Modifier // Inicia la cadena de modificadores del componente.
                        .fillMaxWidth() // Ocupa todo el ancho disponible.
                        .selectableGroup(), // Agrupa las opciones para accesibilidad.

                    verticalArrangement = Arrangement.spacedBy(8.dp) // Define la distribución vertical de los elementos.

                ) {

                    Prioridad.entries.forEach { opcion ->

                        OpcionFormulario(

                            texto = stringResource(opcion.nombreRes),

                            icono = if (
                                opcion == Prioridad.URGENTE
                            ) {

                                Icons.Default.Warning

                            } else {

                                Icons.Default.Flag
                            },

                            color = obtenerColorPrioridad(opcion.name),

                            seleccionado = prioridad == opcion, // Indica si esta opción coincide con el valor seleccionado.

                            onSeleccionar = { // Actualiza la selección al pulsar la opción.
                                prioridad = opcion
                            },

                            habilitado = !guardando, // Controla si se permite seleccionar la opción.

                            modifier = Modifier.fillMaxWidth() // Ocupa todo el ancho disponible.
                        )
                    }
                }

                AvisoAcelerometro(
                    activo = acelerometroActivo
                )

                Spacer(
                    modifier = Modifier.height(4.dp) // Establece la altura.
                )

                // Encabezado del estado.
                Text(

                    text = stringResource(R.string.estado),

                    style = MaterialTheme.typography.titleSmall // Aplica el estilo tipográfico del tema.
                )

                // Opciones de estado.
                Column(

                    modifier = Modifier // Inicia la cadena de modificadores del componente.
                        .fillMaxWidth() // Ocupa todo el ancho disponible.
                        .selectableGroup(), // Agrupa las opciones para accesibilidad.

                    verticalArrangement = Arrangement.spacedBy(8.dp) // Define la distribución vertical de los elementos.

                ) {

                    Estado.entries.forEach { opcion ->

                        val iconoEstado = when (opcion) { // Icono correspondiente al estado de la incidencia.

                            Estado.PENDIENTE ->
                                Icons.Default.Schedule

                            Estado.EN_PROCESO ->
                                Icons.Default.Sync

                            Estado.RESUELTA ->
                                Icons.Default.CheckCircle
                        }

                        OpcionFormulario(

                            texto = stringResource(opcion.nombreRes),

                            icono = iconoEstado,

                            color = obtenerColorEstado(opcion.name),

                            seleccionado = estado == opcion, // Indica si esta opción coincide con el valor seleccionado.

                            onSeleccionar = { // Actualiza la selección al pulsar la opción.
                                estado = opcion
                            },

                            habilitado = !guardando, // Controla si se permite seleccionar la opción.

                            modifier = Modifier.fillMaxWidth() // Ocupa todo el ancho disponible.
                        )
                    }
                }
            }

            // ==========================================
            // SECCIÓN 3: EVIDENCIA FOTOGRÁFICA
            // ==========================================

            SeccionFormulario(

                titulo = stringResource(R.string.evidencia_fotografica),

                icono = Icons.Default.CameraAlt

            ) {

                // Previsualización de la fotografía.
                VistaFotografia(
                    fotografia = fotografia
                )

                // Botones de cámara y galería.
                Column(

                    modifier = Modifier.fillMaxWidth(), // Ocupa todo el ancho disponible.

                    verticalArrangement = Arrangement.spacedBy(8.dp) // Define la distribución vertical de los elementos.

                ) {

                    // Botón para abrir la cámara.
                    OutlinedButton(

                        onClick = { // Acción ejecutada al pulsar el componente.
                            comprobarPermisoCamara()
                        },

                        enabled = !guardando, // Controla si se permite interactuar con el componente.

                        modifier = Modifier // Inicia la cadena de modificadores del componente.
                            .fillMaxWidth() // Ocupa todo el ancho disponible.
                            .heightIn(min = 48.dp), // Establece el límite de altura indicado.

                        shape = RoundedCornerShape(12.dp) // Define la forma del componente.

                    ) {

                        Icon(

                            imageVector = Icons.Default.CameraAlt, // Icono vectorial que se muestra.

                            contentDescription = null // Icono decorativo sin descripción independiente.
                        )

                        Spacer(
                            modifier = Modifier.width(8.dp) // Establece el ancho.
                        )

                        Text(
                            stringResource(R.string.hacer_foto)
                        )
                    }

                    // Botón para abrir la galería.
                    OutlinedButton(

                        onClick = { // Acción ejecutada al pulsar el componente.

                            selectorGaleria.launch(

                                PickVisualMediaRequest(

                                    ActivityResultContracts
                                        .PickVisualMedia.ImageOnly
                                )
                            )
                        },

                        enabled = !guardando, // Controla si se permite interactuar con el componente.

                        modifier = Modifier // Inicia la cadena de modificadores del componente.
                            .fillMaxWidth() // Ocupa todo el ancho disponible.
                            .heightIn(min = 48.dp), // Establece el límite de altura indicado.

                        shape = RoundedCornerShape(12.dp) // Define la forma del componente.

                    ) {

                        Icon(

                            imageVector = Icons.Default.PhotoLibrary, // Icono vectorial que se muestra.

                            contentDescription = null // Icono decorativo sin descripción independiente.
                        )

                        Spacer(
                            modifier = Modifier.width(8.dp) // Establece el ancho.
                        )

                        Text(
                            stringResource(R.string.galeria)
                        )
                    }
                }

                // Botón para quitar la fotografía.
                if (fotografia != null) {

                    TextButton(

                        onClick = { // Acción ejecutada al pulsar el componente.
                            cambiarFotografia(null)
                        },

                        enabled = !guardando, // Controla si se permite interactuar con el componente.

                        modifier = Modifier.fillMaxWidth(), // Ocupa todo el ancho disponible.

                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )

                    ) {

                        Icon(

                            imageVector = Icons.Default.Delete, // Icono vectorial que se muestra.

                            contentDescription = null // Icono decorativo sin descripción independiente.
                        )

                        Spacer(
                            modifier = Modifier.width(8.dp) // Establece el ancho.
                        )

                        Text(
                            stringResource(R.string.quitar_fotografia)
                        )
                    }
                }
            }

            // ==========================================
            // SECCIÓN DE GEOLOCALIZACIÓN
            // ==========================================

            SeccionFormulario(

                titulo = stringResource(
                    R.string.ubicacion_incidencia
                ),

                icono = Icons.Default.LocationOn

            ) {

                // Mostramos los datos de ubicación.
                VistaUbicacion(
                    latitud = latitud,
                    longitud = longitud,
                    altitud = altitud,
                    precision = precision,
                    fechaUbicacion = fechaUbicacion
                )

                // Botón para obtener o actualizar la ubicación.
                OutlinedButton(

                    onClick = { // Acción ejecutada al pulsar el componente.
                        comprobarPermisosUbicacion()
                    },

                    modifier = Modifier.fillMaxWidth(), // Ocupa todo el ancho disponible.

                    enabled = !guardando && !obteniendoUbicacion // Controla si se permite interactuar con el componente.

                ) {

                    if (obteniendoUbicacion) {

                        CircularProgressIndicator(

                            modifier = Modifier.size(18.dp), // Establece el tamaño del componente.

                            strokeWidth = 2.dp // Establece el grosor del indicador de carga.
                        )

                    } else {

                        Icon(
                            imageVector = Icons.Default.MyLocation, // Icono vectorial que se muestra.

                            contentDescription = null // Icono decorativo sin descripción independiente.
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp)) // Establece el ancho.

                    Text(
                        text = when {

                            obteniendoUbicacion -> stringResource(
                                R.string.obteniendo_ubicacion
                            )

                            latitud != null && longitud != null ->
                                stringResource(
                                    R.string.actualizar_ubicacion
                                )

                            else -> stringResource(
                                R.string.obtener_ubicacion
                            )
                        }
                    )
                }

                // Botón para eliminar la ubicación registrada.
                if (latitud != null && longitud != null) {

                    TextButton(

                        onClick = { // Acción ejecutada al pulsar el componente.
                            cambiarUbicacion(null)
                        },

                        modifier = Modifier.fillMaxWidth(), // Ocupa todo el ancho disponible.

                        enabled = !guardando && !obteniendoUbicacion // Controla si se permite interactuar con el componente.

                    ) {

                        Icon(
                            imageVector = Icons.Default.Delete, // Icono vectorial que se muestra.

                            contentDescription = null, // Icono decorativo sin descripción independiente.

                            tint = MaterialTheme.colorScheme.error // Aplica un color al icono.
                        )

                        Spacer(modifier = Modifier.width(8.dp)) // Establece el ancho.

                        Text(
                            text = stringResource(
                                R.string.quitar_ubicacion
                            ),

                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // ==========================================
            // SECCIÓN 4: GUARDADO Y CANCELACIÓN
            // ==========================================

            Button(

                onClick = { // Acción ejecutada al pulsar el componente.

                    // Activamos los mensajes de validación.
                    mostrarErrores = true

                    // Solo guardamos si el formulario es válido.
                    if (formularioValido) {

                        val categoriaSeleccionada = categoria // Copia local de la categoría para comprobar que no es nula.

                        if (categoriaSeleccionada != null) {

                            val incidencia = if (incidenciaOriginal != null) { // Incidencia nueva o copia actualizada de la original.

                                // Editamos una incidencia existente.
                                incidenciaOriginal.copy(

                                    titulo = titulo.trim(),

                                    descripcion = descripcion.trim(),

                                    categoria = categoriaSeleccionada.name,

                                    prioridad = prioridad.name,

                                    estado = estado.name,

                                    fotografia = fotografia,

                                    // Datos de geolocalización.
                                    latitud = latitud,

                                    longitud = longitud,

                                    altitud = altitud,

                                    precision = precision,

                                    fechaUbicacion = fechaUbicacion
                                )

                            } else {

                                // Creamos una incidencia nueva.
                                Incidencia(

                                    titulo = titulo.trim(),

                                    descripcion = descripcion.trim(),

                                    categoria = categoriaSeleccionada.name,

                                    prioridad = prioridad.name,

                                    estado = estado.name,

                                    fotografia = fotografia,

                                    // Datos de geolocalización.
                                    latitud = latitud,

                                    longitud = longitud,

                                    altitud = altitud,

                                    precision = precision,

                                    fechaUbicacion = fechaUbicacion
                                )
                            }

                            onGuardar(incidencia)
                        }

                    } else {

                        Toast.makeText(

                            contexto,

                            mensajeFormularioIncorrecto,

                            Toast.LENGTH_SHORT

                        ).show()
                    }
                },

                enabled = !guardando && !obteniendoUbicacion, // Controla si se permite interactuar con el componente.

                modifier = Modifier // Inicia la cadena de modificadores del componente.
                    .fillMaxWidth() // Ocupa todo el ancho disponible.
                    .heightIn(min = 56.dp), // Establece el límite de altura indicado.

                shape = RoundedCornerShape(16.dp) // Define la forma del componente.

            ) {

                // Mostramos un indicador mientras se guarda.
                if (guardando) {

                    CircularProgressIndicator(

                        modifier = Modifier.size(20.dp), // Establece el tamaño del componente.

                        strokeWidth = 2.dp, // Establece el grosor del indicador de carga.

                        color = MaterialTheme.colorScheme.primary
                    )

                } else {

                    Icon(

                        imageVector = Icons.Default.Save, // Icono vectorial que se muestra.

                        contentDescription = null // Icono decorativo sin descripción independiente.
                    )
                }

                Spacer(
                    modifier = Modifier.width(8.dp) // Establece el ancho.
                )

                Text(

                    text = when {

                        guardando ->
                            stringResource(R.string.guardando)

                        modoEdicion ->
                            stringResource(R.string.guardar_cambios)

                        else ->
                            stringResource(R.string.guardar_incidencia)
                    }
                )
            }

            // Botón para cancelar.
            OutlinedButton(

                onClick = { // Acción ejecutada al pulsar el componente.
                    solicitarCancelacion()
                },

                enabled = !guardando && !obteniendoUbicacion, // Controla si se permite interactuar con el componente.

                modifier = Modifier // Inicia la cadena de modificadores del componente.
                    .fillMaxWidth() // Ocupa todo el ancho disponible.
                    .heightIn(min = 52.dp), // Establece el límite de altura indicado.

                shape = RoundedCornerShape(16.dp) // Define la forma del componente.

            ) {

                Icon(

                    imageVector = Icons.Default.Close, // Icono vectorial que se muestra.

                    contentDescription = null // Icono decorativo sin descripción independiente.
                )

                Spacer(
                    modifier = Modifier.width(8.dp) // Establece el ancho.
                )

                Text(
                    stringResource(R.string.cancelar)
                )
            }

            Spacer(
                modifier = Modifier.height(8.dp) // Establece la altura.
            )
        }
    }
    //====================
    // DIÁLOGO DE CONFIRMACIÓN
    //====================
    if (mostrarDialogoCancelar) {
        AlertDialog(

            onDismissRequest = { // Cierra el diálogo cuando se solicita descartarlo.
                mostrarDialogoCancelar = false
            },

            title = {

                Text(
                    stringResource(
                        R.string.descartar_cambios
                    )
                )
            },

            text = {

                Text(
                    stringResource(
                        R.string.confirmar_cancelacion
                    )
                )
            },

            confirmButton = { // Contenido del botón de confirmación.

                TextButton(

                    onClick = { // Acción ejecutada al pulsar el componente.

                        mostrarDialogoCancelar = false

                        cancelarFormulario()
                    }

                ) {

                    Text(

                        text = stringResource(
                            R.string.descartar
                        ),

                        color = MaterialTheme.colorScheme.error
                    )
                }
            },

            dismissButton = { // Contenido del botón que cancela el diálogo.

                TextButton(

                    onClick = { // Acción ejecutada al pulsar el componente.
                        mostrarDialogoCancelar = false
                    }

                ) {

                    Text(
                        stringResource(
                            R.string.seguir_editando
                        )
                    )
                }
            }
        )
    }
}

//====================
// COMPONENTES REUTILIZABLES
//====================
/**
 * Muestra una vista previa de la fotografía seleccionada.
 */
@Composable // Permite utilizar la función dentro de la composición de Compose.
fun VistaFotografia(
    fotografia: String?, // Referencia de la fotografía.
    modifier: Modifier = Modifier // Modificador que permite personalizar el componente.
) {

    Box(

        modifier = modifier // Inicia la cadena de modificadores del componente.
            .fillMaxWidth() // Ocupa todo el ancho disponible.
            .height(200.dp) // Establece la altura.
            .clip(RoundedCornerShape(16.dp)) // Recorta el contenido con la forma indicada.
            .background( // Aplica el fondo indicado.
                MaterialTheme.colorScheme.background
            )
            .border( // Dibuja el borde del componente.

                width = 1.dp,

                color = MaterialTheme.colorScheme.outline
                    .copy(alpha = 0.5f),

                shape = RoundedCornerShape(16.dp) // Define la forma del componente.
            ),

        contentAlignment = Alignment.Center // Alinea el contenido dentro del contenedor.

    ) {

        if (fotografia != null) {

            // Mostramos la fotografía seleccionada.
            FotografiaSegura(

                fotografia = fotografia,

                contentScale = ContentScale.Crop, // Modo de ajuste de la fotografía al contenedor.

                modifier = Modifier.fillMaxSize() // Ocupa todo el espacio disponible.
            )

        } else {

            // Diseño cuando no existe ninguna fotografía.
            Column(

                horizontalAlignment = Alignment.CenterHorizontally, // Alinea horizontalmente los elementos.

                verticalArrangement = Arrangement.spacedBy(12.dp), // Define la distribución vertical de los elementos.

                modifier = Modifier.padding(16.dp) // Añade espacio interior o exterior según el orden de los modificadores.

            ) {

                Box(

                    modifier = Modifier // Inicia la cadena de modificadores del componente.
                        .size(64.dp) // Establece el tamaño del componente.
                        .background( // Aplica el fondo indicado.

                            color = MaterialTheme.colorScheme
                                .primaryContainer,

                            shape = RoundedCornerShape(20.dp) // Define la forma del componente.
                        ),

                    contentAlignment = Alignment.Center // Alinea el contenido dentro del contenedor.

                ) {

                    Icon(

                        imageVector = Icons.Default.AddPhotoAlternate, // Icono vectorial que se muestra.

                        contentDescription = null, // Icono decorativo sin descripción independiente.

                        modifier = Modifier.size(36.dp), // Establece el tamaño del componente.

                        tint = MaterialTheme.colorScheme // Aplica un color al icono.
                            .onPrimaryContainer
                    )
                }

                Text(

                    text = stringResource(R.string.sin_fotografia),

                    style = MaterialTheme.typography.bodyMedium, // Aplica el estilo tipográfico del tema.

                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// Crea un archivo temporal para almacenar una fotografía.
fun crearArchivoFotografia(contexto: Context): Uri { // Recibe el contexto y devuelve la URI del archivo temporal.

    // Directorio temporal de fotografías.
    val directorio = File(
        contexto.cacheDir,
        "fotografias"
    )

    // Creamos el directorio si no existe.
    if (!directorio.exists()) {
        directorio.mkdirs()
    }

    // Creamos un archivo temporal con un nombre único.
    val archivo = File.createTempFile(
        "foto_",
        ".jpg",
        directorio
    )

    // Generamos una URI segura para compartir el archivo.
    return FileProvider.getUriForFile(
        contexto,
        "${contexto.packageName}.fileprovider",
        archivo
    )
}

/**
 * Carga una fotografía mostrando un indicador de carga
 * y un mensaje de error si no se puede visualizar.
 */
@Composable // Permite utilizar la función dentro de la composición de Compose.
fun FotografiaSegura(

    fotografia: String, // Referencia de la fotografía.

    modifier: Modifier = Modifier, // Modificador que permite personalizar el componente.

    contentScale: ContentScale = ContentScale.Crop // Modo de ajuste de la imagen.

) {

    SubcomposeAsyncImage(

        model = fotografia, // Referencia que Coil utiliza para cargar la imagen.

        contentDescription = stringResource( // Descripción de accesibilidad del elemento.
            R.string.fotografia_incidencia
        ),

        contentScale = contentScale, // Modo de ajuste de la fotografía al contenedor.

        modifier = modifier, // Configura las propiedades del componente.

        loading = { // Contenido visible mientras se carga la imagen.

            Box(

                modifier = Modifier.fillMaxSize(), // Ocupa todo el espacio disponible.

                contentAlignment = Alignment.Center // Alinea el contenido dentro del contenedor.

            ) {

                CircularProgressIndicator()
            }
        },

        error = {

            Box(

                modifier = Modifier.fillMaxSize(), // Ocupa todo el espacio disponible.

                contentAlignment = Alignment.Center // Alinea el contenido dentro del contenedor.

            ) {

                Text(

                    text = stringResource(
                        R.string.error_fotografia
                    ),

                    color = MaterialTheme.colorScheme.error,

                    modifier = Modifier.padding(12.dp) // Añade espacio interior o exterior según el orden de los modificadores.
                )
            }
        }
    )
}

/**
 * Obtiene el mensaje traducido de un error de validación.
 */
@Composable // Permite utilizar la función dentro de la composición de Compose.
fun obtenerMensajeError(
    error: ErrorValidacion // Error de validación que se desea traducir.
): String {

    return stringResource(
        error.mensajeRes,
        *error.argumentos.toTypedArray()
    )
}
/**
 * Barra superior del formulario de incidencias.
 */
@OptIn(ExperimentalMaterial3Api::class) // Autoriza el uso de la API experimental indicada.
@Composable // Permite utilizar la función dentro de la composición de Compose.
fun BarraSuperiorFormulario(
    modoEdicion: Boolean, // Indica si se está editando una incidencia existente.
    guardando: Boolean, // Indica si hay una operación de guardado en curso.
    onVolver: () -> Unit // Acción ejecutada al pulsar el botón de retroceso.
) {

    TopAppBar(

        title = {

            Column {

                Text(
                    text = stringResource(
                        if (modoEdicion) {
                            R.string.editar_incidencia
                        } else {
                            R.string.nueva_incidencia
                        }
                    ),

                    style = MaterialTheme.typography.titleLarge // Aplica el estilo tipográfico del tema.
                )

                Text(
                    text = stringResource(R.string.app_name),

                    style = MaterialTheme.typography.bodySmall // Aplica el estilo tipográfico del tema.
                )
            }
        },

        navigationIcon = {

            IconButton(
                onClick = onVolver, // Acción ejecutada al pulsar el componente.
                enabled = !guardando // Controla si se permite interactuar con el componente.
            ) {

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack, // Icono vectorial que se muestra.

                    contentDescription = stringResource( // Descripción de accesibilidad del elemento.
                        R.string.volver
                    )
                )
            }
        },

        colors = TopAppBarDefaults.topAppBarColors(

            containerColor = MaterialTheme.colorScheme.primary, // Define el color de fondo del contenedor.

            titleContentColor = MaterialTheme.colorScheme.onPrimary, // Color del título de la barra superior.

            navigationIconContentColor = // Color del icono de navegación.
                MaterialTheme.colorScheme.onPrimary
        )
    )
}
/**
 * Contenedor reutilizable para las secciones del formulario.
 */
@Composable // Permite utilizar la función dentro de la composición de Compose.
fun SeccionFormulario(
    titulo: String, // Título de la sección.
    icono: ImageVector, // Icono vectorial que acompaña al contenido.
    contenido: @Composable () -> Unit // Contenido composable de la sección.
) {

    Card(

        modifier = Modifier.fillMaxWidth(), // Ocupa todo el ancho disponible.

        shape = RoundedCornerShape(20.dp), // Define la forma del componente.

        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface // Define el color de fondo del contenedor.
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp // Establece la elevación de la tarjeta.
        )

    ) {

        Column(

            modifier = Modifier.padding(16.dp), // Añade espacio interior o exterior según el orden de los modificadores.

            verticalArrangement = Arrangement.spacedBy(12.dp) // Define la distribución vertical de los elementos.

        ) {

            // Encabezado de la sección.
            Row(

                verticalAlignment = Alignment.CenterVertically, // Alinea verticalmente los elementos.

                horizontalArrangement = Arrangement.spacedBy(12.dp) // Define la distribución horizontal de los elementos.

            ) {

                Box(

                    modifier = Modifier // Inicia la cadena de modificadores del componente.
                        .size(40.dp) // Establece el tamaño del componente.
                        .background( // Aplica el fondo indicado.
                            color = MaterialTheme.colorScheme
                                .primaryContainer,

                            shape = RoundedCornerShape(12.dp) // Define la forma del componente.
                        ),

                    contentAlignment = Alignment.Center // Alinea el contenido dentro del contenedor.

                ) {

                    Icon(

                        imageVector = icono, // Icono vectorial que se muestra.

                        contentDescription = null, // Icono decorativo sin descripción independiente.

                        tint = MaterialTheme.colorScheme // Aplica un color al icono.
                            .onPrimaryContainer
                    )
                }

                Text(

                    text = titulo,

                    style = MaterialTheme.typography.titleMedium // Aplica el estilo tipográfico del tema.
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outline
                    .copy(alpha = 0.25f)
            )

            // Componentes propios de cada sección.
            contenido()
        }
    }
}
/**
 * Opción seleccionable para la prioridad y el estado.
 */
@Composable // Permite utilizar la función dentro de la composición de Compose.
fun OpcionFormulario(
    texto: String, // Texto visible de la opción.
    icono: ImageVector, // Icono vectorial que acompaña al contenido.
    color: Color, // Color asociado a la opción.
    seleccionado: Boolean, // Indica si la opción está seleccionada.
    onSeleccionar: () -> Unit, // Acción ejecutada al seleccionar la opción.
    modifier: Modifier = Modifier, // Modificador que permite personalizar el componente.
    habilitado: Boolean = true // Indica si se permite interactuar con la opción.
) {

    Surface(

        modifier = modifier.selectable( // Configura las propiedades del componente.
            selected = seleccionado, // Indica si la opción está seleccionada.
            enabled = habilitado, // Controla si se permite interactuar con el componente.
            role = Role.RadioButton, // Identifica la opción como botón de selección para accesibilidad.
            onClick = onSeleccionar // Acción ejecutada al pulsar el componente.
        ),

        shape = RoundedCornerShape(14.dp), // Define la forma del componente.

        color = if (seleccionado) {

            color.copy(alpha = 0.12f)

        } else {

            MaterialTheme.colorScheme.surface
        },

        border = BorderStroke(

            width = if (seleccionado) 2.dp else 1.dp,

            color = if (seleccionado) {

                color

            } else {

                MaterialTheme.colorScheme.outline
            }
        )

    ) {

        Row(

            modifier = Modifier // Inicia la cadena de modificadores del componente.
                .heightIn(min = 56.dp) // Establece el límite de altura indicado.
                .padding(12.dp), // Añade espacio interior o exterior según el orden de los modificadores.

            verticalAlignment = Alignment.CenterVertically, // Alinea verticalmente los elementos.

            horizontalArrangement = Arrangement.spacedBy(8.dp) // Define la distribución horizontal de los elementos.

        ) {

            Icon(
                imageVector = icono, // Icono vectorial que se muestra.
                contentDescription = null, // Icono decorativo sin descripción independiente.
                tint = color // Aplica un color al icono.
            )

            Text(

                text = texto,

                modifier = Modifier.weight(1f), // Distribuye el espacio restante según el peso indicado.

                style = MaterialTheme.typography.labelLarge, // Aplica el estilo tipográfico del tema.

                color = color
            )

            Icon(

                imageVector = if (seleccionado) { // Icono vectorial que se muestra.

                    Icons.Default.CheckCircle

                } else {

                    Icons.Default.RadioButtonUnchecked
                },

                contentDescription = null, // Icono decorativo sin descripción independiente.

                modifier = Modifier.size(20.dp), // Establece el tamaño del componente.

                tint = if (seleccionado) { // Aplica un color al icono.

                    color

                } else {

                    MaterialTheme.colorScheme.outline
                }
            )
        }
    }
}

/**
 * Muestra un dato individual de geolocalización.
 */
@Composable // Permite utilizar la función dentro de la composición de Compose.
fun DatoUbicacion(
    icono: ImageVector, // Icono vectorial que acompaña al contenido.
    etiqueta: String, // Nombre del dato mostrado.
    valor: String // Valor formateado del dato.
) {

    Row(
        modifier = Modifier.fillMaxWidth(), // Ocupa todo el ancho disponible.

        verticalAlignment = Alignment.CenterVertically, // Alinea verticalmente los elementos.

        horizontalArrangement = Arrangement.spacedBy(12.dp) // Define la distribución horizontal de los elementos.
    ) {

        Icon(
            imageVector = icono, // Icono vectorial que se muestra.

            contentDescription = null, // Icono decorativo sin descripción independiente.

            tint = MaterialTheme.colorScheme.primary, // Aplica un color al icono.

            modifier = Modifier.size(20.dp) // Establece el tamaño del componente.
        )

        Text(
            text = etiqueta,

            modifier = Modifier.weight(1f), // Distribuye el espacio restante según el peso indicado.

            style = MaterialTheme.typography.bodyMedium, // Aplica el estilo tipográfico del tema.

            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = valor,

            style = MaterialTheme.typography.bodyMedium, // Aplica el estilo tipográfico del tema.

            fontWeight = FontWeight.Medium, // Establece el grosor del texto.

            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * Muestra los datos de geolocalización de la incidencia.
 */
@Composable // Permite utilizar la función dentro de la composición de Compose.
fun VistaUbicacion(
    latitud: Double?, // Latitud en grados; puede ser nula.
    longitud: Double?, // Longitud en grados; puede ser nula.
    altitud: Double?, // Altitud en metros; puede ser nula.
    precision: Float?, // Precisión horizontal en metros; puede ser nula.
    fechaUbicacion: Long? // Instante de obtención de la ubicación en milisegundos; puede ser nulo.
) {

    val noDisponible = stringResource( // Texto traducido para datos de ubicación ausentes.
        R.string.dato_no_disponible
    )

    val idioma = LocalConfiguration.current.locales[0] // Configuración regional principal del dispositivo.

    if (latitud == null || longitud == null) {

        Column(
            modifier = Modifier // Inicia la cadena de modificadores del componente.
                .fillMaxWidth() // Ocupa todo el ancho disponible.
                .clip(RoundedCornerShape(16.dp)) // Recorta el contenido con la forma indicada.
                .background( // Aplica el fondo indicado.
                    MaterialTheme.colorScheme.background
                )
                .padding(24.dp), // Añade espacio interior o exterior según el orden de los modificadores.

            horizontalAlignment = Alignment.CenterHorizontally, // Alinea horizontalmente los elementos.

            verticalArrangement = Arrangement.spacedBy(8.dp) // Define la distribución vertical de los elementos.
        ) {

            Icon(
                imageVector = Icons.Default.LocationOff, // Icono vectorial que se muestra.
                contentDescription = null, // Icono decorativo sin descripción independiente.
                modifier = Modifier.size(48.dp), // Establece el tamaño del componente.
                tint = MaterialTheme.colorScheme.onSurfaceVariant // Aplica un color al icono.
            )

            Text(
                text = stringResource(R.string.sin_ubicacion),
                fontWeight = FontWeight.Medium // Establece el grosor del texto.
            )

            Text(
                text = stringResource(
                    R.string.descripcion_sin_ubicacion
                ),
                style = MaterialTheme.typography.bodySmall, // Aplica el estilo tipográfico del tema.
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center // Establece la alineación del texto.
            )
        }

    } else {

        Column(
            modifier = Modifier.fillMaxWidth(), // Ocupa todo el ancho disponible.
            verticalArrangement = Arrangement.spacedBy(12.dp) // Define la distribución vertical de los elementos.
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically, // Alinea verticalmente los elementos.
                horizontalArrangement = Arrangement.spacedBy(8.dp) // Define la distribución horizontal de los elementos.
            ) {

                Icon(
                    imageVector = Icons.Default.CheckCircle, // Icono vectorial que se muestra.
                    contentDescription = null, // Icono decorativo sin descripción independiente.
                    tint = obtenerColorEstado(Estado.RESUELTA.name) // Aplica un color al icono.
                )

                Text(
                    text = stringResource(
                        R.string.ubicacion_registrada
                    ),
                    fontWeight = FontWeight.Medium, // Establece el grosor del texto.
                    color = obtenerColorEstado(Estado.RESUELTA.name)
                )
            }

            HorizontalDivider()

            DatoUbicacion(
                icono = Icons.Default.LocationOn,
                etiqueta = stringResource(R.string.latitud),
                valor = stringResource(
                    R.string.formato_coordenada,
                    latitud
                )
            )

            DatoUbicacion(
                icono = Icons.Default.Public,
                etiqueta = stringResource(R.string.longitud),
                valor = stringResource(
                    R.string.formato_coordenada,
                    longitud
                )
            )

            DatoUbicacion(
                icono = Icons.Default.Terrain,
                etiqueta = stringResource(R.string.altitud),
                valor = if (altitud != null) {
                    stringResource(
                        R.string.formato_altitud,
                        altitud
                    )
                } else {
                    noDisponible
                }
            )

            DatoUbicacion(
                icono = Icons.Default.GpsFixed,
                etiqueta = stringResource(
                    R.string.precision_horizontal
                ),
                valor = if (precision != null) {
                    stringResource(
                        R.string.formato_precision,
                        precision
                    )
                } else {
                    noDisponible
                }
            )

            DatoUbicacion(
                icono = Icons.Default.CalendarToday,
                etiqueta = stringResource(R.string.fecha_ubicacion),
                valor = if (fechaUbicacion != null) {

                    DateFormat.getDateTimeInstance(
                        DateFormat.SHORT,
                        DateFormat.SHORT,
                        idioma
                    ).format(Date(fechaUbicacion))

                } else {
                    noDisponible
                }
            )
        }
    }
}

/**
 * Informa al usuario sobre la posibilidad de
 * cambiar la prioridad mediante el acelerómetro.
 */
@Composable // Permite utilizar la función dentro de la composición de Compose.
fun AvisoAcelerometro(
    activo: Boolean // Indica si la escucha del acelerómetro está activa.
) {

    Surface(

        modifier = Modifier.fillMaxWidth(), // Ocupa todo el ancho disponible.

        shape = RoundedCornerShape(12.dp), // Define la forma del componente.

        color = MaterialTheme
            .colorScheme.primaryContainer
            .copy(alpha = 0.4f)

    ) {

        Row(

            modifier = Modifier.padding(12.dp), // Añade espacio interior o exterior según el orden de los modificadores.

            verticalAlignment = Alignment.CenterVertically, // Alinea verticalmente los elementos.

            horizontalArrangement = Arrangement.spacedBy(12.dp) // Define la distribución horizontal de los elementos.

        ) {

            Icon(

                imageVector = Icons.Default.Vibration, // Icono vectorial que se muestra.

                contentDescription = null, // Icono decorativo sin descripción independiente.

                tint = MaterialTheme.colorScheme.primary, // Aplica un color al icono.

                modifier = Modifier.size(24.dp) // Establece el tamaño del componente.
            )

            Text(

                text = if (activo) {

                    stringResource(
                        R.string.agitar_cambiar_prioridad
                    )

                } else {

                    stringResource(
                        R.string.acelerometro_no_disponible
                    )
                },

                style = MaterialTheme.typography.bodySmall, // Aplica el estilo tipográfico del tema.

                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}