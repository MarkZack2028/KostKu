# Denah Kamar Visual

> Fitur di luar F-01 sampai F-12 (usulan T-08 di `docs/DECISIONS.md`, menunggu konfirmasi tim). Tidak punya ID F-XX, jadi berkasnya bernama `DENAH-kamar.md`.

| | |
|---|---|
| Pemilik | Niko Aditya Alansyah |
| Branch / PR | `feature/denah-kamar` / belum ada PR |
| Status | Kode dan tes selesai, menunggu konfirmasi tim dan PR |
| Tanggal selesai | 31 Desember 2026 |

## 1. Ringkasan

Tab Kamar punya pilihan tampilan **Daftar** dan **Denah**. Di Denah, setiap kamar tampil sebagai kotak berwarna: Kosong (putih), Lunas (hijau), Belum bayar (kuning), atau Menunggak (merah). Legenda di atas denah menunjukkan jumlah kamar per status. Kotak yang diketuk membesar menjadi layar Detail Kamar, lalu mengecil kembali saat pemilik menekan tombol kembali.

## 2. Referensi PRD

| Jenis | ID |
|---|---|
| Fitur | Di luar PRD, memperluas F-01 dan memakai status dari F-04 |
| User story | US-01, US-07 |
| Kebutuhan fungsional | FR-01, FR-05, FR-08, FR-11 |
| Aturan bisnis | BR-01 (status kamar dihitung), BR-07 (status tagihan dihitung) |
| Use case | UC-01 |

## 3. Cara kerja

1. Pemilik memilih "Denah" di `PilihanTampilan` (`KamarListScreen.kt`). Event diteruskan ke `KamarListViewModel.pilihTampilan`.
2. `KamarListViewModel` menggabungkan kamar, penghuni aktif, dan status tagihan terburuk (`HitungStatusTagihan.statusTerburuk`) yang sudah ada sejak F-04. Tidak ada query baru.
3. `KamarItemUi.statusDenah` memanggil `StatusDenah.dari(...)`. Angka legenda dihitung oleh `jumlahPerStatus()` dari semua kamar aktif, jadi tidak berubah saat filter atau pencarian dipakai.
4. `DenahKamar` menampilkan `uiState.daftar` dalam `LazyVerticalGrid`. Filter dan pencarian berlaku sama seperti di Daftar.
5. Saat kotak diketuk, `KostKuNavHost` membuka `Screen.DetailKamar`. `Modifier.batasBersama` dengan kunci `kunciTransisiKamar(kamarId)` dipasang di kotak dan di `DetailKamarScreen`, sehingga keduanya tersambung dalam satu animasi.

## 4. File dan kelas

| File | Kelas / fungsi | Peran |
|---|---|---|
| `domain/model/StatusDenah.kt` | `StatusDenah`, `StatusDenah.dari`, `jumlahPerStatus` | Aturan status kotak dan hitungan legenda |
| `ui/kamar/DenahKamar.kt` | `DenahKamar`, `kunciTransisiKamar`, `LegendaDenah`, `KotakKamar`, `WarnaDenah` | Tampilan denah |
| `ui/kamar/KamarListScreen.kt` | `PilihanTampilan`, `DaftarKamar` | Pemilih tampilan; daftar lama dipindah ke `DaftarKamar` tanpa perubahan |
| `ui/kamar/KamarListViewModel.kt` | `TampilanKamar`, `pilihTampilan`, `KamarListUiState.tampilan`, `jumlahPerStatusDenah`, `KamarItemUi.statusDenah` | State tampilan |
| `ui/components/TransisiBersama.kt` | `SediakanTransisiBersama`, `Modifier.batasBersama`, `CakupanTransisi` | Transisi elemen bersama antarlayar, bisa dipakai fitur lain |
| `ui/kamar/DetailKamarScreen.kt` | `DetailKamarScreen` | Ditambah parameter `modifier` |
| `ui/navigation/KostKuNavHost.kt` | `KostKuNavHost`, `PetaRute` | Dibungkus `SharedTransitionLayout`; rute tidak berubah |
| `ui/theme/Dimens.kt` | `UkuranKotakDenah` | Token ukuran baru |
| `res/values/strings.xml` | `tampilan_*`, `denah_*`, `legenda_denah` | Teks UI |

## 5. Bukti OOP (Tabel 3)

| Konsep | Kelas / file | Alasan satu kalimat |
|---|---|---|
| Pewarisan | `KamarListViewModel` → `BaseViewModel` | Sudah ada sejak F-01, penanganan galat dipakai bersama |
| Visibility | `KamarListViewModel._tampilan` (`private`), `CakupanTransisi` dan `WarnaDenah` (`private class`), `DenahKamar` (`internal`) | Detail implementasi tidak bocor |
| Null safety | `StatusDenah.dari(statusKamar, statusTagihanTerburuk: StatusTagihan?)`; `Modifier.batasBersama` (`?: return this`); `requireNotNull` di rute `Screen.DetailKamar` | Penghuni bisa belum punya tagihan; preview berjalan tanpa NavHost |

## 6. Coverage Checklist (Tabel 4)

| # | Topik | Di mana (kelas / file / fungsi) |
|---|---|---|
| 3 | Data class, enum, companion, extension | `StatusDenah` dan companion `dari`, `List<StatusDenah>.jumlahPerStatus()` |
| 4 | Lambda, higher-order, koleksi | `jumlahPerStatus` (`associateWith`, `count`) |
| 6 | Layout | `LazyVerticalGrid`, `FlowRow` di `DenahKamar.kt` |
| 7 | State dan hoisting | `DenahKamar` stateless; pilihan tampilan di `KamarListUiState` |
| 9 | UI/UX | Status ditulis sebagai teks, tidak hanya warna |
| 11 | UI State + StateFlow | `KamarListViewModel.uiState` |
| 12 | Navigation Compose | Rute `Screen.DetailKamar` di `KostKuNavHost` |
| 20 | Automated test | `StatusDenahTest`, `KamarListViewModelTest` |
| 21 | Animasi dan polish | `Modifier.batasBersama` (`sharedBounds`), `animateColorAsState` dan `animateItem` di denah |

## 7. Aturan bisnis dan validasi

- **Kosong**: kamar tanpa penghuni aktif (BR-01), walaupun penghuni lamanya masih punya tunggakan. Tunggakan itu tetap terlihat di tab Tagihan.
- **Menunggak / Belum bayar / Lunas**: mengikuti status tagihan terburuk penghuni aktif (BR-07).
- **Belum bayar** ditambahkan di luar tiga warna pada usulan awal (kosong, lunas, menunggak). Tanpa status ini, kamar yang belum bayar tetapi belum jatuh tempo akan salah tampil sebagai Lunas.
- Penghuni yang belum punya tagihan tampil **Lunas** karena tidak ada yang perlu dibayar.

## 8. Pengujian

**Otomatis**

| Tes | File | Yang diuji |
|---|---|---|
| 4 tes | `domain/model/StatusDenahTest.kt` | Pemetaan setiap status, penghuni tanpa tagihan, jumlah per status termasuk nol |
| 1 tes baru | `ui/kamar/KamarListViewModelTest.kt` | Kamar menunggak ditandai, legenda tidak terpengaruh filter |

**Manual** (emulator Pixel_8, 20 kamar contoh)

| Skenario | Langkah | Hasil yang diharapkan | Lulus? |
|---|---|---|---|
| Warna dan legenda | Buka tab Kamar, pilih Denah | Empat status tampil dengan warna, teks, dan jumlah yang benar | ☑ |
| Buka detail | Ketuk Kamar 05 | Kotak membesar menjadi Detail Kamar 05 | ☑ |
| Kembali | Tekan tombol kembali | Layar mengecil ke kotak asal, tampilan tetap Denah | ☑ |
| Filter dan pencarian di Denah | Pilih chip Terisi, cari nama | Hanya kotak yang cocok tampil | ☐ Belum diuji manual; logikanya dicakup unit test |
| Tema gelap | Ganti tema, buka Denah | Kotak tetap terbaca | ☐ Belum diuji |

## 9. Tangkapan layar

![Denah kamar](img/denah-kamar.png)

## 10. Batasan dan catatan

- Kotak diurutkan menurut nomor kamar, bukan posisi fisik di bangunan. Data lantai dan posisi tidak ada di ERD.
- Pilihan Daftar/Denah tidak disimpan; aplikasi yang dibuka ulang mulai dari Daftar.
- Belum ada desain Figma untuk denah. Warna memakai token status yang sudah ada.
- API `SharedTransitionLayout` memakai `@OptIn(ExperimentalSharedTransitionApi::class)`. Pemakaiannya dibatasi di `TransisiBersama.kt` dan `KostKuNavHost.kt`. Tidak ada dependensi baru.
- **File bersama yang disentuh:** `KostKuNavHost.kt`, `Dimens.kt`, `strings.xml`.
