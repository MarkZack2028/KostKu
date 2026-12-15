# Rekap Mandatory Requirement KostKu

Terakhir diperbarui: 2026-12-15 setelah fitur M0

## Table 3. OOP evidence
| OOP concept used | Class / file name | One-sentence reason |
|---|---|---|
| Interface or abstract class | `KamarRepository` (`domain/repository/KamarRepository.kt`) | Layar dan ViewModel bergantung pada kontrak data kamar, bukan pada Room. |
| Concrete implementation #1 | `KamarRepositoryImpl` (`data/repository/KamarRepositoryImpl.kt`) | Menyimpan dan membaca data kamar dari database Room. |
| Concrete implementation #2 | `FakeKamarRepository` (`data/fake/FakeKamarRepository.kt`) | Menyimpan data kamar di memori untuk unit test dan preview tanpa database. |
| Inheritance (base → subclass) | `BaseViewModel` (`ui/base/BaseViewModel.kt`) → ViewModel fitur (belum ada di kode utama; sementara `KostDatabase` → `RoomDatabase`) | Penanganan galat coroutine dan kanal event cukup ditulis sekali untuk semua ViewModel. |

Catatan: nama di tabel ini harus sama persis dengan Class Diagram Section 7.6. Baris Inheritance diperbarui setelah ViewModel fitur pertama (misalnya `KamarListViewModel` di F-01) menurunkan `BaseViewModel`.

## Table 4. Coverage checklist
| No | Topic | ✓ | Where in your app (class/file/function) | Fitur |
|---|---|---|---|---|
| 1 | Kotlin essentials: variables, control flow, functions | ✓ | `data/fake/FakeTagihanRepository.kt — tambahJikaBelumAda`; `data/preferences/SettingsDataStore.kt — toPengaturan` | M0 |
| 2 | OOP: class, inheritance, abstract class, interface, visibility, overriding, null safety | ✓ | `KamarRepository` / `KamarRepositoryImpl` (override); `BaseViewModel` (abstract, `_events` private); `TagihanRepository.tambahJikaBelumAda` (`Long?`) | M0 |
| 3 | Data class, enum, companion object, extension function, collections | ✓ | `domain/model/Kamar.kt — Kamar`; `domain/model/Enums.kt — StatusTagihan`; `Pengaturan.Companion`; `data/local/Mappers.kt — toDomain()` | M0 |
| 4 | Lambda, higher-order function, map/filter/sortedBy, scope functions | ✓ | `SettingsRepository.perbarui(transform)`; `FakeKamarRepository.observeKamar` (`filter`, `sortedBy`); `KostTypeConverters` (`?.let`) | M0 |
| 5 | Jetpack Compose basics: @Composable, Modifier, Button, TextField, event handler | | Sebagian: `ui/KostKuRoot.kt — KostKuRoot` (`@Composable`, `Modifier`, `onClick`). Button dan TextField belum ada | M0 |
| 6 | Layout: Column, Row, Box, Scaffold, Material 3 components | | Sebagian: `KostKuRoot` (`Scaffold`, `NavigationBar`), `PlaceholderScreen` (`Box`). Column dan Row belum ada | M0 |
| 7 | State: remember, rememberSaveable, mutableStateOf, recomposition, state hoisting | | Belum ada | |
| 8 | LazyColumn / LazyRow / LazyVerticalGrid, Card, Material 3 theme | | Sebagian: `ui/theme/Theme.kt — KostKuTheme`, `ui/theme/Dimens.kt — Dimens`. Lazy list dan Card belum ada | M0 |
| 9 | UI/UX: visual hierarchy, consistency, accessibility, adaptive layout | | Sebagian: token `Dimens` (termasuk `UkuranSentuhMinimum`, belum dipakai) dan teks di `res/values/strings.xml` | M0 |
| 10 | MVVM: separation of concerns, ViewModel, lifecycle | | Sebagian: `ui/base/BaseViewModel.kt — BaseViewModel` (`viewModelScope`). ViewModel fitur belum ada | M0 |
| 11 | UI State + StateFlow + Unidirectional Data Flow | | Belum ada (`UiState` dibuat per fitur) | |
| 12 | Navigation Compose: NavController, NavHost, route, argument | ✓ | `ui/navigation/KostKuNavHost.kt — KostKuNavHost` (`navArgument`); `ui/navigation/Screen.kt — Screen.DetailKamar.buatRute`; `ui/KostKuRoot.kt` (`rememberNavController`) | M0 |
| 13 | Coroutines: suspend function, scope, dispatcher, error handling | ✓ | `ui/base/BaseViewModel.kt — launchSafely` (`viewModelScope`, `try/catch`); `suspend fun` di `data/local/dao/*`; `BaseViewModelTest` (`Dispatchers.setMain`) | M0 |
| 14 | REST API / HTTP / JSON / Retrofit (atau sumber data lokal/mock yang dijustifikasi) | ✓ | Justifikasi: KostKu wajib offline penuh (Batasan 04, BR-15), sehingga sumber datanya Room lokal (`KostDatabase`) dan repository Fake (`data/fake/*`), bukan REST API. JSON akan dipakai di backup/restore (F-10) | M0 |
| 15 | Repository Pattern | ✓ | `domain/repository/*`; `data/repository/*`; `di/RepositoryModule.kt — RepositoryModule` | M0 |
| 16 | Room: Entity, DAO, Database, CRUD, Flow (atau justifikasi jika tidak berlaku) | ✓ | `data/local/KostDatabase.kt — KostDatabase`; `data/local/entity/TagihanEntity.kt — TagihanEntity`; `data/local/dao/PembayaranDao.kt — simpanDenganAlokasi` | M0 |
| 17 | DataStore (Preferences) / offline-first | ✓ | `data/preferences/SettingsDataStore.kt — SettingsDataStore`; `di/DataStoreModule.kt` | M0 |
| 18 | Device feature: permission + camera/media atau location | | Belum ada | |
| 19 | WorkManager dan/atau Notification | | Sebagian: `KostKuApp.kt — KostKuApp.workManagerConfiguration` (`HiltWorkerFactory`). Worker belum ada | M0 |
| 20 | Automated test: minimal satu unit test atau Compose UI test | ✓ | `KostTypeConvertersTest`, `FakeRepositoryTest`, `BaseViewModelTest` (`app/src/test/java/com/kostku/`) | M0 |
| 21 | Compose animation / performance pass / polishing | | Belum ada | |

## Celah yang masih kosong
| Topik | Usulan cara mengisi | Fitur yang cocok |
|---|---|---|
| 5. Compose basics | Form tambah kamar dengan `OutlinedTextField` dan `Button` | F-01 |
| 6. Layout | `Column`/`Row` di kartu kamar dan form | F-01 |
| 7. State | `rememberSaveable` untuk input form, state hoisting ke ViewModel | F-01, F-03 |
| 8. Lazy list dan Card | `LazyColumn` + `Card` daftar kamar dan tagihan | F-01, F-04 |
| 9. UI/UX | Badge status berwarna + teks, `contentDescription`, pakai `Dimens.UkuranSentuhMinimum` | F-04 (dan semua fitur) |
| 10–11. MVVM, UiState + StateFlow | `KamarListViewModel` turunan `BaseViewModel` dengan `private val _uiState` dan `uiState: StateFlow` | F-01 |
| 18. Device feature | Kamera + izin untuk foto bukti pembayaran | F-06 |
| 19. WorkManager / Notification | `TagihanWorker` dan `PengingatWorker` dengan `@HiltWorker` | F-11, F-05 |
| 21. Animasi | `AnimatedVisibility` atau transisi badge status | F-04 atau fitur mana pun |
| Table 3 Inheritance | Subclass nyata `BaseViewModel` di kode utama | F-01 |

## Indeks laporan fitur
| ID | Fitur | Laporan | Tanggal |
|---|---|---|---|
| M0 | Fondasi | [fitur/M0-fondasi.md](fitur/M0-fondasi.md) | 2026-12-15 |
