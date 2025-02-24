package com.apanajob.data.models

import android.widget.Spinner
import kotlin.reflect.KMutableProperty0

data class AllFilterList(
    val data: AllFilterDataModel,
)

data class AllFilterDataModel(
    val relations: ArrayList<FilterItem>,
    val salaryRange: ArrayList<FilterItem>,
    val profileType: ArrayList<FilterItem>,
    val gender: ArrayList<FilterItem>,
    val experiences: ArrayList<FilterItem>,
    val companyLook: ArrayList<FilterItem>,
    val transportFacility: ArrayList<FilterItem>,
    val physicalFit: ArrayList<FilterItem>,
    val workingDays: ArrayList<FilterItem>,
    val jobType: ArrayList<FilterItem>,
    val businessType: ArrayList<FilterItem>,
    val category: ArrayList<Model2>,
    val ready_for_short_terms_job: ArrayList<FilterItem>,
    val age_range: ArrayList<FilterItem>,
    val marrital_status: ArrayList<FilterItem>,
    val job_looking_status: ArrayList<FilterItem>,
    val short_term_job_duration: ArrayList<FilterItem>,
)

// Interface for common structure
interface HasNameAndId {
    val name: String
    val id: String
}

data class FilterItem(override val name: String, override val id: String) : HasNameAndId

data class DropdownConfig(
    val spinner: Spinner,
    val dataList: List<HasNameAndId>,
    val defaultLabel: String,
    val selectedIdRef: KMutableProperty0<String?>
)



data class Model2(
    val id: String,
    val country_id: String,
    val state_name: String,
    val created_at: String?,
    val updated_at: String?,
)


data class StateList(
    val data: ArrayList<StateDataModel>,
)

data class StateDataModel(
    val id: String,
    val country_id: String,
    val state_name: String?,
    val created_at: String?,
    val updated_at: String?,
)


data class CityList(
    val data: ArrayList<CityDataModel>,
)

data class CityDataModel(
    val id: String,
    val country_id: String,
    val state_id: String,
    val city_name: String?,
    val created_at: String?,
    val updated_at: String?,
)

data class CategoryList(
    val data: ArrayList<CategoryDataModel>,
)

data class CategoryDataModel(
    val id: String,
    val name: String,
    val slug: String,
    val status: String,
)

data class SubCategoryList(
    val data: ArrayList<CategoryDataModel>,
)

data class SubCategoryDataModel(
    val id: String,
    val name: String,
    val slug: String,
    val category_id: String,
)

data class EducationList(
    val data: ArrayList<EducationDataModel>,
)

data class EducationDataModel(
    val id: String,
    val name: String,
  )