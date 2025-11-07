package ao.co.isptec.aplm.projecto.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import ao.co.isptec.aplm.projecto.AdApplication
import ao.co.isptec.aplm.projecto.ui.login.AuthNavigation
import ao.co.isptec.aplm.projecto.ui.login.LoginViewModel
import ao.co.isptec.aplm.projecto.ui.login.LoginViewModelFactory
import ao.co.isptec.aplm.projecto.ui.main.MainScreen

@Composable
fun RootNavGraph() {
    val context = LocalContext.current
    val app = context.applicationContext as AdApplication
    val sessionManager = app.sessionManager
    val session by sessionManager.currentSession.collectAsState()

    if (session.isLoggedIn) {
        MainScreen(onLogout = {
            // O logout agora é gerido pelo MainViewModel, que é criado dentro do MainScreen
            // Para simplificar, o logout no RootNavGraph pode ser removido, 
            // pois o MainViewModel já tem acesso ao SessionManager.
            // Esta chamada aqui torna-se redundante, mas podemos mantê-la por clareza se desejado.
            // A ação real de logout é iniciada na TopAppBar -> MainViewModel -> SessionManager
        })
    } else {
        val loginViewModel: LoginViewModel = viewModel(
            factory = LoginViewModelFactory(app.userRepository, sessionManager)
        )
        AuthNavigation(loginViewModel = loginViewModel)
    }
}
