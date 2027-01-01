package com.example.rigplanner_finalproject.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.rigplanner_finalproject.repositori.AplikasiRigPlanner
import com.example.rigplanner_finalproject.viewmodel.auth.LoginViewModel
import com.example.rigplanner_finalproject.viewmodel.auth.RegisterViewModel
import com.example.rigplanner_finalproject.viewmodel.auth.SessionViewModel
import com.example.rigplanner_finalproject.viewmodel.beranda.BerandaViewModel
import com.example.rigplanner_finalproject.viewmodel.catatan.DaftarCatatanViewModel
import com.example.rigplanner_finalproject.viewmodel.catatan.DetailCatatanViewModel
import com.example.rigplanner_finalproject.viewmodel.catatan.FormCatatanViewModel
import com.example.rigplanner_finalproject.viewmodel.file.BacaFileViewModel
import com.example.rigplanner_finalproject.viewmodel.file.FileTersimpanViewModel
import com.example.rigplanner_finalproject.viewmodel.komponen.DetailKomponenViewModel
import com.example.rigplanner_finalproject.viewmodel.komponen.FormKomponenViewModel
import com.example.rigplanner_finalproject.viewmodel.komponen.KatalogViewModel
import com.example.rigplanner_finalproject.viewmodel.konfigurasi.DaftarKonfigurasiViewModel
import com.example.rigplanner_finalproject.viewmodel.konfigurasi.DetailKonfigurasiViewModel
import com.example.rigplanner_finalproject.viewmodel.konfigurasi.FormKonfigurasiViewModel
import com.example.rigplanner_finalproject.viewmodel.konfigurasi.PilihKomponenViewModel
import com.example.rigplanner_finalproject.viewmodel.profil.ProfilViewModel
import com.example.rigplanner_finalproject.viewmodel.wishlist.DaftarWishlistViewModel
import com.example.rigplanner_finalproject.viewmodel.wishlist.DetailWishlistViewModel
import com.example.rigplanner_finalproject.viewmodel.wishlist.FormWishlistViewModel

fun CreationExtras.aplikasiRigPlanner(): AplikasiRigPlanner =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiRigPlanner)

object PenyediaViewModel {
    val Factory = viewModelFactory {
        // ===== Auth & umum =====
        initializer { SessionViewModel(aplikasiRigPlanner().container.repositoryAuth) }
        initializer { LoginViewModel(aplikasiRigPlanner().container.repositoryAuth) }
        initializer { RegisterViewModel(aplikasiRigPlanner().container.repositoryAuth) }
        initializer { ProfilViewModel(aplikasiRigPlanner().container.repositoryAuth) }
        initializer {
            val c = aplikasiRigPlanner().container
            BerandaViewModel(c.repositoryAuth, c.repositoryKonfigurasi, c.repositoryWishlist, c.repositoryCatatan)
        }

        // ===== Komponen =====
        initializer { KatalogViewModel(aplikasiRigPlanner().container.repositoryKomponen) }
        initializer { DetailKomponenViewModel(createSavedStateHandle(), aplikasiRigPlanner().container.repositoryKomponen) }
        initializer { FormKomponenViewModel(createSavedStateHandle(), aplikasiRigPlanner().container.repositoryKomponen) }

        // ===== Konfigurasi =====
        initializer { DaftarKonfigurasiViewModel(aplikasiRigPlanner().container.repositoryKonfigurasi) }
        initializer {
            val c = aplikasiRigPlanner().container
            DetailKonfigurasiViewModel(createSavedStateHandle(), c.repositoryKonfigurasi, c.repositoryFile)
        }
        initializer { FormKonfigurasiViewModel(createSavedStateHandle(), aplikasiRigPlanner().container.repositoryKonfigurasi) }
        initializer { PilihKomponenViewModel(createSavedStateHandle(), aplikasiRigPlanner().container.repositoryKonfigurasi) }

        // ===== Wishlist =====
        initializer {
            val c = aplikasiRigPlanner().container
            DaftarWishlistViewModel(c.repositoryWishlist, c.repositoryFile)
        }
        initializer { DetailWishlistViewModel(createSavedStateHandle(), aplikasiRigPlanner().container.repositoryWishlist) }
        initializer {
            val c = aplikasiRigPlanner().container
            FormWishlistViewModel(createSavedStateHandle(), c.repositoryWishlist, c.repositoryKomponen)
        }

        // ===== Catatan =====
        initializer {
            val c = aplikasiRigPlanner().container
            DaftarCatatanViewModel(createSavedStateHandle(), c.repositoryCatatan, c.repositoryKonfigurasi)
        }
        initializer { DetailCatatanViewModel(createSavedStateHandle(), aplikasiRigPlanner().container.repositoryCatatan) }
        initializer {
            val c = aplikasiRigPlanner().container
            FormCatatanViewModel(createSavedStateHandle(), c.repositoryCatatan, c.repositoryKonfigurasi)
        }

        // ===== File =====
        initializer { FileTersimpanViewModel(aplikasiRigPlanner().container.repositoryFile) }
        initializer { BacaFileViewModel(createSavedStateHandle(), aplikasiRigPlanner().container.repositoryFile) }
    }
}
