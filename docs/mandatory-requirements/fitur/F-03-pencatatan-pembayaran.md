# Bukti Requirement: F-03 Pencatatan Pembayaran

- Tanggal: 2026-12-17
- Pengerja: Dzakki Naufal Hanif
- Branch/commit: `feature/F-03-pembayaran`, commit `f0fcdf5 feat(F-03): catat pembayaran dengan alokasi multi-tagihan`, masuk `main` lewat PR #8 (`32e7154`)
- FR/BR/SC terkait: FR-09, FR-10, FR-12, FR-28, FR-30, FR-31; BR-05, BR-13 (BR-04 untuk penghuni check-out); SC-04, SC-05, SC-06, SC-07; UC-09, UC-11 (riwayat); keputusan Q-02, Q-03, D-09

## Ringkasan fitur
Dari Detail Penghuni, pemilik menekan "Catat Pembayaran", memilih satu atau beberapa tagihan yang belum lunas, lalu mengisi nominal, tanggal bayar, dan metode (tunai atau transfer). Satu pembayaran untuk beberapa tagihan disimpan sebagai satu `Pembayaran` dengan satu `AlokasiPembayaran` per tagihan, dibagi mulai dari periode tertua. Nominal harus lebih dari nol dan tidak boleh melebihi total sisa tagihan yang dipilih. Setelah tersimpan, sisa dan status tagihan berubah sendiri di semua layar, dan riwayat pembayaran tampil di Detail Penghuni.

## Kontribusi ke 2.1 OOP
| Konsep | Ada di fitur ini? | Class / file | Alasan satu kalimat |
|---|---|---|---|
| Interface / abstract class | Ya (memakai) | `PembayaranRepository` (`domain/repository/`), juga `TagihanRepository` dan `TransactionRunner` | Use case hanya bergantung pada kontrak data, bukan pada Room. |
| Implementasi konkret | Ya (memakai) | `PembayaranRepositoryImpl` (`data/repository/`) dan `FakePembayaranRepository` (`data/fake/`) | Kode use case yang sama berjalan dengan Room di aplikasi dan dengan data di memori di unit test. |
| Inheritance (base → subclass) | Ya | `BaseViewModel` → `CatatPembayaranViewModel` (`ui/pembayaran/`) | Penanganan galat coroutine dan kanal event cukup ditulis sekali di induk. |
| Visibility modifier | Ya | `CatatPembayaranViewModel` (`private val _uiState`, `private var pilihanAwalSudahDiisi`, `private fun muatData`, `private companion object`), `IsiFormPembayaran` dan `BarisTagihanPilihan` (`private @Composable`) | Layar hanya bisa membaca state dan meminta perubahan lewat fungsi publik. |
| Null safety | Ya | `CatatPembayaran.invoke` (`requireNotNull(nominal) { ... }`, `requireNotNull(tanggalBayar) { ... }`), `CatatPembayaran.validasi` (parameter `Long?` dan `LocalDate?`), `CatatPembayaranViewModel` (`toLongOrNull()`, `?.let`) | Nominal dan tanggal memang bisa kosong, ditolak lebih dulu oleh `validasi`, lalu `requireNotNull` menjelaskan asumsinya tanpa `!!`. |

Tambahan: `HasilCatatPembayaran` adalah **sealed interface** dengan `Berhasil` dan `Gagal`, dan `GalatPembayaran` adalah enum alasan penolakan.

### Interface / abstract class dan implementasi konkret
- Potongan kode (`domain/usecase/CatatPembayaran.kt`):
  ```kotlin
  class CatatPembayaran @Inject constructor(
      private val tagihanRepository: TagihanRepository,
      private val pembayaranRepository: PembayaranRepository,
      private val transactionRunner: TransactionRunner,
  ) {
  ```
- Cara menjelaskan: Use case pembayaran hanya mengenal interface repository. Di aplikasi, Hilt memberikan `PembayaranRepositoryImpl` yang memakai Room. Di `CatatPembayaranTest`, kami memberikan `FakePembayaranRepository` yang menyimpan data di memori. Karena itu aturan seperti "nominal tidak boleh melebihi sisa" dan "pembayaran dibagi dari periode tertua" dites cepat tanpa emulator.

### Inheritance
- Potongan kode (`ui/pembayaran/CatatPembayaranViewModel.kt`):
  ```kotlin
  @HiltViewModel
  class CatatPembayaranViewModel @Inject constructor(
      savedStateHandle: SavedStateHandle,
      penghuniRepository: PenghuniRepository,
      tagihanRepository: TagihanRepository,
      pembayaranRepository: PembayaranRepository,
      penyediaTanggal: PenyediaTanggal,
      private val catatPembayaran: CatatPembayaran,
  ) : BaseViewModel() {
  ```
- Cara menjelaskan: Semua ViewModel di aplikasi ini turunan `BaseViewModel`. Induknya menyediakan `launchSafely`, yaitu `try/catch` coroutine yang mengubah galat menjadi pesan di layar, dan kanal `UiEvent`. `CatatPembayaranViewModel` memakainya saat menyimpan, jadi tidak menulis ulang penanganan galat.

### Visibility modifier
- Potongan kode (`ui/pembayaran/CatatPembayaranViewModel.kt`):
  ```kotlin
  private val _uiState = MutableStateFlow(CatatPembayaranUiState(tanggalBayar = penyediaTanggal.hariIni()))
  val uiState: StateFlow<CatatPembayaranUiState> = _uiState.asStateFlow()

  /** Tagihan tertua dipilih otomatis hanya pada pemuatan pertama, supaya pilihan pengguna tidak tertimpa. */
  private var pilihanAwalSudahDiisi = false
  ```
- Cara menjelaskan: State yang bisa diubah kami buat `private`, dan ke luar hanya diberikan `StateFlow` yang tidak bisa diubah. Layar tidak bisa memalsukan state. Ia hanya memanggil fungsi seperti `pilihTagihan()`, `ubahNominal()`, dan `simpan()`, sehingga alurnya satu arah.

### Null safety
- Potongan kode (`domain/usecase/CatatPembayaran.kt`):
  ```kotlin
  val galat = validasi(belumLunas, nominal, tanggalBayar)
  if (galat != null) {
      HasilCatatPembayaran.Gagal(galat)
  } else {
      val nominalValid = requireNotNull(nominal) { "Nominal sudah divalidasi tetapi bernilai null." }
      val tanggalValid = requireNotNull(tanggalBayar) { "Tanggal bayar sudah divalidasi tetapi bernilai null." }
  ```
- Cara menjelaskan: Isian nominal dan tanggal di layar boleh kosong, jadi bertipe nullable. `validasi()` menolak yang kosong lebih dulu. Setelah lolos, kami memakai `requireNotNull` dengan pesan jelas, bukan `!!`, supaya kalau suatu saat ada bug, kegagalannya langsung terbaca dengan penjelasan.

## Kontribusi ke 2.2 Coverage Checklist
| No | Topik | Class / file / fungsi di fitur ini | Cara menjelaskan |
|---|---|---|---|
| 1 | Kotlin essentials | `CatatPembayaran.validasi` (`when` berurutan), `alokasikan` (`var sisaNominal`, `minOf`) | Validasi diperiksa berurutan: tagihan dulu, lalu nominal, lalu tanggal. |
| 2 | OOP | `BaseViewModel` → `CatatPembayaranViewModel`, interface `PembayaranRepository`, sealed `HasilCatatPembayaran` | Sealed interface memaksa pemanggil menangani `Berhasil` dan `Gagal`. |
| 3 | Data class, enum, companion object, collections | `CatatPembayaranUiState` (data class), `GalatPembayaran` (enum), `CatatPembayaran.Companion` (`validasi`, `alokasikan`), `sortedBy`, `mapNotNull`, `sumOf`, `intersect` | Aturan murni ditaruh di companion object supaya bisa dites tanpa membuat objek. |
| 4 | Lambda, higher-order, map/filter/sortedBy | `transactionRunner.jalankan { ... }` di `CatatPembayaran.invoke`; `filter`, `sortedBy`, `mapNotNull` | Membaca sisa, memvalidasi, dan menyimpan dibungkus satu lambda transaksi. |
| 5 | Compose basics | `CatatPembayaranScreen.kt` (`OutlinedTextField` dengan `KeyboardType.Number`, `Button`, `FilterChip`, `Checkbox`) | Form dibangun dari komponen Material 3 dengan event handler `onValueChange` dan `onClick`. |
| 6 | Layout, Material 3 | `CatatPembayaranContent` (`Scaffold`, `TopAppBar`, `SnackbarHost`, `Card`, `Column`, `Row`) | Layar dirangkai dari `Scaffold` dengan kartu-kartu dan jarak dari `Dimens`. |
| 7 | State, state hoisting | `CatatPembayaranContent` menerima state dan lambda tanpa ViewModel; `ui/components/TanggalField.kt` (`rememberSaveable`) | State diangkat ke ViewModel sehingga isian bertahan saat layar diputar, dan Composable mudah dipratinjau. |
| 9 | UI/UX, aksesibilitas | `BarisTagihanPilihan` (`toggleable(role = Role.Checkbox)`, tinggi `Dimens.UkuranSentuhMinimum`), galat berupa teks di bawah kolom (D-09) | Seluruh baris tagihan bisa disentuh, dan pesan galat berupa teks, bukan hanya warna. |
| 10 | MVVM | `CatatPembayaranViewModel`, `CatatPembayaranScreen`, use case `CatatPembayaran` | Aturan BR-13 dan BR-05 di domain, ViewModel mengelola state form, layar hanya menampilkan. |
| 11 | UI State, StateFlow | `CatatPembayaranUiState`, `uiState`, `pilihTagihan()`, `ubahNominal()`, `collectAsStateWithLifecycle()` | Setiap ketikan masuk ke ViewModel dan state baru mengalir kembali ke layar. |
| 12 | Navigation, argument | `Screen.CatatPembayaran` (argumen `penghuniId`), rute di `KostKuNavHost.kt`, `kembaliDenganPesan()` | Detail Penghuni membuka form dengan id penghuni, dan setelah simpan kembali membawa pesan sukses. |
| 13 | Coroutines | `CatatPembayaran.invoke` (`suspend`), `launchSafely` di `simpan()`, `combine` di `init` | Penyimpanan berjalan di coroutine dan galat ditangkap `launchSafely`. |
| 15 | Repository Pattern | `PembayaranRepository`, `PembayaranRepositoryImpl`, `FakePembayaranRepository`; `RepositoryModule` | ViewModel dan use case tidak tahu data berasal dari Room. |
| 16 | Room | `PembayaranRepositoryImpl.simpan` → `PembayaranDao.simpanDenganAlokasi` (`@Transaction`), entity `AlokasiPembayaranEntity`, `observeTotalDibayarPerTagihan` (Flow) | Pembayaran dan semua alokasinya tersimpan dalam satu transaksi, jadi tidak pernah setengah tersimpan. |
| 20 | Automated test | `CatatPembayaranTest` (13 tes), `CatatPembayaranViewModelTest` (7 tes) | Diuji pada skenario PRD: SC-04, SC-05, SC-06, SC-07. |

## Persiapan tanya jawab
1. **Bagaimana pembayaran untuk beberapa bulan disimpan?** Satu `Pembayaran` dengan satu `AlokasiPembayaran` per tagihan (keputusan Q-02). Rp2.400.000 untuk tiga tagihan menjadi satu pembayaran dan tiga alokasi Rp800.000, dibagi dari periode tertua (SC-06).
2. **Bagaimana kalau nominalnya kurang dari total?** Periode tertua dilunasi dulu. Rp1.200.000 untuk tiga tagihan melunasi Januari, menyisakan Rp400.000 di Februari, dan Maret tidak mendapat alokasi.
3. **Kenapa nominal yang melebihi sisa ditolak?** Itu aturan BR-13 dan keputusan Q-03: tanpa bayar di muka. Nominal maksimal sama dengan total sisa tagihan yang dipilih. Pesannya muncul di bawah kolom nominal (D-09), dan tidak ada data yang tersimpan.
4. **Kenapa sisa dihitung ulang di use case, padahal layar sudah menampilkannya?** Data layar bisa usang, misalnya tagihan sudah dilunasi. Use case membaca ulang sisa di dalam transaksi, jadi tidak bisa terjadi pembayaran ganda.
5. **Bolehkah penghuni yang sudah check-out membayar?** Boleh. Tunggakannya tetap harus bisa dilunasi (BR-04, FR-34), jadi status aktif tidak diperiksa.
6. **Kenapa status tagihan tidak ikut diubah setelah pembayaran?** Status tidak disimpan. Ia dihitung dari nominal, total pembayaran, dan tanggal (BR-07), jadi begitu pembayaran tersimpan, `HitungStatusTagihan` otomatis memberi status baru di semua layar.
7. **Kenapa kolom nominal hanya menerima angka dan dibatasi 12 digit?** Supaya tidak ada teks yang gagal diubah menjadi `Long`, dan 12 digit cukup untuk ratusan miliar rupiah sambil tetap aman dari luapan `Long`.

## Hasil verifikasi
| Perintah | Hasil |
|---|---|
| ./gradlew assembleDebug | BUILD SUCCESSFUL. Build penuh dengan `--rerun-tasks` dijalankan di sesi yang sama dan tanpa peringatan kompilator. Kode tidak berubah sesudahnya, sehingga eksekusi terakhir memakai hasil yang sama. |
| ./gradlew testDebugUnitTest | 99 tes seluruh proyek, 0 gagal, 0 dilewati. Khusus F-03: `CatatPembayaranTest` 13 tes dan `CatatPembayaranViewModelTest` 7 tes lulus |

## Temuan
- `!!` di kode: tidak ada (seluruh `app/src/main`).
- State yang tidak private: tidak ada.
- Uji manual F-03 sudah dijalankan pada 2026-12-17 dan semuanya lulus (lihat tabel di `docs/features/F-03-pencatatan-pembayaran.md`).
- Di luar cakupan: foto bukti pembayaran dan `Screen.DetailPembayaran` milik F-06 (Annisa), sehingga izin kamera (Table 4 baris 18) belum terisi oleh F-03.
