package com.example.rigplanner_finalproject.uicontroller.route.konfigurasi

import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.uicontroller.route.DestinasiNavigasi

object DestinasiPilihKomponen : DestinasiNavigasi {
    override val route = "pilih_komponen"
    override val titleRes = R.string.pilih_komponen
    const val idKonfigurasiArg = "idKonfigurasi"
    const val kategoriArg = "kategori"
    // idItem = -1 berarti memasang komponen baru, selain itu mengganti komponen pada item tersebut
    const val idItemArg = "idItem"
    val routeWithArgs = "$route/{$idKonfigurasiArg}/{$kategoriArg}?$idItemArg={$idItemArg}"
}
