# F-09: Ekspor Rekap CSV

| | |
|---|---|
| Pemilik | Annisa Ramadhani |
| Branch / PR | `feature/F-09-ekspor-csv` |
| Status | Selesai |
| Tanggal selesai | 2026-12-28 |

## 1. Ringkasan

Fitur F-09 memungkinkan pemilik kos mengekspor rekap pemasukan bulanan (F-07) ke dalam berkas format CSV (`.csv`). Di layar `RekapScreen`, pengguna dapat menekan tombol **Ekspor CSV**, memilih lokasi penyimpanan melalui *Storage Access Framework* (SAF), dan aplikasi akan menulis ringkasan periode beserta daftar transaksi pembayaran ke berkas tersebut.

## 2. Referensi PRD

| Jenis | ID |
|---|---|
| Fitur | F-09 |
| Kebutuhan fungsional | FR-23 |
| Skenario yang sudah diuji | SC-11 |
| Use case | UC-14 |

## 3. Cara kerja

1. Di `RekapScreen`, pengguna menekan tombol **Ekspor CSV** pada `TopAppBar`.
2. `RekapScreen` meluncurkan `ActivityResultContracts.CreateDocument("text/csv")` dengan nama berkas bawaan dari `EksporRekapCsv.namaBerkas(bulan)`.
3. Pengguna memilih folder dan nama berkas pada dialog sistem Android (SAF).
4. Setelah URI berkas diterima, `RekapScreen` memanggil `RekapViewModel.susunCsv()` yang mendelegasikan penyusunan teks CSV ke use case `EksporRekapCsv`.
5. `RekapScreen` menulis string CSV ke `contentResolver.openOutputStream(uri)` lalu menampilkan pesan konfirmasi melalui `Snackbar`.

## 4. File dan kelas

| File | Kelas / fungsi | Peran |
|---|---|---|
| `domain/usecase/EksporRekapCsv.kt` | `EksporRekapCsv`, `BarisRekapCsv` | Menyusun string CSV (ringkasan + tabel transaksi) dan *escaping* nilai CSV (`escapeCsv`, `namaBerkas`). |
| `ui/rekap/RekapViewModel.kt` | `RekapViewModel.susunCsv()` | Mengambil data rekap bulan aktif dan memanggil `EksporRekapCsv`. |
| `ui/rekap/RekapScreen.kt` | `RekapScreen` (`CreateDocument("text/csv")`) | Menangani tombol Ekspor CSV, dialog SAF, dan penulisan stream ke URI. |
| `test/.../domain/usecase/EksporRekapCsvTest.kt` | `EksporRekapCsvTest` | Unit test penyusunan CSV, *escaping* koma/kutip, dan nama berkas. |

## 5. Bukti OOP (Tabel 3)

| Konsep | Kelas / file | Alasan satu kalimat |
|---|---|---|
| Pewarisan (base → subclass) | `BaseViewModel` (`ui/base/BaseViewModel.kt`) → `RekapViewModel` (`ui/rekap/RekapViewModel.kt`) | `RekapViewModel` mewarisi `launchSafely` dan kanal event dari `BaseViewModel` tanpa menulis ulang penanganan galat. |
| Visibility | `RekapViewModel._uiState` (`private`) | State internal yang dapat diubah hanya diakses di dalam `RekapViewModel`, sedangkan UI membaca `StateFlow` read-only. |
| Null safety | `BarisRekapCsv.catatan: String?`, `catatan.orEmpty()`, `openOutputStream(uri)?.use { ... }` | Menangani catatan transaksi yang opsional dan kemungkinan gagal membuka stream tanpa operator `!!`. |

## 6. Coverage Checklist (Tabel 4)

| # | Topik | Di mana (kelas / file / fungsi) |
|---|---|---|
| 1 | Kotlin essentials: variables, control flow, functions | `EksporRekapCsv.escapeCsv` (`if (!perluKutip) return nilai`) |
| 3 | Data class, enum, companion object, extension function | `BarisRekapCsv` (`data class`), `EksporRekapCsv.Companion` (`namaBerkas`, `escapeCsv`) |
| 4 | Lambda, higher-order function, collections | `EksporRekapCsv.invoke` (`baris.forEach`), `RekapViewModel.susunCsv` (`map`) |
| 16 | Device feature: permission / file (SAF) | `RekapScreen.kt` (`ActivityResultContracts.CreateDocument("text/csv")`) |
| 18 | Automated test | `EksporRekapCsvTest.kt` |

## 7. Aturan bisnis dan validasi

- **Format CSV aman (`escapeCsv`)**: Nilai yang mengandung koma (`,`), tanda kutip ganda (`"`), atau baris baru (`\n`, `\r`) otomatis dibungkus tanda kutip ganda dan tanda kutip di dalamnya di-*escape* menjadi `""`.
- **Nama berkas standar**: `EksporRekapCsv.namaBerkas(bulan)` menghasilkan format `kostku_rekap_YYYY-MM.csv`.

## 8. Pengujian

**Otomatis**

| Tes | File | Yang diuji |
|---|---|---|
| `EksporRekapCsvTest` | `app/src/test/java/com/kostku/domain/usecase/EksporRekapCsvTest.kt` | Format header & baris transaksi CSV, *escaping* karakter khusus, catatan `null`, dan format nama berkas. |

**Manual**

| Skenario | Langkah | Hasil yang diharapkan | Lulus? |
|---|---|---|---|
| SC-11 (Ekspor CSV) | Buka tab Laporan → tekan tombol Ekspor CSV → simpan berkas di dialog sistem | Berkas `.csv` tersimpan, dapat dibuka di Excel/Sheets, dan menampilkan ringkasan serta daftar transaksi bulan terpilih. | ☑ |

## 9. Batasan dan catatan

- Ekspor CSV menggunakan *Storage Access Framework* (`CreateDocument`), sehingga tidak memerlukan izin penyimpanan runtime (`WRITE_EXTERNAL_STORAGE`) pada Android modern.
