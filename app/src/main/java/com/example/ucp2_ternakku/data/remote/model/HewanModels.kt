package com.example.ucp2_ternakku.data.remote.model

import com.google.gson.annotations.SerializedName

data class HewanDto(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Long,
    val status: String = STATUS_TERSEDIA,
    val createdAt: String? = null,
    val updatedAt: String? = null
) {
    companion object {
        const val STATUS_TERSEDIA = "tersedia"
        const val STATUS_TERJUAL = "terjual"
    }
}

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Long,
    val status: String
)

data class HewanListResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val data: List<HewanDto>? = null
)

data class HewanDetailResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val data: HewanDto? = null
)

data class BasicApiResponse(
    val success: Boolean? = null,
    val message: String? = null
)
