# Bukti Requirement: F-09 Ekspor Rekap CSV

- Tanggal: 2026-12-28
- Pengerja: Annisa Ramadhani
- Branch/commit: `feature/F-09-ekspor-csv`
- FR/BR/SC terkait: FR-23, SC-11, UC-14

## Ringkasan fitur
F-09 mengekspor laporan rekap pemasukan bulanan (F-07) ke dalam berkas `.csv`. Pengguna menekan tombol Ekspor CSV di `RekapScreen`, memilih lokasi simpan lewat *Storage Access Framework* (SAF), lalu aplikasi menyusun isi CSV melalui use case `EksporRekapCsv` dan menuliskannya ke URI tujuan.

## Kontribusi ke 2.1 OOP
| Konsep | Ada di fitur ini? | Class / file | Alasan satu kalimat |
|---|---|---|---|
| Interface / abstract class | Tidak langsung (memakai hasil data dari F-07) | - | Logika penyusunan CSV murni berada di use case `EksporRekapCsv`. |
| Implementasi konkret | Ya | `EksporRekapCsv` (`domain/usecase/EksporRekapCsv.kt`) | Kelas konkret murni Kotlin yang dapat diuji tanpa ketergantungan Android. |
| Inheritance (base → subclass) | Ya | `BaseViewModel` (`ui/base/BaseViewModel.kt`) → `RekapViewModel` (`ui/rekap/RekapViewModel.kt`) | `RekapViewModel` mewarisi `launchSafely` dan kanal `UiEvent` dari induk. |
| Visibility modifier | Ya | `RekapViewModel._uiState` (`private`) | State yang dapat diubah disembunyikan di dalam ViewModel. |
| Null safety | Ya | `BarisRekapCsv.catatan: String?` (`catatan.orEmpty()`), `contentResolver.openOutputStream(uri)?.use { ... }` | Menangani catatan opsional dan stream keluaran secara aman tanpa `!!`. |

## Coverage Checklist (2.2)

| Topik | ✓ | Di mana (class / file / fungsi) |
|---|---|---|
| Kotlin essentials: variables, control flow, functions | ☑ | `domain/usecase/EksporRekapCsv.kt` — `escapeCsv` (`if (!perluKutip) return nilai`) |
| OOP: class, inheritance, abstract class, interface, visibility, overriding, null safety | ☑ | `BaseViewModel` → `RekapViewModel`, `BarisRekapCsv.catatan: String?` |
| Data class, enum, companion object, extension function, collections | ☑ | `BarisRekapCsv` (`data class`), `EksporRekapCsv.Companion` (`namaBerkas`, `escapeCsv`) |
| Lambda, higher-order function, map/filter/sortedBy, scope functions | ☑ | `EksporRekapCsv.invoke` (`baris.forEach`), `RekapViewModel` (`map`) |
| Jetpack Compose basics: @Composable, Modifier, Button, TextField, event handler | ☑ | `ui/rekap/RekapScreen.kt` — tombol Ekspor CSV (`onClick`) |
| Device feature: permission + camera/media OR location / file | ☑ | `ui/rekap/RekapScreen.kt` — Storage Access Framework (`ActivityResultContracts.CreateDocument("text/csv")`) |
| Automated test: at least one unit test or Compose UI test | ☑ | `app/src/test/java/com/kostku/domain/usecase/EksporRekapCsvTest.kt` |
