package ao.co.isptec.aplm.projecto.ui.locations

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.forEach
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ao.co.isptec.aplm.projecto.AdApplication
import ao.co.isptec.aplm.projecto.util.AddressDetails
import ao.co.isptec.aplm.projecto.util.GeocoderManager
import ao.co.isptec.aplm.projecto.util.LocationManager
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import androidx.compose.material.icons.filled.MyLocation
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationsScreen() {
    val context = LocalContext.current
    val app = context.applicationContext as AdApplication

    val locationManager = remember { LocationManager(context) }
    val geocoderManager = remember { GeocoderManager(context) }

    val viewModel: LocationsViewModel = viewModel(
        factory = LocationsViewModelFactory(
            app.locationRepository,
            app.sessionManager.currentSession.value,
            locationManager,
            geocoderManager
        )
    )

    val locations by viewModel.locations.collectAsState()
    val currentDeviceLocation by viewModel.currentDeviceLocation.collectAsState()
    val addressDetails by viewModel.addressDetails.collectAsState()
    val selectedLocation by viewModel.selectedLocation.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var isDropdownExpanded by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }

    // --- LÓGICA DO MAPA ---
    // 1. Ponto inicial para o mapa (Luanda)
    val luanda = LatLng(-8.8368, 13.2343)
    val cameraPositionState = rememberCameraPositionState {
        // A posição inicial agora depende se já temos a localização do utilizador
        position = CameraPosition.fromLatLngZoom(
            currentDeviceLocation?.let { LatLng(it.latitude, it.longitude) } ?: luanda,
            10f
        )
    }

    // 3. Efeito que move a câmara quando a localização do utilizador é encontrada
    LaunchedEffect(currentDeviceLocation) {
        currentDeviceLocation?.let { location ->
            val userLocation = LatLng(location.latitude, location.longitude)
            // --- INÍCIO DA CORREÇÃO ---
            // Só anima se a câmara não estiver já nesta posição.
            // Isto evita a animação desnecessária no arranque.
            val currentCameraPosition = cameraPositionState.position.target
            if (currentCameraPosition.latitude != userLocation.latitude || currentCameraPosition.longitude != userLocation.longitude) {
                // Anima a câmara para a nova posição
                cameraPositionState.animate(
                    update = CameraUpdateFactory.newLatLngZoom(
                        userLocation,
                        18f
                    ), // Mantém o zoom consistente
                    durationMs = 1500 // Animação suave
                )
            }
            // --- FIM DA CORREÇÃO ---
        }
    }

    LaunchedEffect(selectedLocation) {
        selectedLocation?.let { location ->
            val locationLatLng = LatLng(location.latitude, location.longitude)
            cameraPositionState.animate(
                update = CameraUpdateFactory.newLatLngZoom(
                    locationLatLng,
                    17f
                ), // Zoom mais próximo
                durationMs = 1000
            )
        }
    }
    // --- FIM DA LÓGICA DO MAPA ---


    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                viewModel.fetchCurrentLocation()
            } else {
                Toast.makeText(context, "Permissão de localização negada.", Toast.LENGTH_SHORT)
                    .show()
            }
        }
    )


    LaunchedEffect(Unit) {
        if (locationManager.hasLocationPermission()) {
            viewModel.fetchCurrentLocation() // Se já tem permissão, pede a localização imediatamente.
        } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) // Senão, pede permissão.
        }
    }

    LaunchedEffect(searchText) {
        viewModel.setSearchTerm(searchText)
    }

    if (showAddDialog) {
        AddLocationDialog(
            currentLocation = currentDeviceLocation,
            addressDetails = addressDetails,
            onDismiss = { showAddDialog = false },
            onConfirm = { name ->
                if (name.isNotBlank()) {
                    viewModel.addNewLocation(name) { success, message ->
                        if (success) {
                            showAddDialog = false
                        }
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(context, "O nome não pode ser vazio.", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar Localização")
            }
        },
        // Adiciona esta linha para mover o botão para o canto inferior esquerdo
        floatingActionButtonPosition = FabPosition.Start
    ) { paddingValues ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(paddingValues) // Usar o padding do Scaffold!
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ExposedDropdownMenuBox(
                expanded = isDropdownExpanded,
                onExpandedChange = { isDropdownExpanded = it }) {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    label = { Text("Pesquisar local...") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isDropdownExpanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = isDropdownExpanded,
                    onDismissRequest = { isDropdownExpanded = false }
                ) {
                    locations.forEach { location ->
                        // 3. ATUALIZAR O OnClick do item da lista
                        DropdownMenuItem(
                            text = { Text(location.neighborhood) },
                            onClick = {
                                searchText = location.neighborhood
                                isDropdownExpanded = false
                                viewModel.selectLocationByName(location.neighborhood)
                            }
                        )
                    }
                }
            }

            // --- SUBSTITUIÇÃO DO CARD PELO MAPA ---
            Box(modifier = Modifier
                .fillMaxWidth()
                .weight(1f)) {
                GoogleMap(
                    modifier = Modifier.matchParentSize(), // O mapa ocupa todo o espaço do Box
                    cameraPositionState = cameraPositionState
                ) {
                    // Marcador da localização ATUAL do utilizador (vermelho, padrão)
                    currentDeviceLocation?.let { location ->
                        val userPosition = LatLng(location.latitude, location.longitude)
                        Marker(
                            state = MarkerState(position = userPosition),
                            title = "A sua localização",
                            snippet = "Você está aqui"
                        )
                    }

                    // Marcador da localização SELECIONADA (azul)
                    selectedLocation?.let { location ->
                        val locationPosition = LatLng(location.latitude, location.longitude)
                        Marker(
                            state = MarkerState(position = locationPosition),
                            title = location.neighborhood,
                            snippet = "${location.city}, ${location.state}",
                            icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)
                        )
                    }
                }

                // Botão para recentralizar o mapa (NOVO)
                val coroutineScope = rememberCoroutineScope()
                IconButton(
                    onClick = {
                        // Só executa se a localização do dispositivo for conhecida
                        currentDeviceLocation?.let { location ->
                            coroutineScope.launch {
                                val userLocation = LatLng(location.latitude, location.longitude)
                                cameraPositionState.animate(
                                    update = CameraUpdateFactory.newLatLngZoom(userLocation, 18f),
                                    durationMs = 1000
                                )
                            }
                        }
                    },
                    // Alinha o botão no canto superior direito do Box
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = "Voltar à minha localização"
                    )
                }
            }
        }
    }
}


@Composable
private fun AddLocationDialog(
    currentLocation: android.location.Location?,
    addressDetails: AddressDetails?,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Adicionar Nome ao Local Atual") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (currentLocation != null) {
                    Text(
                        "Latitude: ${"%.5f".format(currentLocation.latitude)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Longitude: ${"%.5f".format(currentLocation.longitude)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                    addressDetails?.let { details ->
                        Divider(modifier = Modifier.padding(vertical = 4.dp))
                        Text("País: ${details.country}", style = MaterialTheme.typography.bodySmall)
                        Text(
                            "Província: ${details.state}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text("Cidade: ${details.city}", style = MaterialTheme.typography.bodySmall)
                        Text(
                            "Município: ${details.municipality}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                } else {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    Text(
                        "A obter coordenadas e endereço...",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome do Local (Ex: Prédio X)") })
            }
        },
        confirmButton = { Button(onClick = { onConfirm(name) }) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
    