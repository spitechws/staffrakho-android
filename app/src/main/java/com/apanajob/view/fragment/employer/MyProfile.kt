package com.apanajob.view.fragment.employer

import android.annotation.SuppressLint
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import android.net.Uri
import android.os.Build
import java.io.FileOutputStream
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.github.dhaval2404.imagepicker.ImagePicker
import com.apanajob.R
import com.apanajob.data.models.EmployerData
import com.apanajob.databinding.FragmentProfileBusinessBinding
import com.apanajob.view.fragment.bottomSheet.EmployerProfileEditBottomSheet
import com.apanajob.viewModel.EmployerViewModel
import com.apanajob.utility.AppConstant
import com.apanajob.utility.BaseFragment
import com.apanajob.utility.MediaUtility
import com.apanajob.utility.SessionManager
import com.apanajob.utility.ValidationData.isNetworkAvailable
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File


class MyProfile : BaseFragment(), View.OnClickListener {

    lateinit var binding: FragmentProfileBusinessBinding
    lateinit var sessionManager: SessionManager
    private lateinit var employerViewModel: EmployerViewModel
    private var btActionUpload: Int? = null

    // Photo Picker launcher for gallery selection (no permission required)
    // Using ACTION_GET_CONTENT which doesn't require READ_MEDIA_IMAGES permission
    private val photoPickerLauncher by lazy {
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            result.data?.data?.let { handleSelectedImageUri(it) }
        }
    }
    
    // Note: ImagePicker library requires onActivityResult - it doesn't support ActivityResultLauncher
    private var fromTime: String = ""
    private var toTime: String = ""
    private var fromTimeBoys: String = ""
    private var toTimeBoys: String = ""
    private var fromTimeGirls: String = ""
    private var toTimeGirls: String = ""
    var daysArray = mutableListOf<String>()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding =
            FragmentProfileBusinessBinding.inflate(
                LayoutInflater.from(requireActivity()),
                container,
                false
            )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
        employerViewModel = ViewModelProvider(this)[EmployerViewModel::class.java]
        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    if (sessionManager.getSourceFragment() == AppConstant.HOME_SCREEN) {
                        findNavController().navigate(R.id.openHomeScreen)
                    } else if (sessionManager.getSourceFragment() == AppConstant.MENU_SCREEN) {
                        findNavController().navigate(R.id.openMenuScreen)
                    } else {
                        alertErrorDialog("Path Not Found")
                    }
                }
            }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)


        binding.btBack.setOnClickListener(this)
        binding.btEdit.setOnClickListener(this)
        binding.btDetails.setOnClickListener(this)
        binding.btPhotos.setOnClickListener(this)
        binding.btProfileUpload.setOnClickListener(this)
        binding.btBannerUplaod.setOnClickListener(this)
        binding.btIp1.setOnClickListener(this)
        binding.btIp2.setOnClickListener(this)
        binding.btIp3.setOnClickListener(this)
        binding.btEp1.setOnClickListener(this)
        binding.btEp2.setOnClickListener(this)
        binding.btEp3.setOnClickListener(this)

        getUserProfile()
        showDetails()
    }

    // This Function is used for display details screen
    private fun showDetails() {
        binding.btDetails.setTextColor(ContextCompat.getColor(requireContext(),R.color.blueTextColor))
        binding.btPhotos.setTextColor(ContextCompat.getColor(requireContext(),R.color.lightTextColor))
        binding.tvPersonalDetail.visibility = View.VISIBLE
        binding.tvPhotosBox.visibility = View.GONE
    }

    // This Function is used for display photos screen
    private fun showPhotos() {
        binding.btDetails.setTextColor(ContextCompat.getColor(requireContext(),R.color.lightTextColor))
        binding.btPhotos.setTextColor(ContextCompat.getColor(requireContext(),R.color.blueTextColor))
        binding.tvPhotosBox.visibility = View.VISIBLE
        binding.tvPersonalDetail.visibility = View.GONE
    }

    override fun onClick(p0: View?) {
        when (p0!!.id) {

            R.id.btBack -> {
                if (sessionManager.getSourceFragment() == AppConstant.HOME_SCREEN) {
                    findNavController().navigate(R.id.openHomeScreen)
                } else if (sessionManager.getSourceFragment() == AppConstant.MENU_SCREEN) {
                    findNavController().navigate(R.id.openMenuScreen)
                } else {
                    alertErrorDialog("Path Not Found")
                }
            }

            R.id.btEdit -> {
                val employerData = EmployerData(
                    binding.etName.text.toString(),
                    binding.etCompanyAndStoreName.text.toString(),
                    binding.etContactNo.text.toString(),
                    binding.etAddress.text.toString(),
                    binding.etState.text.toString(),
                    binding.etCity.text.toString(),
                    binding.etZip.text.toString(),
                    binding.etTypeOfBusiness.text.toString(),
                    binding.etNoOfFloor.text.toString(),
                    binding.etCompanyLook.text.toString(),
                    fromTime,
                    toTime,
                    fromTimeBoys,
                    toTimeBoys,
                    fromTimeGirls,
                    toTimeGirls,
                    binding.etOpeningDays.text.toString(),
                    binding.etVillage.text.toString(),
                    binding.etCategory.text.toString(),
                    binding.etSubCategory.text.toString(),
                )
                val bottomSheetFragment = EmployerProfileEditBottomSheet(employerData)
                bottomSheetFragment.show(childFragmentManager, bottomSheetFragment.tag)
            }

            R.id.btDetails -> {
                showDetails()
            }

            R.id.btPhotos -> {
                showPhotos()
            }

            R.id.btProfileUpload -> {
                btActionUpload = 1
                browseCameraAndGallery()
            }

            R.id.btBannerUplaod -> {
                btActionUpload = 2
                browseCameraAndGallery()
            }

            R.id.btIp1 -> {
                btActionUpload = 3
                browseCameraAndGallery()
            }

            R.id.btIp2 -> {
                btActionUpload = 4
                browseCameraAndGallery()
            }

            R.id.btIp3 -> {
                btActionUpload = 5
                browseCameraAndGallery()
            }

            R.id.btEp1 -> {
                btActionUpload = 6
                browseCameraAndGallery()
            }

            R.id.btEp2 -> {
                btActionUpload = 7
                browseCameraAndGallery()
            }

            R.id.btEp3 -> {
                btActionUpload = 8
                browseCameraAndGallery()
            }


        }
    }

    // this function is used for open the menu for opening gallery of camera
    private fun browseCameraAndGallery() {
        val items = mutableListOf<CharSequence>("Take Photo")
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

    // this function is used for open the camera
    private fun cameraIntent() {
        ImagePicker.with(this)
            .crop(150f, 150f)
            .cameraOnly()
            .compress(1024)
            .maxResultSize(1080, 1080)
            .start()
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
            val imagePath = MediaUtility.getPath(requireContext(), uri)
            val imageFile = if (imagePath != null) {
                File(imagePath)
            } else {
                // Fallback: copy URI content to a temporary file
                val inputStream = requireContext().contentResolver.openInputStream(uri)
                inputStream?.let {
                    val tempFile = File(requireContext().cacheDir, "selected_image_${System.currentTimeMillis()}.jpg")
                    FileOutputStream(tempFile).use { outputStream ->
                        it.copyTo(outputStream)
                    }
                    it.close()
                    tempFile
                } ?: run {
                    alertErrorDialog("Failed to load image")
                    return
                }
            }
            
            if (!isNetworkAvailable(requireActivity())) {
                alertErrorDialog(getString(R.string.no_internet))
                return
            }
            
            when (btActionUpload) {
                1 -> updateEmployerLogo(imageFile)
                2 -> updateEmployerBanner(imageFile)
                3 -> updateEmployerInteriorPhoto(imageFile, 1)
                4 -> updateEmployerInteriorPhoto(imageFile, 2)
                5 -> updateEmployerInteriorPhoto(imageFile, 3)
                6 -> updateEmployerExteriorPhoto(imageFile, 1)
                7 -> updateEmployerExteriorPhoto(imageFile, 2)
                8 -> updateEmployerExteriorPhoto(imageFile, 3)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            alertErrorDialog("Error loading image: ${e.message}")
        }
    }

    // This Function is used for get User Profile
    @SuppressLint("SetTextI18n")
    private fun getUserProfile() { // 1 - personal //2 - Professional

        lifecycleScope.launch {
            binding.tvProgressBar.visibility = View.VISIBLE

            employerViewModel.getUserEmployerProfile(sessionManager.getBearerToken())
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        binding.tvProgressBar.visibility = View.GONE
                        try {

                            sessionManager.setUserEmail(checkFieldSting(jsonObjectData["data"].asJsonObject["email"]))
                            sessionManager.setUserPhone(checkFieldSting(jsonObjectData["data"].asJsonObject["mobile"]))

                            binding.etName.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["name"])
                            binding.etCompanyAndStoreName.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["company_name"])

                            binding.etAddress.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["address"])

                            binding.etState.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["state_name"])
                            binding.etCity.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["city_name"])
                            binding.etZip.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["zip"])
                            binding.etVillage.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["village"])
                            binding.etCategory.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["category_name"])
                            binding.etSubCategory.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["sub_category_name"])

                            binding.etOpeningHours.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["from_time"]) + " - " + checkFieldSting(
                                    jsonObjectData["data"].asJsonObject["to_time"]
                                )

                            fromTime =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["from_time"])
                            toTime = checkFieldSting(jsonObjectData["data"].asJsonObject["to_time"])

                            binding.etWorkingHoursBoys.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["boys_from_time"]) + " - " + checkFieldSting(
                                    jsonObjectData["data"].asJsonObject["boys_to_time"]
                                )

                            fromTimeBoys =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["boys_from_time"])
                            toTimeBoys =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["boys_to_time"])

                            binding.etWorkingHoursGirls.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["girls_from_time"]) + " - " + checkFieldSting(
                                    jsonObjectData["data"].asJsonObject["girls_to_time"]
                                )

                            fromTimeGirls =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["girls_from_time"])
                            toTimeGirls =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["girls_to_time"])


                            binding.etContactNo.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["mobile"])
                            binding.etNoOfFloor.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["floor"])
                            binding.etCompanyLook.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["company_look_label"])

                            binding.etTypeOfBusiness.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["business_type"])

                            Glide.with(requireActivity())
                                .load(AppConstant.MEDIA_BASE_URL + checkFieldSting(jsonObjectData["data"].asJsonObject["logo"]))
                                .placeholder(R.drawable.company_icon).into(binding.tvProfile)

                            Glide.with(requireActivity())
                                .load(AppConstant.MEDIA_BASE_URL + checkFieldSting(jsonObjectData["data"].asJsonObject["banner"]))
                                .placeholder(R.drawable.no_image).into(binding.tvBannerImage)

                            Glide.with(requireActivity())
                                .load(AppConstant.MEDIA_BASE_URL + checkFieldSting(jsonObjectData["data"].asJsonObject["photo1"]))
                                .placeholder(R.drawable.no_image).into(binding.tvIp1)

                            Glide.with(requireActivity())
                                .load(AppConstant.MEDIA_BASE_URL + checkFieldSting(jsonObjectData["data"].asJsonObject["photo2"]))
                                .placeholder(R.drawable.no_image).into(binding.tvIp2)

                            Glide.with(requireActivity())
                                .load(AppConstant.MEDIA_BASE_URL + checkFieldSting(jsonObjectData["data"].asJsonObject["photo3"]))
                                .placeholder(R.drawable.no_image).into(binding.tvIp3)

                            Glide.with(requireActivity())
                                .load(AppConstant.MEDIA_BASE_URL + checkFieldSting(jsonObjectData["data"].asJsonObject["photo4"]))
                                .placeholder(R.drawable.no_image).into(binding.tvEp1)

                            Glide.with(requireActivity())
                                .load(AppConstant.MEDIA_BASE_URL + checkFieldSting(jsonObjectData["data"].asJsonObject["photo5"]))
                                .placeholder(R.drawable.no_image).into(binding.tvEp2)

                            Glide.with(requireActivity())
                                .load(AppConstant.MEDIA_BASE_URL + checkFieldSting(jsonObjectData["data"].asJsonObject["photo6"]))
                                .placeholder(R.drawable.no_image).into(binding.tvEp3)


                            if (checkFieldArray(jsonObjectData["data"].asJsonObject["opening_days"]) != null){
                                binding.etOpeningDays.text = checkFieldArray(jsonObjectData["data"].asJsonObject["opening_days"])!!.joinToString(",")
                            }

                            showDetails()

                        } catch (e: Exception) {
                            alertErrorDialog(e.toString())
                        }
                    }
                }

        }
    }

    // ImagePicker library requires onActivityResult - it doesn't expose createIntent() for ActivityResultLauncher
    @Deprecated("Deprecated in Java - ImagePicker library requires this method")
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
            data.data?.let { uri ->
                val imagePath = MediaUtility.getPath(requireContext(), uri)
                val imageFile = if (imagePath != null) {
                    File(imagePath)
                } else {
                    // Fallback: copy URI content to a temporary file
                    val inputStream = requireContext().contentResolver.openInputStream(uri)
                    inputStream?.let {
                        val tempFile = File(requireContext().cacheDir, "camera_image_${System.currentTimeMillis()}.jpg")
                        FileOutputStream(tempFile).use { outputStream ->
                            it.copyTo(outputStream)
                        }
                        it.close()
                        tempFile
                    } ?: return
                }
                
                if (!isNetworkAvailable(requireActivity())) {
                    alertErrorDialog(getString(R.string.no_internet))
                    return
                }
                
                when (btActionUpload) {
                    1 -> updateEmployerLogo(imageFile)
                    2 -> updateEmployerBanner(imageFile)
                    3 -> updateEmployerInteriorPhoto(imageFile, 1)
                    4 -> updateEmployerInteriorPhoto(imageFile, 2)
                    5 -> updateEmployerInteriorPhoto(imageFile, 3)
                    6 -> updateEmployerExteriorPhoto(imageFile, 1)
                    7 -> updateEmployerExteriorPhoto(imageFile, 2)
                    8 -> updateEmployerExteriorPhoto(imageFile, 3)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // this function is used for to get image from gallery
    private fun onSelectFromGalleryResultant(data: Intent) {
        try {
            when (btActionUpload) {
                1 -> { // Logo Upload
                    if (!isNetworkAvailable(requireActivity())) {
                        alertErrorDialog(getString(R.string.no_internet))
                    } else {
                        updateEmployerLogo(
                            File(
                                MediaUtility.getPath(
                                    requireContext(),
                                    data.data!!
                                )
                            )
                        )
                    }

                }

                2 -> { // Upload Banner
                    if (!isNetworkAvailable(requireActivity())) {
                        alertErrorDialog(getString(R.string.no_internet))
                    } else {
                        updateEmployerBanner(
                            File(
                                MediaUtility.getPath(
                                    requireContext(),
                                    data.data!!
                                )
                            )
                        )
                    }

                }

                3 -> { // Upload Interior Photo 1

                    if (!isNetworkAvailable(requireActivity())) {
                        alertErrorDialog(getString(R.string.no_internet))
                    } else {
                        updateEmployerInteriorPhoto(
                            File(
                                MediaUtility.getPath(
                                    requireContext(),
                                    data.data!!
                                )
                            ), 1
                        )
                    }

                }

                4 -> {// Upload Interior Photo 2
                    if (!isNetworkAvailable(requireActivity())) {
                        alertErrorDialog(getString(R.string.no_internet))
                    } else {
                        updateEmployerInteriorPhoto(
                            File(
                                MediaUtility.getPath(
                                    requireContext(),
                                    data.data!!
                                )
                            ), 2
                        )

                    }

                }

                5 -> {// Upload Interior Photo 3
                    if (!isNetworkAvailable(requireActivity())) {
                        alertErrorDialog(getString(R.string.no_internet))
                    } else {
                        updateEmployerInteriorPhoto(
                            File(
                                MediaUtility.getPath(
                                    requireContext(),
                                    data.data!!
                                )
                            ), 3
                        )
                    }

                }

                6 -> { // Upload Exterior Photo 1
                    if (!isNetworkAvailable(requireActivity())) {
                        alertErrorDialog(getString(R.string.no_internet))
                    } else {
                        updateEmployerExteriorPhoto(
                            File(
                                MediaUtility.getPath(
                                    requireContext(),
                                    data.data!!
                                )
                            ), 1
                        )
                    }


                }

                7 -> {// Upload Exterior Photo 2
                    if (!isNetworkAvailable(requireActivity())) {
                        alertErrorDialog(getString(R.string.no_internet))
                    } else {
                        updateEmployerExteriorPhoto(
                            File(
                                MediaUtility.getPath(
                                    requireContext(),
                                    data.data!!
                                )
                            ), 2
                        )
                    }

                }

                8 -> {// Upload Exterior Photo 3
                    if (!isNetworkAvailable(requireActivity())) {
                        alertErrorDialog(getString(R.string.no_internet))
                    } else {
                        updateEmployerExteriorPhoto(
                            File(
                                MediaUtility.getPath(
                                    requireContext(),
                                    data.data!!
                                )
                            ), 3
                        )
                    }

                }

            }
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }
    }

    // this function is used for edit attorney profile
    private fun updateEmployerLogo(image: File?) {

        val imageRequestBody = image?.asRequestBody("application/octet-stream".toMediaType())
        val imagePart = imageRequestBody?.let {
            MultipartBody.Part.createFormData("logo", image.name, it)
        }

        lifecycleScope.launch {
            employerViewModel.updateEmployerLogo(
                sessionManager.getBearerToken(),
                imagePart
            ).observe(viewLifecycleOwner) { jsonObject ->
                val jsonObjectData = checkResponse(jsonObject)
                Log.e("Edit Profile", "True")
                if (jsonObjectData != null) {
                    try {
                        Glide.with(requireActivity())
                            .load(image)
                            .into(binding.tvProfile)

                        Toast.makeText(
                            requireContext(),
                            jsonObjectData["message"].asString,
                            Toast.LENGTH_SHORT
                        ).show()
                    } catch (e: Exception) {
                        alertErrorDialog(e.toString())
                    }
                }

            }
        }
    }

    // this function is used for edit attorney profile
    private fun updateEmployerBanner(image: File?) {

        val imageRequestBody = image?.asRequestBody("application/octet-stream".toMediaType())
        val imagePart = imageRequestBody?.let {
            MultipartBody.Part.createFormData("banner", image.name, it)
        }

        lifecycleScope.launch {
            employerViewModel.updateEmployerBanner(
                sessionManager.getBearerToken(),
                imagePart
            ).observe(viewLifecycleOwner) { jsonObject ->
                val jsonObjectData = checkResponse(jsonObject)
                Log.e("Edit Profile", "True")
                if (jsonObjectData != null) {
                    try {
                        Glide.with(requireActivity())
                            .load(image)
                            .into(binding.tvBannerImage)

                        Toast.makeText(
                            requireContext(),
                            jsonObjectData["message"].asString,
                            Toast.LENGTH_SHORT
                        ).show()
                    } catch (e: Exception) {
                        alertErrorDialog(e.toString())
                    }
                }

            }
        }
    }

    // this function is used for edit attorney profile
    private fun updateEmployerInteriorPhoto(image: File?, type: Int) {

        val bodyName = when (type) {
            1 -> "photo1"
            2 -> "photo2"
            else -> "photo3"
        }

        val imageRequestBody = image?.asRequestBody("application/octet-stream".toMediaType())
        val imagePart = imageRequestBody?.let {
            MultipartBody.Part.createFormData(bodyName, image.name, it)
        }

        lifecycleScope.launch {
            employerViewModel.updateEmployerInteriorPhoto(
                sessionManager.getBearerToken(),
                imagePart
            ).observe(viewLifecycleOwner) { jsonObject ->
                val jsonObjectData = checkResponse(jsonObject)
                Log.e("Edit Profile", "True")
                if (jsonObjectData != null) {
                    try {

                        when (type) {
                            1 -> {
                                Glide.with(requireActivity())
                                    .load(image)
                                    .placeholder(R.drawable.no_image)
                                    .into(binding.tvIp1)
                            }

                            2 -> {
                                Glide.with(requireActivity())
                                    .load(image)
                                    .placeholder(R.drawable.no_image)
                                    .into(binding.tvIp2)
                            }

                            else -> {
                                Glide.with(requireActivity())
                                    .load(image)
                                    .placeholder(R.drawable.no_image)
                                    .into(binding.tvIp3)
                            }
                        }

                        Toast.makeText(
                            requireContext(),
                            jsonObjectData["message"].asString,
                            Toast.LENGTH_SHORT
                        ).show()
                    } catch (e: Exception) {
                        alertErrorDialog(e.toString())
                    }
                }

            }
        }
    }

    // this function is used for edit attorney profile
    private fun updateEmployerExteriorPhoto(image: File?, type: Int) {

        val bodyName = when (type) {
            1 -> "photo4"
            2 -> "photo5"
            else -> "photo6"
        }

        val imageRequestBody = image?.asRequestBody("application/octet-stream".toMediaType())
        val imagePart = imageRequestBody?.let {
            MultipartBody.Part.createFormData(bodyName, image.name, it)
        }

        lifecycleScope.launch {
            employerViewModel.updateEmployerExteriorPhoto(
                sessionManager.getBearerToken(),
                imagePart
            ).observe(viewLifecycleOwner) { jsonObject ->
                val jsonObjectData = checkResponse(jsonObject)
                Log.e("Edit Profile", "True")
                if (jsonObjectData != null) {
                    try {
                        when (type) {
                            1 -> {
                                Glide.with(requireActivity())
                                    .load(image)
                                    .placeholder(R.drawable.no_image)
                                    .into(binding.tvEp1)
                            }

                            2 -> {
                                Glide.with(requireActivity())
                                    .load(image)
                                    .placeholder(R.drawable.no_image)
                                    .into(binding.tvEp2)
                            }

                            else -> {
                                Glide.with(requireActivity())
                                    .load(image)
                                    .placeholder(R.drawable.no_image)
                                    .into(binding.tvEp3)
                            }
                        }

                        Toast.makeText(
                            requireContext(),
                            jsonObjectData["message"].asString,
                            Toast.LENGTH_SHORT
                        ).show()
                    } catch (e: Exception) {
                        alertErrorDialog(e.toString())
                    }
                }

            }
        }
    }


}