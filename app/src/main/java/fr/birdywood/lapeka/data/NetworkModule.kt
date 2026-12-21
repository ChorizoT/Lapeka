package fr.birdywood.lapeka.data

import fr.birdywood.lapeka.LapekaApp.Companion.auth
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {

    private val json = Json { ignoreUnknownKeys = true }

    // Placeholder base URL: every real request overrides the full path via @Url.
    private const val BASE_URL = "https://vps.birdywood.fr/"
    private const val PRIMARY_MANIFEST_URL = "https://lapeka.labs.birdywood.fr/data"

    private val unauthenticatedClient = OkHttpClient()

    val appsApiService: AppsApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .callFactory(okhttp3.Call.Factory { request ->
                if (request.url.toString().substringBefore('?') == PRIMARY_MANIFEST_URL) {
                    auth.httpClient.newCall(request)
                } else {
                    unauthenticatedClient.newCall(request)
                }
            })
            .addConverterFactory(
                json.asConverterFactory("application/json".toMediaType())
            )
            .build()
            .create(AppsApiService::class.java)
    }
}
