package br.com.ceuagora.app.ui.components

import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.com.ceuagora.app.domain.model.DailyForecast
import br.com.ceuagora.app.domain.model.HourlyForecast
import br.com.ceuagora.app.domain.model.WeatherForecast
import br.com.ceuagora.app.ui.theme.OfflineAmberBgDark
import br.com.ceuagora.app.ui.theme.OfflineAmberBgLight
import br.com.ceuagora.app.ui.theme.OfflineAmberTextDark
import br.com.ceuagora.app.ui.theme.OfflineAmberTextLight
import br.com.ceuagora.app.ui.theme.RainBlue
import br.com.ceuagora.app.ui.theme.SunGold
import br.com.ceuagora.app.ui.theme.heroGradientColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun OfflineBanner(
    fetchedAtEpochMillis: Long,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val containerColor = if (isDark) OfflineAmberBgDark else OfflineAmberBgLight
    val contentColor = if (isDark) OfflineAmberTextDark else OfflineAmberTextLight
    val formattedTime = formatTimePt(fetchedAtEpochMillis)

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Modo offline · exibindo dados salvos às $formattedTime",
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun CurrentWeatherHeroCard(
    forecast: WeatherForecast,
    modifier: Modifier = Modifier
) {
    val current = forecast.current
    val today = forecast.daily.firstOrNull()
    val gradient = Brush.linearGradient(heroGradientColors(current.condition.visualType))

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(gradient)
            .padding(24.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${current.temperatureC.roundToInt()}°",
                        style = MaterialTheme.typography.displayLarge,
                        color = Color.White
                    )
                    Text(
                        text = current.condition.labelPt,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = current.condition.shortHintPt,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.86f)
                    )
                }
                WeatherConditionIcon(
                    visualType = current.condition.visualType,
                    contentDescription = current.condition.labelPt,
                    size = 76.dp,
                    onHeroSurface = true
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sensação ${current.apparentTemperatureC.roundToInt()}°",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White.copy(alpha = 0.92f)
                )
                if (today != null) {
                    Text(
                        text = "Máx. ${today.maxTempC.roundToInt()}°  ·  Mín. ${today.minTempC.roundToInt()}°",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
            }

            Text(
                text = "Atualizado às ${formatTimePt(forecast.fetchedAtEpochMillis)}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.72f)
            )
        }
    }
}

@Composable
fun WeatherMetricsGrid(
    forecast: WeatherForecast,
    modifier: Modifier = Modifier
) {
    val current = forecast.current
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            MetricCard(
                icon = Icons.Rounded.Umbrella,
                label = "Chuva",
                value = "${current.precipitationProbabilityPercent}%",
                detail = String.format(Locale.forLanguageTag("pt-BR"), "%.1f mm agora", current.precipitationMm),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                icon = Icons.Rounded.Opacity,
                label = "Umidade",
                value = "${current.humidityPercent}%",
                detail = when {
                    current.humidityPercent < 30 -> "Ar seco"
                    current.humidityPercent <= 70 -> "Confortável"
                    else -> "Ar úmido"
                },
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            MetricCard(
                icon = Icons.Rounded.Air,
                label = "Vento",
                value = "${current.windSpeedKmh.roundToInt()} km/h",
                detail = "Direção ${current.windCardinalPt}",
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                icon = Icons.Rounded.WbSunny,
                label = "Índice UV",
                value = String.format(Locale.forLanguageTag("pt-BR"), "%.1f", current.uvIndex),
                detail = current.uvLevel.labelPt,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MetricCard(
    icon: ImageVector,
    label: String,
    value: String,
    detail: String,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SunTimesCard(
    today: DailyForecast,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.WbTwilight,
                    contentDescription = null,
                    tint = SunGold,
                    modifier = Modifier.size(22.dp)
                )
                Column {
                    Text(
                        text = "Nascer do sol",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = today.sunriseTime,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Pôr do sol",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = today.sunsetTime,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun HourlyForecastSection(
    hourly: List<HourlyForecast>,
    modifier: Modifier = Modifier
) {
    if (hourly.isEmpty()) return
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "Próximas 24 horas",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(end = 4.dp)
        ) {
            items(hourly, key = { it.timeIso }) { item ->
                val isNow = item.hourLabel == "Agora"
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isNow) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.width(72.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp, horizontal = 8.dp)
                    ) {
                        Text(
                            text = item.hourLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isNow) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        WeatherConditionIcon(
                            visualType = item.condition.visualType,
                            contentDescription = item.condition.labelPt,
                            size = 26.dp
                        )
                        Text(
                            text = "${item.temperatureC.roundToInt()}°",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (item.precipitationProbabilityPercent > 0) {
                                "${item.precipitationProbabilityPercent}%"
                            } else {
                                "—"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (item.precipitationProbabilityPercent >= 30) {
                                RainBlue
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DailyForecastSection(
    daily: List<DailyForecast>,
    modifier: Modifier = Modifier
) {
    if (daily.isEmpty()) return
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "Próximos 7 dias",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(22.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                daily.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.dayLabelPt,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.width(74.dp)
                        )
                        WeatherConditionIcon(
                            visualType = item.condition.visualType,
                            contentDescription = item.condition.labelPt,
                            size = 24.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (item.precipitationProbabilityMax >= 10) {
                                "${item.precipitationProbabilityMax}%"
                            } else {
                                ""
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = RainBlue,
                            modifier = Modifier.width(38.dp)
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "${item.minTempC.roundToInt()}°",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(36.dp)
                        )
                        Text(
                            text = "${item.maxTempC.roundToInt()}°",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (index < daily.lastIndex) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AttributionFooter(
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val linkStyles = TextLinkStyles(
        style = SpanStyle(
            color = MaterialTheme.colorScheme.primary,
            textDecoration = TextDecoration.Underline
        )
    )
    val attributionText = buildAnnotatedString {
        append("Dados meteorológicos por ")
        withLink(LinkAnnotation.Url(url = "https://open-meteo.com/", styles = linkStyles)) {
            append("Open-Meteo")
        }
        append(" (")
        withLink(
            LinkAnnotation.Url(
                url = "https://creativecommons.org/licenses/by/4.0/",
                styles = linkStyles
            )
        ) {
            append("CC BY 4.0")
        }
        append(") · Locais via ")
        withLink(LinkAnnotation.Url(url = "https://www.geonames.org/", styles = linkStyles)) {
            append("GeoNames")
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = attributionText,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        TextButton(onClick = onOpenAbout) {
            Text(
                text = "Sobre, tema, privacidade e licenças",
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

private fun formatTimePt(epochMillis: Long): String {
    val formatter = SimpleDateFormat("HH:mm", Locale.forLanguageTag("pt-BR"))
    return formatter.format(Date(epochMillis))
}
