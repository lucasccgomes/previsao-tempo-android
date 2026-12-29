package br.com.ceuagora.app.data.remote

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

interface HttpClient {
    @Throws(IOException::class)
    fun get(url: String): String
}

class UrlConnectionHttpClient(
    private val connectTimeoutMs: Int = 10_000,
    private val readTimeoutMs: Int = 10_000,
    private val userAgent: String = "CeuAgoraAndroid/1.0 (Open-Meteo non-commercial)"
) : HttpClient {

    override fun get(url: String): String {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = connectTimeoutMs
            readTimeout = readTimeoutMs
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", userAgent)
        }
        return try {
            val statusCode = connection.responseCode
            val stream = if (statusCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (statusCode !in 200..299) {
                throw IOException("Erro HTTP $statusCode ao consultar serviço meteorológico.")
            }
            body
        } finally {
            connection.disconnect()
        }
    }
}
