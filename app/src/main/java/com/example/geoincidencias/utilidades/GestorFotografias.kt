package com.example.geoincidencias.utilidades // Paquete que contiene las funcionalidades auxiliares de la aplicación.

import android.content.Context // Permite acceder al almacenamiento, los recursos y los servicios de Android.
import android.net.Uri // Permite representar y gestionar referencias a archivos y contenidos.
import java.io.File // Permite crear, consultar y eliminar archivos y directorios.
import java.io.IOException // Excepción utilizada para indicar errores relacionados con la entrada y salida de datos.
import kotlinx.coroutines.Dispatchers // Proporciona diferentes contextos de ejecución para las corrutinas.
import kotlinx.coroutines.withContext // Permite cambiar temporalmente el contexto de ejecución de una corrutina.

// ==========================================
// GESTOR DE FOTOGRAFÍAS
// ==========================================

/**
 * Gestiona el almacenamiento privado de fotografías.
 *
 * Permite copiar fotografías procedentes de la cámara
 * o de la galería al almacenamiento privado de la aplicación.
 *
 * También permite eliminar fotografías permanentes
 * y archivos temporales que ya no sean necesarios.
 *
 * Las operaciones de entrada y salida se realizan
 * mediante corrutinas para evitar bloquear la interfaz.
 */
object GestorFotografias { // Objeto Singleton que centraliza las operaciones relacionadas con las fotografías.

    // ==========================================
    // ALMACENAMIENTO PERMANENTE
    // ==========================================

    /**
     * Copia una fotografía al almacenamiento permanente
     * y devuelve la URI del archivo guardado.
     *
     * Genera un archivo con un nombre único para evitar
     * sobrescribir otras fotografías almacenadas.
     *
     * Si se produce un error durante la copia,
     * intenta eliminar el archivo generado y propaga
     * la excepción al componente que llamó a la función.
     */
    suspend fun guardarFotografia( // Función suspendida encargada de almacenar una fotografía.

        contexto: Context, // Parámetro que permite acceder al almacenamiento privado y al ContentResolver.

        referencia: String // Parámetro que contiene la URI original de la fotografía en formato String.

    ): String = withContext(Dispatchers.IO) { // Ejecuta las operaciones de entrada y salida en un contexto apropiado para trabajar con archivos.

        // ==========================================
        // PREPARACIÓN DEL DIRECTORIO
        // ==========================================

        // Convertimos la referencia en una URI.
        val uri = Uri.parse(referencia) // Variable local que contiene la referencia original convertida en un objeto Uri.

        // Directorio permanente de fotografías.
        val directorio = File( // Variable local que representa el directorio donde guardaremos las fotografías.

            contexto.filesDir, // Directorio de almacenamiento interno y privado de la aplicación.

            "fotografias" // Nombre del subdirectorio destinado a almacenar las fotografías.
        )

        // Creamos el directorio si no existe.
        if (!directorio.exists()) { // Comprueba si el directorio todavía no ha sido creado.

            directorio.mkdirs() // Intenta crear el directorio y los directorios superiores que sean necesarios.
        }

        // ==========================================
        // CREACIÓN DEL ARCHIVO
        // ==========================================

        // Creamos un archivo con un nombre único.
        val archivo = File.createTempFile( // Variable local que representa el nuevo archivo donde copiaremos la fotografía.

            "foto_", // Prefijo que tendrán los nombres de las fotografías.

            ".img", // Extensión utilizada para almacenar el contenido de la imagen.

            directorio // Directorio en el que se creará el archivo.
        )

        // ==========================================
        // COPIA DE LA FOTOGRAFÍA
        // ==========================================

        try { // Intenta copiar la fotografía y permite gestionar posibles excepciones.

            // Abrimos la fotografía original.
            val entrada = contexto.contentResolver // Variable local que almacena el flujo de entrada de la fotografía.

                .openInputStream(uri) // Abre un flujo de lectura utilizando la URI original.

                ?: throw IOException( // Si no podemos abrir el flujo, lanzamos una excepción.

                    "No se pudo abrir la fotografía" // Mensaje que describe el motivo del error.
                )

            // Copiamos el contenido al nuevo archivo.
            entrada.use { input -> // Utiliza el flujo de entrada y garantiza su cierre al finalizar el bloque.

                archivo.outputStream().use { output -> // Abre el flujo de escritura del archivo y garantiza su cierre al finalizar.

                    input.copyTo(output) // Copia los bytes de la fotografía original al nuevo archivo.
                }
            }

            // ==========================================
            // COMPROBACIÓN DEL ARCHIVO
            // ==========================================

            // Comprobamos que el archivo no esté vacío.
            if (archivo.length() == 0L) { // Comprueba si el tamaño del archivo es de cero bytes.

                throw IOException("La fotografía está vacía") // Lanza una excepción si no se ha almacenado ningún contenido.
            }

            // Devolvemos la referencia permanente.
            Uri.fromFile(archivo).toString() // Convierte el archivo guardado en una URI de tipo file y devuelve su representación como String.

        } catch (e: Exception) { // Captura las excepciones producidas dentro del bloque try.

            // Eliminamos el archivo si falla la copia.
            archivo.delete() // Intenta eliminar el archivo incompleto para evitar ocupar almacenamiento innecesariamente.

            throw e // Vuelve a lanzar la excepción para que pueda gestionarse desde el componente que llamó a la función.
        }
    }

    // ==========================================
    // ELIMINACIÓN DE FOTOGRAFÍAS PERMANENTES
    // ==========================================

    /**
     * Elimina una fotografía del almacenamiento permanente.
     *
     * Comprueba que la referencia sea válida y que el archivo
     * pertenezca al directorio privado de fotografías.
     *
     * De esta manera, evita eliminar archivos que no
     * pertenecen al directorio destinado a las incidencias.
     *
     * Devuelve true si el archivo se elimina correctamente
     * o false si la referencia no es válida o no se elimina.
     */
    suspend fun eliminarFotografia( // Función suspendida encargada de eliminar una fotografía permanente.

        contexto: Context, // Parámetro necesario para acceder al almacenamiento privado de la aplicación.

        referencia: String? // Referencia anulable de la fotografía que queremos eliminar.

    ): Boolean = withContext(Dispatchers.IO) { // Ejecuta la eliminación en el contexto de entrada y salida.

        // ==========================================
        // VALIDACIÓN DE LA REFERENCIA
        // ==========================================

        if (referencia == null) { // Comprueba si existe una referencia a una fotografía.

            return@withContext false // Finaliza el bloque withContext devolviendo false si no existe ninguna referencia.
        }

        val uri = Uri.parse(referencia) // Variable local que contiene la referencia convertida en una URI.

        if (uri.scheme != "file") { // Comprueba que la URI corresponda a un archivo local.

            return@withContext false // Evita eliminar referencias de otros tipos, como contenidos de la galería.
        }

        val ruta = uri.path // Variable local que contiene la ruta del archivo en el sistema de almacenamiento.

            ?: return@withContext false // Finaliza la operación si la URI no contiene ninguna ruta.

        // ==========================================
        // COMPROBACIÓN DE SEGURIDAD
        // ==========================================

        val archivo = File(ruta).canonicalFile // Obtiene la ruta canónica del archivo, resolviendo elementos como ".." y enlaces simbólicos.

        val directorio = File( // Variable local que representa el directorio permitido para la eliminación.

            contexto.filesDir, // Directorio privado de almacenamiento de la aplicación.

            "fotografias" // Subdirectorio que contiene las fotografías permanentes.

        ).canonicalFile // Obtiene la ruta canónica del directorio para poder compararla correctamente.

        // Solo permitimos eliminar archivos de nuestro directorio.
        if (archivo.parentFile == directorio) { // Comprueba que el directorio padre del archivo coincida con el directorio permitido.

            archivo.delete() // Intenta eliminar el archivo y devuelve true si se ha eliminado correctamente.

        } else {

            false // Devuelve false si el archivo no pertenece al directorio permitido.
        }
    }

    // ==========================================
    // ELIMINACIÓN DE FOTOGRAFÍAS TEMPORALES
    // ==========================================

    /**
     * Elimina una fotografía temporal capturada por la cámara.
     *
     * Comprueba que la URI pertenezca al FileProvider
     * de nuestra aplicación y al directorio temporal
     * destinado a las fotografías de la cámara.
     *
     * Evita eliminar fotografías originales de la galería
     * u otros contenidos ajenos a dicho directorio.
     */
    suspend fun eliminarFotografiaTemporal( // Función suspendida encargada de eliminar fotografías temporales.

        contexto: Context, // Parámetro que permite acceder al ContentResolver y al nombre del paquete.

        referencia: String? // Referencia anulable de la fotografía temporal que queremos eliminar.

    ): Boolean = withContext(Dispatchers.IO) { // Ejecuta la operación de eliminación en el contexto de entrada y salida.

        // ==========================================
        // VALIDACIÓN DE LA REFERENCIA
        // ==========================================

        if (referencia == null) { // Comprueba si existe una referencia a una fotografía temporal.

            return@withContext false // Finaliza la operación si no existe ninguna referencia.
        }

        val uri = Uri.parse(referencia) // Variable local que contiene la referencia convertida en una URI.

        // ==========================================
        // VALIDACIÓN DEL FILEPROVIDER
        // ==========================================

        // Comprobamos que pertenece a nuestro FileProvider.
        if (
            uri.scheme != "content" || // Comprueba si la URI utiliza un esquema diferente a content.

            uri.authority != "${contexto.packageName}.fileprovider" // Comprueba si la autoridad de la URI es diferente a la de nuestro FileProvider.
        ) {

            return@withContext false // Finaliza la operación si alguna de las condiciones anteriores se cumple.
        }

        // ==========================================
        // VALIDACIÓN DEL DIRECTORIO TEMPORAL
        // ==========================================

        // Comprobamos que pertenece al directorio temporal.
        if (
            uri.pathSegments.size != 2 || // Comprueba que la URI tenga exactamente dos segmentos en su ruta.

            uri.pathSegments.firstOrNull() != "fotografias_temporales" // Comprueba que el primer segmento corresponda al nombre configurado en FileProvider.
        ) {

            return@withContext false // Evita eliminar contenidos que no pertenezcan a la ruta temporal esperada.
        }

        // ==========================================
        // ELIMINACIÓN DEL ARCHIVO TEMPORAL
        // ==========================================

        // Eliminamos el archivo temporal.
        contexto.contentResolver.delete( // Solicita al proveedor de contenido que elimine el archivo asociado a la URI.

            uri, // URI de la fotografía temporal que queremos eliminar.

            null, // No se proporciona ninguna condición de selección adicional.

            null // No se proporcionan argumentos para una condición de selección.

        ) > 0 // Devuelve true si el proveedor informa de que se ha eliminado al menos un elemento.
    }
}