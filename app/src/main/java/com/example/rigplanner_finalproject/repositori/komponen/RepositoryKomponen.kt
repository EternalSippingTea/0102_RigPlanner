package com.example.rigplanner_finalproject.repositori.komponen

import com.example.rigplanner_finalproject.apiservice.ServiceApiRigPlanner
import com.example.rigplanner_finalproject.modeldata.DataKomponen
import com.example.rigplanner_finalproject.modeldata.KomponenRequest
import com.example.rigplanner_finalproject.modeldata.ResponseData

interface RepositoryKomponen {
    suspend fun getKomponen(q: String?, category: String?, type: String?, sort: String?, page: Int): ResponseData<List<DataKomponen>>
    suspend fun getSatuKomponen(id: Int): DataKomponen
    suspend fun tambahKomponen(request: KomponenRequest)
    suspend fun editKomponen(id: Int, request: KomponenRequest)
    suspend fun hapusKomponen(id: Int)
}

class JaringanRepositoryKomponen(
    private val serviceApi: ServiceApiRigPlanner
) : RepositoryKomponen {

    override suspend fun getKomponen(q: String?, category: String?, type: String?, sort: String?, page: Int) =
        serviceApi.getKomponen(q, category, type, sort, page)

    override suspend fun getSatuKomponen(id: Int) = serviceApi.getSatuKomponen(id).data

    override suspend fun tambahKomponen(request: KomponenRequest) {
        serviceApi.tambahKomponen(request)
    }

    override suspend fun editKomponen(id: Int, request: KomponenRequest) {
        serviceApi.editKomponen(id, request)
    }

    override suspend fun hapusKomponen(id: Int) {
        serviceApi.hapusKomponen(id)
    }
}
