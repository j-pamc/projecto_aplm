package ao.co.isptec.aplm.projecto.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.projecto.data.repository.UserRepository
import ao.co.isptec.aplm.projecto.domain.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(private val userRepo: UserRepository, private val sessionManager: SessionManager) : ViewModel() {

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState = _loginState.asStateFlow()

    fun login(email: String, pass: String) {
        // Validação de dados
        if (email.isBlank() || pass.isBlank()) {
            _loginState.value = LoginState.Error("Email e password não podem estar vazios.")
            return
        }

        viewModelScope.launch {
            val user = userRepo.getUserByEmail(email)
            if (user != null && user.passwordHash == pass) { // Validação de mock-login
                sessionManager.login(user.id)
                _loginState.value = LoginState.Success
            } else {
                _loginState.value = LoginState.Error("Credenciais inválidas.")
            }
        }
    }
    
    fun logout() {
        sessionManager.logout()
    }

    fun resetState(){
        _loginState.value = LoginState.Idle
    }
}

sealed class LoginState {
    object Idle : LoginState()
    object Success : LoginState()
    data class Error(val message: String) : LoginState()
}

class LoginViewModelFactory(private val userRepo: UserRepository, private val sessionManager: SessionManager) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LoginViewModel(userRepo, sessionManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
