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

class HewanViewModel(private val hewanRepository: HewanRepository) : ViewModel() {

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

    private val _detailState = MutableStateFlow<Resource<HewanDto>>(Resource.Idle)
    val detailState: StateFlow<Resource<HewanDto>> = _detailState.asStateFlow()

    private val _mutationState = MutableStateFlow<Resource<String>>(Resource.Idle)
    val mutationState: StateFlow<Resource<String>> = _mutationState.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateStatusFilter(status: String) {
        _selectedStatusFilter.value = status
    }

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

    fun loadHewanDetail(id: Int) {
        viewModelScope.launch {
            _detailState.value = Resource.Loading
            _detailState.value = hewanRepository.getHewanById(id)
        }
    }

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

    fun resetMutationState() {
        _mutationState.value = Resource.Idle
    }

    class Factory(private val hewanRepository: HewanRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HewanViewModel(hewanRepository) as T
        }
    }
}