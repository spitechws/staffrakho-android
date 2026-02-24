package org.staffrakho.data.api

import com.google.gson.JsonObject
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.DELETE
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiRequestRetrofitInterface {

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
        @Field("otp") otp: String,
        @Field("state_id") stateId: String?,
        @Field("city_id") cityId: String?,
    ): Call<JsonObject?>


    @Headers("Accept: application/json")
    @POST("employer-register")
    @FormUrlEncoded
    fun employerRegister(
        @Field("name") name: String,
        @Field("email") email: String,
        @Field("mobile") mobile: String,
        @Field("password") password: String,
        @Field("cname") gender: String,
        @Field("otp") otp: String,
        @Field("state_id") stateId: String?,
        @Field("city_id") cityId: String?,
    ): Call<JsonObject?>

    @Headers("Accept: application/json")
    @POST("social-login")
    @FormUrlEncoded
    fun socialLogIn(
        @Field("name") name: String,
        @Field("email") email: String,
        @Field("social_type") socialType: String,
        @Field("social_id") socialId: String,
        @Field("user_type") userType: String,
    ): Call<JsonObject?>

    @POST("jobseeker/favorite-job")
    @FormUrlEncoded
    fun savedTheJob(
        @Header("Authorization") bearerToken: String,
        @Field("job_id") jobId: Int,
    ): Call<JsonObject?>

    @DELETE("jobseeker/favorite-job/{id}")
    fun unSavedJob(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: Int,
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
        @Field("gender") gender: String?,
        @Field("state_id") stateId: String?,
        @Field("city_id") cityId: String?,
        @Field("address") address: String,
        @Field("zip") zip: String,
        @Field("skills") skills: String,
        @Field("transport_facility") transportFacility: String?,
        @Field("physically_fit") physicallyFit: String?,
        @Field("disability") disability: String?,
        @Field("profile_type") profileType: String?,
        @Field("bio") bio: String,
        @Field("role") role: String,
        @Field("sub_district") subDistrict: String,
        @Field("disability_details") disabilityDetails: String,
        @Field("age_range") ageRange: String?,
        @Field("village") village: String,
        @Field("marrital_status") marritalstatus: String?,
        @Field("job_looking_status") jobLookingStatus: String?,
        @Field("interested_for_short_term_jobs") readyForShortTerm: String?,
    ): Call<JsonObject?>

    @Headers("Accept: application/json")
    @PATCH("employer/profile")
    @FormUrlEncoded
    fun editEmployerProfile(
        @Header("Authorization") bearerToken: String,
        @Field("cname") companyName: String,
        @Field("name") name: String,
        @Field("address") address: String,
        @Field("city_id") cityId: String?,
        @Field("zip") zip: String,
        @Field("business_type") businessType: String?,
        @Field("state_id") stateId: String?,
        @Field("floor") floor: String?,
        @Field("from_time") fromTime: String,
        @Field("to_time") toTime: String,
        @Field("boys_from_time") boysFromTime: String,
        @Field("boys_to_time") boysToTime: String,
        @Field("girls_from_time") girlsFromTime: String,
        @Field("girls_to_time") girlsToTime: String,
        @Field("contact_no") contactNo: String,
        @Field("company_look") companyLook: String?,
        @Field("opening_days[]") openingDays: List<String>,
        @Field("village") village: String?,
        @Field("category_id") selectedCategoryId: String?,
        @Field("sub_category_id") selectedSubCategoryId: String?,
    ): Call<JsonObject?>


    @POST("account/email-update-request")
    @FormUrlEncoded
    fun emailUpdateRequest(
        @Header("Authorization") bearerToken: String,
        @Field("email") email: String,
        @Field("user_type") userType: String,
    ): Call<JsonObject?>

    @PATCH("account/change-password")
    @FormUrlEncoded
    fun changePassword(
        @Header("Authorization") bearerToken: String,
        @Field("current_password") currentPassword: String,
        @Field("password") password: String,
        @Field("password_confirmation") passwordConfirmation: String,
    ): Call<JsonObject?>


    @PATCH("account/email-update")
    @FormUrlEncoded
    fun emailUpdate(
        @Header("Authorization") bearerToken: String,
        @Field("email") email: String,
        @Field("otp") otp: String,
        @Field("user_type") userType: String,
    ): Call<JsonObject?>

    @POST("account/mobile-update-request")
    @FormUrlEncoded
    fun mobileUpdateRequest(
        @Header("Authorization") bearerToken: String,
        @Field("mobile") mobile: String,
        @Field("user_type") userType: String,
    ): Call<JsonObject?>

    @PATCH("account/mobile-update")
    @FormUrlEncoded
    fun mobileUpdate(
        @Header("Authorization") bearerToken: String,
        @Field("mobile") mobile: String,
        @Field("otp") otp: String,
        @Field("user_type") userType: String,
    ): Call<JsonObject?>


    @Headers("Accept: application/json")
    @POST("jobseeker/work-experience")
    @FormUrlEncoded
    fun addWorkExperience(
        @Header("Authorization") bearerToken: String,
        @Field("category_id") categoryId: String,
        @Field("sub_category_id") subCategoryId: String,
        @Field("from_date") fromDate: String,
        @Field("to_date") toDate: String,
        @Field("reason_for_change") reasonForChange: String,
        @Field("shop_name") shopName: String,
        @Field("role") role: String,
    ): Call<JsonObject?>

    @Headers("Accept: application/json")
    @POST("employer/job")
    @FormUrlEncoded
    fun addJobs(
        @Header("Authorization") bearerToken: String,
        @Field("title") title: String,
        @Field("description") description: String,
        @Field("category_id") categoryId: String?,
        @Field("sub_category_id") subCategoryId: String?,
        @Field("address") address: String,
        @Field("type") type: String,
        @Field("experience") experience: String,
        @Field("number_of_vacancy") numberOfVacancy: String,
        @Field("gender") gender: String,
        @Field("last_date") lastDate: String,
        @Field("state_id") stateId: String?,
        @Field("city_id") cityId: String?,
        @Field("profile_type") profileType: String?,
        @Field("salary") salary: String?,
        @Field("pin_code") pinCode: String?,
        @Field("required_education") requiredEducation: String?,
        @Field("required_skills") requiredSkills: String?,
        @Field("preferred_call_time") preferredCallTime: String?,
        @Field("phone") phone: String?,
        @Field("email") email: String?,
        @Field("whatsapp") whatsapp: String?,
        @Field("direct_apply") directApply: Int?,
        @Field("call_apply") callApply: Int?,
        @Field("message_apply") messageApply: Int?,
        @Field("whatsapp_apply") whatsappApply: Int?,
        @Field("email_apply") emailApply: Int?,
        @Field("village") village: String,
        @Field("sub_district") subDistrict: String,
        @Field("is_short_term_job") isShortTermJob: Int?,
        @Field("job_duration") jobDuration: String?,
    ): Call<JsonObject?>

    @Headers("Accept: application/json")
    @PATCH("jobseeker/work-experience/{id}")
    @FormUrlEncoded
    fun updateWorkExperience(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: Int,
        @Field("category_id") categoryId: String,
        @Field("sub_category_id") subCategoryId: String,
        @Field("from_date") fromDate: String,
        @Field("to_date") toDate: String,
        @Field("reason_for_change") reasonForChange: String,
        @Field("shop_name") shopName: String,
        @Field("role") role: String,
    ): Call<JsonObject?>

    @Headers("Accept: application/json")
    @PATCH("employer/job/{id}")
    @FormUrlEncoded
    fun updateMyJobs(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: Int,
        @Field("title") title: String,
        @Field("description") description: String,
        @Field("category_id") categoryId: String?,
        @Field("sub_category_id") subCategoryId: String?,
        @Field("address") address: String,
        @Field("type") type: String,
        @Field("experience") experience: String,
        @Field("number_of_vacancy") numberOfVacancy: String,
        @Field("gender") gender: String,
        @Field("last_date") lastDate: String,
        @Field("state_id") stateId: String?,
        @Field("city_id") cityId: String?,
        @Field("profile_type") profileType: String?,
        @Field("salary") salary: String?,
        @Field("pin_code") pinCode: String?,
        @Field("required_education") requiredEducation: String?,
        @Field("required_skills") requiredSkills: String?,
        @Field("preferred_call_time") preferredCallTime: String?,
        @Field("phone") phone: String?,
        @Field("email") email: String?,
        @Field("whatsapp") whatsapp: String?,
        @Field("direct_apply") directApply: Int?,
        @Field("call_apply") callApply: Int?,
        @Field("message_apply") messageApply: Int?,
        @Field("whatsapp_apply") whatsappApply: Int?,
        @Field("email_apply") emailApply: Int?,
        @Field("village") village: String,
        @Field("sub_district") subDistrict: String,
        @Field("is_short_term_job") isShortTermJob: Int?,
        @Field("job_duration") jobDuration: String?,
        ): Call<JsonObject?>

    @Headers("Accept: application/json")
    @DELETE("jobseeker/work-experience/{id}")
    fun deleteWorkExperience(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: Int,
    ): Call<JsonObject?>

    @Headers("Accept: application/json")
    @GET("employer/applicants")
    fun getApplicants(
        @Header("Authorization") bearerToken: String,
    ): Call<JsonObject?>

    @Headers("Accept: application/json")
    @GET("profile/visited-profiles")
    fun getVisitedProfile(
        @Header("Authorization") bearerToken: String,
    ): Call<JsonObject?>

    @Headers("Accept: application/json")
    @GET("profile/shortlisted-profiles")
    fun getShortListedProfile(
        @Header("Authorization") bearerToken: String,
    ): Call<JsonObject?>

    @Headers("Accept: application/json")
    @GET("profile/new-profiles")
    fun getNewProfile(
        @Header("Authorization") bearerToken: String,
    ): Call<JsonObject?>

    @Headers("Accept: application/json")
    @DELETE("employer/job/{id}")
    fun deleteMyJobs(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: Int,
    ): Call<JsonObject?>

    @Headers("Accept: application/json")
    @DELETE("profile/shortlisted-profiles/{id}")
    fun deleteShortListUser(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: Int,
    ): Call<JsonObject?>

    @Headers("Accept: application/json")
    @POST("profile/shortlisted-profiles")
    @FormUrlEncoded
    fun shortListUser(
        @Header("Authorization") bearerToken: String,
        @Field("jobseeker_id") id: Int,
    ): Call<JsonObject?>

    @Headers("Accept: application/json")
    @POST("profile/visited-profiles")
    @FormUrlEncoded
    fun visitedUser(
        @Header("Authorization") bearerToken: String,
        @Field("jobseeker_id") id: Int,
    ): Call<JsonObject?>

    @Headers("Accept: application/json")
    @POST("jobseeker/visited-job")
    @FormUrlEncoded
    fun visitedJob(
        @Header("Authorization") bearerToken: String,
        @Field("job_id") id: Int,
    ): Call<JsonObject?>

    @Headers("Accept: application/json")
    @PATCH("employer/job-status-update/{id}")
    fun changeJobStateActivate(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: Int,
    ): Call<JsonObject?>


    @Headers("Accept: application/json")
    @POST("jobseeker/family")
    @FormUrlEncoded
    fun addFamilyMember(
        @Header("Authorization") bearerToken: String,
        @Field("name") name: String,
        @Field("relation") relation: String,
        @Field("living_with_you") livingWithYou: String,
    ): Call<JsonObject?>

    @Headers("Accept: application/json")
    @PATCH("jobseeker/family/{id}")
    @FormUrlEncoded
    fun updateFamilyMember(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: Int,
        @Field("name") name: String,
        @Field("relation") relation: String,
        @Field("living_with_you") livingWithYou: String,
    ): Call<JsonObject?>


    @Headers("Accept: application/json")
    @DELETE("jobseeker/family/{id}")
    fun deleteFamilyMember(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: Int,
    ): Call<JsonObject?>

    @GET("jobseeker/profile")
    fun getUserProfile(
        @Header("Authorization") bearerToken: String,
    ): Call<JsonObject?>

    @GET("employer/profile")
    fun getUserEmployerProfile(
        @Header("Authorization") bearerToken: String,
    ): Call<JsonObject?>


    @GET("profile/view/{id}")
    fun candidateProfileView(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: Int,
    ): Call<JsonObject?>

    @GET("profile/recent-profiles")
    fun getRecentProfiles(
        @Header("Authorization") bearerToken: String,
    ): Call<JsonObject?>

    @GET("employer/dashboard")
    fun getUserEmployeeDashBoard(
        @Header("Authorization") bearerToken: String,
    ): Call<JsonObject?>

    @GET("popular-categories")
    fun getPopularCategory(
        @Header("Authorization") bearerToken: String,
    ): Call<JsonObject?>

    @GET("employer/job")
    fun getAllMyJobs(
        @Header("Authorization") bearerToken: String,
    ): Call<JsonObject?>

    @GET("data/all")
    fun getAllFilterList(): Call<JsonObject?>

    @GET("data/education")
    fun getEducation(
        @Header("Authorization") bearerToken: String,
    ): Call<JsonObject?>

    @GET("data/state")
    fun getStateList(
        @Header("Authorization") bearerToken: String,
    ): Call<JsonObject?>


    @GET("data/category")
    fun getCategoryList(
        @Header("Authorization") bearerToken: String,
    ): Call<JsonObject?>

    @GET("jobseeker/applied-jobs")
    fun getAppliedJob(
        @Header("Authorization") bearerToken: String,
        @Query("sort_order") sortOrder: String,
        @Query("sort_field") sortField: String,
    ): Call<JsonObject?>

    @GET("message/channel")
    fun getChannelList(
        @Header("Authorization") bearerToken: String,
    ): Call<JsonObject?>

    @GET("message/message/{id}")
    fun getChatHistory(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: Int,
    ): Call<JsonObject?>


    @GET("jobseeker/dashboard")
    fun getDashboardCounter(
        @Header("Authorization") bearerToken: String,
    ): Call<JsonObject?>


    @GET("data/cms")
    fun getCMS(
        @Header("Authorization") bearerToken: String,
    ): Call<JsonObject?>

    @Headers("Accept: application/json")
    @GET("data/cms")
    fun getCMSByPageName(
        @Query("page_name") pageName: String,
    ): Call<JsonObject?>


    @GET("data/sub-category")
    fun getSubCategoryList(
        @Header("Authorization") bearerToken: String,
        @Query("category_id") categoryId: String,
    ): Call<JsonObject?>


    @GET("data/city")
    fun getCityList(
        @Header("Authorization") bearerToken: String,
        @Query("state_id") stateId: String,
    ): Call<JsonObject?>

    @POST("message/channel")
    @FormUrlEncoded
    fun createChannelList(
        @Header("Authorization") bearerToken: String,
        @Field("to_id") stateId: String,
    ): Call<JsonObject?>

    @Multipart
    @POST("message/message/{id}")
    fun sendMessage(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: Int,
        @Part("message") message: RequestBody?,
        @Part attachment: MultipartBody.Part?,
    ): Call<JsonObject?>

    @DELETE("message/channel/{id}")
    fun deleteChannel(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: Int,
    ): Call<JsonObject?>

    @DELETE("message/message/{id}")
    fun deleteParticularMessage(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: Int,
    ): Call<JsonObject?>

    @DELETE("message/clear_chat/{id}")
    fun clearAllChat(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: Int,
        @Query("to_id") toId: Int,
    ): Call<JsonObject?>


    @POST("jobseeker/photo")
    @Multipart
    fun updateProfilePicture(
        @Header("Authorization") bearerToken: String, @Part avatar: MultipartBody.Part?,
    ): Call<JsonObject?>

    @POST("feedback")
    @Multipart
    fun submitFeedback(
        @Header("Authorization") bearerToken: String,
        @Part image: MultipartBody.Part?,
        @Part("feedback") feedback: String?,
    ): Call<JsonObject?>

    @POST("employer/logo")
    @Multipart
    fun updateEmployerLogo(
        @Header("Authorization") bearerToken: String, @Part logo: MultipartBody.Part?,
    ): Call<JsonObject?>


    @POST("employer/banner")
    @Multipart
    fun updateEmployerBanner(
        @Header("Authorization") bearerToken: String, @Part banner: MultipartBody.Part?,
    ): Call<JsonObject?>


    @POST("employer/interior-photo")
    @Multipart
    fun updateEmployerInteriorPhoto(
        @Header("Authorization") bearerToken: String, @Part img: MultipartBody.Part?,
    ): Call<JsonObject?>

    @POST("employer/exterior-photo")
    @Multipart
    fun updateEmployerExteriorPhoto(
        @Header("Authorization") bearerToken: String, @Part img: MultipartBody.Part?,
    ): Call<JsonObject?>


    @POST("jobseeker/resume")
    @Multipart
    fun updateResume(
        @Header("Authorization") bearerToken: String,
        @Part resume: MultipartBody.Part?,
    ): Call<JsonObject?>

    @GET("jobs")
    fun findJobList(
        @Header("Authorization") bearerToken: String,
        @Query("category_id") categoryId: String,
        @Query("sub_category_id") subCategoryId: String,
        @Query("type") jobType: String,
        @Query("state_id") stateId: String,
        @Query("city_id") cityId: String,
        @Query("gender") gender: String,
        @Query("salary") salary: String,
        @Query("zip") zip: String,
        @Query("business_type") businessType: String,
        @Query("company_look") companyLook: String,
        @Query("current_page") currentPage: String,
        @Query("sort_order") sortOrder: String,
        @Query("sort_field") sortField: String,
        @Query("experience") experience: String,
        @Query("profile_type") profileType: String,
        @Query("village") village: String,
        @Query("sub_district") subDistrict: String,
    ): Call<JsonObject?>

    @GET("profile/search")
    fun findPerfectEmployee(
        @Header("Authorization") bearerToken: String,
        @Query("state_id") stateId: String,
        @Query("city_id") cityId: String,
        @Query("zip") pinCode: String,
        @Query("village") village: String,
        @Query("gender") genderID: String,
        @Query("marrital_status") selectedMaritalStatusId: String,
        @Query("current_page") currentPage: String,
        @Query("profile_type") profileTypeId: String,
        @Query("category_id") categoryId: String,
        @Query("sub_category_id") subCategoryId: String,
        @Query("experienced_business_type") businessTypeId: String,
        @Query("job_preference") jobPreferenceId: String,
        @Query("salary_expectation") salaryExpectationId: String,
        @Query("work_experience") selectedWorkExperiencedId: String,
    ): Call<JsonObject?>


    @GET("jobseeker/visited-jobs")
    fun getRecentVisitedJobs(
        @Header("Authorization") bearerToken: String,
    ): Call<JsonObject?>

    @GET("recent-jobs")
    fun getNewJobs(
        @Header("Authorization") bearerToken: String,
    ): Call<JsonObject?>

    @GET("jobseeker/favorite-jobs")
    fun getFavouriteJobs(
        @Header("Authorization") bearerToken: String,
    ): Call<JsonObject?>

    @GET("recommended-jobs")
    fun getProfileMatchingJobs(
        @Header("Authorization") bearerToken: String,
    ): Call<JsonObject?>


    @DELETE("delete-account")
    fun deleteAccount(
        @Header("Authorization") bearerToken: String,
    ): Call<JsonObject?>

    @Headers("Accept: application/json")
    @POST("jobseeker/apply-job")
    @FormUrlEncoded
    fun applyTheJob(
        @Header("Authorization") bearerToken: String,
        @Field("job_id") jobId: String,
    ): Call<JsonObject?>

    @Headers("Accept: application/json")
    @GET("company/{user_id}")
    fun getCompanyDetails(
        @Header("Authorization") bearerToken: String,
        @Path("user_id") employerUserId: String,
    ): Call<JsonObject?>


}