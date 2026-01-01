package com.example.composejob.viewmodels

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.composejob.models.ServiceOffer
import com.example.composejob.models.ServiceRequest
import com.example.composejob.repository.ServiceRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

sealed class ServiceUiEvent {
    object Success : ServiceUiEvent()
    data class Error(val message: String) : ServiceUiEvent()
}

class ServiceViewModel(private val repository: ServiceRepository = ServiceRepository()) : ViewModel() {

    // Common State
    var title by mutableStateOf("")
    var selectedCategory by mutableStateOf("Select a Service Category")
    var description by mutableStateOf("")
    var amount by mutableStateOf("")
    var completionTime by mutableStateOf("")
    var selectedImageUris by mutableStateOf<List<Uri>>(emptyList())

    private val _uiEvent = MutableSharedFlow<ServiceUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    var isSubmitting by mutableStateOf(false)
        private set

    fun onImageSelected(uris: List<Uri>) {
        selectedImageUris = uris
    }

    fun addServiceOffer() {
        if (!validateInputs()) return
        
        viewModelScope.launch {
            isSubmitting = true
            try {
                val offer = ServiceOffer(
                    title = "I will $title",
                    category = selectedCategory,
                    description = description,
                    images = selectedImageUris.map { it.toString() },
                    amount = "GH₵ $amount",
                    completionTime = completionTime,
                    userId = repository.currentUserId
                )
                repository.addServiceOffer(offer)
                _uiEvent.emit(ServiceUiEvent.Success)
                clearForm()
            } catch (e: Exception) {
                _uiEvent.emit(ServiceUiEvent.Error(e.message ?: "Failed to add offer"))
            } finally {
                isSubmitting = false
            }
        }
    }

    fun addServiceRequest() {
        if (!validateInputs()) return

        viewModelScope.launch {
            isSubmitting = true
            try {
                val request = ServiceRequest(
                    title = title,
                    category = selectedCategory,
                    description = description,
                    images = selectedImageUris.map { it.toString() },
                    amount = "GH₵ $amount",
                    completionTime = completionTime,
                    userId = repository.currentUserId
                )
                repository.addServiceRequest(request)
                _uiEvent.emit(ServiceUiEvent.Success)
                clearForm()
            } catch (e: Exception) {
                _uiEvent.emit(ServiceUiEvent.Error(e.message ?: "Failed to add request"))
            } finally {
                isSubmitting = false
            }
        }
    }

    private fun validateInputs(): Boolean {
        if (title.isBlank() || selectedCategory == "Select a Service Category" || description.isBlank() || amount.isBlank() || completionTime.isBlank()) {
            viewModelScope.launch { _uiEvent.emit(ServiceUiEvent.Error("Please fill in all fields")) }
            return false
        }
        return true
    }

    private fun clearForm() {
        title = ""
        selectedCategory = "Select a Service Category"
        description = ""
        amount = ""
        completionTime = ""
        selectedImageUris = emptyList()
    }
}
