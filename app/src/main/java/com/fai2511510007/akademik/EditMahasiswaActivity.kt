package com.fai2511510007.akademik

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.fai2511510007.akademik.databinding.ActivityEditMahasiswaBinding
import com.fai2511510007.akademik.network.ApiClient
import com.fai2511510007.akademik.network.ErrorUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * 3.4 PUT Edit Mahasiswa.
 * Form di-prefill dari EXTRA_ID / EXTRA_NAMA / EXTRA_NIM.
 * etJurusanId diisi MANUAL sesuai tabel jurusan, karena server GET
 * hanya mengirim nama jurusan (hasil JOIN), bukan ID-nya.
 *
 * Sukses 200 OK -> Toast "Diupdate" -> setResult(RESULT_OK) -> finish()
 * -> MainActivity memanggil loadData().
 */
class EditMahasiswaActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID   = "extra_id"
        const val EXTRA_NAMA = "extra_nama"
        const val EXTRA_NIM  = "extra_nim"
    }

    private lateinit var binding: ActivityEditMahasiswaBinding
    private var idMahasiswa: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditMahasiswaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // ---- Pre-fill ----
        idMahasiswa = intent.getIntExtra(EXTRA_ID, 0)
        val nama = intent.getStringExtra(EXTRA_NAMA) ?: ""
        val nim  = intent.getStringExtra(EXTRA_NIM) ?: ""

        binding.tvIdInfo.text = "ID Mahasiswa: $idMahasiswa"
        binding.etNama.setText(nama)
        binding.etNim.setText(nim)

        if (idMahasiswa == 0) {
            Toast.makeText(this, "ID mahasiswa tidak valid", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        binding.btnUpdate.setOnClickListener { updateData() }
        binding.btnBatal.setOnClickListener { finish() }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun updateData() {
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
            binding.etJurusanId.error = "Jurusan ID wajib diisi manual (lihat tabel jurusan)"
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

        val body = mapOf<String, Any>(
            "nama"       to nama,
            "nim"        to nim,
            "jurusan_id" to jurusanId
        )

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.instance.updateMahasiswa(idMahasiswa, body)
                }

                if (response.isSuccessful) {
                    // 200 OK
                    Toast.makeText(
                        this@EditMahasiswaActivity,
                        "Diupdate (HTTP ${response.code()})",
                        Toast.LENGTH_SHORT
                    ).show()

                    setResult(RESULT_OK)
                    finish()
                } else {
                    // 400 / 404 / 409 -> form tetap terbuka
                    Toast.makeText(
                        this@EditMahasiswaActivity,
                        ErrorUtils.pesanError(response),
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@EditMahasiswaActivity,
                    "Gagal update: ${pesanJaringan(e)}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                setLoading(false)
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnUpdate.isEnabled = !loading
        binding.btnBatal.isEnabled = !loading
    }

    private fun pesanJaringan(e: Exception): String = when (e) {
        is SocketTimeoutException -> "timeout, server tidak merespons"
        is IOException -> "tidak terhubung ke server (cek IP / server mati)"
        else -> e.message ?: "kesalahan tidak diketahui"
    }
}
