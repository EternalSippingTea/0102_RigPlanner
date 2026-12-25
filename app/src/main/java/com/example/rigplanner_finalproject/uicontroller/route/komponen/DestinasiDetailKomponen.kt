package com.example.rigplanner_finalproject.uicontroller.route.komponen

import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.uicontroller.route.DestinasiNavigasi

object DestinasiDetailKomponen : DestinasiNavigasi {
    override val route = "detail_komponen"
    override val titleRes = R.string.detail_komponen
    const val idArg = "idKomponen"
    val routeWithArgs = "$route/{$idArg}"
}
