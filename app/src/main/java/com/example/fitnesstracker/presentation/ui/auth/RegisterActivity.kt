package com.example.fitnesstracker.presentation.ui.auth

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.fitnesstracker.core.Resource
import com.example.fitnesstracker.data.api.RetrofitClient
import com.example.fitnesstracker.data.repository.AuthRepositoryImpl
import com.example.fitnesstracker.databinding.ActivityRegisterBinding

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var viewModel: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val factory = AuthViewModelFactory(AuthRepositoryImpl(RetrofitClient.instance))
        viewModel = ViewModelProvider(this, factory)[AuthViewModel::class.java]

        binding.btnRegister.setOnClickListener {
            val name = binding.etName.text.toString()
            val email = binding.etEmail.text.toString()
            val pass = binding.etPassword.text.toString()
            viewModel.register(name, email, pass)
        }

        viewModel.registerState.observe(this) { resource ->
            when(resource) {
                is Resource.Loading -> binding.progressBar.visibility = View.VISIBLE
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this, "Account Created! Please Login.", Toast.LENGTH_LONG).show()
                    finish() // Go back to Login
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}