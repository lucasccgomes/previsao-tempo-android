package br.com.ceuagora.app.domain.model

object WmoCodeMapper {

    fun mapCondition(wmoCode: Int, isDay: Boolean): WeatherCondition {
        return when (wmoCode) {
            0 -> WeatherCondition(
                wmoCode = wmoCode,
                labelPt = if (isDay) "Céu limpo" else "Noite limpa",
                shortHintPt = if (isDay) "Tempo aberto e boa visibilidade" else "Céu estrelado e sem nuvens",
                visualType = if (isDay) WeatherVisualType.CLEAR_DAY else WeatherVisualType.CLEAR_NIGHT
            )
            1 -> WeatherCondition(
                wmoCode = wmoCode,
                labelPt = if (isDay) "Predominantemente limpo" else "Poucas nuvens",
                shortHintPt = "Apenas algumas nuvens isoladas",
                visualType = if (isDay) WeatherVisualType.PARTLY_CLOUDY_DAY else WeatherVisualType.PARTLY_CLOUDY_NIGHT
            )
            2 -> WeatherCondition(
                wmoCode = wmoCode,
                labelPt = "Parcialmente nublado",
                shortHintPt = "Alternância de nuvens e aberturas",
                visualType = if (isDay) WeatherVisualType.PARTLY_CLOUDY_DAY else WeatherVisualType.PARTLY_CLOUDY_NIGHT
            )
            3 -> WeatherCondition(
                wmoCode = wmoCode,
                labelPt = "Nublado",
                shortHintPt = "Céu encoberto ao longo do período",
                visualType = WeatherVisualType.CLOUDY
            )
            45, 48 -> WeatherCondition(
                wmoCode = wmoCode,
                labelPt = "Neblina",
                shortHintPt = "Visibilidade reduzida por nevoeiro",
                visualType = WeatherVisualType.FOG
            )
            51, 53, 55, 56, 57 -> WeatherCondition(
                wmoCode = wmoCode,
                labelPt = "Garoa",
                shortHintPt = "Chuvisco leve e contínuo",
                visualType = WeatherVisualType.DRIZZLE
            )
            61, 63, 66, 80, 81 -> WeatherCondition(
                wmoCode = wmoCode,
                labelPt = "Chuva",
                shortHintPt = "Leve guarda-chuva ao sair",
                visualType = WeatherVisualType.RAIN
            )
            65, 67, 82 -> WeatherCondition(
                wmoCode = wmoCode,
                labelPt = "Chuva forte",
                shortHintPt = "Pancadas intensas previstas",
                visualType = WeatherVisualType.HEAVY_RAIN
            )
            71, 73, 75, 77, 85, 86 -> WeatherCondition(
                wmoCode = wmoCode,
                labelPt = "Neve",
                shortHintPt = "Precipitação invernal",
                visualType = WeatherVisualType.SNOW
            )
            95, 96, 99 -> WeatherCondition(
                wmoCode = wmoCode,
                labelPt = "Tempestade",
                shortHintPt = "Risco de trovoadas e rajadas",
                visualType = WeatherVisualType.STORM
            )
            else -> WeatherCondition(
                wmoCode = wmoCode,
                labelPt = "Tempo variável",
                shortHintPt = "Condições meteorológicas em mudança",
                visualType = WeatherVisualType.CLOUDY
            )
        }
    }

    fun windCardinalPt(degrees: Int): String {
        val normalized = ((degrees % 360) + 360) % 360
        val directions = listOf("N", "NE", "L", "SE", "S", "SO", "O", "NO")
        val index = ((normalized + 22) / 45) % 8
        return directions[index]
    }

    fun uvLevel(uvIndex: Double): UvLevel = when {
        uvIndex < 3.0 -> UvLevel.LOW
        uvIndex < 6.0 -> UvLevel.MODERATE
        uvIndex < 8.0 -> UvLevel.HIGH
        uvIndex < 11.0 -> UvLevel.VERY_HIGH
        else -> UvLevel.EXTREME
    }
}
