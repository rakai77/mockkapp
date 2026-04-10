package com.example.mockapp.di

import com.example.mockapp.data.api.ApiService
import com.example.mockapp.data.api.MockInterceptor
import com.example.mockapp.data.api.NetworkConfig
import com.example.mockapp.data.repository.AuthRepository
import com.example.mockapp.ui.login.LoginViewModel
import com.example.mockapp.ui.otp.OtpViewModel
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

val networkModule = module {

    single {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val builder = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)

        // Tambahkan MockInterceptor jika USE_MOCK = true
        if (NetworkConfig.USE_MOCK) {
            builder.addInterceptor(MockInterceptor())
        }

        builder.build()
    }

    single {
        Retrofit.Builder()
            .baseUrl(NetworkConfig.BASE_URL)
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    single<ApiService> {
        get<Retrofit>().create(ApiService::class.java)
    }
}

val repositoryModule = module {
    single { AuthRepository(get()) }
}

val viewModelModule = module {
    viewModel { LoginViewModel(get()) }
    viewModel { OtpViewModel(get()) }
}

val appModules = listOf(networkModule, repositoryModule, viewModelModule)
