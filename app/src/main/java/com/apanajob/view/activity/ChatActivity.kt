package com.apanajob.view.activity

import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Rect
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewTreeObserver
import android.view.WindowManager
import android.widget.PopupMenu
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import android.os.Build
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.Navigation
import androidx.navigation.findNavController
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.github.dhaval2404.imagepicker.ImagePicker
import com.google.gson.Gson
import com.apanajob.R
import com.apanajob.view.adapter.ChatAdapter
import com.apanajob.data.models.ChatList
import com.apanajob.data.models.ChatMessage
import com.apanajob.data.models.UserData
import com.apanajob.databinding.ActivityChatBinding
import com.apanajob.viewModel.JobSeekerViewModel
import com.apanajob.utility.AppConstant
import com.apanajob.utility.BaseActivity
import com.apanajob.utility.MediaUtility
import com.apanajob.utility.SessionManager
import com.apanajob.utility.ValidationData.isNetworkAvailable
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import kotlin.random.Random

class ChatActivity : BaseActivity(), View.OnClickListener {

    lateinit var binding: ActivityChatBinding
    lateinit var sessionManager: SessionManager
    var userName: String? = null
    var userProfilePicture: String? = null
    var ChannelId: String? = null

    lateinit var adapter: ChatAdapter
    var selectfile: File? = null
    var selectFileType: Int? = null
    var userId:String?="0"
    var userRole:String?="0"

    private lateinit var jobSeekerViewModel: JobSeekerViewModel
    
    private var keyboardLayoutListener: ViewTreeObserver.OnGlobalLayoutListener? = null

    // Photo Picker launcher for gallery selection (no permission required)
    // Using ACTION_GET_CONTENT which doesn't require READ_MEDIA_IMAGES permission
    private val photoPickerLauncher by lazy {
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            result.data?.data?.let { handleSelectedImageUri(it) }
        }
    }

    private val resultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result: ActivityResult ->
        try {
            val data = result.data
            if (data != null) {
                val pdfUri: Uri? = data.data!!
                if (pdfUri != null) {
                    val pdfFile = getFileFromUri(this, pdfUri)
                    Log.e("Pdf File ", pdfFile!!.name.toString())
                    Log.e("Pdf File Path ", pdfFile.path.toString())
                    if (!isNetworkAvailable(this)) {
                        alertErrorDialog(getString(R.string.no_internet))
                    } else {
                        binding.fileSelectBox.visibility = View.VISIBLE
                        binding.tvFileName.text = pdfFile.name
                        selectfile = pdfFile
                    }

                } else {
                    Log.e("PDF", "No PDF selected")
                }

            }
        } catch (e: Exception) {
            alertErrorDialog(e.toString())
        }
    }

    // This Function is used for convert URI in FILE
    private fun getFileFromUri(context: Context, uri: Uri): File? {
        val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
        inputStream?.let {
            val tempFile = File(context.cacheDir, "tempFile.pdf")
            FileOutputStream(tempFile).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
            inputStream.close()
            return tempFile
        }
        return null
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        sessionManager = SessionManager(this)
        // Locale is set in attachBaseContext() via BaseActivity
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)
        // Use WindowInsetsController for modern soft input handling
        // For compatibility, still set the mode but suppress deprecation warning
        @Suppress("DEPRECATION")
        val softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        window.setSoftInputMode(softInputMode)
        setupKeyboardListener()
        loadScreen()
    }
    
    private fun setupKeyboardListener() {
        val rootView = binding.root
        keyboardLayoutListener = object : ViewTreeObserver.OnGlobalLayoutListener {
            private var wasKeyboardVisible = false
            
            override fun onGlobalLayout() {
                val rect = Rect()
                rootView.getWindowVisibleDisplayFrame(rect)
                val screenHeight = rootView.rootView.height
                val keypadHeight = screenHeight - rect.bottom
                
                val isKeyboardVisible = keypadHeight > screenHeight * 0.15
                
                if (isKeyboardVisible != wasKeyboardVisible) {
                    wasKeyboardVisible = isKeyboardVisible
                    if (isKeyboardVisible) {
                        // Keyboard is visible, scroll RecyclerView to bottom
                        binding.chatRecyclerView.post {
                            val itemCount = binding.chatRecyclerView.adapter?.itemCount ?: 0
                            if (itemCount > 0) {
                                binding.chatRecyclerView.smoothScrollToPosition(itemCount - 1)
                            }
                        }
                    }
                }
            }
        }
        keyboardLayoutListener?.let {
            rootView.viewTreeObserver.addOnGlobalLayoutListener(it)
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        keyboardLayoutListener?.let {
            binding.root.viewTreeObserver.removeOnGlobalLayoutListener(it)
        }
    }

    private fun loadScreen(){
        sessionManager = SessionManager(this)
        jobSeekerViewModel = ViewModelProvider(this)[JobSeekerViewModel::class.java]

        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    finish()
                }
            }

        onBackPressedDispatcher.addCallback(this, callback)


        ChannelId = intent.getStringExtra(AppConstant.CHANNEL_ID)
        userProfilePicture = intent.getStringExtra(AppConstant.RECEIVER_PROFILE_PICTURE)
        userName = intent.getStringExtra(AppConstant.RECEIVER_NAME)
        userId = intent.getStringExtra(AppConstant.USER_ID)
        userRole = intent.getStringExtra(AppConstant.USER_ROLE)
        Log.d("ChatUserId", "ChatUserId: $userId")
        binding.btBack.setOnClickListener(this)
        binding.btSendMessage.setOnClickListener(this)
        binding.btAttachFile.setOnClickListener(this)
        binding.btAttachImage.setOnClickListener(this)
        binding.btMenu.setOnClickListener(this)
        binding.btRemoveFile.setOnClickListener(this)
        binding.tvName.setOnClickListener(this)
        
        // Ensure EditText stays visible when keyboard opens
        binding.etMessage.setOnFocusChangeListener { view, hasFocus ->
            if (hasFocus) {
                view.postDelayed({
                    binding.chatRecyclerView.post {
                        val itemCount = binding.chatRecyclerView.adapter?.itemCount ?: 0
                        if (itemCount > 0) {
                            binding.chatRecyclerView.smoothScrollToPosition(itemCount - 1)
                        }
                    }
                }, 100)
            }
        }
        
        setUserDetail()
    }

    private fun openCandidateOrEmployerProfile(){
//        val bundle = Bundle()
//        bundle.putString(AppConstant.USER_ID, userId)
//        if(userRole== AppConstant.USER_ROLE_SEEKER){
//            findNavController(R.id.nav_host_fragment)
//                .navigate(R.id.openUserProfileViewScreen, bundle)
//        }else{
//            findNavController(R.id.nav_host_fragment)
//                .navigate(R.id.openCompanyDetailFragment, bundle)
//        }
        Log.d("ChatUserId", "ChatUserId: $userId")
        val intent = Intent(this, OpenProfileActivity::class.java)
        intent.putExtra(AppConstant.USER_ID, userId)
        intent.putExtra("is_seeker", userRole == AppConstant.USER_ROLE_SEEKER)
        startActivity(intent)
    }

    private fun getChatHistory() {
        binding.tvProgressBar.visibility = View.VISIBLE

        lifecycleScope.launch {

            jobSeekerViewModel.getChatHistory(sessionManager.getBearerToken(), ChannelId!!.toInt())
                .observe(this@ChatActivity) { jsonObject ->
                    binding.tvProgressBar.visibility = View.GONE
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {
                            val channelList =
                                Gson().fromJson(jsonObjectData, ChatMessage::class.java)

                            adapter = ChatAdapter(channelList.data, sessionManager.getUserName(), this@ChatActivity)
                            binding.chatRecyclerView.adapter = adapter

                            adapter.setOnRequestAction(object : ChatAdapter.OnRequestAction {
                                override fun deleteMessage(item: ChatList) {
                                    deleteParticularMessage(item)
                                }
                            })

                            binding.chatRecyclerView.layoutManager = LinearLayoutManager(
                                this@ChatActivity,
                                LinearLayoutManager.VERTICAL,
                                false
                            )


                        } catch (e: Exception) {
                            alertErrorDialog(e.message)
                        }
                    }
                }
        }

    }


    private fun setUserDetail() {
        binding.tvName.text = userName
        binding.tvRole.text = ""

        if (userProfilePicture == null || userProfilePicture == "") {
            binding.tvLogo.visibility = View.GONE
            binding.tvDefalutImage.visibility = View.VISIBLE

            if (userName != null) {
                if (userName!!.split(" ").filter { it.isNotEmpty() }
                        .joinToString("") { it[0].uppercase() }.length >= 2) {
                    binding.tvDefalutImage.text =
                        userName!!.split(" ").filter { it.isNotEmpty() }
                            .joinToString("") { it[0].uppercase() }.substring(0, 2)
                } else {
                    binding.tvDefalutImage.text =
                        userName!!.split(" ").filter { it.isNotEmpty() }
                            .joinToString("") { it[0].uppercase() }
                }
            } else {
                binding.tvDefalutImage.text = null
            }

            when (Random.nextInt(1, 11)) {
                1 -> {
                    binding.tvDefalutImage.setBackgroundColor(
                        ContextCompat.getColor(
                            this,
                            R.color.bgColor1
                        )
                    )
                    binding.tvDefalutImage.setTextColor(ContextCompat.getColor(this, R.color.textColor1))
                }

                2 -> {
                    binding.tvDefalutImage.setBackgroundColor(
                        ContextCompat.getColor(this,
                            R.color.bgColor2
                        )
                    )
                    binding.tvDefalutImage.setTextColor(ContextCompat.getColor(this,R.color.textColor2))
                }

                3 -> {
                    binding.tvDefalutImage.setBackgroundColor(
                        ContextCompat.getColor(this,
                            R.color.bgColor3
                        )
                    )
                    binding.tvDefalutImage.setTextColor(ContextCompat.getColor(this,R.color.textColor3))
                }

                4 -> {
                    binding.tvDefalutImage.setBackgroundColor(
                        ContextCompat.getColor(this,
                            R.color.bgColor4
                        )
                    )
                    binding.tvDefalutImage.setTextColor(ContextCompat.getColor(this,R.color.textColor4))
                }

                5 -> {
                    binding.tvDefalutImage.setBackgroundColor(
                        ContextCompat.getColor(this,
                            R.color.bgColor5
                        )
                    )
                    binding.tvDefalutImage.setTextColor(ContextCompat.getColor(this,R.color.textColor5))
                }

                6 -> {
                    binding.tvDefalutImage.setBackgroundColor(
                        ContextCompat.getColor(this,
                            R.color.bgColor6
                        )
                    )
                    binding.tvDefalutImage.setTextColor(ContextCompat.getColor(this,R.color.textColor6))
                }

                7 -> {
                    binding.tvDefalutImage.setBackgroundColor(
                        ContextCompat.getColor(this,
                            R.color.bgColor7
                        )
                    )
                    binding.tvDefalutImage.setTextColor(ContextCompat.getColor(this,R.color.textColor7))
                }

                else -> {
                    binding.tvDefalutImage.setBackgroundColor(
                        ContextCompat.getColor(this,
                            R.color.bgColor8
                        )
                    )
                    binding.tvDefalutImage.setTextColor(ContextCompat.getColor(this,R.color.textColor8))
                }
            }

        } else {
            binding.tvLogo.visibility = View.VISIBLE
            binding.tvDefalutImage.visibility = View.GONE

            Glide.with(this)
                .load(AppConstant.MEDIA_BASE_URL +userProfilePicture)
                .into(binding.tvLogo)
        }

        getChatHistory()


    }

    override fun onClick(v: View?) {
        when (v!!.id) {

            R.id.btBack -> {
                finish()
            }

            R.id.tvName -> {
                openCandidateOrEmployerProfile()
            }

            R.id.btMenu -> {
                openMenu()
            }

            R.id.btRemoveFile -> {
                binding.fileSelectBox.visibility = View.GONE
                selectfile = null
                selectFileType = null
            }

            R.id.btSendMessage -> {
                if (binding.etMessage.text.toString().isNotEmpty()) {
                    sendMessage(binding.etMessage.text.toString(), selectfile)
                }
            }

            R.id.btAttachFile -> {
                selectFileType = 1
                selectPDF()
            }

            R.id.btAttachImage -> {
                selectFileType = 0
                browseCameraAndGallery()
            }


        }
    }


    private fun openMenu() {
        val popupMenu = PopupMenu(this, binding.btMenu)
        popupMenu.menuInflater.inflate(R.menu.chat_menu, popupMenu.menu)

        popupMenu.setOnMenuItemClickListener { menuItem -> // Toast message on menu item clicked
            when (menuItem.itemId) {

                R.id.btClear -> {
                    clearAllChat()
                }


                R.id.btDelete -> {
                    deleteChannel()
                }

            }
            true
        }


        // Showing the popup menu
        popupMenu.show()
    }

    private fun browseCameraAndGallery() {
        val items = mutableListOf<CharSequence>("Take Photo")
        if (AppConstant.ENABLE_GALLERY_PHOTO_UPLOAD) {
            items.add("Choose Image")
        }
        items.add("Cancel")
        
        val builder = AlertDialog.Builder(
            this
        )
        builder.setTitle("Choose File")
        builder.setItems(
            items.toTypedArray()
        ) { dialog: DialogInterface, item: Int ->
            if (items[item] == "Take Photo") {
                try {
                    cameraIntent()
                } catch (e: java.lang.Exception) {
                    Log.v("Exception", e.message!!)
                }
            } else if (items[item] == "Choose Image") {
                try {
                    galleryIntent()
                } catch (e: java.lang.Exception) {
                    Log.v("Exception", e.message!!)
                }
            } else if (items[item] == "Cancel") {
                dialog.dismiss()
            }
        }
        builder.show()
    }

    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<String>, grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            selectPDF()
        } else {
            alertErrorDialog("Permission Denied")
        }
    }

    private fun selectPDF() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "application/pdf"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        Intent.createChooser(intent, "Select PDF")
        resultLauncher.launch(intent)
    }


    // this function is used for open the camera
    private fun cameraIntent() {
        ImagePicker.with(this).crop(150f, 150f).cameraOnly().compress(1024).maxResultSize(
            1080, 1080
        ).start()
    }

    // this function is used for open the gallery
    // Uses ACTION_GET_CONTENT which doesn't require READ_MEDIA_IMAGES permission
    // This approach works on all Android versions and is compliant with Google Play policy
    private fun galleryIntent() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "image/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        photoPickerLauncher.launch(Intent.createChooser(intent, "Select Image"))
    }
    
    // Handle selected image URI from Photo Picker
    private fun handleSelectedImageUri(uri: Uri) {
        try {
            if (!isNetworkAvailable(this)) {
                alertErrorDialog(getString(R.string.no_internet))
            } else {
                val imagePath = MediaUtility.getPath(this, uri)
                if (imagePath != null) {
                    selectfile = File(imagePath)
                    binding.fileSelectBox.visibility = View.VISIBLE
                    binding.tvFileName.text = selectfile!!.name
                } else {
                    // Fallback: copy URI content to a temporary file
                    val inputStream = contentResolver.openInputStream(uri)
                    inputStream?.let {
                        val tempFile = File(cacheDir, "selected_image_${System.currentTimeMillis()}.jpg")
                        FileOutputStream(tempFile).use { outputStream ->
                            it.copyTo(outputStream)
                        }
                        it.close()
                        selectfile = tempFile
                        binding.fileSelectBox.visibility = View.VISIBLE
                        binding.tvFileName.text = selectfile!!.name
                    } ?: run {
                        alertErrorDialog("Failed to load image")
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            alertErrorDialog("Error loading image: ${e.message}")
        }
    }

    @Deprecated("Deprecated in Java")
    // this function is used for to get image from camera
    // Gallery selection now uses Photo Picker (see galleryIntent and handleSelectedImageUri)
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == ImagePicker.REQUEST_CODE) {
            data?.let {
                // This is only for camera now (gallery uses Photo Picker)
                onSelectFromCameraResultant(it)
            }
        }
    }

    // this function is used for to get image from camera
    private fun onSelectFromCameraResultant(data: Intent) {
        try {
            if (!isNetworkAvailable(this)) {
                alertErrorDialog(getString(R.string.no_internet))
            } else {
                data.data?.let { uri ->
                    val imagePath = MediaUtility.getPath(this, uri)
                    if (imagePath != null) {
                        selectfile = File(imagePath)
                        binding.fileSelectBox.visibility = View.VISIBLE
                        binding.tvFileName.text = selectfile!!.name
                    } else {
                        // Fallback: copy URI content to a temporary file
                        val inputStream = contentResolver.openInputStream(uri)
                        inputStream?.let {
                            val tempFile = File(cacheDir, "camera_image_${System.currentTimeMillis()}.jpg")
                            FileOutputStream(tempFile).use { outputStream ->
                                it.copyTo(outputStream)
                            }
                            it.close()
                            selectfile = tempFile
                            binding.fileSelectBox.visibility = View.VISIBLE
                            binding.tvFileName.text = selectfile!!.name
                        }
                    }
                }
            }
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }
    }


    private fun sendMessage(message: String?, file: File?) {

        val messagePart = message?.toRequestBody("text/plain".toMediaTypeOrNull())

        val body = if (selectFileType == 0) {
            file?.asRequestBody("application/octet-stream".toMediaType())
        } else {
            file?.asRequestBody("application/pdf".toMediaType())
        }

        val part = if (file != null) {
            if (selectFileType == 0) {
                body?.let {
                    MultipartBody.Part.createFormData("attachment", file?.name, it)
                }
            } else {
                body?.let {
                    MultipartBody.Part.createFormData("attachment", file?.name, it)
                }
            }
        } else {
            null
        }


        lifecycleScope.launch {
            jobSeekerViewModel.sendMessage(
                sessionManager.getBearerToken(), ChannelId!!.toInt(), messagePart, part
            ).observe(this@ChatActivity) { jsonObject ->
                val jsonObjectData = checkResponse(jsonObject)
                Log.e("Edit Profile", "True")
                if (jsonObjectData != null) {
                    try {

                        getChatHistory()
                        binding.etMessage.text = null
                        binding.fileSelectBox.visibility = View.GONE
                        selectfile = null
                        selectFileType = null

                    } catch (e: Exception) {
                        alertErrorDialog(e.toString())
                    }
                }

            }
        }

    }

    private fun deleteChannel() {
        binding.tvProgressBar.visibility = View.VISIBLE

        lifecycleScope.launch {

            jobSeekerViewModel.deleteChannel(sessionManager.getBearerToken(), ChannelId!!.toInt())
                .observe(this@ChatActivity) { jsonObject ->
                    binding.tvProgressBar.visibility = View.GONE
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {
                            finish()
                        } catch (e: Exception) {
                            alertErrorDialog(e.message)
                        }
                    }
                }
        }

    }

    private fun clearAllChat() {
        binding.tvProgressBar.visibility = View.VISIBLE

        lifecycleScope.launch {

            jobSeekerViewModel.clearAllChat(sessionManager.getBearerToken(), ChannelId!!.toInt(), sessionManager.getUserId().toInt())
                .observe(this@ChatActivity) { jsonObject ->
                    binding.tvProgressBar.visibility = View.GONE
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {
                            getChatHistory()
                        } catch (e: Exception) {
                            alertErrorDialog(e.message)
                        }
                    }
                }
        }

    }

    private fun deleteParticularMessage(item: ChatList) {
        binding.tvProgressBar.visibility = View.VISIBLE

        lifecycleScope.launch {

            jobSeekerViewModel.deleteParticularMessage(sessionManager.getBearerToken(), item.id)
                .observe(this@ChatActivity) { jsonObject ->
                    binding.tvProgressBar.visibility = View.GONE
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {
                            getChatHistory()
                        } catch (e: Exception) {
                            alertErrorDialog(e.message)
                        }
                    }
                }
        }
    }


}