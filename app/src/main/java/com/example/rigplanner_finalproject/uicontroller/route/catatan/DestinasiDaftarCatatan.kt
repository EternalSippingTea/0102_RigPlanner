package com.example.rigplanner_finalproject.uicontroller.route.catatan

import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.uicontroller.route.DestinasiNavigasi

object DestinasiDaftarCatatan : DestinasiNavigasi {
    override val route = "catatan"
    override val titleRes = R.string.catatan
    // idKonfigurasi = -1 berarti tampilkan semua catatan
    const val idKonfigurasiArg = "idKonfigurasi"
    val routeWithArgs = "$route?$idKonfigurasiArg={$idKonfigurasiArg}"
}
