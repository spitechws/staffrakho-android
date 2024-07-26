package com.staffrakho.dataModel

data class UserProfileDataModel(
    val data : ArrayList<UserData>,
    val message: String,
    val pagination: PageSetup?,
    val success: Boolean
)

data class UserData(
    val address: String,
    val avatar: String?,
    val bio: String,
    val city_name: String,
    val cover_letter: String,
    val disability: String,
    val dob: String,
    val email: String,
    val family: ArrayList<Family>,
    val gender: String,
    val id: Int,
    val mobile: String,
    val name: String?,
    val physically_fit: String,
    val profile_type: String,
    val resume: String,
    val skills: String,
    val state_name: String,
    val transport_facility: String,
    val workExperience: ArrayList<WorkExperience>,
    val zip: String
)
data class Family(
    val id: Int,
    val living_with_you: String,
    val name: String,
    val relation: String,
    val relation_name: String
)


data class WorkExperience(
    val category: String,
    val category_id: Int,
    val from_date: String,
    val id: Int,
    val reason_for_change: String,
    val role: String,
    val shop_name: String,
    val sub_category: String,
    val sub_category_id: Int,
    val to_date: String
)