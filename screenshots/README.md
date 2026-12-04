# Bukti Screenshot

Diambil dari aplikasi **Akademik** (`com.fai2511510007.akademik`) yang berjalan di
emulator Android 14 (API 34), terhubung ke REST API `mahasiswa.php` di XAMPP lokal.
Panel Logcat difilter dengan tag `API_AKADEMIK` agar baris request/response Retrofit
terlihat jelas.

| File | Isi |
|---|---|
| `01-setup-koneksi.png` | Tombol Uji Koneksi API ditekan, status hijau `Terhubung (HTTP 200) - 4 data`, Logcat `GET mahasiswa.php 200 OK` |
| `02-get-list.png` | RecyclerView terisi 4 data, baris NIM `2511510007` terlihat |
| `03-get-search-atau-detail.png` | Pencarian `2511510007`, hasil 1 data, Logcat `GET ?search=2511510007 200 OK` |
| `04-post-form.png` | Form Tambah terisi Nama, NIM `2511510007`, Jurusan ID — sebelum SIMPAN |
| `05-post-201.png` | Toast `Tersimpan (HTTP 201)`, Logcat `POST 201 Created`, list ter-refresh otomatis |
| `06a-put-form.png` | Form Edit ter-prefill (`ID Mahasiswa: 9`, Nama, NIM), Jurusan ID diisi manual |
| `06b-put-200.png` | Toast `Diupdate (HTTP 200)`, Logcat `PUT ?id=9 200 OK`, jurusan berubah di list |
| `07a-delete-dialog.png` | Dialog konfirmasi `Hapus?` untuk data NIM `2511510007` |
| `07b-delete-200.png` | Toast `Dihapus`, Logcat `DELETE ?id=1 200 OK`, list setelah data hilang |
| `08-gagal.png` | Menambah NIM yang sudah ada: Toast `Gagal (409): nim 2511510007 sudah terdaftar`, Logcat `409 Conflict` |

Nomor `06` dan `07` dipecah menjadi dua file karena form Edit otomatis tertutup saat
update berhasil, dan dialog konfirmasi hapus tidak bisa tampil bersamaan dengan
kondisi list sesudah data terhapus.
