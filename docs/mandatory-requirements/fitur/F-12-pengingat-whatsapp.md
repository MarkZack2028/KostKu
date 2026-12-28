# Bukti Requirement: F-12 Pengingat WhatsApp

- Tanggal: 2026-12-20
- Pengerja: Niko Aditya Alansyah (git user: MarkZack2028)
- Branch/commit: `feature/F-12-whatsapp` (belum ada commit; perubahan masih di working tree)
- FR/BR/SC terkait: FR-35 sampai FR-40, BR-16, BR-17, SC-15, UC-17, keputusan Q-10, Q-11, D-03, D-04

## Ringkasan fitur
Pada tagihan yang belum lunas di tab Tagihan ada tombol WhatsApp. Tombol itu membuka layar Pratinjau Pesan yang berisi penerima, nomor, isi pesan dari template di Pengaturan, dan waktu terakhir diingatkan. "Buka WhatsApp" membuka tautan `wa.me` dengan pesan terisi dan mencatat waktu diingatkan; aplikasi tidak mengirim apa pun sendiri. Pesan juga bisa disalin, dan nomor yang tidak valid diminta dilengkapi.

## Kontribusi ke 2.1 OOP
| Konsep | Ada di fitur ini? | Class / file | Alasan satu kalimat |
|---|---|---|---|
| Interface / abstract class | Ya (sealed interface) | `PratinjauWhatsApp` (`domain/model/PratinjauWhatsApp.kt`) | Hasil menyiapkan pengingat punya empat kemungkinan yang harus ditangani UI. |
| Implementasi konkret | Ya | `PratinjauWhatsApp.Siap`, `PratinjauWhatsApp.NomorTidakValid`, `PratinjauWhatsApp.SudahLunas`, `PratinjauWhatsApp.TidakDitemukan` | Setiap kemungkinan membawa data yang berbeda. |
| Interface + 2 implementasi (dipakai ulang) | Ya | `PenyediaTanggal` dengan `PenyediaTanggalSistem` dan `FakePenyediaTanggal` (`util/PenyediaTanggal.kt`, `data/fake/FakePenyediaTanggal.kt`) | F-12 menambah `sekarang()` agar waktu terakhir diingatkan bisa dites. |
| Inheritance (base → subclass) | Ya | `BaseViewModel` → `PratinjauWhatsAppViewModel` (`ui/whatsapp/PratinjauWhatsAppViewModel.kt`) | `launchSafely` dan kanal `UiEvent` dipakai bersama, tidak ditulis ulang. |
| Visibility modifier | Ya | `PratinjauWhatsAppViewModel._uiState` | `MutableStateFlow` private, hanya `StateFlow` read-only yang terbuka. |
| Null safety | Ya | `domain/usecase/SiapkanPengingatWhatsApp.kt`, `domain/usecase/CatatWaktuDiingatkan.kt`, `PratinjauWhatsAppViewModel.tagihanId` | `?: return`, `?.let`, `?:` dan `requireNotNull` dengan pesan menangani data yang bisa hilang. |

### Interface / sealed
- Potongan kode (`domain/model/PratinjauWhatsApp.kt`):
  ```kotlin
  sealed interface PratinjauWhatsApp {
      data class Siap(val tagihanId: Long, val namaPenghuni: String, val nomorTampil: String,
          val nomorTujuan: String, val pesan: String, val status: StatusTagihan,
          val terakhirDiingatkan: LocalDateTime?) : PratinjauWhatsApp
      data class NomorTidakValid(/* ... */) : PratinjauWhatsApp
      data object SudahLunas : PratinjauWhatsApp
      data object TidakDitemukan : PratinjauWhatsApp
  }
  ```
- Cara menjelaskan: Hasil menyiapkan pengingat saya buat sealed interface supaya ada empat keadaan yang jelas: siap, nomor tidak valid, sudah lunas, dan tidak ditemukan. Di layar, `when` wajib menangani semuanya, jadi tidak ada keadaan yang terlewat. Itu juga cara saya menjalankan keputusan Q-11: nomor tidak valid punya jenisnya sendiri dan tidak sekadar menyembunyikan tombol.

### Interface dengan dua implementasi (`PenyediaTanggal`)
- Potongan kode (`util/PenyediaTanggal.kt`):
  ```kotlin
  interface PenyediaTanggal {
      fun hariIni(): LocalDate
      fun sekarang(): LocalDateTime
  }
  class PenyediaTanggalSistem @Inject constructor() : PenyediaTanggal {
      override fun sekarang(): LocalDateTime = LocalDateTime.now()
  }
  ```
- Cara menjelaskan: Waktu terakhir diingatkan butuh jam, sedangkan tes tidak boleh bergantung pada jam asli. Karena itu saya menambah `sekarang()` ke interface yang sudah ada. Aplikasi memakai `PenyediaTanggalSistem`, tes memakai `FakePenyediaTanggal` yang selalu mengembalikan tengah hari pada tanggal yang diatur.

### Inheritance
- Potongan kode (`ui/whatsapp/PratinjauWhatsAppViewModel.kt`):
  ```kotlin
  @HiltViewModel
  class PratinjauWhatsAppViewModel @Inject constructor(
      savedStateHandle: SavedStateHandle,
      private val siapkanPengingatWhatsApp: SiapkanPengingatWhatsApp,
      private val catatWaktuDiingatkan: CatatWaktuDiingatkan,
  ) : BaseViewModel() {
  ```
- Cara menjelaskan: Semua ViewModel di KostKu mewarisi `BaseViewModel`, yang berisi `launchSafely` untuk menangkap galat dan kanal `UiEvent` untuk snackbar. Dengan pewarisan, ViewModel pratinjau ini tidak menulis ulang penanganan galat.

### Visibility
- Potongan kode:
  ```kotlin
  private val _uiState = MutableStateFlow(PratinjauWhatsAppUiState())
  val uiState: StateFlow<PratinjauWhatsAppUiState> = _uiState.asStateFlow()
  ```
- Cara menjelaskan: Yang bisa mengubah state hanya ViewModel. Layar hanya membaca `uiState`, jadi alur datanya satu arah dan layar tidak bisa mengubah state sembarangan.

### Null safety
- Potongan kode (`domain/usecase/SiapkanPengingatWhatsApp.kt`):
  ```kotlin
  val tagihan = tagihanRepository.observeTagihanById(tagihanId).first()
      ?: return PratinjauWhatsApp.TidakDitemukan
  val penghuni = penghuniRepository.observePenghuniById(tagihan.penghuniId).first()
      ?: return PratinjauWhatsApp.TidakDitemukan
  ```
- Cara menjelaskan: Tagihan atau penghuni bisa saja tidak ada, misalnya data terhapus lewat restore. Saya tidak memakai `!!`. Saya memakai `?: return` supaya hasilnya `TidakDitemukan` dan layar menampilkan pesan, bukan crash. Argumen rute memakai `requireNotNull` dengan pesan yang jelas.

## Kontribusi ke 2.2 Coverage Checklist
| No | Topik | Class / file / fungsi di fitur ini | Cara menjelaskan |
|---|---|---|---|
| 1 | Kotlin essentials | `SusunPesanWhatsApp.invoke` (`when` per status); `SiapkanPengingatWhatsApp.invoke` (`if` untuk lunas, `if/else` untuk nomor valid) | Aturan memilih template dan jenis hasil ditulis dengan `when` dan `if`. |
| 2 | OOP | sealed `PratinjauWhatsApp`; `PratinjauWhatsAppViewModel` → `BaseViewModel`; `PenyediaTanggal.sekarang()` (override di `PenyediaTanggalSistem`, `FakePenyediaTanggal`); `CatatWaktuDiingatkan.invoke` (`?: return false`) | Sealed, pewarisan, override, dan null safety dipakai nyata. |
| 3 | Data class, enum, companion, extension, collections | `DataPesanWhatsApp`, `PratinjauWhatsAppUiState` (data class); `object TautanWhatsApp`; `LocalDateTime.formatWaktu()` (extension di `util/Extensions.kt`); `TagihanItemUi.bisaDiingatkan` (properti turunan) | Data pesan dikelompokkan di data class, format waktu berupa extension. |
| 4 | Lambda, higher-order, scope functions | `SusunPesanWhatsApp.isiPlaceholder` (`replace` berantai); `SiapkanPengingatWhatsApp` (`firstOrNull { }`, `?.let`); `PratinjauWhatsAppContent(onBukaWhatsApp: (PratinjauWhatsApp.Siap) -> Unit, ...)` | Aksi layar dikirim sebagai lambda, pencarian data memakai `firstOrNull`. |
| 5 | Compose basics | `PratinjauWhatsAppContent` (`Button`, `OutlinedButton`, `onClick`); `TagihanScreen.kt — KartuTagihan` (`OutlinedButton` WhatsApp) | Dua tombol di layar pratinjau dan satu di tiap kartu tagihan. |
| 6 | Layout | `PratinjauWhatsAppContent` (`Scaffold`, `TopAppBar`, `SnackbarHost`, `Card`, `Column`, `Box`); `IsiPratinjau` (`verticalScroll`) | Kerangka Scaffold dengan dua kartu: info penerima dan isi pesan. |
| 7 | State | `PratinjauWhatsAppContent(uiState, ...)` stateless (state hoisting); `PratinjauWhatsAppScreen` (`remember { SnackbarHostState() }`) | Isi layar tidak memegang state, semuanya dari ViewModel. |
| 9 | UI/UX | `whatsapp_nomor_tidak_valid` (galat berupa teks, bukan hanya warna); tombol `heightIn(min = Dimens.UkuranSentuhMinimum)`; `contentDescription` tombol kembali; keadaan `SudahLunas` dan `TidakDitemukan` punya teks sendiri | Pemilik selalu tahu kenapa WhatsApp belum bisa dibuka. |
| 10 | MVVM | `PratinjauWhatsAppViewModel` + `PratinjauWhatsAppScreen` + use case `SiapkanPengingatWhatsApp`, `SusunPesanWhatsApp`, `CatatWaktuDiingatkan` | Aturan pesan ada di domain, layar hanya menampilkan. |
| 11 | UI State + StateFlow | `PratinjauWhatsAppViewModel._uiState` / `uiState`; `catatDiingatkan()` memuat ulang state setelah mencatat | Layar membaca satu `uiState`, aksi dikirim ke ViewModel. |
| 12 | Navigation | `Screen.PratinjauWhatsApp` (argumen `tagihanId`, `buatRute`); `KostKuNavHost` (`composable` dengan `navArgument`); `SavedStateHandle` + `requireNotNull` di ViewModel | Dari kartu tagihan membuka pratinjau dengan id tagihan. |
| 13 | Coroutines | `SiapkanPengingatWhatsApp.invoke` dan `CatatWaktuDiingatkan.invoke` (`suspend`); `PratinjauWhatsAppViewModel.muat` dan `catatDiingatkan` (`launchSafely`, `onError`) | Pemuatan data suspend, galat ditangkap `launchSafely`. |
| 15 | Repository Pattern | `SiapkanPengingatWhatsApp` bergantung pada interface `TagihanRepository`, `PembayaranRepository`, `PenghuniRepository`, `KamarRepository`, `SettingsRepository`; `CatatWaktuDiingatkan` pada `TagihanRepository` | Use case tidak tahu Room, hanya kontrak repository. |
| 16 | Room | `CatatWaktuDiingatkan` memanggil `TagihanRepository.ubah` untuk mengisi `Tagihan.terakhirDiingatkan` | Waktu diingatkan tersimpan di tabel tagihan. |
| 17 | DataStore | `SiapkanPengingatWhatsApp` membaca `namaKos`, `templatePesanMenunggak`, `templatePesanSebelumJatuhTempo` dari `SettingsRepository.pengaturan` | Template pesan diambil dari pengaturan yang disimpan di DataStore. |
| 20 | Automated test | `SusunPesanWhatsAppTest` (5), `SiapkanPengingatWhatsAppTest` (7), `CatatWaktuDiingatkanTest` (2), `TautanWhatsAppTest` (2) | 16 tes baru untuk aturan pesan, BR-16, BR-17, dan format tautan. |

Baris 14 sampai 19 lain dan 21 tidak disentuh F-12. Intent `ACTION_VIEW` ke WhatsApp bukan fitur perangkat yang butuh izin, jadi tidak dihitung di baris 18.

## Persiapan tanya jawab
1. **Apakah aplikasi mengirim pesan WhatsApp sendiri?**
   - Tidak. `bukaWhatsApp()` hanya membuka `wa.me` dengan pesan terisi; pemilik menekan kirim sendiri (BR-17). Karena itu tidak ada status "terkirim", hanya waktu terakhir diingatkan.
2. **Kenapa tombol tidak disembunyikan kalau nomor HP tidak valid?**
   - Itu keputusan tim Q-11: tombol tetap tampil dan pemilik diminta melengkapi nomor. `SiapkanPengingatWhatsApp` mengembalikan `NomorTidakValid`, dan pesan tetap bisa disalin.
3. **Bagaimana nomor 0812... jadi format WhatsApp?**
   - `PhoneNumberFormatter.keFormat62()` dari F-02 mengubahnya menjadi 62812...; hasilnya dimasukkan ke `TautanWhatsApp.buat()`.
4. **Kenapa logika pesan ada di domain, bukan di Composable?**
   - Supaya bisa dites tanpa Android. `SusunPesanWhatsAppTest` dan `SiapkanPengingatWhatsAppTest` berjalan sebagai unit test biasa.
5. **Bagaimana penghuni yang sudah check-out?**
   - Tetap bisa diingatkan selama masih menunggak (BR-16), karena penghuni dicari lewat `observePenghuniById` tanpa syarat aktif. Tesnya: `penghuni check-out yang masih menunggak tetap bisa diingatkan`.
6. **Bagaimana kalau WhatsApp tidak terpasang?**
   - Jika tidak ada aplikasi yang bisa membuka tautan, `ActivityNotFoundException` ditangkap, pesan disalin otomatis ke clipboard, dan snackbar memberi tahu (FR-40). Tombol Salin Pesan juga selalu ada.

## Hasil verifikasi
| Perintah | Hasil |
|---|---|
| ./gradlew assembleDebug | Sukses (2026-12-20) |
| ./gradlew testDebugUnitTest | Sukses; 153 tes lulus, 0 gagal (16 di antaranya tes F-12) |

Uji manual di perangkat (SC-15) belum dijalankan.

## Temuan
- `!!` di kode: tidak ada (grep seluruh `app/src/main`, 0 hasil)
- State yang tidak private: tidak ada (`MutableStateFlow` di `PratinjauWhatsAppViewModel` private)
- Catatan: tidak ada Compose UI test untuk layar pratinjau. `PengaturanScreen` (F-08, bukan F-12) memakai `.padding(16.dp)`, bukan token tema; sudah dicatat sebelumnya.
