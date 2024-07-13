package com.staffrakho.networkModel

import android.content.Context
import com.staffrakho.networkModel.authNetworkPannel.AuthRepository
import com.staffrakho.networkModel.authNetworkPannel.AuthRepositoryImplement
import com.staffrakho.utility.AppConstant
import com.staffrakho.utility.SessionManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    private const val BASE_URL =  AppConstant.BASE_URL

    @Provides
    @Singleton
    fun provideMyApi(@ApplicationContext context : Context): ApiRequest {

        val sessionManager = SessionManager(context)

        // Create an interceptor that adds the header
        val headerInterceptor = Interceptor { chain ->
            val originalRequest: Request = chain.request()
            val requestWithHeaders: Request = originalRequest.newBuilder()
                .header("Authorization", sessionManager.getBearerToken())
                .build()
            chain.proceed(requestWithHeaders)
        }

        val loggingInterceptor = HttpLoggingInterceptor().apply {
            this.level = HttpLoggingInterceptor.Level.BODY
        }

        val okHttpClient = OkHttpClient().newBuilder()
            .connectTimeout(40, TimeUnit.SECONDS)
            .readTimeout(40, TimeUnit.SECONDS)
            .writeTimeout(40, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .addInterceptor(loggingInterceptor)
            .addInterceptor(headerInterceptor)
            .build()

        return  Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiRequest::class.java)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(api : ApiRequest) : AuthRepository {
        return AuthRepositoryImplement(api)
    }


}