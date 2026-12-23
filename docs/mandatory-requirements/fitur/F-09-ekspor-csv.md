# Bukti Requirement: F-09 Ekspor Rekap CSV

- Tanggal: 2026-12-23
- Pengerja: Annisa Ramadhani
- Branch/commit: `feature/F-09-ekspor-csv` / `b08196d` (PR #19, merged)
- FR/BR/SC terkait: FR-23, BR-11 (mengikuti data rekap F-07), BR-15, SC-11 (ekspor CSV), UC-14 («extend» UC-13)

## Ringkasan fitur
F-09 menambahkan tombol **Ekspor CSV** pada tab Laporan Pemasukan (F-07) agar pemilik kos dapat menyimpan ringkasan pemasukan dan seluruh rincian transaksi bulan terpilih ke dalam berkas `.csv`. Berkas disusun di lapisan domain (`EksporRekapCsv`) dan disimpan lewat Storage Access Framework (`CreateDocument("text/csv")`) secara offline.

## Kontribusi ke 2.1 OOP
| Konsep | Ada di fitur ini? | Class / file | Alasan satu kalimat |
|---|---|---|---|
| Interface / abstract class | Tidak (baru) | — | F-09 memakai `RekapViewModel` (turunan `BaseViewModel`) dan use case murni Kotlin `EksporRekapCsv`. |
| Implementasi konkret | Tidak (baru) | — | Tidak menambah implementasi interface baru. |
| Inheritance (base → subclass) | Ya | `BaseViewModel` (`ui/base/BaseViewModel.kt`) → `RekapViewModel` (`ui/rekap/RekapViewModel.kt`) | Memakai kanal `UiEvent` dari induk untuk mengirim pesan hasil ekspor CSV sebagai snackbar. |
| Visibility modifier | Ya | `RekapViewModel._uiState` (`private`) | State yang bisa diubah tetap tersembunyi di ViewModel; `siapkanCsv()` hanya membaca nilainya. |
| Null safety | Ya | `BarisRekapCsv.catatan: String?` (`catatan.orEmpty()`); `RekapScreen.kt` (`openOutputStream(uri)?.use { ... }`) | Catatan transaksi opsional dan stream keluaran SAF bisa null, ditangani tanpa `!!`. |

### Inheritance
- Potongan kode (`ui/rekap/RekapViewModel.kt`):
  ```kotlin
  fun laporkanHasilEkspor(berhasil: Boolean) {
      val pesan = if (berhasil) "Rekap CSV berhasil disimpan." else "Gagal menyimpan berkas CSV. Coba lagi."
      kirimEvent(UiEvent.TampilkanPesan(pesan))
  }
  ```
- Cara menjelaskan: `RekapViewModel` mewarisi `BaseViewModel`, jadi untuk menampilkan snackbar berhasil atau gagal setelah menyimpan CSV cukup memanggil `kirimEvent(UiEvent.TampilkanPesan(...))` tanpa membuat kanal event baru.

### Null safety
- Potongan kode (`domain/usecase/EksporRekapCsv.kt` dan `ui/rekap/RekapScreen.kt`):
  ```kotlin
  sb.appendLine(escapeCsv(item.catatan.orEmpty()))

  val berhasil = runCatching {
      context.contentResolver.openOutputStream(uri)?.use { output ->
          output.write(isi.toByteArray(Charsets.UTF_8))
      } != null
  }.getOrDefault(false)
  ```
- Cara menjelaskan: Catatan transaksi boleh kosong, jadi diubah ke string kosong dengan `orEmpty()`. Saat menulis berkas ke URI hasil Storage Access Framework, stream bisa bernilai null sehingga ditangani dengan `?.use` dan `runCatching`, bukan `!!`.

## Kontribusi ke 2.2 Coverage Checklist
| No | Topik | Class / file / fungsi di fitur ini | Cara menjelaskan |
|---|---|---|---|
| 1 | Kotlin essentials | `domain/usecase/EksporRekapCsv.kt — EksporRekapCsv.invoke`, `escapeCsv` | Menggunakan `StringBuilder`, `if`, dan `forEach` untuk menyusun baris CSV yang valid. |
| 3 | Data class, companion object | `domain/usecase/EksporRekapCsv.kt — BarisRekapCsv`, `EksporRekapCsv.Companion` | `BarisRekapCsv` menampung satu baris transaksi; `Companion` menyediakan `namaBerkas` dan `escapeCsv`. |
| 4 | Lambda, koleksi | `ui/rekap/RekapViewModel.kt — siapkanCsv` (`map`, `joinToString`) | Mengubah daftar transaksi UI menjadi `List<BarisRekapCsv>` untuk diserahkan ke use case. |
| 5 | Compose basics | `ui/rekap/RekapScreen.kt — RekapContent` (`OutlinedButton`, `onClick`) | Menambahkan tombol **Ekspor CSV** dengan event handler `onEksporCsv`. |
| 9 | UI/UX, aksesibilitas | `ui/rekap/RekapScreen.kt — RekapContent` (`Dimens.UkuranSentuhMinimum`, `SnackbarHost`) | Tombol memenuhi tinggi sentuh minimum dan menampilkan umpan balik hasil ekspor lewat snackbar. |
| 14 | Format berkas lokal (CSV) | `domain/usecase/EksporRekapCsv.kt` + `ActivityResultContracts.CreateDocument("text/csv")` | Mendukung ekspor data lokal offline dalam format CSV standar tanpa REST API maupun izin penyimpanan tambahan. |
| 20 | Automated test | `app/src/test/java/com/kostku/domain/usecase/EksporRekapCsvTest.kt` (4 tes) | Menguji hasil CSV skenario SC-11, bulan kosong, escape karakter CSV, dan format nama berkas. |

## Persiapan tanya jawab
1. **Kenapa memakai `CreateDocument` (SAF), bukan menulis langsung ke folder Downloads?** Storage Access Framework tidak membutuhkan izin penyimpanan runtime, aman di semua versi Android modern, dan pengguna bebas memilih lokasi penyimpanan.
2. **Kenapa logika CSV ditaruh di `EksporRekapCsv` (domain), bukan di `RekapScreen`?** Agar murni Kotlin dan bisa dites cepat dengan unit test (`EksporRekapCsvTest`) tanpa Android atau emulator.
3. **Apa fungsi `escapeCsv()`?** Jika catatan atau nama mengandung koma, tanda kutip, atau baris baru, nilainya dibungkus tanda kutip ganda supaya kolom CSV tidak bergeser saat dibuka di Excel/Sheets.
4. **Apa yang terjadi kalau bulan yang dipilih belum ada transaksi?** Tetap menghasilkan berkas CSV valid dengan `Jumlah Transaksi,0` dan header kolom tabel.
5. **Kenapa di emulator file CSV tidak bisa dibuka dari aplikasi Files?** Emulator bawaan biasanya tidak memasang aplikasi spreadsheet (Excel/Sheets) untuk `text/csv`, jadi isi berkas dapat dicek lewat Device Explorer (`/sdcard/Download/`) atau `adb shell cat`.

## Hasil verifikasi
| Perintah | Hasil |
|---|---|
| ./gradlew assembleDebug | BUILD SUCCESSFUL (saat PR #19) |
| ./gradlew testDebugUnitTest | BUILD SUCCESSFUL, termasuk `EksporRekapCsvTest` (4 tes) |

## Temuan
- `!!` di kode: tidak ada di file F-09.
- State yang tidak private: tidak ada (`_uiState` bersifat `private` di `RekapViewModel`).
