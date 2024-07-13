package com.staffrakho.networkModel.authNetworkPannel

import com.google.gson.JsonObject
import com.staffrakho.networkModel.BaseResponse
import com.staffrakho.networkModel.SingleLiveEvent

interface AuthRepository {

    suspend fun login(
        emailOrPhone: String,
        getPassword: String,
        userType: String,
    ): SingleLiveEvent<BaseResponse<JsonObject>>


    suspend fun register(
        name: String,
        email: String,
        mobile: String,
        password: String,
        gender: String,
        dob: String,
    ): SingleLiveEvent<BaseResponse<JsonObject>>

}
