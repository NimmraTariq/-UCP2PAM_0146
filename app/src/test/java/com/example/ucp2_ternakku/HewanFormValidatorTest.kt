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

    @Test
    fun validate_validInput_returnsHewanRequest() {
        val state = HewanFormState(
            nama = "  Sapi Limousin Super  ",
            jenis = "Sapi",
            tanggalLahir = "2023-05-20",
            harga = "25000000",
            status = HewanDto.STATUS_TERSEDIA
        )

        val (validated, request) = HewanFormValidator.validate(state)

        assertNull(validated.namaError)
        assertNull(validated.jenisError)
        assertNull(validated.tanggalLahirError)
        assertNull(validated.hargaError)
        assertNotNull(request)
        assertEquals("Sapi Limousin Super", request?.nama)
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

        val (validated, request) = HewanFormValidator.validate(state)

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

        val (validated, request) = HewanFormValidator.validate(state)

        assertNull(validated.tanggalLahirError)
        assertNotNull(request)
        assertNull(request?.tanggalLahir)
    }

    @Test
    fun formatBirthDate_validIsoDate_formatsInIndonesian() {
        assertEquals("20 Mei 2023", FormatUtils.formatBirthDate("2023-05-20"))
        assertEquals("Belum diisi", FormatUtils.formatBirthDate(null))
    }
}
