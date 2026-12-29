package br.com.ceuagora.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import br.com.ceuagora.app.data.location.DeviceLocationProvider
import br.com.ceuagora.app.data.repository.WeatherRepository
import br.com.ceuagora.app.domain.model.CityLocation
import br.com.ceuagora.app.domain.model.ThemePreference
import br.com.ceuagora.app.ui.state.CitySearchState
import br.com.ceuagora.app.ui.state.ForecastContentState
import br.com.ceuagora.app.ui.state.WeatherUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class WeatherViewModel(
    private val repository: WeatherRepository,
    private val locationProvider: DeviceLocationProvider,
    private val searchDebounceMs: Long = 400L
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var loadJob: Job? = null

    init {
        observePreferences()
        loadInitialCity()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            repository.savedCities.collect { cities ->
                _uiState.update { it.copy(savedCities = cities) }
            }
        }
        viewModelScope.launch {
            repository.themePreference.collect { theme ->
                _uiState.update { it.copy(themePreference = theme) }
            }
        }
    }

    private fun loadInitialCity() {
        viewModelScope.launch {
            val initialCity = repository.getSelectedCity()
            _uiState.update { it.copy(selectedCity = initialCity) }
            fetchForecast(initialCity, forceRefresh = false)
        }
    }

    fun refresh() {
        val currentCity = _uiState.value.selectedCity
        fetchForecast(currentCity, forceRefresh = true)
    }

    fun selectCity(city: CityLocation) {
        _uiState.update {
            it.copy(
                selectedCity = city,
                isCitySheetOpen = false,
                locationNoticePt = null,
                searchState = CitySearchState()
            )
        }
        viewModelScope.launch {
            repository.selectCity(city)
            fetchForecast(city, forceRefresh = false)
        }
    }

    fun toggleFavorite(city: CityLocation) {
        viewModelScope.launch {
            repository.toggleFavoriteCity(city)
        }
    }

    fun removeFavorite(cityId: String) {
        viewModelScope.launch {
            repository.removeFavoriteCity(cityId)
        }
    }

    fun setThemePreference(theme: ThemePreference) {
        viewModelScope.launch {
            repository.setThemePreference(theme)
        }
    }

    fun openCitySheet() {
        _uiState.update { it.copy(isCitySheetOpen = true, locationNoticePt = null) }
    }

    fun closeCitySheet() {
        searchJob?.cancel()
        _uiState.update {
            it.copy(
                isCitySheetOpen = false,
                searchState = CitySearchState(),
                locationNoticePt = null
            )
        }
    }

    fun openAboutSheet() {
        _uiState.update { it.copy(isAboutSheetOpen = true) }
    }

    fun closeAboutSheet() {
        _uiState.update { it.copy(isAboutSheetOpen = false) }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update {
            it.copy(
                searchState = it.searchState.copy(
                    query = query,
                    errorPt = null
                )
            )
        }
        searchJob?.cancel()

        val trimmed = query.trim()
        if (trimmed.length < 2) {
            _uiState.update {
                it.copy(
                    searchState = it.searchState.copy(
                        isSearching = false,
                        results = emptyList(),
                        errorPt = null
                    )
                )
            }
            return
        }

        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(searchState = it.searchState.copy(isSearching = true)) }
            delay(searchDebounceMs)
            val result = repository.searchCities(trimmed)
            result.fold(
                onSuccess = { cities ->
                    _uiState.update {
                        it.copy(
                            searchState = it.searchState.copy(
                                isSearching = false,
                                results = cities,
                                errorPt = null
                            )
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            searchState = it.searchState.copy(
                                isSearching = false,
                                results = emptyList(),
                                errorPt = "Não foi possível buscar cidades. Verifique sua conexão."
                            )
                        )
                    }
                }
            )
        }
    }

    fun onUseDeviceLocation() {
        val gpsCity = locationProvider.getLastKnownCity()
        if (gpsCity != null) {
            selectCity(gpsCity)
        } else {
            _uiState.update {
                it.copy(
                    locationNoticePt = "Localização indisponível no momento. Escolha uma cidade na busca."
                )
            }
        }
    }

    fun onLocationPermissionDenied() {
        _uiState.update {
            it.copy(
                locationNoticePt = "Permissão de localização recusada. Você pode buscar qualquer cidade manualmente."
            )
        }
    }

    fun hasLocationPermission(): Boolean = locationProvider.hasLocationPermission()

    private fun fetchForecast(city: CityLocation, forceRefresh: Boolean) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val hasExistingData = _uiState.value.content is ForecastContentState.Success
            _uiState.update {
                if (hasExistingData && forceRefresh) {
                    it.copy(isRefreshing = true)
                } else {
                    it.copy(content = ForecastContentState.Loading, isRefreshing = false)
                }
            }

            val result = repository.loadForecast(city, forceRefresh = forceRefresh)
            result.fold(
                onSuccess = { forecast ->
                    _uiState.update {
                        it.copy(
                            content = ForecastContentState.Success(forecast),
                            isRefreshing = false
                        )
                    }
                },
                onFailure = { error ->
                    val (title, message) = mapErrorPt(error)
                    _uiState.update {
                        it.copy(
                            content = ForecastContentState.Error(title, message),
                            isRefreshing = false
                        )
                    }
                }
            )
        }
    }

    private fun mapErrorPt(error: Throwable): Pair<String, String> = when (error) {
        is UnknownHostException -> "Sem conexão com a internet" to
            "Verifique o Wi-Fi ou os dados móveis e tente atualizar novamente."
        is SocketTimeoutException -> "Tempo limite esgotado" to
            "O serviço meteorológico demorou para responder. Tente novamente em instantes."
        is IOException -> "Não foi possível atualizar" to
            "Ocorreu uma falha de rede ao consultar o Open-Meteo. Tente novamente."
        else -> "Erro ao ler previsão" to
            "Os dados meteorológicos recebidos não puderam ser processados agora."
    }

    companion object {
        fun factory(
            repository: WeatherRepository,
            locationProvider: DeviceLocationProvider
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return WeatherViewModel(repository, locationProvider) as T
            }
        }
    }
}
