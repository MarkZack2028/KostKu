package com.kostku.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.kostku.R
import com.kostku.util.formatTanggal
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Kolom tanggal yang dibuka dengan date picker Material 3. Tanpa state sendiri selain
 * terbuka atau tidaknya dialog (state hoisting). DatePicker memakai milidetik UTC.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TanggalField(
    label: String,
    tanggal: LocalDate?,
    onTanggalDipilih: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    teksBantuan: String? = null,
    isError: Boolean = false,
) {
    var tampilkanDialog by rememberSaveable { mutableStateOf(false) }

    OutlinedTextField(
        value = tanggal?.formatTanggal().orEmpty(),
        onValueChange = {},
        readOnly = true,
        label = { Text(label) },
        isError = isError,
        supportingText = teksBantuan?.let { teks -> { Text(teks) } },
        trailingIcon = {
            IconButton(onClick = { tampilkanDialog = true }) {
                Icon(Icons.Filled.DateRange, contentDescription = stringResource(R.string.aksi_pilih_tanggal))
            }
        },
        singleLine = true,
        modifier = modifier.fillMaxWidth(),
    )

    if (tampilkanDialog) {
        val state = rememberDatePickerState(initialSelectedDateMillis = tanggal?.keMilidetikUtc())
        DatePickerDialog(
            onDismissRequest = { tampilkanDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { onTanggalDipilih(it.keLocalDateUtc()) }
                        tampilkanDialog = false
                    },
                ) { Text(stringResource(R.string.aksi_pilih)) }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanDialog = false }) { Text(stringResource(R.string.aksi_batal)) }
            },
        ) {
            DatePicker(state = state)
        }
    }
}

private fun LocalDate.keMilidetikUtc(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun Long.keLocalDateUtc(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()
