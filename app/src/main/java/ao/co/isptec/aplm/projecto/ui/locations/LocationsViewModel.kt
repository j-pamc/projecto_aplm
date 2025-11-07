// LocationsViewModel.kt

package ao.co.isptec.aplm.projecto.ui.locations

import ao.co.isptec.aplm.projecto.util.GeocoderManager // Importar o novo manager
import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.projecto.data.repository.LocationRepository
import ao.co.isptec.aplm.projecto.domain.Session
import ao.co.isptec.aplm.projecto.data.model.Location as AppLocation
import ao.co.isptec.aplm.projecto.util.LocationManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import ao.co.isptec.aplm.projecto.util.AddressDetails

// 1. ViewModel agora precisa do LocationManager
class LocationsViewModel(
    private val repository: LocationRepository,
    private val session: Session,
    private val locationManager: LocationManager,
    private val geocoderManager: GeocoderManager // Adicionar nova dependência
) : ViewModel() {

    private val _searchTerm = MutableStateFlow("")

    val locations: StateFlow<List<AppLocation>> = repository.allLocations
        .combine(_searchTerm) { locations, term ->
            if (term.isBlank()) locations else locations.filter {
                it.neighborhood.contains(term, ignoreCase = true) ||
                        it.city.contains(term, ignoreCase = true) ||
                        it.state.contains(term, ignoreCase = true)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentDeviceLocation = MutableStateFlow<android.location.Location?>(null)
    val currentDeviceLocation: StateFlow<android.location.Location?> =
        _currentDeviceLocation.asStateFlow()


    private val _addressDetails = MutableStateFlow<AddressDetails?>(null)
    val addressDetails: StateFlow<AddressDetails?> = _addressDetails.asStateFlow()

    private val _selectedLocation = MutableStateFlow<AppLocation?>(null)
    val selectedLocation: StateFlow<AppLocation?> = _selectedLocation.asStateFlow()

    // 3. Nova função para pedir a localização
    fun fetchCurrentLocation() {
        viewModelScope.launch {
            _currentDeviceLocation.value = null // Limpa os dados antigos
            _addressDetails.value = null

            val location = locationManager.getCurrentLocation()
            _currentDeviceLocation.value = location

            // 2. Se a localização for obtida, busca os detalhes do endereço
            if (location != null) {
                _addressDetails.value =
                    geocoderManager.getAddressDetails(location.latitude, location.longitude)
            }
        }
    }

    fun setSearchTerm(term: String) {
        _searchTerm.value = term
    }

    fun selectLocationByName(name: String) {
        viewModelScope.launch {
            // Procura na lista atual de localizações pelo nome correspondente.
            _selectedLocation.value = locations.value.find { it.neighborhood == name }
        }
    }


    // 4. Modificar addNewLocation para usar a localização real
    fun addNewLocation(name: String, onResult: (success: Boolean, message: String?) -> Unit) {
        viewModelScope.launch {
            val deviceLocation = _currentDeviceLocation.value

            if (deviceLocation == null) {
                // Se a localização for nula, chama o callback com falha
                onResult(false, "Não foi possível obter a localização. Tente novamente.")
                return@launch // Interrompe a execução da função
            }

            // Se a localização não for nula, continua o processo
            val addressDetails = _addressDetails.value // Já temos os detalhes do passo anterior
            val newLocation = ao.co.isptec.aplm.projecto.data.model.Location(
                neighborhood = name,
                latitude = deviceLocation.latitude,
                longitude = deviceLocation.longitude,
                country = addressDetails?.country ?: "Angola",
                state = addressDetails?.state ?: "Província Desconhecida",
                city = addressDetails?.city ?: "Cidade Desconhecida",
                municipality = addressDetails?.municipality ?: "Município Desconhecido"
            )
            repository.insert(newLocation)

            // Chama o callback com sucesso
            onResult(true, "Localização '$name' adicionada!")
        }
    }
}

// 5. Atualizar a Factory para passar o LocationManager
class LocationsViewModelFactory(
    private val repository: LocationRepository,
    private val session: Session,
    private val locationManager: LocationManager,
    private val geocoderManager: GeocoderManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LocationsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LocationsViewModel(repository, session, locationManager, geocoderManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
