package com.staffrakho.networkModel.employerNetworkPannel

import androidx.lifecycle.ViewModel
import com.google.gson.JsonObject
import com.staffrakho.networkModel.BaseResponse
import com.staffrakho.networkModel.SingleLiveEvent
import okhttp3.MultipartBody


class EmployerViewModel : ViewModel() {

    private val employerRepositoryImplement : EmployerRepositoryImplement = EmployerRepositoryImplement()

    fun getUserEmployerProfile(bearerToken: String): SingleLiveEvent<BaseResponse<JsonObject>> {
        return employerRepositoryImplement.getUserEmployerProfile(bearerToken)
    }

    fun getUserEmployerDashBoard(bearerToken: String): SingleLiveEvent<BaseResponse<JsonObject>> {
        return employerRepositoryImplement.getUserEmployerDashBoard(bearerToken)
    }

    fun getAllMyJobs(bearerToken: String): SingleLiveEvent<BaseResponse<JsonObject>> {
        return employerRepositoryImplement.getAllMyJobs(bearerToken)
    }

    fun updateEmployerLogo(
        bearerToken: String,
        logo: MultipartBody.Part?
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return employerRepositoryImplement.updateEmployerLogo(bearerToken, logo)
    }

    fun updateEmployerBanner(
        bearerToken: String,
        logo: MultipartBody.Part?
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return employerRepositoryImplement.updateEmployerBanner(bearerToken, logo)
    }

    fun updateEmployerInteriorPhoto(
        bearerToken: String,
        logo: MultipartBody.Part?
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return employerRepositoryImplement.updateEmployerInteriorPhoto(bearerToken, logo)
    }

    fun updateEmployerExteriorPhoto(
        bearerToken: String,
        logo: MultipartBody.Part?
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return employerRepositoryImplement.updateEmployerExteriorPhoto(bearerToken, logo)
    }

}