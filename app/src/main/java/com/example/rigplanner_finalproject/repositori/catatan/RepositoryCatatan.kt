package com.example.rigplanner_finalproject.repositori.catatan

import com.example.rigplanner_finalproject.apiservice.ServiceApiRigPlanner
import com.example.rigplanner_finalproject.modeldata.CatatanRequest
import com.example.rigplanner_finalproject.modeldata.DataCatatan

interface RepositoryCatatan {
    suspend fun getCatatan(q: String?, status: String?, priority: String?, buildId: Int?): List<DataCatatan>
    suspend fun getSatuCatatan(id: Int): DataCatatan
    suspend fun tambahCatatan(request: CatatanRequest)
    suspend fun editCatatan(id: Int, request: CatatanRequest)
    suspend fun hapusCatatan(id: Int)
}

class JaringanRepositoryCatatan(
    private val serviceApi: ServiceApiRigPlanner
) : RepositoryCatatan {

    override suspend fun getCatatan(q: String?, status: String?, priority: String?, buildId: Int?) =
        serviceApi.getCatatan(q, status, priority, buildId).data

    override suspend fun getSatuCatatan(id: Int) = serviceApi.getSatuCatatan(id).data

    override suspend fun tambahCatatan(request: CatatanRequest) {
        serviceApi.tambahCatatan(request)
    }

    override suspend fun editCatatan(id: Int, request: CatatanRequest) {
        serviceApi.editCatatan(id, request)
    }

    override suspend fun hapusCatatan(id: Int) {
        serviceApi.hapusCatatan(id)
    }
}
