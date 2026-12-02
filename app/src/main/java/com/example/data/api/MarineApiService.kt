package com.example.data.api

import com.example.data.model.BigDataReverseGeocodeDto
import com.example.data.model.IpLocationDto
import com.example.data.model.MarineResponse
import com.example.data.model.NominatimReverseResponse
import com.example.data.model.OpenMeteoGeocodingResponse
import com.example.data.model.WeatherResponse
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface MarineApiService {

    @GET("v1/marine")
    suspend fun getMarineConditions(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("forecast_days") forecastDays: Int = 10,
        @Query("models") models: String? = "ecmwf_wam025",
        @Query("current") current: String = "wave_height,wave_direction,wave_period,wind_wave_height,wind_wave_direction,wind_wave_period,swell_wave_height,swell_wave_direction,swell_wave_period",
        @Query("hourly") hourly: String = "wave_height,wave_direction,wave_period,wind_wave_height,wind_wave_direction,wind_wave_period,swell_wave_height,swell_wave_direction,swell_wave_period",
        @Query("daily") daily: String = "wave_height_max,wave_direction_dominant,wave_period_max,wind_wave_height_max,swell_wave_height_max",
        @Query("cell_selection") cellSelection: String = "sea",
        @Query("timezone") timezone: String = "auto",
        @Query("apikey") apiKey: String? = null
    ): MarineResponse
}

interface WeatherApiService {

    @GET("v1/forecast")
    suspend fun getWeatherConditions(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("forecast_days") forecastDays: Int = 10,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,apparent_temperature,is_day,precipitation,rain,weather_code,wind_speed_10m,wind_direction_10m,wind_gusts_10m,surface_pressure,cloud_cover,cloud_cover_low,cloud_cover_mid,cloud_cover_high",
        @Query("hourly") hourly: String = "temperature_2m,precipitation_probability,precipitation,weather_code,wind_speed_10m,wind_direction_10m,wind_gusts_10m,cloud_cover",
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum,precipitation_probability_max,wind_speed_10m_max,wind_direction_10m_dominant,wind_gusts_10m_max",
        @Query("timezone") timezone: String = "auto",
        @Query("apikey") apiKey: String? = null
    ): WeatherResponse
}

interface ReverseGeocodingService {

    @GET("data/reverse-geocode-client")
    suspend fun reverseGeocode(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("localityLanguage") localityLanguage: String = "ru"
    ): BigDataReverseGeocodeDto
}

interface NominatimService {

    @Headers("User-Agent: GeoShtormMarineAndroid/1.0 (contact@geoshtorm.app)")
    @GET("reverse")
    suspend fun reverseGeocode(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("format") format: String = "json",
        @Query("zoom") zoom: Int = 10,
        @Query("addressdetails") addressDetails: Int = 1,
        @Query("accept-language") acceptLanguage: String = "ru"
    ): NominatimReverseResponse
}

interface IpLocationService {

    @GET("json/")
    suspend fun getIpLocation(): IpLocationDto
}

object ApiClient {

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    private val marineRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://marine-api.open-meteo.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
    }

    private val weatherRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
    }

    private val geocodingRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.bigdatacloud.net/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
    }

    private val nominatimRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://nominatim.openstreetmap.org/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
    }

    private val ipLocationRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://ipapi.co/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
    }

    val marineService: MarineApiService by lazy {
        marineRetrofit.create(MarineApiService::class.java)
    }

    val weatherService: WeatherApiService by lazy {
        weatherRetrofit.create(WeatherApiService::class.java)
    }

    val reverseGeocodingService: ReverseGeocodingService by lazy {
        geocodingRetrofit.create(ReverseGeocodingService::class.java)
    }

    val nominatimService: NominatimService by lazy {
        nominatimRetrofit.create(NominatimService::class.java)
    }

    val ipLocationService: IpLocationService by lazy {
        ipLocationRetrofit.create(IpLocationService::class.java)
    }
}
