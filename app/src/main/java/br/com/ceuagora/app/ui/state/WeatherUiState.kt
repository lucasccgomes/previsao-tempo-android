package br.com.ceuagora.app.ui.state

import br.com.ceuagora.app.domain.model.CityLocation
import br.com.ceuagora.app.domain.model.DefaultCities
import br.com.ceuagora.app.domain.model.ThemePreference
import br.com.ceuagora.app.domain.model.WeatherForecast

sealed interface ForecastContentState {
    data object Loading : ForecastContentState
    data class Success(val forecast: WeatherForecast) : ForecastContentState
    data class Error(
        val titlePt: String,
        val messagePt: String
    ) : ForecastContentState
}

data class CitySearchState(
    val query: String = "",
    val isSearching: Boolean = false,
    val results: List<CityLocation> = emptyList(),
    val errorPt: String? = null
)

data class WeatherUiState(
    val selectedCity: CityLocation = DefaultCities.saoPaulo,
    val savedCities: List<CityLocation> = listOf(DefaultCities.saoPaulo),
    val content: ForecastContentState = ForecastContentState.Loading,
    val isRefreshing: Boolean = false,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val isCitySheetOpen: Boolean = false,
    val isAboutSheetOpen: Boolean = false,
    val searchState: CitySearchState = CitySearchState(),
    val locationNoticePt: String? = null
) {
    val isSelectedCitySaved: Boolean
        get() = savedCities.any { it.id == selectedCity.id }
}
