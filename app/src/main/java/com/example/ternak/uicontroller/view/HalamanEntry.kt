package com.example.ternak.uicontroller.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternak.R
import com.example.ternak.modeldata.DetailTernak
import com.example.ternak.modeldata.UIStateTernak
import com.example.ternak.uicontroller.route.DestinasiEntry
import com.example.ternak.uicontroller.viewmodel.EntryViewModel
import com.example.ternak.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryTernakScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    Scaffold(
        containerColor = DarkBg,
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiEntry.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        EntryTernakBody(
            uiStateTernak = viewModel.uiStateTernak,
            onTernakValueChange = viewModel::updateUiState,
            onSaveClick = {
                coroutineScope.launch {
                    viewModel.addTernak()
                    navigateBack()
                }
            },
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}

@Composable
fun EntryTernakBody(
    uiStateTernak: UIStateTernak,
    onTernakValueChange: (DetailTernak) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = modifier.padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(DarkCard)
                .border(1.dp, DarkBorder, RoundedCornerShape(24.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Informasi Hewan Ternak",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            FormInputTernak(
                detailTernak = uiStateTernak.detailTernak,
                onValueChange = onTernakValueChange,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Button(
            onClick = onSaveClick,
            enabled = uiStateTernak.isEntryValid,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = EmeraldPrimary,
                contentColor = Color(0xFF052E16),
                disabledContainerColor = DarkCard,
                disabledContentColor = TextSecondary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                text = stringResource(R.string.btn_submit),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormInputTernak(
    detailTernak: DetailTernak,
    modifier: Modifier = Modifier,
    onValueChange: (DetailTernak) -> Unit = {},
    enabled: Boolean = true
) {
    val opsiStatus = listOf("tersedia", "terjual")
    var showDatePicker by remember { mutableStateOf(false) }

    val todayUtcMillis = remember {
        val localCal = Calendar.getInstance()
        Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                localCal.get(Calendar.YEAR),
                localCal.get(Calendar.MONTH),
                localCal.get(Calendar.DAY_OF_MONTH)
            )
        }.timeInMillis
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = DarkBg,
        unfocusedContainerColor = DarkBg,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedBorderColor = EmeraldPrimary,
        unfocusedBorderColor = DarkBorder
    )

    // Dialog Kalender bebas pilih tanggal lahir (tahun/bulan ke belakang maupun hari ini)
    if (showDatePicker && enabled) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = todayUtcMillis
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            colors = DatePickerDefaults.colors(containerColor = DarkCard),
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            onValueChange(detailTernak.copy(tanggalLahir = formatter.format(Date(millis))))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = DarkCard,
                    titleContentColor = TextSecondary,
                    headlineContentColor = TextPrimary,
                    weekdayContentColor = TextSecondary,
                    subheadContentColor = TextPrimary,
                    yearContentColor = TextPrimary,
                    currentYearContentColor = EmeraldPrimary,
                    selectedYearContentColor = Color(0xFF052E16),
                    selectedYearContainerColor = EmeraldPrimary,
                    dayContentColor = TextPrimary,
                    disabledDayContentColor = TextSecondary.copy(alpha = 0.25f),
                    selectedDayContentColor = Color(0xFF052E16),
                    selectedDayContainerColor = EmeraldPrimary,
                    todayContentColor = EmeraldPrimary,
                    todayDateBorderColor = EmeraldPrimary
                )
            )
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedTextField(
            value = detailTernak.nama,
            onValueChange = { onValueChange(detailTernak.copy(nama = it)) },
            label = { Text("Nama Hewan*", color = TextSecondary) },
            leadingIcon = { Icon(Icons.Default.Pets, contentDescription = null, tint = EmeraldPrimary) },
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )
        OutlinedTextField(
            value = detailTernak.jenis,
            onValueChange = { onValueChange(detailTernak.copy(jenis = it)) },
            label = { Text("Jenis Hewan*", color = TextSecondary) },
            leadingIcon = { Icon(Icons.Default.Category, contentDescription = null, tint = EmeraldPrimary) },
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        // Kolom Tanggal Lahir: Read-Only & membuka kalender saat ditekan
        val dateInteractionSource = remember { MutableInteractionSource() }
        LaunchedEffect(dateInteractionSource) {
            dateInteractionSource.interactions.collect { interaction ->
                if (interaction is PressInteraction.Release && enabled) {
                    showDatePicker = true
                }
            }
        }

        OutlinedTextField(
            value = detailTernak.tanggalLahir,
            onValueChange = {},
            readOnly = true,
            label = { Text("Tanggal Lahir", color = TextSecondary) },
            placeholder = { Text("Ketuk untuk memilih tanggal", color = TextSecondary.copy(alpha = 0.5f)) },
            leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null, tint = EmeraldPrimary) },
            interactionSource = dateInteractionSource,
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        OutlinedTextField(
            value = detailTernak.harga,
            onValueChange = { onValueChange(detailTernak.copy(harga = it)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            label = { Text("Harga (Rp)*", color = TextSecondary) },
            leadingIcon = { Icon(Icons.Default.AttachMoney, contentDescription = null, tint = EmeraldPrimary) },
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        Text(
            text = "Status Ternak",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            opsiStatus.forEach { opsi ->
                val isSelected = detailTernak.status == opsi
                FilterChip(
                    selected = isSelected,
                    onClick = { if (enabled) onValueChange(detailTernak.copy(status = opsi)) },
                    shape = RoundedCornerShape(12.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = DarkBg,
                        labelColor = TextSecondary,
                        selectedContainerColor = EmeraldPrimary.copy(alpha = 0.2f),
                        selectedLabelColor = EmeraldPrimary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = enabled,
                        selected = isSelected,
                        borderColor = DarkBorder,
                        selectedBorderColor = EmeraldPrimary
                    ),
                    label = {
                        Text(
                            text = opsi.replaceFirstChar { it.uppercase() },
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                )
            }
        }

        if (enabled) {
            Text(
                text = stringResource(R.string.required_field),
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
    }
}