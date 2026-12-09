package com.example.ternakku.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ternakku.repository.Resource
import com.example.ternakku.viewmodel.HewanViewModel

// Layar untuk menampilkan rincian lengkap satu data hewan ternak beserta aksi Edit dan Hapus
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailHewanScreen(
    hewanId: Int,
    hewanViewModel: HewanViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Int) -> Unit
) {
    val detailState by hewanViewModel.detailState.collectAsState()
    val mutationState by hewanViewModel.mutationState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    // Memuat detail hewan saat layar dibuka dan otomatis kembali jika proses hapus berhasil
    LaunchedEffect(hewanId) {
        hewanViewModel.loadHewanDetail(hewanId)
    }

    LaunchedEffect(mutationState) {
        if (mutationState is Resource.Success) {
            hewanViewModel.resetMutationState()
            onNavigateBack()
        }
    }

    // Dialog konfirmasi sebelum menghapus data hewan secara permanen
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Data Ternak") },
            text = { Text("Apakah Anda yakin ingin menghapus data hewan ini secara permanen?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        hewanViewModel.deleteHewan(hewanId)
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    // Struktur utama halaman dengan TopAppBar (tombol kembali, edit, dan hapus)
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Ternak") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    if (detailState is Resource.Success) {
                        IconButton(onClick = { onNavigateToEdit(hewanId) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Ternak")
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Hapus Ternak",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp)
        ) {
            // Menampilkan loading, pesan error, atau kartu informasi detail hewan sesuai state API
            when (val state = detailState) {
                is Resource.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is Resource.Error -> {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                is Resource.Success -> {
                    val hewan = state.data
                    val isTersedia = hewan.status.equals("tersedia", ignoreCase = true)
                    val statusColor = if (isTersedia) Color(0xFF2E7D32) else Color(0xFFC62828)

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = hewan.nama,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    color = statusColor.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = hewan.status.uppercase(),
                                        color = statusColor,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            HorizontalDivider()

                            DetailInfoRow(label = "ID Katalog", value = "#${hewan.id}")
                            DetailInfoRow(label = "Jenis Hewan", value = hewan.jenis)
                            DetailInfoRow(
                                label = "Tanggal Lahir",
                                value = hewan.tanggalLahir ?: "Tidak dicantumkan"
                            )
                            DetailInfoRow(label = "Harga Jual", value = formatRupiah(hewan.harga))
                        }
                    }
                }
                else -> Unit
            }
        }
    }
}

// Komponen baris reusable untuk menampilkan pasangan label dan nilai informasi ternak
@Composable
private fun DetailInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}