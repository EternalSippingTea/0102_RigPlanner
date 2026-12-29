package com.example.rigplanner_finalproject.repositori.wishlist

import com.example.rigplanner_finalproject.apiservice.ServiceApiRigPlanner
import com.example.rigplanner_finalproject.modeldata.DataWishlist
import com.example.rigplanner_finalproject.modeldata.WishlistRequest

interface RepositoryWishlist {
    suspend fun getWishlist(q: String?, category: String?, priority: String?): List<DataWishlist>
    suspend fun getSatuWishlist(id: Int): DataWishlist
    suspend fun tambahWishlist(request: WishlistRequest)
    suspend fun editWishlist(id: Int, request: WishlistRequest)
    suspend fun hapusWishlist(id: Int)
}

class JaringanRepositoryWishlist(
    private val serviceApi: ServiceApiRigPlanner
) : RepositoryWishlist {

    override suspend fun getWishlist(q: String?, category: String?, priority: String?) =
        serviceApi.getWishlist(q, category, priority).data

    override suspend fun getSatuWishlist(id: Int) = serviceApi.getSatuWishlist(id).data

    override suspend fun tambahWishlist(request: WishlistRequest) {
        serviceApi.tambahWishlist(request)
    }

    override suspend fun editWishlist(id: Int, request: WishlistRequest) {
        serviceApi.editWishlist(id, request)
    }

    override suspend fun hapusWishlist(id: Int) {
        serviceApi.hapusWishlist(id)
    }
}
