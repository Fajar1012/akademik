package com.fai2511510007.akademik.model

import com.google.gson.annotations.SerializedName

/**
 * Response untuk GET ?id= -> data berupa OBJECT (bukan list).
 * Dipakai khusus oleh getDetailMahasiswa().
 */
data class MahasiswaDetailResponse(

    @SerializedName("status")
    val status: Boolean = false,

    @SerializedName("message")
    val message: String = "",

    @SerializedName("data")
    val data: Mahasiswa? = null
)
