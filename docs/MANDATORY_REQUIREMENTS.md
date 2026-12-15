# Mandatory Project Requirements (40 poin)

Ide proyek bebas, tetapi persyaratan ini wajib dan dinilai. Setiap baris harus terbukti ada di aplikasi akhir dengan **nama kelas atau file yang spesifik**. Baris kosong tidak diterima. Jika sebuah topik memang tidak bisa dipakai, tulis alasannya, jangan dikosongkan.

Cara memakai dokumen ini:

- Kolom **Rencana** berisi usulan lokasi (sebelum kode ada). Kolom ini boleh diubah.
- Kolom **Bukti aktual** dan ✓ di dokumen ini **tidak diisi** (keputusan T-03). Bukti dicatat di `docs/mandatory-requirements/README.md` (rekap) dan `docs/mandatory-requirements/fitur/` (per fitur) dengan menjalankan `/laporan-requirement` setelah fitur lulus build dan test.
- Rekap di `docs/mandatory-requirements/README.md` yang disalin ke laporan (Tabel 3 dan Tabel 4). Nama kelas di rekap harus **identik** dengan Class Diagram di Section 7.6 laporan.

---

## 2.1 OOP Requirement (15 poin)

Aplikasi harus memakai desain berorientasi objek yang nyata, bukan hanya data class dan Composable.

Syarat minimal:

- **Interface atau abstract class** dengan minimal dua implementasi konkret.
- **Pewarisan**: minimal satu base class yang diturunkan, dengan alasan yang jelas, bukan pewarisan demi pewarisan.
- **Visibility modifier**: pemakaian `private` atau `internal` yang tepat (contoh: `MutableStateFlow` private diekspos sebagai `StateFlow` publik read-only).
- **Null safety**: pemakaian `?.`, `?:`, `let`, `requireNotNull` yang disengaja di titik yang penting, bukan `!!` di mana-mana.

Visibility dan null safety diperiksa langsung dari kode sumber. Dua syarat pertama dicatat di Tabel 3.

### Tabel 3. OOP evidence

| Konsep OOP | Rencana (usulan) | Bukti aktual (kelas / file) | Alasan satu kalimat | ✓ |
|---|---|---|---|---|
| Interface atau abstract class | `KamarRepository` | | | ☐ |
| Implementasi konkret #1 | `KamarRepositoryImpl` (Room) | | | ☐ |
| Implementasi konkret #2 | `FakeKamarRepository` (in-memory untuk tes dan preview) | | | ☐ |
| Pewarisan (base → subclass) | `BaseViewModel` → `KamarListViewModel`, dst. | | | ☐ |

Pemeriksaan di kode (tidak masuk tabel):

| Syarat | Contoh yang direncanakan | Sudah dicek di kode |
|---|---|---|
| Visibility | `private val _uiState = MutableStateFlow(...)` + `val uiState: StateFlow<...>` di setiap ViewModel; DAO dan mapper `internal` | ☐ |
| Null safety | `Penghuni.tanggalKeluar`, `Pembayaran.fotoPath`, `Tagihan.terakhirDiingatkan`; tidak ada `!!` | ☐ |

---

## 2.2 Coverage Checklist (25 poin)

Untuk setiap baris: centang, dan tulis tepat di mana topik itu muncul (kelas, file, atau fungsi). Jika topik tidak relevan, tulis alasannya. Skor diberikan proporsional terhadap jumlah baris yang terisi bukti atau justifikasi yang valid.

### Tabel 4. Coverage checklist

| # | Topik | Rencana lokasi (usulan) | Fitur pemilik | Bukti aktual (kelas / file / fungsi) | ✓ |
|---|---|---|---|---|---|
| 1 | Kotlin essentials: variabel, control flow, fungsi | Semua file; paling jelas di `HitungStatusTagihan` (`when`, `if`) | Semua | | ☐ |
| 2 | OOP: class, inheritance, abstract class, interface, visibility, overriding, null safety | Lihat Tabel 3; `override` pada implementasi repository dan `BaseViewModel` | Fondasi, F-01 | | ☐ |
| 3 | Data class, enum, companion object, extension function, collections | `Kamar`, `Tagihan` (data class); `StatusTagihan`, `StatusKamar` (enum); companion object di `Screen` atau worker; extension di `util/Extensions.kt` | F-01, F-04, Fondasi | | ☐ |
| 4 | Lambda, higher-order function, map/filter/sortedBy, scope functions | `sortedBy` di rekap (F-07); `map`/`filter` pada daftar tagihan (F-04, F-12); `let`/`apply` di mapper | F-07, F-04, F-12 | | ☐ |
| 5 | Jetpack Compose basics: @Composable, Modifier, Button, TextField, event handler | Form kamar, form check-in, form pembayaran | F-01, F-02, F-03 | | ☐ |
| 6 | Layout: Column, Row, Box, Scaffold, komponen Material 3 | `Scaffold` + `TopAppBar` + `FloatingActionButton` di layar daftar kamar; bottom navigation | Fondasi, F-01 | | ☐ |
| 7 | State: remember, rememberSaveable, mutableStateOf, recomposition, state hoisting | State input form (`rememberSaveable`), state hoisting pada komponen form | F-01, F-03 | | ☐ |
| 8 | LazyColumn / LazyRow / LazyVerticalGrid, Card, tema Material 3 | `LazyColumn` + `Card` daftar kamar, tagihan, riwayat pembayaran; `KostKuTheme` | F-01, F-04, Fondasi | | ☐ |
| 9 | UI/UX: hierarki visual, konsistensi, aksesibilitas, layout adaptif | Badge status berwarna + teks (bukan warna saja), `contentDescription`, ukuran sentuh minimum | Semua | | ☐ |
| 10 | MVVM: separation of concerns, ViewModel, lifecycle | Setiap fitur punya `*ViewModel` + `*Screen` + `*UiState` | Semua | | ☐ |
| 11 | UI State + StateFlow + Unidirectional Data Flow | `*UiState` data class, `_uiState`/`uiState`, `collectAsStateWithLifecycle` | Semua | | ☐ |
| 12 | Navigation Compose: NavController, NavHost, route, argument | `KostKuNavHost`, `Screen` (sealed); argumen `kamarId`, `penghuniId` | Fondasi, F-01, F-02 | | ☐ |
| 13 | Coroutines: suspend function, scope, dispatcher, error handling | DAO `suspend`, `viewModelScope`, `launchSafely` di `BaseViewModel`, `Dispatchers.IO` di backup/CSV | Fondasi, F-10 | | ☐ |
| 14 | REST API / HTTP / JSON / Retrofit **atau** sumber data lokal/mock yang dijustifikasi | **Dijustifikasi**: PRD mewajibkan offline penuh (BR-04, BR-15, NFR-03), tidak ada server; REST dan sinkronisasi cloud masuk Out of Scope. Data lewat Room dan interface `*Repository`. JSON dipakai pada backup/restore | F-10 | | ☐ |
| 15 | Repository Pattern | Interface `*Repository`, `*RepositoryImpl`, `Fake*Repository` | Fondasi, F-01 | | ☐ |
| 16 | Room: Entity, DAO, Database, CRUD, Flow | `KostDatabase`, `*Entity`, `*Dao` dengan `Flow` | Fondasi, F-01, F-03 | | ☐ |
| 17 | DataStore (Preferences) / offline-first | `SettingsDataStore` (jatuh tempo default, pengingat, tema); seluruh aplikasi offline-first | F-08 | | ☐ |
| 18 | Fitur perangkat: permission + kamera/media atau lokasi | Kamera untuk foto bukti + permintaan izin runtime (kamera dan/atau `POST_NOTIFICATIONS`) | F-06, F-05 | | ☐ |
| 19 | WorkManager dan/atau Notification | `TagihanWorker`, `PengingatWorker`, `NotificationHelper` | F-11, F-05 | | ☐ |
| 20 | Automated test: minimal satu unit test atau Compose UI test | `HitungStatusTagihanTest`, `AlokasikanPembayaranTest`, `PhoneNumberFormatterTest`, dst. | Semua | | ☐ |
| 21 | Animasi Compose / performance pass / polishing | `AnimatedVisibility`, `animateContentSize`, `animateColorAsState` pada badge; `key` pada `LazyColumn` | Semua (polish bersama) | | ☐ |

### Catatan untuk baris yang perlu perhatian

- **Baris 14 (REST API)**: baris ini sudah punya justifikasi dari PRD. Tulis ulang justifikasi itu dengan kata-kata tim di laporan. Penilai menerima justifikasi yang valid, tetapi bukan baris kosong.
- **Baris 18 (permission)**: foto bukti bisa memakai kamera lewat `TakePicture` dan `FileProvider`. Supaya baris ini terpenuhi dengan jelas, tampilkan alur permintaan izin runtime, mis. `POST_NOTIFICATIONS` (Android 13+) untuk pengingat dan/atau izin kamera.
- **Baris 20 (test)**: logika yang paling mudah dan berharga dites adalah status tagihan (BR-07), validasi nominal (BR-13), alokasi pembayaran multi-periode, pemformat nomor HP (0812 → 62812), dan pencegahan tagihan ganda.
- **Baris 9 dan 21**: ini sering terlewat. Sepakati sejak awal pola badge status, ukuran sentuh, dan animasi dasar, lalu terapkan di semua layar.
