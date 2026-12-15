# Matriks Keterlacakan KostKu

Menghubungkan kebutuhan PRD (FR, BR, NFR) dengan fitur (`FEATURE_ASSIGNMENT.md`), user story, use case (`USE_CASES.md`), skenario (`USER_SCENARIOS.md`), dan layar desain (`DESIGN.md`).

Konvensi:
- Ringkasan kebutuhan dan prioritas diambil dari PRD Bagian B.
- Kolom US, UC, BR, dan SC berisi rujukan eksplisit di PRD. Rujukan bertanda `*` hanya tersirat, misalnya kebutuhan dijalankan di narasi skenario tetapi tidak dicantumkan di kolom Referensinya. Rujukan bertanda `*` adalah **(turunan)**.
- Kolom layar: "—" berarti tidak ada layar desain yang terbaca. "(latar)" berarti kebutuhan berupa proses latar belakang yang tidak perlu layar.
- Kolom "Tes" dan "Status" diisi pemilik fitur saat implementasi.

## 1. Kebutuhan fungsional (FR)

| ID | Ringkasan | Prioritas | Fitur | US | UC | BR | SC | Layar desain | Tes | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| FR-01 | Menampilkan daftar seluruh kamar | Must | F-01 | US-01 | UC-01 | BR-01* | SC-01*, SC-08* | 2 `62:203` | | |
| FR-02 | Menambahkan kamar baru | Must | F-01 | US-02 | UC-02 | BR-01* | SC-01 | 4 `62:498` | | |
| FR-03 | Mengubah informasi kamar | Must | F-01 | US-03 | UC-03 | — | — | 4 `62:498`, 04c `62:12053` | | |
| FR-04 | Menghapus kamar sesuai aturan penghapusan | Must | F-01 | US-03 | UC-04 | BR-12 | SC-10 | 3 `62:382` (tombol saja) | | |
| FR-05 | Menampilkan detail kamar dan penghuni | Must | F-01 | US-01 | UC-01 | — | SC-02*, SC-09* | 3 `62:382`, 03a/03e/03f | | |
| FR-06 | Mencatat check-in dengan tanggal masuk dan jatuh tempo | Must | F-02 | US-04 | UC-05 | BR-02, BR-08* | SC-02*, SC-03* | 5 `62:539` | | |
| FR-07 | Mencatat check-out dan tanggal keluar | Must | F-02 | US-05 | UC-06 | BR-03*, BR-04* | SC-09* | 7 `62:720`, 07a `62:4198` | | |
| FR-08 | Memperbarui status kamar berdasarkan penghuni aktif | Must | F-01, F-02 | US-04*, US-05* | — | BR-01*, BR-03* | SC-02*, SC-09* | 2 (chip Terisi/Kosong), 03a | | |
| FR-09 | Mencatat pembayaran yang terhubung ke satu tagihan | Must | F-03 | US-06 | UC-09 | BR-05* | SC-04* | 10 `62:1117` | | |
| FR-10 | Menyimpan nominal dan tanggal pembayaran | Must | F-03 | US-06* | — | — | SC-04*, SC-05* | 10 `62:1117` | | |
| FR-11 | Menampilkan status Lunas, Belum, Menunggak | Must | F-04 | US-07 | UC-07 | BR-07* | SC-05* | 8 `62:782` (08a–08d), 9 `62:1027`, 03e/03f | | |
| FR-12 | Menampilkan riwayat pembayaran penghuni | Must | F-03 | US-09 | UC-11 | — | SC-04*, SC-05* | 06c `62:4083`, 9, 11 `62:1221` | | |
| FR-13 | Mengambil foto bukti lewat kamera | Should | F-06 | US-06* | UC-10 | BR-10 | SC-04* | 10 (field saja) | | |
| FR-14 | Menampilkan foto bukti tersimpan | Should | F-06 | US-09 | UC-11 | BR-10* | SC-04* | 11 (thumbnail tersembunyi) | | |
| FR-15 | Menyimpan jatuh tempo default 1–28 | Should | F-08 | US-11 | UC-15 | BR-08 | SC-12 | 15a–15d | | |
| FR-16 | Mengaktifkan dan menonaktifkan pengingat | Should | F-05, F-08 | US-08, US-11 | UC-15 | BR-09* | SC-08* | 15a, 15b `62:9020` | | |
| FR-17 | Menjadwalkan pengingat dengan WorkManager | Should | F-05 | US-08 | UC-12 | BR-09* | SC-08*, SC-13* | (latar) | | |
| FR-18 | Notifikasi tagihan jatuh tempo dalam N hari atau lewat | Should | F-05 | US-08 | UC-12 | BR-09 | SC-08 | — | | |
| FR-19 | Menampilkan rekap pemasukan per bulan | Must | F-07 | US-10 | UC-13 | BR-11* | SC-11* | 12 (12a–12e) | | |
| FR-20 | Menghitung pemasukan berdasarkan tanggal transaksi | Must | F-07 | US-10 | UC-13 | BR-11 | SC-11 | 12 | | |
| FR-21 | Mengurutkan rincian pembayaran berdasarkan nominal | Must | F-07 | US-10 | UC-13 | — | SC-11* | 12 (tombol "Urutkan Nominal") | | |
| FR-22 | Menyimpan preferensi tema | Should | F-08 | US-11 | UC-15 | — | — | 15a–15d (Mode Terang/Gelap) | | |
| FR-23 | Mengekspor rekap ke CSV | Could | F-09 | — | UC-14 | — | SC-11* (flowchart) | Tombol di 12 dan 15d; bagian `62:14364` hampir kosong | | |
| FR-24 | Backup dan restore JSON | Should | F-10 | — | UC-16 | — | SC-14 | Tombol di 15d; bagian `62:14890` belum dibaca | | |
| FR-25 | Membuat tagihan pertama saat check-in | Must | F-11 | US-04, US-12 | UC-08 | BR-06* | SC-02 | — | | |
| FR-26 | Membuat tagihan siklus berikutnya untuk penghuni aktif | Must | F-11 | US-12 | UC-08 | BR-06* | SC-03 | — (hanya tombol manual di 8, D-02) | | |
| FR-27 | Memeriksa tagihan (penghuni, periode) sebelum membuat | Must | F-11 | US-12 | UC-08 | BR-14* | SC-03 | (latar) | | |
| FR-28 | Menghitung total pembayaran per tagihan | Must | F-03 | US-06* | UC-09 | BR-07* | SC-04*, SC-05* | 8 (baris "Dibayar"), 9 | | |
| FR-29 | Menghitung sisa tagihan | Must | F-04 | US-07 | UC-07 | BR-07* | SC-05 | 8 (baris "Sisa"), 9 | | |
| FR-30 | Menolak nominal yang melebihi sisa | Must | F-03 | US-06 | UC-09 | BR-13 | SC-07 | — (state galat tidak ada, D-09) | | |
| FR-31 | Mengalokasikan satu transaksi ke beberapa tagihan | Should | F-03 | US-06 | UC-09 | BR-05 | SC-06 | 10 (state "Januari terpilih"), 10b–10d | | |
| FR-32 | Menampilkan total sisa terpisah dari pemasukan | Must | F-07 | US-10 | UC-13 | BR-11* | SC-11 | 12 (kartu Total Sisa Tagihan) | | |
| FR-33 | Menghentikan pembuatan tagihan setelah check-out | Must | F-02 | US-05 | UC-06 | BR-03* | SC-09 | (latar); 7 menyebutnya di catatan | | |
| FR-34 | Tetap menyimpan tagihan belum lunas setelah check-out | Must | F-02 | US-05 | UC-06 | BR-04* | SC-09 | 7 (catatan), 06b `62:3968` | | |
| FR-35 | Filter "Akan jatuh tempo" dan "Menunggak" | Should | F-12 | US-13 | UC-17 | — | SC-15 | 8 (chip filter) | | |
| FR-36 | Tombol WhatsApp pada setiap tagihan belum lunas | Should | F-12 | US-13 | UC-17 | BR-16 | SC-15 | Sebagian: layar 14 dibuka dari Tagihan, tetapi letak tombol di kartu belum terverifikasi | | |
| FR-37 | Pesan dari template sesuai status; template diubah di pengaturan | Should | F-12 | US-13 | UC-17 | — | SC-15 | 14a–14c (pratinjau); pengubahan template tidak ada (D-04) | | |
| FR-38 | Format 62 dan membuka WhatsApp dengan pesan terisi | Should | F-12 | US-13 | UC-17 | BR-17 | SC-15 | 14a `62:7593` | | |
| FR-39 | Mencatat dan menampilkan waktu terakhir diingatkan | Should | F-12 | US-13 | UC-17 | BR-17 | SC-15 | — | | |
| FR-40 | Opsi menyalin pesan jika WhatsApp tidak terpasang | Could | F-12 | US-13 | UC-17 | — | SC-15 | 14a–14c (tombol "Cara Salin Pesan") | | |

## 2. Aturan bisnis (BR)

| ID | Aturan (ringkas) | Fitur | Skenario | Ide tes (turunan) |
|---|---|---|---|---|
| BR-01 | Status kamar KOSONG atau TERISI | F-01, F-02 | SC-01, SC-02, SC-09 | Unit: kamar baru KOSONG; check-in menjadikannya TERISI; check-out mengembalikannya ke KOSONG |
| BR-02 | Check-in hanya pada kamar KOSONG | F-02 | SC-02 | Unit: check-in ke kamar TERISI ditolak. UI: tombol check-in tidak tampil di kamar TERISI |
| BR-03 | Check-out mencatat tanggal keluar dan kamar menjadi KOSONG | F-02 | SC-09 | Unit: setelah check-out, `tanggalKeluar` terisi dan status kamar KOSONG |
| BR-04 | Data penghuni yang check-out tetap disimpan | F-02 | SC-09 (rujukan BR-04 di SC-13 maksudnya Batasan 04, keputusan Q-08) | Unit: penghuni yang check-out masih bisa diambil dari repository beserta tagihannya |
| BR-05 | Pembayaran terhubung ke satu tagihan; multi-periode dipecah dengan `transaksi_id` sama | F-03 | SC-06 | Unit: Rp2.400.000 untuk tiga tagihan menghasilkan satu `Pembayaran` dengan tiga `AlokasiPembayaran` Rp800.000, urut dari periode tertua (keputusan Q-02) |
| BR-06 | Periode format YYYY-MM, bulan saat siklus dimulai | F-11 | SC-02, SC-03 | Unit: check-in 1 Januari 2027 menghasilkan periode `2027-01`; check-in 15 Januari 2027 juga menghasilkan `2027-01` |
| BR-07 | Status dihitung: LUNAS, BELUM, MENUNGGAK | F-04 | SC-04, SC-05 | Unit `HitungStatusTagihan`: Rp400.000 dari Rp800.000 dengan jatuh tempo 15 Februari menghasilkan BELUM pada 10 dan 15 Februari, MENUNGGAK pada 16 Februari, dan LUNAS setelah Rp800.000 terbayar |
| BR-08 | Default jatuh tempo 1–28 hanya untuk penghuni baru | F-08, F-02 | SC-03, SC-12 | Unit: mengubah default 5 menjadi 10 tidak mengubah `tanggalJatuhTempo` penghuni lama; input 0 dan 29 ditolak |
| BR-09 | Pengingat untuk tagihan belum lunas dalam N hari atau lewat; satu ringkasan per hari | F-05 | SC-08 | Unit: pada 12 Februari dengan H-3, filter memilih tagihan jatuh tempo 15 Februari dan tagihan lewat jatuh tempo, tidak memilih tagihan lunas. Instrumented: satu notifikasi |
| BR-10 | Foto bukti opsional | F-06 | SC-04 | Unit: pembayaran dengan `fotoPath` null tersimpan |
| BR-11 | Pemasukan bulanan dari tanggal bayar, termasuk pembayaran sebagian | F-07 | SC-11 | Unit: data SC-11 menghasilkan Rp2.400.000 untuk Februari 2027, dan pembayaran 10 Maret tidak ikut |
| BR-12 | Kamar berpenghuni aktif tidak boleh dihapus; kamar dengan riwayat diarsipkan | F-01 | SC-10 | Unit: tiga cabang, yaitu tolak, arsip, dan hapus permanen |
| BR-13 | Nominal > 0 dan tidak melebihi sisa | F-03 | SC-06, SC-07 | Unit: sisa Rp300.000 menolak Rp500.000 dan Rp0 serta menerima Rp300.000; repository tidak dipanggil saat ditolak |
| BR-14 | Tidak boleh ada tagihan ganda (penghuni, periode) | F-11 | SC-03 | Unit: generator dijalankan dua kali menghasilkan satu tagihan. Instrumented Room: insert ganda ditolak constraint `UNIQUE` |
| BR-15 | Data utama lokal dan dapat diakses tanpa internet | Semua | SC-13 | Manual: SC-13 dalam mode pesawat |
| BR-16 | Tombol WhatsApp hanya untuk tagihan belum lunas dan nomor HP valid; penghuni check-out yang menunggak tetap bisa diingatkan | F-12 | SC-15 | Unit: aturan tampil tombol untuk LUNAS, BELUM, MENUNGGAK, nomor kosong, dan penghuni check-out. Nomor tidak valid meminta pemilik melengkapi nomor (keputusan Q-11) |
| BR-17 | Hanya membuka WhatsApp; waktu terakhir diingatkan dicatat saat dibuka | F-12 | SC-15 | Unit: `PhoneNumberFormatter` mengubah 0812… menjadi 62812…. Unit: `terakhirDiingatkan` terisi saat intent dibuat |

## 3. Kebutuhan non-fungsional (NFR)

| ID | Kebutuhan (ringkas) | Fitur | Skenario | Ide tes (turunan) |
|---|---|---|---|---|
| NFR-01 | Daftar kamar dan riwayat pembayaran tanpa jeda yang mengganggu untuk 10–30 kamar | F-01, F-03 | SC-01 | Manual: seed 30 kamar dengan riwayat 12 bulan, lalu gulir daftar dan buka riwayat tanpa jeda yang terasa |
| NFR-02 | Berjalan pada perangkat yang memenuhi minimum SDK | Semua | — | Manual: jalankan SC-01 sampai SC-15 di emulator dengan `minSdk` proyek dan `targetSdk` |
| NFR-03 | Data lokal, tidak dikirim ke server | Semua, F-10 | SC-13, SC-14 | Pemeriksaan: tidak ada izin `INTERNET` di manifest dan tidak ada klien HTTP. Manual: SC-13 |
| NFR-04 | Antarmuka sederhana dan mudah dipahami | Semua | — | Manual: uji coba dengan satu pemilik kos atau anggota tim di luar fitur, memakai SC-02, SC-04, dan SC-11 |
| NFR-05 | Validasi input sebelum menyimpan | F-01, F-02, F-03, F-08 | SC-01, SC-07, SC-12 | Unit: validator nomor kamar unik, nominal (BR-13), jatuh tempo 1–28, dan nomor HP wajib |

## 4. Celah

### 4.1 FR tanpa skenario

FR yang tidak dijalankan oleh skenario mana pun, baik eksplisit maupun tersirat:

1. **FR-03** Mengubah informasi kamar. Tidak ada skenario yang mengubah kamar.
2. **FR-22** Menyimpan preferensi tema. Tidak ada skenario yang mengganti tema.

FR yang dijalankan di narasi skenario tetapi tidak dicantumkan di kolom Referensi PRD (17 FR): FR-01, FR-05, FR-06, FR-07, FR-08, FR-09, FR-10, FR-11, FR-12, FR-13, FR-14, FR-16, FR-17, FR-19, FR-21, FR-23, FR-28. Ini bukan celah fungsi, tetapi kolom Referensi PRD belum lengkap.

### 4.2 FR tanpa layar desain

Tidak ada layar yang terbaca:

1. **FR-18** Notifikasi pengingat. Tampilan notifikasi tidak ada; desain hanya punya lonceng di Beranda (D-12).
2. **FR-25** Tagihan pertama saat check-in. Tidak ada tampilan hasil atau konfirmasi tagihan pertama setelah check-in. Bagian `62:14892` kosong.
3. **FR-26** Tagihan siklus berikutnya. Desain hanya punya tombol manual (D-02).
4. **FR-30** Penolakan nominal. State galat tidak ada (D-09).
5. **FR-39** Waktu terakhir diingatkan. Keterangan "Diingatkan hari ini" tidak terlihat di layar 8 maupun 14.

Desain hanya sebagian:

6. **FR-04**: tombol hapus atau arsip ada, tetapi dialog konfirmasi dan pesan penolakan tidak ada.
7. **FR-13**: field bukti ada, tetapi alur kamera tidak ada.
8. **FR-14**: thumbnail bukti di layar 11 tersembunyi, dan tampilan foto penuh tidak ada.
9. **FR-23**: tombol ada, tetapi bagian `62:14364` hanya berisi "INI STRETCH FEATURE".
10. **FR-24**: tombol ada, tetapi isi bagian `62:14890` belum dibaca.
11. **FR-31**: pemilihan beberapa periode ada, tetapi riwayat yang menandai satu transaksi tidak terlihat.
12. **FR-36**: letak tombol WhatsApp di kartu tagihan belum terverifikasi.
13. **FR-37**: pratinjau pesan ada, tetapi pengubahan template di Pengaturan tidak ada (D-04).

FR-17, FR-27, dan FR-33 berupa proses latar sehingga tidak dihitung sebagai celah desain.

### 4.3 FR tanpa fitur pemilik

Tidak ada. Semua FR-01 sampai FR-40 masuk ke salah satu fitur F-01 sampai F-12. Namun papan klaim di `FEATURE_ASSIGNMENT.md` §5 masih kosong, jadi belum ada anggota yang bertanggung jawab atas FR mana pun.

### 4.4 FR tanpa use case

1. **FR-08** Memperbarui status kamar. Tidak dirujuk oleh UC mana pun; secara isi terkait UC-05 dan UC-06.
2. **FR-10** Menyimpan nominal dan tanggal pembayaran. Tidak dirujuk oleh UC mana pun; secara isi terkait UC-09.

### 4.5 Rekap

| Jenis celah | Jumlah |
|---|---|
| FR tanpa skenario | 2 |
| FR tanpa layar desain | 5 |
| FR dengan desain sebagian | 8 |
| FR tanpa fitur pemilik | 0 |
| FR tanpa use case | 2 |
| FR yang hanya tersirat di skenario | 17 |

## 5. Keputusan dan pertanyaan tersisa

Pertanyaan Q-01 sampai Q-12 dan D-01 sampai D-13 sudah diputuskan tim. Rincian ada di `DECISIONS.md`.

| ID | Keputusan | Kebutuhan |
|---|---|---|
| Q-08 | Rujukan "BR-04" di SC-13 maksudnya Batasan 04 | BR-04, BR-15 |
| Q-09 | Notifikasi mencakup tagihan penghuni yang sudah check-out | FR-18, BR-09 |
| Q-10 | Batas "Akan jatuh tempo" sama dengan `hari_sebelum` (default H-3) | FR-35 |
| Q-11 | Tombol WhatsApp tetap tampil; nomor tidak valid meminta pemilik melengkapi nomor | FR-36, BR-16 |
| D-02 | Tombol manual pembuatan tagihan hanya di build debug | FR-25, FR-26 |
| D-04 | Tambah bagian "Pesan WhatsApp" di Pengaturan | FR-37 |

Pertanyaan yang masih terbuka:

| ID | Pertanyaan | Kebutuhan |
|---|---|---|
| — (baru) | Apakah skenario untuk FR-03 (ubah kamar) dan FR-22 (tema) perlu ditambahkan ke PRD, atau cukup diuji lewat unit test? | FR-03, FR-22 |
