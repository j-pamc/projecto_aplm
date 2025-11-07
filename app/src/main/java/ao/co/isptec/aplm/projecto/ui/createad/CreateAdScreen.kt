package ao.co.isptec.aplm.projecto.ui.createad

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ao.co.isptec.aplm.projecto.AdApplication
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import ao.co.isptec.aplm.projecto.util.GeocoderManager
import ao.co.isptec.aplm.projecto.util.LocationManager
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CreateAdScreen(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as AdApplication
    val locationManager = remember { LocationManager(context) }
    val geocoderManager = remember { GeocoderManager(context) }

    val viewModel: CreateAdViewModel = viewModel(
        factory = CreateAdViewModelFactory(
            app.advertisementRepository,
            app.locationRepository,
            app.tagRepository,
            app.sessionManager.currentSession.value,
            locationManager,
            geocoderManager
        )
    )

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val allTags by viewModel.allTags.collectAsState()
    var selectedTagIds by remember { mutableStateOf(setOf<Int>()) }
    var showAddLocationDialog by remember { mutableStateOf(false) }

    // R2: A localização é capturada automaticamente e não é editável
    val currentLocationId = app.sessionManager.currentSession.value.locationId
    //val locationText = if (currentLocationId == 1) "Centro da Cidade" else "Talatona"

    val allLocations by viewModel.allLocations.collectAsState()
    val selectedLocation by viewModel.selectedLocation.collectAsState()
    var isLocationDropdownExpanded by remember { mutableStateOf(false) }
    // O texto na dropdown vai refletir o local selecionado
    val locationSearchText = selectedLocation?.neighborhood ?: ""

    // Estados para os DatePickers
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    val startDate by viewModel.startDate.collectAsState()
    val endDate by viewModel.endDate.collectAsState()
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    var showTimePickerForStartDate by remember { mutableStateOf(false) }
    var showTimePickerForEndDate by remember { mutableStateOf(false) }
    var tempSelectedDate by remember { mutableStateOf<Long?>(null) }


    val currentLocation by viewModel.currentDeviceLocation.collectAsState()
    val addressDetails by viewModel.addressDetails.collectAsState()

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
            viewModel.fetchCurrentLocation()
        } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    if (showAddLocationDialog) {
        // 6. Agora estas variáveis existem e vêm do `collectAsState`
        AddLocationDialog(
            currentLocation = currentLocation,
            addressDetails = addressDetails,
            onDismiss = { showAddLocationDialog = false },
            onConfirm = { name ->
                if (name.isNotBlank()) {
                    viewModel.addNewLocation(
                        name,
                        currentLocation,
                        addressDetails
                    ) { savedLocation ->
                        showAddLocationDialog = false
                        Toast.makeText(
                            context,
                            "Local '${savedLocation.neighborhood}' adicionado e selecionado!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    Toast.makeText(context, "O nome não pode estar vazio.", Toast.LENGTH_SHORT)
                        .show()
                }
            }
        )
    }

    if (showStartDatePicker) {
        // --- INÍCIO DA VALIDAÇÃO DA DATA DE INÍCIO ---
        val datePickerState = rememberDatePickerState(
            // 1. A data só pode ser selecionada a partir de hoje
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    // Impede a seleção de datas anteriores ao início do dia de hoje
                    return utcTimeMillis >= Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }.timeInMillis
                }
            }
        )
        // --- FIM DA VALIDAÇÃO ---

        DatePickerDialog(
            onDismissRequest = { showStartDatePicker = false },
            confirmButton = {
                Button(onClick = {
                    showStartDatePicker = false
                    datePickerState.selectedDateMillis?.let {
                        tempSelectedDate = it
                        showTimePickerForStartDate = true
                    }
                }) { Text("Confirmar Data") }
            }
        ) { DatePicker(state = datePickerState) }
    }

    if (showTimePickerForStartDate) {
        TimePickerDialog(
            onDismiss = { showTimePickerForStartDate = false },
            onConfirm = { hour, minute ->
                showTimePickerForStartDate = false
                tempSelectedDate?.let { dateMillis ->
                    val calendar = Calendar.getInstance().apply {
                        timeInMillis = dateMillis
                        set(Calendar.HOUR_OF_DAY, hour)
                        set(Calendar.MINUTE, minute)
                    }
                    // Atualiza o ViewModel com o timestamp completo
                    viewModel.setStartDateTime(calendar.timeInMillis)
                }
            }
        )
    }

    if (showEndDatePicker) {
        // --- INÍCIO DA VALIDAÇÃO DA DATA DE FIM ---
        val datePickerState = rememberDatePickerState(
            // 2. A data só pode ser selecionada a partir da data de início
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    // Se a data de início já foi definida, só permite selecionar datas posteriores.
                    // Caso contrário (num cenário improvável), permite a partir de hoje.
                    val startMillis = startDate ?: System.currentTimeMillis()
                    return utcTimeMillis >= startMillis
                }
            }
        )
        // --- FIM DA VALIDAÇÃO ---

        DatePickerDialog(
            onDismissRequest = { showEndDatePicker = false },
            confirmButton = {
                Button(onClick = {
                    showEndDatePicker = false
                    datePickerState.selectedDateMillis?.let {
                        tempSelectedDate = it
                        showTimePickerForEndDate = true
                    }
                }) { Text("Confirmar Data") }
            }
        ) { DatePicker(state = datePickerState) }
    }

    if (showTimePickerForEndDate) {
        TimePickerDialog(
            onDismiss = { showTimePickerForEndDate = false },
            onConfirm = { hour, minute ->
                showTimePickerForEndDate = false
                tempSelectedDate?.let { dateMillis ->
                    val calendar = Calendar.getInstance().apply {
                        timeInMillis = dateMillis
                        set(Calendar.HOUR_OF_DAY, hour)
                        set(Calendar.MINUTE, minute)
                    }
                    viewModel.setEndDateTime(calendar.timeInMillis)
                }
            }
        )
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Criar Anúncio", style = MaterialTheme.typography.headlineMedium)

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Título") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descrição") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 4
            )

            // --- SELEÇÃO DE LOCALIZAÇÃO ---
            Text("Localização", style = MaterialTheme.typography.titleMedium)
            ExposedDropdownMenuBox(
                expanded = isLocationDropdownExpanded,
                onExpandedChange = { isLocationDropdownExpanded = it }
            ) {
                OutlinedTextField(
                    value = locationSearchText,
                    onValueChange = {}, // Não editável diretamente
                    readOnly = true,
                    label = { Text("Selecione um local") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isLocationDropdownExpanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = isLocationDropdownExpanded,
                    onDismissRequest = { isLocationDropdownExpanded = false }
                ) {
                    allLocations.forEach { location ->
                        DropdownMenuItem(
                            text = { Text(location.neighborhood) },
                            onClick = {
                                viewModel.setLocationFromDropdown(location)
                                isLocationDropdownExpanded = false
                            }
                        )
                    }
                }
            }
            Button(
                onClick = { showAddLocationDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("...ou usar e guardar a localização atual")
            }

            // --- SELEÇÃO DE DATAS ---
            Text("Período de Validade", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Campo "Inicia em" (sem alterações na UI, apenas o value já mostra a hora)
                OutlinedTextField(
                    value = startDate?.let { dateFormatter.format(Date(it)) } ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Inicia em") },
                    trailingIcon = {
                        IconButton(onClick = { showStartDatePicker = true }) { // Dispara o fluxo
                            Icon(
                                Icons.Default.DateRange,
                                contentDescription = "Selecionar data e hora de início"
                            )
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
                // Campo "Expira em"
                OutlinedTextField(
                    value = endDate?.let { dateFormatter.format(Date(it)) } ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Expira em") },
                    trailingIcon = {
                        IconButton(onClick = { showEndDatePicker = true }) { // Dispara o fluxo
                            Icon(
                                Icons.Default.DateRange,
                                contentDescription = "Selecionar data e hora de fim"
                            )
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Text("Tags", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                allTags.forEach { tag ->
                    FilterChip(
                        selected = selectedTagIds.contains(tag.id),
                        onClick = {
                            selectedTagIds =
                                if (selectedTagIds.contains(tag.id)) selectedTagIds - tag.id else selectedTagIds + tag.id
                        },
                        label = { Text(tag.name) })
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Button(onClick = {
                    // --- VALIDAÇÃO ---
                    // 1. Validar Título (já existente)
                    if (title.isBlank()) {
                        Toast.makeText(context, "O título é obrigatório.", Toast.LENGTH_SHORT)
                            .show()
                        return@Button
                    }
                    // 2. NOVA VALIDAÇÃO: Validar Localização
                    if (selectedLocation == null) {
                        Toast.makeText(
                            context,
                            "Por favor, selecione uma localização.",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@Button
                    }
                    // 3. NOVA VALIDAÇÃO: Validar Data de Início
                    if (startDate == null) {
                        Toast.makeText(
                            context,
                            "Por favor, defina a data de início.",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@Button
                    }
                    // (Opcional: Podemos também validar a data de fim, mas a de início é a mais crítica)

                    // Se todas as validações passarem, executa a ação
                    viewModel.saveAsDraft(title, description, selectedTagIds.toList())
                    onNavigateBack()
                }) { Text("Salvar Rascunho") }

                Spacer(Modifier.padding(horizontal = 8.dp))

                Button(onClick = {
                    // --- VALIDAÇÃO (idêntica para o botão de publicar) ---
                    // 1. Validar Título
                    if (title.isBlank()) {
                        Toast.makeText(context, "O título é obrigatório.", Toast.LENGTH_SHORT)
                            .show()
                        return@Button
                    }
                    // 2. NOVA VALIDAÇÃO: Validar Localização
                    if (selectedLocation == null) {
                        Toast.makeText(
                            context,
                            "Por favor, selecione uma localização.",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@Button
                    }
                    // 3. NOVA VALIDAÇÃO: Validar Data de Início
                    if (startDate == null) {
                        Toast.makeText(
                            context,
                            "Por favor, defina a data de início.",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@Button
                    }
                    if (endDate == null) {
                        Toast.makeText(
                            context,
                            "Por favor, defina a data de fim.",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@Button
                    }
                    if (startDate != null && endDate!! <= startDate!!) {
                        Toast.makeText(context, "A data de fim deve ser posterior à data de início.", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    // Se todas as validações passarem, executa a ação
                    viewModel.publish(title, description, selectedTagIds.toList())
                    onNavigateBack()
                }) { Text("Publicar") }
            }
        }
    }
}


@Composable
private fun AddLocationDialog(
    currentLocation: android.location.Location?,
    addressDetails: ao.co.isptec.aplm.projecto.util.AddressDetails?,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Adicionar Nome ao Local Atual") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Mostrar os detalhes da localização para o utilizador
                if (currentLocation != null && addressDetails != null) {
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
                    Divider(modifier = Modifier.padding(vertical = 4.dp))
                    Text(
                        "País: ${addressDetails.country}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "Província: ${addressDetails.state}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "Município: ${addressDetails.municipality}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "Cidade: ${addressDetails.city}",
                        style = MaterialTheme.typography.bodySmall
                    )

                } else {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    Text(
                        "A obter detalhes do endereço...",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                // Campo para o utilizador inserir o nome
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome do Local (Ex: Prédio X)") },
                    enabled = (currentLocation != null) // Só ativa quando a localização é obtida
                )
            }
        },
        confirmButton = { Button(onClick = { onConfirm(name) }) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(
    title: String = "Selecione a Hora",
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit
) {
    val timePickerState = rememberTimePickerState(
        initialHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
        initialMinute = Calendar.getInstance().get(Calendar.MINUTE),
        is24Hour = true
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = { onConfirm(timePickerState.hour, timePickerState.minute) }) {
                Text("Confirmar Hora")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(16.dp))
                TimePicker(state = timePickerState)
            }
        }
    )
}