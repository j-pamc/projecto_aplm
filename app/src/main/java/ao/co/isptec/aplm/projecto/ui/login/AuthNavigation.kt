package ao.co.isptec.aplm.projecto.ui.login

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ao.co.isptec.aplm.projecto.AdApplication
import androidx.compose.ui.platform.LocalContext

@Composable
fun AuthNavigation(loginViewModel: LoginViewModel) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val app = context.applicationContext as AdApplication

    val registerViewModel: RegisterViewModel = viewModel(
        factory = RegisterViewModelFactory(app.userRepository, app.sessionManager)
    )

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                loginViewModel = loginViewModel,
                onNavigateToRegister = { navController.navigate("register") }
            )
        }
        composable("register") {
            RegisterScreen(
                registerViewModel = registerViewModel,
                onNavigateToLogin = { navController.navigate("login") }
            )
        }
    }
}
