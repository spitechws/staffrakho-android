package com.staffrakho.networkModel

import com.google.gson.JsonObject
import com.staffrakho.utility.AppConstant
import okhttp3.Interceptor
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query
import java.util.concurrent.TimeUnit


class ApiInterface {

    private var apiRequest: ApiRequest

    init {

        // Create an interceptor that adds the header
        val headerInterceptor = Interceptor { chain ->
            val originalRequest: Request = chain.request()
            val requestWithHeaders: Request = originalRequest.newBuilder()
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

        val retrofit = Retrofit.Builder()
            .baseUrl(AppConstant.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        apiRequest = retrofit.create(ApiRequest::class.java)


    }

    fun signIn(emailOrPhone: String, password: String, userType: String): Call<JsonObject?> {
        return apiRequest.signIn(emailOrPhone, password, userType)
    }

    fun register(
        name: String,
        email: String,
        mobile: String,
        password: String,
        gender: String,
        dob: String
    ): Call<JsonObject?> {
        return apiRequest.register(name, email, mobile, password, gender, dob)
    }

    fun forgetPassword(username: String, userType: String): Call<JsonObject?> {
        return apiRequest.forgetPassword(username, userType)
    }

    fun resetPassword(
        username: String,
        userType: String,
        password: String,
        passwordConfirmation: String,
        otp: String
    ): Call<JsonObject?> {
        return apiRequest.resetPassword(username, userType, password, passwordConfirmation, otp)
    }

    fun getUserProfile(
        bearerToken: String
    ): Call<JsonObject?> {
        return apiRequest.getUserProfile(bearerToken)
    }

    fun editProfile(
        bearerToken: String,
        dob: String,
        gender: String,
        stateId: String,
        cityId: String,
        address: String,
        zip: String,
        skills: String,
        transportFacility: String,
        physicallyFit: String,
        disability: String,
        profileType: String,
        bio: String,
    ): Call<JsonObject?> {
        return apiRequest.editProfile(
            bearerToken,
            dob,
            gender,
            stateId,
            cityId,
            address,
            zip,
            skills,
            transportFacility,
            physicallyFit,
            disability,
            profileType,
            bio
        )
    }


    fun getAllJobs(
        bearerToken: String
    ): Call<JsonObject?> {
        return apiRequest.getAllJobs(bearerToken)
    }

    fun getAllFilterList(bearerToken: String): Call<JsonObject?> {
        return apiRequest.getAllFilterList(bearerToken)
    }

    fun getStateList(bearerToken: String): Call<JsonObject?> {
        return apiRequest.getStateList(bearerToken)
    }

    fun getCityList(bearerToken: String, stateId: String): Call<JsonObject?> {
        return apiRequest.getCityList(bearerToken, stateId)
    }


    fun updateProfilePicture(
        bearerToken: String,
        profilePicture: MultipartBody.Part?
    ): Call<JsonObject?> {
        return apiRequest.updateProfilePicture(bearerToken, profilePicture)
    }

    fun updateResume(bearerToken: String, updateResume: MultipartBody.Part?): Call<JsonObject?> {
        return apiRequest.updateResume(bearerToken, updateResume)
    }


}


interface ApiRequest {

    @Headers("Accept: application/json")
    @POST("login")
    @FormUrlEncoded
    fun signIn(
        @Field("username") emailOrPhone: String,
        @Field("password") password: String,
        @Field("user_type") userType: String,
    ): Call<JsonObject?>


    @Headers("Accept: application/json")
    @POST("register")
    @FormUrlEncoded
    fun register(
        @Field("name") name: String,
        @Field("email") email: String,
        @Field("mobile") mobile: String,
        @Field("password") password: String,
        @Field("gender") gender: String,
        @Field("dob") dob: String,
    ): Call<JsonObject?>


    @Headers("Accept: application/json")
    @POST("forgot-password")
    @FormUrlEncoded
    fun forgetPassword(
        @Field("username") userName: String,
        @Field("user_type") userType: String,
    ): Call<JsonObject?>

    @Headers("Accept: application/json")
    @POST("reset-password")
    @FormUrlEncoded
    fun resetPassword(
        @Field("username") userName: String,
        @Field("user_type") userType: String,
        @Field("password") password: String,
        @Field("password_confirmation") passwordConfirmation: String,
        @Field("otp") otp: String,
    ): Call<JsonObject?>

    @Headers("Accept: application/json")
    @PATCH("jobseeker/personal-details")
    @FormUrlEncoded
    fun editProfile(
        @Header("Authorization") bearerToken: String,
        @Field("dob") userName: String,
        @Field("gender") gender: String,
        @Field("state_id") stateId: String,
        @Field("city_id") cityId: String,
        @Field("address") address: String,
        @Field("zip") zip: String,
        @Field("skills") skills: String,
        @Field("transport_facility") transportFacility: String,
        @Field("physically_fit") physicallyFit: String,
        @Field("disability") disability: String,
        @Field("profile_type") profileType: String,
        @Field("bio") bio: String,
    ): Call<JsonObject?>


    @GET("jobseeker/profile")
    fun getUserProfile(
        @Header("Authorization") bearerToken: String,
    ): Call<JsonObject?>

    @GET("jobseeker/profile")
    fun getAllJobs(
        @Header("Authorization") bearerToken: String,
    ): Call<JsonObject?>

    @GET("data/all")
    fun getAllFilterList(
        @Header("Authorization") bearerToken: String,
    ): Call<JsonObject?>

    @GET("data/state")
    fun getStateList(
        @Header("Authorization") bearerToken: String,
    ): Call<JsonObject?>


    @GET("data/city")
    fun getCityList(
        @Header("Authorization") bearerToken: String,
        @Query("state_id") stateId: String,
    ): Call<JsonObject?>


    @POST("jobseeker/photo")
    @Multipart
    fun updateProfilePicture(
        @Header("Authorization") bearerToken: String,
        @Part avatar: MultipartBody.Part?
    ): Call<JsonObject?>


    @POST("jobseeker/resume")
    @Multipart
    fun updateResume(
        @Header("Authorization") bearerToken: String,
        @Part resume: MultipartBody.Part?
    ): Call<JsonObject?>

}