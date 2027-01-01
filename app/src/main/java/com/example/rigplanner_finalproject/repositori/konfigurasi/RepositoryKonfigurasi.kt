package com.example.rigplanner_finalproject.repositori.konfigurasi

import com.example.rigplanner_finalproject.apiservice.ServiceApiRigPlanner
import com.example.rigplanner_finalproject.modeldata.DataKonfigurasi
import com.example.rigplanner_finalproject.modeldata.DetailKonfigurasi
import com.example.rigplanner_finalproject.modeldata.ItemKonfigurasi
import com.example.rigplanner_finalproject.modeldata.ItemRequest
import com.example.rigplanner_finalproject.modeldata.KonfigurasiRequest

// Konfigurasi (Fitur 3.3) dan komponen terpasangnya (Fitur 3.4)
interface RepositoryKonfigurasi {
    suspend fun getKonfigurasi(q: String?, purpose: String?): List<DataKonfigurasi>
    suspend fun getDetailKonfigurasi(id: Int): DetailKonfigurasi
    suspend fun tambahKonfigurasi(request: KonfigurasiRequest): DataKonfigurasi
    suspend fun editKonfigurasi(id: Int, request: KonfigurasiRequest)
    suspend fun hapusKonfigurasi(id: Int)

    suspend fun getItem(buildId: Int, q: String?, category: String?): List<ItemKonfigurasi>
    suspend fun tambahItem(buildId: Int, componentId: Int, quantity: Int)
    suspend fun editItem(buildId: Int, itemId: Int, componentId: Int?, quantity: Int?)
    suspend fun hapusItem(buildId: Int, itemId: Int)
}

class JaringanRepositoryKonfigurasi(
    private val serviceApi: ServiceApiRigPlanner
) : RepositoryKonfigurasi {

    override suspend fun getKonfigurasi(q: String?, purpose: String?) =
        serviceApi.getKonfigurasi(q, purpose).data

    override suspend fun getDetailKonfigurasi(id: Int) = serviceApi.getDetailKonfigurasi(id).data

    override suspend fun tambahKonfigurasi(request: KonfigurasiRequest) =
        serviceApi.tambahKonfigurasi(request).data

    override suspend fun editKonfigurasi(id: Int, request: KonfigurasiRequest) {
        serviceApi.editKonfigurasi(id, request)
    }

    override suspend fun hapusKonfigurasi(id: Int) {
        serviceApi.hapusKonfigurasi(id)
    }

    override suspend fun getItem(buildId: Int, q: String?, category: String?) =
        serviceApi.getItem(buildId, q, category).data

    override suspend fun tambahItem(buildId: Int, componentId: Int, quantity: Int) {
        serviceApi.tambahItem(buildId, ItemRequest(componentId, quantity))
    }

    override suspend fun editItem(buildId: Int, itemId: Int, componentId: Int?, quantity: Int?) {
        serviceApi.editItem(buildId, itemId, ItemRequest(componentId, quantity))
    }

    override suspend fun hapusItem(buildId: Int, itemId: Int) {
        serviceApi.hapusItem(buildId, itemId)
    }
}
