package com.example.rigplanner_finalproject.viewmodel

import com.example.rigplanner_finalproject.modeldata.UIStateFormCatatan
import com.example.rigplanner_finalproject.modeldata.UIStateFormKomponen
import com.example.rigplanner_finalproject.modeldata.UIStateFormKonfigurasi
import com.example.rigplanner_finalproject.modeldata.UIStateFormWishlist
import com.example.rigplanner_finalproject.modeldata.UIStateLogin
import com.example.rigplanner_finalproject.modeldata.UIStateRegister
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidasiTest {

    private val register = UIStateRegister("Budi", "budi@example.com", "abcd1234", "abcd1234")
    private val cpu = UIStateFormKomponen(
        category = "CPU", name = "Ryzen", brand = "AMD", price = "3000000",
        specs = mapOf("socket" to "AM5", "tdp_watt" to "65")
    )
    private val konfigurasi = UIStateFormKonfigurasi(name = "PC", budget = "1000")
    private val wishlist = UIStateFormWishlist(componentId = 1, targetPrice = "1000")
    private val catatan = UIStateFormCatatan(buildId = 1, title = "Judul")

    private fun kosong(errors: Map<String, String>) = assertEquals(emptyMap<String, String>(), errors)

    @Test
    fun inputBenarDiterima() {
        kosong(UIStateLogin("budi@example.com", "x").cekInput())
        kosong(register.cekInput())
        kosong(register.copy(email = " budi@example.com ").cekInput())
        kosong(cpu.cekInput())
        kosong(UIStateFormKomponen(category = "CPU Cooler", name = "A", brand = "B", price = "1").cekInput())
        kosong(konfigurasi.cekInput())
        kosong(wishlist.cekInput())
        kosong(catatan.cekInput())
    }

    @Test
    fun formulirKosongMenampilkanSemuaKolomWajib() {
        assertEquals(setOf("email", "password"), UIStateLogin().cekInput().keys)
        assertEquals(setOf("name", "email", "password", "confirmPassword"), UIStateRegister().cekInput().keys)
        assertEquals(setOf("name", "brand", "price", "specs.socket", "specs.tdp_watt"), UIStateFormKomponen().cekInput().keys)
        assertEquals(setOf("name", "budget"), UIStateFormKonfigurasi().cekInput().keys)
        assertEquals(setOf("target_price"), UIStateFormWishlist().cekInput().keys)
        assertEquals(setOf("build_id", "title"), UIStateFormCatatan().cekInput().keys)
    }

    @Test
    fun emailSalahDitolak() {
        for (email in listOf("budi", "budi@", "@a.com", "budi@com", "bu di@a.com", "budi@a..com", "a".repeat(150) + "@a.com")) {
            assertEquals(email, "Format email tidak valid.", register.copy(email = email).cekInput()["email"])
            assertTrue(email, "email" in UIStateLogin(email, "x").cekInput())
        }
    }

    @Test
    fun passwordSalahDitolak() {
        for (password in listOf("abc123", "abcdefgh", "12345678", "éééééééé1", "a1".repeat(37))) {
            assertEquals(password, setOf("password"), register.copy(password = password, confirmPassword = password).cekInput().keys)
        }
        assertEquals("Konfirmasi password tidak sama.", register.copy(confirmPassword = "abcd12345").cekInput()["confirmPassword"])
    }

    @Test
    fun hargaMemilikiBatas() {
        for (harga in listOf("", "0", "000", "-5", "1.5", "abc")) {
            assertEquals(harga, "Anggaran harus bilangan bulat lebih dari 0.", konfigurasi.copy(budget = harga).cekInput()["budget"])
        }
        for (harga in listOf("1000000000000", "9".repeat(30))) {
            assertEquals("Harga maksimal Rp 999.999.999.999.", cpu.copy(price = harga).cekInput()["price"])
            assertEquals("Target harga maksimal Rp 999.999.999.999.", wishlist.copy(targetPrice = harga).cekInput()["target_price"])
        }
        kosong(konfigurasi.copy(budget = "999999999999").cekInput())
    }

    @Test
    fun teksTerlaluPanjangDitolakTepatDiAtasBatas() {
        fun x(n: Int) = "x".repeat(n)
        kosong(cpu.copy(name = x(150), brand = x(50), description = x(1000)).cekInput())
        assertEquals(setOf("name", "brand", "description"), cpu.copy(name = x(151), brand = x(51), description = x(1001)).cekInput().keys)
        kosong(konfigurasi.copy(name = x(100), description = x(500)).cekInput())
        assertEquals(setOf("name", "description"), konfigurasi.copy(name = x(101), description = x(501)).cekInput().keys)
        kosong(catatan.copy(title = x(100), content = x(1000)).cekInput())
        assertEquals("Isi maksimal 1.000 karakter.", catatan.copy(title = x(101), content = x(1001)).cekInput()["content"])
        assertEquals(setOf("notes"), wishlist.copy(notes = x(501)).cekInput().keys)
        assertEquals(setOf("name"), register.copy(name = x(101)).cekInput().keys)
    }

    @Test
    fun spesifikasiSalahDitolak() {
        fun pesan(socket: String, tdp: String) = cpu.copy(specs = mapOf("socket" to socket, "tdp_watt" to tdp)).cekInput()
        assertEquals("Harus berupa bilangan bulat lebih dari 0.", pesan("AM5", "0")["specs.tdp_watt"])
        assertEquals("Harus berupa bilangan bulat lebih dari 0.", pesan("AM5", "abc")["specs.tdp_watt"])
        assertEquals("Angka terlalu besar.", pesan("AM5", "99999999999")["specs.tdp_watt"])
        assertEquals("Maksimal 50 karakter.", pesan("x".repeat(51), "65")["specs.socket"])
        val ram = cpu.copy(category = "RAM", specs = mapOf("ram_type" to "DDR3", "capacity_gb" to "16"))
        assertEquals("Harus salah satu dari: DDR4, DDR5.", ram.cekInput()["specs.ram_type"])
    }

    @Test
    fun pilihanDiLuarDaftarDitolak() {
        assertTrue("category" in cpu.copy(category = "Monitor").cekInput())
        assertTrue("purpose" in konfigurasi.copy(purpose = "KERJA").cekInput())
        assertTrue("priority" in wishlist.copy(priority = "X").cekInput())
        assertTrue("priority" in catatan.copy(priority = "").cekInput())
    }
}
