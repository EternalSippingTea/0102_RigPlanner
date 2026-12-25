package com.example.rigplanner_finalproject.uicontroller.route.komponen

import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.uicontroller.route.DestinasiNavigasi

object DestinasiFormKomponen : DestinasiNavigasi {
    override val route = "form_komponen"
    override val titleRes = R.string.form_komponen
    // idKomponen = -1 berarti tambah baru, selain itu ubah
    const val idArg = "idKomponen"
    val routeWithArgs = "$route?$idArg={$idArg}"
}
