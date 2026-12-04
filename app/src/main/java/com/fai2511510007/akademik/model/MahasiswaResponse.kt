package com.fai2511510007.akademik.model

import com.google.gson.annotations.SerializedName

/** Response untuk GET list & GET ?search= -> data berupa ARRAY. */
data class MahasiswaResponse(

    @SerializedName("status")
    val status: Boolean = false,

    @SerializedName("message")
    val message: String = "",

    @SerializedName("data")
    val data: List<Mahasiswa>? = null
)
