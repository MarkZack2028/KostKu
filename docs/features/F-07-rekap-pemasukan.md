# F-07: Rekap Pemasukan

| | |
|---|---|
| Pemilik | Aulia Fakhirah Hendraini |
| Branch / PR | `feature/F-07-rekap-pemasukan` / - |
| Status | Selesai |
| Tanggal selesai | 21 Desember 2026 |

## 1. Ringkasan

F-07 merupakan fitur Rekap Pemasukan pada aplikasi KostKu yang membantu pemilik kos melihat dan memantau pemasukan dari pembayaran penghuni. Fitur ini menampilkan total pemasukan yang diterima, total sisa tagihan, jumlah transaksi, grafik pemasukan selama enam bulan terakhir, serta rincian transaksi pembayaran pada bulan yang dipilih.

Pengguna juga dapat memilih periode bulan dan mengurutkan daftar transaksi berdasarkan nominal pembayaran dari yang terbesar atau terkecil.

## 2. Referensi PRD

| Jenis | ID |
|---|---|
| Fitur | F-07 |
| User story | US-10 |
| Kebutuhan fungsional | FR-19, FR-20, FR-21, FR-32 |
| Aturan bisnis | BR-11 |
| Skenario yang sudah diuji | SC-11 |
| Use case | UC-13 |

## 3. Cara kerja

Alur kerja fitur Rekap Pemasukan adalah sebagai berikut:

1. Pengguna membuka halaman `RekapScreen` untuk melihat laporan pemasukan.
2. Pengguna dapat memilih bulan melalui pemilih periode yang tersedia pada layar.
3. Pilihan bulan diteruskan ke `RekapViewModel` melalui fungsi `pilihBulan()`.
4. `RekapViewModel` mengambil data pembayaran pada periode yang dipilih menggunakan `PembayaranRepository`, melalui fungsi `observePembayaranAntara()`.
5. Data alokasi pembayaran diambil menggunakan fungsi `observeAlokasi()`. Data tersebut kemudian dihubungkan dengan data tagihan, penghuni, dan kamar untuk menampilkan rincian pembayaran.
6. ViewModel menghitung total pemasukan, total sisa tagihan, jumlah transaksi, serta data grafik pemasukan enam bulan terakhir.
7. Pengguna dapat mengubah urutan transaksi melalui fungsi `ubahUrutan()`.
8. Hasil pengolahan data disimpan dalam `RekapUiState` dan ditampilkan kembali pada halaman Rekap Pemasukan.

## 4. File dan kelas

| File | Kelas / fungsi | Peran |
|---|---|---|
| `ui/rekap/RekapScreen.kt` | `RekapScreen` | Halaman utama Rekap Pemasukan. |
| `ui/rekap/RekapScreen.kt` | `RekapContent` | Menyusun komponen tampilan rekap. |
| `ui/rekap/RekapScreen.kt` | `PemilihBulan` | Memilih periode laporan pemasukan. |
| `ui/rekap/RekapScreen.kt` | `RingkasanPemasukan` | Menampilkan ringkasan pemasukan. |
| `ui/rekap/RekapScreen.kt` | `StatistikTambahan` | Menampilkan informasi statistik tambahan. |
| `ui/rekap/RekapScreen.kt` | `GrafikPemasukan` | Menampilkan grafik pemasukan enam bulan terakhir. |
| `ui/rekap/RekapScreen.kt` | `KartuTransaksi` | Menampilkan rincian transaksi pembayaran. |
| `ui/rekap/RekapViewModel.kt` | `RekapViewModel` | Mengelola pengambilan dan pengolahan data rekap. |
| `ui/rekap/RekapViewModel.kt` | `RekapUiState` | Menyimpan kondisi dan data tampilan rekap. |
| `ui/rekap/RekapViewModel.kt` | `PembayaranRekapUi` | Model data transaksi pembayaran untuk tampilan. |
| `ui/rekap/RekapViewModel.kt` | `RincianAlokasiUi` | Model rincian alokasi pembayaran berdasarkan kamar dan penghuni. |
| `ui/rekap/RekapViewModel.kt` | `GrafikPemasukanUi` | Model data grafik pemasukan. |
| `domain/repository/PembayaranRepository.kt` | `PembayaranRepository` | Menyediakan akses data pembayaran dan alokasinya. |
| `domain/repository/TagihanRepository.kt` | `TagihanRepository` | Menyediakan akses data tagihan. |
| `domain/repository/PenghuniRepository.kt` | `PenghuniRepository` | Menyediakan akses data penghuni. |
| `domain/repository/KamarRepository.kt` | `KamarRepository` | Menyediakan akses data kamar. |

## 5. Bukti OOP (Tabel 3)

| Konsep | Kelas / file | Alasan satu kalimat |
|---|---|---|
| Interface / abstract class | `PembayaranRepository`, `TagihanRepository`, `PenghuniRepository`, `KamarRepository` | Repository menggunakan interface sebagai kontrak untuk mengakses data dari masing-masing bagian aplikasi. |
| Implementasi #1 | Belum dicantumkan | Nama kelas implementasi perlu disesuaikan dengan kelas implementasi repository yang benar-benar ada di project. |
| Implementasi #2 | Belum dicantumkan | Nama kelas implementasi perlu disesuaikan dengan kelas implementasi repository yang benar-benar ada di project. |
| Pewarisan (base → subclass) | Belum dicantumkan | Perlu disesuaikan dengan kelas induk dan kelas turunan yang benar-benar digunakan. |
| Visibility | `RekapViewModel.kt` | Data dan pengelolaan state internal menggunakan pembatasan akses sesuai deklarasi pada kode. |
| Null safety | `RekapViewModel.kt` | Pengolahan data memperhatikan kemungkinan nilai kosong pada data opsional, seperti catatan pembayaran. |

## 6. Coverage Checklist (Tabel 4)

| # | Topik | Di mana (kelas / file / fungsi) |
|---|---|---|
| - | Rekap data pembayaran | `RekapViewModel.kt` |
| - | Pengambilan data melalui repository | `RekapViewModel.kt` dan interface repository terkait |
| - | Pengelolaan state tampilan | `RekapUiState` pada `RekapViewModel.kt` |
| - | Tampilan data menggunakan Jetpack Compose | `RekapScreen.kt` |
| - | Pengolahan data transaksi dan alokasi pembayaran | `RekapViewModel.kt` |

Nomor checklist perlu dicocokkan kembali dengan Table 4 pada `docs/mandatory-requirements/README.md`.

## 7. Aturan bisnis dan validasi

1. **Periode pemasukan:** Total pemasukan dihitung berdasarkan tanggal pembayaran yang masuk ke bulan yang dipilih pengguna.
2. **Pembayaran tunggakan:** Pembayaran yang dilakukan pada bulan berjalan tetap dihitung sebagai pemasukan bulan tersebut meskipun pembayaran digunakan untuk melunasi tagihan dari bulan sebelumnya.
3. **Sisa tagihan:** Total sisa tagihan ditampilkan secara terpisah dari total pemasukan yang sudah diterima.
4. **Jumlah transaksi:** Jumlah transaksi dihitung berdasarkan data pembayaran pada periode yang dipilih.
5. **Grafik pemasukan:** Grafik menampilkan pemasukan selama enam bulan terakhir.
6. **Pengurutan transaksi:** Pengguna dapat mengurutkan transaksi berdasarkan nominal pembayaran dari terbesar atau terkecil.
7. **Alokasi pembayaran:** Satu transaksi pembayaran dapat memiliki beberapa alokasi tagihan. Rincian kamar dan penghuni ditampilkan dalam satu transaksi, sedangkan nominal total pembayaran tetap dihitung sebagai satu transaksi.

## 8. Pengujian

**Otomatis**

| Tes | File | Yang diuji |
|---|---|---|
| Belum dicantumkan | - | Belum ada bukti pengujian otomatis khusus F-07 yang dicatat dalam dokumentasi ini. |

**Manual** (langkah singkat per skenario PRD)

| Skenario | Langkah | Hasil yang diharapkan | Lulus? |
|---|---|---|---|
| SC-11 | Membuka halaman Rekap Pemasukan dan memilih periode bulan yang memiliki data pembayaran, termasuk pembayaran untuk tagihan bulan sebelumnya. | Pemasukan dihitung berdasarkan tanggal pembayaran, sedangkan sisa tagihan ditampilkan secara terpisah. | ☑ |
| Pemilihan periode | Mengubah bulan melalui pemilih periode. | Ringkasan, grafik, dan daftar transaksi menyesuaikan periode yang dipilih. | ☑ |
| Pengurutan transaksi | Mengubah urutan transaksi berdasarkan nominal. | Daftar transaksi berubah sesuai urutan nominal yang dipilih. | ☑ |
| Rincian alokasi | Membuka daftar transaksi yang memiliki lebih dari satu alokasi pembayaran. | Rincian kamar dan penghuni ditampilkan dalam satu transaksi. | ☑ |
| Tampilan halaman | Membuka halaman Rekap Pemasukan. | Ringkasan, statistik, grafik, dan rincian transaksi tampil sesuai rancangan Figma. | ☑ |

## 9. Tangkapan layar

Belum ada.

## 10. Batasan dan catatan

1. Fitur ini berfokus pada tampilan rekap pemasukan dan rincian transaksi pembayaran.
2. Data yang ditampilkan bergantung pada data pembayaran, alokasi pembayaran, tagihan, penghuni, dan kamar yang tersedia pada aplikasi.
3. Fitur ini belum mencakup ekspor laporan pemasukan ke file CSV.
4. Perhitungan pemasukan menggunakan tanggal pembayaran, bukan periode tagihan yang dibayarkan.
5. Rincian alokasi pembayaran digunakan untuk menunjukkan hubungan transaksi dengan kamar dan penghuni tanpa menggandakan total nominal transaksi.
6. Pengembangan fitur ini dibatasi pada bagian F-07 dan tidak mengubah fitur lain pada aplikasi KostKu.