package org.staffrakho.viewModel

import androidx.lifecycle.ViewModel
import com.google.gson.JsonObject
import org.staffrakho.data.models.BaseResponse
import org.staffrakho.data.models.SingleLiveEvent
import org.staffrakho.data.repository.AuthRepository


class AuthViewModel : ViewModel() {

    private val authRepository: AuthRepository = AuthRepository()



    fun login(
        emailOrPhone: String,
        getPassword: String,
        userType : String
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return authRepository.login(emailOrPhone, getPassword ,userType)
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
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return authRepository.register(name, email ,mobile , password,gender,dob,otp,stateId,cityId)
    }
    fun employerRegister(
        name: String,
        email: String,
        mobile: String,
        password: String,
        cName: String,
        otp: String,
        stateId: String?,
        cityId: String?,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return authRepository.employerRegister(name, email ,mobile , password,cName,otp,stateId,cityId)
    }


    fun forgetPassword(
        username: String,
        userType: String,
      ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return authRepository.forgetPassword(username,userType)
    }


    fun resetPassword(
        username: String,
        userType: String,
        password: String,
        passwordConfirmation: String,
        otp: String,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return authRepository.resetPassword(username,userType,password,passwordConfirmation,otp)
    }

    fun socialLogIn(
        name: String,
        email: String,
        socialType: String,
        socialId: String,
        userType: String,
    ): SingleLiveEvent<BaseResponse<JsonObject>> {
        return authRepository.socialLogIn(name, email, socialType, socialId, userType)
    }

}