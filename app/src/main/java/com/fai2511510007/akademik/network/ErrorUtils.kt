package com.fai2511510007.akademik.network

import com.google.gson.JsonParser
import retrofit2.Response

/**
 * Ambil field "message" dari errorBody JSON server, bukan sekadar
 * "Conflict" / "Not Found" bawaan HTTP.
 *
 * Hasil akhir dipakai sebagai: Toast "Gagal (409): nim ... sudah terdaftar"
 */
object ErrorUtils {

    fun pesanError(response: Response<*>): String {
        val code = response.code()
        val raw = try {
            response.errorBody()?.string()
        } catch (e: Exception) {
            null
        }

        val message = raw?.let { parseMessage(it) } ?: response.message()

        return "Gagal ($code): ${if (message.isBlank()) "terjadi kesalahan" else message}"
    }

    private fun parseMessage(raw: String): String? {
        return try {
            val obj = JsonParser.parseString(raw).asJsonObject
            if (obj.has("message")) obj.get("message").asString else raw
        } catch (e: Exception) {
            // Bukan JSON (misal HTML error dari server) -> tampilkan apa adanya (dipotong)
            raw.take(120)
        }
    }
}
