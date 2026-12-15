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
| Q-02 | Pembayaran yang mencakup beberapa tagihan dicatat dengan tabel `AlokasiPembayaran` (sesuai ERD) atau cukup `transaksiId` di `Pembayaran` (sesuai BR-05)? | A. Tabel `AlokasiPembayaran` (satu `Pembayaran`, banyak alokasi)<br>B. Beberapa baris `Pembayaran` dengan `transaksiId` sama, tanpa tabel alokasi | ARCHITECTURE §4, §7 | |
| Q-03 | Apakah penghuni boleh membayar di muka untuk periode yang tagihannya belum dibuat? (BR-13 menolak nominal yang melebihi sisa) | A. Tidak boleh. Kelebihan ditolak sesuai BR-13<br>B. Boleh. Sistem membuat tagihan periode berikutnya lebih dulu, lalu membayarnya | ARCHITECTURE §4, §6; USE_CASES UC-08 | |
| Q-04 | Kapan tagihan periode berikutnya dibuat? | A. Tepat saat siklus baru mulai<br>B. Beberapa hari sebelumnya (sebutkan jumlah harinya) | ARCHITECTURE §6; F-11 | |
| D-02 | Tombol manual "Buat Tagihan Januari 2027" di layar 8, padahal FR-25 sampai FR-27 meminta pembuatan otomatis | A. Dihapus. Tagihan hanya dibuat oleh worker<br>B. Tetap ada sebagai cadangan manual<br>C. Hanya untuk demo (disembunyikan di build rilis) | DESIGN §7; F-11 | |
| Q-01 | Jika check-in terjadi setelah tanggal jatuh tempo bulan itu (masuk 20 Januari, jatuh tempo tanggal 5), kapan jatuh tempo tagihan pertama? | A. Tanggal jatuh tempo di bulan berikutnya (5 Februari)<br>B. Hari check-in itu sendiri (20 Januari)<br>C. Jawaban lain | ARCHITECTURE §6; F-02, F-11 | |
| D-01 | "JATUH TEMPO" di Beranda: status keempat atau hanya penanda visual? | A. Penanda visual untuk tagihan BELUM yang mendekati tempo. Enum `StatusTagihan` tetap 3 nilai (LUNAS, BELUM, MENUNGGAK)<br>B. Status keempat di enum | ARCHITECTURE §4; DESIGN §3 | |
| Q-05 | Data seed (demo, preview Compose, tangkapan layar laporan) mengikuti PRD atau Figma? | A. PRD: Rina Kamar 03, Dimas Kamar 07, Andi Kamar 12, Tono, tahun 2027<br>B. Figma: Rina Kamar 01, Dimas Kamar 03, Andi Kamar 04, Budi Kamar 07, Nadia Kamar 02, akhir 2026 | USER_SCENARIOS (Data demo) | |
| T-01 | Namespace dan package aplikasi | A. Tetap `com.example.kostku` (sesuai proyek saat ini)<br>B. Ganti ke `com.kostku` (sesuai ARCHITECTURE). Harus diganti sebelum ada kode lain | ARCHITECTURE §2 atau `app/build.gradle.kts` | |
| T-02 | Hilt sudah tercantum di CLAUDE.md tetapi belum ada di ARCHITECTURE | A. Pakai Hilt dan tambahkan ke ARCHITECTURE<br>B. Tanpa Hilt (dependency injection manual), lalu hapus dari CLAUDE.md | ARCHITECTURE; CLAUDE.md | |
| T-03 | Bukti requirement dicatat di mana? DoD poin 4 menunjuk `MANDATORY_REQUIREMENTS.md`, sedangkan skill `/laporan-requirement` menulis ke `docs/mandatory-requirements/` | A. `docs/mandatory-requirements/` jadi sumber utama. `MANDATORY_REQUIREMENTS.md` hanya berisi syarat<br>B. Keduanya diisi<br>C. Hanya `MANDATORY_REQUIREMENTS.md`, skill tidak dipakai | CLAUDE.md (DoD); WORKFLOW.md | |

## 2. Prioritas 2: diputuskan sebelum fitur terkait dikerjakan

| ID | Pertanyaan | Pilihan | Fitur | Keputusan |
|---|---|---|---|---|
| Q-12 | Apakah perubahan tarif kamar mengubah `tarif_sewa` penghuni aktif dan tagihan berikutnya? (Desain 04c: "Tarif contoh baru berlaku untuk periode berikutnya") | A. Berlaku untuk tagihan periode berikutnya. Tagihan yang sudah dibuat tetap<br>B. Hanya untuk penghuni baru. Penghuni aktif tetap memakai tarif lama | F-01, F-11 | |
| Q-09 | Apakah notifikasi pengingat mencakup tagihan penghuni yang sudah check-out? | A. Ya, semua tagihan belum lunas (BR-09, flowchart SC-08)<br>B. Hanya penghuni aktif (US-08) | F-05 | |
| Q-06 | Notifikasi SC-08 (12 Februari 2027) hanya berisi Dimas dan Tono, padahal tagihan Januari Andi (SC-06) sudah menunggak | A. Andi ikut di notifikasi, lalu SC-08 diperbaiki<br>B. Seed SC-08 dipisah dari data SC-06 | F-05 | |
| Q-10 | Batas "Akan jatuh tempo" untuk filter FR-35 | A. Sama dengan `hari_sebelum` pengingat (default H-3)<br>B. Semua tagihan BELUM | F-04, F-12 | |
| Q-11 / D-13 | Jika nomor HP tidak valid, tombol WhatsApp diperlakukan bagaimana? | A. Disembunyikan (BR-16)<br>B. Tetap tampil, lalu meminta pemilik melengkapi nomor (flowchart SC-15)<br>C. Tampil tetapi nonaktif | F-12 | |
| D-03 | Layar 14d "Tanda Terima WhatsApp" (sisa Rp0) tidak ada di PRD | A. Tidak dikerjakan<br>B. Masuk F-12. BR-16 perlu dicatat sebagai pengecualian | F-12 | |
| D-04 | Di mana nama kos dan template pesan WhatsApp diubah? Pengaturan di desain tidak memuatnya | A. Tambah bagian baru di layar Pengaturan<br>B. Nilai tetap di kode untuk versi ini | F-08, F-12 | |
| Q-07 | Data yang tidak disebut PRD: kamar dan nominal tagihan Tono, tanggal masuk dan jatuh tempo Andi, pembayaran Januari Rina dan Dimas, penghuni lama Kamar 20, nomor HP lengkap | Tunjuk satu orang untuk mengisi nilai seed, lalu catat di USER_SCENARIOS | Semua | |
| Q-08 | SC-13 merujuk "BR-04", padahal isinya tentang pemakaian tanpa internet | A. Yang dimaksud Batasan 04<br>B. Tetap BR-04 | F-10 | |
| D-05 | Fitur di luar PRD: Beranda, pencarian kamar, grafik 6 bulan, lonceng notifikasi | Untuk setiap fitur: dikerjakan (sebutkan pemiliknya) atau tidak | Beranda belum punya pemilik | |
| D-06 | Teks status "Tunggak" vs "MENUNGGAK" | A. "Menunggak" di semua layar<br>B. "Tunggak" khusus kartu ringkasan | F-04 | |
| D-09 | Tampilan saat nominal pembayaran melebihi sisa (BR-13) belum ada di desain | A. Pesan error di bawah kolom nominal<br>B. Tombol simpan nonaktif dan diberi keterangan | F-03 | |
| D-10 | Format jam notifikasi | A. 24 jam<br>B. 12 jam (AM/PM) seperti di desain | F-05, F-08 | |
| D-11 | Nama rute `Screen` untuk layar pemasukan | A. Ikut desain: "Laporan"<br>B. Ikut PRD: "Rekap" | F-07 | |
| D-12 | Angka badge lonceng (2 di desain, 3 di nama layer) dan apa yang dihitungnya | Tentukan yang dihitung: jumlah tagihan, penghuni, atau notifikasi | Beranda | |
| D-07, D-08 | Layar 13 tidak ditemukan. Varian 03b–03d, 04a–04b, 09a–09d tidak ada | Tanyakan ke pembuat desain | Desain | |

## 3. Bukan keputusan, tetapi perlu ditindaklanjuti

| Item | Yang perlu dilakukan | Penanggung jawab |
|---|---|---|
| Token warna, font, radius | Baca dari Figma Dev Mode, lalu isi `DESIGN.md` §2. Sebelum itu tersedia, pakai tema Material 3 bawaan | |
| Section Backup (Figma 62:14890) | Baca isinya dan catat di `DESIGN.md` | |
| Papan klaim | Isi pemilik F-01 sampai F-12 di `FEATURE_ASSIGNMENT.md` | |
| Milestone 0 | Tunjuk satu orang untuk mengerjakan fondasi di branch `feature/M0-fondasi` | |

## 4. Log keputusan

| Tanggal | ID | Keputusan | Alasan | Hadir |
|---|---|---|---|---|
| | | | | |
