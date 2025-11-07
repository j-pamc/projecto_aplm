package ao.co.isptec.aplm.projecto.ui.tags

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.projecto.data.model.Tag
import ao.co.isptec.aplm.projecto.data.repository.TagRepository
import ao.co.isptec.aplm.projecto.domain.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TagsViewModel(private val repository: TagRepository, sessionManager: SessionManager) : ViewModel() {

    private val userId = sessionManager.currentSession.value.userId ?: -1

    private val _searchTerm = MutableStateFlow("")

    val allTags: StateFlow<List<Tag>> = repository.allTags
        .combine(_searchTerm) { tags, term ->
            if (term.isBlank()) tags else tags.filter { it.name.contains(term, ignoreCase = true) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val addedByMeTags: StateFlow<List<Tag>> = repository.getTagsAddedByUser(userId)
        .combine(_searchTerm) { tags, term ->
            if (term.isBlank()) tags else tags.filter { it.name.contains(term, ignoreCase = true) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myTags: StateFlow<List<Tag>> = repository.getMyTags(userId)
        .combine(_searchTerm) { tags, term ->
            if (term.isBlank()) tags else tags.filter { it.name.contains(term, ignoreCase = true) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchTerm(term: String) {
        _searchTerm.value = term
    }

    fun createNewTag(name: String) {
        viewModelScope.launch {
            repository.insert(Tag(name = name, userId = userId, isActive = true))
        }
    }

    fun deleteOwnedTag(tag: Tag) {
        viewModelScope.launch {
            repository.delete(tag)
        }
    }

    fun addTagToMyList(tagId: Int) {
        viewModelScope.launch {
            repository.addTagToMyList(userId, tagId)
        }
    }

    fun removeTagFromMyList(tagId: Int) {
        viewModelScope.launch {
            repository.removeTagFromMyList(userId, tagId)
        }
    }
}

class TagsViewModelFactory(private val repository: TagRepository, private val sessionManager: SessionManager) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TagsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TagsViewModel(repository, sessionManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
