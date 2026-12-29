package br.com.ceuagora.app.data

import br.com.ceuagora.app.data.local.CachedForecastEntry
import br.com.ceuagora.app.data.local.WeatherPreferencesStore
import br.com.ceuagora.app.data.remote.HttpClient
import br.com.ceuagora.app.data.remote.OpenMeteoApi
import br.com.ceuagora.app.data.remote.OpenMeteoParser
import br.com.ceuagora.app.data.repository.WeatherRepository
import br.com.ceuagora.app.domain.model.CityLocation
import br.com.ceuagora.app.domain.model.DefaultCities
import br.com.ceuagora.app.domain.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class WeatherRepositoryTest {

    private val validPayload = """
        {
          "timezone": "America/Sao_Paulo",
          "current": {
            "time": "2026-12-29T14:00",
            "temperature_2m": 25.0,
            "relative_humidity_2m": 55,
            "apparent_temperature": 25.5,
            "is_day": 1,
            "precipitation": 0.0,
            "weather_code": 0,
            "wind_speed_10m": 10.0,
            "wind_direction_10m": 90
          },
          "hourly": {
            "time": ["2026-12-29T14:00"],
            "temperature_2m": [25.0],
            "precipitation_probability": [0],
            "weather_code": [0],
            "is_day": [1]
          },
          "daily": {
            "time": ["2026-12-29"],
            "weather_code": [0],
            "temperature_2m_max": [28.0],
            "temperature_2m_min": [18.0],
            "sunrise": ["2026-12-29T05:22"],
            "sunset": ["2026-12-29T18:56"],
            "uv_index_max": [7.0],
            "precipitation_probability_max": [0]
          }
        }
    """.trimIndent()

    @Test
    fun loadForecast_returnsFreshCacheWithoutCallingNetwork() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        var networkCalls = 0
        val client = object : HttpClient {
            override fun get(url: String): String {
                networkCalls++
                return validPayload
            }
        }
        val store = FakePreferencesStore().apply {
            cache[DefaultCities.saoPaulo.id] = CachedForecastEntry(
                cityId = DefaultCities.saoPaulo.id,
                rawJson = validPayload,
                savedAtEpochMillis = 10_000L
            )
        }
        val repository = WeatherRepository(
            api = OpenMeteoApi(client),
            parser = OpenMeteoParser(),
            store = store,
            ioDispatcher = dispatcher,
            clockMillis = { 20_000L },
            cacheTtlMillis = 60_000L
        )

        val result = repository.loadForecast(DefaultCities.saoPaulo, forceRefresh = false)
        assertTrue(result.isSuccess)
        assertTrue(result.getOrThrow().isFromCache)
        assertFalse(result.getOrThrow().isStaleOffline)
        assertEquals(0, networkCalls)
    }

    @Test
    fun loadForecast_fallsBackToStaleCacheWhenOffline() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val failingClient = object : HttpClient {
            override fun get(url: String): String = throw IOException("Sem rede")
        }
        val store = FakePreferencesStore().apply {
            cache[DefaultCities.saoPaulo.id] = CachedForecastEntry(
                cityId = DefaultCities.saoPaulo.id,
                rawJson = validPayload,
                savedAtEpochMillis = 1_000L
            )
        }
        val repository = WeatherRepository(
            api = OpenMeteoApi(failingClient),
            parser = OpenMeteoParser(),
            store = store,
            ioDispatcher = dispatcher,
            clockMillis = { 900_000L },
            cacheTtlMillis = 60_000L
        )

        val result = repository.loadForecast(DefaultCities.saoPaulo, forceRefresh = true)
        assertTrue(result.isSuccess)
        assertTrue(result.getOrThrow().isFromCache)
        assertTrue(result.getOrThrow().isStaleOffline)
    }

    @Test
    fun loadForecast_failsWhenOfflineAndNoCacheExists() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val failingClient = object : HttpClient {
            override fun get(url: String): String = throw IOException("Sem rede")
        }
        val repository = WeatherRepository(
            api = OpenMeteoApi(failingClient),
            parser = OpenMeteoParser(),
            store = FakePreferencesStore(),
            ioDispatcher = dispatcher
        )

        val result = repository.loadForecast(DefaultCities.saoPaulo, forceRefresh = false)
        assertTrue(result.isFailure)
    }
}

class FakePreferencesStore : WeatherPreferencesStore {
    private val selected = MutableStateFlow(DefaultCities.saoPaulo)
    private val saved = MutableStateFlow(listOf(DefaultCities.saoPaulo))
    private val theme = MutableStateFlow(ThemePreference.SYSTEM)
    val cache = mutableMapOf<String, CachedForecastEntry>()

    override val selectedCity: Flow<CityLocation> = selected
    override val savedCities: Flow<List<CityLocation>> = saved
    override val themePreference: Flow<ThemePreference> = theme

    override suspend fun getSelectedCity(): CityLocation = selected.value

    override suspend fun saveSelectedCity(city: CityLocation) {
        selected.value = city
    }

    override suspend fun toggleSavedCity(city: CityLocation): List<CityLocation> {
        val current = saved.value.toMutableList()
        val idx = current.indexOfFirst { it.id == city.id }
        if (idx >= 0 && current.size > 1) {
            current.removeAt(idx)
        } else if (idx < 0) {
            current.add(0, city)
        }
        saved.value = current
        return current
    }

    override suspend fun removeSavedCity(cityId: String): List<CityLocation> {
        val current = saved.value.toMutableList()
        if (current.size > 1) {
            current.removeAll { it.id == cityId }
        }
        saved.value = current
        return current
    }

    override suspend fun saveThemePreference(theme: ThemePreference) {
        this.theme.value = theme
    }

    override suspend fun getCachedForecast(cityId: String): CachedForecastEntry? = cache[cityId]

    override suspend fun saveCachedForecast(
        cityId: String,
        rawJson: String,
        savedAtEpochMillis: Long
    ) {
        cache[cityId] = CachedForecastEntry(cityId, rawJson, savedAtEpochMillis)
    }
}
