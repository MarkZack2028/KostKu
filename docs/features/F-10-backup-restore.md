# F-10: Backup dan Restore JSON

| | |
|---|---|
| Pemilik | Anjalin Aida Faza |
| Branch / PR | `feature/F-10-backup-restore` |
| Status | Selesai |
| Tanggal selesai | 2027-02-20 |

## 1. Ringkasan

Fitur ini memungkinkan pemilik kos mencadangkan (backup) seluruh data kos (kamar, penghuni, tagihan, pembayaran, alokasi pembayaran, dan pengaturan) ke dalam satu berkas JSON menggunakan Storage Access Framework (SAF). Pemilik kos dapat memulihkan (restore) seluruh data tersebut di perangkat atau HP baru, dengan pemeriksaan keabsahan berkas *sebelum* dialog konfirmasi muncul (UC-16) dan restorasi data secara atomik. UI terintegrasi langsung pada kartu "C. Manajemen Data Lokal" di `PengaturanScreen`.

## 2. Referensi PRD

| Jenis | ID |
|---|---|
| Fitur | F-10 |
| Kebutuhan fungsional | FR-24 |
| Aturan bisnis | BR-01, BR-04, BR-07, NFR-03 |
| Skenario yang sudah diuji | SC-14 |
| Use case | UC-16 |

## 3. Cara kerja

1. **Backup**:
   - Pengguna menekan baris "Cadangkan Data (JSON)" pada kartu "C. Manajemen Data Lokal" di `PengaturanScreen`.
   - `BackupCard` memanggil `BackupViewModel.mulaiEkspor`.
   - `EksporBackupJson` mengambil `BackupData` dari `BackupRepositoryImpl` (membaca seluruh entitas Room dari `KamarDao`, `PenghuniDao`, `TagihanDao`, `PembayaranDao`, `AlokasiPembayaranDao`, serta `SettingsRepository`), lalu menyusunnya ke format string JSON via `BackupJsonSerializer`.
   - SAF (`ActivityResultContracts.CreateDocument`) menyimpan berkas ke penyimpanan perangkat pengguna (`kostku_backup_YYYY-MM-DD.json`).

2. **Restore**:
   - Pengguna menekan baris "Pulihkan Data (JSON)" dan memilih berkas JSON via SAF (`ActivityResultContracts.OpenDocument`).
   - `BackupViewModel` memanggil use case `ValidasiBackupJson` untuk memeriksa keabsahan berkas *sebelum* dialog konfirmasi muncul (UC-16).
   - Jika valid, `AlertDialog` konfirmasi ditampilkan. Pengguna mengonfirmasi $\rightarrow$ `BackupViewModel` memanggil `ImporBackupJson`.
   - `BackupRepositoryImpl.pulihkanData(backupData)` mengeksekusi transaksi Room secara atomik via `TransactionRunner`:
     1. Menghapus data dari tabel anak ke induk (`alokasi_pembayaran` $\rightarrow$ `pembayaran` $\rightarrow$ `tagihan` $\rightarrow$ `penghuni` $\rightarrow$ `kamar`).
     2. Mengisi data dari tabel induk ke anak (`kamar` $\rightarrow$ `penghuni` $\rightarrow$ `tagihan` $\rightarrow$ `pembayaran` $\rightarrow$ `alokasi_pembayaran`) dengan mempertahankan ID asli.
   - Setelah transaksi Room berhasil, `SettingsRepository.perbarui` menulis preferensi pengaturan.
   - UI memperbarui state dan menampilkan Snackbar status ("Seluruh data berhasil dipulihkan").

## 4. File dan kelas

| File | Kelas / fungsi | Peran |
|---|---|---|
| `ui/backup/BackupCard.kt` | `BackupCard`, `BackupCardContent` | Komponen stateful & stateless UI "C. Manajemen Data Lokal" dengan SAF launchers & preview |
| `ui/backup/BackupViewModel.kt` | `BackupViewModel`, `BackupUiState` | Logika UI ViewModel |
| `domain/model/BackupData.kt` | `BackupData` | Data class kontainer backup |
| `domain/repository/BackupRepository.kt` | `BackupRepository` | Interface repositori backup |
| `domain/usecase/EksporBackupJson.kt` | `EksporBackupJson`, `HasilBackup` | Use case ekspor backup JSON |
| `domain/usecase/ImporBackupJson.kt` | `ImporBackupJson`, `HasilRestore` | Use case impor & transaksi restore JSON |
| `domain/usecase/ValidasiBackupJson.kt` | `ValidasiBackupJson`, `HasilValidasiBackup` | Use case validasi keabsahan berkas JSON |
| `data/local/BackupJsonSerializer.kt` | `BackupJsonSerializer` | Serializer & deserializer JSON |
| `data/repository/BackupRepositoryImpl.kt` | `BackupRepositoryImpl` | Implementasi Room + DataStore + TransactionRunner |
| `data/fake/FakeBackupRepository.kt` | `FakeBackupRepository` | Implementasi fake in-memory |
| `di/RepositoryModule.kt` | `bindBackupRepository` | Hilt DI Binding |

## 5. Bukti OOP (Tabel 3)

| Konsep | Kelas / file | Alasan satu kalimat |
|---|---|---|
| Interface / abstract class | `BackupRepository` (`domain/repository/BackupRepository.kt`) | Interface kontrak operasi backup dan restore. |
| Implementasi #1 | `BackupRepositoryImpl` (`data/repository/BackupRepositoryImpl.kt`) | Implementasi konkret berbasis Room, DataStore, dan `TransactionRunner`. |
| Implementasi #2 | `FakeBackupRepository` (`data/fake/FakeBackupRepository.kt`) | Implementasi konkret in-memory untuk unit test dan UI preview. |
| Pewarisan (base $\rightarrow$ subclass) | `BackupViewModel` (`ui/backup/BackupViewModel.kt`) | Turunan `BaseViewModel` untuk penanganan coroutine dan error launcher yang aman. |
| Visibility | `BackupViewModel._uiState` | Enkapsulasi `private val _uiState` diekspos sebagai `val uiState: StateFlow`. |
| Null safety | `BackupJsonSerializer.getStringOrNull()` | Menangani nilai nullable pada JSON dengan `?.`, `?:`, dan `isNull`. |

## 6. Coverage Checklist (Tabel 4)

| # | Topik | Di mana (kelas / file / fungsi) |
|---|---|---|
| 13 | Coroutines: suspend function, scope, dispatcher, error handling | `EksporBackupJson.invoke()`, `ImporBackupJson.invoke()`, `ValidasiBackupJson.invoke()`, `BackupRepositoryImpl.pulihkanData()` |
| 14 | REST API / HTTP / JSON / Retrofit (Justifikasi data lokal) | `BackupJsonSerializer.serialize()`, `BackupJsonSerializer.deserialize()` (Bukti penggunaan JSON nyata) |

## 7. Aturan bisnis dan validasi

- **BR-01 & BR-07**: Status kamar dan tagihan tidak disimpan di database. Yang dicadangkan adalah entitas basis data murni dan pengaturan.
- **Validasi Berkas Restore (UC-16)**: `ValidasiBackupJson` memeriksa keabsahan berkas (versi, kelengkapan bidang, format tanggal/enum) *sebelum* dialog konfirmasi muncul. Jika tidak valid, dialog konfirmasi tidak ditampilkan dan pesan galat muncul.
- **Transaksi Atomik**: Restorasi basis data dijalankan dalam `transactionRunner.jalankan { ... }` dengan urutan penghapusan anak $\rightarrow$ induk dan pengisian induk $\rightarrow$ anak.

## 8. Pengujian

**Otomatis**
- `EksporBackupJsonTest.kt`, `ImporBackupJsonTest.kt`, `ValidasiBackupJsonTest.kt`, `BackupViewModelTest.kt`. Seluruh unit test lulus.
