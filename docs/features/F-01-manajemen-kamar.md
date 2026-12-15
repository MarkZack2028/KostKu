# F-01: Manajemen Kamar

| | |
|---|---|
| Pemilik | Niko Aditya Alansyah |
| Branch / PR | `feature/F-01-kamar` / (PR belum dibuat) |
| Status | Dikerjakan |
| Tanggal selesai | |

## 1. Ringkasan

Pemilik kos bisa melihat semua kamar aktif beserta tarif, penghuni, dan status KOSONG/TERISI, lalu menyaring daftar dengan chip Semua/Terisi/Kosong dan mencari nomor kamar atau nama penghuni. Pemilik bisa menambah kamar baru, mengubah kamar, dan membuka detail kamar yang menampilkan penghuni aktif serta tombol check-in untuk kamar kosong. Menghapus kamar mengikuti BR-12: kamar berpenghuni ditolak, kamar yang pernah dihuni diarsipkan, dan kamar tanpa riwayat dihapus permanen.

## 2. Referensi PRD

| Jenis | ID |
|---|---|
| Fitur | F-01 |
| User story | US-01, US-02, US-03 |
| Kebutuhan fungsional | FR-01, FR-02, FR-03, FR-04, FR-05, FR-08 |
| Aturan bisnis | BR-01, BR-12 (juga NFR-05) |
| Skenario yang sudah diuji | SC-01 (unit test dan manual), SC-10 (unit test; manual hanya cabang hapus permanen, cabang tolak dan arsip menunggu F-02) |
| Use case | UC-01, UC-02, UC-03, UC-04 |
| Keputusan tim | Q-12 (tarif baru ikut ke penghuni aktif), D-05 (pencarian kamar) |

## 3. Cara kerja

**Daftar kamar**
1. Tab Kamar membuka `KamarListScreen`, yang mengambil `KamarListViewModel` lewat `hiltViewModel()`.
2. `KamarListViewModel` menggabungkan (`combine`) `KamarRepository.observeKamar()`, `PenghuniRepository.observePenghuniAktif()`, filter, dan kueri pencarian.
3. Daftar dipasangkan dengan penghuni aktif lewat extension `List<Kamar>.denganPenghuniAktif()`. Status dihitung oleh `KamarDenganPenghuni.status` (tidak disimpan), lalu disaring dan diurutkan oleh `saringKamar()`.
4. Hasilnya ditulis ke `_uiState` (private), dan layar membaca `uiState` lewat `collectAsStateWithLifecycle()`. Kamar arsip tidak tampil karena `observeKamar()` memakai `termasukArsip = false`.

**Tambah dan ubah kamar**
1. FAB "Tambah Kamar" atau ikon Ubah membuka `FormKamarScreen` (rute `Screen.FormKamar`, argumen `kamarId`, `-1` untuk kamar baru).
2. Setiap ketikan diteruskan ke `FormKamarViewModel.ubahNomorKamar()`, `ubahTarifBulanan()`, dan `ubahCatatan()`. Kolom tarif hanya menerima angka.
3. Tombol Simpan memanggil `FormKamarViewModel.simpan()`, yang memanggil use case `SimpanKamar` dengan `InputKamar`.
4. `SimpanKamar` memvalidasi isian, lalu memanggil `KamarRepository.tambah()` atau `ubah()`. Saat tarif berubah, `PenghuniRepository.ubah()` dipanggil untuk penghuni aktif di dalam `TransactionRunner.jalankan()` (Q-12).
5. Jika gagal, `HasilSimpanKamar.Gagal` mengisi `galatNomor`/`galatTarif` dan pesan galat tampil di bawah kolom. Jika berhasil, layar kembali dan layar sebelumnya menampilkan snackbar.

**Detail dan hapus kamar**
1. Mengetuk kartu membuka `DetailKamarScreen` (rute `Screen.DetailKamar`). `DetailKamarViewModel` membaca `kamarId` dari `SavedStateHandle` dengan `requireNotNull`.
2. Tombol "Check-in Penghuni" hanya tampil jika kamar kosong (`DetailKamarUiState.bisaCheckIn`) dan membuka rute `Screen.CheckIn` milik F-02.
3. Tombol "Hapus atau Arsipkan Kamar" membuka `AlertDialog` konfirmasi. Setelah dikonfirmasi, `DetailKamarViewModel.hapus()` memanggil `HapusAtauArsipkanKamar`.
4. Jika hasilnya `DitolakAdaPenghuniAktif`, snackbar menjelaskan alasannya dan data tidak berubah. Jika `Diarsipkan` atau `DihapusPermanen`, layar kembali ke daftar dan menampilkan pesan.

Pesan antarlayar dikirim lewat `SavedStateHandle` milik layar sebelumnya (`kembaliDenganPesan()` dan `pesanMasuk()` di `KostKuNavHost.kt`).

## 4. File dan kelas

| File | Kelas / fungsi | Peran |
|---|---|---|
| `domain/model/KamarDenganPenghuni.kt` | `KamarDenganPenghuni`, `List<Kamar>.denganPenghuniAktif()` | Status kamar dihitung dari penghuni aktif (BR-01, FR-08) |
| `domain/model/FilterKamar.kt` | `FilterKamar` (enum), `saringKamar()`, `bandingkanNomorKamar()` | Filter, pencarian, urutan natural nomor kamar |
| `domain/usecase/SimpanKamar.kt` | `SimpanKamar`, `InputKamar`, `GalatKamar`, `HasilSimpanKamar` (sealed) | Validasi dan simpan kamar (FR-02, FR-03, NFR-05, Q-12) |
| `domain/usecase/HapusAtauArsipkanKamar.kt` | `HapusAtauArsipkanKamar`, `HasilHapusKamar` (sealed) | BR-12, FR-04 |
| `domain/repository/TransactionRunner.kt` | `TransactionRunner` (interface) | Transaksi lintas repository |
| `data/local/RoomTransactionRunner.kt` | `RoomTransactionRunner` | Implementasi dengan `withTransaction` Room |
| `data/fake/FakeTransactionRunner.kt` | `FakeTransactionRunner` | Implementasi untuk unit test |
| `di/RepositoryModule.kt` | `bindTransactionRunner()` | Binding Hilt |
| `ui/kamar/KamarListScreen.kt` | `KamarListScreen`, `KamarListContent` | Layar 2 Daftar Kamar |
| `ui/kamar/KamarListViewModel.kt` | `KamarListViewModel`, `KamarListUiState`, `KamarItemUi` | Logika daftar kamar |
| `ui/kamar/DetailKamarScreen.kt` | `DetailKamarScreen`, `DetailKamarContent` | Layar 3 Detail Kamar dan dialog hapus |
| `ui/kamar/DetailKamarViewModel.kt` | `DetailKamarViewModel`, `DetailKamarUiState` | Logika detail dan hapus |
| `ui/kamar/FormKamarScreen.kt` | `FormKamarScreen`, `FormKamarContent`, `KamarForm` | Layar 4 Tambah / Edit Kamar |
| `ui/kamar/FormKamarViewModel.kt` | `FormKamarViewModel`, `FormKamarUiState` | Logika formulir |
| `ui/kamar/KamarComponents.kt` | `StatusKamarBadge`, `GalatKamar.teks()` | Badge status kamar, teks galat |
| `ui/components/StatusBadge.kt` | `StatusBadge` | Badge status bersama (teks + warna, warna dianimasikan) |
| `ui/navigation/KostKuNavHost.kt` | `kembaliDenganPesan()`, `pesanMasuk()`, `hapusPesanMasuk()` | Rute F-01 dan pesan antarlayar |
| `util/Extensions.kt` | `Long.formatRupiah()`, `LocalDate.formatTanggal()` | Format uang dan tanggal untuk semua fitur |
| `ui/theme/Dimens.kt` | `JarakMini`, `RuangBawahFab` | Token ukuran baru |
| `res/values/strings.xml` | String di bawah komentar `F-01 Manajemen kamar` | Teks UI |

## 5. Bukti OOP (Tabel 3)

| Konsep | Kelas / file | Alasan satu kalimat |
|---|---|---|
| Interface / abstract class | `TransactionRunner` (`domain/repository/TransactionRunner.kt`) | Use case domain bisa menjalankan beberapa operasi secara atomik tanpa bergantung pada Room |
| Implementasi #1 | `RoomTransactionRunner` | Transaksi sebenarnya memakai `withTransaction` Room |
| Implementasi #2 | `FakeTransactionRunner` | Unit test tanpa database, sekaligus menghitung jumlah transaksi |
| Pewarisan (base → subclass) | `BaseViewModel` → `KamarListViewModel`, `DetailKamarViewModel`, `FormKamarViewModel` | Ketiganya memakai `launchSafely()` dan kanal `UiEvent` dari induk tanpa menulis ulang penanganan galat |
| Visibility | `private val _uiState`, `_filter`, `_kueri` di `KamarListViewModel`; `private val kamarId` di `DetailKamarViewModel`; `internal fun GalatKamar.teks()` | State hanya bisa diubah dari ViewModel; layar hanya membaca `StateFlow` |
| Null safety | `requireNotNull(savedStateHandle.get<Long>(...)) { ... }` di `DetailKamarViewModel`; `requireNotNull(...) { "Kamar yang akan diubah tidak ditemukan." }` di `SimpanKamar` dan `FormKamarViewModel`; `penghuniAktif?.nama`, `getPenghuniAktifByKamar(id)?.let { ... }`, `catatan.trim().ifEmpty { null }`, `kamar?.let { ... } ?: ...` | Kamar dan penghuni aktif memang bisa tidak ada; tidak ada `!!` |

## 6. Coverage Checklist (Tabel 4)

| # | Topik | Di mana (kelas / file / fungsi) |
|---|---|---|
| 1 | Kotlin essentials | `when` di `SimpanKamar.invoke()`, `HapusAtauArsipkanKamar.invoke()`, `FilterKamar.cocok()`; `if` di `bandingkanNomorKamar()` |
| 2 | OOP | `TransactionRunner` + 2 implementasi; `BaseViewModel` → 3 ViewModel kamar; `override` di `RoomTransactionRunner` dan `FakeTransactionRunner` |
| 3 | Data class, enum, companion object, extension, collections | `KamarDenganPenghuni`, `InputKamar`, `KamarItemUi` (data class); `FilterKamar`, `GalatKamar` (enum); `SimpanKamar.Companion` (`normalisasiNomorKamar()`, `parseTarif()`); extension `denganPenghuniAktif()`, `formatRupiah()`, `formatTanggal()`, `GalatKamar.teks()`; `associateBy`, `count` |
| 4 | Lambda, higher-order, map/filter/sortedBy, scope functions | `saringKamar()` (`filter`, `sortedWith` dengan lambda); `TransactionRunner.jalankan(block)` (higher-order); `let`, `takeIf`, `ifEmpty` |
| 5 | Compose basics | `KamarForm` (`OutlinedTextField`, `onValueChange`), `Button`/`OutlinedButton` di `FormKamarContent` |
| 6 | Layout dan Material 3 | `Scaffold` + `TopAppBar` + `ExtendedFloatingActionButton` di `KamarListContent`; `Row`, `Column`, `Box` |
| 7 | State | `rememberSaveable { mutableStateOf(false) }` untuk dialog hapus di `DetailKamarContent`; state hoisting di `KamarForm` dan `*Content` |
| 8 | LazyColumn, Card | `LazyColumn` + `items(key = { it.id })` + `Card` di `KamarListContent` |
| 9 | UI/UX dan aksesibilitas | `StatusBadge` menulis status sebagai teks; `contentDescription` pada tombol kembali, ubah, dan hapus pencarian; tombol `heightIn(min = Dimens.UkuranSentuhMinimum)` |
| 10 | MVVM | `KamarList*`, `DetailKamar*`, `FormKamar*` (Screen + ViewModel + UiState) |
| 11 | UI State + StateFlow + UDF | `_uiState`/`uiState` di tiga ViewModel; event naik lewat lambda `onKueriBerubah`, `onSimpan`, `onKonfirmasiHapus` |
| 12 | Navigation Compose | Rute `Screen.Kamar`, `Screen.DetailKamar` (argumen `kamarId`), `Screen.FormKamar` (argumen opsional `kamarId`) di `KostKuNavHost` |
| 13 | Coroutines | `suspend operator fun invoke()` di use case; `launchSafely` di ViewModel; `combine` dan `first()` pada Flow |
| 15 | Repository Pattern | Use case dan ViewModel hanya bergantung pada `KamarRepository`, `PenghuniRepository`, `TransactionRunner` |
| 16 | Room | `RoomTransactionRunner` (`withTransaction`); `KamarDao` lewat `KamarRepositoryImpl` |
| 20 | Automated test | `SimpanKamarTest`, `HapusAtauArsipkanKamarTest`, `FilterKamarTest`, `KamarListViewModelTest`, `ExtensionsTest` |
| 21 | Animasi | `Modifier.animateItem()` di `LazyColumn`; `animateColorAsState` di `StatusBadge`; `AnimatedVisibility` di `KamarListContent` dan `FormKamarContent` |

## 7. Aturan bisnis dan validasi

- **BR-01, FR-08**: `KamarDenganPenghuni.status` bernilai TERISI jika ada penghuni aktif (`tanggalKeluar == null`), selain itu KOSONG. Status tidak disimpan di database.
- **BR-12, FR-04**: `HapusAtauArsipkanKamar` dijalankan di dalam satu transaksi. Ada penghuni aktif → `DitolakAdaPenghuniAktif`. Ada riwayat penghuni → `KamarRepository.arsipkan()`. Tanpa riwayat → `KamarRepository.hapusPermanen()`. Riwayat tagihan tercakup oleh riwayat penghuni karena setiap tagihan milik seorang penghuni. Foreign key `RESTRICT` di `PenghuniEntity` menjadi pengaman tambahan di database.
- **NFR-05, SC-01**: `SimpanKamar` menolak nomor kosong (`NOMOR_KOSONG`), nomor yang sudah dipakai kamar aktif (`NOMOR_DIPAKAI`) atau kamar arsip (`NOMOR_DIPAKAI_KAMAR_ARSIP`), tarif kosong (`TARIF_KOSONG`), dan tarif ≤ 0 atau terlalu besar (`TARIF_TIDAK_VALID`). Jika ditolak, tidak ada data yang tersimpan.
- **Normalisasi nomor kamar**: `SimpanKamar.normalisasiNomorKamar()` membuang spasi dan awalan "Kamar", jadi "Kamar 05" disimpan sebagai "05" dan ditampilkan sebagai "Kamar 05". Perbandingan nomor tidak membedakan huruf besar.
- **Q-12**: saat tarif kamar berubah, `tarifSewa` penghuni aktif ikut diperbarui dalam transaksi yang sama. Penghuni lama dan tagihan yang sudah dibuat tidak berubah. Jika tarif tidak berubah, `tarifSewa` penghuni tidak disentuh.
- **BR-02 (tampilan)**: tombol check-in hanya tampil di kamar KOSONG (`DetailKamarUiState.bisaCheckIn`). Penolakan check-in di logika menjadi bagian F-02.

## 8. Pengujian

**Otomatis** (`./gradlew testDebugUnitTest`: 34 tes, semua lulus)

| Tes | File | Yang diuji |
|---|---|---|
| `SimpanKamarTest` (10 tes) | `app/src/test/java/com/kostku/domain/usecase/SimpanKamarTest.kt` | SC-01 (20 kamar, Kamar 05 kedua ditolak), normalisasi nomor, nomor/tarif kosong, tarif nol, nomor kamar arsip, FR-03 ubah, ubah ke nomor lain ditolak, Q-12 tarif penghuni aktif dalam satu transaksi, tarif tetap, catatan kosong |
| `HapusAtauArsipkanKamarTest` (3 tes) | `app/src/test/java/com/kostku/domain/usecase/HapusAtauArsipkanKamarTest.kt` | SC-10: Kamar 07 (Dimas) ditolak, Kamar 20 (Yoga) diarsipkan dan riwayat tetap ada, kamar tanpa riwayat dihapus permanen |
| `FilterKamarTest` (5 tes) | `app/src/test/java/com/kostku/domain/model/FilterKamarTest.kt` | BR-01, FR-08 (penghuni check-out tidak membuat kamar terisi), filter, urutan natural, pencarian |
| `KamarListViewModelTest` (4 tes) | `app/src/test/java/com/kostku/ui/kamar/KamarListViewModelTest.kt` | Kamar arsip tidak tampil, jumlah per filter, filter + pencarian, kamar baru langsung KOSONG, state daftar kosong |
| `ExtensionsTest` (2 tes) | `app/src/test/java/com/kostku/util/ExtensionsTest.kt` | `formatRupiah()`, `formatTanggal()` |

**Manual** (dijalankan di ponsel Android oleh Niko, 15 Desember 2026)

| Skenario | Langkah | Hasil yang diharapkan | Lulus? |
|---|---|---|---|
| SC-01 | Tab Kamar → Tambah Kamar → isi 01 sampai 20, tarif 800000. Lalu tambah 05 sekali lagi | 20 kamar tampil dengan badge KOSONG; 05 kedua ditolak dengan pesan "Nomor kamar sudah dipakai." | ☑ |
| SC-01 (turunan) | Simpan dengan nomor atau tarif kosong | Pesan galat di bawah kolom, tidak ada kamar baru | ☑ |
| FR-03 | Buka Kamar 03 → ikon Ubah → ganti tarif menjadi 850000 → Simpan | Detail menampilkan Rp850.000 / bulan dan snackbar "Kamar 03 diperbarui" | ☑ |
| SC-10 (tanpa riwayat) | Buka kamar tanpa penghuni → Hapus atau Arsipkan Kamar → Hapus | Kembali ke daftar, kamar hilang, snackbar "Kamar .. dihapus." | ☑ |
| SC-10 (berpenghuni dan arsip) | Butuh check-in dan check-out dari F-02 | Kamar berpenghuni ditolak; kamar yang pernah dihuni diarsipkan | Belum bisa diuji: check-in (F-02) belum ada. Logikanya lulus di `HapusAtauArsipkanKamarTest` |

## 9. Tangkapan layar

(Belum ada. Tambahkan gambar di `docs/features/img/` setelah uji manual di emulator.)

## 10. Batasan dan catatan

- **Badge tagihan terburuk (UC-01 A1)** belum tampil karena bergantung pada F-04. Slot sudah ada di `KamarItemUi.statusTagihanTerburuk`. Setelah F-04 di-merge, isi slot ini di `KamarListViewModel` dan tampilkan badge di `KartuKamar` memakai `StatusBadge` agar tampilannya seragam.
- **Detail kamar** baru menampilkan info kamar dan penghuni aktif. Status tagihan berjalan dan riwayat pembayaran (F-03/F-04) serta tombol check-out (F-02) ditambahkan oleh fitur tersebut. Rute check-out belum ada di `Screen`.
- **Kamar arsip** tidak bisa dilihat atau dipulihkan dari aplikasi (PRD tidak membahasnya). Nomornya tetap terpakai karena index `UNIQUE` pada `KamarEntity`, sehingga dibuat galat khusus `NOMOR_DIPAKAI_KAMAR_ARSIP`.
- **Untuk anggota lain**: `TransactionRunner` bisa dipakai F-02 untuk check-in + tagihan pertama secara atomik. `formatRupiah()` dan `formatTanggal()` di `util/Extensions.kt` sebaiknya dipakai semua layar. `StatusBadge` dipakai untuk badge status tagihan (F-04).
- **Pesan antarlayar** memakai `SavedStateHandle` milik layar sebelumnya (`kembaliDenganPesan()` di `KostKuNavHost.kt`). Layar lain boleh memakai pola yang sama.
- Pesan snackbar dari ViewModel (hapus ditolak, diarsipkan, tersimpan) masih ditulis langsung di ViewModel, mengikuti pola `BaseViewModel.pesanGalatUmum`.
