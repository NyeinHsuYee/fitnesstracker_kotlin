package com.example.fitnesstracker.presentation.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.fitnesstracker.R
import com.example.fitnesstracker.core.SessionManager
import com.example.fitnesstracker.databinding.FragmentProfileBinding
import com.example.fitnesstracker.presentation.ui.auth.LoginActivity

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private lateinit var binding: FragmentProfileBinding
    private lateinit var sessionManager: SessionManager

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentProfileBinding.bind(view)
        sessionManager = SessionManager(requireContext())

        binding.tvUserName.text = sessionManager.getUserName()
        binding.tvUserEmail.text = "User ID: ${sessionManager.getUserId()}" // Or fetch email if you saved it

        binding.btnLogout.setOnClickListener {
            sessionManager.logout()
            val intent = Intent(requireContext(), LoginActivity::class.java)
            // Clear back stack so user can't go back to profile
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}