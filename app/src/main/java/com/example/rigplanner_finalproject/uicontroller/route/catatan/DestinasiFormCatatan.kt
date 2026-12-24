package com.example.rigplanner_finalproject.uicontroller.route.catatan

import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.uicontroller.route.DestinasiNavigasi

object DestinasiFormCatatan : DestinasiNavigasi {
    override val route = "form_catatan"
    override val titleRes = R.string.form_catatan
    // Tambah baru: idKonfigurasi boleh diisi (dari detail konfigurasi). Ubah: idCatatan diisi.
    const val idArg = "idCatatan"
    const val idKonfigurasiArg = "idKonfigurasi"
    val routeWithArgs = "$route?$idArg={$idArg}&$idKonfigurasiArg={$idKonfigurasiArg}"
}
