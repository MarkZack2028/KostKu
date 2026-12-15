# Bukti Requirement: F-02 Manajemen Penghuni

- Tanggal: 2026-12-15
- Pengerja: MarkZack2028 (Niko Aditya Alansyah)
- Branch/commit: `feature/F-02-penghuni`, commit `734f9e4 docs(F-02): perbarui status fitur` dan `8c13513 feat(F-02): check-in, check-out, dan detail penghuni`
- FR/BR/SC terkait: FR-06, FR-07, FR-08, FR-25, FR-33, FR-34; BR-02, BR-03, BR-04, BR-06, BR-08; SC-02, SC-03 (bagian check-in), SC-09, SC-12 (pengisian default); keputusan Q-01, Q-13, Q-14

## Ringkasan fitur
F-02 membuat layar Check-in (layar 5), Check-out (layar 7), dan Detail Penghuni (layar 6). Check-in hanya untuk kamar KOSONG. Tanggal jatuh tempo terisi dari pengaturan, dan penghuni beserta tagihan pertamanya disimpan dalam satu transaksi. Check-out menampilkan tagihan yang belum lunas beserta sisanya, lalu mencatat tanggal keluar tanpa menghapus data penghuni dan tagihannya.

## Kontribusi ke 2.1 OOP
| Konsep | Ada di fitur ini? | Class / file | Alasan satu kalimat |
|---|---|---|---|
| Interface / abstract class | Ya (memakai) | `PenghuniRepository`, `TagihanRepository`, `SettingsRepository`, `TransactionRunner` (`domain/repository/`) | Use case F-02 hanya bergantung pada kontrak, sehingga bisa dites tanpa database. |
| Implementasi konkret | Ya (memakai) | `PenghuniRepositoryImpl`, `TagihanRepositoryImpl`, `SettingsDataStore`, `RoomTransactionRunner` untuk aplikasi; `FakePenghuniRepository`, `FakeTagihanRepository`, `FakeSettingsRepository`, `FakeTransactionRunner` untuk test | Kode use case yang sama berjalan dengan Room di aplikasi dan dengan data di memori di unit test. |
| Inheritance (base → subclass) | Ya | `BaseViewModel` → `CheckInViewModel`, `CheckOutViewModel`, `DetailPenghuniViewModel` (`ui/penghuni/`) | Ketiganya memakai `launchSafely()` dan kanal `UiEvent` dari induk tanpa menulis ulang penanganan galat. |
| Visibility modifier | Ya | `private val _uiState` di tiga ViewModel; `private val kamarId` / `penghuniId`; `PhoneNumberFormatter` (`private fun nomorPelanggan`, konstanta `private`); `CheckInPenghuni` (`private suspend fun simpan`); `internal fun GalatCheckIn.teks()` | Layar hanya membaca state, dan detail validasi nomor HP tidak bisa dipanggil dari luar. |
| Null safety | Ya | `Penghuni.tanggalKeluar` (null = aktif) di `CheckOutPenghuni`; `requireNotNull` di tiga ViewModel dan `CheckInPenghuni.simpan`; `PhoneNumberFormatter.keFormatLokal()` mengembalikan `String?`; `?: flowOf(null)`, `?: 0L` | Kamar, penghuni, dan nomor HP yang valid memang bisa tidak ada, dan semua kasus itu ditangani tanpa `!!`. |

Tambahan: fitur ini juga punya dua **sealed hierarchy** baru, `HasilCheckIn` dan `HasilCheckOut`.

### Interface / abstract class dan implementasi konkret
- Potongan kode (`domain/usecase/CheckInPenghuni.kt`):
  ```kotlin
  class CheckInPenghuni @Inject constructor(
      private val kamarRepository: KamarRepository,
      private val penghuniRepository: PenghuniRepository,
      private val tagihanRepository: TagihanRepository,
      private val transactionRunner: TransactionRunner,
      private val hitungTagihanPertama: HitungTagihanPertama,
  ) {
  ```
- Cara menjelaskan: Use case check-in hanya menerima interface repository, bukan Room. Di aplikasi, Hilt memberikan `PenghuniRepositoryImpl` dan kawan-kawannya yang memakai Room. Di `CheckInPenghuniTest`, kami memberikan `FakePenghuniRepository` yang menyimpan data di memori, jadi aturan seperti BR-02 bisa dites dalam hitungan milidetik tanpa emulator.

### Inheritance
- Potongan kode (`ui/penghuni/CheckOutViewModel.kt`):
  ```kotlin
  @HiltViewModel
  class CheckOutViewModel @Inject constructor(
      ...
      private val checkOutPenghuni: CheckOutPenghuni,
  ) : BaseViewModel() {
  ```
- Cara menjelaskan: Semua ViewModel butuh dua hal yang sama: menangkap galat coroutine lalu menampilkannya sebagai pesan, dan mengirim kejadian sekali jalan seperti snackbar. Dua hal itu ditulis sekali di `BaseViewModel`. Ketiga ViewModel penghuni cukup mewarisinya dan memanggil `launchSafely { ... }`.

### Visibility modifier
- Potongan kode (`ui/penghuni/CheckInViewModel.kt`):
  ```kotlin
  private val _uiState = MutableStateFlow(CheckInUiState())
  val uiState: StateFlow<CheckInUiState> = _uiState.asStateFlow()
  ```
- Cara menjelaskan: Versi yang bisa diubah, `_uiState`, dibuat `private`, sehingga hanya ViewModel yang bisa mengubah isi formulir. Layar hanya mendapat `StateFlow` yang bisa dibaca. Pola yang sama dipakai di `PhoneNumberFormatter`: fungsi bantu `nomorPelanggan` dibuat `private`, dan yang terbuka hanya `isValid`, `keFormatLokal`, dan `keFormat62`.

### Null safety
- Potongan kode (`domain/usecase/CheckOutPenghuni.kt`):
  ```kotlin
  val penghuni = penghuniRepository.observePenghuniById(penghuniId).first()
  when {
      penghuni == null || !penghuni.isAktif -> HasilCheckOut.PenghuniTidakAktif
      else -> when (val galat = validasiTanggalKeluar(penghuni, tanggalKeluar)) {
  ```
- Cara menjelaskan: Penghuni bisa saja tidak ditemukan, atau sudah check-out sebelumnya. Kami cek `null` dulu dan mengembalikan hasil `PenghuniTidakAktif`, bukan memaksa dengan `!!`. Setelah pengecekan itu, Kotlin tahu `penghuni` pasti tidak null (smart cast). `tanggalKeluar` sendiri sengaja dibuat nullable karena null berarti penghuni masih aktif.

## Kontribusi ke 2.2 Coverage Checklist
| No | Topik | Class / file / fungsi di fitur ini | Cara menjelaskan |
|---|---|---|---|
| 1 | Kotlin essentials | `domain/usecase/CheckInPenghuni.kt — CheckInPenghuni.invoke` (`when` per kolom); `domain/usecase/HitungTagihanPertama.kt — jatuhTempoPertama` (`if`) | Aturan Q-01 hanya satu `if`: kalau jatuh tempo bulan masuk sudah lewat, pakai hari check-in. |
| 2 | OOP | `BaseViewModel` → 3 ViewModel penghuni; sealed `HasilCheckIn`, `HasilCheckOut`; `private` di `PhoneNumberFormatter` | Hasil check-in dimodelkan sebagai sealed interface, jadi `when` di ViewModel dipaksa compiler menangani semua kemungkinan. |
| 3 | Data class, enum, companion object, extension, collections | `InputCheckIn`, `TagihanDenganSisa` (data class); `GalatCheckIn`, `GalatCheckOut` (enum); `CheckInPenghuni.RENTANG_JATUH_TEMPO`, `HitungTagihanPertama.jatuhTempoPertama`, `CheckOutPenghuni.validasiTanggalKeluar` (companion); `List<Tagihan>.denganSisa()`, `totalSisa()`, `YearMonth.formatPeriode()` (extension); `object PhoneNumberFormatter`; `associate`, `sumOf` | Fungsi validasi tanggal keluar ada di companion object supaya bisa dipakai use case dan juga layar sebelum dialog konfirmasi muncul. |
| 4 | Lambda, higher-order, map/filter/sortedBy, scope functions | `domain/model/TagihanDenganSisa.kt — denganSisa` (`sortedBy`, `map`); `CheckOutViewModel` (`filter { it.belumLunas }`); `PhoneNumberFormatter` (`filterNot`, `takeIf`, `let`); `transactionRunner.jalankan { ... }` | Daftar tagihan diurutkan dari periode tertua lalu dipasangkan dengan total pembayarannya dalam satu rantai `sortedBy` dan `map`. |
| 5 | Compose basics | `ui/penghuni/CheckInScreen.kt — FormulirCheckIn` (`OutlinedTextField`, `onValueChange`, `Button`); `ui/components/TanggalField.kt — TanggalField` | Setiap ketikan dikirim ke ViewModel lewat `onValueChange`, dan tombol Simpan memanggil `onSimpan`. |
| 6 | Layout dan Material 3 | `CheckOutContent` (`Scaffold`, `TopAppBar`, `Card`, `AlertDialog`); `TanggalField` (`DatePickerDialog`, `DatePicker`); `DaftarTagihanSisa` (`Row`, `Column`, `HorizontalDivider`) | Konfirmasi check-out memakai `AlertDialog` Material 3, dan tanggal dipilih lewat kalender Material 3. |
| 7 | State | `ui/components/TanggalField.kt` (`rememberSaveable { mutableStateOf(false) }`); state hoisting di `CheckInContent` dan `CheckOutContent` | Terbuka atau tidaknya kalender disimpan dengan `rememberSaveable`, jadi tidak hilang saat layar diputar. Nilai tanggalnya sendiri dipegang ViewModel. |
| 9 | UI/UX dan aksesibilitas | `TanggalField` (`contentDescription` ikon tanggal); `DetailPenghuniScreen — StatusPenghuniBadge` (teks AKTIF / SUDAH KELUAR); `heightIn(min = Dimens.UkuranSentuhMinimum)`; petunjuk Q-01 di formulir | Status penghuni ditulis sebagai teks, tidak hanya warna, dan semua tombol memenuhi ukuran sentuh minimum 48dp. |
| 10 | MVVM | `CheckInScreen` + `CheckInViewModel` + `CheckInPenghuni` (use case) | Layar hanya menampilkan, ViewModel mengatur state, dan aturan bisnis ada di use case yang bisa dites tanpa Android. |
| 11 | UI State + StateFlow + UDF | `CheckOutViewModel` (`_uiState`, `mintaKonfirmasi()`, `konfirmasi()`, `batalKonfirmasi()`); `collectAsStateWithLifecycle()` di `CheckOutScreen` | Event naik dari layar ke ViewModel, lalu state baru turun ke layar. Dialog konfirmasi pun dikendalikan oleh `tampilkanKonfirmasi` di UiState. |
| 12 | Navigation Compose | `ui/navigation/Screen.kt — Screen.CheckOut.buatRute`; `KostKuNavHost` (rute `CheckIn`, `CheckOut`, `DetailPenghuni` dengan argumen `kamarId`/`penghuniId`); `CheckInViewModel` (`SavedStateHandle`) | Id kamar atau penghuni dikirim sebagai argumen rute, lalu dibaca ViewModel dari `SavedStateHandle`. |
| 13 | Coroutines | `suspend operator fun invoke` di `CheckInPenghuni` dan `CheckOutPenghuni`; `combine` + `flatMapLatest` di `CheckOutViewModel`; `launchSafely` | Nomor kamar diambil dengan `flatMapLatest`: setiap kali data penghuni berubah, kamar yang dipantau ikut diganti. |
| 15 | Repository Pattern | `CheckInPenghuni` memakai `KamarRepository`, `PenghuniRepository`, `TagihanRepository`, `TransactionRunner` | Use case tidak tahu data disimpan di mana; ia hanya memanggil fungsi repository. |
| 16 | Room | Penghuni dan tagihan pertama disimpan atomik lewat `RoomTransactionRunner`; `TagihanRepositoryImpl.tambahJikaBelumAda` (index `UNIQUE`) | Kalau menyimpan tagihan gagal, penghuni juga batal tersimpan, jadi tidak ada penghuni tanpa tagihan pertama. |
| 17 | DataStore | `CheckInViewModel` membaca `SettingsRepository.pengaturan` (`jatuhTempoDefault`) yang diimplementasikan `SettingsDataStore` | Jatuh tempo bawaan diambil dari DataStore, lalu disalin ke data penghuni, jadi mengubah default nanti tidak mengubah penghuni lama (BR-08). |
| 20 | Automated test | `CheckInPenghuniTest` (8), `CheckOutPenghuniTest` (4), `HitungTagihanPertamaTest` (5), `TagihanDenganSisaTest` (2), `PhoneNumberFormatterTest` (3), `CheckInViewModelTest` (5) | Ada 27 test baru, misalnya SC-02 memastikan kamar menjadi TERISI dan tagihan 2027-01 Rp800.000 jatuh tempo 5 Januari langsung terbentuk. |
| 21 | Animasi / polishing | `CheckInScreen — FormulirCheckIn` (`AnimatedVisibility` untuk petunjuk Q-01) | Petunjuk muncul dengan animasi hanya ketika tanggal jatuh tempo bulan ini sudah lewat. |

## Persiapan tanya jawab
1. **Kenapa status kamar tidak berubah di database saat check-in?** Status kamar memang tidak disimpan. Status dihitung dari ada tidaknya penghuni yang `tanggalKeluar`-nya null (`KamarDenganPenghuni.status`). Begitu penghuni tersimpan, kamar otomatis terhitung TERISI (FR-08).
2. **Bagaimana mencegah check-in dua kali ke kamar yang sama?** Ada dua lapis. Tombol check-in tidak tampil di kamar TERISI, dan `CheckInPenghuni` memeriksa ulang penghuni aktif di dalam transaksi, lalu mengembalikan `DitolakKamarTerisi` (BR-02). Ini diuji di `CheckInPenghuniTest`.
3. **Apa yang terjadi kalau tanggal masuk 20 Januari tetapi jatuh tempo tanggal 5?** Sesuai keputusan Q-01, tagihan pertama jatuh tempo pada 20 Januari tanpa prorata (`HitungTagihanPertama.jatuhTempoPertama`). Formulir juga menampilkan petunjuk agar pemilik mempertimbangkan menyamakan jatuh tempo dengan tanggal masuk.
4. **Setelah check-out, apakah tunggakan hilang?** Tidak. `CheckOutPenghuni` hanya mengisi `tanggalKeluar`, tidak menghapus apa pun (BR-04, FR-34). Tagihan tetap tampil di Detail Penghuni dengan badge SUDAH KELUAR.
5. **Kenapa penghuni dan tagihan pertama disimpan dalam satu transaksi?** Supaya tidak pernah ada penghuni aktif tanpa tagihan pertama. Kalau salah satu gagal, keduanya batal. `CheckInPenghuniTest` memeriksa bahwa `FakeTransactionRunner.jumlahTransaksi` bernilai 1.
6. **Bagaimana nomor HP divalidasi?** `PhoneNumberFormatter` membuang spasi dan tanda hubung, menerima awalan 08, 62, +62, atau 8, lalu memeriksa bahwa ada 9 sampai 12 digit setelah kode negara. Nomor disimpan dalam bentuk 08…, dan F-12 nanti memakai `keFormat62()` untuk tautan WhatsApp.

## Hasil verifikasi
| Perintah | Hasil |
|---|---|
| ./gradlew assembleDebug --rerun-tasks | BUILD SUCCESSFUL, tanpa error |
| ./gradlew testDebugUnitTest --rerun-tasks | BUILD SUCCESSFUL; 61 tes di 14 kelas, 0 gagal, 0 error (27 tes baru dari F-02) |

## Temuan
- `!!` di kode: tidak ada di `app/src/main`.
- State yang tidak private: tidak ada. Semua `MutableStateFlow` bernama `_uiState` dan `private`. Ada dua `mutableStateOf` yang tidak private, yaitu `tampilkanDialog` di `ui/components/TanggalField.kt` dan `tampilkanDialogHapus` di `ui/kamar/DetailKamarScreen.kt`, tetapi keduanya variabel lokal di dalam fungsi Composable, bukan properti kelas, sehingga bukan pelanggaran enkapsulasi.
