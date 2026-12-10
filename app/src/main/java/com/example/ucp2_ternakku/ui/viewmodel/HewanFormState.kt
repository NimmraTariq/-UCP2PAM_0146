package com.example.ucp2_ternakku.ui.viewmodel

import com.example.ucp2_ternakku.data.remote.model.HewanDto
import com.example.ucp2_ternakku.data.remote.model.HewanRequest
import java.util.Calendar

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
    const val MIN_BIRTH_YEAR = 1950
    private val dateRegex = Regex("^\\d{4}-\\d{2}-\\d{2}$")
    private val nameRegex = Regex("^[a-zA-Z0-9 ]+$")

    fun validate(
        state: HewanFormState,
        today: Triple<Int, Int, Int> = currentLocalDate()
    ): Pair<HewanFormState, HewanRequest?> {
        val trimmedNama = state.nama.trim()
        val trimmedJenis = state.jenis.trim()
        val trimmedDate = state.tanggalLahir.trim()
        val digitsOnlyHarga = state.harga.trim().replace(".", "").replace(",", "")

        val namaError = when {
            trimmedNama.isBlank() -> "Nama hewan wajib diisi"
            !nameRegex.matches(trimmedNama) -> "Nama hewan tidak boleh mengandung simbol atau karakter khusus"
            else -> null
        }

        val jenisError = when {
            trimmedJenis.isBlank() -> "Jenis hewan wajib diisi"
            !nameRegex.matches(trimmedJenis) -> "Jenis hewan tidak boleh mengandung simbol atau karakter khusus"
            else -> null
        }

        val dateError = validateBirthDate(trimmedDate, today)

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

    private fun validateBirthDate(dateStr: String, today: Triple<Int, Int, Int>): String? {
        if (dateStr.isEmpty()) return null
        if (!dateRegex.matches(dateStr)) return "Gunakan format tanggal YYYY-MM-DD"

        val parts = dateStr.split("-")
        if (parts.size != 3) return "Tanggal lahir tidak valid"
        val year = parts[0].toIntOrNull() ?: return "Tanggal lahir tidak valid"
        val month = parts[1].toIntOrNull() ?: return "Tanggal lahir tidak valid"
        val day = parts[2].toIntOrNull() ?: return "Tanggal lahir tidak valid"

        if (month !in 1..12) return "Tanggal lahir tidak valid"
        val maxDay = when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) 29 else 28
            else -> return "Tanggal lahir tidak valid"
        }
        if (day !in 1..maxDay) return "Tanggal lahir tidak valid"

        if (year < MIN_BIRTH_YEAR) {
            return "Tanggal lahir tidak boleh sebelum tahun $MIN_BIRTH_YEAR"
        }

        val (todayYear, todayMonth, todayDay) = today
        val isFuture = year > todayYear ||
            (year == todayYear && month > todayMonth) ||
            (year == todayYear && month == todayMonth && day > todayDay)
        if (isFuture) {
            return "Tanggal lahir tidak boleh di masa depan"
        }

        return null
    }

    private fun currentLocalDate(): Triple<Int, Int, Int> {
        val cal = Calendar.getInstance()
        return Triple(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }
}
