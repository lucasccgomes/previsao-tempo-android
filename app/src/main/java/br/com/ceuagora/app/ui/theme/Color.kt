package br.com.ceuagora.app.ui.theme

import androidx.compose.ui.graphics.Color
import br.com.ceuagora.app.domain.model.WeatherVisualType

// Paleta Claro ("Manhã Clara")
val SkyPrimaryLight = Color(0xFF155EEF)
val OnSkyPrimaryLight = Color(0xFFFFFFFF)
val SkyPrimaryContainerLight = Color(0xFFDCE7FF)
val OnSkyPrimaryContainerLight = Color(0xFF0A245C)

val SkySecondaryLight = Color(0xFF475467)
val OnSkySecondaryLight = Color(0xFFFFFFFF)
val SkySecondaryContainerLight = Color(0xFFE7EEF8)
val OnSkySecondaryContainerLight = Color(0xFF1D2939)

val BackgroundLight = Color(0xFFF4F7FB)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceVariantLight = Color(0xFFEBF0F7)
val OnSurfaceLight = Color(0xFF101828)
val OnSurfaceVariantLight = Color(0xFF475467)
val OutlineLight = Color(0xFFD0D5DD)

val ErrorLight = Color(0xFFD92D20)
val OnErrorLight = Color(0xFFFFFFFF)

// Paleta Escuro ("Noite Serena")
val SkyPrimaryDark = Color(0xFF84ADFF)
val OnSkyPrimaryDark = Color(0xFF082252)
val SkyPrimaryContainerDark = Color(0xFF19366E)
val OnSkyPrimaryContainerDark = Color(0xFFDCE7FF)

val SkySecondaryDark = Color(0xFF98A2B3)
val OnSkySecondaryDark = Color(0xFF101828)
val SkySecondaryContainerDark = Color(0xFF1D2939)
val OnSkySecondaryContainerDark = Color(0xFFE4E7EC)

val BackgroundDark = Color(0xFF0B1220)
val SurfaceDark = Color(0xFF121C2E)
val SurfaceVariantDark = Color(0xFF1B2942)
val OnSurfaceDark = Color(0xFFF2F4F7)
val OnSurfaceVariantDark = Color(0xFF98A2B3)
val OutlineDark = Color(0xFF2B3B58)

val ErrorDark = Color(0xFFF97066)
val OnErrorDark = Color(0xFF3E0805)

// Acentos climáticos
val SunGold = Color(0xFFFFC94D)
val RainBlue = Color(0xFF38BDF8)
val OfflineAmberBgLight = Color(0xFFFFF4D6)
val OfflineAmberTextLight = Color(0xFF7A4F01)
val OfflineAmberBgDark = Color(0xFF3B2B07)
val OfflineAmberTextDark = Color(0xFFFDE68A)

fun heroGradientColors(visualType: WeatherVisualType): List<Color> = when (visualType) {
    WeatherVisualType.CLEAR_DAY -> listOf(Color(0xFF1D6CE0), Color(0xFF2E90FA))
    WeatherVisualType.CLEAR_NIGHT -> listOf(Color(0xFF0F1E3E), Color(0xFF1F386B))
    WeatherVisualType.PARTLY_CLOUDY_DAY -> listOf(Color(0xFF2667C9), Color(0xFF4E8EE0))
    WeatherVisualType.PARTLY_CLOUDY_NIGHT -> listOf(Color(0xFF162442), Color(0xFF2A3F6E))
    WeatherVisualType.CLOUDY -> listOf(Color(0xFF3B4D68), Color(0xFF566B8A))
    WeatherVisualType.FOG -> listOf(Color(0xFF475569), Color(0xFF64748B))
    WeatherVisualType.DRIZZLE, WeatherVisualType.RAIN -> listOf(Color(0xFF1E3A5F), Color(0xFF2D5C8A))
    WeatherVisualType.HEAVY_RAIN, WeatherVisualType.STORM -> listOf(Color(0xFF1B233A), Color(0xFF33415C))
    WeatherVisualType.SNOW -> listOf(Color(0xFF3A608C), Color(0xFF6D93BD))
}
