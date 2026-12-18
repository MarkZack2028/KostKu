# Beranda (Dashboard)

> Layar di luar F-01 sampai F-12. Diputuskan di D-05 (`docs/DECISIONS.md`), masuk irisan 1 (Beranda + Kamar), pemilik Niko Aditya Alansyah. Tidak punya ID F-XX, jadi berkasnya bernama `BERANDA-dashboard.md`.

| | |
|---|---|
| Pemilik | Niko Aditya Alansyah |
| Branch / PR | `feature/beranda-dashboard` / https://github.com/MarkZack2028/KostKu/pull/13 |
| Status | Selesai. Bottom navigation sudah memakai warna Figma; ikon tab masih sementara |
| Tanggal selesai | 18 Desember 2026 |

## 1. Ringkasan

Beranda adalah layar pertama aplikasi. Pemilik kos langsung melihat pemasukan bulan ini, total tunggakan, jumlah kamar dan penghuni, tagihan yang perlu perhatian (menunggak atau akan jatuh tempo), dan dua pembayaran terbaru. Empat tombol Aksi Cepat dan lonceng membawa pemilik ke layar yang relevan. Layar hanya membaca data; tidak ada aksi yang mengubah data dari sini.

Desain: frame Figma `62:5` (file salinan `3dI28vy8UEugWzlU4uVGmW`).

## 2. Referensi PRD

| Jenis | ID |
|---|---|
| Fitur | Di luar PRD, keputusan D-05 |
| Kebutuhan fungsional | FR-08 (status kamar dihitung), FR-11 dan FR-29 (status tagihan), FR-32 (total sisa) |
| Aturan bisnis | BR-01 (status kamar dihitung), BR-04 (tagihan penghuni check-out tetap dihitung), BR-07 (status tagihan dihitung), BR-11 (pemasukan menurut tanggal transaksi) |
| Keputusan desain | D-01 (JATUH TEMPO hanya penanda), D-05, D-12 (badge lonceng) |
| Skenario | SC-05 dan SC-08 (status berubah tanpa aksi, lewat `HitungStatusTagihan`) |

## 3. Cara kerja

1. `BerandaScreen` memakai `BerandaViewModel` lewat `hiltViewModel()` dan mengumpulkan `uiState` dengan `collectAsStateWithLifecycle()`.
2. `BerandaViewModel` mengamati lima repository (`KamarRepository`, `PenghuniRepository`, `TagihanRepository`, `PembayaranRepository`, `SettingsRepository`) dengan `combine`. Alokasi hanya diamati untuk dua pembayaran terbaru (`flatMapLatest`).
3. Hasil digabung menjadi `MasukanBeranda` dan diserahkan ke use case `HitungRingkasanBeranda`, yang menghasilkan `RingkasanBeranda`. Semua hitungan ada di use case ini.
4. `BerandaUiState` berubah, lalu `BerandaContent` tampil ulang. Data berubah sendiri saat pembayaran atau tagihan baru tersimpan, tanpa muat ulang.
5. Tombol hanya memanggil lambda navigasi di `BerandaAksi`. `KostKuNavHost` meneruskannya ke `navigate`.

Tujuan tombol:

| Tombol | Tujuan | Catatan |
|---|---|---|
| Lonceng | Tab Tagihan | Tab Tagihan belum menerima filter awal, jadi filter "Akan Jatuh Tempo" dan "Menunggak" (D-12) belum terpasang otomatis |
| Tambah Kamar | `Screen.FormKamar` | |
| Check-in Penghuni | Tab Kamar | Check-in butuh kamar tertentu, jadi pemilik memilih kamar kosong di daftar |
| Catat Pembayaran | Tab Tagihan | Pembayaran butuh penghuni tertentu, jadi pemilik memilih dari daftar |
| Lihat Tagihan, Lihat Semua | Tab Tagihan | |
| Kartu Perlu Perhatian | `Screen.DetailPenghuni` | |
| Riwayat | Tab Laporan | Belum ada layar riwayat tersendiri |

## 4. File dan kelas

| File | Kelas / fungsi | Peran |
|---|---|---|
| `ui/beranda/BerandaScreen.kt` | `BerandaScreen`, `BerandaAksi` | Layar berstatus, menghubungkan ViewModel dan navigasi |
| `ui/beranda/BerandaContent.kt` | `BerandaContent` dan komposabel privat | Tampilan tanpa ViewModel, ada `@Preview` |
| `ui/beranda/BerandaViewModel.kt` | `BerandaViewModel`, `BerandaUiState` | Mengumpulkan data, mengekspos `uiState` |
| `domain/usecase/HitungRingkasanBeranda.kt` | `HitungRingkasanBeranda`, `MasukanBeranda` | Seluruh hitungan Beranda |
| `domain/model/RingkasanBeranda.kt` | `RingkasanBeranda`, `TagihanPerhatian`, `AktivitasPembayaran` | Hasil hitungan |
| `ui/components/KartuKostKu.kt` | `KartuKostKu`, `Modifier.bayanganKartu()` | Kartu dasar desain (radius 16, border, bayangan tipis) |
| `ui/components/StatusBadge.kt` | `StatusBadge` | Diubah menjadi pil dengan padding sesuai desain |
| `ui/tagihan/TagihanComponents.kt` | `StatusTagihanBadge` | Diubah memakai `MaterialTheme.kostColors` (sebelumnya memakai warna bawaan Material) |
| `ui/navigation/KostKuNavHost.kt` | rute `Screen.Beranda`, `NavHostController.keTab` | Memasang layar menggantikan placeholder |
| `ui/KostKuRoot.kt` | `KostKuRoot` | Warna bottom navigation sesuai Figma |
| `res/drawable/ic_*.xml` | 13 ikon | Dari Figma `62:5`, dikonversi ke vector drawable; warna lewat `tint` |
| `res/values/strings.xml` | `beranda_*` | Teks UI |
| `ui/theme/Dimens.kt` | ukuran ikon, kartu, lonceng, padding | Token baru |

## 5. Bukti OOP (Tabel 3)

| Konsep | Kelas / file | Alasan satu kalimat |
|---|---|---|
| Pewarisan | `BerandaViewModel` → `BaseViewModel` | Memakai `launchSafely` untuk penanganan galat yang sama dengan ViewModel lain |
| Visibility | `BerandaViewModel._uiState` (`private`), `DataMaster`, `DataPembayaran` (`private class`) | Detail implementasi tidak bocor keluar ViewModel |
| Null safety | `RingkasanBeranda`: `AktivitasPembayaran.namaPenghuni: String?`; `BerandaContent` (`ringkasan == null` ditangani); `HitungRingkasanBeranda.aktivitasTerbaru` (`?.firstOrNull()`, `?.let`) | Alokasi atau penghuni bisa tidak ditemukan, layar tetap tampil |
| `requireNotNull` | `BerandaViewModelTest` | Tes gagal dengan pesan jelas jika ringkasan belum terisi |
| Data class | `RingkasanBeranda`, `TagihanPerhatian`, `AktivitasPembayaran`, `MasukanBeranda`, `BerandaUiState`, `BerandaAksi`, `KostKuColors` | Membawa data tanpa perilaku |
| Interface | Tidak ada yang baru; `BerandaViewModel` bergantung pada interface repository dan `PenyediaTanggal` | Bisa dites dengan fake |

## 6. Coverage Checklist (Tabel 4)

| # | Topik | Di mana |
|---|---|---|
| 1 | Kotlin essentials | `HitungRingkasanBeranda.invoke` (`filter`, `sumOf`, `take`, `when` di `BerandaContent`) |
| 3 | Data class, enum, companion, extension | `RingkasanBeranda` dan data class lain; `HitungRingkasanBeranda.Companion` (`BATAS_PERLU_PERHATIAN`, `BATAS_AKTIVITAS`); `Modifier.bayanganKartu()`, `MaterialTheme.kostColors` (extension) |
| 4 | Lambda, higher-order, koleksi | `mapNotNull`, `sortedWith`, `associateBy`, `groupBy`-setara di `HitungRingkasanBeranda`; `BerandaAksi` (lambda) |
| 5 | Compose basics | `BerandaContent`, `TombolLonceng` (`Surface(onClick)`), `KartuAksi` |
| 6 | Layout | `Column`, `Row`, `Box`, `IntrinsicSize.Min`, `verticalScroll` di `BerandaContent` |
| 7 | State dan hoisting | `BerandaContent` menerima `uiState` dan `BerandaAksi` (stateless) |
| 8 | Theme Material 3 | `KostKuTheme`, token `ui/theme/*` |
| 9 | UI/UX | Badge status berupa teks; `contentDescription` lonceng memuat jumlah notifikasi; empty state teks |
| 10 | MVVM | `BerandaViewModel` + `BerandaScreen` + use case `HitungRingkasanBeranda` |
| 11 | UI State + StateFlow | `BerandaViewModel.uiState: StateFlow<BerandaUiState>` |
| 12 | Navigation Compose | `KostKuNavHost` rute `Screen.Beranda`, `keTab` |
| 13 | Coroutines | `BerandaViewModel` (`combine`, `flatMapLatest`, `launchSafely`) |
| 15 | Repository | `BerandaViewModel` hanya bergantung pada interface repository |
| 17 | DataStore | `namaKos` dan `hariSebelum` dari `SettingsRepository.pengaturan` |
| 20 | Automated test | `HitungRingkasanBerandaTest` (10), `BerandaViewModelTest` (3) |

## 7. Aturan bisnis dan validasi

- **BR-01**: `HitungRingkasanBeranda` menghitung kamar terisi dari penghuni aktif lewat `denganPenghuniAktif`; kamar arsip tidak dihitung.
- **BR-04**: tagihan penghuni yang sudah check-out tetap masuk tunggakan dan daftar perhatian (tes `tagihan penghuni yang sudah check-out tetap dihitung sebagai tunggakan`).
- **BR-07**: status tidak disimpan; dihitung lewat `HitungStatusTagihan` yang sudah ada.
- **BR-11**: pemasukan bulan ini menyaring `Pembayaran.tanggalBayar` pada bulan berjalan, bukan tanggal tagihan.
- **D-01**: "JATUH TEMPO" hanya penanda (`TagihanPerhatian.akanJatuhTempo`), bukan status keempat.
- **D-12**: `jumlahPerluPerhatian` (menunggak + akan jatuh tempo) menjadi angka badge lonceng.

## 8. Pengujian

**Otomatis**

| Tes | File | Yang diuji |
|---|---|---|
| 10 tes | `domain/usecase/HitungRingkasanBerandaTest.kt` | Hitungan kamar dan penghuni, tunggakan penuh dan sebagian, urutan dan batas daftar perhatian, penghuni check-out, pemasukan bulan berjalan, aktivitas terbaru dengan dan tanpa alokasi, data kosong |
| 3 tes | `ui/beranda/BerandaViewModelTest.kt` | Ringkasan dan nama kos terisi, pembayaran baru memperbarui ringkasan tanpa muat ulang, badge notifikasi |

**Manual** (emulator Pixel_8, data kosong)

| Skenario | Langkah | Hasil yang diharapkan | Lulus? |
|---|---|---|---|
| Layar awal | Buka aplikasi | Beranda tampil dengan semua angka nol, "Offline • Kos Saya", teks kosong untuk Perlu Perhatian dan Aktivitas | ☑ |
| Bayangan kartu | Bandingkan dengan Figma | Bayangan tipis (0 1 1, 5%) | ☑ |
| Dengan data | Isi kamar, penghuni, tagihan, pembayaran lalu buka Beranda | Angka, kartu perhatian, dan aktivitas sesuai | ☐ Belum diuji di emulator; logikanya dicakup unit test |
| Navigasi tombol | Ketuk tiap tombol | Menuju tujuan di tabel bagian 3 | ☐ Belum diuji manual |

## 9. Tangkapan layar

Belum disimpan di `docs/features/img/`.

## 10. Batasan dan catatan

- **Bottom navigation.** Warna dan bentuk sudah sesuai Figma (`ui/KostKuRoot.kt`): tab aktif hijau primer tanpa indikator pil, tab lain abu sekunder, latar putih, garis atas `borderNavigasi`. Ikon masih ikon sementara dari material-icons-core, karena ikon desain untuk tab aktif Kamar, Laporan, dan Pengaturan belum terbaca dari Figma.
- **Tema selalu terang.** `KostKuTheme` memakai `darkTheme = false` sampai F-08 menyediakan pilihan Terang/Gelap. Figma baru punya desain gelap untuk layar Pengaturan, dan warna status gelap belum terbaca, jadi mengikuti tema sistem menampilkan layar lain tanpa acuan desain (kontras buruk). Skema gelap tetap ada di `Theme.kt` untuk dipakai F-08.
- **Sapaan dan nama kos.** Figma menulis "Selamat Pagi, Bu Sari" dan "Kos Melati". Tidak ada sumber nama pemilik di `Pengaturan`, jadi sapaan dibuat netral ("Selamat Datang"). Nama kos diambil dari `Pengaturan.namaKos` (bawaan "Kos Saya").
- **Lonceng belum memfilter Tagihan.** Perlu argumen filter awal di `Screen.Tagihan` (file bersama).
- **Tanggal dibaca sekali** saat ViewModel dibuat. Jika aplikasi terbuka melewati tengah malam, ringkasan baru ikut berganti setelah layar dibuat ulang.
- **Ukuran sentuh.** Lonceng 44 dan tautan "Lihat Semua"/"Riwayat" lebih kecil dari 48 dp mengikuti desain. Tautan teks belum diberi area sentuh minimum agar tata letak sama dengan Figma.
- **Cold start terasa lambat** (spinner sekitar 10 detik pada emulator yang baru menyala). Belum diselidiki apakah berasal dari Beranda atau inisialisasi aplikasi.
- **File bersama yang disentuh:** `KostKuNavHost.kt` (rute Beranda, `keTab`), `StatusBadge.kt` dan `StatusTagihanBadge` (milik F-04, hanya warna dan bentuk), `Theme.kt`, `Color.kt`, `Dimens.kt`.
