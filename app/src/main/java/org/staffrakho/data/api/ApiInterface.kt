package org.staffrakho.data.api

import android.util.Log
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import org.staffrakho.utility.AppConstant
import okhttp3.Interceptor
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit


class ApiInterface {

    private var apiRequestRetrofitInterface: ApiRequestRetrofitInterface

    init {

        val customLoggingInterceptor = Interceptor { chain ->
            val request = chain.request()

            // Log Request Details
            val requestBody = request.body
            val requestBuffer = Buffer()
            requestBody?.writeTo(requestBuffer)
            val requestBodyString = requestBuffer.readUtf8()

            // Proceed with the request and capture the response
            val response = chain.proceed(request)

            // Read and log the response body (Clone it first)
            val responseBody = response.body
            val responseBodyString = responseBody?.string() ?: "No response body"

            // Create a single log entry with new lines
            val logMessage = """
                🔹 API CALL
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

            // Create a new response because response body can be read only once
            response.newBuilder()
                .body(responseBodyString.toResponseBody(responseBody?.contentType()))
                .build()
        }



        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(40, TimeUnit.SECONDS)
            .readTimeout(40, TimeUnit.SECONDS)
            .writeTimeout(40, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .addInterceptor(customLoggingInterceptor)
            .build()

        val gson = GsonBuilder()
            .setLenient()
            .create()

        val retrofit = Retrofit.Builder()
            .baseUrl(AppConstant.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

        apiRequestRetrofitInterface = retrofit.create(ApiRequestRetrofitInterface::class.java)
    }

    fun signIn(emailOrPhone: String, password: String, userType: String): Call<JsonObject?> {
        return apiRequestRetrofitInterface.signIn(emailOrPhone, password, userType)
    }

    fun register(
        name: String,
        email: String,
        mobile: String,
        password: String,
        gender: String,
        dob: String,
        otp: String,
        stateId: String?,
        cityId: String?,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.register(name, email, mobile, password, gender, dob, otp, stateId, cityId)
    }

    fun employerRegister(
        name: String,
        email: String,
        mobile: String,
        password: String,
        cname: String,
        otp: String,
        stateId: String?,
        cityId: String?,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.employerRegister(
            name, email, mobile, password, cname, otp,
            stateId = stateId,
            cityId = cityId
        )
    }

    fun savedTheJob(
        bearerToken: String,
        jobID: Int,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.savedTheJob(bearerToken, jobID)
    }

    fun unSavedJob(
        bearerToken: String,
        id: Int,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.unSavedJob(
            bearerToken,
            id,
        )
    }

    fun socialLogIn(
        name: String,
        email: String,
        socialType: String,
        socialId: String,
        userType: String,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.socialLogIn(name, email, socialType, socialId, userType)
    }


    fun forgetPassword(username: String, userType: String): Call<JsonObject?> {
        return apiRequestRetrofitInterface.forgetPassword(username, userType)
    }

    fun resetPassword(
        username: String,
        userType: String,
        password: String,
        passwordConfirmation: String,
        otp: String,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.resetPassword(username, userType, password, passwordConfirmation, otp)
    }

    fun getUserProfile(
        bearerToken: String,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getUserProfile(bearerToken)
    }


    fun visitedJob(
        bearerToken: String,
        jobID: Int,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.visitedJob(
            bearerToken,
            jobID,
        )
    }

    fun getUserEmployerProfile(
        bearerToken: String,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getUserEmployerProfile(bearerToken)
    }

    fun candidateProfileView(
        bearerToken: String,
        userId:Int
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.candidateProfileView(bearerToken,userId)
    }

    fun getRecentProfiles(
        bearerToken: String,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getRecentProfiles(bearerToken)
    }

    fun getUserEmployeeDashBoard(
        bearerToken: String,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getUserEmployeeDashBoard(bearerToken)
    }

    fun getPopularCategory(
        bearerToken: String,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getPopularCategory(bearerToken)
    }

    fun editProfile(
        bearerToken: String,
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
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.editProfile(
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
            bio,
            role,
            subDistrict,
            disabilityDetails,
            ageRange,
            village,
            marritalstatus,
            jobLookingStatus,
            readyForShortTerm
        )
    }

    fun emailUpdateRequest(
        bearerToken: String, email: String, userType: String,

        ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.emailUpdateRequest(bearerToken, email, userType)
    }

    fun changePassword(
        bearerToken: String,
        currentPassword: String,
        password: String,
        passwordConfirmation: String,

        ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.changePassword(
            bearerToken,
            currentPassword,
            password,
            passwordConfirmation
        )
    }

    fun emailUpdate(
        bearerToken: String, email: String, otp: String, userType: String,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.emailUpdate(bearerToken, email, otp, userType)
    }

    fun mobileUpdateRequest(
        bearerToken: String, mobile: String, userType: String,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.mobileUpdateRequest(bearerToken, mobile, userType)
    }

    fun mobileUpdate(
        bearerToken: String, mobile: String, otp: String, userType: String,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.mobileUpdate(bearerToken, mobile, otp, userType)
    }

    fun editEmployerProfile(
        bearerToken: String,
        companyName: String,
        name: String,
        address: String,
        cityId: String?,
        zip: String,
        businessType: String?,
        stateId: String?,
        floor: String?,
        fromTime: String,
        toTime: String,
        boysFromTime: String,
        boysToTime: String,
        girlsFromTime: String,
        girlsToTime: String,
        contactNo: String,
        companyLook: String?,
        openingDays: List<String>,
        village: String?,
        selectedCategoryId:String?,
        selectedSubCategoryId:String?,
    ): Call<JsonObject?> {

        return apiRequestRetrofitInterface.editEmployerProfile(
            bearerToken,
            companyName,
            name,
            address,
            cityId,
            zip,
            businessType,
            stateId,
            floor,
            fromTime,
            toTime,
            boysFromTime,
            boysToTime,
            girlsFromTime,
            girlsToTime,
            contactNo,
            companyLook,
            openingDays,
            village,
            selectedCategoryId,
            selectedSubCategoryId
        )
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
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.addWorkExperience(
            bearerToken,
            categoryId,
            subCategoryId,
            fromDate,
            toDate,
            reasonForChange,
            shopName,
            role,
        )

    }


    fun saveJobs(
        id: Int?,
        bearerToken: String,
        title: String,
        description: String,
        categoryId: String,
        subCategoryId: String,
        address: String,
        type: String,
        experience: String,
        numberOfVacancy: String,
        gender: String,
        lastDate: String,
        stateId: String,
        cityId: String,
        profileType: String,
        salary: String,
        pinCode: String?,
        requiredEducation: String?,
        requiredSkills: String?,
        preferredCallTime: String?,
        phone: String?,
        email: String?,
        whatsapp: String?,
        directApply: Int?,
        callApply: Int?,
        messageApply: Int?,
        whatsappApply: Int?,
        emailApply:Int?,
        village: String,
        subDistrict: String,
        isShortTermJob:Int?,
        jobDuration: String?,
    ): Call<JsonObject?> {
        if (id != null) {
            return apiRequestRetrofitInterface.updateMyJobs(
                bearerToken,
                id,
                title,
                description,
                categoryId,
                subCategoryId,
                address,
                type,
                experience,
                numberOfVacancy,
                gender,
                lastDate,
                stateId,
                cityId,
                profileType,
                salary,
                pinCode,
                requiredEducation,
                requiredSkills,
                preferredCallTime,
                phone,
                email,
                whatsapp,
                directApply,
                callApply,
                messageApply,
                whatsappApply,
                emailApply,
                village,
                subDistrict,
                isShortTermJob,
                jobDuration
            )
        }else{
            return apiRequestRetrofitInterface.addJobs(
                bearerToken,
                title,
                description,
                categoryId,
                subCategoryId,
                address,
                type,
                experience,
                numberOfVacancy,
                gender,
                lastDate,
                stateId,
                cityId,
                profileType,
                salary,
                pinCode,
                requiredEducation,
                requiredSkills,
                preferredCallTime,
                phone,
                email,
                whatsapp,
                directApply,
                callApply,
                messageApply,
                whatsappApply,
                emailApply,
                village,
                subDistrict,
                isShortTermJob,
                jobDuration
            )
        }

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
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.updateWorkExperience(
            bearerToken,
            id,
            categoryId,
            subCategoryId,
            fromDate,
            toDate,
            reasonForChange,
            shopName,
            role,
        )

    }

    fun deleteWorkExperience(
        bearerToken: String,
        id: Int,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.deleteWorkExperience(
            bearerToken,
            id,
        )
    }


    fun getApplicants(
        bearerToken: String,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getApplicants(
            bearerToken,
        )
    }

    fun getVisitedProfile(
        bearerToken: String,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getVisitedProfile(
            bearerToken,
        )
    }

    fun getShortListedProfile(
        bearerToken: String,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getShortListedProfile(
            bearerToken,
        )
    }

    fun getNewProfile(
        bearerToken: String,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getNewProfile(
            bearerToken,
        )
    }

    fun deleteMyJobs(
        bearerToken: String,
        jobId: Int,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.deleteMyJobs(
            bearerToken,
            jobId,
        )
    }

    fun deleteShortListUser(
        bearerToken: String,
        jobId: Int,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.deleteShortListUser(
            bearerToken,
            jobId,
        )
    }

    fun shortListUser(
        bearerToken: String,
        userId: Int,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.shortListUser(
            bearerToken,
            userId,
        )
    }

    fun visitedUser(
        bearerToken: String,
        userId: Int,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.visitedUser(
            bearerToken,
            userId,
        )
    }

    fun changeJobStateActivate(
        bearerToken: String,
        jobId: Int,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.changeJobStateActivate(
            bearerToken,
            jobId,
        )
    }

    fun addFamilyMember(
        bearerToken: String,
        name: String,
        relation: String,
        livingWithYou: String,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.addFamilyMember(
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
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.updateFamilyMember(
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
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.deleteFamilyMember(
            bearerToken,
            id,
        )
    }


    fun getAllMyJobs(
        bearerToken: String,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getAllMyJobs(bearerToken)
    }


    fun getAllFilterList(): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getAllFilterList()
    }

    fun getEducation(bearerToken: String): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getEducation(bearerToken)
    }

    fun getStateList(bearerToken: String): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getStateList(bearerToken)
    }

    fun getCityList(bearerToken: String, stateId: String): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getCityList(bearerToken, stateId)
    }

    fun createChannelList(
        bearerToken: String,
        receiverID: String,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.createChannelList(bearerToken, receiverID)
    }


    fun sendMessage(
        bearerToken: String,
        id: Int,
        message: RequestBody?,
        attachment: MultipartBody.Part?,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.sendMessage(bearerToken, id, message, attachment)
    }

    fun deleteChannel(
        bearerToken: String,
        id: Int,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.deleteChannel(bearerToken, id)
    }

    fun deleteParticularMessage(
        bearerToken: String,
        id: Int,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.deleteParticularMessage(bearerToken, id)
    }

    fun clearAllChat(
        bearerToken: String,
        id: Int,
        toId: Int,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.clearAllChat(bearerToken, id, toId)
    }

    fun getCategoryList(bearerToken: String): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getCategoryList(bearerToken)
    }


    fun getAppliedJob(
        bearerToken: String,
        sortOrder: String,
        sortField: String,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getAppliedJob(bearerToken, sortOrder, sortField)
    }

    fun getChannelList(bearerToken: String): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getChannelList(bearerToken)
    }

    fun getChatHistory(bearerToken: String, id: Int): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getChatHistory(bearerToken, id)
    }

    fun getDashboardCounter(bearerToken: String): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getDashboardCounter(bearerToken)
    }

    fun getCMS(bearerToken: String): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getCMS(bearerToken)
    }

    fun getCMSByPageName(pageName: String): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getCMSByPageName(pageName)
    }

    fun getSubCategoryList(bearerToken: String, categoryId: String): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getSubCategoryList(bearerToken, categoryId)
    }


    fun updateProfilePicture(
        bearerToken: String, profilePicture: MultipartBody.Part?,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.updateProfilePicture(bearerToken, profilePicture)
    }


    fun submitFeedback(
        bearerToken: String,
        profilePicture: MultipartBody.Part?,
        feedback: String?
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.submitFeedback(bearerToken, profilePicture, feedback)
    }


    fun updateEmployerLogo(
        bearerToken: String, logo: MultipartBody.Part?,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.updateEmployerLogo(bearerToken, logo)
    }


    fun updateEmployerBanner(
        bearerToken: String, banner: MultipartBody.Part?,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.updateEmployerBanner(bearerToken, banner)
    }

    fun updateEmployerInteriorPhoto(
        bearerToken: String, banner: MultipartBody.Part?,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.updateEmployerInteriorPhoto(bearerToken, banner)
    }

    fun updateEmployerExteriorPhoto(
        bearerToken: String, banner: MultipartBody.Part?,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.updateEmployerExteriorPhoto(bearerToken, banner)
    }

    fun updateResume(bearerToken: String, updateResume: MultipartBody.Part?): Call<JsonObject?> {
        return apiRequestRetrofitInterface.updateResume(bearerToken, updateResume)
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
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.findJobList(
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

    fun findPerfectEmployee(
        bearerToken: String,
        stateId: String,
        cityId: String,
        pinCode: String,
        village:String,
        genderID: String,
        selectedMaritalStatusId: String,
        currentPage: String,
        profileTypeId:String,
        categoryId: String,
        subCategoryId: String,
        selectedBusinessTypeId: String,
        selectedJobPreferenceId: String,
        selectedSalaryRangeId: String,
        selectedWorkExperiencedId:String
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.findPerfectEmployee(
            bearerToken,
            stateId,
            cityId,
            pinCode,
            village,
            genderID,
            selectedMaritalStatusId,
            currentPage,
            profileTypeId,
            categoryId,
            subCategoryId,
            selectedBusinessTypeId,
            selectedJobPreferenceId,
            selectedSalaryRangeId,
            selectedWorkExperiencedId
        )
    }


    fun getRecentVisitedJobs(
        bearerToken: String,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getRecentVisitedJobs(
            bearerToken,
        )
    }

    fun getNewJobs(
        bearerToken: String,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getNewJobs(
            bearerToken,
        )
    }

    fun getFavouriteJobs(
        bearerToken: String,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getFavouriteJobs(
            bearerToken,
        )
    }

    fun getProfileMatchingJobs(
        bearerToken: String,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getProfileMatchingJobs(
            bearerToken,
        )
    }


    fun deleteAccount(
        bearerToken: String,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.deleteAccount(
            bearerToken,
        )
    }

    fun applyTheJob(
        bearerToken: String, jobId: String,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.applyTheJob(
            bearerToken, jobId
        )
    }

    fun getCompanyDetails(
        bearerToken: String, employerUserId: String,
    ): Call<JsonObject?> {
        return apiRequestRetrofitInterface.getCompanyDetails(
            bearerToken, employerUserId
        )
    }


}
