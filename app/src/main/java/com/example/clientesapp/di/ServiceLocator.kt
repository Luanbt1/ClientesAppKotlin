package com.example.clientesapp.di

import android.content.Context
import com.example.clientesapp.data.data.local.AppDatabase
import com.example.clientesapp.data.data.remote.ClientApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory


object ServiceLocator {
    private var retrofit: Retrofit? = null


    private fun provideOkHttp(): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()


    fun provideApi(): ClientApi {
        val r = retrofit ?: Retrofit.Builder()
            .baseUrl("https://jsonplaceholder.typicode.com/")
            .client(provideOkHttp())
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .also { retrofit = it }
        return r.create(ClientApi::class.java)
    }


    fun provideDb(context: Context) = AppDatabase.get(context)
}