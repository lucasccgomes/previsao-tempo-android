package br.com.ceuagora.app

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.ceuagora.app.ui.WeatherViewModel
import br.com.ceuagora.app.ui.screens.AboutSheet
import br.com.ceuagora.app.ui.screens.CitySearchSheet
import br.com.ceuagora.app.ui.screens.WeatherScreen
import br.com.ceuagora.app.ui.theme.CeuAgoraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as CeuAgoraApp).container

        setContent {
            val viewModel: WeatherViewModel = viewModel(
                factory = WeatherViewModel.factory(
                    repository = container.weatherRepository,
                    locationProvider = container.locationProvider
                )
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            val locationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                if (granted) {
                    viewModel.onUseDeviceLocation()
                } else {
                    viewModel.onLocationPermissionDenied()
                }
            }

            CeuAgoraTheme(themePreference = uiState.themePreference) {
                WeatherScreen(
                    uiState = uiState,
                    onOpenCitySelector = viewModel::openCitySheet,
                    onRefresh = viewModel::refresh,
                    onToggleFavorite = { viewModel.toggleFavorite(uiState.selectedCity) },
                    onOpenAbout = viewModel::openAboutSheet
                )

                if (uiState.isCitySheetOpen) {
                    CitySearchSheet(
                        selectedCity = uiState.selectedCity,
                        savedCities = uiState.savedCities,
                        searchState = uiState.searchState,
                        locationNoticePt = uiState.locationNoticePt,
                        onQueryChange = viewModel::onSearchQueryChanged,
                        onSelectCity = viewModel::selectCity,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onRemoveFavorite = viewModel::removeFavorite,
                        onRequestLocation = {
                            if (viewModel.hasLocationPermission()) {
                                viewModel.onUseDeviceLocation()
                            } else {
                                locationPermissionLauncher.launch(
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            }
                        },
                        onDismiss = viewModel::closeCitySheet
                    )
                }

                if (uiState.isAboutSheetOpen) {
                    AboutSheet(
                        themePreference = uiState.themePreference,
                        onSelectTheme = viewModel::setThemePreference,
                        onDismiss = viewModel::closeAboutSheet
                    )
                }
            }
        }
    }
}
