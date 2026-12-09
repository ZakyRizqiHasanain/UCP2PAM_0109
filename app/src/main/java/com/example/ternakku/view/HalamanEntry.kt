package com.example.ternakku.view

import android.R.attr.label
import android.R.attr.singleLine
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.UIStateHewan
import com.example.ternakku.modeldata.isValidTanggalLahir
import com.example.ternakku.modeldata.parseTanggalKeMillis
import com.example.ternakku.uicontroller.routes.DestinasiEntry
import com.example.ternakku.viewmodel.EntryViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryHewanScreen(
    navigateBack: () -> Unit,
    onUnauthorized: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    LaunchedEffect(viewModel.isUnauthorized) {
        if (viewModel.isUnauthorized) {
            onUnauthorized()
        }
    }

    Scaffold(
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
        EntryHewanBody(
            uiStateHewan = viewModel.uiStateHewan,
            isLoading = viewModel.isLoading,
            errorMessage = viewModel.errorMessage,
            onHewanValueChange = viewModel::updateUiState,
            onSaveClick = {
                coroutineScope.launch {
                    if (viewModel.addHewan()) {
                        navigateBack()
                    }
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
fun EntryHewanBody(
    uiStateHewan: UIStateHewan,
    isLoading: Boolean,
    errorMessage: String?,
    onHewanValueChange: (DetailHewan) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_large)),
        modifier = modifier.padding(dimensionResource(id = R.dimen.padding_medium))
    ) {
        FormInputHewan(
            detailHewan = uiStateHewan.detailHewan,
            onValueChange = onHewanValueChange,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        )

        if (!errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Button(
            onClick = onSaveClick,
            enabled = uiStateHewan.isEntryValid && !isLoading,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text(stringResource(R.string.btn_submit))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormInputHewan(
    detailHewan: DetailHewan,
    modifier: Modifier = Modifier,
    onValueChange: (DetailHewan) -> Unit = {},
    enabled: Boolean = true
) {
    val opsiStatus = listOf(
        stringResource(R.string.status_tersedia),
        stringResource(R.string.status_terjual)
    )
    var showDatePicker by remember { mutableStateOf(false) }
    val dateInteractionSource = remember { MutableInteractionSource() }

    LaunchedEffect(dateInteractionSource, enabled) {
        dateInteractionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Release && enabled) {
                showDatePicker = true
            }
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
    ) {
        OutlinedTextField(
            value = detailHewan.nama,
            onValueChange = { onValueChange(detailHewan.copy(nama = it)) },
            label = { Text(stringResource(R.string.nama_hewan)) },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        val isJenisInvalid = detailHewan.jenis.isNotEmpty() &&
            !detailHewan.jenis.all { it in 'a'..'z' || it in 'A'..'Z' || it == ' ' }

        OutlinedTextField(
            value = detailHewan.jenis,
            onValueChange = { input ->
                val filtered = input.filter { it in 'a'..'z' || it in 'A'..'Z' || it == ' ' }
                onValueChange(detailHewan.copy(jenis = filtered))
            },
            label = { Text(stringResource(R.string.jenis_hewan)) },
            isError = isJenisInvalid,
            supportingText = if (isJenisInvalid) {
                { Text("Jenis hewan hanya boleh berisi huruf dan spasi") }
            } else {
                null
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        val isTanggalInvalid = detailHewan.tanggalLahir.isNotEmpty() &&
            !isValidTanggalLahir(detailHewan.tanggalLahir)

        OutlinedTextField(
            value = detailHewan.tanggalLahir,
            onValueChange = {},
            readOnly = true,
            interactionSource = dateInteractionSource,
            label = { Text(stringResource(R.string.tanggal_lahir)) },
            placeholder = { Text("Pilih tanggal (opsional)") },
            isError = isTanggalInvalid,
            supportingText = {
                Text(
                    if (isTanggalInvalid) {
                        "Tanggal tidak valid, pilih ulang dari kalender atau hapus"
                    } else {
                        "Opsional — ketuk untuk memilih tanggal"
                    }
                )
            },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (detailHewan.tanggalLahir.isNotEmpty() && enabled) {
                        IconButton(onClick = { onValueChange(detailHewan.copy(tanggalLahir = "")) }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Hapus tanggal lahir"
                            )
                        }
                    }
                    IconButton(
                        onClick = { if (enabled) showDatePicker = true },
                        enabled = enabled
                    ) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Pilih tanggal lahir"
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        if (showDatePicker) {
            val today = LocalDate.now()
            val todayMillis = today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = parseTanggalKeMillis(detailHewan.tanggalLahir),
                selectableDates = object : SelectableDates {
                    override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                        utcTimeMillis <= todayMillis

                    override fun isSelectableYear(year: Int): Boolean =
                        year <= today.year
                }
            )
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { millis ->
                                val formatted = Instant.ofEpochMilli(millis)
                                    .atZone(ZoneOffset.UTC)
                                    .toLocalDate()
                                    .toString()
                                onValueChange(detailHewan.copy(tanggalLahir = formatted))
                            }
                            showDatePicker = false
                        }
                    ) {
                        Text("Pilih")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text("Batal")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }

        OutlinedTextField(
            value = detailHewan.harga,
            onValueChange = { input ->
                if (input.all { it.isDigit() }) {
                    onValueChange(detailHewan.copy(harga = input))
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            label = { Text(stringResource(R.string.harga_hewan)) },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.status_hewan),
                style = MaterialTheme.typography.bodyMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))) {
                opsiStatus.forEach { pilihan ->
                    Row(
                        modifier = Modifier.selectable(
                            selected = (detailHewan.status == pilihan),
                            enabled = enabled,
                            onClick = { onValueChange(detailHewan.copy(status = pilihan)) },
                            role = Role.RadioButton
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = (detailHewan.status == pilihan),
                            onClick = null,
                            enabled = enabled
                        )
                        Text(
                            text = pilihan,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }
            }
        }

        if (enabled) {
            Text(
                text = stringResource(R.string.required_field),
                modifier = Modifier.padding(start = dimensionResource(id = R.dimen.padding_small))
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(bottom = dimensionResource(id = R.dimen.padding_small)),
            thickness = dimensionResource(id = R.dimen.thickness_divider),
            color = DividerDefaults.color
        )
    }
}
