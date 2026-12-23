# Keputusan Tim KostKu

Dokumen ini mengumpulkan pertanyaan terbuka dari PRD dan desain. Setiap pertanyaan punya beberapa pilihan jawaban supaya rapat bisa cepat. Pilihan bukan aturan bisnis baru. Aturan baru baru berlaku setelah tim memilih dan mengisi kolom **Keputusan**.

Cara memakai:
1. Bahas pertanyaan Prioritas 1 sebelum Milestone 0 (fondasi) dimulai.
2. Isi kolom **Keputusan** dengan huruf pilihan atau jawaban lain, lalu tulis alasannya di §4 (Log keputusan).
3. Perbarui dokumen yang disebut di kolom "Dokumen yang ikut diubah". Untuk Q-01 sampai Q-04, salin juga keputusannya ke `ARCHITECTURE.md` §6.

Sumber pertanyaan: Q-01 sampai Q-04 dari `ARCHITECTURE.md` §6, Q-05 sampai Q-12 dari `USE_CASES.md` §6 dan `USER_SCENARIOS.md`, serta D-01 sampai D-13 dari `DESIGN.md` §7. T-01 sampai T-03 adalah pertanyaan teknis baru.

## 1. Prioritas 1: wajib diputuskan sebelum Milestone 0

Keputusan ini memengaruhi skema Room, enum, dan struktur proyek. Kalau diubah setelah ada kode, banyak file harus dirombak.

| ID | Pertanyaan | Pilihan | Dokumen yang ikut diubah | Keputusan |
|---|---|---|---|---|
| Q-02 | Pembayaran yang mencakup beberapa tagihan dicatat dengan tabel `AlokasiPembayaran` (sesuai ERD) atau cukup `transaksiId` di `Pembayaran` (sesuai BR-05)? | A. Tabel `AlokasiPembayaran` (satu `Pembayaran`, banyak alokasi)<br>B. Beberapa baris `Pembayaran` dengan `transaksiId` sama, tanpa tabel alokasi | ARCHITECTURE §4, §7 | **A.** Satu `Pembayaran` dialokasikan ke banyak tagihan lewat `AlokasiPembayaran`, dimulai dari periode tertua, sehingga tanggal bayar, metode, dan foto cukup disimpan sekali; `transaksiId` tidak dipakai. |
| Q-03 | Apakah penghuni boleh membayar di muka untuk periode yang tagihannya belum dibuat? (BR-13 menolak nominal yang melebihi sisa) | A. Tidak boleh. Kelebihan ditolak sesuai BR-13<br>B. Boleh. Sistem membuat tagihan periode berikutnya lebih dulu, lalu membayarnya | ARCHITECTURE §4, §6; USE_CASES UC-09 | **A.** Bayar di muka tidak boleh dan nominal maksimal sama dengan total sisa tagihan yang dipilih (BR-13); bayar di muka dicatat sebagai pengembangan lanjutan. |
| Q-04 | Kapan tagihan periode berikutnya dibuat? | A. Tepat saat siklus baru mulai<br>B. Beberapa hari sebelumnya (sebutkan jumlah harinya) | ARCHITECTURE §6; F-11 | **B (varian).** Tagihan periode P dibuat oleh worker atau saat aplikasi dibuka (idempoten, BR-14) pada tanggal yang lebih awal antara tanggal 1 bulan P dan jatuh tempo P dikurangi `hari_sebelum`, karena SC-05 dan SC-15 membutuhkan tagihan Februari sudah ada pada 10 dan 12 Februari. |
| D-02 | Tombol manual "Buat Tagihan Januari 2027" di layar 8, padahal FR-25 sampai FR-27 meminta pembuatan otomatis | A. Dihapus. Tagihan hanya dibuat oleh worker<br>B. Tetap ada sebagai cadangan manual<br>C. Hanya untuk demo (disembunyikan di build rilis) | DESIGN §7; F-11 | **C.** Tombol "Buat Tagihan" hanya ada di build debug (`BuildConfig.DEBUG`) untuk pengujian dan demo, sedangkan pembuatan resmi tetap oleh worker. |
| Q-01 | Jika check-in terjadi setelah tanggal jatuh tempo bulan itu (masuk 20 Januari, jatuh tempo tanggal 5), kapan jatuh tempo tagihan pertama? | A. Tanggal jatuh tempo di bulan berikutnya (5 Februari)<br>B. Hari check-in itu sendiri (20 Januari)<br>C. Jawaban lain | ARCHITECTURE §6; F-02, F-11 | **B (dengan aturan).** Jika jatuh tempo bulan check-in belum lewat, tagihan pertama jatuh tempo pada tanggal itu, dan jika sudah lewat, pada hari check-in, tanpa prorata (rincian di `ARCHITECTURE.md` §6). |
| D-01 | "JATUH TEMPO" di Beranda: status keempat atau hanya penanda visual? | A. Penanda visual untuk tagihan BELUM yang mendekati tempo. Enum `StatusTagihan` tetap 3 nilai (LUNAS, BELUM, MENUNGGAK)<br>B. Status keempat di enum | ARCHITECTURE §4; DESIGN §3 | **A.** "Jatuh tempo" hanya penanda visual untuk tagihan BELUM yang jatuh temponya ≤ `hari_sebelum` hari lagi, sehingga enum `StatusTagihan` tetap 3 nilai. |
| Q-05 | Data seed (demo, preview Compose, tangkapan layar laporan) mengikuti PRD atau Figma? | A. PRD: Rina Kamar 03, Dimas Kamar 07, Andi Kamar 12, Tono, tahun 2027<br>B. Figma: Rina Kamar 01, Dimas Kamar 03, Andi Kamar 04, Budi Kamar 07, Nadia Kamar 02, akhir 2026 | USER_SCENARIOS (Data demo) | **A.** Seed mengikuti PRD karena unit test dan laporan merujuk ke skenario PRD. |
| T-01 | Namespace dan package aplikasi | A. Tetap `com.example.kostku` (sesuai proyek saat ini)<br>B. Ganti ke `com.kostku` (sesuai ARCHITECTURE). Harus diganti sebelum ada kode lain | ARCHITECTURE §2 atau `app/build.gradle.kts` | **B.** Ganti ke `com.kostku` sebelum ada kode lain. |
| T-02 | Hilt sudah tercantum di CLAUDE.md tetapi belum ada di ARCHITECTURE | A. Pakai Hilt dan tambahkan ke ARCHITECTURE<br>B. Tanpa Hilt (dependency injection manual), lalu hapus dari CLAUDE.md | ARCHITECTURE; CLAUDE.md | **A.** Pakai Hilt, termasuk `hilt-work` untuk WorkManager, dan tambahkan ke ARCHITECTURE. |
| T-03 | Bukti requirement dicatat di mana? DoD poin 4 menunjuk `MANDATORY_REQUIREMENTS.md`, sedangkan skill `/laporan-requirement` menulis ke `docs/mandatory-requirements/` | A. `docs/mandatory-requirements/` jadi sumber utama. `MANDATORY_REQUIREMENTS.md` hanya berisi syarat<br>B. Keduanya diisi<br>C. Hanya `MANDATORY_REQUIREMENTS.md`, skill tidak dipakai | CLAUDE.md (DoD); WORKFLOW.md | **A.** `docs/mandatory-requirements/` jadi sumber utama bukti (diisi oleh `/laporan-requirement`), sedangkan `MANDATORY_REQUIREMENTS.md` hanya berisi syarat dan tidak diisi jawaban. |

## 2. Prioritas 2: diputuskan sebelum fitur terkait dikerjakan

| ID | Pertanyaan | Pilihan | Fitur | Keputusan |
|---|---|---|---|---|
| Q-12 | Apakah perubahan tarif kamar mengubah `tarif_sewa` penghuni aktif dan tagihan berikutnya? (Desain 04c: "Tarif contoh baru berlaku untuk periode berikutnya") | A. Berlaku untuk tagihan periode berikutnya. Tagihan yang sudah dibuat tetap<br>B. Hanya untuk penghuni baru. Penghuni aktif tetap memakai tarif lama | F-01, F-11 | **A.** Tarif baru ikut memperbarui `tarif_sewa` penghuni aktif dalam satu transaksi dan berlaku untuk tagihan periode berikutnya, sedangkan tagihan yang sudah dibuat tidak berubah (sesuai desain 04c). |
| Q-09 | Apakah notifikasi pengingat mencakup tagihan penghuni yang sudah check-out? | A. Ya, semua tagihan belum lunas (BR-09, flowchart SC-08)<br>B. Hanya penghuni aktif (US-08) | F-05 | **A.** Pengingat mencakup semua tagihan belum lunas, termasuk milik penghuni yang sudah check-out (selaras BR-09, BR-16, FR-34); kalimat US-08 perlu disesuaikan. |
| Q-06 | Notifikasi SC-08 (12 Februari 2027) hanya berisi Dimas dan Tono, padahal tagihan Januari Andi (SC-06) sudah menunggak | A. Andi ikut di notifikasi, lalu SC-08 diperbaiki<br>B. Seed SC-08 dipisah dari data SC-06 | F-05 | **A.** Andi ikut di notifikasi, dan teks SC-08 menjadi: tagihan Dimas akan jatuh tempo dalam 3 hari, tagihan Tono dan Andi menunggak. |
| Q-10 | Batas "Akan jatuh tempo" untuk filter FR-35 | A. Sama dengan `hari_sebelum` pengingat (default H-3)<br>B. Semua tagihan BELUM | F-04, F-12 | **A.** Batas "Akan jatuh tempo" sama dengan `hari_sebelum` (default H-3). |
| Q-11 / D-13 | Jika nomor HP tidak valid, tombol WhatsApp diperlakukan bagaimana? | A. Disembunyikan (BR-16)<br>B. Tetap tampil, lalu meminta pemilik melengkapi nomor (flowchart SC-15)<br>C. Tampil tetapi nonaktif | F-12 | **B.** Tombol WhatsApp tetap tampil untuk tagihan belum lunas, dan jika nomor HP tidak valid sistem meminta pemilik melengkapi nomor (flowchart SC-15); BR-16 perlu diubah. |
| D-03 | Layar 14d "Tanda Terima WhatsApp" (sisa Rp0) tidak ada di PRD | A. Tidak dikerjakan<br>B. Masuk F-12. BR-16 perlu dicatat sebagai pengecualian | F-12 | **A.** Layar 14d tidak dikerjakan di versi ini dan dicatat sebagai pengembangan lanjutan. |
| D-04 | Di mana nama kos dan template pesan WhatsApp diubah? Pengaturan di desain tidak memuatnya | A. Tambah bagian baru di layar Pengaturan<br>B. Nilai tetap di kode untuk versi ini | F-08, F-12 | **A.** Tambah bagian "Pesan WhatsApp" di Pengaturan (nama kos, template sebelum jatuh tempo, template menunggak, daftar placeholder, tombol kembalikan ke default) dengan gaya komponen Pengaturan yang ada, karena dibutuhkan FR-37. |
| Q-07 | Data yang tidak disebut PRD: kamar dan nominal tagihan Tono, tanggal masuk dan jatuh tempo Andi, pembayaran Januari Rina dan Dimas, penghuni lama Kamar 20, nomor HP lengkap | Tunjuk satu orang untuk mengisi nilai seed, lalu catat di USER_SCENARIOS | Semua | Nilai seed diisi di `USER_SCENARIOS.md` bagian Data demo, dengan nomor HP fiktif. |
| Q-08 | SC-13 merujuk "BR-04", padahal isinya tentang pemakaian tanpa internet | A. Yang dimaksud Batasan 04<br>B. Tetap BR-04 | F-10 | **A.** Yang dimaksud Batasan 04, dan rujukan di SC-13 diperbaiki. |
| D-05 | Fitur di luar PRD: Beranda, pencarian kamar, grafik 6 bulan, lonceng notifikasi | Untuk setiap fitur: dikerjakan (sebutkan pemiliknya) atau tidak | Beranda belum punya pemilik | Beranda dan pencarian kamar dikerjakan (irisan 1), lonceng dikerjakan sebagai pintasan ke Tagihan dengan filter "Akan jatuh tempo" dan "Menunggak" (irisan 4), dan grafik 6 bulan tidak dikerjakan di versi ini. |
| D-06 | Teks status "Tunggak" vs "MENUNGGAK" | A. "Menunggak" di semua layar<br>B. "Tunggak" khusus kartu ringkasan | F-04 | **A.** "Menunggak" dipakai di semua layar. |
| D-09 | Tampilan saat nominal pembayaran melebihi sisa (BR-13) belum ada di desain | A. Pesan error di bawah kolom nominal<br>B. Tombol simpan nonaktif dan diberi keterangan | F-03 | **A.** Pesan galat di bawah kolom nominal (sesuai SC-07). |
| D-10 | Format jam notifikasi | A. 24 jam<br>B. 12 jam (AM/PM) seperti di desain | F-05, F-08 | **A.** Format 24 jam (contoh 08.00). |
| D-11 | Nama rute `Screen` untuk layar pemasukan | A. Ikut desain: "Laporan"<br>B. Ikut PRD: "Rekap" | F-07 | **B.** Nama rute `Screen.Rekap` (selaras PRD, US-10, FR-19–21), sedangkan judul layar boleh mengikuti desain ("Laporan"). |
| D-12 | Angka badge lonceng (2 di desain, 3 di nama layer) dan apa yang dihitungnya | Tentukan yang dihitung: jumlah tagihan, penghuni, atau notifikasi | Beranda | Badge berisi jumlah tagihan belum lunas yang akan jatuh tempo (≤ `hari_sebelum`) ditambah yang menunggak, sama dengan isi notifikasi ringkasan. |
| D-07, D-08 | Layar 13 tidak ditemukan. Varian 03b–03d, 04a–04b, 09a–09d tidak ada | Tanyakan ke pembuat desain | Desain | Ditanyakan ke pembuat desain; sementara memakai varian terdekat yang ada dan tidak memblokir Milestone 0. |
| Q-13 | Siapa yang membuat tagihan pertama saat check-in (FR-25, «include» UC-05 → UC-08), padahal F-11 belum dikerjakan? | A. F-02 membuat fungsi domain sendiri dan F-11 memakai ulang<br>B. Interface yang diisi F-11 nanti<br>C. Menunggu F-11 | F-02, F-11 | **A.** `HitungTagihanPertama` (`domain/usecase`) dibuat di F-02 dan dipanggil `CheckInPenghuni` dalam satu transaksi. F-11 memakai ulang kelas ini dan tidak menulis ulang aturan BR-06/Q-01. |
| Q-14 | Validasi tanggal check-out (UC-06 "Ambigu": PRD tidak mengatur) | A. Tanggal keluar tidak boleh sebelum tanggal masuk; boleh sama dan boleh di masa depan<br>B. Tanpa validasi | F-02 | **A.** Ditolak dengan `GalatCheckOut.TANGGAL_KELUAR_SEBELUM_MASUK` di `CheckOutPenghuni.validasiTanggalKeluar()`. |

## 3. Bukan keputusan, tetapi perlu ditindaklanjuti

| Item | Yang perlu dilakukan | Penanggung jawab |
|---|---|---|
| Token warna, font, radius | Baca dari Figma Dev Mode, lalu isi `DESIGN.md` §2. Sebelum itu tersedia, pakai tema Material 3 bawaan | _(nama belum diisi)_ |
| Section Backup (Figma 62:14890) | Baca isinya dan catat di `DESIGN.md` | _(nama belum diisi)_ |
| Papan klaim | Isi pemilik F-01 sampai F-12 di `FEATURE_ASSIGNMENT.md` | _(nama belum diisi)_; dibuka setelah Milestone 0 di-merge |
| Milestone 0 | Tunjuk satu orang untuk mengerjakan fondasi di branch `feature/M0-fondasi` | Niko Aditya Alansyah |

## 4. Log keputusan

| Tanggal | ID | Keputusan | Alasan | Hadir |
|---|---|---|---|---|
| 2026-12-15 | Q-01 sampai Q-12, D-01 sampai D-13, T-01 sampai T-03 | Lihat kolom Keputusan di §1 dan §2 | Alasan singkat tercantum di kolom Keputusan | _(belum diisi)_ |
| 2026-12-15 | Q-13, Q-14 | Lihat kolom Keputusan di §2 | Diputuskan pemilik F-02 saat implementasi; Q-13 perlu dikabarkan ke pemilik F-11 | Niko Aditya Alansyah |
| 2027-02-20 | T-04 (F-10) | Backup/Restore Data JSON | 1. Foto bukti pembayaran dicadangkan sebagai `fotoPath`. 2. DataStore `Pengaturan` ikut dicadangkan. 3. Restore dilakukan secara atomik (hapus anak->induk, isi induk->anak, pertahankan ID) dalam transaksi `TransactionRunner` setelah validasi JSON lengkap. 4. `org.json:json` ditambahkan khusus sebagai `testImplementation`. | Anjalin Aida Faza |
| 2026-12-19 | T-05 (F-06) | Foto bukti boleh dari kamera ATAU dari gambar di ponsel (galeri) | FR-13 hanya menyebut kamera, tetapi bukti transfer pemilik kos umumnya berupa screenshot dari m-banking atau e-wallet. Gambar dipilih lewat Photo Picker bawaan Android (`PickVisualMedia`, tanpa izin baru), disalin ke `filesDir/bukti_pembayaran/` oleh `PenyimpananFotoBukti.salinDariStream`, lalu path salinannya disimpan di `Pembayaran.fotoPath` seperti foto kamera. Izin kamera dan alur `TakePicture` tetap ada, jadi Table 4 baris 18 tetap terpenuhi. Backup F-10 tetap hanya mencadangkan `fotoPath`, bukan berkas gambarnya. | Annisa Ramadhani (implementasi), Niko Aditya Alansyah (usulan) |
| 2027-02-20 | T-06 (F-10 UI) | Refactoring UI F-10 Backup & Restore ke PengaturanScreen | Memindahkan fitur Backup & Restore dari layar terpisah (`Screen.Backup`) ke kartu "C. Manajemen Data Lokal" langsung di dalam `PengaturanScreen` sesuai desain Figma, dengan validasi pre-dialog konfirmasi via use case domain `ValidasiBackupJson` (UC-16) dan penambahan parameter slot `eksporCsv` untuk F-09. | Anjalin Aida Faza |
