# Bukti Requirement: F-08 Pengaturan Aplikasi

- Tanggal: 2026-12-28
- Pengerja: Aulia Fakhirah Hendraini (git user: auliafakhirah)
- Branch/commit: `feature/F-08-pengaturan` (`48cb557` PR #16, `f0b0452`, `6182ceb`, `6e20994`, PR #22)
- FR/BR/SC terkait: FR-15, FR-16, FR-22, FR-37 (template pesan), BR-08, BR-09, SC-12, UC-15, keputusan D-04, D-10, D-12

## Ringkasan fitur
F-08 menyediakan halaman Pengaturan (`Screen.Pengaturan`) untuk mengatur jatuh tempo default (1–28), status aktif pengingat, jumlah hari sebelum jatuh tempo, jam notifikasi, tema aplikasi (Terang, Gelap, Ikuti Sistem), nama kos, dan template pesan WhatsApp. Seluruh preferensi disimpan secara lokal menggunakan Jetpack DataStore Preferences sehingga tetap offline-first dan otomatis diterapkan ulang (termasuk tema di `MainActivity` dan penjadwalan harian melalui kontrak `JadwalPengingat`). Di PR ini juga ditambahkan layar `NotifikasiScreen` (`Screen.Notifikasi`), integrasi `BackupCard` (F-10) di kartu Manajemen Data Lokal, serta unit test untuk `PengaturanViewModel` dan `NotifikasiViewModel`.

## Kontribusi ke 2.1 OOP
| Konsep | Ada di fitur ini? | Class / file | Alasan satu kalimat |
|---|---|---|---|
| Interface / abstract class | Ya | `SettingsRepository` (`domain/repository/SettingsRepository.kt`); `JadwalPengingat` (`worker/JadwalPengingat.kt`) | Memisahkan kontrak penyimpanan pengaturan dan penjadwalan pengingat dari DataStore dan WorkManager. |
| Implementasi konkret #1 | Ya | `SettingsDataStore` (`data/preferences/SettingsDataStore.kt`); `PenjadwalPengingat` (`worker/PenjadwalPengingat.kt`) | Implementasi produksi memakai DataStore Preferences dan WorkManager. |
| Implementasi konkret #2 | Ya | `FakeSettingsRepository` (`data/fake/FakeSettingsRepository.kt`); `FakeJadwalPengingat` (`data/fake/FakeJadwalPengingat.kt`) | Implementasi in-memory untuk unit test (`PengaturanViewModelTest`) tanpa Android. |
| Inheritance (base → subclass) | Ya | `BaseViewModel` → `PengaturanViewModel` (`ui/pengaturan/PengaturanViewModel.kt`), `NotifikasiViewModel` (`ui/notifikasi/NotifikasiViewModel.kt`) | Mewarisi `launchSafely` dan kanal `UiEvent` sehingga penanganan galat tidak ditulis ulang. |
| Visibility modifier | Ya | `PengaturanViewModel._uiState`, `NotifikasiViewModel._uiState`, `SettingsDataStore.Keys`, `FakeJadwalPengingat` (`private set`) | Mutable state, kunci Preferences, dan setter pelacak tes disembunyikan dari pemanggil luar. |
| Null safety | Ya | `PengaturanScreen.kt` (`toIntOrNull()?.let`, `runCatching { LocalTime.parse(jam) }.getOrNull()?.let`), `FakeJadwalPengingat.jamTerjadwal: LocalTime?` | Parsing input angka/jam dan status jadwal yang bisa dibatalkan ditangani aman tanpa `!!`. |

### Interface & Implementasi Konkret (`JadwalPengingat`)
- Potongan kode (`worker/JadwalPengingat.kt`):
  ```kotlin
  interface JadwalPengingat {
      fun jadwalkanPengingatHarian(jamNotifikasi: LocalTime)

      fun batalkanPengingatHarian()

      fun jalankanSekarang()
  }
  ```
- Cara menjelaskan: `PengaturanViewModel` tidak bergantung langsung pada `WorkManager`, melainkan pada interface `JadwalPengingat`. Di aplikasi, Hilt menyuntikkan `PenjadwalPengingat`, sedangkan di `PengaturanViewModelTest` kita memakai `FakeJadwalPengingat` untuk memeriksa apakah jadwal diperbarui atau dibatalkan tanpa Android.

### Inheritance & Visibility modifier
- Potongan kode (`ui/pengaturan/PengaturanViewModel.kt`):
  ```kotlin
  @HiltViewModel
  class PengaturanViewModel @Inject constructor(
      private val settingsRepository: SettingsRepository,
      private val jadwalPengingat: JadwalPengingat,
  ) : BaseViewModel() {

      private val _uiState = MutableStateFlow(PengaturanUiState())
      val uiState: StateFlow<PengaturanUiState> = _uiState.asStateFlow()
  ```
- Cara menjelaskan: `PengaturanViewModel` (dan `NotifikasiViewModel`) mewarisi `BaseViewModel` agar bisa memakai `launchSafely` dan `kirimEvent`. Sementara `_uiState` dibuat `private` dan hanya `uiState` read-only yang dibuka ke layar, sehingga alur data tetap satu arah.

### Null safety
- Potongan kode (`ui/pengaturan/PengaturanScreen.kt`):
  ```kotlin
  jatuhTempo.toIntOrNull()?.let {
      viewModel.ubahJatuhTempoDefault(it)
  }
  ```
- Cara menjelaskan: Karena input dari `OutlinedTextField` berupa `String`, teks bisa saja bukan angka. Dengan `toIntOrNull()?.let`, nilai hanya dikirim ke ViewModel jika berhasil diubah menjadi `Int`, sehingga tidak memicu `NumberFormatException` atau memakai `!!`.

## Kontribusi ke 2.2 Coverage Checklist
| No | Topik | Class / file / fungsi di fitur ini | Cara menjelaskan |
|---|---|---|---|
| 1 | Kotlin essentials | `MainActivity.kt` (`when (pengaturan.tema)`); `PengaturanViewModel.kt` (`if (nilai in 1..28)`, `if (nilai >= 0)`) | Percabangan `when` memilih mode tema dan `if` membatasi rentang jatuh tempo serta hari pengingat. |
| 2 | OOP | `SettingsRepository` + 2 impl; `JadwalPengingat` + `PenjadwalPengingat` / `FakeJadwalPengingat`; `BaseViewModel` → `PengaturanViewModel`, `NotifikasiViewModel` | Kontrak interface, dua implementasi, pewarisan, enkapsulasi (`private`/`private set`), dan null safety diterapkan langsung. |
| 3 | Data class & enum | `Pengaturan` (`domain/model/Pengaturan.kt`), `TemaAplikasi` (`TERANG`, `GELAP`, `SISTEM`), `PengaturanUiState`, `NotifikasiUiState` | Seluruh preferensi dikelompokkan dalam data class dengan nilai default di `companion object`. |
| 4 | Lambda, higher-order, scope functions | `SettingsRepository.perbarui(transform: (Pengaturan) -> Pengaturan)`; `PengaturanScreen.kt` (`?.let`) | Pembaruan pengaturan memakai fungsi higher-order sehingga setiap perubahan cukup memakai `.copy(...)`. |
| 5 | Compose basics | `PengaturanScreen.kt` (`OutlinedTextField`, `Button`, `Switch`, `TombolTema`) | Menyediakan form pengaturan tagihan, pengingat, tema, dan pesan WhatsApp. |
| 6 | Layout | `PengaturanScreen.kt` (`Scaffold`, `TopAppBar`, `SnackbarHost`, `Card`, `Row`, `Column`, `verticalScroll`) | Menyusun halaman dalam empat kartu utama plus kartu Manajemen Data Lokal (`BackupCard`). |
| 7 | State | `PengaturanScreen.kt` (`remember(pengaturan.jatuhTempoDefault) { mutableStateOf(...) }`, dst.) | Field input disinkronkan ulang saat nilai dari DataStore berubah. |
| 8 | LazyColumn, Card, theme | `NotifikasiScreen.kt` (`LazyColumn`, `Card`); `MainActivity.kt` (`KostKuTheme(darkTheme = darkTheme)`) | Daftar notifikasi dirender dengan `LazyColumn` dan tema aplikasi mengikuti pengaturan tersimpan. |
| 10 | MVVM | `PengaturanScreen.kt` + `PengaturanViewModel.kt` + `PengaturanUiState`; `NotifikasiScreen.kt` + `NotifikasiViewModel.kt` | Perubahan preferensi diproses di ViewModel, layar hanya menampilkan state dan mengirim aksi. |
| 11 | UI State + StateFlow + UDF | `PengaturanViewModel._uiState` / `uiState`; `NotifikasiViewModel._uiState` / `uiState` | State tunggal mengalir dari ViewModel ke layar melalui `StateFlow`. |
| 12 | Navigation | `Screen.Pengaturan` dan `Screen.Notifikasi` (`ui/navigation/Screen.kt`, `KostKuNavHost.kt`) | Tab Pengaturan dan pintasan layar Notifikasi terdaftar di `KostKuNavHost`. |
| 13 | Coroutines & Flow | `PengaturanViewModel.init` (`launchSafely`, `collect`); `NotifikasiViewModel.muatNotifikasi` (`launchSafely` dengan `onError`); `SettingsDataStore.pengaturan` (`Flow`, `catch`) | Pembacaan DataStore bersifat reaktif dan galat ditangani aman tanpa crash. |
| 15 | Repository Pattern | `SettingsRepository`, `SettingsDataStore`, `FakeSettingsRepository`; `JadwalPengingat`, `PenjadwalPengingat`, `FakeJadwalPengingat` | Fitur tidak bergantung langsung pada API Android DataStore maupun WorkManager. |
| 17 | DataStore (Preferences) / offline-first | `SettingsDataStore.kt`, `PengaturanViewModel.kt`, `MainActivity.kt` | **Bukti utama DataStore**: semua preferensi disimpan lokal dan tetap terbaca tanpa internet. |
| 19 | WorkManager dan/atau Notification | `PengaturanViewModel.kt` (`jadwalPengingat.jadwalkanPengingatHarian`, `batalkanPengingatHarian`, `jalankanSekarang`) | Mengaktifkan/mematikan pengingat atau mengganti jam otomatis memperbarui jadwal WorkManager. |
| 20 | Automated test | `PengaturanViewModelTest.kt` (5 tes), `NotifikasiViewModelTest.kt` (3 tes), `PeriksaDanKirimPengingatTest.kt` (+1 tes D-12) | Menguji validasi BR-08, penjadwalan ulang/pembatalan pengingat (FR-16), tema/template (FR-22, FR-37), dan daftar notifikasi (D-12). |

## Persiapan tanya jawab
1. **Kenapa pengaturan disimpan di DataStore Preferences, bukan di Room?**
   - Karena data pengaturan hanya berupa beberapa pasangan kunci–nilai sederhana (bukan tabel relasional). DataStore lebih ringan, aman untuk operasi asinkron lewat `Flow`, dan sesuai rekomendasi Android.
2. **Apakah mengubah jatuh tempo default ikut mengubah penghuni lama (BR-08)?**
   - Tidak. `ubahJatuhTempoDefault()` hanya memperbarui preferensi default di DataStore. Nilai itu hanya dibaca saat `CheckInViewModel` membuka form penghuni baru; penghuni dan tagihan lama tetap memakai nilai sebelumnya.
3. **Kenapa jatuh tempo dibatasi 1–28?**
   - Karena semua bulan (termasuk Februari non-kabisat) selalu memiliki tanggal 1 sampai 28, sehingga tanggal jatuh tempo bulanan selalu valid tanpa perlu penyesuaian khusus akhir bulan.
4. **Bagaimana perubahan tema langsung mengubah tampilan aplikasi?**
   - `MainActivity` mengamati `settingsRepository.pengaturan` dengan `collectAsState` lalu meneruskan hasil `when (pengaturan.tema)` ke `KostKuTheme(darkTheme = darkTheme)`.
5. **Kapan jadwal WorkManager pengingat diperbarui?**
   - Di blok `init` `PengaturanViewModel`: setiap kali `pengingatAktif` atau `jamNotifikasi` berubah (atau saat pertama kali dimuat), ViewModel memanggil `jadwalkanPengingatHarian()` jika aktif, atau `batalkanPengingatHarian()` jika nonaktif.
6. **Bagaimana cara mengetes `PengaturanViewModel` tanpa WorkManager sungguhan?**
   - Memakai interface `JadwalPengingat` yang diimplementasikan oleh `FakeJadwalPengingat` di `PengaturanViewModelTest`, sehingga jadwal terakhir dan jumlah pemanggilan dapat diperiksa di memori.

## Hasil verifikasi
| Perintah | Hasil |
|---|---|
| ./gradlew assembleDebug | Sukses sebelum pull `6e20994` (`BUILD SUCCESSFUL in 1m 40s`, 2026-12-28) |
| ./gradlew testDebugUnitTest | 159 tes lulus sebelum pull `6e20994`; setelah pull `main` (`165056c`) ada 9 tes baru (`PengaturanViewModelTest` 5, `NotifikasiViewModelTest` 3, `PeriksaDanKirimPengingatTest` +1) — jalankan ulang di Android Studio untuk memastikan seluruh 168 tes lulus |

## Temuan
- `!!` di kode: tidak ada (0 temuan di `app/src/main/java`).
- State yang tidak private: tidak ada (`_uiState` di `PengaturanViewModel` dan `NotifikasiViewModel` semuanya `private`).
- Catatan kode (aturan `AGENTS.md`):
  - `PengaturanScreen.kt` (12 titik) dan `NotifikasiScreen.kt` masih memakai ukuran `.dp` hardcode, dan sebagian besar teks UI belum dipindahkan ke `res/values/strings.xml`.
  - `PengaturanScreen.kt` masih memakai `collectAsState()` (sebaiknya `collectAsStateWithLifecycle()`).
  - Input yang tidak valid (jatuh tempo di luar `1..28`, `hariSebelum < 0`, atau format jam salah) saat ini diabaikan diam-diam tanpa pesan galat di bawah kolom input.
