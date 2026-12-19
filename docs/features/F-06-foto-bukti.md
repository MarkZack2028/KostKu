# F-06: Foto Bukti Pembayaran

| | |
|---|---|
| Pemilik | Annisa Ramadhani |
| Branch / PR | `feature/F-06-foto-bukti` (commit `abd184c`, `9a72cea`, `c936199`) / (tautan PR menyusul) |
| Status | Selesai (uji manual di ponsel belum dijalankan) |
| Tanggal selesai | 2026-12-19 |

## 1. Ringkasan

Saat mencatat pembayaran, pemilik kos bisa melampirkan foto bukti (opsional). Ada dua cara: mengambil foto dengan kamera, atau memilih gambar yang sudah ada di ponsel, misalnya screenshot bukti transfer dari m-banking. Gambar disimpan di penyimpanan internal aplikasi, jadi tetap ada saat offline. Foto bisa dilihat lagi di layar Detail Pembayaran (ketuk untuk memperbesar). Kalau berkasnya hilang dari ponsel, layar menampilkan pesan, bukan crash.

## 2. Referensi PRD

| Jenis | ID |
|---|---|
| Fitur | F-06 |
| User story | US-09 |
| Kebutuhan fungsional | FR-13 (mengambil foto bukti), FR-14 (menampilkan foto bukti) |
| Aturan bisnis | BR-10 (foto bukti opsional) |
| Skenario yang sudah diuji | SC-04 (otomatis; uji manual belum) |
| Use case | UC-10 (mengambil foto bukti), UC-11 (melihat riwayat dan bukti pembayaran, alur alternatif E1: berkas hilang) |
| Keputusan | T-05 (boleh dari kamera atau dari gambar di ponsel) |

## 3. Cara kerja

Mengambil foto dengan kamera:

1. Pengguna mengetuk "Ambil Foto Bukti" di `CatatPembayaranScreen`. `mintaAmbilFoto()` memeriksa izin `CAMERA`; kalau belum ada, izin diminta lewat `launcherIzinKamera`.
2. `bukaKamera()` meminta path baru ke `CatatPembayaranViewModel.buatPathFotoBaru()`, membuat URI lewat `FileProvider`, lalu membuka kamera dengan `ActivityResultContracts.TakePicture`.
3. Kalau foto berhasil diambil, `ubahFotoPath(path)` menyimpan path-nya di `CatatPembayaranUiState.fotoPath`. Kalau dibatalkan, `hapusBerkasSementara(path)` membuang berkas kosongnya.

Memilih gambar dari ponsel:

1. Pengguna mengetuk "Pilih dari Galeri". Layar membuka Photo Picker bawaan Android lewat `launcherGaleri` (`ActivityResultContracts.PickVisualMedia`, hanya gambar). Photo Picker tidak membutuhkan izin baca penyimpanan.
2. Gambar yang dipilih diteruskan ke `CatatPembayaranViewModel.pilihFotoDariGaleri(buka)`. Fungsi ini memanggil `PenyimpananFotoBukti.salinDariStream`, yang menyalin gambar ke `filesDir/bukti_pembayaran/` di thread IO. Gambar disalin karena akses ke gambar di galeri hanya sementara.
3. Kalau berhasil, path salinan dipakai lewat `ubahFotoPath(path)`, sama seperti foto kamera. Kalau gambar kosong atau tidak bisa dibuka, `fotoPath` tidak berubah dan snackbar menampilkan pesan.

Menyimpan dan melihat:

1. `simpan()` meneruskan `fotoPath` ke use case `CatatPembayaran`, yang merapikannya lewat `normalisasiFotoPath` (kosong menjadi null, BR-10) dan menyimpannya di `Pembayaran.fotoPath`.
2. Dari Detail Penghuni, mengetuk satu pembayaran di riwayat membuka `DetailPembayaranScreen` (rute `Screen.DetailPembayaran`, argumen `pembayaranId`). `DetailPembayaranViewModel` menghitung `StatusFotoBukti` (`TIDAK_ADA`, `TERSEDIA`, `BERKAS_HILANG`) dengan memanggil `PenyimpananFotoBukti.fileAda`, lalu `FotoBuktiLokal` menampilkan gambarnya.

## 4. File dan kelas

| File | Kelas / fungsi | Peran |
|---|---|---|
| `ui/pembayaran/CatatPembayaranScreen.kt` | `CatatPembayaranScreen` (`mintaAmbilFoto`, `bukaKamera`, `launcherGaleri`), `IsiFormPembayaran` | Tombol Ambil Foto, Pilih dari Galeri, Hapus Foto, dan pratinjau |
| `ui/pembayaran/CatatPembayaranViewModel.kt` | `buatPathFotoBaru`, `ubahFotoPath`, `hapusBerkasSementara`, `hapusFoto`, `pilihFotoDariGaleri` | Mengelola foto sementara sebelum pembayaran disimpan |
| `ui/pembayaran/DetailPembayaranScreen.kt` | `DetailPembayaranScreen`, `DetailPembayaranContent` | Layar 11: detail pembayaran dan foto bukti |
| `ui/pembayaran/DetailPembayaranViewModel.kt` | `DetailPembayaranViewModel`, `DetailPembayaranUiState`, `StatusFotoBukti`, `AlokasiItemUi` | Data detail dan status berkas foto |
| `ui/pembayaran/PembayaranComponents.kt` | `FotoBuktiLokal` | Memuat gambar dari path dengan `BitmapFactory` (diperkecil bila besar) |
| `domain/repository/PenyimpananFotoBukti.kt` | `PenyimpananFotoBukti` (interface) | Kontrak penyimpanan berkas foto, murni Kotlin |
| `data/local/PenyimpananFotoBuktiAndroid.kt` | `PenyimpananFotoBuktiAndroid` | Berkas sungguhan di `filesDir/bukti_pembayaran/` |
| `data/fake/FakePenyimpananFotoBukti.kt` | `FakePenyimpananFotoBukti` | Versi memori untuk unit test |
| `domain/usecase/CatatPembayaran.kt` | `CatatPembayaran.normalisasiFotoPath` | Merapikan `fotoPath` sebelum disimpan |
| `domain/repository/PembayaranRepository.kt`, `data/repository/PembayaranRepositoryImpl.kt`, `data/local/dao/PembayaranDao.kt` | `observePembayaranById`, `PembayaranDao.observeById` | Membaca satu pembayaran untuk layar detail |
| `di/RepositoryModule.kt` | `bindPenyimpananFotoBukti` | Hilt memasang `PenyimpananFotoBuktiAndroid` |
| `res/xml/file_paths.xml`, `AndroidManifest.xml` | `FileProvider`, izin `CAMERA`, `uses-feature camera required=false` | Berbagi berkas ke aplikasi kamera secara aman |
| `ui/navigation/Screen.kt`, `ui/navigation/KostKuNavHost.kt` | `Screen.DetailPembayaran` | Rute layar detail pembayaran |
| `ui/penghuni/DetailPenghuniScreen.kt` | `onPilihPembayaran` | Riwayat pembayaran bisa diketuk |
| `ui/theme/Dimens.kt` | `TinggiPratinjauFoto`, `TinggiMaksFotoDetail` | Token ukuran pratinjau foto |

## 5. Bukti OOP (Tabel 3)

| Konsep | Kelas / file | Alasan satu kalimat |
|---|---|---|
| Interface / abstract class | `PenyimpananFotoBukti` (`domain/repository/PenyimpananFotoBukti.kt`) | ViewModel hanya bergantung pada kontrak penyimpanan foto, bukan pada `File` atau `Context` Android. |
| Implementasi #1 | `PenyimpananFotoBuktiAndroid` (`data/local/PenyimpananFotoBuktiAndroid.kt`) | Menyimpan berkas gambar sungguhan di penyimpanan internal aplikasi. |
| Implementasi #2 | `FakePenyimpananFotoBukti` (`data/fake/FakePenyimpananFotoBukti.kt`) | Mencatat path di memori supaya `CatatPembayaranViewModelTest` dan `DetailPembayaranViewModelTest` berjalan tanpa Android. |
| Pewarisan (base → subclass) | `BaseViewModel` → `CatatPembayaranViewModel`, `DetailPembayaranViewModel` | Penanganan galat coroutine (`launchSafely`) dan kanal `UiEvent` dipakai bersama. |
| Visibility | `CatatPembayaranViewModel._uiState` dan `DetailPembayaranViewModel._uiState` (private); `PenyimpananFotoBuktiAndroid.folder` dan `NAMA_FOLDER` (private) | Detail penyimpanan dan state yang bisa diubah tidak terlihat dari luar. |
| Null safety | `Pembayaran.fotoPath: String?`; `CatatPembayaran.normalisasiFotoPath` (`?.trim()?.ifEmpty { null }`); `PenyimpananFotoBuktiAndroid.hapus` (`takeIf`, `?.delete()`); `pilihFotoDariGaleri` (`stream?.let`); `salinDariStream` mengembalikan `String?` | Foto memang opsional (BR-10), dan tidak ada `!!`. |

## 6. Coverage Checklist (Tabel 4)

| # | Topik | Di mana (kelas / file / fungsi) |
|---|---|---|
| 4 | Lambda, higher-order | `CatatPembayaranViewModel.pilihFotoDariGaleri(buka: () -> InputStream?)` menerima fungsi pembuka gambar sebagai parameter |
| 5 | Compose basics | `CatatPembayaranScreen.IsiFormPembayaran` (`OutlinedButton`, `onClick`) |
| 7 | State | `CatatPembayaranScreen` (`rememberSaveable { mutableStateOf<String?>(null) }` untuk `pathSementara`) |
| 12 | Navigation | `Screen.DetailPembayaran` dengan argumen `pembayaranId` di `KostKuNavHost.kt` |
| 13 | Coroutines | `PenyimpananFotoBuktiAndroid.salinDariStream` (`suspend`, `withContext(Dispatchers.IO)`, `try/catch`); `FotoBuktiLokal` (`produceState`, `withContext`) |
| 15 | Repository / kontrak data | `PenyimpananFotoBukti` dengan dua implementasi; `PembayaranRepository.observePembayaranById` |
| 18 | Device feature: permission + kamera/media | `AndroidManifest.xml` (izin `CAMERA`), `CatatPembayaranScreen.mintaAmbilFoto` (`RequestPermission`), `TakePicture` + `FileProvider`, `PickVisualMedia` untuk gambar dari ponsel |
| 20 | Automated test | Lihat bagian 8 |

## 7. Aturan bisnis dan validasi

- **BR-10 (foto opsional)**: `CatatPembayaran.normalisasiFotoPath` mengubah path kosong menjadi null, dan pembayaran tanpa foto tetap tersimpan (tes `BR-10 pembayaran tanpa foto bukti tetap tersimpan dengan fotoPath null`).
- **UC-11 E1 (berkas hilang)**: `DetailPembayaranViewModel` menandai `BERKAS_HILANG`, dan layar menampilkan teks `berkas_foto_hilang` tanpa crash.
- **Foto yang dibatalkan atau diganti tidak menumpuk**: `ubahFotoPath` menghapus berkas lama yang belum tersimpan, dan `hapusBerkasSementara` membuang berkas kamera yang dibatalkan.
- **Gambar galeri kosong atau tidak bisa dibuka**: `salinDariStream` mengembalikan null dan membersihkan berkas setengah jadi; ViewModel menampilkan pesan.

## 8. Pengujian

**Otomatis**

| Tes | File | Yang diuji |
|---|---|---|
| `SC-04 pembayaran dengan fotoPath menyimpan path foto bukti`, `BR-10 pembayaran tanpa foto bukti tetap tersimpan dengan fotoPath null` | `domain/usecase/CatatPembayaranTest.kt` | Use case menyimpan atau mengosongkan `fotoPath` |
| `SC-04 foto bukti yang diambil ikut tersimpan saat simpan`, `F-06 hapusFoto mengosongkan fotoPath dan menghapus berkas sementara` | `ui/pembayaran/CatatPembayaranViewModelTest.kt` | Alur kamera di ViewModel |
| `F-06 gambar valid dari galeri mengisi fotoPath dan ikut tersimpan saat simpan`, `F-06 gambar kosong dari galeri membiarkan fotoPath null dan mengirim pesan`, `F-06 buka stream null membiarkan fotoPath null dan mengirim pesan`, `F-06 memilih gambar dari galeri setelah foto kamera menghapus berkas lama` | `ui/pembayaran/CatatPembayaranViewModelTest.kt` | Alur galeri |
| `SC-04 detail pembayaran menampilkan data pembayaran alokasi dan foto tersedia`, `BR-10 detail pembayaran tanpa foto menandai tidak ada foto bukti`, `UC-11 E1 detail pembayaran menandai berkas hilang jika file foto tidak ada`, `pembayaran tidak ditemukan menghasilkan pembayaran null` | `ui/pembayaran/DetailPembayaranViewModelTest.kt` | Status foto di layar detail |

Hasil per 2026-12-19: `./gradlew assembleDebug` berhasil dan `./gradlew testDebugUnitTest` lulus, 137 tes di seluruh proyek, 0 gagal.

**Manual** (belum dijalankan di ponsel)

| Skenario | Langkah | Hasil yang diharapkan | Lulus? |
|---|---|---|---|
| SC-04 (kamera) | Catat pembayaran, ketuk Ambil Foto Bukti, izinkan kamera, ambil foto, simpan | Foto tampil di pratinjau dan di Detail Pembayaran | ☐ |
| Galeri | Simpan satu screenshot di galeri. Catat pembayaran, ketuk Pilih dari Galeri, pilih screenshot, simpan | Screenshot tampil di pratinjau dan di Detail Pembayaran, tanpa diminta izin penyimpanan | ☐ |
| Galeri | Setelah memilih screenshot, hapus screenshot aslinya dari galeri, lalu buka Detail Pembayaran | Foto tetap tampil karena sudah disalin ke penyimpanan aplikasi | ☐ |
| BR-10 | Catat pembayaran tanpa foto | Tersimpan, Detail Pembayaran menampilkan "Tidak ada foto bukti" | ☐ |
| Izin ditolak | Tolak izin kamera | Muncul pesan, pembayaran tetap bisa disimpan tanpa foto | ☐ |

## 9. Tangkapan layar

Belum ada.

## 10. Batasan dan catatan

- Gambar dari galeri disalin utuh tanpa dikompresi, jadi screenshot beresolusi tinggi memakai ruang penyimpanan lebih besar.
- Berkas selalu bernama `bukti_<waktu>.jpg` walau isinya PNG (screenshot). Ini aman karena `FotoBuktiLokal` membaca isi berkas lewat `BitmapFactory`, bukan lewat ekstensi.
- Backup F-10 hanya mencadangkan `fotoPath` (teks), bukan berkas gambarnya. Setelah restore di ponsel lain, foto tampil sebagai "berkas hilang" (UC-11 E1).
- Pilihan gambar dari galeri memperluas FR-13 yang hanya menyebut kamera. Keputusannya dicatat sebagai T-05 di `docs/DECISIONS.md`.
- Dokumen ini dan laporan requirement F-06 disusun oleh Niko Aditya Alansyah dari kode di branch, karena agen Annisa kehabisan batas pemakaian.
