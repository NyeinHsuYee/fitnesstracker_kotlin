package com.example.fitnesstracker.presentation.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitnesstracker.core.Resource
import com.example.fitnesstracker.domain.model.User
import com.example.fitnesstracker.domain.repository.AuthRepository
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _loginState = MutableLiveData<Resource<User>>()
    val loginState: LiveData<Resource<User>> = _loginState

    private val _registerState = MutableLiveData<Resource<Boolean>>()
    val registerState: LiveData<Resource<Boolean>> = _registerState

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _loginState.value = Resource.Error("Please fill all fields")
            return
        }

        _loginState.value = Resource.Loading()
        viewModelScope.launch {
            _loginState.value = repository.login(email, pass)
        }
    }

    fun register(name: String, email: String, pass: String) {
        if (name.isBlank() || email.isBlank() || pass.length < 6) {
            _registerState.value = Resource.Error("Invalid input. Password must be 6+ chars.")
            return
        }

        _registerState.value = Resource.Loading()
        viewModelScope.launch {
            _registerState.value = repository.register(name, email, pass)
        }
    }
}