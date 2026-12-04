package com.fai2511510007.akademik

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.fai2511510007.akademik.databinding.ActivityTambahMahasiswaBinding
import com.fai2511510007.akademik.network.ApiClient
import com.fai2511510007.akademik.network.ErrorUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * 3.3 POST Tambah Mahasiswa.
 * Sukses 201 Created -> Toast "Tersimpan" -> setResult(RESULT_OK) -> finish().
 * Gagal -> Toast "Gagal (code): message", form TIDAK ditutup.
 */
class TambahMahasiswaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTambahMahasiswaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTambahMahasiswaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.btnSimpan.setOnClickListener { simpanData() }
        binding.btnBatal.setOnClickListener { finish() }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun simpanData() {
        val nama      = binding.etNama.text.toString().trim()
        val nim       = binding.etNim.text.toString().trim()
        val jurusanId = binding.etJurusanId.text.toString().trim()

        // ---- Validasi client ----
        if (nama.isEmpty()) {
            binding.etNama.error = "Nama tidak boleh kosong"
            binding.etNama.requestFocus()
            return
        }
        if (nim.isEmpty()) {
            binding.etNim.error = "NIM tidak boleh kosong"
            binding.etNim.requestFocus()
            return
        }
        if (nim.length < 8) {
            binding.etNim.error = "NIM minimal 8 karakter"
            binding.etNim.requestFocus()
            return
        }
        if (jurusanId.isEmpty()) {
            binding.etJurusanId.error = "Jurusan ID tidak boleh kosong"
            binding.etJurusanId.requestFocus()
            return
        }
        if (jurusanId.toIntOrNull() == null) {
            binding.etJurusanId.error = "Jurusan ID harus angka"
            binding.etJurusanId.requestFocus()
            return
        }

        kirimKeServer(nama, nim, jurusanId.toInt())
    }

    private fun kirimKeServer(nama: String, nim: String, jurusanId: Int) {
        setLoading(true)

        // Body WAJIB memakai key: nama, nim, jurusan_id
        val body = mapOf<String, Any>(
            "nama"       to nama,
            "nim"        to nim,
            "jurusan_id" to jurusanId
        )

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.instance.addMahasiswa(body)
                }

                if (response.isSuccessful) {
                    // 201 Created
                    Toast.makeText(
                        this@TambahMahasiswaActivity,
                        "Tersimpan (HTTP ${response.code()})",
                        Toast.LENGTH_SHORT
                    ).show()

                    setResult(RESULT_OK)
                    finish()
                } else {
                    // 400 / 404 / 409 -> form tetap terbuka
                    Toast.makeText(
                        this@TambahMahasiswaActivity,
                        ErrorUtils.pesanError(response),
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@TambahMahasiswaActivity,
                    "Gagal menyimpan: ${pesanJaringan(e)}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                setLoading(false)
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnSimpan.isEnabled = !loading
        binding.btnBatal.isEnabled = !loading
    }

    private fun pesanJaringan(e: Exception): String = when (e) {
        is SocketTimeoutException -> "timeout, server tidak merespons"
        is IOException -> "tidak terhubung ke server (cek IP / server mati)"
        else -> e.message ?: "kesalahan tidak diketahui"
    }
}
