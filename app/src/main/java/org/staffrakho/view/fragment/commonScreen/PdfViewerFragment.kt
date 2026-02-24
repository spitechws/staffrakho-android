package org.staffrakho.view.fragment.commonScreen

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.navigation.fragment.findNavController
import org.staffrakho.R
import org.staffrakho.databinding.FragmentPdfViewerBinding
import org.staffrakho.utility.AppConstant
import org.staffrakho.utility.BaseFragment
import org.staffrakho.utility.ValidationData.isNetworkAvailable


class PdfViewerFragment : BaseFragment() {

    lateinit var binding: FragmentPdfViewerBinding
    private lateinit var currentUrl: String

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding =
            FragmentPdfViewerBinding.inflate(
                LayoutInflater.from(requireActivity()),
                container,
                false
            )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Setup back button click listener
        binding.btBack.setOnClickListener {
            navigateBackToProfile()
        }

        // Setup back pressed callback
        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    navigateBackToProfile()
                }
            }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

        // Get PDF URL from arguments
        currentUrl = requireArguments().getString(AppConstant.PDF_URL) ?: ""
        Log.e("PDF URL", currentUrl)

        if (currentUrl.isEmpty()) {
            alertErrorDialog("PDF URL not found")
            return
        }

        if (!isNetworkAvailable(requireActivity())) {
            alertErrorDialog(getString(R.string.no_internet))
        } else {
            setupWebView()
            loadPdf()
        }
    }

    private fun setupWebView() {
        binding.pdfWebView.settings.apply {
            javaScriptEnabled = true
            loadWithOverviewMode = true
            useWideViewPort = true
            builtInZoomControls = true
            displayZoomControls = false
            setSupportZoom(true)
        }

        binding.pdfWebView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                binding.progressBar.visibility = View.GONE
            }

            @Suppress("DEPRECATION")
            override fun onReceivedError(
                view: WebView?,
                errorCode: Int,
                description: String?,
                failingUrl: String?
            ) {
                super.onReceivedError(view, errorCode, description, failingUrl)
                binding.progressBar.visibility = View.GONE
                alertErrorDialog("Failed to load PDF: $description")
            }
        }

        binding.pdfWebView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                super.onProgressChanged(view, newProgress)
                if (newProgress == 100) {
                    binding.progressBar.visibility = View.GONE
                }
            }
        }
    }

    private fun loadPdf() {
        binding.progressBar.visibility = View.VISIBLE
        
        // Use Google Docs Viewer for better PDF rendering
        val pdfUrl = if (currentUrl.startsWith("http://") || currentUrl.startsWith("https://")) {
            "https://docs.google.com/viewer?url=$currentUrl&embedded=true"
        } else {
            currentUrl
        }
        
        binding.pdfWebView.loadUrl(pdfUrl)
    }

    private fun navigateBackToProfile() {
        val sourceFragment = requireArguments().getString(AppConstant.SOURCE_FRAGMENT)
        
        when (sourceFragment) {
            AppConstant.USER_PROFILE_SCREEN -> {
                val bundle = Bundle()
                bundle.putInt(AppConstant.SCREEN, 2)
                findNavController().navigate(R.id.openProfileScreen, bundle)
            }
            AppConstant.USER_PROFILE_VIEW_SCREEN -> {
                val bundle = Bundle()
                bundle.putString(
                    AppConstant.USER_DETAIL,
                    requireArguments().getString(AppConstant.USER_DETAIL)
                )
                findNavController().navigate(R.id.openUserProfileViewScreen, bundle)
            }
            else -> {
                // Default: navigate back
                if (!findNavController().popBackStack()) {
                    requireActivity().finish()
                }
            }
        }
    }

    override fun onDestroyView() {
        binding.pdfWebView.destroy()
        super.onDestroyView()
    }
}