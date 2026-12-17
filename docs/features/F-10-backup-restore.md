# F-10: Backup dan Restore JSON

| | |
|---|---|
| Pemilik | Anjalin Aida Faza |
| Branch / PR | `feature/F-10-backup-restore` |
| Status | Selesai |
| Tanggal selesai | 2027-02-20 |

## 1. Ringkasan

Fitur ini memungkinkan pemilik kos mencadangkan (backup) seluruh data kos (kamar, penghuni, tagihan, pembayaran, alokasi pembayaran, dan pengaturan) ke dalam satu berkas JSON menggunakan Storage Access Framework (SAF). Pemilik kos dapat memulihkan (restore) seluruh data tersebut di perangkat atau HP baru, dengan pemeriksaan keabsahan berkas dan konfirmasi sebelum menimpa data lokal secara atomik.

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
   - Pengguna menekan tombol "Cadangkan Data" pada `BackupScreen`.
   - `BackupViewModel` memanggil use case `EksporBackupJson`.
   - `EksporBackupJson` mengambil `BackupData` dari `BackupRepositoryImpl` (membaca seluruh entitas Room dari `KamarDao`, `PenghuniDao`, `TagihanDao`, `PembayaranDao`, `AlokasiPembayaranDao`, serta `SettingsRepository`), lalu mendownload/menyusunnya ke format string JSON via `BackupJsonSerializer`.
   - SAF (`ActivityResultContracts.CreateDocument`) menyimpan berkas ke penyimpanan perangkat pengguna (`kostku_backup_YYYY-MM-DD.json`).

2. **Restore**:
   - Pengguna menekan tombol "Pulihkan Data" dan memilih berkas JSON via SAF (`ActivityResultContracts.OpenDocument`).
   - `BackupViewModel` menyimpan konten berkas dan menampilkan `AlertDialog` konfirmasi.
   - Pengguna mengonfirmasi restore $\rightarrow$ `BackupViewModel` memanggil `ImporBackupJson`.
   - `ImporBackupJson` melakukan validasi JSON via `BackupJsonSerializer.deserialize(jsonString)` (memastikan struktur, tipe data, dan versi valid *sebelum* menghapus data apa pun).
   - `BackupRepositoryImpl.pulihkanData(backupData)` mengeksekusi transaksi Room secara atomik via `TransactionRunner`:
     1. Menghapus data dari tabel anak ke induk (`alokasi_pembayaran` $\rightarrow$ `pembayaran` $\rightarrow$ `tagihan` $\rightarrow$ `penghuni` $\rightarrow$ `kamar`).
     2. Mengisi data dari tabel induk ke anak (`kamar` $\rightarrow$ `penghuni` $\rightarrow$ `tagihan` $\rightarrow$ `pembayaran` $\rightarrow$ `alokasi_pembayaran`) dengan mempertahankan ID asli.
   - Setelah transaksi Room berhasil, `SettingsRepository.perbarui` menulis preferensi pengaturan.
   - UI memperbarui state dan menampilkan Snackbar status ("Seluruh data berhasil dipulihkan").

## 4. File dan kelas

| File | Kelas / fungsi | Peran |
|---|---|---|
| `ui/backup/BackupScreen.kt` | `BackupScreen` | Tampilan Screen dengan SAF launcher |
| `ui/backup/BackupContent.kt` | `BackupContent` | Content UI stateless untuk Compose Preview |
| `ui/backup/BackupViewModel.kt` | `BackupViewModel`, `BackupUiState` | Logika UI ViewModel |
| `domain/model/BackupData.kt` | `BackupData` | Data class kontainer backup |
| `domain/repository/BackupRepository.kt` | `BackupRepository` | Interface repositori backup |
| `domain/usecase/EksporBackupJson.kt` | `EksporBackupJson`, `HasilBackup` | Use case ekspor backup JSON |
| `domain/usecase/ImporBackupJson.kt` | `ImporBackupJson`, `HasilRestore` | Use case impor & validasi restore JSON |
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
| Null safety | `BackupJsonSerializer.getStringOrNull()` | Menangani nilai nullable pada JSON (seperti `catatan`, `tanggalKeluar`, `terakhirDiingatkan`, `fotoPath`) dengan `?.`, `?:`, dan `isNull`. |

## 6. Coverage Checklist (Tabel 4)

| # | Topik | Di mana (kelas / file / fungsi) |
|---|---|---|
| 13 | Coroutines: suspend function, scope, dispatcher, error handling | `EksporBackupJson.invoke()`, `ImporBackupJson.invoke()`, `BackupRepositoryImpl.pulihkanData()`, `BackupViewModel.launchSafely` |
| 14 | REST API / HTTP / JSON / Retrofit (Justifikasi data lokal) | `BackupJsonSerializer.serialize()`, `BackupJsonSerializer.deserialize()` (Bukti penggunaan JSON nyata) |

## 7. Aturan bisnis dan validasi

- **BR-01 & BR-07**: Status kamar dan tagihan tidak disimpan di database. Yang dicadangkan adalah entitas basis data murni dan pengaturan.
- **Validasi Berkas Restore**: `BackupJsonSerializer.deserialize()` memeriksa keabsahan berkas (versi, kelengkapan bidang, format tanggal/enum) sebelum transaksi penghapusan database dipanggil (`ImporBackupJson`). Jika tidak valid, melempar `HasilRestore.Gagal` dan data lokal tidak disentuh.
- **Transaksi Atomik**: Restorasi basis data dijalankan dalam `transactionRunner.jalankan { ... }` dengan urutan penghapusan anak $\rightarrow$ induk dan pengisian induk $\rightarrow$ anak.

## 8. Pengujian

**Otomatis**

| Tes | File | Yang diuji |
|---|---|---|
| `eksporBackupJson menghasilkan JSON valid berisi seluruh entitas data (SC-14)` | `EksporBackupJsonTest.kt` | Ekspor JSON menghasilkan string JSON valid sesuai model |
| `imporBackupJson memulihkan data ke database dan pengaturan dengan benar (SC-14)` | `ImporBackupJsonTest.kt` | Impor JSON memulihkan seluruh data dan preferensi |
| `imporBackupJson menolak berkas JSON rusak atau struktur tidak valid (SC-14 E1)` | `ImporBackupJsonTest.kt` | Berkas JSON rusak ditolak dan mengembalikan galat |
| `mulaiEkspor memanggil callback dengan string JSON` | `BackupViewModelTest.kt` | State ViewModel saat ekspor |
| `pilihBerkasRestore menampilkan dialog konfirmasi dan simpan info berkas` | `BackupViewModelTest.kt` | Alur konfirmasi dialog restore |
| `konfirmasiRestore memulihkan data dan menampilkan pesan sukses (SC-14)` | `BackupViewModelTest.kt` | Eksekusi restore berhasil pada ViewModel |
| `konfirmasiRestore dengan JSON invalid menampilkan pesan error (SC-14 E1)` | `BackupViewModelTest.kt` | Eksekusi restore gagal pada ViewModel |

**Manual** (diuji pada 17 Desember 2026 di emulator Medium Phone)

| Skenario | Langkah | Hasil yang diharapkan | Lulus? |
|---|---|---|---|
| SC-14 (Backup) | Buka Pengaturan $\rightarrow$ Backup & Restore $\rightarrow$ Cadangkan Data $\rightarrow$ simpan file JSON. | Berkas JSON berhasil disimpan via SAF. | ☑ |
| SC-14 (Restore dengan konfirmasi) | Buka Backup & Restore $\rightarrow$ Pulihkan Data $\rightarrow$ pilih berkas JSON $\rightarrow$ tekan Pulihkan Sekarang pada dialog konfirmasi. | Seluruh data kamar, penghuni, tagihan, pembayaran, dan pengaturan pulih. | ☑ |
| SC-14 (Batal restore) | Buka Backup & Restore $\rightarrow$ Pulihkan Data $\rightarrow$ pilih berkas JSON $\rightarrow$ tekan Batal pada dialog konfirmasi. | Dialog tertutup dan data lokal tidak berubah. | ☑ |
| SC-14 (Simulasi HP baru) | Clear data aplikasi (simulasi pasang di HP baru) $\rightarrow$ Pulihkan Data $\rightarrow$ pilih berkas JSON backup $\rightarrow$ konfirmasi. | Seluruh data dari HP lama tampil kembali dengan lengkap di HP baru. | ☑ |
| SC-14 (E1 File rusak) | Pulihkan Data $\rightarrow$ pilih berkas JSON rusak/invalid. | Ditampilkan pesan galat "Berkas JSON tidak valid", data lokal tidak berubah. | ☑ |

## 10. Batasan dan catatan

- Berkas foto bukti pembayaran dicadangkan dalam bentuk string `fotoPath`. Berkas gambar fisik di penyimpanan lokal perangkat tidak dipindahkan secara otomatis ke perangkat lain.
- Pengaturan kos (`Pengaturan` DataStore) ikut dicadangkan dan dipulihkan.
- Akses ke layar Backup sementara disediakan via tombol pada tab Pengaturan (`Screen.Pengaturan`) karena F-08 masih berupa placeholder.
