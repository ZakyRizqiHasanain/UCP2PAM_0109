package com.example.ternakku.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.uicontroller.routes.DestinasiHome
import com.example.ternakku.viewmodel.HomeViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.StatusUiHewan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navigateToItemEntry: () -> Unit,
    onHewanClick: (Int) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val snackbarHostState = remember { SnackbarHostState() }
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }
    var hewanYangAkanDihapus by remember { mutableStateOf<DataHewan?>(null) }

    val statusUiHewan = viewModel.listHewan
    val pesanAksi = viewModel.pesanAksi

    LaunchedEffect(Unit) {
        viewModel.loadHewan()
    }

    LaunchedEffect(statusUiHewan) {
        if (statusUiHewan is StatusUiHewan.Unauthorized) {
            onLogout()
        }
    }

    LaunchedEffect(pesanAksi) {
        if (pesanAksi != null) {
            snackbarHostState.showSnackbar(pesanAksi)
            viewModel.clearPesanAksi()
        }
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiHome.titleRes),
                canNavigateBack = false,
                scrollBehavior = scrollBehavior,
                actions = {
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = stringResource(R.string.logout)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = navigateToItemEntry,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_large))
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.entry_hewan)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            Text(
                text = "Halo, ${viewModel.getUsername()}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(
                    horizontal = dimensionResource(id = R.dimen.padding_medium),
                    vertical = dimensionResource(id = R.dimen.padding_small)
                )
            )

            OutlinedTextField(
                value = viewModel.searchQuery,
                onValueChange = viewModel::updateSearchQuery,
                placeholder = { Text(stringResource(R.string.search_hint)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null
                    )
                },
                trailingIcon = {
                    if (viewModel.searchQuery.isNotBlank()) {
                        IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = null
                            )
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(id = R.dimen.padding_medium))
            )

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_small)))

            HomeBody(
                statusUiHewan = statusUiHewan,
                searchQuery = viewModel.searchQuery,
                retryAction = { viewModel.loadHewan() },
                onHewanClick = onHewanClick,
                onDeleteClick = { hewanYangAkanDihapus = it },
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(stringResource(R.string.logout)) },
            text = { Text(stringResource(R.string.tanya_logout)) },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(stringResource(R.string.no))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout()
                        onLogout()
                    }
                ) {
                    Text(stringResource(R.string.yes))
                }
            }
        )
    }

    if (hewanYangAkanDihapus != null) {
        AlertDialog(
            onDismissRequest = { hewanYangAkanDihapus = null },
            title = { Text(stringResource(R.string.attention)) },
            text = { Text(stringResource(R.string.tanya_hapus)) },
            dismissButton = {
                TextButton(onClick = { hewanYangAkanDihapus = null }) {
                    Text(stringResource(R.string.no))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val target = hewanYangAkanDihapus
                        hewanYangAkanDihapus = null
                        if (target != null) {
                            viewModel.hapusHewan(target.id)
                        }
                    }
                ) {
                    Text(stringResource(R.string.yes))
                }
            }
        )
    }
}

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