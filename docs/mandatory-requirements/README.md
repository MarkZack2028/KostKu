# Rekap Mandatory Requirement KostKu

Terakhir diperbarui: 2026-12-15 setelah fitur F-01

## Table 3. OOP evidence
| OOP concept used | Class / file name | One-sentence reason |
|---|---|---|
| Interface or abstract class | `KamarRepository` (`domain/repository/KamarRepository.kt`) | Layar, ViewModel, dan use case bergantung pada kontrak data kamar, bukan pada Room. |
| Concrete implementation #1 | `KamarRepositoryImpl` (`data/repository/KamarRepositoryImpl.kt`) | Menyimpan dan membaca data kamar dari database Room. |
| Concrete implementation #2 | `FakeKamarRepository` (`data/fake/FakeKamarRepository.kt`) | Menyimpan data kamar di memori untuk unit test (`SimpanKamarTest`, `KamarListViewModelTest`) dan preview tanpa database. |
| Inheritance (base → subclass) | `BaseViewModel` (`ui/base/BaseViewModel.kt`) → `KamarListViewModel`, `DetailKamarViewModel`, `FormKamarViewModel` (`ui/kamar/`) | Penanganan galat coroutine (`launchSafely`) dan kanal `UiEvent` cukup ditulis sekali untuk semua ViewModel. |

Catatan: nama di tabel ini harus sama persis dengan Class Diagram Section 7.6. Bukti cadangan untuk baris interface: `TransactionRunner` dengan `RoomTransactionRunner` dan `FakeTransactionRunner` (F-01).

## Table 4. Coverage checklist
| No | Topic | ✓ | Where in your app (class/file/function) | Fitur |
|---|---|---|---|---|
| 1 | Kotlin essentials: variables, control flow, functions | ✓ | `domain/usecase/SimpanKamar.kt — SimpanKamar.invoke` (`when`); `domain/model/FilterKamar.kt — bandingkanNomorKamar` (`if`); `data/fake/FakeTagihanRepository.kt — tambahJikaBelumAda` | M0, F-01 |
| 2 | OOP: class, inheritance, abstract class, interface, visibility, overriding, null safety | ✓ | `KamarRepository` / `KamarRepositoryImpl` (override); `BaseViewModel` (abstract) → `KamarListViewModel`; `TransactionRunner` / `RoomTransactionRunner`; `DetailKamarViewModel` (`requireNotNull`, `private val kamarId`) | M0, F-01 |
| 3 | Data class, enum, companion object, extension function, collections | ✓ | `domain/model/KamarDenganPenghuni.kt — KamarDenganPenghuni`, `List<Kamar>.denganPenghuniAktif()` (`associateBy`); `domain/model/FilterKamar.kt — FilterKamar`; `SimpanKamar.Companion — normalisasiNomorKamar`; `util/Extensions.kt — formatRupiah()` | M0, F-01 |
| 4 | Lambda, higher-order function, map/filter/sortedBy, scope functions | ✓ | `domain/model/FilterKamar.kt — saringKamar` (`filter`, `sortedWith`); `TransactionRunner.jalankan(block)`; `SettingsRepository.perbarui(transform)`; `?.let` di `SimpanKamar.ubahKamar` | M0, F-01 |
| 5 | Jetpack Compose basics: @Composable, Modifier, Button, TextField, event handler | ✓ | `ui/kamar/FormKamarScreen.kt — KamarForm` (`OutlinedTextField`, `onValueChange`), `FormKamarContent` (`Button`, `onClick`) | F-01 |
| 6 | Layout: Column, Row, Box, Scaffold, Material 3 components | ✓ | `ui/kamar/KamarListScreen.kt — KamarListContent` (`Scaffold`, `TopAppBar`, `ExtendedFloatingActionButton`, `FilterChip`), `KartuKamar` (`Row`, `Column`); `ui/KostKuRoot.kt` (`NavigationBar`) | M0, F-01 |
| 7 | State: remember, rememberSaveable, mutableStateOf, recomposition, state hoisting | ✓ | `ui/kamar/DetailKamarScreen.kt — DetailKamarContent` (`rememberSaveable { mutableStateOf(false) }`); state hoisting di `ui/kamar/FormKamarScreen.kt — KamarForm` | F-01 |
| 8 | LazyColumn / LazyRow / LazyVerticalGrid, Card, Material 3 theme | ✓ | `ui/kamar/KamarListScreen.kt — KamarListContent` (`LazyColumn`, `items(key = { it.id })`), `KartuKamar` (`Card`); `ui/theme/Theme.kt — KostKuTheme` | M0, F-01 |
| 9 | UI/UX: visual hierarchy, consistency, accessibility, adaptive layout | ✓ | `ui/components/StatusBadge.kt — StatusBadge` (status berupa teks + warna); `contentDescription` di `DetailKamarContent` dan `KolomCariKamar`; `heightIn(min = Dimens.UkuranSentuhMinimum)` di tombol F-01 | F-01 |
| 10 | MVVM: separation of concerns, ViewModel, lifecycle | ✓ | `ui/kamar/KamarListViewModel.kt — KamarListViewModel` + `KamarListScreen`; logika bisnis di `domain/usecase/SimpanKamar.kt`, `HapusAtauArsipkanKamar.kt` | F-01 |
| 11 | UI State + StateFlow + Unidirectional Data Flow | ✓ | `KamarListViewModel` (`private val _uiState`, `val uiState: StateFlow<KamarListUiState>`); `collectAsStateWithLifecycle()` di `KamarListScreen`; event `onKueriBerubah`, `onFilterDipilih` | F-01 |
| 12 | Navigation Compose: NavController, NavHost, route, argument | ✓ | `ui/navigation/KostKuNavHost.kt — KostKuNavHost` (`Screen.DetailKamar` dengan argumen `kamarId`, `kembaliDenganPesan()`); `ui/navigation/Screen.kt — Screen.FormKamar.buatRute`; `DetailKamarViewModel` (`SavedStateHandle`) | M0, F-01 |
| 13 | Coroutines: suspend function, scope, dispatcher, error handling | ✓ | `ui/base/BaseViewModel.kt — launchSafely` (`viewModelScope`, `try/catch`); `domain/usecase/HapusAtauArsipkanKamar.kt — invoke` (`suspend`); `KamarListViewModelTest` (`Dispatchers.setMain`) | M0, F-01 |
| 14 | REST API / HTTP / JSON / Retrofit (atau sumber data lokal/mock yang dijustifikasi) | ✓ | Justifikasi: KostKu wajib offline penuh (Batasan 04, BR-15), sehingga sumber datanya Room lokal (`KostDatabase`) dan repository Fake (`data/fake/*`), bukan REST API. JSON akan dipakai di backup/restore (F-10) | M0 |
| 15 | Repository Pattern | ✓ | `domain/repository/KamarRepository.kt`; `data/repository/KamarRepositoryImpl.kt`; `di/RepositoryModule.kt — RepositoryModule`; use case `SimpanKamar` hanya bergantung pada interface | M0, F-01 |
| 16 | Room: Entity, DAO, Database, CRUD, Flow (atau justifikasi jika tidak berlaku) | ✓ | `data/local/KostDatabase.kt — KostDatabase`; `data/local/dao/KamarDao.kt — observeSemua` (Flow); `data/local/RoomTransactionRunner.kt — withTransaction` | M0, F-01 |
| 17 | DataStore (Preferences) / offline-first | ✓ | `data/preferences/SettingsDataStore.kt — SettingsDataStore`; `di/DataStoreModule.kt` | M0 |
| 18 | Device feature: permission + camera/media atau location | | Belum ada | |
| 19 | WorkManager dan/atau Notification | | Sebagian: `KostKuApp.kt — KostKuApp.workManagerConfiguration` (`HiltWorkerFactory`). Worker belum ada | M0 |
| 20 | Automated test: minimal satu unit test atau Compose UI test | ✓ | `SimpanKamarTest`, `HapusAtauArsipkanKamarTest`, `KamarListViewModelTest` (F-01); `FakeRepositoryTest`, `BaseViewModelTest` (M0). Total 34 tes lulus | M0, F-01 |
| 21 | Compose animation / performance pass / polishing | ✓ | `ui/kamar/KamarListScreen.kt — KamarListContent` (`Modifier.animateItem()`, `AnimatedVisibility`); `ui/components/StatusBadge.kt` (`animateColorAsState`); `key` pada `LazyColumn` | F-01 |

## Celah yang masih kosong
| Topik | Usulan cara mengisi | Fitur yang cocok |
|---|---|---|
| 18. Device feature | Kamera (`TakePicture` + `FileProvider`) dengan izin runtime untuk foto bukti pembayaran; izin `POST_NOTIFICATIONS` (Android 13+) untuk pengingat | F-06, F-05 |
| 19. WorkManager / Notification | `TagihanWorker` dan `PengingatWorker` dengan `@HiltWorker`, plus `NotificationHelper` | F-11, F-05 |
| 14. JSON | Bukti JSON nyata di backup/restore untuk melengkapi justifikasi | F-10 |
| 9. Konsistensi badge | Pakai `StatusBadge` yang sama untuk badge status tagihan agar seragam di semua layar | F-04 |

## Indeks laporan fitur
| ID | Fitur | Laporan | Tanggal |
|---|---|---|---|
| M0 | Fondasi | [fitur/M0-fondasi.md](fitur/M0-fondasi.md) | 2026-12-15 |
| F-01 | Manajemen kamar | [fitur/F-01-manajemen-kamar.md](fitur/F-01-manajemen-kamar.md) | 2026-12-15 |
