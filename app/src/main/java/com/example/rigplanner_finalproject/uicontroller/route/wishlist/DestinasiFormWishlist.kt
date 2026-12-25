package com.example.rigplanner_finalproject.uicontroller.route.wishlist

import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.uicontroller.route.DestinasiNavigasi

object DestinasiFormWishlist : DestinasiNavigasi {
    override val route = "form_wishlist"
    override val titleRes = R.string.form_wishlist
    // Tambah baru: idKomponen diisi. Ubah: idWishlist diisi. Nilai -1 berarti kosong.
    const val idArg = "idWishlist"
    const val idKomponenArg = "idKomponen"
    val routeWithArgs = "$route?$idArg={$idArg}&$idKomponenArg={$idKomponenArg}"
}
