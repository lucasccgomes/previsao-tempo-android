package br.com.ceuagora.app.ui

import br.com.ceuagora.app.data.FakePreferencesStore
import br.com.ceuagora.app.data.location.DeviceLocationProvider
import br.com.ceuagora.app.data.remote.HttpClient
import br.com.ceuagora.app.data.remote.OpenMeteoApi
import br.com.ceuagora.app.data.remote.OpenMeteoParser
import br.com.ceuagora.app.data.repository.WeatherRepository
import br.com.ceuagora.app.domain.model.CityLocation
import br.com.ceuagora.app.domain.model.ThemePreference
import br.com.ceuagora.app.ui.state.ForecastContentState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.net.UnknownHostException

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val forecastJson = """
        {
          "timezone": "America/Sao_Paulo",
          "current": {
            "time": "2026-12-29T14:00",
            "temperature_2m": 26.0,
            "relative_humidity_2m": 60,
            "apparent_temperature": 27.0,
            "is_day": 1,
            "precipitation": 0.0,
            "weather_code": 1,
            "wind_speed_10m": 12.0,
            "wind_direction_10m": 180
          },
          "hourly": {
            "time": ["2026-12-29T14:00"],
            "temperature_2m": [26.0],
            "precipitation_probability": [15],
            "weather_code": [1],
            "is_day": [1]
          },
          "daily": {
            "time": ["2026-12-29"],
            "weather_code": [1],
            "temperature_2m_max": [29.0],
            "temperature_2m_min": [19.0],
            "sunrise": ["2026-12-29T05:22"],
            "sunset": ["2026-12-29T18:56"],
            "uv_index_max": [7.5],
            "precipitation_probability_max": [15]
          }
        }
    """.trimIndent()

    private val searchJson = """
        {
          "results": [
            {
              "id": 3464975,
              "name": "Curitiba",
              "admin1": "Paraná",
              "country": "Brasil",
              "latitude": -25.4284,
              "longitude": -49.2733
            }
          ]
        }
    """.trimIndent()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun init_loadsInitialForecastIntoSuccessState() = runTest(testDispatcher) {
        val client = object : HttpClient {
            override fun get(url: String): String =
                if (url.contains("geocoding")) searchJson else forecastJson
        }
        val viewModel = buildViewModel(client)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.content is ForecastContentState.Success)
        val forecast = (state.content as ForecastContentState.Success).forecast
        assertEquals(26.0, forecast.current.temperatureC, 0.01)
    }

    @Test
    fun init_mapsOfflineExceptionToPortugueseErrorState() = runTest(testDispatcher) {
        val client = object : HttpClient {
            override fun get(url: String): String = throw UnknownHostException("offline")
        }
        val viewModel = buildViewModel(client)
        advanceUntilIdle()

        val content = viewModel.uiState.value.content
        assertTrue(content is ForecastContentState.Error)
        assertEquals("Sem conexão com a internet", (content as ForecastContentState.Error).titlePt)
    }

    @Test
    fun searchCities_debouncesAndPopulatesResults() = runTest(testDispatcher) {
        val client = object : HttpClient {
            override fun get(url: String): String =
                if (url.contains("geocoding")) searchJson else forecastJson
        }
        val viewModel = buildViewModel(client)
        advanceUntilIdle()

        viewModel.onSearchQueryChanged("Curitiba")
        advanceUntilIdle()

        val results = viewModel.uiState.value.searchState.results
        assertEquals(1, results.size)
        assertEquals("Curitiba", results.first().name)
    }

    @Test
    fun setThemePreference_updatesUiState() = runTest(testDispatcher) {
        val client = object : HttpClient {
            override fun get(url: String): String = forecastJson
        }
        val viewModel = buildViewModel(client)
        advanceUntilIdle()

        viewModel.setThemePreference(ThemePreference.DARK)
        advanceUntilIdle()

        assertEquals(ThemePreference.DARK, viewModel.uiState.value.themePreference)
    }

    private fun buildViewModel(client: HttpClient): WeatherViewModel {
        val repo = WeatherRepository(
            api = OpenMeteoApi(client),
            parser = OpenMeteoParser(),
            store = FakePreferencesStore(),
            ioDispatcher = testDispatcher
        )
        val fakeLocation = object : DeviceLocationProvider {
            override fun hasLocationPermission(): Boolean = false
            override fun getLastKnownCity(): CityLocation? = null
        }
        return WeatherViewModel(repo, fakeLocation, searchDebounceMs = 10L)
    }
}
