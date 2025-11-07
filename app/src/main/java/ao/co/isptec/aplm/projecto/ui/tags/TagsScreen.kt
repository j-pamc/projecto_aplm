package ao.co.isptec.aplm.projecto.ui.tags

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ao.co.isptec.aplm.projecto.AdApplication
import ao.co.isptec.aplm.projecto.data.model.Tag
import kotlinx.coroutines.flow.map

@Composable
fun TagsScreen() {
    val context = LocalContext.current
    val app = context.applicationContext as AdApplication
    val viewModel: TagsViewModel = viewModel(
        factory = TagsViewModelFactory(app.tagRepository, app.sessionManager)
    )

    var tabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("Todas", "Adicionadas", "Minhas")
    var showAddDialog by remember { mutableStateOf(false) }
    var searchTerm by remember { mutableStateOf("") }

    LaunchedEffect(searchTerm) {
        viewModel.setSearchTerm(searchTerm)
    }

    if (showAddDialog) {
        AddTagDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name ->
                if (name.isNotBlank()) {
                    viewModel.createNewTag(name)
                    showAddDialog = false
                    Toast.makeText(context, "Tag '$name' criada!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "O nome não pode ser vazio", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    Scaffold(
        floatingActionButton = { 
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary // Cor de destaque
            ) {
                 Icon(Icons.Default.Add, contentDescription = "Adicionar Tag")
            }
        }
    ) { paddingValues ->
        Column(Modifier.padding(paddingValues)) {
            TabRow(selectedTabIndex = tabIndex) {
                tabs.forEachIndexed { index, title ->
                    Tab(selected = tabIndex == index, onClick = { tabIndex = index }, text = { Text(title) })
                }
            }

            OutlinedTextField(
                value = searchTerm,
                onValueChange = { searchTerm = it },
                label = { Text("Buscar por nome...") },
                modifier = Modifier.fillMaxWidth().padding(8.dp)
            )
            
            val myTagIds by viewModel.myTags.map { tags -> tags.map { it.id }.toSet() }.collectAsState(initial = emptySet())
            val userId = (context.applicationContext as AdApplication).sessionManager.currentSession.value.userId ?: -1

            when (tabIndex) {
                0 -> {
                    val tags by viewModel.allTags.collectAsState()
                    TagList(tags = tags, myTagIds = myTagIds, currentUserId = userId, viewModel = viewModel, tab = TagTab.ALL)
                }
                1 -> {
                    val tags by viewModel.addedByMeTags.collectAsState()
                    TagList(tags = tags, myTagIds = myTagIds, currentUserId = userId, viewModel = viewModel, tab = TagTab.ADDED_BY_ME)
                }
                2 -> {
                    val tags by viewModel.myTags.collectAsState()
                    TagList(tags = tags, myTagIds = myTagIds, currentUserId = userId, viewModel = viewModel, tab = TagTab.MY_TAGS)
                }
            }
        }
    }
}

enum class TagTab { ALL, ADDED_BY_ME, MY_TAGS }

@Composable
private fun TagList(
    tags: List<Tag>,
    myTagIds: Set<Int>,
    currentUserId: Int,
    viewModel: TagsViewModel,
    tab: TagTab
) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(tags) { tag ->
            TagItem(
                tag = tag,
                isMyTag = myTagIds.contains(tag.id),
                wasAddedByMe = tag.userId == currentUserId,
                viewModel = viewModel,
                tab = tab
            )
        }
    }
}

@Composable
private fun TagItem(tag: Tag, isMyTag: Boolean, wasAddedByMe: Boolean, viewModel: TagsViewModel, tab: TagTab) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Confirmar Remoção Permanente") },
            text = { Text("Tem a certeza de que pretende apagar a tag '${tag.name}' da base de dados? Esta ação é irreversível e afetará todos os utilizadores.") },
            confirmButton = { TextButton(onClick = { viewModel.deleteOwnedTag(tag); showDeleteDialog = false }) { Text("Apagar") } },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Cancelar") } }
        )
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(tag.name, modifier = Modifier.weight(1f))

            // Ação principal: Adicionar/Remover da lista "Minhas"
            IconButton(onClick = {
                if (isMyTag) viewModel.removeTagFromMyList(tag.id) else viewModel.addTagToMyList(tag.id)
            }) {
                Icon(
                    imageVector = if (isMyTag) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (isMyTag) "Remover da Minha Lista" else "Adicionar à Minha Lista"
                )
            }
            
            // Ação secundária: Apagar permanentemente (só aparece se a tag foi criada pelo user)
            if (wasAddedByMe && tab != TagTab.ALL) {
                 IconButton(onClick = { showDeleteDialog = true }) {
                    Icon(Icons.Default.Delete, contentDescription = "Apagar Tag Permanentemente")
                }
            }
        }
    }
}

@Composable
private fun AddTagDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Adicionar Nova Tag") },
        text = { OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome da Tag") }) },
        confirmButton = { Button(onClick = { onConfirm(name) }) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
