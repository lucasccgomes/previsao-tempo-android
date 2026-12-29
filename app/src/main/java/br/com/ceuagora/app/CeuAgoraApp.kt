package br.com.ceuagora.app

import android.app.Application
import br.com.ceuagora.app.data.local.DataStoreWeatherPreferences
import br.com.ceuagora.app.data.location.AndroidLocationProvider
import br.com.ceuagora.app.data.location.DeviceLocationProvider
import br.com.ceuagora.app.data.remote.OpenMeteoApi
import br.com.ceuagora.app.data.remote.OpenMeteoParser
import br.com.ceuagora.app.data.remote.UrlConnectionHttpClient
import br.com.ceuagora.app.data.repository.WeatherRepository

class AppContainer(application: Application) {
    private val httpClient = UrlConnectionHttpClient()
    private val parser = OpenMeteoParser()
    private val api = OpenMeteoApi(httpClient = httpClient, parser = parser)
    private val preferences = DataStoreWeatherPreferences(application)

    val locationProvider: DeviceLocationProvider = AndroidLocationProvider(application)
    val weatherRepository: WeatherRepository = WeatherRepository(
        api = api,
        parser = parser,
        store = preferences
    )
}

class CeuAgoraApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
