package ao.co.isptec.aplm.projecto.domain

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("app_session", Context.MODE_PRIVATE)

    private val _currentSession = MutableStateFlow(loadSession())
    val currentSession = _currentSession.asStateFlow()

    private fun loadSession(): Session {
        val userId = prefs.getInt("LOGGED_IN_USER_ID", -1)
        return if (userId != -1) {
            Session(isLoggedIn = true, userId = userId, locationId = 1) // Localização simulada = 1 (Centro)
        } else {
            Session()
        }
    }

    fun login(userId: Int) {
        prefs.edit().putInt("LOGGED_IN_USER_ID", userId).apply()
        _currentSession.value = Session(isLoggedIn = true, userId = userId, locationId = 1)
    }

    fun logout() {
        prefs.edit().remove("LOGGED_IN_USER_ID").apply()
        _currentSession.value = Session()
    }
}

data class Session(
    val isLoggedIn: Boolean = false,
    val userId: Int? = null,
    val locationId: Int? = null // Simula a localização atual do utilizador
)
