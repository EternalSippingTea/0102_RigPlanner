package com.example.rigplanner_finalproject.viewmodel

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

// Pesan galat dari backend harus sampai ke layar
class PesanErrorTest {

    private fun galat(status: Int, body: String) =
        HttpException(Response.error<Any>(status, body.toResponseBody("application/json".toMediaType())))

    // Form memanggil ambilErrorKolom lalu ambilPesanError pada galat yang sama
    @Test
    fun galatYangSamaBisaDibacaDuaKali() {
        val e = galat(409, """{"code":"EMAIL_TAKEN","message":"Email sudah terdaftar.","errors":{"email":"Email sudah terdaftar."}}""")
        assertEquals("Email sudah terdaftar.", ambilErrorKolom(e)["email"])
        assertEquals("Email sudah terdaftar.", ambilPesanError(e))
    }

    @Test
    fun loginGagalMenampilkanPesanBackend() {
        val e = galat(401, """{"code":"INVALID_CREDENTIALS","message":"Email atau password salah."}""")
        assertEquals(emptyMap<String, String>(), ambilErrorKolom(e))
        assertEquals("Email atau password salah.", ambilPesanError(e))
    }

    // CATEGORY_FILLED mengirim angka di dalam errors
    @Test
    fun errorsBerisiAngkaTetapTerbaca() {
        val e = galat(409, """{"code":"CATEGORY_FILLED","message":"Kategori RAM sudah terisi.","errors":{"existing_item_id":5}}""")
        assertEquals("Kategori RAM sudah terisi.", ambilPesanError(e))
    }

    // REQ-69: gagal menulis berkas bukan masalah koneksi
    @Test
    fun galatEksporTidakMenyebutServer() {
        assertEquals(
            "Berkas tidak dapat ditulis. Periksa ruang penyimpanan HP, lalu coba lagi.",
            ambilPesanErrorEkspor(IOException("ENOSPC"))
        )
        assertEquals("Tidak dapat terhubung ke server. Pastikan backend berjalan.", ambilPesanError(IOException()))
    }

    @Test
    fun bodyBukanJsonMemakaiPesanUmum() {
        assertEquals("Terjadi galat pada server (502).", ambilPesanError(galat(502, "<html>")))
    }
}
