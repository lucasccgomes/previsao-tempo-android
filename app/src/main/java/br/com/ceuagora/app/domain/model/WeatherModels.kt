package br.com.ceuagora.app.domain.model

enum class ThemePreference(val storageKey: String, val labelPt: String) {
    SYSTEM("system", "Sistema"),
    LIGHT("light", "Claro"),
    DARK("dark", "Escuro");

    companion object {
        fun fromStorageKey(key: String?): ThemePreference =
            entries.firstOrNull { it.storageKey == key } ?: SYSTEM
    }
}

enum class WeatherVisualType {
    CLEAR_DAY,
    CLEAR_NIGHT,
    PARTLY_CLOUDY_DAY,
    PARTLY_CLOUDY_NIGHT,
    CLOUDY,
    FOG,
    DRIZZLE,
    RAIN,
    HEAVY_RAIN,
    STORM,
    SNOW
}

data class WeatherCondition(
    val wmoCode: Int,
    val labelPt: String,
    val shortHintPt: String,
    val visualType: WeatherVisualType
)

enum class UvLevel(val labelPt: String) {
    LOW("Baixo"),
    MODERATE("Moderado"),
    HIGH("Alto"),
    VERY_HIGH("Muito alto"),
    EXTREME("Extremo")
}

data class CityLocation(
    val id: String,
    val name: String,
    val region: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
) {
    val subtitle: String
        get() = listOf(region, country).filter { it.isNotBlank() }.joinToString(", ")

    val displayName: String
        get() = if (region.isNotBlank()) "$name, $region" else name
}

data class CurrentWeather(
    val temperatureC: Double,
    val apparentTemperatureC: Double,
    val humidityPercent: Int,
    val windSpeedKmh: Double,
    val windDirectionDegrees: Int,
    val windCardinalPt: String,
    val precipitationMm: Double,
    val precipitationProbabilityPercent: Int,
    val uvIndex: Double,
    val uvLevel: UvLevel,
    val isDay: Boolean,
    val condition: WeatherCondition,
    val observedAtIso: String
)

data class HourlyForecast(
    val timeIso: String,
    val hourLabel: String,
    val temperatureC: Double,
    val precipitationProbabilityPercent: Int,
    val isDay: Boolean,
    val condition: WeatherCondition
)

data class DailyForecast(
    val dateIso: String,
    val dayLabelPt: String,
    val minTempC: Double,
    val maxTempC: Double,
    val precipitationProbabilityMax: Int,
    val sunriseTime: String,
    val sunsetTime: String,
    val uvIndexMax: Double,
    val condition: WeatherCondition
)

data class WeatherForecast(
    val city: CityLocation,
    val timezone: String,
    val current: CurrentWeather,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
    val fetchedAtEpochMillis: Long,
    val isFromCache: Boolean = false,
    val isStaleOffline: Boolean = false
)

object DefaultCities {
    val saoPaulo = CityLocation(
        id = "br-sp-sao-paulo",
        name = "São Paulo",
        region = "São Paulo",
        country = "Brasil",
        latitude = -23.5505,
        longitude = -46.6333
    )

    val suggestions: List<CityLocation> = listOf(
        saoPaulo,
        CityLocation("br-rj-rio", "Rio de Janeiro", "Rio de Janeiro", "Brasil", -22.9068, -43.1729),
        CityLocation("br-df-brasilia", "Brasília", "Distrito Federal", "Brasil", -15.7939, -47.8828),
        CityLocation("br-ba-salvador", "Salvador", "Bahia", "Brasil", -12.9714, -38.5014),
        CityLocation("br-pr-curitiba", "Curitiba", "Paraná", "Brasil", -25.4284, -49.2733),
        CityLocation("br-pe-recife", "Recife", "Pernambuco", "Brasil", -8.0476, -34.8770),
        CityLocation("br-rs-porto-alegre", "Porto Alegre", "Rio Grande do Sul", "Brasil", -30.0346, -51.2177),
        CityLocation("br-am-manaus", "Manaus", "Amazonas", "Brasil", -3.1190, -60.0217)
    )
}
