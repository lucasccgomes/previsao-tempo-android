package br.com.ceuagora.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import br.com.ceuagora.app.domain.model.ThemePreference

private val LightColors = lightColorScheme(
    primary = SkyPrimaryLight,
    onPrimary = OnSkyPrimaryLight,
    primaryContainer = SkyPrimaryContainerLight,
    onPrimaryContainer = OnSkyPrimaryContainerLight,
    secondary = SkySecondaryLight,
    onSecondary = OnSkySecondaryLight,
    secondaryContainer = SkySecondaryContainerLight,
    onSecondaryContainer = OnSkySecondaryContainerLight,
    background = BackgroundLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    error = ErrorLight,
    onError = OnErrorLight
)

private val DarkColors = darkColorScheme(
    primary = SkyPrimaryDark,
    onPrimary = OnSkyPrimaryDark,
    primaryContainer = SkyPrimaryContainerDark,
    onPrimaryContainer = OnSkyPrimaryContainerDark,
    secondary = SkySecondaryDark,
    onSecondary = OnSkySecondaryDark,
    secondaryContainer = SkySecondaryContainerDark,
    onSecondaryContainer = OnSkySecondaryContainerDark,
    background = BackgroundDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    error = ErrorDark,
    onError = OnErrorDark
)

@Composable
fun CeuAgoraTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDark = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    MaterialTheme(
        colorScheme = if (useDark) DarkColors else LightColors,
        typography = CeuAgoraTypography,
        content = content
    )
}
