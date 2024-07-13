package com.staffrakho.networkModel.authNetworkPannel

import androidx.databinding.ObservableBoolean
import androidx.lifecycle.ViewModel
import com.google.gson.JsonObject
import com.staffrakho.networkModel.BaseResponse
import com.staffrakho.networkModel.SingleLiveEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject


@HiltViewModel
class AuthViewModel @Inject constructor(private val authRepository: AuthRepository) : ViewModel() {

    var isLoading = ObservableBoolean(false)

    suspend fun login(
        emailOrPhone: String,
        getPassword: String,
        userType : String
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return authRepository.login(emailOrPhone, getPassword ,userType)
    }


    suspend fun register(
        name: String,
        email: String,
        mobile: String,
        password: String,
        gender: String,
        dob: String,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return authRepository.register(name, email ,mobile , password,gender,dob)
    }



}