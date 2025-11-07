package ao.co.isptec.aplm.projecto.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ao.co.isptec.aplm.projecto.data.model.Tag
import ao.co.isptec.aplm.projecto.domain.FilterState
import ao.co.isptec.aplm.projecto.domain.SortOrder

@Composable
fun FilterBar(
    filterState: FilterState,
    onFilterChanged: (FilterState) -> Unit,
    allTags: List<Tag>
) {
    var searchTerm by remember(filterState.searchTerm) { mutableStateOf(filterState.searchTerm) }

    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
        OutlinedTextField(
            value = searchTerm,
            onValueChange = { 
                searchTerm = it
                onFilterChanged(filterState.copy(searchTerm = it))
            },
            label = { Text("Buscar por título...") },
            modifier = Modifier.fillMaxWidth()
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            item {
                FilterChip(
                    selected = filterState.sortOrder == SortOrder.RECENTES,
                    onClick = { onFilterChanged(filterState.copy(sortOrder = if(filterState.sortOrder == SortOrder.RECENTES) SortOrder.ANTIGOS else SortOrder.RECENTES)) },
                    label = { Text(if (filterState.sortOrder == SortOrder.RECENTES) "Mais Recentes" else "Mais Antigos") },
                    leadingIcon = { Icon(Icons.Default.Check, contentDescription = null) }
                )
            }
            item{
                 FilterChip(
                    selected = filterState.isFeatured,
                    onClick = { onFilterChanged(filterState.copy(isFeatured = !filterState.isFeatured)) },
                    label = { Text("Destaque") },
                    leadingIcon = { if(filterState.isFeatured) Icon(Icons.Default.Check, contentDescription = null) else null }
                )
            }
            items(allTags.size) { index ->
                val tag = allTags[index]
                FilterChip(
                    selected = tag.id in filterState.selectedTagIds,
                    onClick = {
                        val newSet = filterState.selectedTagIds.toMutableSet()
                        if (tag.id in newSet) newSet.remove(tag.id) else newSet.add(tag.id)
                        onFilterChanged(filterState.copy(selectedTagIds = newSet))
                    },
                    label = { Text(tag.name) }
                )
            }
        }
    }
}
