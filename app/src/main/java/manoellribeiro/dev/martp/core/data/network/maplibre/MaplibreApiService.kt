package manoellribeiro.dev.martp.core.data.network.maplibre

import manoellribeiro.dev.martp.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Path

// https://docs.maptiler.com/cloud/api/maps/static-maps/
// GET https://api.maptiler.com/maps/{map_id}/static/{lon},{lat},{zoom}/{width}x{height}.png?key={key}

interface MaplibreApiService {

    @GET("maps/{style_id}/static/{lon},{lat},15/{width}x{height}.png")
    suspend fun getStaticMapImageAsync(
        @Path("style_id") styleId: String,
        @Path("lat") latitude: Double,
        @Path("lon") longitude: Double,
        @Path("width") mapWidth: Int,
        @Path("height") mapHeight: Int,
    ): ResponseBody

    companion object {

        operator fun invoke(): MaplibreApiService {

            val requestInterceptor = Interceptor { chain ->
                val url = chain.request()
                    .url
                    .newBuilder()
                    .addQueryParameter("key", BuildConfig.MAPTILER_API_KEY)
                    .build()

                val request = chain.request()
                    .newBuilder()
                    .url(url)
                    .build()

                return@Interceptor chain.proceed(request)
            }

            val loggingInterceptor = HttpLoggingInterceptor().apply {
                setLevel(HttpLoggingInterceptor.Level.BODY)
            }

            val okHttpClient = OkHttpClient.Builder()
                .addInterceptor(requestInterceptor)
                .addInterceptor(loggingInterceptor)
                .build()

            return Retrofit.Builder()
                .client(okHttpClient)
                .baseUrl("https://api.maptiler.com/")
                .build()
                .create(MaplibreApiService::class.java)
        }
    }
}

