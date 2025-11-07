package ao.co.isptec.aplm.projecto.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.projecto.data.model.AdvertisementWithTags
import ao.co.isptec.aplm.projecto.data.repository.AdvertisementRepository
import ao.co.isptec.aplm.projecto.domain.FilterState
import ao.co.isptec.aplm.projecto.domain.Session
import ao.co.isptec.aplm.projecto.domain.SortOrder
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(private val repository: AdvertisementRepository, sessionFlow: StateFlow<Session>) : ViewModel() {

    private val currentUserId = sessionFlow.value.userId ?: -1
    private val _filterState = MutableStateFlow(FilterState())
    val filterState = _filterState.asStateFlow()

    val feedAdvertisements: StateFlow<List<AdvertisementWithTags>> = sessionFlow
        .flatMapLatest { session ->
            if (session.locationId == null || session.userId == null) flowOf(emptyList())
            else repository.getActivePublishedForFeed(System.currentTimeMillis(), session.locationId, session.userId)
        }
        .combine(_filterState) { ads, filter ->
            // ... lógica de filtros ...
            ads
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedAdvertisements: StateFlow<List<AdvertisementWithTags>> = repository.getSavedAdsForUser(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun isAdSaved(adId: Int): Flow<Boolean> = repository.isAdSavedByUser(currentUserId, adId)

    fun toggleAdSavedState(adId: Int) {
        viewModelScope.launch {
            repository.toggleAdSavedState(currentUserId, adId, isAdSaved(adId).first())
        }
    }
    
    fun updateFilter(newFilterState: FilterState) {
        _filterState.value = newFilterState
    }
}

class HomeViewModelFactory(private val repository: AdvertisementRepository, private val sessionFlow: StateFlow<Session>) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(repository, sessionFlow) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
