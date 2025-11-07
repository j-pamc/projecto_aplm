package ao.co.isptec.aplm.projecto.ui.myads

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.projecto.data.model.Advertisement
import ao.co.isptec.aplm.projecto.data.model.AdvertisementStatus
import ao.co.isptec.aplm.projecto.data.model.AdvertisementWithTags
import ao.co.isptec.aplm.projecto.data.repository.AdvertisementRepository
import ao.co.isptec.aplm.projecto.domain.FilterState
import ao.co.isptec.aplm.projecto.domain.Session
import ao.co.isptec.aplm.projecto.domain.SortOrder
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MyAdsViewModel(private val repository: AdvertisementRepository, session: Session) : ViewModel() {

    private val userId = session.userId ?: -1
    private val _filterState = MutableStateFlow(FilterState())
    val filterState = _filterState.asStateFlow()

    private val myAllAds: Flow<List<AdvertisementWithTags>> = repository.getAdsByUserId(userId)

    private val filteredAds = myAllAds
        .combine(_filterState) { ads, filter ->
            val filteredByText = if (filter.searchTerm.isBlank()) ads else ads.filter { it.advertisement.title.contains(filter.searchTerm, true) }
            val filteredByFeatured = if (filter.isFeatured) filteredByText.filter { it.advertisement.isFeatured } else filteredByText
            val filteredByTags = if (filter.selectedTagIds.isEmpty()) filteredByFeatured else filteredByFeatured.filter { ad -> ad.tags.any { it.id in filter.selectedTagIds } }

            when (filter.sortOrder) {
                SortOrder.RECENTES -> filteredByTags.sortedByDescending { it.advertisement.createdAt }
                SortOrder.ANTIGOS -> filteredByTags.sortedBy { it.advertisement.createdAt }
            }
        }

    val publishedAds: StateFlow<List<AdvertisementWithTags>> = filteredAds
        .map { ads -> ads.filter { it.advertisement.status == AdvertisementStatus.PUBLISHED && it.advertisement.expiresAt > System.currentTimeMillis() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val draftAds: StateFlow<List<AdvertisementWithTags>> = filteredAds
        .map { ads -> ads.filter { it.advertisement.status == AdvertisementStatus.DRAFT } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val historyAds: StateFlow<List<AdvertisementWithTags>> = filteredAds
        .map { ads -> ads.filter { it.advertisement.status == AdvertisementStatus.PUBLISHED && it.advertisement.expiresAt <= System.currentTimeMillis() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun moveToHistory(advertisement: Advertisement) {
        viewModelScope.launch {
            // Em vez de um status HISTORY, apenas alteramos a data de expiração para o passado
            repository.update(advertisement.copy(expiresAt = System.currentTimeMillis() - 1))
        }
    }

    fun deletePermanently(advertisement: Advertisement) = viewModelScope.launch { repository.delete(advertisement) }
    fun publishDraft(advertisement: Advertisement) = viewModelScope.launch { repository.update(advertisement.copy(status = AdvertisementStatus.PUBLISHED)) }
    fun updateFilter(newFilter: FilterState) { _filterState.value = newFilter }
}

class MyAdsViewModelFactory(private val repository: AdvertisementRepository, private val session: Session) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MyAdsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MyAdsViewModel(repository, session) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
