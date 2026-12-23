# F-09: Ekspor Rekap CSV

| | |
|---|---|
| Pemilik | Annisa Ramadhani |
| Branch / PR | `feature/F-09-ekspor-csv` / PR #19 (merged) |
| Status | Selesai |
| Tanggal selesai | 2026-12-22 |

## 1. Ringkasan

Dari tab Laporan Pemasukan (F-07), pemilik kos dapat mengekspor ringkasan pemasukan dan seluruh rincian transaksi bulan terpilih ke dalam satu berkas `.csv`. Berkas disimpan ke lokasi yang dipilih pengguna melalui Storage Access Framework (SAF) tanpa memerlukan izin penyimpanan tambahan, dan seluruh proses berjalan offline.

## 2. Referensi PRD

| Jenis | ID |
|---|---|
| Fitur | F-09 |
| Kebutuhan fungsional | FR-23 |
| Aturan bisnis | BR-11 (mengikuti data rekap F-07), BR-15 (offline) |
| Skenario yang sudah diuji | SC-11 (bagian flowchart ekspor CSV) |
| Use case | UC-14 («extend» UC-13) |

## 3. Cara kerja

1. Pemilik kos membuka tab **Laporan** (`RekapScreen`) dan memilih bulan serta tahun yang ingin diekspor.
2. Pemilik mengetuk tombol **Ekspor CSV**.
3. `RekapScreen` memanggil `RekapViewModel.siapkanCsv()`, yang mengubah `daftarPembayaran` di `RekapUiState` menjadi daftar `BarisRekapCsv`, lalu memanggil use case `EksporRekapCsv`.
4. `EksporRekapCsv` menyusun teks CSV (ringkasan periode, total pemasukan, total sisa tagihan, jumlah transaksi, serta tabel rincian transaksi) dan men-escape karakter koma, tanda kutip, maupun baris baru.
5. `RekapScreen` membuka pemilih lokasi penyimpanan sistem Android (`ActivityResultContracts.CreateDocument("text/csv")`) dengan nama berkas bawaan `kostku_rekap_YYYY-MM.csv`.
6. Setelah pengguna memilih lokasi, isi CSV ditulis dalam format UTF-8 lewat `contentResolver.openOutputStream(uri)`.
7. `RekapViewModel.laporkanHasilEkspor(berhasil)` mengirim `UiEvent.TampilkanPesan` untuk menampilkan snackbar berhasil atau gagal.

## 4. File dan kelas

| File | Kelas / fungsi | Peran |
|---|---|---|
| `domain/usecase/EksporRekapCsv.kt` | `EksporRekapCsv`, `BarisRekapCsv`, `namaBerkas()`, `escapeCsv()` | Menyusun isi berkas CSV dan nama berkas, murni Kotlin |
| `ui/rekap/RekapViewModel.kt` | `RekapViewModel.siapkanCsv()`, `laporkanHasilEkspor()` | Menghubungkan `RekapUiState` (F-07) dengan `EksporRekapCsv` |
| `ui/rekap/RekapScreen.kt` | `RekapScreen` (`launcherBuatCsv`), `RekapContent` (tombol Ekspor CSV, `SnackbarHost`) | Membuka SAF `CreateDocument` dan menulis berkas CSV |
| `res/values/strings.xml` | `aksi_ekspor_csv`, `ekspor_csv_berhasil`, `ekspor_csv_gagal` | Teks UI bahasa Indonesia |
| `app/src/test/java/com/kostku/domain/usecase/EksporRekapCsvTest.kt` | `EksporRekapCsvTest` | Unit test pembentuk CSV |

## 5. Bukti OOP (Tabel 3)

| Konsep | Kelas / file | Alasan satu kalimat |
|---|---|---|
| Pewarisan (base → subclass) | `BaseViewModel` → `RekapViewModel` | Memakai kanal `UiEvent` dari induk untuk menampilkan hasil ekspor CSV sebagai snackbar. |
| Visibility | `RekapViewModel._uiState` (private) | State hanya diubah di ViewModel; `siapkanCsv()` membaca nilai terkini dari `_uiState.value`. |
| Null safety | `BarisRekapCsv.catatan: String?` (`catatan.orEmpty()`); `openOutputStream(uri)?.use { ... }` | Catatan transaksi opsional dan stream keluaran SAF bisa null, ditangani tanpa `!!`. |

## 6. Coverage Checklist (Tabel 4)

| # | Topik | Di mana (kelas / file / fungsi) |
|---|---|---|
| 1 | Kotlin essentials | `EksporRekapCsv.invoke()`, `escapeCsv()` (`if`, `StringBuilder`) |
| 3 | Data class, companion object | `BarisRekapCsv`, `EksporRekapCsv.Companion` (`namaBerkas`, `escapeCsv`) |
| 4 | Lambda, koleksi | `baris.forEach`, `joinToString` di `RekapViewModel.siapkanCsv()` |
| 5 | Compose basics | Tombol `OutlinedButton` "Ekspor CSV" di `RekapContent` |
| 9 | UI/UX, aksesibilitas | `heightIn(min = Dimens.UkuranSentuhMinimum)` pada tombol Ekspor CSV; umpan balik via `SnackbarHost` |
| 14 | Format berkas lokal (CSV) | `EksporRekapCsv` + Storage Access Framework (`CreateDocument("text/csv")`) |
| 20 | Automated test | `EksporRekapCsvTest` (4 tes) |

## 7. Aturan bisnis dan validasi

- **BR-11**: data yang diekspor berasal langsung dari `RekapUiState` (F-07), sehingga total pemasukan mengikuti tanggal bayar di bulan terpilih dan total sisa tagihan ditulis terpisah.
- **BR-15**: pembuatan dan penyimpanan CSV sepenuhnya offline melalui Storage Access Framework.
- **Escape CSV**: `EksporRekapCsv.escapeCsv()` membungkus nilai dengan tanda kutip ganda jika mengandung `,`, `"`, `\n`, atau `\r`, serta menggandakan `"` di dalam nilai.
- **Bulan kosong**: jika tidak ada transaksi, berkas CSV tetap valid dengan `Jumlah Transaksi,0` dan baris header tabel.

## 8. Pengujian

**Otomatis** (`EksporRekapCsvTest` — 4 tes)

| Tes | File | Yang diuji |
|---|---|---|
| `SC-11 ekspor CSV Februari 2027 memuat total dan semua transaksi` | `EksporRekapCsvTest.kt` | Header ringkasan dan baris transaksi sesuai data SC-11 |
| `bulan tanpa transaksi menghasilkan CSV dengan jumlah transaksi nol` | `EksporRekapCsvTest.kt` | Bulan kosong tetap menghasilkan CSV valid |
| `nilai dengan koma atau tanda kutip di-escape sesuai format CSV` | `EksporRekapCsvTest.kt` | Fungsi `escapeCsv()` |
| `nama berkas menggunakan format periode YYYY-MM` | `EksporRekapCsvTest.kt` | Fungsi `namaBerkas()` |

**Manual**

| Skenario | Langkah | Hasil yang diharapkan | Lulus? |
|---|---|---|---|
| SC-11 (ekspor CSV) | Buka tab Laporan → pilih bulan → tekan **Ekspor CSV** → simpan di Downloads | Muncul snackbar "Rekap CSV berhasil disimpan." dan berkas `kostku_rekap_YYYY-MM.csv` tersimpan di folder Download | ☑ |
| Buka berkas CSV | Cek lewat Device Explorer (`View → Tool Windows → Device Explorer → /sdcard/Download/`) atau aplikasi spreadsheet di ponsel | Isi berkas terbaca rapi (ringkasan + header + baris transaksi) | ☐ |

## 9. Tangkapan layar

Belum ada.

## 10. Batasan dan catatan

- Emulator Android bawaan umumnya tidak memiliki aplikasi spreadsheet (Google Sheets / Excel), sehingga mengetuk berkas `.csv` langsung dari aplikasi **Files** di emulator dapat menampilkan pesan tidak bisa dibuka. Verifikasi isi berkas di emulator dapat dilakukan lewat **Device Explorer** (`/sdcard/Download/`) atau perintah `adb shell cat /sdcard/Download/kostku_rekap_YYYY-MM.csv`.
- Ekspor CSV belum menggunakan dispatcher IO eksplisit untuk penulisan `OutputStream` karena ukuran rekap bulanan kos kecil (10–30 kamar) sangat kecil.
