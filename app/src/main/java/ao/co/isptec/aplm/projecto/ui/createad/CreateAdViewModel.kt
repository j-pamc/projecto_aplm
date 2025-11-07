package ao.co.isptec.aplm.projecto.ui.createad

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.projecto.data.model.Advertisement
import ao.co.isptec.aplm.projecto.data.model.AdvertisementStatus
import ao.co.isptec.aplm.projecto.data.model.Location
import ao.co.isptec.aplm.projecto.data.model.Tag
import ao.co.isptec.aplm.projecto.data.repository.AdvertisementRepository
import ao.co.isptec.aplm.projecto.data.repository.LocationRepository
import ao.co.isptec.aplm.projecto.data.repository.TagRepository
import ao.co.isptec.aplm.projecto.domain.Session
import ao.co.isptec.aplm.projecto.util.AddressDetails
import ao.co.isptec.aplm.projecto.util.GeocoderManager
import ao.co.isptec.aplm.projecto.util.LocationManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import android.location.Location as AndroidLocation


class CreateAdViewModel(
    private val adRepo: AdvertisementRepository,
    private val locationRepo: LocationRepository,
    private val tagRepo: TagRepository,
    private val session: Session,
    private val locationManager: LocationManager,
    private val geocoderManager: GeocoderManager
) : ViewModel() {

    val allTags: StateFlow<List<Tag>> = tagRepo.allTags.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allLocations: StateFlow<List<Location>> = locationRepo.allLocations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 2. NOVO: Guardar o local selecionado (seja da lista ou o atual)
    private val _selectedLocation = MutableStateFlow<Location?>(null)
    val selectedLocation: StateFlow<Location?> = _selectedLocation.asStateFlow()

    // 3. NOVO: Estados para as datas
    private val _startDate = MutableStateFlow<Long?>(null)
    val startDate: StateFlow<Long?> = _startDate.asStateFlow()

    private val _endDate = MutableStateFlow<Long?>(null)
    val endDate: StateFlow<Long?> = _endDate.asStateFlow()

    private val _currentDeviceLocation = MutableStateFlow<android.location.Location?>(null)
    val currentDeviceLocation: StateFlow<android.location.Location?> =
        _currentDeviceLocation.asStateFlow()

    private val _addressDetails = MutableStateFlow<AddressDetails?>(null)
    val addressDetails: StateFlow<AddressDetails?> = _addressDetails.asStateFlow()

    fun fetchCurrentLocation() {
        viewModelScope.launch {
            _currentDeviceLocation.value = null // Limpa os dados antigos
            _addressDetails.value = null

            val location = locationManager.getCurrentLocation()
            _currentDeviceLocation.value = location

            if (location != null) {
                _addressDetails.value =
                    geocoderManager.getAddressDetails(location.latitude, location.longitude)
            }
        }
    }

    fun setLocationFromDropdown(location: Location) {
        _selectedLocation.value = location
    }

    // 6. NOVAS FUNÇÕES: Para atualizar as datas
    fun setStartDateTime(dateMillis: Long) {
        _startDate.value = dateMillis
    }

    fun setEndDateTime(dateMillis: Long) {
        _endDate.value = dateMillis
    }


    private fun saveAdvertisement(
        title: String,
        description: String,
        tagIds: List<Int>,
        status: AdvertisementStatus
    ) {
        viewModelScope.launch {
            val userId = session.userId ?: return@launch
            val locationId = _selectedLocation.value?.id ?: return@launch // Garante que um local foi selecionado
            val startTime = _startDate.value ?: System.currentTimeMillis()
            val endTime = _endDate.value ?: (startTime + (86400000 * 7)) // Padrão: 7 dias depois do início

            val newAd = Advertisement(
                userId = userId,
                locationId = locationId,
                title = title,
                description = description,
                startsAt = startTime,
                expiresAt = endTime,
                status = status
            )
            adRepo.insert(newAd, tagIds)
        }
    }

    fun publish(title: String, description: String, tagIds: List<Int>) {
        saveAdvertisement(title, description, tagIds, AdvertisementStatus.PUBLISHED)
    }

    fun saveAsDraft(title: String, description: String, tagIds: List<Int>) {
        saveAdvertisement(title, description, tagIds, AdvertisementStatus.DRAFT)
    }

    fun addNewLocation(
        name: String,
        location: AndroidLocation?,
        address: AddressDetails?,
        onFinished: (Location) -> Unit
    ) {
        viewModelScope.launch {
            if (location == null || address == null) {
                onFinished(Location(id=-1, neighborhood="Erro", latitude=0.0, longitude=0.0, country="Erro", state="Erro", city="Erro", municipality="Erro")) // Retorna um local inválido para evitar crash
                return@launch
            }

            val newLocation = Location(
                neighborhood = name,
                latitude = location.latitude,
                longitude = location.longitude,
                country = address.country,
                state = address.state,
                city = address.city,
                municipality = address.municipality
            )

            locationRepo.insert(newLocation)
            val savedLocation = newLocation.copy(id = 0)

            _selectedLocation.value = savedLocation // Define como selecionado
            onFinished(savedLocation)
        }
    }
}

class CreateAdViewModelFactory(
    private val adRepo: AdvertisementRepository,
    private val locationRepo: LocationRepository,
    private val tagRepo: TagRepository,
    private val session: Session,
    // 1. Adicionar os managers aqui
    private val locationManager: LocationManager,
    private val geocoderManager: GeocoderManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CreateAdViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            // 2. Passar os managers ao criar o ViewModel
            return CreateAdViewModel(
                adRepo,
                locationRepo,
                tagRepo,
                session,
                locationManager,
                geocoderManager
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
