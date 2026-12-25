package com.example.rigplanner_finalproject.uicontroller.route.konfigurasi

import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.uicontroller.route.DestinasiNavigasi

object DestinasiDetailKonfigurasi : DestinasiNavigasi {
    override val route = "detail_konfigurasi"
    override val titleRes = R.string.detail_konfigurasi
    const val idArg = "idKonfigurasi"
    val routeWithArgs = "$route/{$idArg}"
}
