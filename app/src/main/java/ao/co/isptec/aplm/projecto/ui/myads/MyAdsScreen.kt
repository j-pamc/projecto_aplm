package ao.co.isptec.aplm.projecto.ui.myads

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Share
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
fun MyAdsScreen(navController: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as AdApplication
    val viewModel: MyAdsViewModel = viewModel(
        factory = MyAdsViewModelFactory(app.advertisementRepository, app.sessionManager.currentSession.value)
    )

    var tabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("Publicados", "Rascunho", "Histórico")
    val allTags by app.tagRepository.allTags.collectAsState(initial = emptyList())
    val filterState by viewModel.filterState.collectAsState()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("create_ad") },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Criar Anúncio")
            }
        }
    ) { innerPadding ->
        Column(Modifier.padding(innerPadding)) {
            TabRow(selectedTabIndex = tabIndex) { tabs.forEachIndexed { index, title -> Tab(selected = tabIndex == index, onClick = { tabIndex = index }, text = { Text(title) }) } }
            
            FilterBar(filterState = filterState, onFilterChanged = { viewModel.updateFilter(it) }, allTags = allTags)

            when (tabIndex) {
                0 -> {
                    val ads by viewModel.publishedAds.collectAsState()
                    MyAdList(ads = ads, tab = MyAdsTab.PUBLISHED, viewModel = viewModel)
                }
                1 -> {
                    val ads by viewModel.draftAds.collectAsState()
                    MyAdList(ads = ads, tab = MyAdsTab.DRAFT, viewModel = viewModel)
                }
                2 -> {
                    val ads by viewModel.historyAds.collectAsState()
                    MyAdList(ads = ads, tab = MyAdsTab.HISTORY, viewModel = viewModel)
                }
            }
        }
    }
}

enum class MyAdsTab { PUBLISHED, DRAFT, HISTORY }

@Composable
private fun MyAdList(ads: List<AdvertisementWithTags>, tab: MyAdsTab, viewModel: MyAdsViewModel) {
    val context = LocalContext.current
    var adToProcess by remember { mutableStateOf<AdvertisementWithTags?>(null) }
    var dialogType by remember { mutableStateOf("") }

    if (adToProcess != null) {
        val ad = adToProcess!!.advertisement
        val title = when(dialogType) {
            "history" -> "Mover para Histórico"
            else -> "Confirmar Remoção"
        }
        val text = when(dialogType) {
            "history" -> "Este anúncio deixará de ser visível para outros utilizadores."
            else -> "Esta ação é permanente. Deseja continuar?"
        }
        AlertDialog(
            onDismissRequest = { adToProcess = null },
            title = { Text(title) },
            text = { Text(text) },
            confirmButton = { TextButton(onClick = {
                if (dialogType == "history") viewModel.moveToHistory(ad) else viewModel.deletePermanently(ad)
                adToProcess = null
            }) { Text("Confirmar") } },
            dismissButton = { TextButton(onClick = { adToProcess = null }) { Text("Cancelar") } }
        )
    }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        items(ads) { adWithTags ->
            Column {
                Card(modifier = Modifier.fillMaxWidth()) {
                     Box(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(adWithTags.advertisement.title, style = MaterialTheme.typography.titleLarge)
                            Text(adWithTags.advertisement.description, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        }
                        // Botão de apagar/mover para histórico no canto do card
                        if (tab == MyAdsTab.PUBLISHED) {
                             IconButton(onClick = { adToProcess = adWithTags; dialogType = "history" }, modifier = Modifier.align(Alignment.TopEnd)) {
                                Icon(Icons.Default.History, contentDescription = "Mover para Histórico")
                            }
                        }
                        if (tab == MyAdsTab.DRAFT || tab == MyAdsTab.HISTORY) {
                             IconButton(onClick = { adToProcess = adWithTags; dialogType = "delete" }, modifier = Modifier.align(Alignment.TopEnd)) {
                                Icon(Icons.Default.Delete, contentDescription = "Eliminar Permanentemente")
                            }
                        }
                    }
                }
                // Botões de ação principais abaixo do card
                 Row(modifier = Modifier.fillMaxWidth().padding(top=4.dp), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                     if(tab == MyAdsTab.PUBLISHED){
                        Button(onClick = { Toast.makeText(context, "Partilha não implementada.", Toast.LENGTH_SHORT).show() }) {
                            Icon(Icons.Default.Share, contentDescription = "Partilhar"); Spacer(Modifier.width(4.dp)); Text("Partilhar")
                        }
                     }
                     if(tab == MyAdsTab.DRAFT){
                         Button(onClick = { viewModel.publishDraft(adWithTags.advertisement) }) {
                            Icon(Icons.Default.Publish, contentDescription = "Publicar"); Spacer(Modifier.width(4.dp)); Text("Publicar")
                        }
                     }
                }
            }
        }
    }
}
