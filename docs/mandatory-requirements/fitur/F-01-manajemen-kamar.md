# Bukti Requirement: F-01 Manajemen Kamar

- Tanggal: 2026-12-15
- Pengerja: MarkZack2028 (Niko Aditya Alansyah)
- Branch/commit: `feature/F-01-kamar`, commit `38c35fa feat(F-01): manajemen kamar` dan `666d914 docs(F-01): catat hasil uji manual`
- FR/BR/SC terkait: FR-01, FR-02, FR-03, FR-04, FR-05, FR-08; BR-01, BR-12; NFR-05; SC-01, SC-10; keputusan Q-12 dan D-05

## Ringkasan fitur
F-01 membuat layar Daftar Kamar (cari, chip filter Semua/Terisi/Kosong), Detail Kamar (info kamar, penghuni aktif, tombol check-in, hapus), dan Form Tambah/Ubah Kamar. Status kamar dihitung dari ada tidaknya penghuni aktif, bukan disimpan. Hapus kamar mengikuti BR-12: ditolak jika masih berpenghuni, diarsipkan jika pernah dihuni, dihapus permanen jika belum pernah dihuni.

## Kontribusi ke 2.1 OOP
| Konsep | Ada di fitur ini? | Class / file | Alasan satu kalimat |
|---|---|---|---|
| Interface / abstract class | Ya | `TransactionRunner` (`domain/repository/TransactionRunner.kt`) | Use case bisa menjalankan beberapa operasi secara atomik tanpa tahu bahwa di baliknya ada Room. |
| Implementasi konkret | Ya | `RoomTransactionRunner` (`data/local/RoomTransactionRunner.kt`), `FakeTransactionRunner` (`data/fake/FakeTransactionRunner.kt`) | Satu untuk aplikasi (transaksi Room), satu untuk unit test (tanpa database). |
| Inheritance (base → subclass) | Ya | `BaseViewModel` → `KamarListViewModel`, `DetailKamarViewModel`, `FormKamarViewModel` (`ui/kamar/`) | Ketiga ViewModel memakai `launchSafely()` dan kanal `UiEvent` dari induk tanpa menulis ulang penanganan galat. |
| Visibility modifier | Ya | `KamarListViewModel` (`private val _uiState`, `_filter`, `_kueri`), `DetailKamarViewModel` (`private val kamarId`), `ui/kamar/KamarComponents.kt — internal fun GalatKamar.teks()` | Layar hanya bisa membaca state, tidak bisa mengubahnya langsung. |
| Null safety | Ya | `DetailKamarViewModel` (`requireNotNull` argumen), `SimpanKamar.ubahKamar` (`requireNotNull`, `?.let`), `KamarListViewModel.keItemUi` (`penghuniAktif?.nama`) | Kamar dan penghuni aktif memang bisa tidak ada, dan kasus itu ditangani dengan sengaja. |

### Interface / abstract class
- Potongan kode (`domain/repository/TransactionRunner.kt`):
  ```kotlin
  interface TransactionRunner {
      suspend fun <T> jalankan(block: suspend () -> T): T
  }
  ```
- Cara menjelaskan: Saat tarif kamar diubah, tarif penghuni aktif juga harus ikut berubah, dan keduanya harus berhasil bersama atau batal bersama. Lapisan domain tidak boleh bergantung pada Room, jadi kami buat interface `TransactionRunner`. Use case cukup memanggil `jalankan { ... }` tanpa tahu cara transaksinya dibuat.

### Implementasi konkret
- Potongan kode (`data/local/RoomTransactionRunner.kt` dan `data/fake/FakeTransactionRunner.kt`):
  ```kotlin
  ) : TransactionRunner {
      override suspend fun <T> jalankan(block: suspend () -> T): T = database.withTransaction(block)
  }

  class FakeTransactionRunner : TransactionRunner {
      var jumlahTransaksi: Int = 0
          private set
  ```
- Cara menjelaskan: `RoomTransactionRunner` dipakai aplikasi dan membungkus perubahan dengan `withTransaction` milik Room. `FakeTransactionRunner` dipakai unit test: langsung menjalankan perintahnya dan menghitung berapa kali transaksi dibuka, sehingga tes bisa memastikan perubahan tarif memang terjadi dalam satu transaksi. Hilt memilih implementasi Room lewat `RepositoryModule.bindTransactionRunner`.

### Inheritance (base → subclass)
- Potongan kode (`ui/kamar/KamarListViewModel.kt`):
  ```kotlin
  class KamarListViewModel @Inject constructor(
      kamarRepository: KamarRepository,
      penghuniRepository: PenghuniRepository,
  ) : BaseViewModel() {
  ```
- Cara menjelaskan: Semua ViewModel kamar menurunkan `BaseViewModel`. Induk ini sudah punya `launchSafely`, yang menangkap galat coroutine lalu menampilkannya sebagai pesan, serta kanal event untuk snackbar dan navigasi. Jadi tiga ViewModel di F-01 tidak perlu menulis try/catch dan kanal event sendiri.

### Visibility modifier
- Potongan kode (`ui/kamar/KamarListViewModel.kt`):
  ```kotlin
  private val _filter = MutableStateFlow(FilterKamar.SEMUA)
  private val _kueri = MutableStateFlow("")
  private val _uiState = MutableStateFlow(KamarListUiState())
  val uiState: StateFlow<KamarListUiState> = _uiState.asStateFlow()
  ```
- Cara menjelaskan: State yang bisa diubah (`MutableStateFlow`) kami buat `private`, sehingga hanya ViewModel yang boleh mengubahnya. Layar hanya menerima `uiState` versi read-only. Kalau layar ingin mengubah sesuatu, misalnya filter, layar memanggil fungsi `pilihFilter()`, bukan mengubah state langsung.

### Null safety
- Potongan kode (`ui/kamar/DetailKamarViewModel.kt` dan `domain/usecase/SimpanKamar.kt`):
  ```kotlin
  private val kamarId: Long = requireNotNull(savedStateHandle.get<Long>(Screen.DetailKamar.ARG_KAMAR_ID)) {
      "Argumen ${Screen.DetailKamar.ARG_KAMAR_ID} wajib ada untuk membuka detail kamar."
  }

  penghuniRepository.getPenghuniAktifByKamar(id)?.let { penghuni ->
      penghuniRepository.ubah(penghuni.copy(tarifSewa = baru.tarifBulanan))
  }
  ```
- Cara menjelaskan: Layar detail tidak mungkin dibuka tanpa id kamar, jadi kami pakai `requireNotNull` dengan pesan yang jelas kalau itu terjadi. Sebaliknya, kamar memang boleh tidak punya penghuni, jadi di sana kami pakai `?.let`: tarif penghuni hanya diubah kalau penghuninya ada. Di seluruh kode tidak ada `!!`.

## Kontribusi ke 2.2 Coverage Checklist
| No | Topik | Class / file / fungsi di fitur ini | Cara menjelaskan |
|---|---|---|---|
| 1 | Kotlin essentials | `domain/usecase/SimpanKamar.kt — SimpanKamar.invoke` (`when`, `val`); `domain/model/FilterKamar.kt — bandingkanNomorKamar` (`if`) | Validasi isian kamar memakai `when` untuk memilih galat yang tepat, dan urutan nomor kamar memakai `if` untuk membandingkan angka. |
| 2 | OOP | `TransactionRunner` + `RoomTransactionRunner`/`FakeTransactionRunner` (`override`); `BaseViewModel` → 3 ViewModel kamar | Satu interface dengan dua implementasi, dan satu induk ViewModel dengan tiga turunan di fitur ini. |
| 3 | Data class, enum, companion object, extension, collections | `KamarDenganPenghuni`, `InputKamar`, `KamarItemUi` (data class); `FilterKamar`, `GalatKamar` (enum); `SimpanKamar.Companion — normalisasiNomorKamar`, `parseTarif`; `domain/model/KamarDenganPenghuni.kt — List<Kamar>.denganPenghuniAktif()`; `util/Extensions.kt — formatRupiah()`; `associateBy`, `count` | Data kamar dibungkus data class, pilihan filter dan jenis galat memakai enum, dan fungsi bantu nomor kamar ditaruh di companion object. Extension `denganPenghuniAktif()` memasangkan kamar dengan penghuninya memakai `associateBy`. |
| 4 | Lambda, higher-order, map/filter/sortedBy, scope functions | `domain/model/FilterKamar.kt — saringKamar` (`filter`, `sortedWith`); `TransactionRunner.jalankan(block)`; `let`, `takeIf`, `ifEmpty` di `FormKamarViewModel` dan `SimpanKamar` | `saringKamar` menyaring dan mengurutkan daftar dengan lambda. `jalankan` adalah higher-order function karena menerima blok kode sebagai parameter. |
| 5 | Compose basics | `ui/kamar/FormKamarScreen.kt — KamarForm` (`OutlinedTextField`, `onValueChange`), `FormKamarContent` (`Button`, `onClick`) | Form kamar terdiri dari tiga TextField dan tombol Simpan. Setiap ketikan dikirim ke ViewModel lewat event handler. |
| 6 | Layout dan Material 3 | `ui/kamar/KamarListScreen.kt — KamarListContent` (`Scaffold`, `TopAppBar`, `ExtendedFloatingActionButton`, `FilterChip`), `KartuKamar` (`Row`, `Column`); `DetailKamarContent` (`Box`, `AlertDialog`) | Daftar kamar memakai Scaffold dengan app bar dan tombol tambah. Kartu kamar menyusun teks dengan Column di dalam Row, dengan badge di kanan. |
| 7 | State | `ui/kamar/DetailKamarScreen.kt — DetailKamarContent` (`rememberSaveable { mutableStateOf(false) }`); state hoisting di `KamarForm` | Dialog hapus memakai `rememberSaveable` supaya tetap terbuka saat layar diputar. `KamarForm` tidak menyimpan state sendiri; nilai dan perubahannya dipegang ViewModel. |
| 8 | LazyColumn, Card, tema | `ui/kamar/KamarListScreen.kt — DaftarKamar` (`LazyColumn`, `items(key = { it.id })`), `KartuKamar` (`Card`); `KostKuTheme` di preview | Daftar kamar memakai LazyColumn, jadi hanya kartu yang terlihat yang digambar. `key` memakai id kamar agar Compose mengenali item yang sama. |
| 9 | UI/UX dan aksesibilitas | `ui/components/StatusBadge.kt — StatusBadge`; `ui/kamar/KamarComponents.kt — StatusKamarBadge`; `contentDescription` pada tombol kembali, ubah, dan hapus pencarian; `heightIn(min = Dimens.UkuranSentuhMinimum)` | Status kamar ditulis sebagai teks KOSONG atau TERISI, tidak hanya warna. Ikon punya deskripsi untuk pembaca layar, dan tombol minimal 48 dp. |
| 10 | MVVM | `ui/kamar/` — `KamarListScreen`/`KamarListViewModel`/`KamarListUiState`, `DetailKamar*`, `FormKamar*`; logika di `domain/usecase/` | Layar hanya menggambar, ViewModel mengatur state, dan aturan bisnis ada di use case yang bisa dites tanpa Android. |
| 11 | UI State + StateFlow + UDF | `KamarListViewModel.uiState`, `DetailKamarViewModel.uiState`, `FormKamarViewModel.uiState`; `collectAsStateWithLifecycle()` di setiap `*Screen` | Data mengalir satu arah: ViewModel mengirim `uiState` ke layar, dan layar mengirim event seperti `onSimpan` kembali ke ViewModel. |
| 12 | Navigation Compose | `ui/navigation/KostKuNavHost.kt` — rute `Screen.Kamar`, `Screen.DetailKamar` (argumen `kamarId`), `Screen.FormKamar` (argumen opsional), `kembaliDenganPesan()`; `DetailKamarViewModel` membaca argumen dari `SavedStateHandle` | Mengetuk kartu membuka detail dengan membawa id kamar di rute. Setelah simpan atau hapus, layar kembali sambil membawa pesan snackbar ke layar sebelumnya. |
| 13 | Coroutines | `suspend operator fun invoke` di `SimpanKamar` dan `HapusAtauArsipkanKamar`; `launchSafely` di ketiga ViewModel; `combine` dan `first()` pada Flow | Operasi database berjalan di coroutine milik ViewModel. Kalau gagal, `launchSafely` menangkap galatnya dan menampilkannya sebagai pesan. |
| 15 | Repository Pattern | `SimpanKamar`, `HapusAtauArsipkanKamar`, `KamarListViewModel` hanya bergantung pada `KamarRepository`, `PenghuniRepository`, `TransactionRunner` | Use case dan ViewModel tidak tahu ada Room, sehingga di unit test bisa diganti dengan repository Fake. |
| 16 | Room | `data/local/RoomTransactionRunner.kt — withTransaction`; `KamarRepository.observeKamar()` (Flow dari `KamarDao.observeSemua`) | Daftar kamar membaca Flow dari Room, jadi langsung berubah saat kamar ditambah. Hapus dan ubah kamar dijalankan di dalam transaksi Room. |
| 20 | Automated test | `SimpanKamarTest` (10), `HapusAtauArsipkanKamarTest` (3), `FilterKamarTest` (5), `KamarListViewModelTest` (4), `ExtensionsTest` (2) | SC-01 dan SC-10 diuji otomatis: Kamar 05 duplikat ditolak, kamar berpenghuni tidak bisa dihapus, kamar yang pernah dihuni diarsipkan. |
| 21 | Animasi / polishing | `DaftarKamar` (`Modifier.animateItem()`), `KamarListContent` (`AnimatedVisibility`); `StatusBadge` (`animateColorAsState`); `FormKamarContent` (`AnimatedVisibility`) | Kartu kamar bergeser halus saat filter diganti, warna badge berubah dengan animasi, dan catatan tarif muncul dengan animasi di mode ubah. |

## Persiapan tanya jawab
- **Kenapa status kamar tidak disimpan di database?** Status hanya bergantung pada ada tidaknya penghuni aktif. Kalau disimpan, status bisa tidak sinkron saat penghuni check-out. `KamarDenganPenghuni.status` menghitungnya setiap kali data berubah (BR-01, FR-08).
- **Kenapa kamar yang pernah dihuni diarsipkan, bukan dihapus?** Riwayat penghuni, tagihan, dan pembayarannya harus tetap ada supaya rekap bulan lalu tidak berubah (BR-12). Kamar arsip hanya disembunyikan dari daftar aktif.
- **Bagaimana nomor kamar duplikat dicegah?** `SimpanKamar` memeriksa semua kamar, termasuk yang diarsipkan, tanpa membedakan huruf besar. Database juga punya index `UNIQUE` pada `nomorKamar` sebagai pengaman kedua.
- **Kenapa butuh `TransactionRunner`?** Mengubah tarif kamar juga mengubah tarif penghuni aktif (Q-12). Dua perubahan itu harus berhasil bersama. Interface ini membuat use case tetap bebas dari Room dan tetap bisa dites.
- **Apa yang terjadi kalau kamar tidak punya penghuni?** `penghuniAktif` bernilai null. Layar menampilkan "Belum ada penghuni" dan tombol Check-in, dan tarif penghuni tidak disentuh karena dilindungi `?.let`.
- **Kenapa state di ViewModel dibuat private?** Supaya hanya ViewModel yang bisa mengubahnya. Layar cukup membaca dan mengirim event, sehingga alur data tetap satu arah dan mudah dilacak.

## Hasil verifikasi
| Perintah | Hasil |
|---|---|
| ./gradlew assembleDebug | BUILD SUCCESSFUL |
| ./gradlew testDebugUnitTest | BUILD SUCCESSFUL, 34 tes, 0 gagal (24 tes dari F-01) |
| Uji manual di ponsel Android | SC-01, isian kosong, FR-03, dan SC-10 cabang hapus permanen lulus. SC-10 cabang tolak dan arsip menunggu F-02 (check-in) |

## Temuan
- `!!` di kode: tidak ada di `app/src/main`.
- State yang tidak private: tidak ada. Semua `MutableStateFlow` di ViewModel dan repository Fake bersifat `private`. `var tampilkanDialogHapus` di `DetailKamarContent` adalah state lokal Composable (`rememberSaveable`), bukan state yang diekspos.
