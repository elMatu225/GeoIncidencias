package com.example.geoincidencias.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Esquema de colores para el tema claro.
private val LightColorScheme = lightColorScheme(

    primary = AzulPrincipal,
    onPrimary = Color.White,

    secondary = AzulSecundario,
    onSecondary = Color.Black,

    primaryContainer = AzulSuave,
    onPrimaryContainer = AzulPrincipal,

    background = FondoClaro,
    onBackground = TextoPrincipal,

    surface = SuperficieClara,
    onSurface = TextoPrincipal,

    surfaceVariant = AzulSuave,
    onSurfaceVariant = TextoSecundario,

    outline = BordeClaro,

    error = RojoUrgente,
    onError = Color.White
)

// Esquema de colores para el tema oscuro.
private val DarkColorScheme = darkColorScheme(

    primary = AzulPrincipalOscuro,
    onPrimary = AzulPrincipal,

    secondary = AzulSecundarioOscuro,
    onSecondary = FondoOscuro,

    primaryContainer = AzulSuaveOscuro,
    onPrimaryContainer = TextoPrincipalOscuro,

    background = FondoOscuro,
    onBackground = TextoPrincipalOscuro,

    surface = SuperficieOscura,
    onSurface = TextoPrincipalOscuro,

    surfaceVariant = AzulSuaveOscuro,
    onSurfaceVariant = TextoSecundarioOscuro,

    outline = BordeOscuro,

    error = RojoUrgenteOscuro,
    onError = FondoOscuro
)

/**
 * Tema general de GeoIncidencias.
 */
@Composable
fun GeoIncidenciasTheme(

    darkTheme: Boolean = isSystemInDarkTheme(),

    content: @Composable () -> Unit

) {

    // Seleccionamos el esquema de colores.
    val colorScheme = if (darkTheme) {

        DarkColorScheme

    } else {

        LightColorScheme
    }

    // Aplicamos el tema a toda la interfaz.
    MaterialTheme(

        colorScheme = colorScheme,

        typography = Typography,

        content = content
    )
}