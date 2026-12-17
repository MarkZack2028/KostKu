# F-04: Pemantauan Tunggakan (status dan sisa tagihan)

| | |
|---|---|
| Pemilik | Dzakki Naufal Hanif |
| Branch / PR | `feature/F-04-tunggakan` / PR #6 (merged) |
| Status | Selesai |
| Tanggal selesai | 2026-12-17 (kode, tes otomatis, dan uji manual) |

## 1. Ringkasan

Pemilik kos bisa melihat status setiap tagihan (LUNAS, BELUM, MENUNGGAK) dan sisanya. Status dihitung saat ditampilkan dari nominal, total pembayaran, dan tanggal jatuh tempo, jadi berubah sendiri setelah jatuh tempo lewat. Status muncul di tab Tagihan (dengan filter), di Detail Penghuni, dan sebagai badge status terburuk di setiap kamar terisi pada Daftar Kamar.

## 2. Referensi PRD

| Jenis | ID |
|---|---|
| Fitur | F-04 |
| User story | US-07 |
| Kebutuhan fungsional | FR-11, FR-29 (juga FR-35 untuk filter) |
| Aturan bisnis | BR-07 |
| Skenario yang diuji | SC-05, SC-08 |
| Use case | UC-07 (A1, A2), UC-01 A1 |
| Keputusan | D-01, D-06, Q-09, Q-10 |

## 3. Cara kerja

1. Pemilik membuka tab Tagihan (`TagihanScreen`).
2. `TagihanViewModel` menggabungkan tagihan, total pembayaran, penghuni (termasuk yang sudah check-out), kamar, dan pengaturan.
3. Setiap tagihan dibungkus `TagihanDenganSisa`, lalu `HitungStatusTagihan` menghitung status dan penanda "akan jatuh tempo" untuk tanggal dari `PenyediaTanggal`.
4. `UiState` berisi daftar yang sudah disaring `FilterTagihan` dan diurutkan (menunggak paling atas), ditampilkan dengan `StatusTagihanBadge`.
5. Daftar Kamar (`KamarListViewModel`) dan Detail Penghuni (`DetailPenghuniViewModel`) memakai `HitungStatusTagihan` yang sama.

## 4. File dan kelas

| File | Kelas / fungsi | Peran |
|---|---|---|
| `domain/usecase/HitungStatusTagihan.kt` | `HitungStatusTagihan.invoke()`, `akanJatuhTempo()`, `statusTerburuk()`, `StatusTagihan.tingkatKeparahan()` | Aturan BR-07, murni Kotlin |
| `domain/model/FilterTagihan.kt` | `FilterTagihan.cocok()` | Aturan chip filter |
| `util/PenyediaTanggal.kt` | `PenyediaTanggal`, `PenyediaTanggalSistem` | Sumber tanggal hari ini |
| `data/fake/FakePenyediaTanggal.kt` | `FakePenyediaTanggal` | Tanggal yang bisa diatur untuk tes |
| `di/WaktuModule.kt` | `WaktuModule.bindPenyediaTanggal()` | Binding Hilt |
| `ui/tagihan/TagihanViewModel.kt` | `TagihanViewModel`, `TagihanUiState`, `TagihanItemUi` | Logika layar |
| `ui/tagihan/TagihanScreen.kt` | `TagihanScreen`, `TagihanContent` | Tampilan tab Tagihan |
| `ui/tagihan/TagihanComponents.kt` | `StatusTagihanBadge`, `FilterTagihan.label()` | Badge dan label chip |
| `ui/kamar/KamarListViewModel.kt` | `KamarItemUi.statusTagihanTerburuk` | Badge di daftar kamar |
| `ui/penghuni/DetailPenghuniViewModel.kt` | `DetailPenghuniUiState.statusTagihan` | Badge di detail penghuni |
| `ui/penghuni/PenghuniComponents.kt` | `DaftarTagihanSisa(statusTagihan = ...)` | Menampilkan badge per tagihan |

File bersama yang diubah: `PenghuniRepository` (+`observeSemuaPenghuni()`), `PenghuniDao`, `PenghuniRepositoryImpl`, `FakePenghuniRepository`, `KostKuNavHost` (hanya rute Tagihan), `strings.xml`, `KamarListScreen`, `DetailPenghuniScreen`.

## 5. Bukti OOP (Tabel 3)

| Konsep | Kelas / file | Alasan satu kalimat |
|---|---|---|
| Interface | `PenyediaTanggal` (`util/PenyediaTanggal.kt`) | Tanggal hari ini bisa diganti saat tes agar status tagihan teruji tanpa menunggu waktu nyata |
| Implementasi #1 | `PenyediaTanggalSistem` | Membaca jam sistem untuk aplikasi sebenarnya |
| Implementasi #2 | `FakePenyediaTanggal` (`data/fake/`) | Tanggal tetap untuk unit test (mis. 15 vs 16 Februari) |
| Pewarisan | `TagihanViewModel`, `DetailPenghuniViewModel`, `KamarListViewModel` turunan `BaseViewModel` | Penanganan galat coroutine dan kanal event ada di satu tempat |
| Visibility | `TagihanViewModel._uiState` private, diekspos `uiState: StateFlow` | UI tidak bisa mengubah state langsung |
| Null safety | `HitungStatusTagihan.statusTerburuk()` mengembalikan `StatusTagihan?`; `TagihanViewModel` memakai `?: return@mapNotNull null` | Tagihan tanpa penghuni atau kamar tanpa tagihan ditangani tanpa `!!` |

## 6. Coverage Checklist (Tabel 4)

| # | Topik | Di mana |
|---|---|---|
| 3 | Enum, data class, collections | `FilterTagihan`, `TagihanItemUi`, `groupBy`/`associate`/`sortedWith` di `TagihanViewModel` |
| 4 | Lambda, map/filter/sortedBy | `TagihanViewModel` (`filter`, `sortedWith`, `count`) |
| 6 | Layout, Material 3 | `TagihanScreen` (Scaffold, Card, FilterChip, LazyRow) |
| 8 | LazyColumn, Card | `TagihanContent` |
| 9 | UI/UX, aksesibilitas | Status selalu berupa teks di `StatusTagihanBadge` |
| 11 | UI State, StateFlow | `TagihanUiState`, `TagihanViewModel.uiState` |
| 20 | Automated test | `HitungStatusTagihanTest`, `KamarListViewModelTest` |
| 21 | Animasi | `StatusBadge` menganimasikan perubahan warna |

## 7. Aturan bisnis dan validasi

- **BR-07**: `HitungStatusTagihan.invoke()` memberi LUNAS jika sisa 0, MENUNGGAK jika `hariIni` setelah jatuh tempo, selain itu BELUM. Pada hari jatuh tempo statusnya masih BELUM.
- **D-01**: "Jatuh tempo" hanya penanda (`akanJatuhTempo()`), enum tetap tiga nilai. Teks badge berubah menjadi "JATUH TEMPO".
- **Q-10**: batas "akan jatuh tempo" adalah `Pengaturan.hariSebelum`.
- **D-06**: teks "MENUNGGAK" dipakai di semua layar.
- **Q-09 / BR-04 / FR-34**: tagihan penghuni yang sudah check-out tetap tampil (`observeSemuaPenghuni()`).
- **UC-01 A1**: badge kamar memakai `statusTerburuk()` (MENUNGGAK, lalu BELUM, lalu LUNAS).

## 8. Pengujian

**Otomatis**

| Tes | File | Yang diuji |
|---|---|---|
| `SC-05 ...` (4 tes) | `HitungStatusTagihanTest` | BELUM pada 10 dan 15 Februari, MENUNGGAK pada 16 Februari, LUNAS setelah dilunasi |
| `SC-08 ...` | `HitungStatusTagihanTest` | Penanda akan jatuh tempo H-3, status terburuk kamar |
| `filter Akan Jatuh Tempo ...` | `HitungStatusTagihanTest` | `FilterTagihan.cocok()` |
| semua tes lama | `KamarListViewModelTest` | Konstruktor baru ViewModel daftar kamar |

**Manual** (dijalankan pada build debug di emulator Medium Phone API 37 oleh Dzakki, 17 Desember 2026)

Data uji: empat kamar bertarif Rp800.000. Rina (Kamar A1) dan Andi (A3) masuk 1 Oktober 2026 dengan jatuh tempo 5; Dimas (A2) masuk 1 Desember 2026 dengan jatuh tempo 28; Tono (A4) masuk 1 Desember 2026 dengan jatuh tempo 5. Tanggal perangkat 17 Desember 2026, sehingga tagihan yang jatuh temponya sudah lewat otomatis berstatus MENUNGGAK tanpa mengubah tanggal.

| Skenario | Langkah | Hasil yang diharapkan | Lulus? |
|---|---|---|---|
| BR-07 (SC-05, FR-11) | Buka tab Tagihan | Tagihan Oktober, November, dan Desember (jatuh tempo 5) milik Rina, Andi, dan Tono berstatus MENUNGGAK. Tagihan Desember Dimas (jatuh tempo 28) berstatus BELUM | ☑ |
| SC-08 / UC-01 A1 | Buka Daftar Kamar | Badge Kamar A1 dan A3 MENUNGGAK, Kamar A2 BELUM | ☑ |
| UC-07 A1 | Pilih chip Menunggak, Belum Bayar, Lunas, dan Semua | Daftar menyesuaikan dan jumlah di setiap chip benar | ☑ |
| D-01, Q-10 | Ubah tanggal emulator ke 26 Desember 2026 lalu buka aplikasi | Tagihan Dimas berlabel JATUH TEMPO (H-2), tetap berstatus BELUM. Tanggal dikembalikan setelahnya | ☑ |
| FR-29 | Buka Detail Rina | Badge per tagihan dan total sisa sesuai | ☑ |

Jalur perubahan status karena pembayaran (SC-05: sisa Rp400.000 setelah bayar sebagian, lalu LUNAS) diuji di F-03 (`F03-2`) dan di unit test `HitungStatusTagihanTest` (`SC-05 ...`).

## 9. Tangkapan layar

(Belum ada.)

## 10. Batasan dan catatan

- Menambah `PenghuniRepository.observeSemuaPenghuni()` (kontrak bersama) agar tunggakan penghuni check-out tetap tampil. Kabari pemilik F-02.
- Konstruktor `KamarListViewModel` dan `DetailPenghuniViewModel` bertambah parameter; `KamarListViewModelTest` disesuaikan.
- Tombol WhatsApp (F-12) dan notifikasi (F-05) bisa memakai `HitungStatusTagihan` dan `TagihanItemUi` yang sama.
- Tanggal "hari ini" dibaca setiap data berubah, bukan saat lewat tengah malam; buka ulang layar untuk menyegarkan.
