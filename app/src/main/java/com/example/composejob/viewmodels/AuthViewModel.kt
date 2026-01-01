package com.example.composejob.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.composejob.models.UserData
import com.example.composejob.repository.AuthRepository
import com.example.composejob.repository.ServiceRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class AuthUiEvent {
    object Success : AuthUiEvent()
    data class Error(val message: String) : AuthUiEvent()
}

class AuthViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : ViewModel() {

    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var confirmPassword by mutableStateOf("")
    var firstname by mutableStateOf("")
    var lastname by mutableStateOf("")
    var dob by mutableStateOf("")
    var selectedCity by mutableStateOf("")
    
    var rememberMe by mutableStateOf(false)
    var isLoading by mutableStateOf(false)
        private set

    private val _uiEvent = MutableSharedFlow<AuthUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    fun login() {
        if (email.isBlank() || password.isBlank()) {
            viewModelScope.launch { _uiEvent.emit(AuthUiEvent.Error("Email and password cannot be empty")) }
            return
        }
        viewModelScope.launch {
            isLoading = true
            try {
                authRepository.signIn(email, password)
                _uiEvent.emit(AuthUiEvent.Success)
            } catch (e: Exception) {
                _uiEvent.emit(AuthUiEvent.Error(e.message ?: "Login failed"))
            } finally {
                isLoading = false
            }
        }
    }

    fun register() {
        if (!validateRegistrationFields()) return
        
        viewModelScope.launch {
            isLoading = true
            try {
                val result = authRepository.signUp(email, password)
                val userId = result.user?.uid ?: throw Exception("User creation failed")
                
                val userData = UserData(
                    userId = userId,
                    firstname = firstname,
                    lastname = lastname,
                    dob = dob,
                    selectedCity = selectedCity
                )
                
                firestore.collection("users").document(userId).set(userData).await()
                
                _uiEvent.emit(AuthUiEvent.Success)
            } catch (e: Exception) {
                _uiEvent.emit(AuthUiEvent.Error(e.message ?: "Registration failed"))
            } finally {
                isLoading = false
            }
        }
    }

    private fun validateRegistrationFields(): Boolean {
        if (firstname.isBlank() || lastname.isBlank() || email.isBlank() || password.isBlank() || selectedCity.isBlank()) {
            viewModelScope.launch { _uiEvent.emit(AuthUiEvent.Error("All fields are required")) }
            return false
        }
        if (password != confirmPassword) {
            viewModelScope.launch { _uiEvent.emit(AuthUiEvent.Error("Passwords do not match")) }
            return false
        }
        return true
    }
}
