package org.staffrakho.viewModel


import androidx.lifecycle.ViewModel
import com.google.gson.JsonObject
import org.staffrakho.data.models.BaseResponse
import org.staffrakho.data.models.SingleLiveEvent
import org.staffrakho.data.repository.CommonRepository
import okhttp3.MultipartBody

class CommonViewModel() : ViewModel() {

    private val repository: CommonRepository = CommonRepository()

    fun submitFeedback(
        bearerToken: String,
        profilePicture: MultipartBody.Part?,
        feedback:String?
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.submitFeedback(bearerToken, profilePicture,feedback)
    }

    fun getCMSByPageName(pageName: String): SingleLiveEvent<BaseResponse<JsonObject>> {
        return repository.getCMSByPageName(pageName)
    }
}