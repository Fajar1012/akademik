package com.fai2511510007.akademik

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.fai2511510007.akademik.adapter.MahasiswaAdapter
import com.fai2511510007.akademik.databinding.ActivityMainBinding
import com.fai2511510007.akademik.model.Mahasiswa
import com.fai2511510007.akademik.network.ApiClient
import com.fai2511510007.akademik.network.ErrorUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * MainActivity
 *  - 3.1 Uji Koneksi API (status hijau / merah)
 *  - 3.2 GET list + search + detail
 *  - 3.4 tombol Hapus (DELETE) dari tiap item
 *
 * Fajar Arif Inzaghi - 2511510007 - Kelas Karyawan
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: MahasiswaAdapter

    private val daftarMahasiswa = mutableListOf<Mahasiswa>()

    /** Auto-refresh list setelah Tambah (POST) / Edit (PUT) sukses. */
    private val formLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            loadData()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupListener()

        loadData()
    }

    /* ------------------------------------------------------------------ */
    /* Setup                                                               */
    /* ------------------------------------------------------------------ */
    private fun setupRecyclerView() {
        adapter = MahasiswaAdapter(
            daftarMahasiswa,
            onItemClick = { mhs -> tampilkanDetail(mhs.id) },
            onEdit = { mhs -> bukaFormEdit(mhs) },
            onHapus = { mhs -> konfirmasiHapus(mhs) }
        )

        binding.rvMahasiswa.layoutManager = LinearLayoutManager(this)
        binding.rvMahasiswa.adapter = adapter
    }

    private fun setupListener() {
        // 3.1 Uji Koneksi
        binding.btnUjiKoneksi.setOnClickListener { ujiKoneksi() }

        // 3.3 Tambah
        binding.btnTambah.setOnClickListener {
            formLauncher.launch(Intent(this, TambahMahasiswaActivity::class.java))
        }

        // 3.2 Search
        binding.btnCari.setOnClickListener {
            val keyword = binding.etSearch.text.toString().trim()
            if (keyword.isEmpty()) {
                Toast.makeText(this, "Masukkan nama atau NIM dulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            searchData(keyword)
        }

        binding.btnReset.setOnClickListener {
            binding.etSearch.setText("")
            loadData()
        }
    }

    /* ------------------------------------------------------------------ */
    /* 3.1 Uji Koneksi API                                                 */
    /* ------------------------------------------------------------------ */
    private fun ujiKoneksi() {
        binding.progressKoneksi.visibility = View.VISIBLE
        binding.btnUjiKoneksi.isEnabled = false
        binding.tvStatusKoneksi.text = "Menghubungi server..."
        binding.tvStatusKoneksi.setTextColor(Color.parseColor("#616161"))

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.instance.getDaftarMahasiswa()
                }

                if (response.isSuccessful) {
                    val jumlah = response.body()?.data?.size ?: 0
                    binding.tvStatusKoneksi.text =
                        "Terhubung (HTTP ${response.code()}) - $jumlah data"
                    binding.tvStatusKoneksi.setTextColor(Color.parseColor("#2E7D32")) // hijau
                } else {
                    // HTTP error (404 / 500 / dll)
                    binding.tvStatusKoneksi.text =
                        "HTTP error ${response.code()}: ${response.message()}"
                    binding.tvStatusKoneksi.setTextColor(Color.parseColor("#C62828"))
                }
            } catch (e: SocketTimeoutException) {
                // Server tidak membalas dalam 15 detik
                binding.tvStatusKoneksi.text =
                    "Timeout: server tidak merespons. Cek apakah Apache/XAMPP berjalan."
                binding.tvStatusKoneksi.setTextColor(Color.parseColor("#EF6C00"))
            } catch (e: IOException) {
                // Salah IP / server mati / tidak satu jaringan
                binding.tvStatusKoneksi.text =
                    "Gagal terhubung: IP salah atau server mati.\nBASE_URL = ${ApiClient.BASE_URL}"
                binding.tvStatusKoneksi.setTextColor(Color.parseColor("#C62828"))
            } catch (e: Exception) {
                binding.tvStatusKoneksi.text = "Error: ${e.message}"
                binding.tvStatusKoneksi.setTextColor(Color.parseColor("#C62828"))
            } finally {
                binding.progressKoneksi.visibility = View.GONE
                binding.btnUjiKoneksi.isEnabled = true
            }
        }
    }

    /* ------------------------------------------------------------------ */
    /* 3.2 GET list                                                        */
    /* ------------------------------------------------------------------ */
    private fun loadData() {
        tampilkanLoading(true)

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.instance.getDaftarMahasiswa()
                }

                if (response.isSuccessful) {
                    tampilkanList(response.body()?.data ?: emptyList())
                } else {
                    tampilkanList(emptyList())
                    Toast.makeText(this@MainActivity, ErrorUtils.pesanError(response), Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                tampilkanList(emptyList())
                Toast.makeText(
                    this@MainActivity,
                    "Gagal memuat data: ${pesanJaringan(e)}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                tampilkanLoading(false)
            }
        }
    }

    /* ------------------------------------------------------------------ */
    /* 3.2 Search                                                          */
    /* ------------------------------------------------------------------ */
    private fun searchData(keyword: String) {
        tampilkanLoading(true)

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.instance.searchMahasiswa(keyword)
                }

                if (response.isSuccessful) {
                    val hasil = response.body()?.data ?: emptyList()
                    tampilkanList(hasil)
                    if (hasil.isEmpty()) {
                        Toast.makeText(
                            this@MainActivity,
                            "Data \"$keyword\" tidak ditemukan",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    tampilkanList(emptyList())
                    Toast.makeText(this@MainActivity, ErrorUtils.pesanError(response), Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                tampilkanList(emptyList())
                Toast.makeText(
                    this@MainActivity,
                    "Gagal mencari: ${pesanJaringan(e)}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                tampilkanLoading(false)
            }
        }
    }

    /* ------------------------------------------------------------------ */
    /* 3.2 Detail (GET ?id=) -> dialog                                     */
    /* ------------------------------------------------------------------ */
    private fun tampilkanDetail(id: Int) {
        tampilkanLoading(true)

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.instance.getDetailMahasiswa(id)
                }

                if (response.isSuccessful) {
                    val mhs = response.body()?.data
                    if (mhs == null) {
                        Toast.makeText(this@MainActivity, "Data kosong", Toast.LENGTH_SHORT).show()
                        return@launch
                    }

                    val isi = buildString {
                        append("ID\t\t: ${mhs.id}\n")
                        append("Nama\t: ${mhs.nama}\n")
                        append("NIM\t\t: ${mhs.nim}\n")
                        append("Jurusan\t: ${mhs.jurusan ?: "-"}\n")
                        append("Jurusan ID\t: ${mhs.jurusanId ?: "-"}")
                    }

                    AlertDialog.Builder(this@MainActivity)
                        .setTitle("Detail Mahasiswa")
                        .setMessage(isi)
                        .setPositiveButton("Tutup", null)
                        .show()
                } else {
                    Toast.makeText(this@MainActivity, ErrorUtils.pesanError(response), Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    "Gagal memuat detail: ${pesanJaringan(e)}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                tampilkanLoading(false)
            }
        }
    }

    /* ------------------------------------------------------------------ */
    /* 3.4 Edit (PUT) & Hapus (DELETE)                                     */
    /* ------------------------------------------------------------------ */
    private fun bukaFormEdit(mhs: Mahasiswa) {
        val intent = Intent(this, EditMahasiswaActivity::class.java).apply {
            putExtra(EditMahasiswaActivity.EXTRA_ID, mhs.id)
            putExtra(EditMahasiswaActivity.EXTRA_NAMA, mhs.nama)
            putExtra(EditMahasiswaActivity.EXTRA_NIM, mhs.nim)
        }
        formLauncher.launch(intent)
    }

    private fun konfirmasiHapus(mhs: Mahasiswa) {
        AlertDialog.Builder(this)
            .setTitle("Hapus?")
            .setMessage("Yakin menghapus data:\n${mhs.nama} (${mhs.nim})?")
            .setPositiveButton("Hapus") { _, _ -> hapusData(mhs.id) }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun hapusData(id: Int) {
        tampilkanLoading(true)

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.instance.deleteMahasiswa(id)
                }

                if (response.isSuccessful) {
                    Toast.makeText(this@MainActivity, "Dihapus", Toast.LENGTH_SHORT).show()
                    loadData()
                } else {
                    Toast.makeText(this@MainActivity, ErrorUtils.pesanError(response), Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    "Gagal menghapus: ${pesanJaringan(e)}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                tampilkanLoading(false)
            }
        }
    }

    /* ------------------------------------------------------------------ */
    /* Util tampilan                                                       */
    /* ------------------------------------------------------------------ */
    private fun tampilkanList(data: List<Mahasiswa>) {
        adapter.updateData(data)
        binding.tvEmpty.visibility = if (data.isEmpty()) View.VISIBLE else View.GONE
        binding.rvMahasiswa.visibility = if (data.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun tampilkanLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
    }

    private fun pesanJaringan(e: Exception): String = when (e) {
        is SocketTimeoutException -> "timeout, server tidak merespons"
        is IOException -> "tidak terhubung ke server (cek IP / server mati)"
        else -> e.message ?: "kesalahan tidak diketahui"
    }
}
