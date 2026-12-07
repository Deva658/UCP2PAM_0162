package com.example.ternakku.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.ui.viewmodel.AuthViewModel
import com.example.ternakku.ui.viewmodel.HewanViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel,
    onAddHewan: () -> Unit,
    onEditHewan: (Int) -> Unit,
    onLogout: () -> Unit
) {
    val uiState by hewanViewModel.uiState.collectAsState()
    val username by authViewModel.username.collectAsState()
    var hewanToDelete by remember { mutableStateOf<Hewan?>(null) }

    LaunchedEffect(Unit) {
        hewanViewModel.loadHewan()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Katalog TernakKU", fontWeight = FontWeight.Bold)
                        Text("Halo, $username", style = MaterialTheme.typography.labelMedium)
                    }
                },
                actions = {
                    IconButton(onClick = { hewanViewModel.loadHewan() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                    IconButton(onClick = { authViewModel.logout(onLogout) }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddHewan) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Hewan")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { hewanViewModel.onSearchQueryChange(it) },
                placeholder = { Text("Cari nama, jenis, atau status ternak...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { hewanViewModel.onSearchQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            uiState.errorMessage?.let { error ->
                Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (uiState.filteredHewan.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Data ternak tidak ditemukan.")
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(uiState.filteredHewan, key = { it.id }) { hewan ->
                        HewanCard(
                            hewan = hewan,
                            onEdit = { onEditHewan(hewan.id) },
                            onDelete = { hewanToDelete = hewan }
                        )
                    }
                }
            }
        }
    }

    hewanToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { hewanToDelete = null },
            title = { Text("Hapus Data Ternak") },
            text = { Text("Yakin ingin menghapus ${item.nama} (${item.jenis})?") },
            confirmButton = {
                TextButton(onClick = {
                    hewanViewModel.deleteHewan(item.id)
                    hewanToDelete = null
                }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { hewanToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun HewanCard(
    hewan: Hewan,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val rupiahFormat = remember { NumberFormat.getCurrencyInstance(Locale("in", "ID")) }
    val isTersedia = hewan.status.equals("tersedia", ignoreCase = true)

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(hewan.nama, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Jenis: ${hewan.jenis}", style = MaterialTheme.typography.bodyMedium)
                if (!hewan.tanggalLahir.isNullOrBlank()) {
                    Text("Tgl Lahir: ${hewan.tanggalLahir}", style = MaterialTheme.typography.bodySmall)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    rupiahFormat.format(hewan.harga),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                AssistChip(
                    onClick = {},
                    label = { Text(hewan.status.uppercase()) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (isTersedia) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.errorContainer
                    )
                )
            }

            Column {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}