package ao.co.isptec.aplm.projecto.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.projecto.data.model.User
import ao.co.isptec.aplm.projecto.data.repository.UserRepository
import ao.co.isptec.aplm.projecto.domain.Session
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(private val userRepo: UserRepository, session: Session) : ViewModel() {

    private val userId = session.userId ?: -1

    val currentUser: StateFlow<User?> = userRepo.getUser(userId)
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000), null)

    private val _updateState = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val updateState = _updateState.asStateFlow()

    fun saveChanges(name: String, pass1: String, pass2: String) {
        if (name.isBlank()) {
            _updateState.value = UpdateState.Error("O nome não pode estar vazio.")
            return
        }

        viewModelScope.launch {
            val user = currentUser.filterNotNull().first()
            var updatedUser = user.copy(name = name, updatedAt = System.currentTimeMillis())

            if (pass1.isNotBlank()) {
                if (pass1 != pass2) {
                    _updateState.value = UpdateState.Error("As novas passwords não coincidem.")
                    return@launch
                }
                updatedUser = updatedUser.copy(passwordHash = pass1)
            }
            
            userRepo.update(updatedUser)
            _updateState.value = UpdateState.Success("Perfil atualizado com sucesso!")
        }
    }

    fun resetState() {
        _updateState.value = UpdateState.Idle
    }
}

sealed class UpdateState {
    object Idle : UpdateState()
    data class Success(val message: String) : UpdateState()
    data class Error(val message: String) : UpdateState()
}

class ProfileViewModelFactory(private val userRepo: UserRepository, private val session: Session) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProfileViewModel(userRepo, session) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
