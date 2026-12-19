# Bukti Requirement: F-06 Foto Bukti Pembayaran

- Tanggal: 2026-12-19
- Pengerja: Annisa Ramadhani (git: anniseraa). Laporan ini disusun oleh Niko Aditya Alansyah dari kode di branch.
- Branch/commit: `feature/F-06-foto-bukti`, commit `abd184c` (foto kamera dan layar detail), `9a72cea` (pilih dari galeri), `c936199` (merge `main`)
- FR/BR/SC terkait: FR-13, FR-14, BR-10, US-09, SC-04, UC-10, UC-11 (alur E1: berkas hilang); keputusan T-05

## Ringkasan fitur
F-06 menambah foto bukti pada pembayaran. Pemilik kos bisa mengambil foto dengan kamera atau memilih gambar dari ponsel (misalnya screenshot bukti transfer), lalu melihatnya lagi di layar Detail Pembayaran. Gambar disalin ke penyimpanan internal aplikasi, dan path-nya disimpan di `Pembayaran.fotoPath` yang boleh kosong (BR-10).

## Kontribusi ke 2.1 OOP
| Konsep | Ada di fitur ini? | Class / file | Alasan satu kalimat |
|---|---|---|---|
| Interface / abstract class | Ya | `PenyimpananFotoBukti` (`domain/repository/PenyimpananFotoBukti.kt`) | ViewModel bergantung pada kontrak penyimpanan foto, bukan pada `File` atau `Context` Android. |
| Implementasi konkret | Ya | `PenyimpananFotoBuktiAndroid` (`data/local/PenyimpananFotoBuktiAndroid.kt`) dan `FakePenyimpananFotoBukti` (`data/fake/FakePenyimpananFotoBukti.kt`) | Satu untuk aplikasi (berkas sungguhan), satu untuk unit test (daftar path di memori). |
| Inheritance (base → subclass) | Ya | `BaseViewModel` (`ui/base/BaseViewModel.kt`) → `CatatPembayaranViewModel`, `DetailPembayaranViewModel` (`ui/pembayaran/`) | Penanganan galat coroutine `launchSafely` dan kanal `UiEvent` dipakai bersama. |
| Visibility modifier | Ya | `DetailPembayaranViewModel._uiState` dan `CatatPembayaranViewModel._uiState` (`private`); `PenyimpananFotoBuktiAndroid.folder` dan `NAMA_FOLDER` (`private`) | State yang bisa diubah dan detail folder penyimpanan tidak terlihat dari luar. |
| Null safety | Ya | `Pembayaran.fotoPath: String?`; `CatatPembayaran.normalisasiFotoPath`; `PenyimpananFotoBuktiAndroid.hapus`; `CatatPembayaranViewModel.pilihFotoDariGaleri`; `DetailPembayaranViewModel` (`when (val path = pembayaran?.fotoPath)`) | Foto memang opsional dan berkas bisa hilang, jadi kasus kosong ditangani tanpa `!!`. |

### Interface / abstract class dan implementasi konkret
- Potongan kode (`domain/repository/PenyimpananFotoBukti.kt` dan `data/fake/FakePenyimpananFotoBukti.kt`):
  ```kotlin
  interface PenyimpananFotoBukti {
      fun buatPathBaru(): String
      suspend fun salinDariStream(masukan: InputStream): String?
      fun fileAda(path: String): Boolean
      fun hapus(path: String)
  }

  override suspend fun salinDariStream(masukan: InputStream): String? {
      val isi = masukan.use { it.readBytes() }
      return if (isi.isEmpty()) null else buatPathBaru()
  }
  ```
- Cara menjelaskan: Interface ini daftar tugas untuk menyimpan foto bukti, tanpa menyebut caranya. `PenyimpananFotoBuktiAndroid` benar-benar menulis berkas ke penyimpanan HP, sedangkan `FakePenyimpananFotoBukti` hanya mencatat path di memori supaya unit test jalan cepat tanpa Android. Hilt memasang versi aslinya lewat `RepositoryModule.bindPenyimpananFotoBukti`.

### Inheritance
- Potongan kode (`ui/pembayaran/DetailPembayaranViewModel.kt`):
  ```kotlin
  @HiltViewModel
  class DetailPembayaranViewModel @Inject constructor(
      savedStateHandle: SavedStateHandle,
      pembayaranRepository: PembayaranRepository,
      tagihanRepository: TagihanRepository,
      private val penyimpananFotoBukti: PenyimpananFotoBukti,
  ) : BaseViewModel() {
  ```
- Cara menjelaskan: Semua ViewModel butuh cara yang sama untuk menangkap galat dan mengirim pesan ke layar. Itu ditulis sekali di `BaseViewModel`, jadi dua ViewModel F-06 tinggal mewarisinya dan memakai `launchSafely`, tanpa menulis `try/catch` sendiri.

### Visibility modifier
- Potongan kode (`ui/pembayaran/DetailPembayaranViewModel.kt`):
  ```kotlin
  private val _uiState = MutableStateFlow(DetailPembayaranUiState())
  val uiState: StateFlow<DetailPembayaranUiState> = _uiState.asStateFlow()
  ```
- Cara menjelaskan: State yang bisa diubah dibuat `private`, jadi hanya ViewModel yang boleh mengubahnya. Layar hanya menerima `StateFlow` yang bisa dibaca, sehingga alur data tetap satu arah.

### Null safety
- Potongan kode (`domain/usecase/CatatPembayaran.kt` dan `ui/pembayaran/CatatPembayaranViewModel.kt`):
  ```kotlin
  fun normalisasiFotoPath(fotoPath: String?): String? = fotoPath?.trim()?.ifEmpty { null }

  val stream = buka()
  val path = stream?.let { penyimpananFotoBukti.salinDariStream(it) }
  if (path != null) {
      ubahFotoPath(path)
  } else {
      kirimEvent(UiEvent.TampilkanPesan(PESAN_GAMBAR_TIDAK_VALID))
  }
  ```
- Cara menjelaskan: Foto bukti itu opsional, jadi `fotoPath` boleh null, dan path kosong juga diubah menjadi null. Saat memilih gambar dari galeri, stream bisa gagal dibuka. Kasus itu ditangani dengan `?.let` lalu cabang `else` yang menampilkan pesan, bukan memaksa dengan `!!`.

## Kontribusi ke 2.2 Coverage Checklist
| No | Topik | Class / file / fungsi di fitur ini | Cara menjelaskan |
|---|---|---|---|
| 4 | Lambda, higher-order | `ui/pembayaran/CatatPembayaranViewModel.kt — pilihFotoDariGaleri(buka: () -> InputStream?)` | Fungsi menerima blok kode pembuka gambar sebagai parameter, jadi ViewModel tidak perlu tahu cara membuka gambar di Android. |
| 5 | Compose basics | `ui/pembayaran/CatatPembayaranScreen.kt — IsiFormPembayaran` (`OutlinedButton`, `onClick`) | Tiga tombol: ambil foto, pilih dari galeri, hapus foto. Tiap tombol hanya memanggil lambda. |
| 7 | State | `CatatPembayaranScreen` (`rememberSaveable { mutableStateOf<String?>(null) }` untuk `pathSementara`) | Path berkas yang sedang diisi kamera disimpan dengan `rememberSaveable`, jadi tidak hilang saat layar diputar. |
| 12 | Navigation Compose | `ui/navigation/Screen.kt — Screen.DetailPembayaran`; `KostKuNavHost.kt` (argumen `pembayaranId`, `NavType.LongType`) | Mengetuk satu pembayaran di riwayat membuka layar detail dengan membawa id pembayaran. |
| 13 | Coroutines | `data/local/PenyimpananFotoBuktiAndroid.kt — salinDariStream` (`suspend`, `withContext(Dispatchers.IO)`, `try/catch IOException`); `ui/pembayaran/PembayaranComponents.kt — FotoBuktiLokal` (`produceState`, `withContext`) | Menyalin dan membaca gambar dikerjakan di thread IO supaya layar tidak membeku. |
| 15 | Repository Pattern | `PenyimpananFotoBukti` dan dua implementasinya; `PembayaranRepository.observePembayaranById` | ViewModel meminta lewat kontrak, bukan langsung ke berkas atau database. |
| 18 | Device feature: permission + camera/media | `AndroidManifest.xml` (`CAMERA`, `uses-feature camera required=false`, `FileProvider`); `CatatPembayaranScreen.mintaAmbilFoto` (`RequestPermission`), `bukaKamera` (`TakePicture`), `launcherGaleri` (`PickVisualMedia`) | Kamera memerlukan izin runtime yang diminta saat dipakai. Pilih dari galeri memakai Photo Picker bawaan Android yang tidak memerlukan izin. |
| 20 | Automated test | `CatatPembayaranViewModelTest` (13 tes, 4 untuk galeri), `DetailPembayaranViewModelTest` (4), `CatatPembayaranTest` (15, 2 untuk `fotoPath`) | Alur kamera, galeri, status berkas hilang, dan BR-10 diuji tanpa Android. |

## Persiapan tanya jawab
1. **Kenapa gambar dari galeri disalin, tidak cukup menyimpan alamatnya?** Izin akses ke gambar di galeri hanya sementara. Kalau hanya alamatnya yang disimpan, foto bisa tidak terbaca di lain waktu. Salinan di penyimpanan aplikasi selalu ada, bahkan saat offline.
2. **Kenapa Photo Picker, bukan izin baca penyimpanan?** Photo Picker bawaan Android tidak butuh izin dan hanya memberi akses ke gambar yang dipilih pengguna. Itu lebih aman dan lebih sedikit izin yang harus diminta.
3. **Apa yang terjadi kalau berkas foto hilang?** `DetailPembayaranViewModel` menandai `StatusFotoBukti.BERKAS_HILANG`, dan layar menampilkan teks pemberitahuan. Aplikasi tidak crash (UC-11 E1), dan ada tesnya.
4. **Apakah pembayaran wajib punya foto?** Tidak. BR-10 menyatakan foto opsional. `normalisasiFotoPath` mengubah path kosong jadi null, dan pembayaran tanpa foto tetap tersimpan.
5. **Kenapa ada interface `PenyimpananFotoBukti` dengan dua implementasi?** Versi asli menulis berkas, sedangkan versi fake hanya mencatat path di memori. Dengan begitu logika ViewModel bisa dites cepat tanpa emulator.
6. **Bagaimana kalau pengguna membatalkan kamera atau mengganti foto?** `hapusBerkasSementara` membuang berkas kosong dari kamera yang dibatalkan, dan `ubahFotoPath` menghapus berkas lama yang belum tersimpan, jadi berkas tidak menumpuk.

## Hasil verifikasi
| Perintah | Hasil |
|---|---|
| ./gradlew assembleDebug | BUILD SUCCESSFUL |
| ./gradlew testDebugUnitTest | BUILD SUCCESSFUL, 137 tes seluruh proyek, 0 gagal, per 2026-12-19 |

Uji manual di ponsel (kamera, pilih dari galeri, berkas hilang) belum dijalankan.

## Temuan
- `!!` di kode: tidak ada di `app/src/main`.
- State yang tidak private: tidak ada. Semua `MutableStateFlow` bersifat `private`.
- Catatan: Backup F-10 hanya mencadangkan `fotoPath`, bukan berkas gambarnya. Setelah restore di ponsel lain, foto tampil sebagai "berkas hilang".
