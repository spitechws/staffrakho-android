package com.staffrakho.activity

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.staffrakho.R
import com.staffrakho.databinding.ActivityChatBinding
import com.staffrakho.databinding.ActivityJobBinding
import com.staffrakho.utility.BaseActivity
import com.staffrakho.utility.SessionManager

class ChatActivity : BaseActivity()  , View.OnClickListener{

    lateinit var binding : ActivityChatBinding
    lateinit var sessionManager : SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)
        sessionManager = SessionManager(this)

    }

    override fun onClick(v: View?) {
        when(v!!.id){

        }
    }
}