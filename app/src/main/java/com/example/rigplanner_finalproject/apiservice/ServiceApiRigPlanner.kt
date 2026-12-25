package com.example.rigplanner_finalproject.apiservice

import com.example.rigplanner_finalproject.modeldata.CatatanRequest
import com.example.rigplanner_finalproject.modeldata.DataCatatan
import com.example.rigplanner_finalproject.modeldata.DataKomponen
import com.example.rigplanner_finalproject.modeldata.DataKonfigurasi
import com.example.rigplanner_finalproject.modeldata.DataLogin
import com.example.rigplanner_finalproject.modeldata.DataUser
import com.example.rigplanner_finalproject.modeldata.DataWishlist
import com.example.rigplanner_finalproject.modeldata.DetailKonfigurasi
import com.example.rigplanner_finalproject.modeldata.ItemKonfigurasi
import com.example.rigplanner_finalproject.modeldata.ItemRequest
import com.example.rigplanner_finalproject.modeldata.KomponenRequest
import com.example.rigplanner_finalproject.modeldata.KonfigurasiRequest
import com.example.rigplanner_finalproject.modeldata.LoginRequest
import com.example.rigplanner_finalproject.modeldata.RegisterRequest
import com.example.rigplanner_finalproject.modeldata.ResponseData
import com.example.rigplanner_finalproject.modeldata.ResponsePesan
import com.example.rigplanner_finalproject.modeldata.WishlistRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Header "Authorization: Bearer <token>" ditambahkan otomatis oleh AuthInterceptor (REQ-08),
// jadi tidak perlu ditulis di setiap fungsi.
interface ServiceApiRigPlanner {

    // ===== Autentikasi (Fitur 3.1) =====
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): ResponseData<DataUser>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): ResponseData<DataLogin>

    @POST("auth/logout")
    suspend fun logout(): ResponsePesan

    @GET("auth/me")
    suspend fun getProfil(): ResponseData<DataUser>

    // ===== Komponen (Fitur 3.2) =====
    @GET("components")
    suspend fun getKomponen(
        @Query("q") q: String? = null,
        @Query("category") category: String? = null,
        @Query("type") type: String? = null,
        @Query("sort") sort: String? = null,
        @Query("page") page: Int = 1
    ): ResponseData<List<DataKomponen>>

    @GET("components/{id}")
    suspend fun getSatuKomponen(@Path("id") id: Int): ResponseData<DataKomponen>

    @POST("components")
    suspend fun tambahKomponen(@Body body: KomponenRequest): ResponseData<DataKomponen>

    @PUT("components/{id}")
    suspend fun editKomponen(@Path("id") id: Int, @Body body: KomponenRequest): ResponseData<DataKomponen>

    @DELETE("components/{id}")
    suspend fun hapusKomponen(@Path("id") id: Int): ResponsePesan

    // ===== Konfigurasi PC (Fitur 3.3) dan ringkasan (Fitur 3.5) =====
    @GET("builds")
    suspend fun getKonfigurasi(
        @Query("q") q: String? = null,
        @Query("purpose") purpose: String? = null
    ): ResponseData<List<DataKonfigurasi>>

    @GET("builds/{id}")
    suspend fun getDetailKonfigurasi(@Path("id") id: Int): ResponseData<DetailKonfigurasi>

    @POST("builds")
    suspend fun tambahKonfigurasi(@Body body: KonfigurasiRequest): ResponseData<DataKonfigurasi>

    @PUT("builds/{id}")
    suspend fun editKonfigurasi(@Path("id") id: Int, @Body body: KonfigurasiRequest): ResponseData<DataKonfigurasi>

    @DELETE("builds/{id}")
    suspend fun hapusKonfigurasi(@Path("id") id: Int): ResponsePesan

    // ===== Komponen terpasang (Fitur 3.4) =====
    @GET("builds/{id}/items")
    suspend fun getItem(
        @Path("id") buildId: Int,
        @Query("q") q: String? = null,
        @Query("category") category: String? = null
    ): ResponseData<List<ItemKonfigurasi>>

    @POST("builds/{id}/items")
    suspend fun tambahItem(@Path("id") buildId: Int, @Body body: ItemRequest): ResponseData<ItemKonfigurasi>

    @PUT("builds/{id}/items/{itemId}")
    suspend fun editItem(
        @Path("id") buildId: Int,
        @Path("itemId") itemId: Int,
        @Body body: ItemRequest
    ): ResponseData<ItemKonfigurasi>

    @DELETE("builds/{id}/items/{itemId}")
    suspend fun hapusItem(@Path("id") buildId: Int, @Path("itemId") itemId: Int): ResponsePesan

    // ===== Wishlist (Fitur 3.6) =====
    @GET("wishlist")
    suspend fun getWishlist(
        @Query("q") q: String? = null,
        @Query("category") category: String? = null,
        @Query("priority") priority: String? = null
    ): ResponseData<List<DataWishlist>>

    @GET("wishlist/{id}")
    suspend fun getSatuWishlist(@Path("id") id: Int): ResponseData<DataWishlist>

    @POST("wishlist")
    suspend fun tambahWishlist(@Body body: WishlistRequest): ResponseData<DataWishlist>

    @PUT("wishlist/{id}")
    suspend fun editWishlist(@Path("id") id: Int, @Body body: WishlistRequest): ResponseData<DataWishlist>

    @DELETE("wishlist/{id}")
    suspend fun hapusWishlist(@Path("id") id: Int): ResponsePesan

    // ===== Catatan upgrade (Fitur 3.7) =====
    @GET("notes")
    suspend fun getCatatan(
        @Query("q") q: String? = null,
        @Query("status") status: String? = null,
        @Query("priority") priority: String? = null,
        @Query("build_id") buildId: Int? = null
    ): ResponseData<List<DataCatatan>>

    @GET("notes/{id}")
    suspend fun getSatuCatatan(@Path("id") id: Int): ResponseData<DataCatatan>

    @POST("notes")
    suspend fun tambahCatatan(@Body body: CatatanRequest): ResponseData<DataCatatan>

    @PUT("notes/{id}")
    suspend fun editCatatan(@Path("id") id: Int, @Body body: CatatanRequest): ResponseData<DataCatatan>

    @DELETE("notes/{id}")
    suspend fun hapusCatatan(@Path("id") id: Int): ResponsePesan
}
