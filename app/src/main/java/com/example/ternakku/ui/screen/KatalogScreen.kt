package com.example.ternakku.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ternakku.model.HewanDto
import com.example.ternakku.repository.Resource
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols

// Fungsi helper untuk memformat angka harga menjadi format mata uang Rupiah (contoh: Rp 25.000.000)
fun formatRupiah(amount: Int): String {
    val symbols = DecimalFormatSymbols().apply {
        groupingSeparator = '.'
    }
    val formatter = DecimalFormat("#,###", symbols)
    return "Rp ${formatter.format(amount)}"
}

// Layar utama katalog yang menampilkan daftar ternak, pencarian, filter status, serta tombol tambah dan logout
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KatalogScreen(
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToCreate: () -> Unit,
    onLogout: () -> Unit
) {
    // Mengambil state daftar hewan, hasil filter pencarian, dan username peternak dari ViewModel
    val hewanListState by hewanViewModel.hewanListState.collectAsState()
    val filteredList by hewanViewModel.filteredHewanList.collectAsState()
    val searchQuery by hewanViewModel.searchQuery.collectAsState()
    val selectedFilter by hewanViewModel.selectedStatusFilter.collectAsState()

    val username = remember { authViewModel.getUsername() }

    // Memuat data katalog saat layar pertama kali dibuka
    LaunchedEffect(Unit) {
        hewanViewModel.loadAllHewan()
    }

    // Jika token JWT tidak valid/expired (401), otomatis keluarkan ke Login
    LaunchedEffect(hewanListState) {
        if (hewanListState is Resource.Error && (hewanListState as Resource.Error).code == 401) {
            authViewModel.logout()
            onLogout()
        }
    }

    // Kerangka halaman utama berisi TopAppBar (refresh & logout) dan tombol FAB tambah ternak
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Katalog TernakKU", fontWeight = FontWeight.Bold)
                        Text(
                            text = "Peternak: $username",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { hewanViewModel.loadAllHewan() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang")
                    }
                    IconButton(
                        onClick = {
                            authViewModel.logout()
                            onLogout()
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Keluar")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToCreate) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Ternak")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            // Kolom Pencarian (Fitur Search pada CRUDS)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { hewanViewModel.updateSearchQuery(it) },
                placeholder = { Text("Cari nama atau jenis hewan...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { hewanViewModel.updateSearchQuery("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Hapus Pencarian")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Filter Chip Status
            Spacer(modifier = Modifier.height(8.dp))

            // Filter Chip Status
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf("semua", "tersedia", "terjual").forEach { status ->
                    FilterChip(
                        selected = selectedFilter == status,
                        onClick = { hewanViewModel.updateStatusFilter(status) },
                        label = {
                            Text(status.replaceFirstChar { it.uppercase() })
                        }
                    )
                }
            }

            // Menampilkan indikator loading, pesan error, status kosong, atau daftar kartu hewan sesuai state API
            Spacer(modifier = Modifier.height(8.dp))

            when (val state = hewanListState) {
                is Resource.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is Resource.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = state.message,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(onClick = { hewanViewModel.loadAllHewan() }) {
                                Text("Coba Lagi")
                            }
                        }
                    }
                }
                else -> {
                    if (filteredList.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "Belum ada data ternak yang sesuai",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 84.dp)
                        ) {
                            items(filteredList, key = { it.id }) { hewan ->
                                HewanCard(
                                    hewan = hewan,
                                    onClick = { onNavigateToDetail(hewan.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Komponen kartu reusable untuk menampilkan ringkasan informasi tiap hewan ternak dan badge statusnya
@Composable
fun HewanCard(
    hewan: HewanDto,
    onClick: () -> Unit
) {
    val isTersedia = hewan.status.equals("tersedia", ignoreCase = true)
    val badgeColor = if (isTersedia) Color(0xFF2E7D32) else Color(0xFFC62828)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Jenis: ${hewan.jenis}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = formatRupiah(hewan.harga),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Surface(
                color = badgeColor.copy(alpha = 0.14f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = hewan.status.uppercase(),
                    color = badgeColor,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}