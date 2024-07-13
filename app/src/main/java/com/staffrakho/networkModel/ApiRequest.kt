package com.staffrakho.networkModel

import com.google.gson.JsonObject
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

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
    @POST("sign-up")
    @FormUrlEncoded
    fun register(
        @Field("name") name: String,
        @Field("email") email: String,
        @Field("mobile") mobile: String,
        @Field("password") password: String,
        @Field("gender") gender: String,
        @Field("dob") dob: String,
    ): Call<JsonObject?>


    @GET("get-online-status")
    fun getOnlineStatus(): Call<JsonObject?>

}