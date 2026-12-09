package com.example.ternakku.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.ui.screen.DetailHewanScreen
import com.example.ternakku.ui.screen.FormHewanScreen
import com.example.ternakku.ui.screen.KatalogScreen
import com.example.ternakku.ui.screen.LoginScreen
import com.example.ternakku.ui.screen.RegisterScreen
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel
) {
    // Membuat controller untuk mengatur perpindahan dan tumpukan layar (back stack)
    val navController = rememberNavController()

    // Menentukan layar awal: jika sudah punya token JWT langsung ke Katalog, jika belum ke Login
    val startDestination = if (authViewModel.isLoggedIn()) "katalog" else "login"

    // Wadah utama untuk mendaftarkan seluruh rute navigasi aplikasi
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Rute halaman Login
        composable("login") {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    // Pindah ke Katalog dan hapus Login dari riwayat agar tombol Back tidak kembali ke Login
                    navController.navigate("katalog") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate("register")
                }
            )
        }

        // Rute halaman Registrasi akun baru
        composable("register") {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterSuccess = {
                    // Kembali ke halaman Login setelah daftar berhasil
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // Rute halaman utama Katalog Ternak
        composable("katalog") {
            KatalogScreen(
                authViewModel = authViewModel,
                hewanViewModel = hewanViewModel,
                onNavigateToDetail = { hewanId ->
                    // Kirim ID hewan menuju halaman detail
                    navController.navigate("detail/$hewanId")
                },
                onNavigateToCreate = {
                    navController.navigate("create")
                },
                onLogout = {
                    // Kembali ke Login dan bersihkan seluruh riwayat layar (popUpTo 0)
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // Rute halaman Detail Hewan dengan menerima parameter ID bertipe Int
        composable(
            route = "detail/{hewanId}",
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            // Mengambil nilai hewanId dari argumen rute navigasi
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            DetailHewanScreen(
                hewanId = hewanId,
                hewanViewModel = hewanViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToEdit = { id ->
                    navController.navigate("edit/$id")
                }
            )
        }

        // Rute halaman Form Tambah Data Ternak (hewanId = null menandakan mode Tambah)
        composable("create") {
            FormHewanScreen(
                hewanId = null,
                hewanViewModel = hewanViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // Rute halaman Form Edit Data Ternak berdasarkan ID hewan yang dipilih
        composable(
            route = "edit/{hewanId}",
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            // Mengambil nilai hewanId untuk memuat data lama ke dalam form
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            FormHewanScreen(
                hewanId = hewanId,
                hewanViewModel = hewanViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}