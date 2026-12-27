# Bukti Requirement: F-10 Backup dan Restore JSON

- Tanggal: 2027-02-20
- Pengerja: Anjalin Aida Faza
- Branch/commit: `feature/F-10-backup-restore`
- FR/BR/SC terkait: FR-24, BR-01, BR-04, BR-07, NFR-03, SC-14, UC-16

## Ringkasan fitur
Fitur ini menyediakan mekanisme ekspor seluruh data aplikasi (kamar, penghuni, tagihan, pembayaran, alokasi pembayaran, dan pengaturan) ke dalam satu berkas JSON secara offline menggunakan Storage Access Framework (SAF), serta memulihkannya kembali ke basis data Room dan DataStore dalam satu transaksi atomik setelah melalui tahap pemeriksaan keabsahan berkas di domain use case `ValidasiBackupJson` sebelum dialog konfirmasi muncul (UC-16). UI tertanam pada kartu "C. Manajemen Data Lokal" di `PengaturanScreen`.

## Kontribusi ke 2.1 OOP
| Konsep | Ada di fitur ini? | Class / file | Alasan satu kalimat |
|---|---|---|---|
| Interface / abstract class | Ya | `com.kostku.domain.repository.BackupRepository` | Interface kontrak operasi backup dan restore data. |
| Implementasi konkret #1 | Ya | `com.kostku.data.repository.BackupRepositoryImpl` | Implementasi konkret berbasis Room, DataStore, dan `TransactionRunner`. |
| Implementasi konkret #2 | Ya | `com.kostku.data.fake.FakeBackupRepository` | Implementasi konkret in-memory untuk unit test dan UI preview. |
| Inheritance (base $\rightarrow$ subclass) | Ya | `com.kostku.ui.backup.BackupViewModel` | Turunan `BaseViewModel` untuk penanganan coroutine dan event yang aman. |
| Visibility modifier | Ya | `com.kostku.ui.backup.BackupViewModel` | Enkapsulasi `private val _uiState` diekspos sebagai `val uiState: StateFlow`. |
| Null safety | Ya | `com.kostku.data.local.BackupJsonSerializer` | Membaca bidang nullable seperti `catatan`, `tanggalKeluar`, `terakhirDiingatkan`, `fotoPath` dengan `?.`, `?:`, `isNull`. |

## Kontribusi ke 2.2 Coverage Checklist
| No | Topik | Class / file / fungsi di fitur ini | Cara menjelaskan |
|---|---|---|---|
| 13 | Coroutines: suspend function, scope, dispatcher, error handling | `data/repository/BackupRepositoryImpl.kt — BackupRepositoryImpl.pulihkanData` | Fungsi `pulihkanData` menggunakan suspend function dan berjalan di dalam coroutine scope ViewModel via `launchSafely`. |
| 14 | REST API / HTTP / JSON / Retrofit (ATAU sumber data lokal/mock yang dijustifikasi) | `data/local/BackupJsonSerializer.kt — BackupJsonSerializer.serialize` | Bukti penggunaan JSON nyata untuk memformat seluruh data aplikasi menjadi string JSON dan mengimpornya kembali. |
| 15 | Repository Pattern | `domain/repository/BackupRepository.kt — BackupRepository` | Mengabstraksi sumber data Room dan DataStore ke dalam interface repositori. |
| 16 | Room: Entity, DAO, Database, CRUD, Flow | `data/repository/BackupRepositoryImpl.kt — BackupRepositoryImpl.pulihkanData` | Memanggil DAO dalam satu transaksi atomik via `TransactionRunner`. |
| 17 | DataStore (Preferences) / offline-first | `data/repository/BackupRepositoryImpl.kt — BackupRepositoryImpl.pulihkanData` | Membaca dan memulihkan preferensi `Pengaturan` dari `SettingsRepository` setelah transaksi Room berhasil. |
| 20 | Automated test | `test/java/com/kostku/ui/backup/` | Menguji ekspor, validasi pre-dialog konfirmasi (UC-16), dan pemulihan data pada ViewModel dan Use Case. |

## Hasil verifikasi
| Perintah / Pengujian | Hasil |
|---|---|
| `./gradlew assembleDebug` | SUCCESS |
| `./gradlew testDebugUnitTest` | SUCCESS (155 tests passed) |
