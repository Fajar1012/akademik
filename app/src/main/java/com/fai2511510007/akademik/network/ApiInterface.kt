package com.fai2511510007.akademik.network

import com.fai2511510007.akademik.model.BasicResponse
import com.fai2511510007.akademik.model.MahasiswaDetailResponse
import com.fai2511510007.akademik.model.MahasiswaResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

/**
 * Kontrak endpoint REST API mahasiswa.php (repo UTS).
 * BASE_URL sudah berakhiran .../api/ sehingga path cukup "mahasiswa.php".
 */
interface ApiInterface {

    /** GET api/mahasiswa.php -> list semua mahasiswa */
    @GET("mahasiswa.php")
    suspend fun getDaftarMahasiswa(): Response<MahasiswaResponse>

    /** GET api/mahasiswa.php?search=<nama/NIM> */
    @GET("mahasiswa.php")
    suspend fun searchMahasiswa(
        @Query("search") search: String
    ): Response<MahasiswaResponse>

    /** GET api/mahasiswa.php?id=<id> -> data = OBJECT */
    @GET("mahasiswa.php")
    suspend fun getDetailMahasiswa(
        @Query("id") id: Int
    ): Response<MahasiswaDetailResponse>

    /** POST api/mahasiswa.php body: {"nama","nim","jurusan_id"} -> 201 Created */
    @POST("mahasiswa.php")
    suspend fun addMahasiswa(
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<BasicResponse>

    /** PUT api/mahasiswa.php?id=<id> body: {"nama","nim","jurusan_id"} -> 200 OK */
    @PUT("mahasiswa.php")
    suspend fun updateMahasiswa(
        @Query("id") id: Int,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<BasicResponse>

    /** DELETE api/mahasiswa.php?id=<id> -> 200 OK */
    @DELETE("mahasiswa.php")
    suspend fun deleteMahasiswa(
        @Query("id") id: Int
    ): Response<BasicResponse>
}
