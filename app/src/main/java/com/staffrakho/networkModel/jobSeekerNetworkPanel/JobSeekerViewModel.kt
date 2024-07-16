package com.staffrakho.networkModel.jobSeekerNetworkPanel

import androidx.lifecycle.ViewModel
import com.google.gson.JsonObject
import com.staffrakho.networkModel.BaseResponse
import com.staffrakho.networkModel.SingleLiveEvent


class JobSeekerViewModel : ViewModel() {

    private val jobSeekerRepositoryImplement = JobSeekerRepositoryImplement()


    fun getUserProfile(bearerToken :String): SingleLiveEvent<BaseResponse<JsonObject>> {
        return jobSeekerRepositoryImplement.getUserProfile(bearerToken)
    }

    fun getAllJobs(bearerToken :String): SingleLiveEvent<BaseResponse<JsonObject>> {
        return jobSeekerRepositoryImplement.getAllJobs(bearerToken)
    }



}