# F-XX: Nama Fitur

> Salin file ini menjadi `docs/features/F-XX-nama-fitur.md`. Isi dengan nama kelas, file, dan fungsi yang **sebenarnya ada di kode**, bukan rencana.

| | |
|---|---|
| Pemilik | (nama) |
| Branch / PR | `feature/F-XX-...` / (tautan PR) |
| Status | Dikerjakan / Selesai |
| Tanggal selesai | |

## 1. Ringkasan

Dua sampai empat kalimat: fitur ini melakukan apa untuk pemilik kos, dan apa yang terjadi di layar.

## 2. Referensi PRD

| Jenis | ID |
|---|---|
| Fitur | F-XX |
| User story | US-.. |
| Kebutuhan fungsional | FR-.. |
| Aturan bisnis | BR-.. |
| Skenario yang sudah diuji | SC-.. |
| Use case | UC-.. |

## 3. Cara kerja

Jelaskan alur dari layar sampai database, dengan bahasa yang bisa dipahami anggota lain:

1. Pengguna melakukan apa di layar `...Screen`.
2. Event diteruskan ke `...ViewModel` melalui fungsi `...`.
3. ViewModel memanggil `...Repository` / use case `...`.
4. Data disimpan atau dibaca lewat `...Dao`.
5. `UiState` berubah dan layar tampil ulang.

## 4. File dan kelas

| File | Kelas / fungsi | Peran |
|---|---|---|
| `ui/.../XxxScreen.kt` | `XxxScreen` | Tampilan |
| `ui/.../XxxViewModel.kt` | `XxxViewModel`, `XxxUiState` | Logika layar |
| `domain/...` | | |
| `data/...` | | |

## 5. Bukti OOP (Tabel 3)

Isi hanya jika fitur ini menyumbang bukti. Hapus baris yang tidak relevan.

| Konsep | Kelas / file | Alasan satu kalimat |
|---|---|---|
| Interface / abstract class | | |
| Implementasi #1 | | |
| Implementasi #2 | | |
| Pewarisan (base → subclass) | | |
| Visibility (contoh `private _uiState`) | | |
| Null safety (contoh `?.`, `?:`, `requireNotNull`) | | |

## 6. Coverage Checklist (Tabel 4)

Baris Tabel 4 yang disentuh fitur ini. Nomor mengikuti Table 4 di `docs/mandatory-requirements/README.md`. Bukti lengkapnya dicatat lewat `/laporan-requirement`.

| # | Topik | Di mana (kelas / file / fungsi) |
|---|---|---|
| | | |

## 7. Aturan bisnis dan validasi

Tuliskan aturan bisnis yang ditangani fitur ini dan di mana kodenya (mis. "BR-13: `PembayaranValidator.validasi()` menolak nominal ≤ 0 atau > sisa tagihan").

## 8. Pengujian

**Otomatis**

| Tes | File | Yang diuji |
|---|---|---|
| | | |

**Manual** (langkah singkat per skenario PRD)

| Skenario | Langkah | Hasil yang diharapkan | Lulus? |
|---|---|---|---|
| SC-.. | | | ☐ |

## 9. Tangkapan layar

(Tambahkan gambar di `docs/features/img/` dan tautkan di sini.)

## 10. Batasan dan catatan

Hal yang belum ditangani, keputusan desain (termasuk jawaban atas pertanyaan terbuka Q-.. di `ARCHITECTURE.md`), dan hal yang perlu diperhatikan anggota lain yang bergantung pada fitur ini.
