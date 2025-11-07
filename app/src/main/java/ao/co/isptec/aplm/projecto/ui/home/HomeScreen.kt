package ao.co.isptec.aplm.projecto.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import ao.co.isptec.aplm.projecto.AdApplication
import ao.co.isptec.aplm.projecto.data.model.AdvertisementWithTags
import ao.co.isptec.aplm.projecto.ui.components.FilterBar

@Composable
fun HomeScreen(navController: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as AdApplication
    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(app.advertisementRepository, app.sessionManager.currentSession)
    )

    val allTags by app.tagRepository.allTags.collectAsState(initial = emptyList())
    val filterState by homeViewModel.filterState.collectAsState()
    
    var tabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("Feed", "Recebidos", "Guardados")

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("create_ad") },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Criar Anúncio")
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            TabRow(selectedTabIndex = tabIndex) {
                tabs.forEachIndexed { index, title ->
                    Tab(selected = tabIndex == index, onClick = { tabIndex = index }, text = { Text(title) })
                }
            }
            
            FilterBar(
                filterState = filterState,
                onFilterChanged = { newFilter -> homeViewModel.updateFilter(newFilter) },
                allTags = allTags
            )

            when (tabIndex) {
                0 -> {
                    val ads by homeViewModel.feedAdvertisements.collectAsState()
                    AdList(ads = ads, viewModel = homeViewModel)
                }
                1 -> {
                    // Lógica para recebidos (a implementar pop-ups e ações)
                    Text("Ecrã de Recebidos (A implementar)", modifier = Modifier.padding(16.dp))
                }
                2 -> {
                    val ads by homeViewModel.savedAdvertisements.collectAsState()
                    AdList(ads = ads, viewModel = homeViewModel)
                }
            }
        }
    }
}

@Composable
private fun AdList(ads: List<AdvertisementWithTags>, viewModel: HomeViewModel) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(ads) { adWithTags ->
            val isSaved by viewModel.isAdSaved(adWithTags.advertisement.id).collectAsState(initial = false)
            AdCard(adWithTags = adWithTags, isSaved = isSaved) {
                viewModel.toggleAdSavedState(adWithTags.advertisement.id)
            }
        }
    }
}

@Composable
fun AdCard(adWithTags: AdvertisementWithTags, isSaved: Boolean, onToggleSave: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(adWithTags.advertisement.title, style = MaterialTheme.typography.titleLarge)
                Text(adWithTags.advertisement.description, maxLines = 3, overflow = TextOverflow.Ellipsis)
                Text("Tags: ${adWithTags.tags.joinToString { it.name }}", style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onToggleSave, modifier = Modifier.align(Alignment.TopEnd)) {
                Icon(
                    imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "Guardar"
                )
            }
        }
    }
}
