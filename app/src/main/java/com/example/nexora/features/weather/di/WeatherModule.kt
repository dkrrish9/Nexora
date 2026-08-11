package com.example.nexora.features.weather.di

import android.content.Context
import com.example.nexora.features.weather.data.location.WeatherLocationProvider
import com.example.nexora.features.weather.data.remote.OpenMeteoApiService
import com.example.nexora.features.weather.data.repository.WeatherRepositoryImpl
import com.example.nexora.features.weather.domain.repository.WeatherRepository
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class WeatherModule {

    @Binds
    @Singleton
    abstract fun bindWeatherRepository(
        impl: WeatherRepositoryImpl
    ): WeatherRepository

    companion object {

        @Provides
        @Singleton
        fun provideFusedLocationProviderClient(
            @ApplicationContext context: Context
        ): FusedLocationProviderClient {
            return LocationServices.getFusedLocationProviderClient(context)
        }

        @Provides
        @Singleton
        @Named("openMeteoRetrofit")
        fun provideOpenMeteoRetrofit(): Retrofit {
            val moshi = Moshi.Builder()
                .add(KotlinJsonAdapterFactory())
                .build()

            return Retrofit.Builder()
                .baseUrl("https://api.open-meteo.com/")
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
        }

        @Provides
        @Singleton
        fun provideOpenMeteoApiService(
            @Named("openMeteoRetrofit") retrofit: Retrofit
        ): OpenMeteoApiService {
            return retrofit.create(OpenMeteoApiService::class.java)
        }

        @Provides
        @Singleton
        fun provideWeatherLocationProvider(
            @ApplicationContext context: Context,
            fusedLocationClient: FusedLocationProviderClient
        ): WeatherLocationProvider {
            return WeatherLocationProvider(context, fusedLocationClient)
        }
    }
}
