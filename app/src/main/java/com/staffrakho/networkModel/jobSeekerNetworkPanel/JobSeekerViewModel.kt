package com.staffrakho.networkModel.jobSeekerNetworkPanel

import androidx.lifecycle.ViewModel
import com.google.gson.JsonObject
import com.staffrakho.networkModel.BaseResponse
import com.staffrakho.networkModel.SingleLiveEvent
import okhttp3.MultipartBody


class JobSeekerViewModel : ViewModel() {

    private val jobSeekerRepositoryImplement = JobSeekerRepositoryImplement()


    fun getUserProfile(bearerToken: String): SingleLiveEvent<BaseResponse<JsonObject>> {
        return jobSeekerRepositoryImplement.getUserProfile(bearerToken)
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
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return jobSeekerRepositoryImplement.editProfile(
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
            bio)
    }

    fun getAllJobs(bearerToken: String): SingleLiveEvent<BaseResponse<JsonObject>> {
        return jobSeekerRepositoryImplement.getAllJobs(bearerToken)
    }

    fun getAllFilterList(bearerToken: String): SingleLiveEvent<BaseResponse<JsonObject>> {
        return jobSeekerRepositoryImplement.getAllFilterList(bearerToken)
    }

    fun getStateList(bearerToken: String): SingleLiveEvent<BaseResponse<JsonObject>> {
        return jobSeekerRepositoryImplement.getStateList(bearerToken)
    }


    fun getCityList(
        bearerToken: String,
        stateId: String
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return jobSeekerRepositoryImplement.getCityList(bearerToken, stateId)
    }

    fun updateProfilePicture(
        bearerToken: String,
        profilePicture: MultipartBody.Part?
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return jobSeekerRepositoryImplement.updateProfilePicture(bearerToken, profilePicture)
    }

    fun updateResume(
        bearerToken: String, pdfPart: MultipartBody.Part?
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return jobSeekerRepositoryImplement.updateResume(bearerToken, pdfPart)
    }


}