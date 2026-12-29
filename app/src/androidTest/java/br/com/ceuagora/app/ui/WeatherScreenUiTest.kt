package br.com.ceuagora.app.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import br.com.ceuagora.app.domain.model.CurrentWeather
import br.com.ceuagora.app.domain.model.DailyForecast
import br.com.ceuagora.app.domain.model.DefaultCities
import br.com.ceuagora.app.domain.model.HourlyForecast
import br.com.ceuagora.app.domain.model.UvLevel
import br.com.ceuagora.app.domain.model.WeatherForecast
import br.com.ceuagora.app.domain.model.WmoCodeMapper
import br.com.ceuagora.app.ui.screens.WeatherScreen
import br.com.ceuagora.app.ui.state.ForecastContentState
import br.com.ceuagora.app.ui.state.WeatherUiState
import br.com.ceuagora.app.ui.theme.CeuAgoraTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class WeatherScreenUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun weatherScreen_displaysForecastMetricsAndAttribution() {
        val sampleForecast = WeatherForecast(
            city = DefaultCities.saoPaulo,
            timezone = "America/Sao_Paulo",
            current = CurrentWeather(
                temperatureC = 27.0,
                apparentTemperatureC = 28.0,
                humidityPercent = 60,
                windSpeedKmh = 14.0,
                windDirectionDegrees = 135,
                windCardinalPt = "SE",
                precipitationMm = 0.0,
                precipitationProbabilityPercent = 20,
                uvIndex = 6.5,
                uvLevel = UvLevel.HIGH,
                isDay = true,
                condition = WmoCodeMapper.mapCondition(2, true),
                observedAtIso = "2026-12-29T14:00"
            ),
            hourly = listOf(
                HourlyForecast(
                    timeIso = "2026-12-29T15:00",
                    hourLabel = "15:00",
                    temperatureC = 26.0,
                    precipitationProbabilityPercent = 20,
                    isDay = true,
                    condition = WmoCodeMapper.mapCondition(2, true)
                )
            ),
            daily = listOf(
                DailyForecast(
                    dateIso = "2026-12-29",
                    dayLabelPt = "Hoje",
                    minTempC = 19.0,
                    maxTempC = 29.0,
                    precipitationProbabilityMax = 20,
                    sunriseTime = "05:22",
                    sunsetTime = "18:56",
                    uvIndexMax = 6.5,
                    condition = WmoCodeMapper.mapCondition(2, true)
                )
            ),
            fetchedAtEpochMillis = 1_700_000_000_000L,
            isFromCache = true,
            isStaleOffline = true
        )

        composeRule.setContent {
            CeuAgoraTheme {
                WeatherScreen(
                    uiState = WeatherUiState(
                        selectedCity = DefaultCities.saoPaulo,
                        content = ForecastContentState.Success(sampleForecast)
                    ),
                    onOpenCitySelector = {},
                    onRefresh = {},
                    onToggleFavorite = {},
                    onOpenAbout = {}
                )
            }
        }

        composeRule.onNodeWithText("Modo offline", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("São Paulo").assertIsDisplayed()
        composeRule.onNodeWithText("27°").assertIsDisplayed()
        composeRule.onNodeWithText("Parcialmente nublado").assertIsDisplayed()
        composeRule.onNodeWithText("Chuva").assertIsDisplayed()
        composeRule.onNodeWithText("Umidade").assertIsDisplayed()
        composeRule.onNode(
            hasScrollToIndexAction() and hasAnyDescendant(hasText("Umidade"))
        ).performScrollToKey("attribution")
        composeRule.onNodeWithText(
            "Dados meteorológicos por Open-Meteo (CC BY 4.0) · Locais via GeoNames"
        ).assertIsDisplayed()
        composeRule.onNodeWithText("Sobre, tema, privacidade e licenças").assertIsDisplayed()
    }

    @Test
    fun weatherScreen_errorStateTriggersRetryCallback() {
        var retried = false
        composeRule.setContent {
            CeuAgoraTheme {
                WeatherScreen(
                    uiState = WeatherUiState(
                        content = ForecastContentState.Error(
                            titlePt = "Sem conexão com a internet",
                            messagePt = "Verifique sua rede."
                        )
                    ),
                    onOpenCitySelector = {},
                    onRefresh = { retried = true },
                    onToggleFavorite = {},
                    onOpenAbout = {}
                )
            }
        }

        composeRule.onNodeWithText("Sem conexão com a internet").assertIsDisplayed()
        composeRule.onNodeWithText("Tentar novamente").performClick()
        assertTrue(retried)
    }
}
