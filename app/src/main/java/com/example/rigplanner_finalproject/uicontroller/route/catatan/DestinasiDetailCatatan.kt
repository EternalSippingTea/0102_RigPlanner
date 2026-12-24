package com.example.rigplanner_finalproject.uicontroller.route.catatan

import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.uicontroller.route.DestinasiNavigasi

object DestinasiDetailCatatan : DestinasiNavigasi {
    override val route = "detail_catatan"
    override val titleRes = R.string.detail_catatan
    const val idArg = "idCatatan"
    val routeWithArgs = "$route/{$idArg}"
}
