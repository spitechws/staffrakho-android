package com.staffrakho.fragment.businessScreen

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.navigation.fragment.findNavController
import com.staffrakho.R
import com.staffrakho.databinding.FragmentProfileBinding
import com.staffrakho.databinding.FragmentProfileBusinessBinding
import com.staffrakho.utility.SessionManager


class ProfileBusinessFragment : Fragment() , View.OnClickListener{

    lateinit var binding: FragmentProfileBusinessBinding
    lateinit var sessionManager: SessionManager


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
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

        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    findNavController().navigate(R.id.openMenuScreen)
                }
            }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)


        binding.btDetails.setOnClickListener(this)
        binding.btPhotos.setOnClickListener(this)
        showDetails()
    }

    private fun showDetails() {
        binding.btDetails.setTextColor(resources.getColor(R.color.blueTextColor))
        binding.btPhotos.setTextColor(resources.getColor(R.color.lightTextColor))
        binding.tvPersonalDetail.visibility = View.VISIBLE
        binding.tvPhotosBox.visibility = View.GONE
    }

    private fun showPhotos(){
        binding.btDetails.setTextColor(resources.getColor(R.color.lightTextColor))
        binding.btPhotos.setTextColor(resources.getColor(R.color.blueTextColor))
        binding.tvPhotosBox.visibility = View.VISIBLE
        binding.tvPersonalDetail.visibility = View.GONE
    }

    override fun onClick(p0: View?) {
        when(p0!!.id){
            R.id.btDetails ->{
                showDetails()
            }

            R.id.btPhotos ->{
                showPhotos()
            }
        }
    }

}