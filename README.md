# Akademik — UAS Praktikum Client-Server (Kelas Karyawan)

Aplikasi Android **Akademik** yang mengonsumsi REST API `mahasiswa.php` (PHP native, repo UTS)
menggunakan Retrofit + Gson + Coroutines.

## Identitas

| | |
|---|---|
| **Nama** | Fajar Arif Inzaghi |
| **NIM** | 2511510007 |
| **Kelas** | Karyawan |
| **Mata Kuliah** | Praktikum Client-Server |
| **Semester** | 2026-2027 Ganjil |

## Link Repo

| Repo | Link |
|---|---|
| **Repo 1 — REST API (UTS)** | https://github.com/Fajar1012/pdcs_uts |
| **Repo 2 — Android Akademik** | https://github.com/Fajar1012/akademik |


## Identitas Teknis Aplikasi

- **Nama aplikasi** : `Akademik` (`app_name` / `android:label`)
- **Package** : `com.fai2511510007.akademik`
  (`fai` = inisial Fajar Arif Inzaghi, disambung NIM `2511510007`)
- **namespace = applicationId** : `com.fai2511510007.akademik`
- **minSdk / targetSdk / compileSdk** : 24 / 34 / 34
- **viewBinding** : `true`

## BASE_URL yang Dipakai

Diatur di [`ApiClient.kt`](app/src/main/java/com/fai2511510007/akademik/network/ApiClient.kt):

```kotlin
const val BASE_URL = "http://10.0.2.2/pdcs_uts/api/"
```

| Perangkat | BASE_URL |
|---|---|
| **Emulator (dipakai untuk screenshot)** | `http://10.0.2.2/pdcs_uts/api/` |
| HP fisik (satu WiFi dengan laptop) | `http://192.168.1.10/pdcs_uts/api/` |

Catatan:
- `10.0.2.2` adalah alias `localhost` laptop dari dalam emulator Android.
- Port tidak ditulis karena Apache XAMPP berjalan di port default **80**.
- Untuk HP fisik, ganti `192.168.1.10` dengan IP LAN laptop (`ipconfig`) dan buka firewall port 80.
- BASE_URL **wajib** diakhiri tanda `/`.

## Stack

Android Studio, Kotlin, viewBinding, Retrofit 2.11.0, Gson, Coroutines 1.8.1,
Lifecycle KTX 2.8.3, OkHttp Logging-Interceptor 4.12.0, RecyclerView, Material Components.

Permission di `AndroidManifest.xml`: `INTERNET`, `ACCESS_NETWORK_STATE`, `android:usesCleartextTraffic="true"`.

## Endpoint yang Dikonsumsi

| Method | Endpoint | Fungsi di `ApiInterface` |
|---|---|---|
| GET | `api/mahasiswa.php` | `getDaftarMahasiswa()` |
| GET | `api/mahasiswa.php?search=<q>` | `searchMahasiswa(@Query("search"))` |
| GET | `api/mahasiswa.php?id=<id>` | `getDetailMahasiswa(@Query("id"))` → `MahasiswaDetailResponse` (data = object) |
| POST | `api/mahasiswa.php` | `addMahasiswa(@Body Map)` → 201 Created |
| PUT | `api/mahasiswa.php?id=<id>` | `updateMahasiswa(@Query("id"), @Body)` → 200 OK |
| DELETE | `api/mahasiswa.php?id=<id>` | `deleteMahasiswa(@Query("id"))` → 200 OK |

Body POST/PUT memakai key **`nama`, `nim`, `jurusan_id`** (angka FK). Salah key → `400`.

## Cara Menjalankan

### 1. Jalankan server (REST API)

1. Copy folder `pdcs_uts/` ke `C:\xampp\htdocs\`.
2. Nyalakan **Apache** dan **MySQL** di XAMPP Control Panel.
3. Import database lewat phpMyAdmin: `pdcs_uts/database/pdcs.sql`
   (membuat DB `pdcs` berisi tabel `jurusan`, `mahasiswa`, dan `matakuliah`).
4. Tambahkan data uji dengan NIM sendiri:
   ```sql
   INSERT INTO mahasiswa (jurusan_id, nama, nim, created_at)
   VALUES (1, 'Fajar Arif Inzaghi', '2511510007', CURDATE());
   ```
5. Sesuaikan `$host`, `$user`, `$pass`, dan `$port` MySQL di `pdcs_uts/config.php` bila perlu.
6. Uji di browser / Postman: <http://localhost/pdcs_uts/api/mahasiswa.php> → harus balas JSON `status: true`.

### 2. Jalankan aplikasi Android

1. Buka folder `akademik/` di Android Studio, tunggu Gradle sync selesai.
2. Sesuaikan `BASE_URL` di `ApiClient.kt` dengan perangkat yang dipakai (lihat tabel di atas).
3. Run ke emulator / HP fisik.
4. Tekan **Uji Koneksi API** — status harus hijau `Terhubung (HTTP 200) - N data`.

### Build lewat command line (opsional)

Gradle Wrapper **8.7** sudah disertakan, jadi tidak perlu install Gradle manual —
wrapper akan mengunduh distribusinya sendiri saat pertama kali dijalankan.

```bat
cd akademik

gradlew.bat tasks           :: cek wrapper jalan
gradlew.bat assembleDebug   :: build APK debug
gradlew.bat installDebug    :: pasang ke emulator/HP yang terhubung
```

Di Linux/macOS pakai `./gradlew` (beri izin eksekusi dulu: `chmod +x gradlew`).

APK hasil build ada di `app/build/outputs/apk/debug/app-debug.apk`.

**Syarat build dari CLI:**

- **JDK 17** terpasang dan `JAVA_HOME` sudah di-set.
  Bisa pakai JDK bawaan Android Studio, contoh di Windows:
  `set JAVA_HOME=C:\Program Files\Android\Android Studio\jbr`
- **Android SDK** terpasang beserta `platforms;android-34` dan `build-tools;34.0.0`.
  Lokasinya ditulis di file `local.properties` di root project (file ini
  **tidak** di-commit karena berbeda tiap komputer):

  ```properties
  sdk.dir=C\:\\Users\\<user>\\AppData\\Local\\Android\\Sdk
  ```

  Android Studio membuat file ini otomatis saat project pertama kali dibuka.
  Alternatifnya, set environment variable `ANDROID_HOME` ke folder SDK.

## Alur Fitur

- **Uji Koneksi (3.1)** — tombol `Uji Koneksi API` + ProgressBar + TextView status.
  Sukses → teks **hijau** `Terhubung (HTTP 200) - N data`.
  Gagal dibedakan: **timeout** (server tak merespons), **gagal terhubung** (IP salah / server mati),
  dan **HTTP error** (404/500).
- **List + Search + Detail (3.2)** — RecyclerView + `MahasiswaAdapter`; `btnCari` memanggil
  `?search=`, `btnReset` memuat ulang semua data; klik item → dialog detail hasil `GET ?id=`.
- **Tambah (3.3)** — `TambahMahasiswaActivity`, validasi client (tidak kosong, NIM min. 8 karakter,
  `jurusan_id` angka). Sukses `201` → Toast `Tersimpan` → `setResult(RESULT_OK)` → `finish()` →
  list auto-refresh lewat `ActivityResultLauncher`. Jika gagal, form **tidak** ditutup.
- **Edit (3.4)** — `EditMahasiswaActivity` pre-fill `EXTRA_ID`, `EXTRA_NAMA`, `EXTRA_NIM` + `tvIdInfo`.
  `etJurusanId` diisi manual karena server GET hanya mengirim nama jurusan hasil JOIN, bukan ID.
  Sukses `200` → Toast `Diupdate` → `loadData()`.
- **Hapus (3.4)** — AlertDialog konfirmasi `Hapus?` → `DELETE ?id=` → `200` → Toast `Dihapus` → `loadData()`.
- **Penanganan error** — semua kegagalan `400/404/409` ditampilkan sebagai
  `Gagal (<code>): <message dari errorBody>` (lihat `ErrorUtils.kt`), bukan sekadar `Conflict` / `Not Found`.

## Struktur Project

```
akademik/
├─ gradlew                              (Gradle Wrapper 8.7, Linux/macOS)
├─ gradlew.bat                          (Gradle Wrapper 8.7, Windows)
├─ gradle/wrapper/
│  ├─ gradle-wrapper.jar
│  └─ gradle-wrapper.properties
├─ settings.gradle.kts
├─ build.gradle.kts
├─ app/build.gradle.kts
├─ app/src/main/
│  ├─ AndroidManifest.xml
│  ├─ java/com/fai2511510007/akademik/
│  │  ├─ MainActivity.kt                (uji koneksi + list + search + detail + hapus)
│  │  ├─ TambahMahasiswaActivity.kt     (POST)
│  │  ├─ EditMahasiswaActivity.kt       (PUT)
│  │  ├─ adapter/MahasiswaAdapter.kt    (3 listener: onItemClick, onEdit, onHapus)
│  │  ├─ model/Mahasiswa.kt
│  │  ├─ model/MahasiswaResponse.kt         (data = array)
│  │  ├─ model/MahasiswaDetailResponse.kt   (data = object)
│  │  ├─ model/BasicResponse.kt
│  │  └─ network/ApiClient.kt, ApiInterface.kt, ErrorUtils.kt
│  └─ res/layout/
│     ├─ activity_main.xml
│     ├─ activity_tambah_mahasiswa.xml
│     ├─ activity_edit_mahasiswa.xml
│     └─ item_mahasiswa.xml             (tvNama, tvNim, tvJurusan, btnEdit, btnHapus)
├─ screenshots/
└─ README.md
```

## Daftar Screenshot

Semua screenshot diambil dari project dengan package `com.fai2511510007.akademik`
dan data uji NIM sendiri (`2511510007`).

| File | Isi |
|---|---|
| `screenshots/01-setup-koneksi.png` | Status hijau `Terhubung (HTTP 200) - 4 data` + Logcat `GET ... 200 OK` |
| `screenshots/02-get-list.png` | RecyclerView terisi, NIM `2511510007` terlihat |
| `screenshots/03-get-search-atau-detail.png` | Hasil Search NIM `2511510007` + Logcat `GET ?search=... 200 OK` |
| `screenshots/04-post-form.png` | Form Tambah terisi NIM sendiri sebelum SIMPAN |
| `screenshots/05-post-201.png` | Toast `Tersimpan (HTTP 201)` + Logcat `POST ... 201 Created` + list setelah auto-refresh |
| `screenshots/06a-put-form.png` | Form Edit ter-prefill (ID Mahasiswa, Nama, NIM) + Jurusan ID diisi manual |
| `screenshots/06b-put-200.png` | Toast `Diupdate (HTTP 200)` + Logcat `PUT ?id=... 200 OK` + list setelah refresh |
| `screenshots/07a-delete-dialog.png` | Dialog konfirmasi `Hapus?` untuk data NIM sendiri |
| `screenshots/07b-delete-200.png` | Toast `Dihapus` + Logcat `DELETE ?id=... 200 OK` + list setelah data hilang |
| `screenshots/08-gagal.png` | Toast `Gagal (409): nim 2511510007 sudah terdaftar` + Logcat `409 Conflict` |

### Penjelasan kasus gagal (`08-gagal.png`)

Penambahan data gagal dengan **HTTP 409** dan Toast `Gagal (409): nim 2511510007 sudah terdaftar`
karena kolom `nim` di tabel `mahasiswa` bersifat `UNIQUE`, sehingga NIM yang sudah ada di database
tidak boleh didaftarkan ulang.

## Checklist Sebelum Submit

- [x] Package `com.fai2511510007.akademik` sama di `namespace`, `applicationId`, dan semua import
- [x] Nama aplikasi `Akademik`
- [x] `viewBinding = true`, Retrofit + Gson + Coroutines + Lifecycle KTX + Logging-Interceptor + RecyclerView + Material
- [x] `INTERNET` + `ACCESS_NETWORK_STATE` + `usesCleartextTraffic`
- [x] Data uji memakai NIM sendiri (`2511510007`)
- [x] Build terbukti: `gradlew assembleDebug` BUILD SUCCESSFUL, APK `com.fai2511510007.akademik`
- [x] App dijalankan tanpa crash: list tampil, search jalan, tambah 201, edit 200, hapus 200
- [x] `screenshots/` berisi 10 file bukti dari emulator API 34
- [ ] 2 link GitHub public sudah diisi di bagian **Link Repo**
