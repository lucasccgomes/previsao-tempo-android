package br.com.ceuagora.app.data.repository

import br.com.ceuagora.app.data.local.WeatherPreferencesStore
import br.com.ceuagora.app.data.remote.OpenMeteoApi
import br.com.ceuagora.app.data.remote.OpenMeteoParser
import br.com.ceuagora.app.domain.model.CityLocation
import br.com.ceuagora.app.domain.model.ThemePreference
import br.com.ceuagora.app.domain.model.WeatherForecast
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class WeatherRepository(
    private val api: OpenMeteoApi,
    private val parser: OpenMeteoParser,
    private val store: WeatherPreferencesStore,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val clockMillis: () -> Long = { System.currentTimeMillis() },
    private val cacheTtlMillis: Long = DEFAULT_CACHE_TTL_MILLIS
) {

    val selectedCity: Flow<CityLocation> = store.selectedCity
    val savedCities: Flow<List<CityLocation>> = store.savedCities
    val themePreference: Flow<ThemePreference> = store.themePreference

    suspend fun getSelectedCity(): CityLocation = store.getSelectedCity()

    suspend fun selectCity(city: CityLocation) {
        store.saveSelectedCity(city)
    }

    suspend fun toggleFavoriteCity(city: CityLocation): List<CityLocation> =
        store.toggleSavedCity(city)

    suspend fun removeFavoriteCity(cityId: String): List<CityLocation> =
        store.removeSavedCity(cityId)

    suspend fun setThemePreference(theme: ThemePreference) {
        store.saveThemePreference(theme)
    }

    suspend fun loadForecast(
        city: CityLocation,
        forceRefresh: Boolean = false
    ): Result<WeatherForecast> = withContext(ioDispatcher) {
        val now = clockMillis()
        val cached = store.getCachedForecast(city.id)

        if (!forceRefresh && cached != null && (now - cached.savedAtEpochMillis) <= cacheTtlMillis) {
            runCatching {
                parser.parseForecast(cached.rawJson, city, cached.savedAtEpochMillis)
                    .copy(isFromCache = true, isStaleOffline = false)
            }.onSuccess { return@withContext Result.success(it) }
        }

        val networkResult = runCatching {
            val raw = api.fetchForecastRaw(city)
            val parsed = parser.parseForecast(raw, city, now)
            store.saveCachedForecast(city.id, raw, now)
            parsed
        }

        if (networkResult.isSuccess) {
            return@withContext networkResult
        }

        if (cached != null) {
            val fallback = runCatching {
                parser.parseForecast(cached.rawJson, city, cached.savedAtEpochMillis)
                    .copy(isFromCache = true, isStaleOffline = true)
            }
            if (fallback.isSuccess) {
                return@withContext fallback
            }
        }

        networkResult
    }

    suspend fun searchCities(query: String): Result<List<CityLocation>> = withContext(ioDispatcher) {
        runCatching { api.searchCities(query) }
    }

    companion object {
        const val DEFAULT_CACHE_TTL_MILLIS = 15L * 60L * 1000L
    }
}
