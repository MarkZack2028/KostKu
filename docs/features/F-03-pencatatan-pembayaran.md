# F-03: Pencatatan Pembayaran

| | |
|---|---|
| Pemilik | Dzakki Naufal Hanif |
| Branch / PR | `feature/F-03-pembayaran` / PR #8 (merged) |
| Status | Selesai |
| Tanggal selesai | 2026-12-17 (kode, tes otomatis, dan uji manual) |

## 1. Ringkasan

Dari Detail Penghuni, pemilik menekan "Catat Pembayaran", memilih satu atau beberapa tagihan yang belum lunas, mengisi nominal, tanggal bayar, dan metode (tunai atau transfer), lalu menyimpan. Satu pembayaran untuk beberapa tagihan disimpan sebagai satu `Pembayaran` dengan satu `AlokasiPembayaran` per tagihan, dibagi mulai dari periode tertua. Nominal harus lebih dari nol dan tidak boleh melebihi total sisa tagihan yang dipilih. Setelah tersimpan, status dan sisa tagihan berubah sendiri di semua layar karena dihitung dari data (BR-07).

Foto bukti (F-06) belum termasuk. Riwayat pembayaran tampil di Detail Penghuni. `Screen.DetailPembayaran` tetap placeholder untuk F-06.

## 2. Referensi PRD

| Jenis | ID |
|---|---|
| Fitur | F-03 |
| User story | US-06 |
| Kebutuhan fungsional | FR-09, FR-10, FR-12, FR-28, FR-30, FR-31 |
| Aturan bisnis | BR-05, BR-13 (BR-04 untuk penghuni check-out) |
| Skenario yang diuji | SC-04, SC-05, SC-06, SC-07 |
| Use case | UC-09, UC-11 (riwayat) |
| Keputusan | Q-02, Q-03, D-09 |

## 3. Cara kerja

1. `DetailPenghuniScreen` menampilkan tombol "Catat Pembayaran" bila `DetailPenghuniUiState.bisaCatatPembayaran` (ada sisa). Tombol membuka `Screen.CatatPembayaran` dengan argumen `penghuniId`.
2. `CatatPembayaranViewModel` memuat penghuni dan tagihan belum lunas (`denganSisa()`). Tagihan tertua dipilih otomatis dan nominal diisi sebesar sisanya.
3. Memilih atau membatalkan tagihan (`pilihTagihan()`) mengisi ulang nominal dengan total sisa pilihan. Nominal masih bisa diubah (pembayaran sebagian).
4. `simpan()` memanggil `CatatPembayaran`. Use case membaca ulang tagihan dan total dibayar dari repository (bukan dari data layar), memvalidasi, membagi alokasi, lalu `PembayaranRepository.simpan()` dalam satu transaksi.
5. Galat (BR-13) tampil di bawah kolom nominal (keputusan D-09) dan tidak ada data yang tersimpan.
6. Berhasil: layar kembali ke Detail Penghuni dengan snackbar. Sisa, badge status (F-04), dan riwayat diperbarui otomatis lewat Flow.

## 4. File dan kelas

| File | Kelas / fungsi | Peran |
|---|---|---|
| `domain/usecase/CatatPembayaran.kt` | `CatatPembayaran.invoke()`, `validasi()`, `alokasikan()`, `GalatPembayaran`, `HasilCatatPembayaran` | Aturan BR-13, BR-05, murni Kotlin |
| `ui/pembayaran/CatatPembayaranViewModel.kt` | `CatatPembayaranViewModel`, `CatatPembayaranUiState` | State form dan pemicu simpan |
| `ui/pembayaran/CatatPembayaranScreen.kt` | `CatatPembayaranScreen`, `CatatPembayaranContent` | Layar 10 |
| `ui/pembayaran/PembayaranComponents.kt` | `DaftarRiwayatPembayaran`, `GalatPembayaran.teks()`, `MetodePembayaran.label()` | Komponen bersama (F-06 bisa memakai ulang) |
| `ui/penghuni/DetailPenghuniViewModel.kt`, `DetailPenghuniScreen.kt` | `riwayatPembayaran`, `bisaCatatPembayaran`, tombol dan kartu riwayat | Titik masuk dan riwayat |
| `ui/navigation/KostKuNavHost.kt` | rute `Screen.CatatPembayaran` | Mengganti placeholder F-03 |
| `res/values/strings.xml` | blok `F-03 Pencatatan pembayaran` | Teks UI |

File bersama yang diubah: `KostKuNavHost` (satu rute dan satu parameter navigasi), `strings.xml`, `DetailPenghuniScreen` dan `DetailPenghuniViewModel` (milik F-02, ditambah tombol dan riwayat). Interface repository, `KostDatabase`, dan `Screen` tidak diubah.

## 5. Bukti OOP (Tabel 3)

| Konsep | Kelas / file | Alasan satu kalimat |
|---|---|---|
| Interface (dipakai ulang) | `PembayaranRepository` (`PembayaranRepositoryImpl`, `FakePembayaranRepository`), `TagihanRepository`, `TransactionRunner` | Use case tidak tahu Room atau fake, sehingga teruji tanpa Android |
| Pewarisan | `CatatPembayaranViewModel` turunan `BaseViewModel` | Mewarisi `launchSafely` dan kanal event |
| Sealed interface | `HasilCatatPembayaran` (`Berhasil`, `Gagal`) | Hasil use case dipaksa ditangani lengkap oleh `when` |
| Visibility | `CatatPembayaranViewModel._uiState` private, `BATAS_DIGIT_NOMINAL` private, `muatData()` private | Detail state tersembunyi, UI hanya membaca `StateFlow` |
| Null safety | `requireNotNull(nominal) { ... }` di `CatatPembayaran.invoke()`, `?.takeIf` di layar | Nilai null sudah ditolak `validasi()`, jadi `requireNotNull` menjelaskan asumsinya tanpa `!!` |

## 6. Coverage Checklist (Tabel 4)

| # | Topik | Di mana |
|---|---|---|
| 3 | Data class, enum, companion object, collections | `GalatPembayaran` (enum), `CatatPembayaran.Companion`, `sortedBy`/`mapNotNull`/`sumOf` |
| 5 | Compose basics | `OutlinedTextField`, `Button`, `FilterChip`, `Checkbox` di `CatatPembayaranScreen` |
| 7 | State hoisting | `CatatPembayaranContent` menerima state dan lambda, tanpa ViewModel |
| 9 | UI/UX, aksesibilitas | `toggleable(role = Role.Checkbox)`, tinggi sentuh minimum `Dimens.UkuranSentuhMinimum`, galat berupa teks |
| 10, 11 | MVVM, UiState + StateFlow | `CatatPembayaranViewModel`, `CatatPembayaranUiState` |
| 12 | Navigation argument | `Screen.CatatPembayaran` dengan `penghuniId` |
| 13 | Coroutines | `CatatPembayaran.invoke()` suspend, `launchSafely` |
| 15, 16 | Repository, Room | `PembayaranRepository.simpan()` (Room transaksi pembayaran + alokasi) |
| 20 | Automated test | `CatatPembayaranTest` (13), `CatatPembayaranViewModelTest` (7) |

## 7. Aturan bisnis dan validasi

- **BR-13 / SC-07**: nominal null, 0, atau negatif menghasilkan `NOMINAL_TIDAK_POSITIF`. Nominal di atas total sisa pilihan menghasilkan `NOMINAL_MELEBIHI_SISA`. Tidak ada yang tersimpan.
- **Q-03**: tanpa bayar di muka. Hanya tagihan yang sudah ada dan masih punya sisa yang bisa dibayar.
- **BR-05 / Q-02 / SC-06**: satu `Pembayaran`, banyak `AlokasiPembayaran`, dari periode tertua. Tagihan yang tidak kebagian tidak mendapat alokasi (Rp1.200.000 untuk tiga tagihan: Jan penuh, Feb Rp400.000, Mar tidak).
- **BR-04 / FR-34**: status aktif penghuni tidak diperiksa, jadi penghuni check-out tetap bisa membayar tunggakan.
- **BR-07 / FR-29**: status tidak disimpan. Setelah pembayaran, `HitungStatusTagihan` (F-04) langsung memberi status baru.
- **Keamanan data**: sisa dihitung ulang di dalam transaksi, jadi pilihan layar yang usang (misalnya tagihan sudah lunas) tidak menghasilkan pembayaran ganda.
- **Tanggal bayar**: default hari ini, boleh diubah ke tanggal lain (mencatat pembayaran kemarin). PRD tidak membatasi, jadi tidak dibatasi.
- **Input nominal**: hanya digit, maksimal 12 digit.

## 8. Pengujian

**Otomatis**

| Tes | Yang diuji |
|---|---|
| `SC-04 ...` | Rp800.000 transfer melunasi tagihan Februari Rina |
| `SC-05 ...` | Dua pembayaran Rp400.000, sisa Rp400.000 lalu Rp0 |
| `SC-06 ...` (2 tes) | Rp2.400.000 menjadi satu pembayaran dengan tiga alokasi; Rp1.200.000 melunasi Januari dan menyisakan Rp400.000 di Februari |
| `alokasi dibagi mulai dari periode tertua ...` | Urutan pilihan acak tetap dari periode tertua |
| `SC-07 ...` (3 tes) | Rp500.000 melebihi sisa ditolak; Rp0 dan kosong ditolak; Rp300.000 tepat sisa diterima |
| `Q-03 ...` | Total melebihi total sisa ditolak |
| tagihan tidak dipilih, milik penghuni lain, sudah lunas, tanggal kosong | Semua ditolak tanpa data tersimpan |
| `CatatPembayaranViewModelTest` (7) | Pilihan awal, SC-06 lewat ViewModel, galat SC-07, filter angka, metode tersimpan |

**Manual** (dijalankan pada build debug di emulator Medium Phone API 37 oleh Dzakki, 17 Desember 2026)

Data uji: sama dengan uji F-04 dan F-11. Rina (Kamar A1) dan Andi (A3) masuk 1 Oktober 2026 dengan jatuh tempo 5; Dimas (A2) masuk 1 Desember 2026 dengan jatuh tempo 28; Tono (A4) masuk 1 Desember 2026 dengan jatuh tempo 5. Semua bertarif Rp800.000 dan tagihannya dibuat otomatis oleh F-11.

| Skenario | Langkah | Hasil yang diharapkan | Lulus? |
|---|---|---|---|
| SC-04 | Detail Dimas, Catat Pembayaran, tagihan Desember, nominal Rp800.000, Transfer, Simpan | Kembali ke Detail Dimas dengan snackbar sukses. Tagihan LUNAS, tombol Catat Pembayaran hilang, riwayat satu baris, badge Kamar A2 ikut berubah | ☑ |
| SC-05 | Rina, bayar Rp400.000 pada tagihan Oktober, lalu bayar Rp400.000 lagi | Sisa Oktober Rp400.000 dan status tetap MENUNGGAK; setelah pembayaran kedua Oktober LUNAS, riwayat dua baris | ☑ |
| SC-06 | Andi, centang Oktober, November, dan Desember, nominal terisi Rp2.400.000, Simpan | Satu baris riwayat Rp2.400.000, ketiga tagihan LUNAS | ☑ |
| SC-06 (turunan) | Rina, centang November dan Desember, nominal Rp1.200.000 | November lunas, Desember sisa Rp400.000 | ☑ |
| SC-07 | Tono, bayar Rp500.000 (sisa Rp300.000), lalu isi Rp500.000 sekali lagi | Pesan "Nominal melebihi sisa tagihan.", riwayat tidak bertambah | ☑ |
| SC-07 | Kosongkan kolom nominal lalu Simpan | Pesan "Nominal harus lebih dari nol." | ☑ |
| SC-07 (turunan) | Isi Rp300.000 lalu Simpan | Diterima, tagihan menjadi LUNAS | ☑ |
| BR-04 / FR-34 | Tono sudah check-out. Buka detailnya, Catat Pembayaran | Form terbuka dan pembayaran tersimpan | ☑ |
| UC-09 E | Batalkan semua centang lalu Simpan | Pesan "Pilih minimal satu tagihan." | ☑ |
| Rotasi layar | Putar layar saat mengisi nominal | Isian tetap ada | ☑ |

## 9. Tangkapan layar

(Belum ada.)

## 10. Batasan dan catatan

- Foto bukti pembayaran dan `Screen.DetailPembayaran` milik F-06 (Annisa). `Pembayaran.fotoPath` sudah ada dan bernilai null.
- Rekap pemasukan (F-07) membaca `tanggalBayar` dari data yang disimpan fitur ini.
- Rotasi layar: nilai yang diketik disimpan di ViewModel, sedangkan pilihan tanggal di `TanggalField` memakai `rememberSaveable` untuk dialognya.
- Tidak ada fitur membatalkan atau mengubah pembayaran (tidak ada di PRD).
