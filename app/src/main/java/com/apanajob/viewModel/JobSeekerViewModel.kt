package com.apanajob.viewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apanajob.data.api.ApiRequestRetrofitInterface
import com.google.gson.JsonObject
import com.apanajob.data.models.BaseResponse
import com.apanajob.data.models.SingleLiveEvent
import com.apanajob.data.repository.JobSeekerRepository
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class JobSeekerViewModel() : ViewModel() {

    private val repository: JobSeekerRepository = JobSeekerRepository()
    private val _userProfile = MutableLiveData<BaseResponse<JsonObject>>()
    val userProfile: LiveData<BaseResponse<JsonObject>> = _userProfile

    fun editProfile(
        bearerToken: String,
        name: String,
        dob: String,
        gender: String?,
        stateId: String?,
        cityId: String?,
        address: String,
        zip: String,
        skills: String,
        transportFacility: String?,
        physicallyFit: String?,
        disability: String?,
        profileType: String?,
        bio: String,
        role: String,
        subDistrict: String,
        disabilityDetails: String,
        ageRange: String?,
        village: String,
        marritalstatus: String?,
        jobLookingStatus: String?,
        readyForShortTerm: String?,
        workExperienceId: String?,
        salaryExpectationId: String?,
        jobPreferenceId: String?,
        experiencedBusinessTypeId: String?
    ) {
        viewModelScope.launch {
            val response = repository.editProfile(
                bearerToken,
                name,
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
                bio,
                role,
                subDistrict,
                disabilityDetails,
                ageRange,
                village,
                marritalstatus,
                jobLookingStatus,
                readyForShortTerm,
                workExperienceId,
                salaryExpectationId,
                jobPreferenceId,
                experiencedBusinessTypeId
            )
            response.enqueue(object : Callback<BaseResponse<JsonObject>> {
                override fun onResponse(call: Call<BaseResponse<JsonObject>>, response: Response<BaseResponse<JsonObject>>) {
                    if (response.isSuccessful) {
                        _userProfile.value = response.body()
                    } else {
                        // Handle error
                        Log.d("spsoni", response.body().toString())
                    }
                }

                override fun onFailure(call: Call<BaseResponse<JsonObject>>, t: Throwable) {
                    Log.d("spsoni_error", t.toString())
                }
            })
        }
    }



    fun getUserProfile(bearerToken: String): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.getUserProfile(bearerToken)
    }

    fun savedTheJob(
        bearerToken: String,
        jobID: Int,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.savedTheJob(bearerToken, jobID)
    }


    fun unSavedJob(
        bearerToken: String,
        jobID: Int,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.unSavedJob(bearerToken, jobID)
    }


    fun visitedJob(
        bearerToken: String,
        jobID: Int,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.visitedJob(bearerToken, jobID)
    }

    fun getUserEmployerProfile(bearerToken: String): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.getUserEmployerProfile(bearerToken)
    }


    fun getPopularCategory(bearerToken: String): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.getPopularCategory(bearerToken)
    }



    fun addWorkExperience(
        bearerToken: String,
        categoryId: String,
        subCategoryId: String,
        fromDate: String,
        toDate: String,
        reasonForChange: String,
        shopName: String,
        role: String,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.addWorkExperience(
            bearerToken,
            categoryId,
            subCategoryId,
            fromDate,
            toDate,
            reasonForChange,
            shopName,
            role
        )
    }

    fun updateWorkExperience(
        bearerToken: String,
        id: Int,
        categoryId: String,
        subCategoryId: String,
        fromDate: String,
        toDate: String,
        reasonForChange: String,
        shopName: String,
        role: String,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.updateWorkExperience(
            bearerToken,
            id,
            categoryId,
            subCategoryId,
            fromDate,
            toDate,
            reasonForChange,
            shopName,
            role
        )
    }

    fun deleteWorkExperience(
        bearerToken: String,
        id: Int,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.deleteWorkExperience(
            bearerToken,
            id,
        )
    }


    fun addFamilyMember(
        bearerToken: String,
        name: String,
        relation: String,
        livingWithYou: String,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.addFamilyMember(
            bearerToken,
            name,
            relation,
            livingWithYou,
        )
    }

    fun updateFamilyMember(
        bearerToken: String,
        id: Int,
        name: String,
        relation: String,
        livingWithYou: String,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.updateFamilyMember(
            bearerToken,
            id,
            name,
            relation,
            livingWithYou,
        )
    }

    fun deleteFamilyMember(
        bearerToken: String,
        id: Int,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.deleteFamilyMember(
            bearerToken,
            id,
        )
    }

    fun getAllFilterList(): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.getAllFilterList()
    }

    fun getStateList(bearerToken: String): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.getStateList(bearerToken)
    }


    fun getCityList(
        bearerToken: String,
        stateId: String,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.getCityList(bearerToken, stateId)
    }


    fun getCategoryList(bearerToken: String): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.getCategoryList(bearerToken)
    }


    fun getRecentVisitedJobs(bearerToken: String): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.getRecentVisitedJobs(bearerToken)
    }

    fun getNewJobs(bearerToken: String): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.getNewJobs(bearerToken)
    }

    fun getFavouriteJobs(bearerToken: String): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.getFavouriteJobs(bearerToken)
    }

    fun getProfileMatchingJobs(bearerToken: String): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.getProfileMatchingJobs(bearerToken)
    }


    fun getSubCategoryList(
        bearerToken: String,
        categoryId: String,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.getSubCategoryList(bearerToken, categoryId)
    }

    fun updateProfilePicture(
        bearerToken: String,
        profilePicture: MultipartBody.Part?,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.updateProfilePicture(bearerToken, profilePicture)
    }

    fun updateResume(
        bearerToken: String, pdfPart: MultipartBody.Part?,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.updateResume(bearerToken, pdfPart)
    }

    fun sendMessage(
        bearerToken: String,
        id: Int,
        message: RequestBody?,
        attachment: MultipartBody.Part?,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.sendMessage(bearerToken, id, message, attachment)
    }

    fun deleteChannel(
        bearerToken: String,
        id: Int,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.deleteChannel(bearerToken, id)
    }

    fun deleteParticularMessage(
        bearerToken: String,
        id: Int,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.deleteParticularMessage(bearerToken, id)
    }

    fun clearAllChat(
        bearerToken: String,
        id: Int,
        toId: Int,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.clearAllChat(bearerToken, id, toId)
    }

    fun findJobList(
        bearerToken: String,
        categoryId: String,
        subCategoryId: String,
        jobType: String,
        stateId: String,
        cityId: String,
        gender: String,
        salary: String,
        zip: String,
        businessType: String,
        companyLook: String,
        currentPage: String,
        sortOrder: String,
        sortField: String,
        workExperienceId: String,
        profileTypeId: String,
        village: String,
        subDistrict: String

        ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.findJobList(
            bearerToken,
            categoryId,
            subCategoryId,
            jobType,
            stateId,
            cityId,
            gender,
            salary,
            zip,
            businessType,
            companyLook,
            currentPage,
            sortOrder,
            sortField,
            workExperienceId,
            profileTypeId,
            village,
            subDistrict
        )
    }

    fun deleteAccount(bearerToken: String): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.deleteAccount(
            bearerToken,
        )
    }

    fun getCMS(bearerToken: String): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.getCMS(
            bearerToken,
        )
    }

    fun getAppliedJob(
        bearerToken: String,
        sortOrder: String,
        sortField: String,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.getAppliedJob(bearerToken, sortOrder, sortField)
    }

    fun getChannelList(bearerToken: String): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.getChannelList(bearerToken)
    }

    fun getChatHistory(bearerToken: String, id: Int): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.getChatHistory(bearerToken, id)
    }

    fun getDashboardCounter(bearerToken: String): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.getDashboardCounter(bearerToken)
    }

    fun applyTheJob(bearerToken: String, jobId: String): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.applyTheJob(bearerToken, jobId)
    }

    fun getCompanyDetails(
        bearerToken: String,
        employerUserId: String,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.getCompanyDetails(bearerToken, employerUserId)
    }


    fun emailUpdateRequest(
        bearerToken: String,
        email: String,
        userType: String,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.emailUpdateRequest(bearerToken, email, userType)
    }

    fun changePassword(
        bearerToken: String,
        currentPassword: String,
        password: String,
        passwordConfirmation: String,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.changePassword(
            bearerToken, currentPassword, password, passwordConfirmation
        )
    }

    fun emailUpdate(
        bearerToken: String,
        email: String,
        otp: String,
        userType: String,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.emailUpdate(bearerToken, email, otp, userType)
    }

    fun mobileUpdateRequest(
        bearerToken: String,
        mobile: String,
        userType: String,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.mobileUpdateRequest(bearerToken, mobile, userType)
    }

    fun mobileUpdate(
        bearerToken: String,
        mobile: String,
        otp: String,
        userType: String,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.mobileUpdate(bearerToken, mobile, otp, userType)
    }


}