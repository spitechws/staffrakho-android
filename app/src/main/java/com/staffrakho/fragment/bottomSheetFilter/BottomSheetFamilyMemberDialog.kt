package com.staffrakho.fragment.bottomSheetFilter


import android.annotation.SuppressLint
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.FrameLayout
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.staffrakho.R
import com.staffrakho.dataModel.AllFilterList
import com.staffrakho.dataModel.Model1
import com.staffrakho.databinding.BottomSheetFamilyMemberBinding
import com.staffrakho.networkModel.BaseResponse
import com.staffrakho.networkModel.jobSeekerNetworkPanel.JobSeekerViewModel
import com.staffrakho.utility.SessionManager
import kotlinx.coroutines.launch

class BottomSheetFamilyMemberDialog(
    val id: Int?,
    val name: String?,
    val relationName: String?,
    val livingWithYou: String?,
) : BottomSheetDialogFragment(), View.OnClickListener {

    lateinit var binding: BottomSheetFamilyMemberBinding

    lateinit var sessionManager: SessionManager
    private lateinit var jobSeekerViewModel: JobSeekerViewModel

    private var relationId: String? = null
    private var livingWithYoouId: String = "Yes"


    @SuppressLint("UseCompatLoadingForDrawables")
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.setOnShowListener {
            val bottomSheet =
                dialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.background = resources.getDrawable(R.drawable.bottom_white_layout, null)
            val behavior = BottomSheetBehavior.from(bottomSheet!!)
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
            behavior.isHideable = false
            behavior.isDraggable = false
        }
        dialog.setCancelable(false)
        return dialog
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isCancelable = false
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = BottomSheetFamilyMemberBinding.inflate(
            LayoutInflater.from(requireActivity()),
            container,
            false
        )
        return binding.root
    }


    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialog?.setCanceledOnTouchOutside(false)
        sessionManager = SessionManager(requireContext())
        jobSeekerViewModel = ViewModelProvider(this)[JobSeekerViewModel::class.java]



        binding.btnApplyFilter.setOnClickListener(this)
        binding.btCloseFilter.setOnClickListener(this)
        binding.btnClose.setOnClickListener(this)


        val livingWithYou = ArrayList<String>()
        livingWithYou.add("Select")
        livingWithYou.add("Yes")
        livingWithYou.add("No")

        val livingWithYouAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            livingWithYou
        )
        livingWithYouAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerLivingWithYou.adapter = livingWithYouAdapter
        binding.spinnerLivingWithYou.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>,
                    view: View?,
                    position: Int,
                    id: Long,
                ) {
                    livingWithYoouId = livingWithYou[position]

                }

                override fun onNothingSelected(parent: AdapterView<*>) {
                    // Do nothing
                }
            }

        getAllFilterList()
        if (id != null) {
            binding.etName.setText(name)
            val defaultRelation = relationName
            val defaultIndex = livingWithYou.indexOf(defaultRelation)
            if (defaultIndex != -1) {
                binding.spinnerRelation.setSelection(defaultIndex)
                livingWithYoouId = livingWithYou[defaultIndex]
            }

            binding.btnApplyFilter.text = "Update"
        }
    }


    @SuppressLint("UseRequireInsteadOfGet")
    override fun onClick(view: View?) {
        when (view!!.id) {
            R.id.btnApplyFilter -> {
                if (checkValidation()) {
                    if (id != null) {
                        updateFamilyMember()
                    } else {
                        addFamilyMember()
                    }
                }
            }

            R.id.btCloseFilter -> {
                dismiss()
            }

            R.id.btnClose -> {
                dismiss()
            }

        }

    }

    private fun checkValidation(): Boolean {
        if (binding.etName.text.toString().isEmpty()) {
            alertErrorDialog("Fill the family member name")
            return false
        } else if (relationId == null) {
            alertErrorDialog("Select the Relation")
            return false
        } else {
            return true
        }

    }


    private fun getAllFilterList() {
        lifecycleScope.launch {

            jobSeekerViewModel.getAllFilterList(sessionManager.getBearerToken())
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {
                            val allFilterList =
                                Gson().fromJson(jsonObjectData, AllFilterList::class.java)


                            val relationsName = mutableListOf("Select")
                            relationsName.addAll(allFilterList.data.relations.map { it.name.toString() })

                            val relationsAdapter = ArrayAdapter(
                                requireContext(),
                                android.R.layout.simple_spinner_item,
                                relationsName
                            )

                            relationsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                            binding.spinnerRelation.adapter = relationsAdapter
                            binding.spinnerRelation.onItemSelectedListener =
                                object : AdapterView.OnItemSelectedListener {
                                    override fun onItemSelected(
                                        parent: AdapterView<*>,
                                        view: View?,
                                        position: Int,
                                        id: Long,
                                    ) {
                                        relationId = if (position > 0) {
                                            allFilterList.data.relations[position - 1].id
                                        } else {
                                            null // or any other default value
                                        }
                                    }

                                    override fun onNothingSelected(parent: AdapterView<*>) {
                                        // Do nothing
                                    }
                                }

                            if (id != null) {
                                binding.etName.setText(name)

                                val defaultRelation = relationName
                                val defaultIndex = relationsName.indexOf(defaultRelation)
                                if (defaultIndex != -1) {
                                    binding.spinnerRelation.setSelection(defaultIndex)
                                    relationId = allFilterList.data.relations[defaultIndex].id
                                }

                            }


                        } catch (e: Exception) {
                            alertErrorDialog(e.toString())
                        }
                    }
                }
        }

    }

    private fun addFamilyMember() {
        lifecycleScope.launch {
            jobSeekerViewModel.addFamilyMember(
                sessionManager.getBearerToken(),
                binding.etName.text.toString(),
                relationId!!,
                livingWithYoouId
            )
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {
                            alertErrorDialog(jsonObjectData["message"].asString)
                            dismiss()
                            findNavController().navigate(R.id.openProfileScreen)
                        } catch (e: Exception) {
                            alertErrorDialog(e.toString())
                        }
                    }
                }
        }

    }


    private fun updateFamilyMember() {
        lifecycleScope.launch {
            jobSeekerViewModel.updateFamilyMember(
                sessionManager.getBearerToken(),
                id!!,
                binding.etName.text.toString(),
                relationId!!,
                livingWithYoouId
            )
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {
                            alertErrorDialog(jsonObjectData["message"].asString)
                            dismiss()
                            findNavController().navigate(R.id.openProfileScreen)
                        } catch (e: Exception) {
                            alertErrorDialog(e.toString())
                        }
                    }
                }
        }

    }

    fun alertErrorDialog(msg: String?) {
        val alertErrorDialog = Dialog(requireActivity())
        alertErrorDialog.setCancelable(false)
        alertErrorDialog.setContentView(R.layout.alertbox_error)

        val layoutParams = WindowManager.LayoutParams()
        layoutParams.copyFrom(alertErrorDialog.window!!.attributes)

        Log.e("Error Message", msg.toString())
        alertErrorDialog.window!!.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT
        )

        alertErrorDialog.window!!.attributes = layoutParams

        val tvTitle: TextView = alertErrorDialog.findViewById(R.id.tv_title)
        val btnOk: TextView = alertErrorDialog.findViewById(R.id.btn_ok)
        tvTitle.text = msg

        btnOk.setOnClickListener {
            alertErrorDialog.dismiss()
        }

        alertErrorDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        alertErrorDialog.show()
    }

    private fun checkResponse(jsonObject: BaseResponse<JsonObject>): JsonObject? {

        if (!jsonObject.isIsError) {
            if (jsonObject.response != null) {
                try {
                    val jsonObjectData: JsonObject = jsonObject.response!!
                    val status = jsonObjectData["success"].asBoolean

                    if (status) {
                        return jsonObjectData
                    } else {
                        alertErrorDialog(jsonObjectData["message"].asString)
                    }

                } catch (e: Exception) {
                    alertErrorDialog(e.toString())
                }

            }
        } else {
            alertErrorDialog(jsonObject.message)
        }
        return null
    }

}