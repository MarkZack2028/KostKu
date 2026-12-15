# Rekap Mandatory Requirement KostKu

Terakhir diperbarui: 2026-12-15 setelah fitur F-02

## Table 3. OOP evidence
| OOP concept used | Class / file name | One-sentence reason |
|---|---|---|
| Interface or abstract class | `KamarRepository` (`domain/repository/KamarRepository.kt`) | Layar, ViewModel, dan use case bergantung pada kontrak data kamar, bukan pada Room. |
| Concrete implementation #1 | `KamarRepositoryImpl` (`data/repository/KamarRepositoryImpl.kt`) | Menyimpan dan membaca data kamar dari database Room. |
| Concrete implementation #2 | `FakeKamarRepository` (`data/fake/FakeKamarRepository.kt`) | Menyimpan data kamar di memori untuk unit test (`SimpanKamarTest`, `KamarListViewModelTest`) dan preview tanpa database. |
| Inheritance (base → subclass) | `BaseViewModel` (`ui/base/BaseViewModel.kt`) → `KamarListViewModel`, `DetailKamarViewModel`, `FormKamarViewModel` (`ui/kamar/`), `CheckInViewModel`, `CheckOutViewModel`, `DetailPenghuniViewModel` (`ui/penghuni/`) | Penanganan galat coroutine (`launchSafely`) dan kanal `UiEvent` cukup ditulis sekali untuk semua ViewModel. |

Catatan: nama di tabel ini harus sama persis dengan Class Diagram Section 7.6. Bukti cadangan untuk baris interface: `TransactionRunner` dengan `RoomTransactionRunner` dan `FakeTransactionRunner` (F-01), atau `PenghuniRepository` dengan `PenghuniRepositoryImpl` dan `FakePenghuniRepository` (dipakai use case F-02). Sealed hierarchy tambahan: `HasilCheckIn`, `HasilCheckOut` (F-02).

## Table 4. Coverage checklist
| No | Topic | ✓ | Where in your app (class/file/function) | Fitur |
|---|---|---|---|---|
| 1 | Kotlin essentials: variables, control flow, functions | ✓ | `domain/usecase/SimpanKamar.kt — SimpanKamar.invoke` (`when`); `domain/usecase/CheckInPenghuni.kt — CheckInPenghuni.invoke` (`when` per kolom); `domain/usecase/HitungTagihanPertama.kt — jatuhTempoPertama` (`if`) | M0, F-01, F-02 |
| 2 | OOP: class, inheritance, abstract class, interface, visibility, overriding, null safety | ✓ | `KamarRepository` / `KamarRepositoryImpl` (override); `BaseViewModel` (abstract) → 6 ViewModel; sealed `HasilCheckIn`; `domain/usecase/CheckOutPenghuni.kt` (null check `tanggalKeluar`); `util/PhoneNumberFormatter.kt` (`private fun nomorPelanggan`) | M0, F-01, F-02 |
| 3 | Data class, enum, companion object, extension function, collections | ✓ | `domain/model/KamarDenganPenghuni.kt — denganPenghuniAktif()` (`associateBy`); `domain/model/TagihanDenganSisa.kt — TagihanDenganSisa`, `denganSisa()`, `totalSisa()`; `GalatCheckIn` (enum), `CheckInPenghuni.RENTANG_JATUH_TEMPO` (companion); `object PhoneNumberFormatter` | M0, F-01, F-02 |
| 4 | Lambda, higher-order function, map/filter/sortedBy, scope functions | ✓ | `domain/model/FilterKamar.kt — saringKamar` (`filter`, `sortedWith`); `domain/model/TagihanDenganSisa.kt — denganSisa` (`sortedBy`, `map`); `TransactionRunner.jalankan(block)`; `takeIf`/`let` di `PhoneNumberFormatter` | M0, F-01, F-02 |
| 5 | Jetpack Compose basics: @Composable, Modifier, Button, TextField, event handler | ✓ | `ui/kamar/FormKamarScreen.kt — KamarForm` (`OutlinedTextField`, `onValueChange`); `ui/penghuni/CheckInScreen.kt — CheckInContent` (`Button`, `onClick`); `ui/components/TanggalField.kt — TanggalField` | F-01, F-02 |
| 6 | Layout: Column, Row, Box, Scaffold, Material 3 components | ✓ | `ui/kamar/KamarListScreen.kt — KamarListContent` (`Scaffold`, `TopAppBar`, `ExtendedFloatingActionButton`, `FilterChip`); `ui/penghuni/CheckOutScreen.kt — CheckOutContent` (`Card`, `AlertDialog`); `ui/components/TanggalField.kt` (`DatePickerDialog`) | M0, F-01, F-02 |
| 7 | State: remember, rememberSaveable, mutableStateOf, recomposition, state hoisting | ✓ | `ui/kamar/DetailKamarScreen.kt — DetailKamarContent` dan `ui/components/TanggalField.kt — TanggalField` (`rememberSaveable { mutableStateOf(false) }`); state hoisting di `KamarForm`, `CheckInContent` | F-01, F-02 |
| 8 | LazyColumn / LazyRow / LazyVerticalGrid, Card, Material 3 theme | ✓ | `ui/kamar/KamarListScreen.kt — KamarListContent` (`LazyColumn`, `items(key = { it.id })`), `KartuKamar` (`Card`); `ui/theme/Theme.kt — KostKuTheme` | M0, F-01 |
| 9 | UI/UX: visual hierarchy, consistency, accessibility, adaptive layout | ✓ | `ui/components/StatusBadge.kt — StatusBadge` (status berupa teks + warna, dipakai juga di `DetailPenghuniScreen`); `contentDescription` di `DetailKamarContent` dan `TanggalField`; `heightIn(min = Dimens.UkuranSentuhMinimum)` | F-01, F-02 |
| 10 | MVVM: separation of concerns, ViewModel, lifecycle | ✓ | `ui/kamar/KamarListViewModel.kt — KamarListViewModel` + `KamarListScreen`; `ui/penghuni/CheckInViewModel.kt` + `CheckInScreen` + use case `CheckInPenghuni`; logika bisnis di `domain/usecase/` | F-01, F-02 |
| 11 | UI State + StateFlow + Unidirectional Data Flow | ✓ | `KamarListViewModel` (`private val _uiState`, `val uiState: StateFlow<KamarListUiState>`); `CheckOutViewModel` (`mintaKonfirmasi()`, `konfirmasi()`, `batalKonfirmasi()`, dialog dikendalikan `tampilkanKonfirmasi`); `collectAsStateWithLifecycle()` | F-01, F-02 |
| 12 | Navigation Compose: NavController, NavHost, route, argument | ✓ | `ui/navigation/KostKuNavHost.kt — KostKuNavHost` (`Screen.DetailKamar` dengan `kamarId`, `Screen.CheckOut` dan `Screen.DetailPenghuni` dengan `penghuniId`, `kembaliDenganPesan()`); `ui/navigation/Screen.kt — Screen.CheckOut.buatRute`; `SavedStateHandle` di `CheckInViewModel` | M0, F-01, F-02 |
| 13 | Coroutines: suspend function, scope, dispatcher, error handling | ✓ | `ui/base/BaseViewModel.kt — launchSafely` (`viewModelScope`, `try/catch`); `domain/usecase/CheckInPenghuni.kt — invoke` (`suspend`); `CheckOutViewModel` (`combine`, `flatMapLatest`); `Dispatchers.setMain` di `CheckInViewModelTest` | M0, F-01, F-02 |
| 14 | REST API / HTTP / JSON / Retrofit (atau sumber data lokal/mock yang dijustifikasi) | ✓ | Justifikasi: KostKu wajib offline penuh (Batasan 04, BR-15), sehingga sumber datanya Room lokal (`KostDatabase`) dan repository Fake (`data/fake/*`), bukan REST API. JSON akan dipakai di backup/restore (F-10) | M0 |
| 15 | Repository Pattern | ✓ | `domain/repository/KamarRepository.kt`; `data/repository/KamarRepositoryImpl.kt`; `di/RepositoryModule.kt — RepositoryModule`; use case `CheckInPenghuni` hanya bergantung pada `KamarRepository`, `PenghuniRepository`, `TagihanRepository` | M0, F-01, F-02 |
| 16 | Room: Entity, DAO, Database, CRUD, Flow (atau justifikasi jika tidak berlaku) | ✓ | `data/local/KostDatabase.kt — KostDatabase`; `data/local/dao/KamarDao.kt — observeSemua` (Flow); `data/local/RoomTransactionRunner.kt — withTransaction` (dipakai check-in: penghuni + tagihan pertama atomik); `TagihanRepositoryImpl.tambahJikaBelumAda` | M0, F-01, F-02 |
| 17 | DataStore (Preferences) / offline-first | ✓ | `data/preferences/SettingsDataStore.kt — SettingsDataStore`; `di/DataStoreModule.kt`; `ui/penghuni/CheckInViewModel.kt` membaca `jatuhTempoDefault` dari `SettingsRepository.pengaturan` | M0, F-02 |
| 18 | Device feature: permission + camera/media atau location | | Belum ada | |
| 19 | WorkManager dan/atau Notification | | Sebagian: `KostKuApp.kt — KostKuApp.workManagerConfiguration` (`HiltWorkerFactory`). Worker belum ada | M0 |
| 20 | Automated test: minimal satu unit test atau Compose UI test | ✓ | `SimpanKamarTest`, `KamarListViewModelTest` (F-01); `CheckInPenghuniTest`, `CheckOutPenghuniTest`, `HitungTagihanPertamaTest`, `CheckInViewModelTest` (F-02); `FakeRepositoryTest` (M0). Total 61 tes lulus | M0, F-01, F-02 |
| 21 | Compose animation / performance pass / polishing | ✓ | `ui/kamar/KamarListScreen.kt — KamarListContent` (`Modifier.animateItem()`, `AnimatedVisibility`); `ui/components/StatusBadge.kt` (`animateColorAsState`); `ui/penghuni/CheckInScreen.kt` (`AnimatedVisibility` petunjuk Q-01) | F-01, F-02 |

## Celah yang masih kosong
| Topik | Usulan cara mengisi | Fitur yang cocok |
|---|---|---|
| 18. Device feature | Kamera (`TakePicture` + `FileProvider`) dengan izin runtime untuk foto bukti pembayaran; izin `POST_NOTIFICATIONS` (Android 13+) untuk pengingat | F-06, F-05 |
| 19. WorkManager / Notification | `TagihanWorker` (tagihan periode berikutnya, memakai ulang `HitungTagihanPertama` dan hanya memproses penghuni aktif, FR-33) dan `PengingatWorker` dengan `@HiltWorker`, plus `NotificationHelper` | F-11, F-05 |
| 14. JSON | Bukti JSON nyata di backup/restore untuk melengkapi justifikasi | F-10 |
| 9. Konsistensi badge | Pakai `StatusBadge` yang sama untuk badge status tagihan agar seragam di semua layar | F-04 |

## Indeks laporan fitur
| ID | Fitur | Laporan | Tanggal |
|---|---|---|---|
| M0 | Fondasi | [fitur/M0-fondasi.md](fitur/M0-fondasi.md) | 2026-12-15 |
| F-01 | Manajemen kamar | [fitur/F-01-manajemen-kamar.md](fitur/F-01-manajemen-kamar.md) | 2026-12-15 |
| F-02 | Manajemen penghuni | [fitur/F-02-manajemen-penghuni.md](fitur/F-02-manajemen-penghuni.md) | 2026-12-15 |
