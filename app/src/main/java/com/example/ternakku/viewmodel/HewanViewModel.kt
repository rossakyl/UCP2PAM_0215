package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ternakku.model.HewanDto
import com.example.ternakku.model.HewanRequest
import com.example.ternakku.repository.HewanRepository
import com.example.ternakku.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ViewModel untuk mengelola state katalog ternak, pencarian/filter real-time, serta operasi CRUD
class HewanViewModel(private val hewanRepository: HewanRepository) : ViewModel() {

    // StateFlow untuk menyimpan status pemuatan daftar katalog, data mentah, kata kunci pencarian, dan filter status
    private val _hewanListState = MutableStateFlow<Resource<List<HewanDto>>>(Resource.Idle)
    val hewanListState: StateFlow<Resource<List<HewanDto>>> = _hewanListState.asStateFlow()

    private val _allHewan = MutableStateFlow<List<HewanDto>>(emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedStatusFilter = MutableStateFlow("semua")
    val selectedStatusFilter: StateFlow<String> = _selectedStatusFilter.asStateFlow()

    // Daftar ternak terfilter otomatis (Fitur Search & Filter pada CRUDS)
    val filteredHewanList: StateFlow<List<HewanDto>> = combine(
        _allHewan,
        _searchQuery,
        _selectedStatusFilter
    ) { list, query, statusFilter ->
        list.filter { hewan ->
            val matchesQuery = query.isBlank() ||
                    hewan.nama.contains(query, ignoreCase = true) ||
                    hewan.jenis.contains(query, ignoreCase = true)
            val matchesStatus = statusFilter == "semua" ||
                    hewan.status.equals(statusFilter, ignoreCase = true)
            matchesQuery && matchesStatus
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // StateFlow untuk memantau status pengambilan detail hewan dan hasil operasi tambah/edit/hapus (mutasi)
    private val _detailState = MutableStateFlow<Resource<HewanDto>>(Resource.Idle)
    val detailState: StateFlow<Resource<HewanDto>> = _detailState.asStateFlow()

    private val _mutationState = MutableStateFlow<Resource<String>>(Resource.Idle)
    val mutationState: StateFlow<Resource<String>> = _mutationState.asStateFlow()

    // Memperbarui teks pencarian saat pengguna mengetik di kolom Search
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // Memperbarui kategori filter status ketersediaan ("semua", "tersedia", atau "terjual")
    fun updateStatusFilter(status: String) {
        _selectedStatusFilter.value = status
    }

    // Mengambil seluruh data katalog hewan dari repository dan menyimpannya ke state
    fun loadAllHewan() {
        viewModelScope.launch {
            _hewanListState.value = Resource.Loading
            val result = hewanRepository.getAllHewan()
            _hewanListState.value = result
            if (result is Resource.Success) {
                _allHewan.value = result.data
            }
        }
    }

    // Mengambil rincian satu data hewan berdasarkan ID untuk ditampilkan di halaman detail atau form edit
    fun loadHewanDetail(id: Int) {
        viewModelScope.launch {
            _detailState.value = Resource.Loading
            _detailState.value = hewanRepository.getHewanById(id)
        }
    }

    // Memvalidasi input form lalu mengirim data hewan baru ke repository dan memuat ulang daftar katalog
    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String?,
        hargaText: String,
        status: String
    ) {
        val harga = hargaText.toIntOrNull()
        if (nama.isBlank() || jenis.isBlank() || harga == null || harga <= 0) {
            _mutationState.value = Resource.Error("Nama, jenis, dan harga (> 0) wajib diisi dengan benar")
            return
        }
        val cleanTanggal = tanggalLahir?.trim()?.takeIf { it.isNotEmpty() }

        viewModelScope.launch {
            _mutationState.value = Resource.Loading
            val request = HewanRequest(
                nama = nama.trim(),
                jenis = jenis.trim(),
                tanggalLahir = cleanTanggal,
                harga = harga,
                status = status
            )
            when (val res = hewanRepository.createHewan(request)) {
                is Resource.Success -> {
                    _mutationState.value = Resource.Success("Data ternak berhasil ditambahkan")
                    loadAllHewan()
                }
                is Resource.Error -> _mutationState.value = Resource.Error(res.message, res.code)
                else -> Unit
            }
        }
    }

    // Memvalidasi input lalu memperbarui data hewan berdasarkan ID dan menyinkronkan ulang daftar serta detailnya
    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String?,
        hargaText: String,
        status: String
    ) {
        val harga = hargaText.toIntOrNull()
        if (nama.isBlank() || jenis.isBlank() || harga == null || harga <= 0) {
            _mutationState.value = Resource.Error("Nama, jenis, dan harga (> 0) wajib diisi dengan benar")
            return
        }
        val cleanTanggal = tanggalLahir?.trim()?.takeIf { it.isNotEmpty() }

        viewModelScope.launch {
            _mutationState.value = Resource.Loading
            val request = HewanRequest(
                nama = nama.trim(),
                jenis = jenis.trim(),
                tanggalLahir = cleanTanggal,
                harga = harga,
                status = status
            )
            when (val res = hewanRepository.updateHewan(id, request)) {
                is Resource.Success -> {
                    _mutationState.value = Resource.Success("Data ternak berhasil diperbarui")
                    loadAllHewan()
                    loadHewanDetail(id)
                }
                is Resource.Error -> _mutationState.value = Resource.Error(res.message, res.code)
                else -> Unit
            }
        }
    }

    // Menghapus data hewan berdasarkan ID melalui repository dan memperbarui daftar katalog
    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _mutationState.value = Resource.Loading
            when (val res = hewanRepository.deleteHewan(id)) {
                is Resource.Success -> {
                    _mutationState.value = Resource.Success(res.data)
                    loadAllHewan()
                }
                is Resource.Error -> _mutationState.value = Resource.Error(res.message, res.code)
                else -> Unit
            }
        }
    }

    // Mengembalikan status mutasi (tambah/edit/hapus) ke Idle agar notifikasi atau navigasi tidak berjalan berulang
    fun resetMutationState() {
        _mutationState.value = Resource.Idle
    }

    // Factory untuk membuat instance HewanViewModel dengan menyuntikkan parameter HewanRepository
    class Factory(private val hewanRepository: HewanRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HewanViewModel(hewanRepository) as T
        }
    }
}