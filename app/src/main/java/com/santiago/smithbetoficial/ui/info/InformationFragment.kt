package com.santiago.smithbetoficial.ui.info

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.santiago.smithbetoficial.databinding.FragmentInformationBinding

class InformationFragment : Fragment() {

    private var _binding: FragmentInformationBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInformationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupLink(binding.websiteLink, "https://smithbet.com")
        setupLink(binding.aboutLink, "https://acerca-de-pedifaster.com")
        setupLink(binding.privacyLink, "https://smithbet.com/politicas")
        setupLink(binding.instagramLink, "https://instagram.com/smithbet")
        setupLink(binding.facebookLink, "https://facebook.com/smithbet")
        setupLink(binding.whatsappLink, "https://wa.me/573242685126")
    }

    private fun setupLink(view: View, url: String) {
        view.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}