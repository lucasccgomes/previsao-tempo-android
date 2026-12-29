package br.com.ceuagora.app.data

import br.com.ceuagora.app.data.remote.OpenMeteoParser
import br.com.ceuagora.app.domain.model.DefaultCities
import br.com.ceuagora.app.domain.model.WeatherVisualType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenMeteoParserTest {

    private val parser = OpenMeteoParser()

    @Test
    fun parseForecast_parsesCurrentHourlyAndDailyFields() {
        val sampleJson = """
            {
              "timezone": "America/Sao_Paulo",
              "current": {
                "time": "2026-12-29T14:00",
                "temperature_2m": 27.4,
                "relative_humidity_2m": 62,
                "apparent_temperature": 28.9,
                "is_day": 1,
                "precipitation": 0.2,
                "weather_code": 2,
                "wind_speed_10m": 14.5,
                "wind_direction_10m": 130
              },
              "hourly": {
                "time": ["2026-12-29T13:00", "2026-12-29T14:00", "2026-12-29T15:00", "2026-12-29T16:00"],
                "temperature_2m": [26.0, 27.4, 28.0, 26.5],
                "precipitation_probability": [10, 35, 50, 20],
                "weather_code": [1, 2, 61, 2],
                "is_day": [1, 1, 1, 1]
              },
              "daily": {
                "time": ["2026-12-29", "2026-12-30", "2026-12-31"],
                "weather_code": [2, 61, 0],
                "temperature_2m_max": [29.0, 25.0, 30.0],
                "temperature_2m_min": [19.0, 18.0, 20.0],
                "sunrise": ["2026-12-29T05:22", "2026-12-30T05:23", "2026-12-31T05:24"],
                "sunset": ["2026-12-29T18:56", "2026-12-30T18:56", "2026-12-31T18:57"],
                "uv_index_max": [8.4, 5.0, 9.1],
                "precipitation_probability_max": [40, 80, 10]
              }
            }
        """.trimIndent()

        val forecast = parser.parseForecast(sampleJson, DefaultCities.saoPaulo, fetchedAtEpochMillis = 1_000L)

        assertEquals(27.4, forecast.current.temperatureC, 0.01)
        assertEquals(62, forecast.current.humidityPercent)
        assertEquals("SE", forecast.current.windCardinalPt)
        assertEquals(35, forecast.current.precipitationProbabilityPercent)
        assertEquals(WeatherVisualType.PARTLY_CLOUDY_DAY, forecast.current.condition.visualType)

        assertEquals(3, forecast.hourly.size)
        assertEquals("Agora", forecast.hourly[0].hourLabel)
        assertEquals("15:00", forecast.hourly[1].hourLabel)

        assertEquals(3, forecast.daily.size)
        assertEquals("Hoje", forecast.daily[0].dayLabelPt)
        assertEquals("Amanhã", forecast.daily[1].dayLabelPt)
        assertEquals("05:22", forecast.daily[0].sunriseTime)
        assertEquals("18:56", forecast.daily[0].sunsetTime)
    }

    @Test(expected = IllegalArgumentException::class)
    fun parseForecast_invalidJsonThrowsIllegalArgumentException() {
        parser.parseForecast("{not-json", DefaultCities.saoPaulo, 0L)
    }

    @Test
    fun parseGeocodingResults_parsesValidCitiesAndIgnoresBrokenEntries() {
        val raw = """
            {
              "results": [
                {
                  "id": 3448439,
                  "name": "São Paulo",
                  "admin1": "São Paulo",
                  "country": "Brasil",
                  "latitude": -23.5475,
                  "longitude": -46.6361
                },
                {
                  "id": 999,
                  "name": ""
                }
              ]
            }
        """.trimIndent()

        val cities = parser.parseGeocodingResults(raw)
        assertEquals(1, cities.size)
        assertEquals("om-3448439", cities.first().id)
        assertEquals("São Paulo, Brasil", cities.first().subtitle)
    }

    @Test
    fun parseGeocodingResults_emptyOrMissingResultsReturnsEmptyList() {
        assertTrue(parser.parseGeocodingResults("{}").isEmpty())
        assertTrue(parser.parseGeocodingResults("invalid").isEmpty())
    }
}
