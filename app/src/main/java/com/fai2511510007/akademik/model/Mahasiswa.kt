package com.fai2511510007.akademik.model

import com.google.gson.annotations.SerializedName

/**
 * Model 1 baris data mahasiswa.
 * Server GET mengirim "jurusan" (nama hasil JOIN), sedangkan POST/PUT
 * mengirim "jurusan_id" (angka FK).
 */
data class Mahasiswa(

    @SerializedName("id")
    val id: Int = 0,

    @SerializedName("nim")
    val nim: String = "",

    @SerializedName("nama")
    val nama: String = "",

    @SerializedName("jurusan_id")
    val jurusanId: Int? = null,

    @SerializedName("jurusan")
    val jurusan: String? = null
)
