
# F-08: Pengaturan Aplikasi

| | |
|---|---|
| Pemilik | Aulia Fakhirah Hendraini |
| Branch / PR | `feature/F-08-pengaturan` / PR #16 dan PR #22 |
| Status | Dikerjakan |
| Tanggal selesai | - |

## 1. Ringkasan

Fitur Pengaturan memungkinkan pemilik kos mengatur preferensi aplikasi KostKu, meliputi tanggal jatuh tempo default, pengingat tagihan, jam notifikasi, tema aplikasi, nama kos, dan dua template pesan WhatsApp.

Halaman pengaturan juga memuat kartu cadangkan dan pulihkan data (F-10) serta menampilkan informasi aplikasi. Fitur ini juga menambahkan layar Notifikasi, yang dibuka dari lonceng di Beranda dan menampilkan tagihan yang menunggak atau akan jatuh tempo.

Preferensi aplikasi disimpan secara lokal menggunakan Jetpack DataStore Preferences sehingga dapat dibaca kembali ketika aplikasi dibuka.

## 2. Referensi PRD

| ID | Referensi | Keterangan |
|---|---|---|
| F-08 | Pengaturan Aplikasi | Mengatur tanggal jatuh tempo default, pengingat, dan tema aplikasi. |
| US-11 | Mengatur Aplikasi | Pemilik kos dapat mengatur tanggal jatuh tempo default, pengingat, jumlah hari dan jam pengingat, serta tema aplikasi. |
| FR-15 | Pengaturan Jatuh Tempo | Mengatur tanggal jatuh tempo default untuk penghuni baru. |
| FR-16 | Pengaturan Pengingat | Mengatur pengingat, jumlah hari sebelum jatuh tempo, dan jam pengingat. |
| FR-22 | Pengaturan Tema | Mengubah tema aplikasi. |
| FR-37 | Template Pesan WhatsApp | Mengubah nama kos dan template pesan (keputusan D-04). |
| BR-08 | Jatuh Tempo | Tanggal jatuh tempo default berada pada rentang 1–28 dan perubahan tidak mengubah penghuni serta tagihan yang sudah ada. |
| BR-09 | Pengingat | Pengingat diberikan untuk tagihan belum lunas yang mendekati atau melewati jatuh tempo. |
| SC-12 | Mengubah Tanggal Jatuh Tempo Default | Perubahan tanggal default digunakan untuk penghuni baru dan tidak mengubah data penghuni lama. |
| UC-15 | Mengatur Aplikasi | Pemilik kos mengatur tanggal jatuh tempo default, pengingat, dan tema aplikasi. |

## 3. Cara Kerja

### 3.1 Membuka dan Menampilkan Pengaturan

1. Pemilik kos membuka menu Pengaturan.
2. Navigation mengarahkan pengguna ke `PengaturanScreen` melalui route `Screen.Pengaturan`.
3. `PengaturanScreen` memperoleh `PengaturanViewModel` menggunakan `hiltViewModel()`.
4. `PengaturanViewModel` mengambil data dari `SettingsRepository.pengaturan`.
5. Data pengaturan diterima sebagai `Flow<Pengaturan>`.
6. Data diperbarui ke `PengaturanUiState` melalui `StateFlow`.
7. `PengaturanScreen` mengamati perubahan state menggunakan `collectAsState()` dan menampilkan nilai pengaturan.

### 3.2 Mengubah Pengaturan Tagihan

1. Pemilik kos mengubah tanggal jatuh tempo default.
2. Pengguna menekan tombol Simpan Tanggal.
3. `PengaturanViewModel.ubahJatuhTempoDefault()` memeriksa nilai agar berada pada rentang 1–28.
4. Pengguna dapat mengaktifkan atau menonaktifkan pengingat melalui Switch.
5. Pengguna dapat mengatur jumlah hari sebelum jatuh tempo dan jam notifikasi.
6. Perubahan dikirim ke `SettingsRepository` melalui fungsi `perbarui()`.
7. Data disimpan oleh `SettingsDataStore`.

### 3.3 Mengatur Tema

1. Pemilik kos membuka bagian Tampilan.
2. Pengguna memilih Mode Terang, Mode Gelap, atau Ikuti Sistem (`TombolTema`).
3. `PengaturanScreen` memanggil `viewModel.ubahTema()`.
4. Perubahan tema disimpan melalui repository.
5. Tema aplikasi mengikuti pengaturan yang tersimpan.

Ketiga pilihan sesuai dengan nilai enum `TemaAplikasi`: `TERANG`, `GELAP`, dan `SISTEM`.

### 3.4 Penjadwalan Pengingat

1. `PengaturanViewModel` mengamati perubahan pengaturan melalui repository.
2. Jika pengingat aktif atau jam notifikasi berubah, ViewModel memperbarui penjadwalan melalui interface `JadwalPengingat` (implementasi aplikasi: `PenjadwalPengingat`).
3. Jika pengingat aktif, sistem menjadwalkan pengingat harian.
4. Jika pengingat dinonaktifkan, jadwal pengingat harian dibatalkan.
5. Pada build debug, tombol uji menjalankan pengingat sekali melalui `ujiPengingatSekarang()`.

### 3.5 Manajemen Data dan Informasi Aplikasi

1. Bagian Manajemen Data Lokal menampilkan `BackupCard` (F-10) langsung di layar Pengaturan.
2. Pesan berhasil atau gagal dari `BackupCard` ditampilkan lewat snackbar layar Pengaturan.
3. Ekspor laporan CSV dilakukan melalui menu Laporan, bukan melalui halaman Pengaturan.
4. Bagian Informasi Aplikasi menampilkan nama KostKu, versi aplikasi, dan deskripsi singkat.

### 3.6 Pesan WhatsApp

1. Pemilik kos mengubah nama kos, template sebelum jatuh tempo, atau template menunggak, lalu menekan tombol Simpan di bawah kolomnya.
2. `PengaturanViewModel` menyimpannya lewat `ubahNamaKos()`, `ubahTemplateSebelumJatuhTempo()`, dan `ubahTemplateMenunggak()`. Nama kos yang kosong tidak disimpan.
3. Nilai ini dipakai F-12 (`SiapkanPengingatWhatsApp`) dan Beranda (nama kos).

### 3.7 Layar Notifikasi

1. Lonceng di Beranda membuka `NotifikasiScreen` lewat rute `Screen.Notifikasi` (usulan T-07 di `docs/DECISIONS.md`).
2. `NotifikasiViewModel` memanggil `PeriksaDanKirimPengingat.daftarPengingat()`, yang mengembalikan tagihan menunggak dan yang akan jatuh tempo.
3. Daftar ini tidak bergantung pada saklar pengingat, sehingga isinya sama dengan angka badge lonceng (D-12). Saklar hanya mengatur notifikasi harian.
4. Jika data gagal dimuat, layar menampilkan pesan dan tombol Coba Lagi.

## 4. File dan Kelas

| File / Kelas | Tanggung Jawab |
|---|---|
| `PengaturanScreen.kt` | Menampilkan halaman pengaturan dan menerima interaksi pengguna. |
| `PengaturanViewModel.kt` | Mengelola state pengaturan dan meneruskan perubahan ke repository. |
| `PengaturanUiState` | Menyimpan data pengaturan dan status loading. |
| `Pengaturan.kt` | Model data preferensi aplikasi dan nilai default. |
| `TemaAplikasi` | Menentukan pilihan tema aplikasi. |
| `SettingsRepository.kt` | Kontrak untuk membaca dan memperbarui pengaturan. |
| `SettingsDataStore.kt` | Implementasi penyimpanan pengaturan menggunakan DataStore Preferences. |
| `FakeSettingsRepository.kt` | Implementasi repository berbasis memori untuk unit test dan preview Compose. |
| `JadwalPengingat` | Kontrak menjadwalkan, membatalkan, dan menjalankan pengingat. |
| `PenjadwalPengingat` | Implementasi `JadwalPengingat` memakai WorkManager. |
| `FakeJadwalPengingat` | Implementasi `JadwalPengingat` di memori untuk unit test. |
| `PengingatModule` | Binding Hilt `JadwalPengingat` ke `PenjadwalPengingat`. |
| `NotifikasiScreen.kt` | Menampilkan daftar tagihan yang perlu perhatian. |
| `NotifikasiViewModel.kt` | Memuat daftar pengingat ke `NotifikasiUiState`. |
| `PeriksaDanKirimPengingat.daftarPengingat()` | Menyaring tagihan menunggak dan akan jatuh tempo (kelas milik F-05). |

## 5. Bukti OOP dan Konsep Pemrograman

| Konsep | Implementasi |
|---|---|
| Encapsulation | `_uiState` bersifat private dan state dibuka melalui `asStateFlow()`. |
| Abstraction | `SettingsRepository` mendefinisikan kontrak penyimpanan pengaturan. |
| Interface | `SettingsDataStore` dan `FakeSettingsRepository` mengimplementasikan `SettingsRepository`; `PenjadwalPengingat` dan `FakeJadwalPengingat` mengimplementasikan `JadwalPengingat`. |
| Inheritance | `PengaturanViewModel` dan `NotifikasiViewModel` mewarisi `BaseViewModel` untuk memakai `launchSafely()` dan `kirimEvent()`. |
| Dependency Injection | `PengaturanViewModel` menerima dependency melalui constructor injection dengan Hilt. |
| MVVM | `PengaturanScreen` menangani tampilan, sedangkan `PengaturanViewModel` mengelola state dan logika pengaturan. |
| StateFlow | `PengaturanUiState` disalurkan melalui `StateFlow` agar UI dapat mengamati perubahan. |
| Coroutine | `launchSafely` digunakan untuk menjalankan operasi repository secara asynchronous. |
| DataStore | `SettingsDataStore` menyimpan preferensi secara lokal menggunakan DataStore Preferences. |
| Unidirectional Data Flow | UI mengirim aksi ke ViewModel dan menerima perubahan state dari ViewModel. |
| Navigation Compose | Halaman Pengaturan menggunakan route `Screen.Pengaturan`, dan layar Notifikasi menggunakan route `Screen.Notifikasi`. |

## 6. Coverage Checklist

| Komponen | Status | Bukti |
|---|---|---|
| Halaman Pengaturan | ✓ | `PengaturanScreen.kt` |
| Pengaturan tanggal jatuh tempo default | ✓ | `ubahJatuhTempoDefault()` |
| Validasi tanggal 1–28 | ✓ | Pemeriksaan nilai pada ViewModel |
| Switch pengingat | ✓ | `ubahPengingatAktif()` |
| Pengaturan hari sebelum jatuh tempo | ✓ | `ubahHariSebelum()` |
| Pengaturan jam notifikasi | ✓ | `ubahJamNotifikasi()` |
| Pilihan tema terang, gelap, dan ikuti sistem | ✓ | `ubahTema()` |
| Penyimpanan preferensi lokal | ✓ | `SettingsDataStore.kt` |
| Penjadwalan pengingat | ✓ | `PenjadwalPengingat` |
| Nama kos dan template WhatsApp | ✓ | `ubahNamaKos()`, `ubahTemplateSebelumJatuhTempo()`, `ubahTemplateMenunggak()` |
| Backup / Restore JSON | ✓ | `BackupCard` (F-10) |
| Layar Notifikasi | ✓ | `NotifikasiScreen.kt`, `NotifikasiViewModel.kt` |
| Informasi aplikasi | ✓ | Nama, versi, dan deskripsi aplikasi |
| Fake repository | ✓ | `FakeSettingsRepository.kt` |

## 7. Aturan Bisnis dan Validasi

| ID | Aturan / Validasi | Implementasi |
|---|---|---|
| BR-08 | Tanggal jatuh tempo default harus berada pada rentang 1–28. | `ubahJatuhTempoDefault()` hanya menyimpan nilai dalam rentang 1–28. |
| BR-08 | Perubahan tanggal default tidak mengubah penghuni dan tagihan yang sudah ada. | Pengaturan disimpan sebagai preferensi default; penerapannya pada data penghuni mengikuti proses check-in. |
| BR-09 | Pengingat hanya diberikan untuk tagihan belum lunas yang mendekati atau melewati jatuh tempo. | Pemeriksaan tagihan dilakukan oleh proses pengingat. |
| F-08 | Pengguna dapat mengaktifkan atau menonaktifkan pengingat. | Switch memanggil `ubahPengingatAktif()`. |
| F-08 | Jumlah hari sebelum jatuh tempo tidak boleh negatif. | `ubahHariSebelum()` menerima nilai mulai dari 0. |
| F-08 | Jam notifikasi menggunakan format waktu yang valid. | Input jam diproses menggunakan `LocalTime.parse()`. |
| F-08 | Preferensi disimpan secara lokal. | `SettingsDataStore` menggunakan DataStore Preferences. |

## 8. Pengujian

### 8.1 Pengujian Otomatis

`FakeSettingsRepository` disediakan sebagai implementasi repository berbasis memori untuk mendukung unit test dan preview Compose.

| Kelas test | Yang diuji |
|---|---|
| `PengaturanViewModelTest` | Rentang jatuh tempo 1–28, hari sebelum tidak negatif, jadwal ulang dan pembatalan pengingat, penyimpanan tema, nama kos, dan template, serta uji pengingat. |
| `NotifikasiViewModelTest` | Tagihan tetap tampil saat pengingat dimatikan, daftar kosong, dan keadaan gagal memuat. |
| `PeriksaDanKirimPengingatTest` | `daftarPengingat()` tidak bergantung pada saklar pengingat. |

Jalankan dengan `./gradlew testDebugUnitTest`.

### 8.2 Pengujian Manual

| No. | Skenario | Hasil yang Diharapkan | Status |
|---|---|---|---|
| 1 | Membuka halaman Pengaturan | Halaman menampilkan kartu pengaturan tagihan, tampilan, pesan WhatsApp, manajemen data lokal, dan informasi aplikasi. | Berhasil |
| 2 | Memilih Mode Gelap | Tampilan aplikasi berubah menjadi gelap. | Berhasil |
| 3 | Memilih Mode Terang | Tampilan aplikasi berubah menjadi terang. | Berhasil |
| 4 | Mengubah tanggal jatuh tempo default | Nilai yang valid dapat disimpan. | Belum diverifikasi |
| 5 | Mengubah jumlah hari sebelum jatuh tempo | Nilai yang valid dapat disimpan. | Belum diverifikasi |
| 6 | Mengubah jam notifikasi | Jam dengan format valid dapat disimpan. | Belum diverifikasi |
| 7 | Mengaktifkan dan menonaktifkan pengingat | Status pengingat berubah dan penjadwalan diperbarui. | Belum diverifikasi |
| 8 | Mencadangkan dan memulihkan data dari kartu Manajemen Data Lokal | Proses berjalan dan pesan hasilnya tampil. | Belum diverifikasi |
| 9 | Memilih Ikuti Sistem | Tema mengikuti tema ponsel. | Belum diverifikasi |
| 10 | Mengubah nama kos dan template pesan | Nilai baru dipakai di pratinjau pesan WhatsApp. | Belum diverifikasi |
| 11 | Mengetuk lonceng saat pengingat dimatikan | Layar Notifikasi menampilkan tagihan sejumlah angka badge. | Belum diverifikasi |

## 9. Tangkapan Layar

belum ada

## 10. Batasan dan Catatan

1. Pengaturan disimpan secara lokal menggunakan DataStore Preferences, bukan Room.
2. Tanggal jatuh tempo default dibatasi pada tanggal 1–28.
3. Daftar placeholder dan tombol kembalikan template ke bawaan (D-04) belum tersedia.
4. Nilai yang tidak valid (misalnya jatuh tempo 30) tidak disimpan, tetapi belum ada pesan galat.
5. Ukuran dan sebagian teks di `PengaturanScreen` dan `NotifikasiScreen` masih ditulis langsung, belum memakai token `Dimens` dan `strings.xml`.
6. Ekspor laporan CSV tersedia melalui menu Laporan.
7. Tujuan lonceng (layar Notifikasi) masih menunggu konfirmasi tim (T-07).
