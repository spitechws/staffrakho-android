package com.urwayittech.staffrakho.dataModel

data class AppliedJobDataModel (
    val id : Int,
    val jobImage : String,
    val jobTitle : String,
    val jobCategory : String,
    val minExperience : String,
    val maxExperience : String,
    val companyName : String,
    val location : String,
    val contactNumber : String,
    val startWorkingDay : String,
    val endWorkingDay : String,
    val startWorkingHours : String,
    val endWorkingHours : String,
    val jobStatus : Int, // 0 -> Fresh , 1-> Applied , 2-> In Review
    val jobDescription :String,
    val qualification :String,
    val minSalary : String,
    val maxSalary : String,
    val aboutTheCompany : String,
    val companyWebsite : String,
    val companyEmail : String,
    val companyMobileNumber : String,
    val companyFullAdress : String,
)