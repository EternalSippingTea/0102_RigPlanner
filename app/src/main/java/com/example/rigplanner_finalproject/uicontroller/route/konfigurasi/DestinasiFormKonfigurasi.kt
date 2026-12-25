package com.example.rigplanner_finalproject.uicontroller.route.konfigurasi

import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.uicontroller.route.DestinasiNavigasi

object DestinasiFormKonfigurasi : DestinasiNavigasi {
    override val route = "form_konfigurasi"
    override val titleRes = R.string.form_konfigurasi
    // idKonfigurasi = -1 berarti tambah baru, selain itu ubah
    const val idArg = "idKonfigurasi"
    val routeWithArgs = "$route?$idArg={$idArg}"
}
