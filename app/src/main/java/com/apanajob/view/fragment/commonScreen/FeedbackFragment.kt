package com.apanajob.view.fragment.commonScreen

import android.annotation.SuppressLint
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import android.net.Uri
import android.os.Build
import java.io.FileOutputStream
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.apanajob.R
import com.apanajob.data.models.CMSDataModel
import com.apanajob.databinding.FragmentCmsBinding
import com.apanajob.databinding.FragmentFeedbackBinding
import com.apanajob.viewModel.JobSeekerViewModel
import com.apanajob.utility.AppConstant
import com.apanajob.utility.BaseFragment
import com.apanajob.utility.MediaUtility
import com.apanajob.utility.SessionManager
import com.apanajob.utility.ValidationData.isNetworkAvailable
import com.apanajob.viewModel.CommonViewModel
import com.github.dhaval2404.imagepicker.ImagePicker
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File


class FeedbackFragment : BaseFragment() {

    lateinit var binding: FragmentFeedbackBinding
    lateinit var sessionManager: SessionManager
    lateinit var jobSeekerViewModel: JobSeekerViewModel
    lateinit var commonViewModel: CommonViewModel
    var imageFile: File? = null

    // Photo Picker launcher for gallery selection (no permission required)
    // Using ACTION_GET_CONTENT which doesn't require READ_MEDIA_IMAGES permission
    private val photoPickerLauncher by lazy {
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            result.data?.data?.let { handleSelectedImageUri(it) }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding =
            FragmentFeedbackBinding.inflate(LayoutInflater.from(requireActivity()), container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
        jobSeekerViewModel = ViewModelProvider(this)[JobSeekerViewModel::class.java]
        commonViewModel = ViewModelProvider(this)[CommonViewModel::class.java]
        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    findNavController().navigate(R.id.openMenuScreen)
                }
            }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)


        binding.btBack.setOnClickListener {
            findNavController().navigate(R.id.openMenuScreen)
        }

        binding.imgPhoto.setOnClickListener {
            browseCameraAndGallery()
        }
        binding.btnSubmit.setOnClickListener {
            submitFeedback()
        }
        
        if (!isNetworkAvailable(requireActivity())) {
            alertErrorDialog(getString(R.string.no_internet))
        }else{
            getCMS()
        }

    }

    // this function is used for open the menu for opening gallery of camera
    private fun browseCameraAndGallery() {
        val items = mutableListOf<CharSequence>()
        
        items.add("Take Photo")
        
        // Add "Choose Image" option only if gallery upload is enabled
        if (AppConstant.ENABLE_GALLERY_PHOTO_UPLOAD) {
            items.add("Choose Image")
        }
        items.add("Cancel")
        
        val builder = AlertDialog.Builder(
            requireContext()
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
            } else if (AppConstant.ENABLE_GALLERY_PHOTO_UPLOAD && items[item] == "Choose Image") {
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
            if (!isNetworkAvailable(requireActivity())) {
                alertErrorDialog(getString(R.string.no_internet))
            } else {
                val imagePath = MediaUtility.getPath(requireContext(), uri)
                if (imagePath != null) {
                    imageFile = File(imagePath)
                    Glide.with(requireActivity()).load(imageFile).into(binding.imgPhoto)
                } else {
                    // Fallback: copy URI content to a temporary file
                    val inputStream = requireContext().contentResolver.openInputStream(uri)
                    inputStream?.let {
                        val tempFile = File(requireContext().cacheDir, "selected_image_${System.currentTimeMillis()}.jpg")
                        FileOutputStream(tempFile).use { outputStream ->
                            it.copyTo(outputStream)
                        }
                        it.close()
                        imageFile = tempFile
                        Glide.with(requireActivity()).load(imageFile).into(binding.imgPhoto)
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
            if (!isNetworkAvailable(requireActivity())) {
                alertErrorDialog(getString(R.string.no_internet))
            } else {
                data.data?.let { uri ->
                    val imagePath = MediaUtility.getPath(requireContext(), uri)
                    if (imagePath != null) {
                        imageFile = File(imagePath)
                        Glide.with(requireActivity()).load(imageFile).into(binding.imgPhoto)
                    } else {
                        // Fallback: copy URI content to a temporary file
                        val inputStream = requireContext().contentResolver.openInputStream(uri)
                        inputStream?.let {
                            val tempFile = File(requireContext().cacheDir, "camera_image_${System.currentTimeMillis()}.jpg")
                            FileOutputStream(tempFile).use { outputStream ->
                                it.copyTo(outputStream)
                            }
                            it.close()
                            imageFile = tempFile
                            Glide.with(requireActivity()).load(imageFile).into(binding.imgPhoto)
                        }
                    }
                }
            }
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }
    }

    // this function is used for edit attorney profile
    private fun submitFeedback() {
        if(imageFile!=null){

        val imageRequestBody = imageFile?.asRequestBody("application/octet-stream".toMediaType())
        val imagePart = imageRequestBody?.let {
            MultipartBody.Part.createFormData("image", imageFile?.name, it)
        }

        lifecycleScope.launch {
            commonViewModel.submitFeedback(
                sessionManager.getBearerToken(),
                imagePart,
                binding.etFeedback.text.toString()
            ).observe(viewLifecycleOwner) { jsonObject ->
                val jsonObjectData = checkResponse(jsonObject)
                if (jsonObjectData != null) {
                    try {
                        Toast.makeText(
                            requireContext(),
                            checkFieldSting(jsonObjectData["message"]),
                            Toast.LENGTH_SHORT
                        ).show()
                        //Reset
                        binding.etFeedback.setText("")
                        Glide.with(requireActivity())
                            .load(R.drawable.no_image)  // or null if you want no image
                            .into(binding.imgPhoto)
                    } catch (e: Exception) {
                        alertErrorDialog(e.toString())
                    }
                }

            }
        }
        }else{
            alertErrorDialog("Please select image")
        }
    }


    private fun getCMS() {
        binding.tvProgressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            jobSeekerViewModel.getCMS(
                sessionManager.getBearerToken(),
            ).observe(viewLifecycleOwner) { jsonObject ->

                binding.tvProgressBar.visibility = View.GONE

                val jsonObjectData = checkResponse(jsonObject)
                if (jsonObjectData != null) {

                    try {
                        val cmsData = Gson().fromJson(jsonObjectData, CMSDataModel::class.java)
                        binding.tvContent.text = htmlToPlainText(cmsData.data.contact_us.page_content)
                        if(cmsData.data.contact_us.image!=null) {
                            binding.tvImage.visibility=View.VISIBLE
                            Glide.with(requireActivity())
                                .load(AppConstant.MEDIA_BASE_URL + cmsData.data.contact_us.image)
                                .into(binding.tvImage)
                        }

                    } catch (e: Exception) {
                        alertErrorDialog(e.message.toString())
                    }
                }

            }

        }

    }

}