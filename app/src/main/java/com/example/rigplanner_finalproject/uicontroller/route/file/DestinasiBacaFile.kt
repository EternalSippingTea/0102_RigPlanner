package com.example.rigplanner_finalproject.uicontroller.route.file

import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.uicontroller.route.DestinasiNavigasi

object DestinasiBacaFile : DestinasiNavigasi {
    override val route = "baca_file"
    override val titleRes = R.string.baca_file
    const val namaArg = "namaBerkas"
    val routeWithArgs = "$route/{$namaArg}"
}
