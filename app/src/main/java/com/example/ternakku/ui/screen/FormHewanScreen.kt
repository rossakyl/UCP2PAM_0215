package com.example.ternakku.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.repository.Resource
import com.example.ternakku.viewmodel.HewanViewModel

// Layar formulir serbaguna untuk menambah data ternak baru (hewanId = null) maupun mengedit data lama
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormHewanScreen(
    hewanId: Int? = null,
    hewanViewModel: HewanViewModel,
    onNavigateBack: () -> Unit
) {
    // Menentukan mode layar (Edit atau Tambah) serta menyimpan state input form dan status API
    val isEditMode = hewanId != null

    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }
    var isInitialized by remember { mutableStateOf(false) }

    val detailState by hewanViewModel.detailState.collectAsState()
    val mutationState by hewanViewModel.mutationState.collectAsState()

    // Mengambil data lama dari server jika dalam mode Edit dan mengisi otomatis ke dalam kolom form
    LaunchedEffect(hewanId) {
        if (hewanId != null) {
            hewanViewModel.loadHewanDetail(hewanId)
        }
    }

    // Isi otomatis kolom form saat mode Edit
    LaunchedEffect(detailState) {
        if (isEditMode && !isInitialized && detailState is Resource.Success) {
            val hewan = (detailState as Resource.Success).data
            nama = hewan.nama
            jenis = hewan.jenis
            tanggalLahir = hewan.tanggalLahir ?: ""
            harga = hewan.harga.toString()
            status = hewan.status
            isInitialized = true
        }
    }

    // Kembali ke halaman sebelumnya secara otomatis setelah proses simpan/update berhasil
    LaunchedEffect(mutationState) {
        if (mutationState is Resource.Success) {
            hewanViewModel.resetMutationState()
            onNavigateBack()
        }
    }

    // Kerangka utama halaman dengan TopAppBar yang judulnya menyesuaikan mode Tambah atau Edit
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (isEditMode) "Edit Data Ternak" else "Tambah Data Ternak")
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            hewanViewModel.resetMutationState()
                            onNavigateBack()
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { paddingValues ->
        // Susunan kolom input teks (nama, jenis, tanggal lahir, harga khusus angka) dan pilihan status
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text("Nama Hewan *") },
                placeholder = { Text("Contoh: Sapi Limousin A1") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = jenis,
                onValueChange = { jenis = it },
                label = { Text("Jenis Hewan *") },
                placeholder = { Text("Contoh: Sapi, Kambing, Domba") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = tanggalLahir,
                onValueChange = { tanggalLahir = it },
                label = { Text("Tanggal Lahir (Opsional)") },
                placeholder = { Text("Format: YYYY-MM-DD (misal: 2025-08-15)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = harga,
                onValueChange = { harga = it.filter { char -> char.isDigit() } },
                label = { Text("Harga (Rp) *") },
                placeholder = { Text("Contoh: 25000000") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Status Ketersediaan",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf("tersedia", "terjual").forEach { option ->
                        FilterChip(
                            selected = status.equals(option, ignoreCase = true),
                            onClick = { status = option },
                            label = { Text(option.replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
            }

            // Menampilkan pesan error validasi/server dan tombol simpan dengan indikator loading
            if (mutationState is Resource.Error) {
                Text(
                    text = (mutationState as Resource.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (isEditMode && hewanId != null) {
                        hewanViewModel.updateHewan(hewanId, nama, jenis, tanggalLahir, harga, status)
                    } else {
                        hewanViewModel.createHewan(nama, jenis, tanggalLahir, harga, status)
                    }
                },
                enabled = mutationState !is Resource.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (mutationState is Resource.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (isEditMode) "Simpan Perubahan" else "Simpan Data Ternak",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}