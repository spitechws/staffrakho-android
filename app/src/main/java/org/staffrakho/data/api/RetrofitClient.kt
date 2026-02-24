package org.staffrakho.data.api

import android.util.Log
import org.staffrakho.utility.AppConstant
import com.google.gson.GsonBuilder
import okhttp3.*
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private val customLoggingInterceptor = Interceptor { chain ->
        val request = chain.request()

        // Log request
        val requestBody = request.body
        val requestBuffer = okio.Buffer()
        requestBody?.writeTo(requestBuffer)
        val requestBodyString = requestBuffer.readUtf8()

        // Proceed with request
        val response = chain.proceed(request)

        val responseBody = response.body
        val contentType = responseBody?.contentType()
        val responseBodyString = responseBody?.string() ?: "No response body"

        // Log full details
        val logMessage = """
            🔹 RetrofitClient
            ➡️ URL: ${request.url}
            ➡️ Method: ${request.method}
            ➡️ Headers: ${request.headers}
            ➡️ Body: $requestBodyString
            ------------------------------------------------------
            🔹 API RESPONSE
            ⬅️ Code: ${response.code}
            ⬅️ Body: $responseBodyString
        """.trimIndent()

        Log.d("API_LOG", logMessage)

        // Rebuild the response with a fresh response body
        val newResponseBody = responseBodyString.toResponseBody(contentType)
        response.newBuilder().body(newResponseBody).build()
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(40, TimeUnit.SECONDS)
        .readTimeout(40, TimeUnit.SECONDS)
        .writeTimeout(40, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .addInterceptor(customLoggingInterceptor)
        .build()

    private val gson = GsonBuilder()
        .setLenient()
        .create()

    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(AppConstant.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}
