package com.example.ternakku.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ternakku.R
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.viewmodel.StatusUiHewan

@Composable
fun HomeBody(
    statusUiHewan: StatusUiHewan,
    searchQuery: String,
    retryAction: () -> Unit,
    onHewanClick: (Int) -> Unit,
    onDeleteClick: (DataHewan) -> Unit,
    modifier: Modifier = Modifier
) {
    when (statusUiHewan) {
        is StatusUiHewan.Loading -> LoadingScreen(modifier = modifier)
        is StatusUiHewan.Unauthorized -> LoadingScreen(modifier = modifier)
        is StatusUiHewan.Error -> ErrorScreen(
            message = statusUiHewan.message,
            retryAction = retryAction,
            modifier = modifier
        )
        is StatusUiHewan.Success -> {
            if (statusUiHewan.hewan.isEmpty()) {
                Box(
                    modifier = modifier.padding(dimensionResource(id = R.dimen.padding_medium)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (searchQuery.isBlank()) {
                            stringResource(R.string.deskripsi_no_item)
                        } else {
                            stringResource(R.string.deskripsi_no_search)
                        }
                    )
                }
            } else {
                DaftarHewan(
                    itemHewan = statusUiHewan.hewan,
                    onHewanClick = onHewanClick,
                    onDeleteClick = onDeleteClick,
                    modifier = modifier
                )
            }
        }
    }
}

@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(8.dp))
            Text(stringResource(R.string.loading))
        }
    }
}

@Composable
fun ErrorScreen(
    message: String,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(dimensionResource(id = R.dimen.padding_medium)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.gagal),
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = retryAction) {
            Text(stringResource(R.string.retry))
        }
    }
}

@Composable
fun DaftarHewan(
    itemHewan: List<DataHewan>,
    onHewanClick: (Int) -> Unit,
    onDeleteClick: (DataHewan) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        items(items = itemHewan, key = { it.id }) { hewan ->
            KartuHewan(
                hewan = hewan,
                onDeleteClick = { onDeleteClick(hewan) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = dimensionResource(id = R.dimen.padding_medium),
                        vertical = dimensionResource(id = R.dimen.padding_small)
                    )
                    .clickable { onHewanClick(hewan.id) }
            )
        }
    }
}

@Composable
fun KartuHewan(
    hewan: DataHewan,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = hewan.nama,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = hewan.jenis,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.delete)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Rp ${hewan.harga}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = hewan.status,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (hewan.status == "tersedia") {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                )
            }
        }
    }
}