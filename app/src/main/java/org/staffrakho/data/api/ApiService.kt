package org.staffrakho.data.api

import org.staffrakho.data.models.BaseResponse
import com.google.gson.JsonObject
import retrofit2.Call
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH

interface ApiService {

    @Headers("Accept: application/json")
    @PATCH("jobseeker/personal-details")
    @FormUrlEncoded
    fun editProfile(
        @Header("Authorization") bearerToken: String,
        @Field("name") name: String,
        @Field("dob") dob: String,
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
        @Field("work_experience") workExperienceId: String?,
        @Field("salary_expectation") salaryExpectationId: String?,
        @Field("job_preference") jobPreferenceId: String?,
        @Field("experienced_business_type") experiencedBusinessTypeId: String?,
    ): Call<BaseResponse<JsonObject>>
}
