package br.com.ceuagora.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import br.com.ceuagora.app.domain.model.CityLocation
import br.com.ceuagora.app.domain.model.DefaultCities
import br.com.ceuagora.app.domain.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.ceuAgoraDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ceu_agora_prefs"
)

data class CachedForecastEntry(
    val cityId: String,
    val rawJson: String,
    val savedAtEpochMillis: Long
)

interface WeatherPreferencesStore {
    val selectedCity: Flow<CityLocation>
    val savedCities: Flow<List<CityLocation>>
    val themePreference: Flow<ThemePreference>

    suspend fun getSelectedCity(): CityLocation
    suspend fun saveSelectedCity(city: CityLocation)
    suspend fun toggleSavedCity(city: CityLocation): List<CityLocation>
    suspend fun removeSavedCity(cityId: String): List<CityLocation>
    suspend fun saveThemePreference(theme: ThemePreference)
    suspend fun getCachedForecast(cityId: String): CachedForecastEntry?
    suspend fun saveCachedForecast(cityId: String, rawJson: String, savedAtEpochMillis: Long)
}

class DataStoreWeatherPreferences(context: Context) : WeatherPreferencesStore {

    private val dataStore = context.applicationContext.ceuAgoraDataStore

    override val selectedCity: Flow<CityLocation> = dataStore.data.map { prefs ->
        decodeCity(prefs[KEY_SELECTED_CITY]) ?: DefaultCities.saoPaulo
    }

    override val savedCities: Flow<List<CityLocation>> = dataStore.data.map { prefs ->
        decodeCityList(prefs[KEY_SAVED_CITIES]).ifEmpty { listOf(DefaultCities.saoPaulo) }
    }

    override val themePreference: Flow<ThemePreference> = dataStore.data.map { prefs ->
        ThemePreference.fromStorageKey(prefs[KEY_THEME])
    }

    override suspend fun getSelectedCity(): CityLocation = selectedCity.first()

    override suspend fun saveSelectedCity(city: CityLocation) {
        dataStore.edit { prefs ->
            prefs[KEY_SELECTED_CITY] = encodeCity(city).toString()
        }
    }

    override suspend fun toggleSavedCity(city: CityLocation): List<CityLocation> {
        var updated: List<CityLocation> = emptyList()
        dataStore.edit { prefs ->
            val current = decodeCityList(prefs[KEY_SAVED_CITIES]).ifEmpty {
                listOf(DefaultCities.saoPaulo)
            }.toMutableList()
            val existingIndex = current.indexOfFirst { it.id == city.id }
            if (existingIndex >= 0) {
                if (current.size > 1) {
                    current.removeAt(existingIndex)
                }
            } else {
                current.add(0, city)
            }
            updated = current.take(10)
            prefs[KEY_SAVED_CITIES] = encodeCityList(updated)
        }
        return updated
    }

    override suspend fun removeSavedCity(cityId: String): List<CityLocation> {
        var updated: List<CityLocation> = emptyList()
        dataStore.edit { prefs ->
            val current = decodeCityList(prefs[KEY_SAVED_CITIES]).toMutableList()
            if (current.size > 1) {
                current.removeAll { it.id == cityId }
            }
            updated = current
            prefs[KEY_SAVED_CITIES] = encodeCityList(updated)
        }
        return updated
    }

    override suspend fun saveThemePreference(theme: ThemePreference) {
        dataStore.edit { prefs ->
            prefs[KEY_THEME] = theme.storageKey
        }
    }

    override suspend fun getCachedForecast(cityId: String): CachedForecastEntry? {
        val prefs = dataStore.data.first()
        val cachedCityId = prefs[KEY_CACHE_CITY_ID] ?: return null
        if (cachedCityId != cityId) return null
        val json = prefs[KEY_CACHE_JSON] ?: return null
        val timestamp = prefs[KEY_CACHE_TIMESTAMP] ?: return null
        return CachedForecastEntry(cachedCityId, json, timestamp)
    }

    override suspend fun saveCachedForecast(
        cityId: String,
        rawJson: String,
        savedAtEpochMillis: Long
    ) {
        dataStore.edit { prefs ->
            prefs[KEY_CACHE_CITY_ID] = cityId
            prefs[KEY_CACHE_JSON] = rawJson
            prefs[KEY_CACHE_TIMESTAMP] = savedAtEpochMillis
        }
    }

    companion object {
        private val KEY_SELECTED_CITY = stringPreferencesKey("selected_city")
        private val KEY_SAVED_CITIES = stringPreferencesKey("saved_cities")
        private val KEY_THEME = stringPreferencesKey("theme_preference")
        private val KEY_CACHE_CITY_ID = stringPreferencesKey("cache_city_id")
        private val KEY_CACHE_JSON = stringPreferencesKey("cache_json")
        private val KEY_CACHE_TIMESTAMP = longPreferencesKey("cache_timestamp")

        internal fun encodeCity(city: CityLocation): JSONObject = JSONObject().apply {
            put("id", city.id)
            put("name", city.name)
            put("region", city.region)
            put("country", city.country)
            put("latitude", city.latitude)
            put("longitude", city.longitude)
        }

        internal fun decodeCity(raw: String?): CityLocation? {
            if (raw.isNullOrBlank()) return null
            return try {
                val obj = JSONObject(raw)
                CityLocation(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    region = obj.optString("region", ""),
                    country = obj.optString("country", ""),
                    latitude = obj.getDouble("latitude"),
                    longitude = obj.getDouble("longitude")
                )
            } catch (_: Exception) {
                null
            }
        }

        internal fun encodeCityList(cities: List<CityLocation>): String {
            val array = JSONArray()
            cities.forEach { array.put(encodeCity(it)) }
            return array.toString()
        }

        internal fun decodeCityList(raw: String?): List<CityLocation> {
            if (raw.isNullOrBlank()) return emptyList()
            return try {
                val array = JSONArray(raw)
                buildList {
                    for (i in 0 until array.length()) {
                        val obj = array.optJSONObject(i) ?: continue
                        decodeCity(obj.toString())?.let(::add)
                    }
                }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
}
