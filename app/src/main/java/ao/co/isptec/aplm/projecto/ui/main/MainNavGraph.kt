package ao.co.isptec.aplm.projecto.ui.main

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import ao.co.isptec.aplm.projecto.ui.createad.CreateAdScreen
import ao.co.isptec.aplm.projecto.ui.home.HomeScreen
import ao.co.isptec.aplm.projecto.ui.locations.LocationsScreen
import ao.co.isptec.aplm.projecto.ui.myads.MyAdsScreen
import ao.co.isptec.aplm.projecto.ui.profile.ProfileScreen
import ao.co.isptec.aplm.projecto.ui.tags.TagsScreen

@Composable
fun MainNavGraph(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController, 
        startDestination = "home", 
        modifier = modifier
    ) {
        composable("home") { HomeScreen(navController = navController) }
        composable("myads") { MyAdsScreen(navController = navController) } // Correção aqui
        composable("locations") { LocationsScreen() }
        composable("tags") { TagsScreen() }
        composable("profile") { ProfileScreen() }
        
        composable("create_ad") { 
            CreateAdScreen(onNavigateBack = { navController.navigateUp() }) 
        }
    }
}
