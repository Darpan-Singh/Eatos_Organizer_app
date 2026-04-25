package com.thrillathon.tenant.ui.organiser

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.thrillathon.tenant.model.Organiser
import com.thrillathon.tenant.utils.PreferencesManager

class OrganiserViewModel(application: Application) : AndroidViewModel(application) {

    private val _organizer = MutableLiveData<Organiser>()
    val organiser: LiveData<Organiser> = _organizer

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val preferencesManager = PreferencesManager(application)

    fun loadOrganizer() {
        _loading.value = true
        try {
            val tenantId = preferencesManager.getTenantId()
            val name = preferencesManager.getTenantName()
            val email = preferencesManager.getTenantEmail()
            val phone = preferencesManager.getTenantPhone()
            val type = preferencesManager.getTenantType()
            val plan = preferencesManager.getTenantPlan()
            val status = preferencesManager.getTenantStatus()

            if (tenantId != null && name != null) {
                val organiser = Organiser(
                    tenantId = tenantId,
                    name = name,
                    email = email ?: "",
                    phone = phone ?: "",
                    type = type ?: "",
                    plan = plan ?: "",
                    status = status ?: "active"
                )
                _organizer.value = organiser
                _error.value = null
            } else {
                _error.value = "No profile data found. Please log in again."
            }
        } catch (e: Exception) {
            _error.value = "Error loading profile: ${e.message}"
        } finally {
            _loading.value = false
        }
    }
}
