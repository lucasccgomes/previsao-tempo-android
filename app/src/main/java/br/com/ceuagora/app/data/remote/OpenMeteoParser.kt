package br.com.ceuagora.app.data.remote

import br.com.ceuagora.app.domain.model.CityLocation
import br.com.ceuagora.app.domain.model.CurrentWeather
import br.com.ceuagora.app.domain.model.DailyForecast
import br.com.ceuagora.app.domain.model.HourlyForecast
import br.com.ceuagora.app.domain.model.WeatherForecast
import br.com.ceuagora.app.domain.model.WmoCodeMapper
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

class OpenMeteoParser {

    private val ptBr = Locale.forLanguageTag("pt-BR")

    fun parseForecast(
        rawJson: String,
        city: CityLocation,
        fetchedAtEpochMillis: Long
    ): WeatherForecast {
        val root = try {
            JSONObject(rawJson)
        } catch (e: JSONException) {
            throw IllegalArgumentException("Resposta meteorológica inválida.", e)
        }

        val timezone = root.optString("timezone", "America/Sao_Paulo")
        val currentObj = root.optJSONObject("current")
            ?: throw IllegalArgumentException("Dados atuais ausentes na resposta.")
        val hourlyObj = root.optJSONObject("hourly")
            ?: throw IllegalArgumentException("Previsão horária ausente na resposta.")
        val dailyObj = root.optJSONObject("daily")
            ?: throw IllegalArgumentException("Previsão diária ausente na resposta.")

        val currentTimeIso = currentObj.optString("time", "")
        val isDay = currentObj.optInt("is_day", 1) == 1
        val currentWmo = currentObj.optInt("weather_code", 0)
        val windDir = currentObj.optInt("wind_direction_10m", 0)

        val hourlyList = parseHourly(hourlyObj, currentTimeIso)
        val dailyList = parseDaily(dailyObj)

        val firstHourlyRainProb = hourlyList.firstOrNull()?.precipitationProbabilityPercent
            ?: dailyList.firstOrNull()?.precipitationProbabilityMax
            ?: 0
        val currentUv = currentObj.optDouble("uv_index", Double.NaN).let { value ->
            if (value.isNaN()) dailyList.firstOrNull()?.uvIndexMax ?: 0.0 else value
        }

        val current = CurrentWeather(
            temperatureC = currentObj.optDouble("temperature_2m", 0.0),
            apparentTemperatureC = currentObj.optDouble("apparent_temperature", 0.0),
            humidityPercent = currentObj.optInt("relative_humidity_2m", 0),
            windSpeedKmh = currentObj.optDouble("wind_speed_10m", 0.0),
            windDirectionDegrees = windDir,
            windCardinalPt = WmoCodeMapper.windCardinalPt(windDir),
            precipitationMm = currentObj.optDouble("precipitation", 0.0),
            precipitationProbabilityPercent = firstHourlyRainProb,
            uvIndex = currentUv,
            uvLevel = WmoCodeMapper.uvLevel(currentUv),
            isDay = isDay,
            condition = WmoCodeMapper.mapCondition(currentWmo, isDay),
            observedAtIso = currentTimeIso
        )

        return WeatherForecast(
            city = city,
            timezone = timezone,
            current = current,
            hourly = hourlyList,
            daily = dailyList,
            fetchedAtEpochMillis = fetchedAtEpochMillis
        )
    }

    private fun parseHourly(hourlyObj: JSONObject, currentTimeIso: String): List<HourlyForecast> {
        val times = hourlyObj.optJSONArray("time") ?: return emptyList()
        val temps = hourlyObj.optJSONArray("temperature_2m") ?: return emptyList()
        val probs = hourlyObj.optJSONArray("precipitation_probability")
        val codes = hourlyObj.optJSONArray("weather_code")
        val isDays = hourlyObj.optJSONArray("is_day")

        val total = minOf(times.length(), temps.length())
        if (total == 0) return emptyList()

        val currentHourPrefix = currentTimeIso.take(13)
        val startIndex = (0 until total).firstOrNull { idx ->
            val timeStr = times.optString(idx, "")
            currentHourPrefix.isNotEmpty() && timeStr >= currentHourPrefix
        } ?: 0

        val endIndex = minOf(startIndex + 24, total)
        val result = ArrayList<HourlyForecast>(endIndex - startIndex)
        for (i in startIndex until endIndex) {
            val timeIso = times.optString(i, "")
            val isDay = (isDays?.optInt(i, 1) ?: 1) == 1
            val code = codes?.optInt(i, 0) ?: 0
            val hourText = extractHourMinute(timeIso)
            result.add(
                HourlyForecast(
                    timeIso = timeIso,
                    hourLabel = if (i == startIndex) "Agora" else hourText,
                    temperatureC = temps.optDouble(i, 0.0),
                    precipitationProbabilityPercent = probs?.optInt(i, 0) ?: 0,
                    isDay = isDay,
                    condition = WmoCodeMapper.mapCondition(code, isDay)
                )
            )
        }
        return result
    }

    private fun parseDaily(dailyObj: JSONObject): List<DailyForecast> {
        val dates = dailyObj.optJSONArray("time") ?: return emptyList()
        val maxTemps = dailyObj.optJSONArray("temperature_2m_max") ?: return emptyList()
        val minTemps = dailyObj.optJSONArray("temperature_2m_min") ?: return emptyList()
        val codes = dailyObj.optJSONArray("weather_code")
        val rainProbs = dailyObj.optJSONArray("precipitation_probability_max")
        val sunrises = dailyObj.optJSONArray("sunrise")
        val sunsets = dailyObj.optJSONArray("sunset")
        val uvMaxes = dailyObj.optJSONArray("uv_index_max")

        val total = minOf(dates.length(), maxTemps.length(), minTemps.length(), 7)
        val result = ArrayList<DailyForecast>(total)
        for (i in 0 until total) {
            val dateIso = dates.optString(i, "")
            val code = codes?.optInt(i, 0) ?: 0
            result.add(
                DailyForecast(
                    dateIso = dateIso,
                    dayLabelPt = formatDayLabelPt(dateIso, i),
                    minTempC = minTemps.optDouble(i, 0.0),
                    maxTempC = maxTemps.optDouble(i, 0.0),
                    precipitationProbabilityMax = rainProbs?.optInt(i, 0) ?: 0,
                    sunriseTime = extractHourMinute(sunrises?.optString(i, "").orEmpty()),
                    sunsetTime = extractHourMinute(sunsets?.optString(i, "").orEmpty()),
                    uvIndexMax = uvMaxes?.optDouble(i, 0.0) ?: 0.0,
                    condition = WmoCodeMapper.mapCondition(code, isDay = true)
                )
            )
        }
        return result
    }

    fun parseGeocodingResults(rawJson: String): List<CityLocation> {
        val root = try {
            JSONObject(rawJson)
        } catch (e: JSONException) {
            return emptyList()
        }
        val results: JSONArray = root.optJSONArray("results") ?: return emptyList()
        val cities = ArrayList<CityLocation>(results.length())
        for (i in 0 until results.length()) {
            val item = results.optJSONObject(i) ?: continue
            val name = item.optString("name", "").trim()
            if (name.isEmpty()) continue
            val lat = item.optDouble("latitude", Double.NaN)
            val lon = item.optDouble("longitude", Double.NaN)
            if (lat.isNaN() || lon.isNaN()) continue
            val admin1 = item.optString("admin1", "").trim()
            val country = item.optString("country", "").trim()
            val id = item.optLong("id", 0L).let { numericId ->
                if (numericId != 0L) "om-$numericId" else "$name-$lat-$lon"
            }
            cities.add(
                CityLocation(
                    id = id,
                    name = name,
                    region = admin1,
                    country = country,
                    latitude = lat,
                    longitude = lon
                )
            )
        }
        return cities
    }

    private fun extractHourMinute(iso: String): String {
        val tIndex = iso.indexOf('T')
        return if (tIndex >= 0 && iso.length >= tIndex + 6) {
            iso.substring(tIndex + 1, tIndex + 6)
        } else {
            "--:--"
        }
    }

    private fun formatDayLabelPt(dateIso: String, index: Int): String {
        if (index == 0) return "Hoje"
        if (index == 1) return "Amanhã"
        return try {
            val date = LocalDate.parse(dateIso)
            val raw = date.dayOfWeek.getDisplayName(TextStyle.SHORT, ptBr).replace(".", "")
            raw.replaceFirstChar { if (it.isLowerCase()) it.titlecase(ptBr) else it.toString() }
        } catch (_: Exception) {
            dateIso
        }
    }
}
