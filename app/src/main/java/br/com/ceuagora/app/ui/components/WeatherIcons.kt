package br.com.ceuagora.app.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.FilterDrama
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.com.ceuagora.app.domain.model.WeatherVisualType
import br.com.ceuagora.app.ui.theme.RainBlue
import br.com.ceuagora.app.ui.theme.SunGold

@Composable
fun WeatherConditionIcon(
    visualType: WeatherVisualType,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    onHeroSurface: Boolean = false
) {
    val (vector, tint) = iconAndTintFor(visualType, onHeroSurface)
    Icon(
        imageVector = vector,
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.size(size)
    )
}

private fun iconAndTintFor(
    visualType: WeatherVisualType,
    onHeroSurface: Boolean
): Pair<ImageVector, Color> {
    val neutralCloud = if (onHeroSurface) Color.White else Color(0xFF667085)
    return when (visualType) {
        WeatherVisualType.CLEAR_DAY -> Icons.Rounded.WbSunny to SunGold
        WeatherVisualType.CLEAR_NIGHT -> Icons.Rounded.NightsStay to Color(0xFFE0ECFF)
        WeatherVisualType.PARTLY_CLOUDY_DAY -> Icons.Rounded.WbCloudy to if (onHeroSurface) SunGold else Color(0xFFF59E0B)
        WeatherVisualType.PARTLY_CLOUDY_NIGHT -> Icons.Rounded.NightsStay to neutralCloud
        WeatherVisualType.CLOUDY -> Icons.Rounded.Cloud to neutralCloud
        WeatherVisualType.FOG -> Icons.Rounded.FilterDrama to neutralCloud
        WeatherVisualType.DRIZZLE -> Icons.Rounded.Grain to RainBlue
        WeatherVisualType.RAIN -> Icons.Rounded.WaterDrop to RainBlue
        WeatherVisualType.HEAVY_RAIN -> Icons.Rounded.Umbrella to RainBlue
        WeatherVisualType.STORM -> Icons.Rounded.Thunderstorm to SunGold
        WeatherVisualType.SNOW -> Icons.Rounded.AcUnit to Color(0xFFBAE6FD)
    }
}
