package br.com.ceuagora.app.data.remote

import br.com.ceuagora.app.domain.model.CityLocation
import java.net.URLEncoder
import java.util.Locale

class OpenMeteoApi(
    private val httpClient: HttpClient,
    private val parser: OpenMeteoParser = OpenMeteoParser()
) {

    fun fetchForecastRaw(city: CityLocation): String {
        val lat = String.format(Locale.US, "%.4f", city.latitude)
        val lon = String.format(Locale.US, "%.4f", city.longitude)
        val url = buildString {
            append(FORECAST_BASE_URL)
            append("?latitude=").append(lat)
            append("&longitude=").append(lon)
            append("&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,precipitation,weather_code,wind_speed_10m,wind_direction_10m")
            append("&hourly=temperature_2m,precipitation_probability,weather_code,is_day")
            append("&daily=weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset,uv_index_max,precipitation_probability_max")
            append("&timezone=auto")
            append("&forecast_days=7")
        }
        return httpClient.get(url)
    }

    fun searchCities(query: String, limit: Int = 8): List<CityLocation> {
        val trimmed = query.trim()
        if (trimmed.length < 2) return emptyList()
        val encoded = URLEncoder.encode(trimmed, Charsets.UTF_8.name())
        val url = "$GEOCODING_BASE_URL?name=$encoded&count=$limit&language=pt&format=json"
        val raw = httpClient.get(url)
        return parser.parseGeocodingResults(raw)
    }

    companion object {
        const val FORECAST_BASE_URL = "https://api.open-meteo.com/v1/forecast"
        const val GEOCODING_BASE_URL = "https://geocoding-api.open-meteo.com/v1/search"
    }
}
