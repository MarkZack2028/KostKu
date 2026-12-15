# Bukti Requirement: M0 Fondasi

- Tanggal: 2026-12-15
- Pengerja: MarkZack2028 (Niko Aditya Alansyah)
- Branch/commit: `feature/M0-fondasi` / `09eb981` (PR #3)
- FR/BR/SC terkait: BR-06, BR-07, BR-14; keputusan Q-02, D-01, D-11, T-01, T-02. Skenario SC-06 diuji di tingkat repository Fake.

## Ringkasan fitur
Milestone 0 membangun fondasi bersama: model domain, lima interface repository beserta implementasi Room dan Fake, database Room dengan lima entity dan DAO, pengaturan di DataStore, Hilt, `BaseViewModel`, rute navigasi, dan bottom navigation lima tab. Layar setiap fitur masih berupa `PlaceholderScreen`.

## Kontribusi ke 2.1 OOP
| Konsep | Ada di fitur ini? | Class / file | Alasan satu kalimat |
|---|---|---|---|
| Interface / abstract class | Ya | `domain/repository/KamarRepository.kt — KamarRepository`; `ui/base/BaseViewModel.kt — BaseViewModel` (abstract) | UI dan domain bergantung pada kontrak, bukan pada Room |
| Implementasi konkret | Ya | `data/repository/KamarRepositoryImpl.kt — KamarRepositoryImpl`; `data/fake/FakeKamarRepository.kt — FakeKamarRepository` | Satu kontrak, dua cara menyimpan data: Room untuk aplikasi, memori untuk tes dan preview |
| Inheritance (base → subclass) | Sebagian | `KostDatabase : RoomDatabase`; `BaseViewModel : ViewModel`. Subclass `BaseViewModel` di kode utama baru dibuat fitur berikutnya; di tes ada `BaseViewModelTest.ContohViewModel` | Penanganan galat coroutine dan kanal event cukup ditulis sekali di induk |
| Visibility modifier | Ya | `ui/base/BaseViewModel.kt — _events` (private); `data/local/Mappers.kt` (internal); `data/preferences/SettingsDataStore.kt — Keys` (private object); `TagihanRepositoryImpl.ID_DUPLIKAT` (private) | Detail implementasi tidak bisa dipakai dari luar lapisannya |
| Null safety | Ya | `TagihanRepository.tambahJikaBelumAda` mengembalikan `Long?`; `KostTypeConverters` memakai `?.let`; `SettingsDataStore.toPengaturan` memakai `?:` | Nilai yang memang bisa kosong ditandai di tipe, lalu ditangani tanpa `!!` |

### Interface / abstract class
- Potongan kode (`domain/repository/KamarRepository.kt`):
  ```kotlin
  interface KamarRepository {
      fun observeKamar(termasukArsip: Boolean = false): Flow<List<Kamar>>
      fun observeKamarById(id: Long): Flow<Kamar?>
      suspend fun isNomorKamarDipakai(nomorKamar: String): Boolean
      suspend fun tambah(kamar: Kamar): Long
      suspend fun ubah(kamar: Kamar)
      suspend fun arsipkan(id: Long)
      suspend fun hapusPermanen(id: Long)
  }
  ```
- Cara menjelaskan: Interface ini daftar kemampuan yang dibutuhkan layar kamar, tanpa peduli datanya disimpan di mana. ViewModel hanya mengenal interface ini, jadi penyimpanannya bisa diganti tanpa mengubah ViewModel. Empat repository lain memakai pola yang sama.

### Implementasi konkret
- Potongan kode (`data/repository/KamarRepositoryImpl.kt` dan `data/fake/FakeKamarRepository.kt`):
  ```kotlin
  class KamarRepositoryImpl @Inject constructor(
      private val dao: KamarDao,
  ) : KamarRepository {
      override fun observeKamar(termasukArsip: Boolean): Flow<List<Kamar>> =
          dao.observeSemua(termasukArsip).map { daftar -> daftar.map { it.toDomain() } }

  class FakeKamarRepository(awal: List<Kamar> = emptyList()) : KamarRepository {
      private val data = MutableStateFlow(awal)
  ```
- Cara menjelaskan: `KamarRepositoryImpl` menyimpan data ke database Room di HP. `FakeKamarRepository` menyimpan data di memori, sehingga unit test berjalan cepat tanpa emulator. Hilt memasang versi Room di aplikasi lewat `RepositoryModule`.

### Inheritance (base → subclass)
- Potongan kode (`ui/base/BaseViewModel.kt`):
  ```kotlin
  abstract class BaseViewModel : ViewModel() {
      private val _events = Channel<UiEvent>(Channel.BUFFERED)
      val events: Flow<UiEvent> = _events.receiveAsFlow()

      /** Pesan yang ditampilkan jika galat tidak punya pesan sendiri. Subclass boleh mengganti. */
      protected open val pesanGalatUmum: String = "Terjadi kesalahan. Coba lagi."
  ```
- Cara menjelaskan: Semua ViewModel fitur nanti menurunkan `BaseViewModel`. Alasannya, cara menangkap galat dan mengirim pesan ke layar sama untuk semua fitur, jadi cukup ditulis sekali di induk. Subclass bisa mengganti pesan galat umum karena properti itu `open`.

### Visibility modifier
- Potongan kode (`data/local/Mappers.kt`):
  ```kotlin
  // Mapper dibuat internal: hanya lapisan data yang perlu tahu bentuk entity Room.

  internal fun KamarEntity.toDomain() = Kamar(id, nomorKamar, tarifBulanan, catatan, isArsip)
  internal fun Kamar.toEntity() = KamarEntity(id, nomorKamar, tarifBulanan, catatan, isArsip)
  ```
- Cara menjelaskan: Kanal `_events` di `BaseViewModel` dibuat private, dan yang dibuka ke layar hanya `events` yang tidak bisa dikirimi data dari luar. Mapper entity dibuat internal supaya bentuk tabel Room tidak dipakai langsung oleh UI.

### Null safety
- Potongan kode (`data/repository/TagihanRepositoryImpl.kt`):
  ```kotlin
  override suspend fun tambahJikaBelumAda(tagihan: Tagihan): Long? =
      dao.insertAbaikanDuplikat(tagihan.toEntity()).takeIf { it != ID_DUPLIKAT }
  ```
- Cara menjelaskan: Kalau tagihan untuk penghuni dan bulan yang sama sudah ada, Room mengembalikan -1. Kami ubah menjadi null, sehingga pemanggil wajib memeriksa hasilnya. Di seluruh kode utama tidak ada `!!`.

## Kontribusi ke 2.2 Coverage Checklist
| No | Topik | Class / file / fungsi di fitur ini | Cara menjelaskan |
|---|---|---|---|
| 1 | Kotlin essentials | `data/fake/FakeTagihanRepository.kt — tambahJikaBelumAda` (`if`, `return`, `val`/`var`) | Fungsi memeriksa duplikat dulu, baru menambah data |
| 2 | OOP | `KamarRepository`, `KamarRepositoryImpl` (`override`), `BaseViewModel`, `Mappers.kt` (internal) | Interface, abstract class, override, dan visibility dipakai di fondasi |
| 3 | Data class, enum, companion, extension, collections | `domain/model/Kamar.kt — Kamar`; `domain/model/Enums.kt — StatusTagihan`; `Pengaturan.Companion`; `Mappers.kt — toDomain()` | Model berupa data class, status berupa enum, dan mapper berupa extension function |
| 4 | Lambda, higher-order, map/filter/sortedBy | `SettingsRepository.perbarui(transform)`; `FakeKamarRepository.observeKamar` (`filter`, `sortedBy`); `FakePembayaranRepository.observeTotalDibayarPerTagihan` (`groupBy`, `sumOf`) | `perbarui` menerima fungsi sebagai parameter untuk mengubah pengaturan |
| 5 | Compose basics (sebagian) | `ui/KostKuRoot.kt — KostKuRoot` (`@Composable`, `Modifier`, `onClick`) | Event klik tab diteruskan ke NavController. Button dan TextField menyusul di form fitur |
| 6 | Layout (sebagian) | `KostKuRoot` (`Scaffold`, `NavigationBar`); `PlaceholderScreen` (`Box`) | Scaffold menjadi kerangka setiap layar |
| 8 | Tema Material 3 (sebagian) | `ui/theme/Theme.kt — KostKuTheme`; `ui/theme/Dimens.kt — Dimens` | Ukuran diambil dari token, bukan ditulis langsung di layar |
| 10 | MVVM (sebagian) | `ui/base/BaseViewModel.kt — BaseViewModel` | Fondasi ViewModel sudah ada, ViewModel fitur menyusul |
| 12 | Navigation Compose | `ui/navigation/KostKuNavHost.kt — KostKuNavHost`; `ui/navigation/Screen.kt — Screen.DetailKamar.buatRute`; `navArgument(..., NavType.LongType)` | Setiap layar punya rute, dan rute detail membawa argumen id |
| 13 | Coroutines | `BaseViewModel.launchSafely` (`viewModelScope`, `try/catch`, `CancellationException`); `suspend fun` di semua DAO | Galat ditangkap di satu tempat, tetapi pembatalan coroutine tetap diteruskan |
| 14 | Sumber data lokal (justifikasi) | `data/local/KostDatabase.kt — KostDatabase` | KostKu offline penuh, jadi data disimpan di Room, bukan REST API |
| 15 | Repository Pattern | `domain/repository/*`, `data/repository/*`, `di/RepositoryModule.kt` | Layar meminta data ke repository, bukan langsung ke database |
| 16 | Room | `KostDatabase`; `data/local/entity/TagihanEntity.kt` (index unik); `data/local/dao/PembayaranDao.kt — simpanDenganAlokasi` (`@Transaction`) | Lima tabel dengan foreign key; DAO mengembalikan `Flow` agar layar ikut berubah saat data berubah |
| 17 | DataStore / offline-first | `data/preferences/SettingsDataStore.kt — SettingsDataStore` | Pengaturan disimpan di DataStore, terpisah dari database |
| 19 | WorkManager (sebagian) | `KostKuApp.kt — KostKuApp.workManagerConfiguration` (`HiltWorkerFactory`) | Konfigurasi siap; worker dibuat di F-05 dan F-11 |
| 20 | Automated test | `KostTypeConvertersTest`, `FakeRepositoryTest`, `BaseViewModelTest` (10 tes) | Tes memastikan format tanggal, tolak tagihan ganda, alokasi pembayaran, dan penanganan galat |

## Persiapan tanya jawab
- **Kenapa interface repository punya dua implementasi?** Versi Room dipakai aplikasi, versi Fake dipakai unit test dan preview. ViewModel tidak perlu tahu versi mana yang sedang dipakai.
- **Kenapa status tagihan tidak ada di tabel?** Status berubah sendiri seiring waktu (BELUM menjadi MENUNGGAK setelah jatuh tempo), jadi selalu dihitung dari nominal, total bayar, dan tanggal (BR-07).
- **Bagaimana mencegah tagihan ganda?** Ada index unik `(penghuniId, periode)` di `TagihanEntity`, dan `tambahJikaBelumAda` mengembalikan null jika tagihan sudah ada.
- **Kenapa pembayaran memakai tabel alokasi?** Satu pembayaran bisa melunasi beberapa bulan. Tanggal, metode, dan foto cukup disimpan sekali, lalu nominalnya dibagi per tagihan (keputusan Q-02).
- **Kenapa tanggal bisa memakai LocalDate padahal minSdk 24?** Core library desugaring diaktifkan di `app/build.gradle.kts`, sehingga `java.time` tersedia di Android lama.
- **Apa gunanya Hilt?** Hilt membuat objek database dan repository sekali, lalu memberikannya ke kelas yang membutuhkan, jadi kita tidak membuat objek itu manual di setiap layar.

## Hasil verifikasi
| Perintah | Hasil |
|---|---|
| ./gradlew assembleDebug | Berhasil (`app-debug.apk`), skema Room di `app/schemas/` |
| ./gradlew testDebugUnitTest | 10 tes, 0 gagal (`KostTypeConvertersTest` 4, `FakeRepositoryTest` 4, `BaseViewModelTest` 2) |

## Temuan
- `!!` di kode: tidak ada.
- State yang tidak private: tidak ada. Semua `MutableStateFlow` (hanya di `data/fake/*`) bersifat private.
