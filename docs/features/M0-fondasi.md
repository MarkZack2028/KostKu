# M0: Fondasi

| | |
|---|---|
| Pemilik | Niko Aditya Alansyah |
| Branch / PR | `feature/M0-fondasi` / (tautan PR) |
| Status | Selesai, menunggu review |
| Tanggal selesai | 2026-12-15 |

## 1. Ringkasan

Fondasi bersama agar F-01 sampai F-12 bisa dikerjakan paralel. Isinya: paket `com.kostku`, Hilt, database Room dengan semua entity dan DAO dari ERD, semua interface repository beserta implementasi Room dan Fake, pengaturan di DataStore, `BaseViewModel`, rute navigasi, bottom navigation 5 tab, dan token ukuran tema. Setiap tab dan rute masih menampilkan `PlaceholderScreen` yang menyebut fitur pemiliknya.

## 2. Referensi PRD dan keputusan

| Jenis | ID |
|---|---|
| Milestone | `FEATURE_ASSIGNMENT.md` §2 |
| ERD | Kamar, Penghuni, Tagihan, Pembayaran, AlokasiPembayaran, Pengaturan |
| Aturan bisnis yang dijaga di lapisan data | BR-06 (periode `YYYY-MM`), BR-07 (status tidak disimpan), BR-14 (`UNIQUE(penghuniId, periode)`) |
| Keputusan | Q-02 (alokasi pembayaran), D-01 (enum 3 nilai), D-02 (`buildConfig` aktif), D-11 (`Screen.Rekap`), T-01 (`com.kostku`), T-02 (Hilt) |

## 3. Cara kerja

1. `KostKuApp` (`@HiltAndroidApp`) menyiapkan Hilt dan WorkManager dengan `HiltWorkerFactory`.
2. `MainActivity` (`@AndroidEntryPoint`) menampilkan `KostKuRoot`: `Scaffold` dengan `NavigationBar` dari `TabUtama` dan `KostKuNavHost`.
3. ViewModel fitur nanti menurunkan `BaseViewModel`, menerima interface repository lewat Hilt, dan memakai `launchSafely` untuk memanggil repository.
4. `RepositoryModule` menghubungkan setiap interface ke implementasi Room (`*RepositoryImpl`) atau DataStore (`SettingsDataStore`).
5. Implementasi Room memetakan entity ke model domain dengan fungsi `toDomain()` dan `toEntity()` di `Mappers.kt`.

## 4. File dan kelas

| File | Kelas / fungsi | Peran |
|---|---|---|
| `KostKuApp.kt` | `KostKuApp` | Application Hilt, konfigurasi WorkManager |
| `MainActivity.kt` | `MainActivity` | Activity tunggal |
| `domain/model/*.kt` | `Kamar`, `Penghuni`, `Tagihan`, `Pembayaran`, `AlokasiPembayaran`, `Pengaturan`, `TotalDibayar`, enum `StatusKamar`, `StatusTagihan`, `MetodePembayaran`, `TemaAplikasi` | Model domain. Uang `Long`, tanggal `LocalDate`, periode `YearMonth` |
| `domain/repository/*.kt` | `KamarRepository`, `PenghuniRepository`, `TagihanRepository`, `PembayaranRepository`, `SettingsRepository` | Kontrak data |
| `data/local/KostDatabase.kt` | `KostDatabase` | Database Room versi 1, skema di `app/schemas/` |
| `data/local/KostTypeConverters.kt` | `KostTypeConverters` | `LocalDate`, `YearMonth`, `LocalDateTime` ↔ teks ISO |
| `data/local/entity/*.kt` | `KamarEntity`, `PenghuniEntity`, `TagihanEntity`, `PembayaranEntity`, `AlokasiPembayaranEntity` | Tabel Room dengan foreign key dan index |
| `data/local/dao/*.kt` | `KamarDao`, `PenghuniDao`, `TagihanDao`, `PembayaranDao` (`simpanDenganAlokasi` dengan `@Transaction`), `AlokasiPembayaranDao` (`observeTotalPerTagihan`) | Query dan CRUD |
| `data/local/Mappers.kt` | `toDomain()`, `toEntity()` (internal) | Konversi entity ↔ domain |
| `data/repository/*.kt` | `KamarRepositoryImpl`, `PenghuniRepositoryImpl`, `TagihanRepositoryImpl`, `PembayaranRepositoryImpl` | Implementasi #1 (Room) |
| `data/preferences/SettingsDataStore.kt` | `SettingsDataStore` | Implementasi pengaturan dengan DataStore |
| `data/fake/*.kt` | `FakeKamarRepository`, `FakePenghuniRepository`, `FakeTagihanRepository`, `FakePembayaranRepository`, `FakeSettingsRepository` | Implementasi #2 (di memori) untuk tes dan preview |
| `di/*.kt` | `DatabaseModule`, `DataStoreModule`, `RepositoryModule` | Modul Hilt |
| `ui/base/BaseViewModel.kt` | `BaseViewModel` (`launchSafely`, `kirimEvent`, `events`) | Induk semua ViewModel |
| `ui/base/UiEvent.kt` | `UiEvent` (`TampilkanPesan`, `Navigasi`, `Kembali`) | Event sekali jalan |
| `ui/navigation/Screen.kt` | `Screen` (sealed) | Semua rute, termasuk rute berargumen dengan `buatRute(...)` |
| `ui/navigation/TabUtama.kt` | `TabUtama` (enum) | Lima tab bottom navigation |
| `ui/navigation/KostKuNavHost.kt` | `KostKuNavHost` | `NavHost` dengan `PlaceholderScreen` per rute |
| `ui/KostKuRoot.kt` | `KostKuRoot` | `Scaffold` + `NavigationBar` |
| `ui/components/PlaceholderScreen.kt` | `PlaceholderScreen` | Layar sementara |
| `ui/theme/Dimens.kt` | `Dimens` | Token ukuran dari desain |

## 5. Bukti OOP (Tabel 3)

| Konsep | Kelas / file | Alasan satu kalimat |
|---|---|---|
| Interface | `KamarRepository` (dan 4 interface repository lain) | Lapisan UI dan domain bergantung pada kontrak, bukan pada Room |
| Implementasi #1 | `KamarRepositoryImpl` | Menyimpan data kamar di Room |
| Implementasi #2 | `FakeKamarRepository` | Menyimpan data di memori untuk unit test dan preview |
| Pewarisan (base → subclass) | `BaseViewModel` → ViewModel fitur (contoh di tes: `BaseViewModelTest.ContohViewModel`) | Penanganan galat coroutine dan kanal event cukup ditulis sekali |
| Visibility | `BaseViewModel._events` private, `events` publik read-only; `Mappers.kt` internal; `SettingsDataStore.Keys` private | Detail implementasi tidak bocor ke lapisan lain |
| Null safety | `TagihanRepository.tambahJikaBelumAda` mengembalikan `Long?`; `KostTypeConverters` memakai `?.let`; `SettingsDataStore` memakai `?:` untuk nilai default | Tidak ada `!!` di `app/src/main` |

## 6. Coverage Checklist (Tabel 4)

| # | Topik | Di mana (kelas / file / fungsi) |
|---|---|---|
| 3 | Data class, enum, companion object, extension function, collections | `Kamar`, `StatusTagihan`, `Pengaturan.Companion`, `Mappers.kt` |
| 4 | Lambda, higher-order function, scope functions | `SettingsRepository.perbarui(transform)`, `FakePembayaranRepository.observeTotalDibayarPerTagihan` (`groupBy`, `sumOf`) |
| 12 | Navigation Compose | `KostKuNavHost`, `Screen`, argumen `navArgument(..., NavType.LongType)` |
| 15 | Repository Pattern | `domain/repository/*`, `data/repository/*` |
| 16 | Room | `KostDatabase`, `*Entity`, `*Dao` |
| 17 | DataStore | `SettingsDataStore` |
| 20 | Automated test | `KostTypeConvertersTest`, `FakeRepositoryTest`, `BaseViewModelTest` |

Bukti resmi dicatat dengan `/laporan-requirement M0 fondasi`.

## 7. Aturan bisnis dan validasi

- BR-07: tidak ada kolom status di `TagihanEntity`.
- BR-14: index unik `(penghuniId, periode)` di `TagihanEntity`, dan `TagihanRepositoryImpl.tambahJikaBelumAda` mengembalikan null untuk duplikat.
- Q-02: `PembayaranDao.simpanDenganAlokasi` menyimpan pembayaran dan alokasinya dalam satu transaksi.
- Validasi nominal (BR-13), urutan alokasi, dan perhitungan status sengaja belum ada. Bagian itu milik F-03 dan F-04.

## 8. Pengujian

**Otomatis**

| Tes | File | Yang diuji |
|---|---|---|
| `KostTypeConvertersTest` (4 tes) | `app/src/test/java/com/kostku/data/local/` | Konversi tanggal dan periode, termasuk null |
| `FakeRepositoryTest` (4 tes) | `app/src/test/java/com/kostku/data/fake/` | Filter arsip, tolak tagihan ganda, alokasi SC-06, perbarui pengaturan |
| `BaseViewModelTest` (2 tes) | `app/src/test/java/com/kostku/ui/base/` | Galat `launchSafely` menjadi `UiEvent.TampilkanPesan` |

Hasil: `./gradlew assembleDebug` berhasil, `./gradlew testDebugUnitTest` 10 tes lulus.

## 9. Catatan untuk anggota lain

- File bersama: `KostDatabase`, `Screen`, `KostKuNavHost`, `RepositoryModule`, interface repository, dan tema. Kabari tim sebelum mengubahnya.
- Nilai default `Pengaturan` (pengingat aktif, nama kos "Kos Saya", teks template) masih sementara. Pemilik F-08 dan F-12 boleh menyesuaikan.
- Ikon tab memakai ikon bawaan `material-icons-core` sampai ikon desain tersedia.
- Data seed (keputusan Q-05 dan Q-07) belum dimasukkan ke database.
- Uji DAO di perangkat (instrumented test) belum ada.
