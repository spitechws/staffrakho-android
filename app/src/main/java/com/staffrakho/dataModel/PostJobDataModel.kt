package com.staffrakho.dataModel

data class PostJobDataModel(
    val success : String,
    val message : String,
    val data : ArrayList<MyJobs>,
)

data class MyJobs(
    val id : Int,
    val user_id : String,
    val company_id : String,
    val title : String,
    val slug : String,
    val description : String,
    val roles : String,
    val category_id : String,
    val position : String,
    val address : String,
    val featured : String,
    val type : String,
    val status : String,
    val last_date : String,
    val number_of_vacancy : String,
    val experience : String,
    val gender : String,
    val salary : String,
    val sub_category_id : String,
    val state_id : String,
    val city_id : String,
    val profile_type : String,
)
