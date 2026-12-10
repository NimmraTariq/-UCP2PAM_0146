package com.example.ucp2_ternakku

import com.example.ucp2_ternakku.data.remote.model.HewanDto
import com.example.ucp2_ternakku.ui.viewmodel.HewanFormState
import com.example.ucp2_ternakku.ui.viewmodel.HewanFormValidator
import com.example.ucp2_ternakku.util.FormatUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class HewanFormValidatorTest {

    private val fixedToday = Triple(2026, 12, 11)

    @Test
    fun validate_validInput_returnsHewanRequest() {
        val state = HewanFormState(
            nama = "  Sapi Limousin Super 1  ",
            jenis = "Sapi",
            tanggalLahir = "2023-05-20",
            harga = "25000000",
            status = HewanDto.STATUS_TERSEDIA
        )

        val (validated, request) = HewanFormValidator.validate(state, today = fixedToday)

        assertNull(validated.namaError)
        assertNull(validated.jenisError)
        assertNull(validated.tanggalLahirError)
        assertNull(validated.hargaError)
        assertNotNull(request)
        assertEquals("Sapi Limousin Super 1", request?.nama)
        assertEquals("Sapi", request?.jenis)
        assertEquals("2023-05-20", request?.tanggalLahir)
        assertEquals(25_000_000L, request?.harga)
        assertEquals(HewanDto.STATUS_TERSEDIA, request?.status)
    }

    @Test
    fun validate_emptyRequiredFields_returnsFieldErrors() {
        val state = HewanFormState(
            nama = "",
            jenis = "   ",
            tanggalLahir = "20-05-2023",
            harga = "0"
        )

        val (validated, request) = HewanFormValidator.validate(state, today = fixedToday)

        assertNull(request)
        assertNotNull(validated.namaError)
        assertNotNull(validated.jenisError)
        assertNotNull(validated.tanggalLahirError)
        assertNotNull(validated.hargaError)
    }

    @Test
    fun validate_blankOptionalDate_succeedsWithNullDate() {
        val state = HewanFormState(
            nama = "Kambing Etawa",
            jenis = "Kambing",
            tanggalLahir = "",
            harga = "4500000",
            status = HewanDto.STATUS_TERJUAL
        )

        val (validated, request) = HewanFormValidator.validate(state, today = fixedToday)

        assertNull(validated.tanggalLahirError)
        assertNotNull(request)
        assertNull(request?.tanggalLahir)
    }

    @Test
    fun validate_dateBefore1950_isRejected() {
        val state = HewanFormState(
            nama = "Sapi Tua",
            jenis = "Sapi",
            tanggalLahir = "1949-12-31",
            harga = "10000000"
        )

        val (validated, request) = HewanFormValidator.validate(state, today = fixedToday)

        assertNull(request)
        assertNotNull(validated.tanggalLahirError)
    }

    @Test
    fun validate_dateIn1950AndToday_areAllowed() {
        val minBoundary = HewanFormState(
            nama = "Sapi 1950",
            jenis = "Sapi",
            tanggalLahir = "1950-01-01",
            harga = "10000000"
        )
        val todayBoundary = HewanFormState(
            nama = "Sapi Baru",
            jenis = "Sapi",
            tanggalLahir = "2026-12-11",
            harga = "10000000"
        )

        val (minValidated, minReq) = HewanFormValidator.validate(minBoundary, today = fixedToday)
        val (todayValidated, todayReq) = HewanFormValidator.validate(todayBoundary, today = fixedToday)

        assertNull(minValidated.tanggalLahirError)
        assertNotNull(minReq)
        assertNull(todayValidated.tanggalLahirError)
        assertNotNull(todayReq)
    }

    @Test
    fun validate_futureDate_isRejected() {
        val state = HewanFormState(
            nama = "Sapi Masa Depan",
            jenis = "Sapi",
            tanggalLahir = "2026-12-12",
            harga = "15000000"
        )

        val (validated, request) = HewanFormValidator.validate(state, today = fixedToday)

        assertNull(request)
        assertNotNull(validated.tanggalLahirError)
    }

    @Test
    fun validate_specialCharactersInNameOrJenis_areRejected() {
        val state = HewanFormState(
            nama = "Sapi@Super!",
            jenis = "Sapi_Limousin#",
            tanggalLahir = "2024-05-20",
            harga = "15000000"
        )

        val (validated, request) = HewanFormValidator.validate(state, today = fixedToday)

        assertNull(request)
        assertNotNull(validated.namaError)
        assertNotNull(validated.jenisError)
    }

    @Test
    fun formatBirthDate_validIsoDate_formatsInIndonesian() {
        assertEquals("20 Mei 2023", FormatUtils.formatBirthDate("2023-05-20"))
        assertEquals("Belum diisi", FormatUtils.formatBirthDate(null))
    }
}
