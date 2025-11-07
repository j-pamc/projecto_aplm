package ao.co.isptec.aplm.projecto.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.projecto.data.model.User
import ao.co.isptec.aplm.projecto.data.repository.UserRepository
import ao.co.isptec.aplm.projecto.domain.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RegisterViewModel(private val userRepo: UserRepository, private val sessionManager: SessionManager) : ViewModel() {

    private val _registerState = MutableStateFlow<LoginState>(LoginState.Idle)
    val registerState = _registerState.asStateFlow()

    fun register(name: String, email: String, pass1: String, pass2: String) {
        if (name.isBlank() || email.isBlank() || pass1.isBlank()) {
            _registerState.value = LoginState.Error("Todos os campos são obrigatórios.")
            return
        }
        if (pass1 != pass2) {
            _registerState.value = LoginState.Error("As passwords não coincidem.")
            return
        }

        viewModelScope.launch {
            if (userRepo.getUserByEmail(email) != null) {
                _registerState.value = LoginState.Error("Este email já está em uso.")
                return@launch
            }
            val newUser = User(name = name, email = email, passwordHash = pass1)
            userRepo.insert(newUser)
            val createdUser = userRepo.getUserByEmail(email) // Get user again to ensure we have the ID
            if(createdUser != null){
                sessionManager.login(createdUser.id)
                _registerState.value = LoginState.Success
            } else {
                 _registerState.value = LoginState.Error("Ocorreu um erro ao criar a conta.")
            }
        }
    }

    fun resetState() {
        _registerState.value = LoginState.Idle
    }
}

class RegisterViewModelFactory(private val userRepo: UserRepository, private val sessionManager: SessionManager) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RegisterViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RegisterViewModel(userRepo, sessionManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
