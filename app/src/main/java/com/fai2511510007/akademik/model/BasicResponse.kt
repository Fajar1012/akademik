package com.fai2511510007.akademik.model

import com.google.gson.annotations.SerializedName

/** Response umum untuk POST / PUT / DELETE. */
data class BasicResponse(

    @SerializedName("status")
    val status: Boolean = false,

    @SerializedName("message")
    val message: String = "",

    @SerializedName("data")
    val data: Mahasiswa? = null
)
