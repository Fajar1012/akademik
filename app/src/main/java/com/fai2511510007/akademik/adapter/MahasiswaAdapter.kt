package com.fai2511510007.akademik.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.fai2511510007.akademik.databinding.ItemMahasiswaBinding
import com.fai2511510007.akademik.model.Mahasiswa

/**
 * Adapter RecyclerView daftar mahasiswa.
 * 3 listener: onItemClick (detail), onEdit (PUT), onHapus (DELETE).
 */
class MahasiswaAdapter(
    private var listMahasiswa: MutableList<Mahasiswa>,
    private val onItemClick: (Mahasiswa) -> Unit,
    private val onEdit: (Mahasiswa) -> Unit,
    private val onHapus: (Mahasiswa) -> Unit
) : RecyclerView.Adapter<MahasiswaAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemMahasiswaBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMahasiswaBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = listMahasiswa[position]

        with(holder.binding) {
            tvNama.text = item.nama
            tvNim.text = "NIM: ${item.nim}"
            tvJurusan.text = "Jurusan: ${item.jurusan ?: "-"}"

            root.setOnClickListener { onItemClick(item) }
            btnEdit.setOnClickListener { onEdit(item) }
            btnHapus.setOnClickListener { onHapus(item) }
        }
    }

    override fun getItemCount(): Int = listMahasiswa.size

    /** Dipanggil setelah loadData() / search() selesai. */
    fun updateData(dataBaru: List<Mahasiswa>) {
        listMahasiswa.clear()
        listMahasiswa.addAll(dataBaru)
        notifyDataSetChanged()
    }
}
