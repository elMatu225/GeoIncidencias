package com.example.geoincidencias.datos // Paquete encargado del acceso y almacenamiento de datos.

import android.content.Context // Permite acceder al contexto y a los recursos de Android.
import androidx.room.Database // Permite declarar una clase como base de datos de Room.
import androidx.room.Room // Proporciona las herramientas necesarias para construir la base de datos.
import androidx.room.RoomDatabase // Clase base de la que heredan las bases de datos de Room.
import androidx.room.migration.Migration // Permite realizar migraciones entre diferentes versiones de la base de datos.
import androidx.sqlite.db.SupportSQLiteDatabase // Permite acceder a SQLite y ejecutar instrucciones SQL directamente.
import com.example.geoincidencias.modelo.Incidencia // Importa la entidad que representa la tabla de incidencias.

// ==========================================
// CONFIGURACIÓN DE LA BASE DE DATOS
// ==========================================

/**
 * Base de datos local de GeoIncidencias.
 *
 * Se encarga de configurar Room, proporcionar acceso
 * al DAO de incidencias y gestionar las migraciones.
 *
 * Utiliza el patrón Singleton para garantizar que
 * exista una única instancia de la base de datos
 * dentro del proceso de la aplicación.
 */
@Database( // Anotación que identifica esta clase como una base de datos de Room.
    entities = [Incidencia::class], // Entidades que representan las tablas de la base de datos.
    version = 2, // Versión actual de la estructura de la base de datos.
    exportSchema = false // Desactiva la exportación del esquema de la base de datos a archivos JSON.
)
abstract class AppDatabase : RoomDatabase() { // Clase abstracta que hereda las funcionalidades de RoomDatabase.

    // ==========================================
    // ACCESO AL DAO
    // ==========================================

    /**
     * Proporciona acceso al DAO de incidencias.
     *
     * Room genera automáticamente la implementación
     * de esta función, permitiendo realizar operaciones
     * de inserción, consulta, actualización y eliminación.
     */
    abstract fun incidenciaDao(): IncidenciaDao

    // Objeto asociado a la clase que permite acceder a sus
    // propiedades y funciones sin crear previamente una instancia.
    companion object {

        // ==========================================
        // INSTANCIA ÚNICA DE LA BASE DE DATOS
        // ==========================================

        // Garantiza que los cambios realizados sobre INSTANCE
        // sean visibles para los diferentes hilos de ejecución.
        @Volatile
        private var INSTANCE: AppDatabase? = null // Variable privada del companion object que almacena la instancia única. Inicialmente es nula porque todavía no se ha creado la base de datos.

        // ==========================================
        // MIGRACIONES
        // ==========================================

        /**
         * Define la migración de la versión 1 a la versión 2.
         *
         * Permite añadir los nuevos campos de geolocalización
         * sin eliminar las incidencias almacenadas anteriormente.
         *
         * Las nuevas columnas admiten valores nulos, por lo que
         * las incidencias antiguas pueden seguir existiendo
         * aunque no dispongan de información de ubicación.
         */
        private val MIGRATION_1_2 = object : Migration(1, 2) { // Constante de referencia que contiene la migración desde la versión 1 hasta la versión 2.

            /**
             * Ejecuta las modificaciones necesarias sobre
             * la estructura de la base de datos.
             *
             * Room llama automáticamente a esta función
             * cuando detecta que debe actualizar la versión.
             */
            override fun migrate(
                db: SupportSQLiteDatabase // Parámetro que representa la base de datos SQLite sobre la que ejecutaremos las instrucciones SQL.
            ) {

                // Añadimos los campos de geolocalización.

                // Añade una columna de tipo REAL para almacenar
                // la latitud de la ubicación de la incidencia.
                db.execSQL(
                    "ALTER TABLE incidencias ADD COLUMN latitud REAL"
                )

                // Añade una columna de tipo REAL para almacenar
                // la longitud de la ubicación de la incidencia.
                db.execSQL(
                    "ALTER TABLE incidencias ADD COLUMN longitud REAL"
                )

                // Añade una columna de tipo REAL para almacenar
                // la altitud de la ubicación en metros.
                db.execSQL(
                    "ALTER TABLE incidencias ADD COLUMN altitud REAL"
                )

                // Añade una columna de tipo REAL para almacenar
                // la precisión horizontal de la ubicación en metros.
                db.execSQL(
                    "ALTER TABLE incidencias ADD COLUMN precision REAL"
                )

                // Añade una columna de tipo INTEGER para almacenar
                // la fecha y hora de obtención de la ubicación
                // en milisegundos desde el 1 de enero de 1970 (UTC).
                db.execSQL(
                    "ALTER TABLE incidencias ADD COLUMN fechaUbicacion INTEGER"
                )
            }
        }

        // ==========================================
        // OBTENCIÓN DE LA BASE DE DATOS
        // ==========================================

        /**
         * Obtiene la instancia única de la base de datos.
         *
         * Si la base de datos ya ha sido creada, devuelve
         * la instancia existente. En caso contrario, crea
         * una nueva instancia y la almacena para reutilizarla.
         *
         * Utiliza un bloque synchronized para evitar que
         * varios hilos creen diferentes instancias al mismo tiempo.
         *
         * @param context Contexto de Android necesario para crear la base de datos.
         * @return Instancia de la base de datos AppDatabase.
         */
        fun obtenerBaseDatos(
            context: Context // Parámetro que proporciona acceso al contexto de Android.
        ): AppDatabase { // Devuelve una instancia no nula de AppDatabase.

            // El operador Elvis (?:) devuelve INSTANCE si no es nula.
            // Si es nula, ejecuta el bloque synchronized.
            return INSTANCE ?: synchronized(this) { // Permite que solamente un hilo ejecute este bloque a la vez.

                // Comprobamos nuevamente INSTANCE por si otro hilo
                // ha creado la base de datos mientras esperábamos
                // para acceder al bloque synchronized.
                INSTANCE ?: Room.databaseBuilder( // Construye una nueva instancia de la base de datos si todavía no existe.

                    context.applicationContext, // Utiliza el contexto general de la aplicación para evitar mantener referencias innecesarias a una Activity.

                    AppDatabase::class.java, // Indica la clase que contiene la configuración de la base de datos.

                    "geoincidencias_db" // Nombre del archivo de la base de datos local.
                )
                    // Registramos las migraciones disponibles.
                    .addMigrations(MIGRATION_1_2) // Permite actualizar la base de datos de la versión 1 a la versión 2 sin perder los registros existentes.

                    .build() // Finaliza la configuración y construye la instancia de la base de datos.

                    .also { // Ejecuta un bloque de código sobre la instancia creada y devuelve esa misma instancia.

                        // Guardamos la instancia creada.
                        INSTANCE = it // Asigna la instancia recién construida a la variable INSTANCE. La variable implícita it representa dicha instancia.
                    }
            }
        }
    }
}