package com.staffrakho.activity

import android.os.Bundle
import com.staffrakho.R
import com.staffrakho.utility.BaseActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AuthActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
            setContentView(R.layout.activity_auth)


    }


}