package com.example.rigplanner_finalproject.uicontroller

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.rigplanner_finalproject.uicontroller.route.DestinasiNavigasi
import com.example.rigplanner_finalproject.uicontroller.route.auth.DestinasiLogin
import com.example.rigplanner_finalproject.uicontroller.route.auth.DestinasiRegister
import com.example.rigplanner_finalproject.uicontroller.route.beranda.DestinasiBeranda
import com.example.rigplanner_finalproject.uicontroller.route.catatan.DestinasiDaftarCatatan
import com.example.rigplanner_finalproject.uicontroller.route.catatan.DestinasiDetailCatatan
import com.example.rigplanner_finalproject.uicontroller.route.catatan.DestinasiFormCatatan
import com.example.rigplanner_finalproject.uicontroller.route.file.DestinasiBacaFile
import com.example.rigplanner_finalproject.uicontroller.route.file.DestinasiFileTersimpan
import com.example.rigplanner_finalproject.uicontroller.route.komponen.DestinasiDetailKomponen
import com.example.rigplanner_finalproject.uicontroller.route.komponen.DestinasiFormKomponen
import com.example.rigplanner_finalproject.uicontroller.route.komponen.DestinasiKatalog
import com.example.rigplanner_finalproject.uicontroller.route.konfigurasi.DestinasiDaftarKonfigurasi
import com.example.rigplanner_finalproject.uicontroller.route.konfigurasi.DestinasiDetailKonfigurasi
import com.example.rigplanner_finalproject.uicontroller.route.konfigurasi.DestinasiFormKonfigurasi
import com.example.rigplanner_finalproject.uicontroller.route.konfigurasi.DestinasiPilihKomponen
import com.example.rigplanner_finalproject.uicontroller.route.profil.DestinasiProfil
import com.example.rigplanner_finalproject.uicontroller.route.wishlist.DestinasiDaftarWishlist
import com.example.rigplanner_finalproject.uicontroller.route.wishlist.DestinasiDetailWishlist
import com.example.rigplanner_finalproject.uicontroller.route.wishlist.DestinasiFormWishlist
import com.example.rigplanner_finalproject.uicontroller.route.wishlist.DestinasiPilihKomponenWishlist
import com.example.rigplanner_finalproject.view.LoadingScreen
import com.example.rigplanner_finalproject.view.auth.HalamanLogin
import com.example.rigplanner_finalproject.view.auth.HalamanRegister
import com.example.rigplanner_finalproject.view.beranda.HalamanBeranda
import com.example.rigplanner_finalproject.view.catatan.HalamanDaftarCatatan
import com.example.rigplanner_finalproject.view.catatan.HalamanDetailCatatan
import com.example.rigplanner_finalproject.view.catatan.HalamanFormCatatan
import com.example.rigplanner_finalproject.view.file.HalamanBacaFile
import com.example.rigplanner_finalproject.view.file.HalamanFileTersimpan
import com.example.rigplanner_finalproject.view.komponen.HalamanDetailKomponen
import com.example.rigplanner_finalproject.view.komponen.HalamanFormKomponen
import com.example.rigplanner_finalproject.view.komponen.HalamanKatalog
import com.example.rigplanner_finalproject.view.konfigurasi.HalamanDaftarKonfigurasi
import com.example.rigplanner_finalproject.view.konfigurasi.HalamanDetailKonfigurasi
import com.example.rigplanner_finalproject.view.konfigurasi.HalamanFormKonfigurasi
import com.example.rigplanner_finalproject.view.konfigurasi.HalamanPilihKomponen
import com.example.rigplanner_finalproject.view.profil.HalamanProfil
import com.example.rigplanner_finalproject.view.wishlist.HalamanDaftarWishlist
import com.example.rigplanner_finalproject.view.wishlist.HalamanDetailWishlist
import com.example.rigplanner_finalproject.view.wishlist.HalamanFormWishlist
import com.example.rigplanner_finalproject.viewmodel.PenyediaViewModel
import com.example.rigplanner_finalproject.viewmodel.auth.SessionViewModel

@Composable
fun RigPlannerApp(
    modifier: Modifier = Modifier,
    viewModel: SessionViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val sudahLogin by viewModel.sudahLogin.collectAsState()

    // Halaman awal ditentukan dari sesi di DataStore (REQ-11).
    // Saat logout / sesi berakhir, nilainya berubah dan navigasi dibuat ulang dari Login.
    when (sudahLogin) {
        null -> LoadingScreen(modifier)
        true -> HostNavigasi(startDestination = DestinasiBeranda.route, modifier = modifier)
        false -> HostNavigasi(startDestination = DestinasiLogin.route, modifier = modifier)
    }
}

// Menu bilah navigasi bawah: Beranda, Katalog, Konfigurasi, Wishlist, Profil (Bab 4)
private data class MenuBawah(val destinasi: DestinasiNavigasi, val ikon: ImageVector)

private val daftarMenuBawah = listOf(
    MenuBawah(DestinasiBeranda, Icons.Default.Home),
    MenuBawah(DestinasiKatalog, Icons.Default.Memory),
    MenuBawah(DestinasiDaftarKonfigurasi, Icons.Default.Build),
    MenuBawah(DestinasiDaftarWishlist, Icons.Default.Favorite),
    MenuBawah(DestinasiProfil, Icons.Default.Person)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BilahNavigasiBawah(navController: NavHostController) {
    // Disembunyikan saat mengetik agar tidak ikut naik di atas keyboard
    if (WindowInsets.isImeVisible) return

    val ruteAktif = navController.currentBackStackEntryAsState().value?.destination?.route
    NavigationBar {
        daftarMenuBawah.forEach { menu ->
            NavigationBarItem(
                selected = ruteAktif == menu.destinasi.route,
                onClick = {
                    navController.navigate(menu.destinasi.route) {
                        // Kembali ke Beranda saat tombol back, tanpa menumpuk tab yang sama
                        popUpTo(DestinasiBeranda.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(menu.ikon, contentDescription = null) },
                label = { Text(stringResource(menu.destinasi.titleRes).substringBefore(" ")) }
            )
        }
    }
}

@Composable
fun HostNavigasi(
    startDestination: String,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val bottomBar: @Composable () -> Unit = { BilahNavigasiBawah(navController) }
    val kembali: () -> Unit = { navController.navigateUp() }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        // imePadding: semua halaman menyusut saat keyboard muncul, sehingga kolom yang diisi tidak tertutup
        modifier = modifier
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {

        // ===== Autentikasi =====
        composable(DestinasiLogin.route) {
            HalamanLogin(navigateToRegister = { navController.navigate(DestinasiRegister.route) })
        }
        composable(DestinasiRegister.route) {
            HalamanRegister(navigateBack = kembali)
        }

        // ===== Tab bawah =====
        composable(DestinasiBeranda.route) {
            HalamanBeranda(
                bottomBar = bottomBar,
                navigateToBuatKonfigurasi = { navController.navigate(DestinasiFormKonfigurasi.route) },
                navigateToCatatan = { navController.navigate(DestinasiDaftarCatatan.route) },
                navigateToFileTersimpan = { navController.navigate(DestinasiFileTersimpan.route) }
            )
        }
        composable(DestinasiKatalog.route) {
            HalamanKatalog(
                bottomBar = bottomBar,
                navigateToDetail = { navController.navigate("${DestinasiDetailKomponen.route}/$it") },
                navigateToTambah = { navController.navigate(DestinasiFormKomponen.route) }
            )
        }
        composable(DestinasiDaftarKonfigurasi.route) {
            HalamanDaftarKonfigurasi(
                bottomBar = bottomBar,
                navigateToDetail = { navController.navigate("${DestinasiDetailKonfigurasi.route}/$it") },
                navigateToTambah = { navController.navigate(DestinasiFormKonfigurasi.route) }
            )
        }
        composable(DestinasiDaftarWishlist.route) {
            HalamanDaftarWishlist(
                bottomBar = bottomBar,
                navigateToDetail = { navController.navigate("${DestinasiDetailWishlist.route}/$it") },
                navigateToTambah = { navController.navigate(DestinasiPilihKomponenWishlist.route) }
            )
        }
        composable(DestinasiProfil.route) {
            HalamanProfil(bottomBar = bottomBar)
        }

        // ===== Komponen =====
        composable(
            route = DestinasiDetailKomponen.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailKomponen.idArg) { type = NavType.IntType })
        ) {
            HalamanDetailKomponen(
                navigateBack = kembali,
                navigateToEdit = { navController.navigate("${DestinasiFormKomponen.route}?${DestinasiFormKomponen.idArg}=$it") },
                navigateToTambahWishlist = {
                    navController.navigate("${DestinasiFormWishlist.route}?${DestinasiFormWishlist.idKomponenArg}=$it")
                }
            )
        }
        composable(
            route = DestinasiFormKomponen.routeWithArgs,
            arguments = listOf(navArgument(DestinasiFormKomponen.idArg) { type = NavType.IntType; defaultValue = -1 })
        ) {
            HalamanFormKomponen(navigateBack = kembali)
        }

        // ===== Konfigurasi =====
        composable(
            route = DestinasiDetailKonfigurasi.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailKonfigurasi.idArg) { type = NavType.IntType })
        ) {
            HalamanDetailKonfigurasi(
                navigateBack = kembali,
                navigateToEdit = { navController.navigate("${DestinasiFormKonfigurasi.route}?${DestinasiFormKonfigurasi.idArg}=$it") },
                navigateToPilihKomponen = { idKonfigurasi, kategori, idItem ->
                    // Uri.encode karena kategori "CPU Cooler" mengandung spasi
                    navController.navigate(
                        "${DestinasiPilihKomponen.route}/$idKonfigurasi/${Uri.encode(kategori)}?${DestinasiPilihKomponen.idItemArg}=$idItem"
                    )
                },
                navigateToCatatan = {
                    navController.navigate("${DestinasiDaftarCatatan.route}?${DestinasiDaftarCatatan.idKonfigurasiArg}=$it")
                },
                navigateToTambahCatatan = {
                    navController.navigate("${DestinasiFormCatatan.route}?${DestinasiFormCatatan.idKonfigurasiArg}=$it")
                },
                navigateToDetailCatatan = { navController.navigate("${DestinasiDetailCatatan.route}/$it") }
            )
        }
        composable(
            route = DestinasiFormKonfigurasi.routeWithArgs,
            arguments = listOf(navArgument(DestinasiFormKonfigurasi.idArg) { type = NavType.IntType; defaultValue = -1 })
        ) {
            HalamanFormKonfigurasi(
                navigateBack = kembali,
                navigateToDetail = {
                    // Formulir dilepas, supaya tombol kembali dari detail tidak membuka formulir lagi
                    navController.navigate("${DestinasiDetailKonfigurasi.route}/$it") {
                        popUpTo(DestinasiFormKonfigurasi.routeWithArgs) { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = DestinasiPilihKomponen.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiPilihKomponen.idKonfigurasiArg) { type = NavType.IntType },
                navArgument(DestinasiPilihKomponen.kategoriArg) { type = NavType.StringType },
                navArgument(DestinasiPilihKomponen.idItemArg) { type = NavType.IntType; defaultValue = -1 }
            )
        ) {
            HalamanPilihKomponen(navigateBack = kembali)
        }

        // ===== Wishlist =====
        composable(DestinasiPilihKomponenWishlist.route) {
            HalamanKatalog(
                bottomBar = {},
                navigateToDetail = {
                    navController.navigate("${DestinasiFormWishlist.route}?${DestinasiFormWishlist.idKomponenArg}=$it")
                },
                navigateToTambah = { navController.navigate(DestinasiFormKomponen.route) },
                judul = stringResource(DestinasiPilihKomponenWishlist.titleRes),
                navigateBack = kembali
            )
        }
        composable(
            route = DestinasiDetailWishlist.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailWishlist.idArg) { type = NavType.IntType })
        ) {
            HalamanDetailWishlist(
                navigateBack = kembali,
                navigateToEdit = { navController.navigate("${DestinasiFormWishlist.route}?${DestinasiFormWishlist.idArg}=$it") }
            )
        }
        composable(
            route = DestinasiFormWishlist.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiFormWishlist.idArg) { type = NavType.IntType; defaultValue = -1 },
                navArgument(DestinasiFormWishlist.idKomponenArg) { type = NavType.IntType; defaultValue = -1 }
            )
        ) {
            HalamanFormWishlist(
                navigateBack = kembali,
                onTersimpan = {
                    // Dari menu Wishlist: lewati halaman pilih komponen dan kembali ke daftar
                    val dariMenuWishlist = navController.popBackStack(DestinasiPilihKomponenWishlist.route, inclusive = true)
                    if (!dariMenuWishlist) navController.navigateUp()
                }
            )
        }

        // ===== Catatan =====
        composable(
            route = DestinasiDaftarCatatan.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDaftarCatatan.idKonfigurasiArg) { type = NavType.IntType; defaultValue = -1 })
        ) {
            HalamanDaftarCatatan(
                navigateBack = kembali,
                navigateToDetail = { navController.navigate("${DestinasiDetailCatatan.route}/$it") },
                navigateToTambah = {
                    navController.navigate("${DestinasiFormCatatan.route}?${DestinasiFormCatatan.idKonfigurasiArg}=$it")
                }
            )
        }
        composable(
            route = DestinasiDetailCatatan.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailCatatan.idArg) { type = NavType.IntType })
        ) {
            HalamanDetailCatatan(
                navigateBack = kembali,
                navigateToEdit = { navController.navigate("${DestinasiFormCatatan.route}?${DestinasiFormCatatan.idArg}=$it") }
            )
        }
        composable(
            route = DestinasiFormCatatan.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiFormCatatan.idArg) { type = NavType.IntType; defaultValue = -1 },
                navArgument(DestinasiFormCatatan.idKonfigurasiArg) { type = NavType.IntType; defaultValue = -1 }
            )
        ) {
            HalamanFormCatatan(navigateBack = kembali)
        }

        // ===== File =====
        composable(DestinasiFileTersimpan.route) {
            HalamanFileTersimpan(
                navigateBack = kembali,
                navigateToBaca = { navController.navigate("${DestinasiBacaFile.route}/${Uri.encode(it)}") }
            )
        }
        composable(
            route = DestinasiBacaFile.routeWithArgs,
            arguments = listOf(navArgument(DestinasiBacaFile.namaArg) { type = NavType.StringType })
        ) {
            HalamanBacaFile(navigateBack = kembali)
        }
    }
}
