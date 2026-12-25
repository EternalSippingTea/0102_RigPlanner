package com.example.rigplanner_finalproject.uicontroller.route.wishlist

import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.uicontroller.route.DestinasiNavigasi

object DestinasiDetailWishlist : DestinasiNavigasi {
    override val route = "detail_wishlist"
    override val titleRes = R.string.detail_wishlist
    const val idArg = "idWishlist"
    val routeWithArgs = "$route/{$idArg}"
}
