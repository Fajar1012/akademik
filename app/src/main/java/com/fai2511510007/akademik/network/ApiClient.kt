package com.fai2511510007.akademik.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Singleton Retrofit.
 *
 * GANTI BASE_URL sesuai perangkat:
 *  - Emulator  : http://10.0.2.2/uts-rest-api/api/
 *  - HP fisik  : http://192.168.1.10/uts-rest-api/api/  (IP LAN laptop, satu WiFi)
 *
 * Catatan: BASE_URL WAJIB diakhiri garis miring "/".
 */
object ApiClient {

    const val BASE_URL = "http://10.0.2.2/uts-rest-api/api/"

    /** Tag yang dipakai OkHttp Logging-Interceptor, mudah difilter di Logcat. */
    private const val LOG_TAG = "API_AKADEMIK"

    private val loggingInterceptor = HttpLoggingInterceptor { message ->
        android.util.Log.d(LOG_TAG, message)
    }.apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    val instance: ApiInterface by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiInterface::class.java)
    }
}
