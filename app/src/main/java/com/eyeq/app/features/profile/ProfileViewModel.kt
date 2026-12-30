package com.eyeq.app.features.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eyeq.app.core.database.UserProfileEntity
import com.eyeq.app.data.repository.EyeQRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileMessageState(
    val statusMessage: String? = null,
    val showDeleteDialog: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: EyeQRepository
) : ViewModel() {

    val profile: StateFlow<UserProfileEntity?> = repository.primaryProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _uiState = MutableStateFlow(ProfileMessageState())
    val uiState: StateFlow<ProfileMessageState> = _uiState.asStateFlow()

    fun saveOrUpdateProfile(name: String, ageText: String, notes: String) {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            _uiState.update { it.copy(statusMessage = "Please enter a name.") }
            return
        }
        val parsedAge = ageText.trim().takeIf { it.isNotEmpty() }?.toIntOrNull()
        if (ageText.isNotBlank() && (parsedAge == null || parsedAge !in 1..120)) {
            _uiState.update { it.copy(statusMessage = "Age must be between 1 and 120.") }
            return
        }

        viewModelScope.launch {
            val current = profile.value
            if (current == null) {
                repository.saveProfile(trimmedName, parsedAge, notes, isGuest = false)
                _uiState.update { it.copy(statusMessage = "Profile created locally.") }
            } else {
                repository.updateProfile(current, trimmedName, parsedAge, notes)
                _uiState.update { it.copy(statusMessage = "Profile updated.") }
            }
        }
    }

    fun requestDelete() {
        _uiState.update { it.copy(showDeleteDialog = true) }
    }

    fun dismissDelete() {
        _uiState.update { it.copy(showDeleteDialog = false) }
    }

    fun confirmDeleteProfile() {
        val current = profile.value ?: return
        viewModelScope.launch {
            repository.deleteProfile(current)
            _uiState.update {
                it.copy(showDeleteDialog = false, statusMessage = "Profile deleted.")
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
