package ao.co.isptec.aplm.projecto.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.projecto.data.model.Location
import ao.co.isptec.aplm.projecto.data.model.User
import ao.co.isptec.aplm.projecto.data.repository.LocationRepository
import ao.co.isptec.aplm.projecto.data.repository.UserRepository
import ao.co.isptec.aplm.projecto.domain.SessionManager
import kotlinx.coroutines.flow.*

class MainViewModel(
    userRepo: UserRepository,
    locationRepo: LocationRepository,
    private val sessionManager: SessionManager
) : ViewModel() {
    
    private val session = sessionManager.currentSession.value
    private val userId = session.userId ?: -1
    private val locationId = session.locationId ?: -1

    val currentUser: StateFlow<User?> = userRepo.getUser(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentLocation: StateFlow<Location?> = locationRepo.getLocationById(locationId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun logout() {
        sessionManager.logout()
    }
}

class MainViewModelFactory(
    private val userRepo: UserRepository,
    private val locationRepo: LocationRepository,
    private val sessionManager: SessionManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(userRepo, locationRepo, sessionManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
