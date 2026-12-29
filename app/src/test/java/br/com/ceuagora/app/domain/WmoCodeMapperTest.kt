package br.com.ceuagora.app.domain

import br.com.ceuagora.app.domain.model.UvLevel
import br.com.ceuagora.app.domain.model.WeatherVisualType
import br.com.ceuagora.app.domain.model.WmoCodeMapper
import org.junit.Assert.assertEquals
import org.junit.Test

class WmoCodeMapperTest {

    @Test
    fun mapCondition_clearDayAndNightReturnDistinctLabelsAndIcons() {
        val day = WmoCodeMapper.mapCondition(0, isDay = true)
        val night = WmoCodeMapper.mapCondition(0, isDay = false)

        assertEquals("Céu limpo", day.labelPt)
        assertEquals(WeatherVisualType.CLEAR_DAY, day.visualType)
        assertEquals("Noite limpa", night.labelPt)
        assertEquals(WeatherVisualType.CLEAR_NIGHT, night.visualType)
    }

    @Test
    fun mapCondition_stormAndRainCodesMapProperly() {
        assertEquals(WeatherVisualType.STORM, WmoCodeMapper.mapCondition(95, true).visualType)
        assertEquals("Tempestade", WmoCodeMapper.mapCondition(99, false).labelPt)
        assertEquals(WeatherVisualType.RAIN, WmoCodeMapper.mapCondition(61, true).visualType)
        assertEquals(WeatherVisualType.HEAVY_RAIN, WmoCodeMapper.mapCondition(65, true).visualType)
    }

    @Test
    fun mapCondition_unknownCodeFallsBackGracefully() {
        val unknown = WmoCodeMapper.mapCondition(999, true)
        assertEquals("Tempo variável", unknown.labelPt)
        assertEquals(WeatherVisualType.CLOUDY, unknown.visualType)
    }

    @Test
    fun windCardinalPt_convertsDegreesAccurately() {
        assertEquals("N", WmoCodeMapper.windCardinalPt(0))
        assertEquals("NE", WmoCodeMapper.windCardinalPt(45))
        assertEquals("L", WmoCodeMapper.windCardinalPt(90))
        assertEquals("SE", WmoCodeMapper.windCardinalPt(135))
        assertEquals("S", WmoCodeMapper.windCardinalPt(180))
        assertEquals("SO", WmoCodeMapper.windCardinalPt(225))
        assertEquals("O", WmoCodeMapper.windCardinalPt(270))
        assertEquals("NO", WmoCodeMapper.windCardinalPt(315))
        assertEquals("N", WmoCodeMapper.windCardinalPt(359))
    }

    @Test
    fun uvLevel_classifiesThresholdsCorrectly() {
        assertEquals(UvLevel.LOW, WmoCodeMapper.uvLevel(2.5))
        assertEquals(UvLevel.MODERATE, WmoCodeMapper.uvLevel(4.0))
        assertEquals(UvLevel.HIGH, WmoCodeMapper.uvLevel(7.2))
        assertEquals(UvLevel.VERY_HIGH, WmoCodeMapper.uvLevel(9.5))
        assertEquals(UvLevel.EXTREME, WmoCodeMapper.uvLevel(11.5))
    }
}
