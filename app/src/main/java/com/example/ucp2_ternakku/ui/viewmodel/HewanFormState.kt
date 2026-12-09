package com.example.ucp2_ternakku.ui.viewmodel

import com.example.ucp2_ternakku.data.remote.model.HewanDto
import com.example.ucp2_ternakku.data.remote.model.HewanRequest

data class HewanFormState(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = HewanDto.STATUS_TERSEDIA,
    val namaError: String? = null,
    val jenisError: String? = null,
    val tanggalLahirError: String? = null,
    val hargaError: String? = null
)

object HewanFormValidator {
    private val dateRegex = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    fun validate(state: HewanFormState): Pair<HewanFormState, HewanRequest?> {
        val trimmedNama = state.nama.trim()
        val trimmedJenis = state.jenis.trim()
        val trimmedDate = state.tanggalLahir.trim()
        val digitsOnlyHarga = state.harga.trim().replace(".", "").replace(",", "")

        val namaError = if (trimmedNama.isBlank()) "Nama hewan wajib diisi" else null
        val jenisError = if (trimmedJenis.isBlank()) "Jenis hewan wajib diisi" else null

        val dateError = when {
            trimmedDate.isEmpty() -> null
            !dateRegex.matches(trimmedDate) -> "Gunakan format tanggal YYYY-MM-DD"
            !isValidCalendarDate(trimmedDate) -> "Tanggal lahir tidak valid"
            else -> null
        }

        val parsedHarga = digitsOnlyHarga.toLongOrNull()
        val hargaError = when {
            digitsOnlyHarga.isBlank() -> "Harga wajib diisi"
            parsedHarga == null -> "Harga harus berupa angka"
            parsedHarga <= 0L -> "Harga harus lebih dari 0"
            parsedHarga > Int.MAX_VALUE -> "Harga melebihi batas maksimum"
            else -> null
        }

        val validatedState = state.copy(
            namaError = namaError,
            jenisError = jenisError,
            tanggalLahirError = dateError,
            hargaError = hargaError
        )

        if (namaError != null || jenisError != null || dateError != null || hargaError != null || parsedHarga == null) {
            return validatedState to null
        }

        val request = HewanRequest(
            nama = trimmedNama,
            jenis = trimmedJenis,
            tanggalLahir = trimmedDate.ifBlank { null },
            harga = parsedHarga,
            status = state.status
        )
        return validatedState to request
    }

    private fun isValidCalendarDate(dateStr: String): Boolean {
        val parts = dateStr.split("-")
        if (parts.size != 3) return false
        val year = parts[0].toIntOrNull() ?: return false
        val month = parts[1].toIntOrNull() ?: return false
        val day = parts[2].toIntOrNull() ?: return false
        if (year < 1990 || year > 2100) return false
        if (month !in 1..12) return false
        val maxDay = when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) 29 else 28
            else -> return false
        }
        return day in 1..maxDay
    }
}
