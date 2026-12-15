# Use Case KostKu

Sumber: PRD bagian 10 (Use Case Diagram, Daftar Aktor, Daftar Use Case, Relasi Include dan Extend), bagian 8 (User Story), bagian 9 (User Scenario), bagian 11 (Flowchart), dan Batasan dan Aturan Bisnis. Layar desain mengacu ke `docs/DESIGN.md`.

Konvensi:
- Teks tanpa tanda diambil langsung dari PRD.
- **(turunan)** menandai isi yang disusun dari PRD tetapi tidak tertulis di sana, misalnya prakondisi dan pascakondisi.
- Nomor layar dan node mengikuti `DESIGN.md` §1. "Belum ada desain" berarti tidak ada layar yang terbaca untuk use case itu.

## 1. Aktor

| Aktor | Deskripsi (PRD) |
|---|---|
| Pemilik Kos | Aktor utama. Pemilik atau pengelola kos yang memakai aplikasi untuk mengelola kamar, penghuni, tagihan, pembayaran, rekap, dan pengaturan. Pemilik kos adalah satu-satunya pengguna karena penghuni tidak memiliki akun. |
| Penjadwal Sistem (WorkManager) | Aktor sekunder berupa proses latar belakang di perangkat Android. Penjadwal menjalankan pemeriksaan berkala untuk membuat tagihan bulanan dan mengirim pengingat jatuh tempo tanpa perintah dari pemilik kos. |

## 2. Ringkasan use case

| ID | Use case | Aktor | Referensi PRD | Fitur | Layar desain |
|---|---|---|---|---|---|
| UC-01 | Melihat Daftar Kamar | Pemilik Kos | US-01, FR-01, FR-05 | F-01, F-04 (badge) | 2 `62:203` |
| UC-02 | Menambah Kamar | Pemilik Kos | US-02, FR-02 | F-01 | 4 `62:498` |
| UC-03 | Mengubah Kamar | Pemilik Kos | US-03, FR-03 | F-01 | 4 `62:498`, 04c `62:12053` |
| UC-04 | Menghapus atau Mengarsipkan Kamar | Pemilik Kos | US-03, FR-04, BR-12 | F-01 | 3 `62:382` (tombol saja) |
| UC-05 | Check-in Penghuni | Pemilik Kos | US-04, FR-06, BR-02 | F-02 | 5 `62:539`, 03a `62:11936` |
| UC-06 | Check-out Penghuni | Pemilik Kos | US-05, FR-07, FR-33, FR-34 | F-02 | 7 `62:720`, 07a `62:4198` |
| UC-07 | Melihat Tagihan dan Tunggakan | Pemilik Kos | US-07, FR-11, FR-29 | F-04 | 8 `62:782`, 9 `62:1027`, 06b `62:3968` |
| UC-08 | Membuat Tagihan Otomatis | Penjadwal Sistem | US-12, FR-25, FR-26, FR-27 | F-11 | Belum ada desain (bagian `62:14892` kosong) |
| UC-09 | Mencatat Pembayaran | Pemilik Kos | US-06, FR-09, FR-28, FR-30, FR-31 | F-03 | 10 `62:1117`, 11 `62:1221` |
| UC-10 | Mengambil Foto Bukti Pembayaran | Pemilik Kos | FR-13, BR-10 | F-06 | 10 `62:1117` (field saja) |
| UC-11 | Melihat Riwayat dan Bukti Pembayaran | Pemilik Kos | US-09, FR-12, FR-14 | F-03, F-06 | 06c `62:4083`, 9 `62:1027`, 11 `62:1221` |
| UC-12 | Menerima Pengingat Jatuh Tempo | Penjadwal Sistem, Pemilik Kos | US-08, FR-17, FR-18, BR-09 | F-05 | Belum ada desain notifikasi; pengaturan di 15 |
| UC-13 | Melihat Rekap Pemasukan | Pemilik Kos | US-10, FR-19, FR-20, FR-21, FR-32 | F-07 | 12 (bagian `62:13326`) |
| UC-14 | Ekspor Rekap CSV | Pemilik Kos | FR-23 | F-09 | Tombol di 12 dan 15d; bagian `62:14364` hampir kosong |
| UC-15 | Mengatur Aplikasi | Pemilik Kos | US-11, FR-15, FR-16, FR-22 | F-08 | 15a–15d |
| UC-16 | Backup dan Restore Data | Pemilik Kos | FR-24 | F-10 | Tombol di 15d; bagian `62:14890` belum dibaca |
| UC-17 | Mengirim Pengingat via WhatsApp | Pemilik Kos | US-13, FR-35 sampai FR-40, BR-16, BR-17 | F-12 | 14a–14c; bagian `62:14894` tanpa desain |

## 3. Spesifikasi use case

### UC-01 Melihat Daftar Kamar

- **Aktor**: Pemilik Kos
- **Referensi**: US-01, FR-01, FR-05; BR-01; badge status mengikuti US-07 dan BR-07. Skenario: SC-01, SC-08.
- **Fitur**: F-01 (daftar dan detail), F-04 (badge status tagihan).
- **Layar**: 2 Daftar Kamar `62:203` dengan state 02a Filter Terisi `62:1728`, 02b Filter Kosong `62:1907`, 02c Pencarian `62:2086`; 3 Detail Kamar `62:382` dengan state 03a `62:11936`, 03e `62:11703`, 03f `62:11819`.
- **Prakondisi (turunan)**: aplikasi terpasang. Daftar boleh kosong.
- **Alur utama (US-01)**:
  1. Pemilik membuka aplikasi.
  2. Sistem menampilkan halaman daftar kamar.
  3. Pemilik melihat daftar kamar beserta nomor, harga, dan status.
  4. Pemilik memilih salah satu kamar.
  5. Sistem menampilkan detail kamar dan informasi penghuni.
- **Alur alternatif dan pengecualian**:
  - A1 (US-07): pada setiap kamar terisi, sistem menampilkan badge status tagihan terburuk (MENUNGGAK, lalu BELUM, lalu LUNAS).
  - A2 (turunan, BR-12): kamar yang diarsipkan tidak tampil di daftar kamar aktif (SC-10).
  - A3 (turunan): belum ada kamar, sehingga daftar kosong dan pemilik diarahkan ke UC-02.
- **Pascakondisi (turunan)**: tidak ada data yang berubah.

### UC-02 Menambah Kamar

- **Aktor**: Pemilik Kos
- **Referensi**: US-02, FR-02; BR-01. Skenario: SC-01.
- **Fitur**: F-01
- **Layar**: 4 Tambah / Edit Kamar `62:498`.
- **Prakondisi (turunan)**: pemilik berada di halaman daftar kamar.
- **Alur utama (US-02)**:
  1. Pemilik membuka halaman daftar kamar.
  2. Pemilik menekan tombol tambah kamar.
  3. Sistem menampilkan formulir kamar.
  4. Pemilik mengisi nomor kamar dan tarif bulanan.
  5. Pemilik menyimpan data.
  6. Sistem memvalidasi dan menyimpan data kamar.
  7. Sistem memperbarui daftar kamar.
- **Alur alternatif dan pengecualian**:
  - E1 (SC-01, flowchart SC-01): data belum lengkap atau nomor kamar sudah dipakai, sehingga sistem menampilkan pesan galat dan pemilik mengisi ulang. Data tidak tersimpan.
  - A1 (flowchart SC-01): setelah tersimpan, pemilik mengulang langkah 2–7 selama masih ada kamar yang perlu diinput.
- **Pascakondisi (turunan)**: kamar baru tersimpan dengan status KOSONG (SC-01, BR-01) dan nomornya unik.

### UC-03 Mengubah Kamar

- **Aktor**: Pemilik Kos
- **Referensi**: US-03, FR-03
- **Fitur**: F-01
- **Layar**: 4 `62:498`, 04c Edit tarif kamar `62:12053`.
- **Prakondisi (turunan)**: kamar sudah ada dan tidak diarsipkan.
- **Alur utama (US-03, cabang ubah)**:
  1. Pemilik memilih kamar.
  2. Sistem menampilkan detail kamar.
  3. Pemilik memilih aksi ubah.
  4. Sistem menampilkan formulir berisi data sebelumnya.
  5. Pemilik mengubah informasi dan menyimpan.
  6. Sistem memperbarui data kamar.
- **Alur alternatif dan pengecualian**:
  - E1 (turunan dari aturan keunikan di UC-02): nomor kamar diubah menjadi nomor yang sudah dipakai, sehingga sistem menolak perubahan.
- **Pascakondisi (turunan)**: data kamar tersimpan dengan nilai baru. Keputusan Q-12: `tarif_sewa` penghuni aktif ikut diperbarui dalam satu transaksi dan berlaku untuk tagihan periode berikutnya; tagihan yang sudah dibuat tidak berubah.

### UC-04 Menghapus atau Mengarsipkan Kamar

- **Aktor**: Pemilik Kos
- **Referensi**: US-03, FR-04, BR-12. Skenario: SC-10.
- **Fitur**: F-01
- **Layar**: 3 Detail Kamar `62:382` (tombol "Hapus atau arsipkan kamar"). Dialog konfirmasi dan pesan penolakan belum ada desain.
- **Prakondisi (turunan)**: kamar sudah ada.
- **Alur utama (US-03 cabang hapus, dilengkapi flowchart SC-10)**:
  1. Pemilik memilih kamar.
  2. Sistem menampilkan detail kamar.
  3. Pemilik memilih aksi hapus.
  4. Sistem meminta konfirmasi.
  5. Sistem memeriksa penghuni aktif, lalu riwayat penghuni atau tagihan (flowchart SC-10).
  6. Kamar tanpa riwayat dihapus permanen (flowchart SC-10).
  7. Sistem memperbarui data kamar.
- **Alur alternatif dan pengecualian**:
  - E1 (BR-12, SC-10): kamar masih punya penghuni aktif, sehingga penghapusan ditolak dengan pesan bahwa kamar masih memiliki penghuni aktif.
  - A1 (BR-12, SC-10): kamar kosong tetapi punya riwayat penghuni atau tagihan, sehingga kamar diarsipkan (`is_arsip = true`). Kamar hilang dari daftar aktif, sedangkan riwayatnya tetap tersimpan dan terhitung di rekap bulan sebelumnya.
  - A2 (flowchart SC-10): pemilik membatalkan konfirmasi dan tidak ada perubahan.
- **Pascakondisi (turunan)**: kamar terhapus, terarsip, atau tidak berubah. Riwayat pembayaran tidak hilang.

### UC-05 Check-in Penghuni

- **Aktor**: Pemilik Kos
- **Referensi**: US-04, FR-06, BR-02; terkait BR-06, BR-08, FR-08. Skenario: SC-02, SC-03.
- **Fitur**: F-02, dengan F-08 untuk jatuh tempo default dan F-11 untuk tagihan pertama.
- **Layar**: 03a Kamar 02 kosong `62:11936` (tombol "Check-in Penghuni"), 5 Check-in Penghuni `62:539`.
- **Relasi**: «include» UC-08.
- **Prakondisi**: kamar berstatus KOSONG (BR-02).
- **Alur utama (US-04)**:
  1. Pemilik memilih kamar kosong.
  2. Pemilik memilih menu check-in.
  3. Sistem menampilkan formulir penghuni.
  4. Pemilik mengisi nama, nomor HP, dan tanggal masuk.
  5. Sistem mengisi tanggal jatuh tempo berdasarkan pengaturan default.
  6. Pemilik dapat mengubah tanggal jatuh tempo untuk penghuni tersebut.
  7. Sistem memvalidasi data penghuni.
  8. Pemilik menyimpan data.
  9. Sistem menyimpan data penghuni dan mengubah status kamar menjadi TERISI.
  10. Sistem membuat tagihan pertama berdasarkan tanggal masuk, tarif bulanan, dan tanggal jatuh tempo penghuni (include UC-08).
- **Alur alternatif dan pengecualian**:
  - E1 (BR-02, flowchart SC-02): kamar tidak KOSONG, sehingga tombol check-in tidak tersedia.
  - A1 (SC-03): pemilik mengganti jatuh tempo default menjadi tanggal lain dalam rentang 1–28, misalnya 15.
  - E2 (flowchart SC-02): data tidak valid, sehingga sistem menampilkan pesan galat dan pemilik mengisi ulang.
  - A (keputusan Q-01): check-in setelah tanggal jatuh tempo di bulan yang sama membuat tagihan pertama yang jatuh tempo pada hari check-in, tanpa prorata. Formulir check-in menampilkan petunjuk untuk mempertimbangkan menyamakan jatuh tempo dengan tanggal masuk.
- **Pascakondisi (turunan)**: penghuni aktif (`tanggal_keluar` null), kamar TERISI, dan tagihan periode pertama terbentuk.

### UC-06 Check-out Penghuni

- **Aktor**: Pemilik Kos
- **Referensi**: US-05, FR-07, FR-33, FR-34; BR-03, BR-04. Skenario: SC-09.
- **Fitur**: F-02
- **Layar**: 7 Check-out Penghuni `62:720`, 07a Check-out Nadia `62:4198` (tanpa sisa tagihan).
- **Relasi**: «include» UC-07.
- **Prakondisi (turunan)**: kamar punya penghuni aktif.
- **Alur utama (US-05)**:
  1. Pemilik membuka detail kamar.
  2. Sistem menampilkan informasi penghuni aktif.
  3. Pemilik menekan tombol check-out.
  4. Sistem menampilkan ringkasan tagihan yang belum lunas, termasuk sisa tagihan (include UC-07).
  5. Pemilik memasukkan tanggal keluar.
  6. Sistem meminta konfirmasi check-out.
  7. Pemilik mengonfirmasi.
  8. Sistem menyimpan tanggal keluar dan mengubah status penghuni menjadi tidak aktif.
  9. Sistem mengubah status kamar menjadi KOSONG.
  10. Sistem tidak membuat tagihan baru untuk siklus yang dimulai setelah tanggal keluar.
  11. Tagihan yang belum lunas tetap tersimpan dan dapat dibayar melalui riwayat penghuni.
- **Alur alternatif dan pengecualian**:
  - A1 (flowchart SC-09): pemilik tidak mengonfirmasi dan tidak ada perubahan.
  - A2 (turunan, layar 07a): tidak ada tagihan belum lunas, sehingga ringkasan menyatakan tidak ada sisa tagihan.
  - Ambigu (turunan): validasi tanggal keluar, misalnya sebelum tanggal masuk, tidak diatur PRD.
- **Pascakondisi**: penghuni tidak aktif dengan tanggal keluar tercatat, kamar KOSONG, tidak ada tagihan baru, dan tunggakan tetap tersimpan (BR-04, FR-34).

### UC-07 Melihat Tagihan dan Tunggakan

- **Aktor**: Pemilik Kos
- **Referensi**: US-07, FR-11, FR-29; BR-07. Skenario: SC-05, SC-08.
- **Fitur**: F-04
- **Layar**: 8 Tagihan Penghuni `62:782` dengan state 08a–08g; 9 Detail Tagihan `62:1027` dengan state 09a–09c dan 09e; 06b Tagihan Dimas `62:3968`.
- **Relasi**: di-include oleh UC-06; di-extend oleh UC-17.
- **Prakondisi (turunan)**: ada minimal satu tagihan.
- **Alur utama (US-07)**:
  1. Pemilik membuka halaman daftar kamar.
  2. Sistem menampilkan badge status tagihan terburuk (MENUNGGAK, lalu BELUM, lalu LUNAS) pada setiap kamar terisi.
  3. Pemilik memilih penghuni dengan status Belum atau Menunggak.
  4. Sistem menampilkan detail penghuni, daftar tagihan beserta sisa tagihan, dan riwayat pembayaran.
  5. Pemilik menggunakan informasi tersebut sebagai dasar penagihan.
- **Alur alternatif dan pengecualian**:
  - A1 (US-13, FR-35): pemilik membuka halaman Tagihan dan memakai filter "Akan jatuh tempo" atau "Menunggak". Desain menambah chip Semua, Belum Bayar, dan Lunas (`DESIGN.md` D-06).
  - A2 (BR-07): status dihitung saat ditampilkan dan tidak disimpan. Status berubah dari BELUM menjadi MENUNGGAK tanpa aksi pemilik setelah jatuh tempo lewat (SC-05).
- **Pascakondisi (turunan)**: tidak ada data yang berubah.

### UC-08 Membuat Tagihan Otomatis

- **Aktor**: Penjadwal Sistem (WorkManager)
- **Referensi**: US-12, FR-25, FR-26, FR-27; BR-06, BR-14. Skenario: SC-02, SC-03.
- **Fitur**: F-11
- **Layar**: belum ada desain. Bagian `62:14892` kosong. Layar 8 hanya punya tombol manual "Buat Tagihan Januari 2027" dan state 08e (`DESIGN.md` D-02).
- **Relasi**: di-include oleh UC-05.
- **Prakondisi (turunan)**: ada penghuni aktif. Untuk pemicu berkala, WorkManager sudah terjadwal.
- **Alur utama (US-12)**:
  1. Penghuni melakukan check-in.
  2. Sistem membuat tagihan pertama berdasarkan tanggal masuk dan aturan siklus sewa.
  3. Sistem menyimpan tagihan ke database lokal.
  4. Sistem menjalankan pemeriksaan tagihan secara berkala menggunakan WorkManager.
  5. Sistem juga memeriksa tagihan ketika aplikasi dibuka.
  6. Sistem memeriksa seluruh penghuni yang masih aktif.
  7. Sistem menentukan siklus tagihan yang sudah waktunya dibuat.
  8. Sistem memeriksa apakah tagihan untuk penghuni dan periode tersebut sudah tersedia.
  9. Jika belum tersedia, sistem membuat tagihan baru.
  10. Jika sudah tersedia, sistem tidak membuat tagihan duplikat.
  11. Sistem menampilkan tagihan pada daftar tagihan penghuni.
- **Alur alternatif dan pengecualian**:
  - A1 (flowchart SC-03): siklus sewa baru belum dimulai, sehingga penghuni dilewati.
  - A2 (BR-14, SC-03): pemeriksaan berjalan lebih dari sekali dalam satu periode, tetapi hanya satu tagihan yang terbentuk.
  - A3 (FR-33): penghuni yang sudah check-out tidak diproses.
  - Keputusan Q-04: tagihan periode P dibuat pada tanggal yang lebih awal di antara tanggal 1 bulan P dan (jatuh tempo P dikurangi `hari_sebelum`), secara idempoten.
  - Keputusan Q-01: tagihan pertama dibuat saat check-in; jika jatuh tempo bulan itu sudah lewat, tagihan pertama jatuh tempo pada hari check-in.
  - Keputusan D-02: tombol manual "Buat Tagihan" hanya ada di build debug.
- **Pascakondisi (turunan)**: setiap penghuni aktif punya tepat satu tagihan untuk setiap periode yang siklusnya sudah dimulai. Nominal tagihan sama dengan tarif sewa (flowchart SC-03).

### UC-09 Mencatat Pembayaran

- **Aktor**: Pemilik Kos
- **Referensi**: US-06, FR-09, FR-28, FR-30, FR-31; BR-05, BR-13. Skenario: SC-04, SC-05, SC-06, SC-07.
- **Fitur**: F-03
- **Layar**: 10 Catat Pembayaran `62:1117` dengan state 10b–10d; 11 Pembayaran Berhasil & Riwayat `62:1221` dengan state 11c–11d.
- **Relasi**: di-extend oleh UC-10.
- **Prakondisi (turunan)**: penghuni punya minimal satu tagihan yang belum lunas.
- **Alur utama (US-06)**:
  1. Pemilik membuka detail penghuni.
  2. Sistem menampilkan daftar tagihan penghuni.
  3. Pemilik memilih satu atau beberapa tagihan yang belum lunas.
  4. Sistem menampilkan nominal tagihan, total pembayaran sebelumnya, dan sisa tagihan.
  5. Pemilik memasukkan nominal pembayaran.
  6. Sistem memvalidasi nominal pembayaran agar tidak melebihi total sisa tagihan yang dipilih.
  7. Pemilik dapat mengambil foto bukti pembayaran (extend UC-10).
  8. Pemilik menekan tombol simpan.
  9. Sistem menyimpan pembayaran dan menghubungkannya dengan tagihan terkait.
  10. Jika pembayaran mencakup beberapa periode, sistem membagi nominal pembayaran menjadi catatan pembayaran untuk setiap tagihan.
  11. Sistem memperbarui status dan sisa tagihan.
  12. Sistem menampilkan riwayat pembayaran yang baru dicatat.
- **Alur alternatif dan pengecualian**:
  - E1 (BR-13, SC-07): nominal melebihi sisa tagihan, sehingga ditolak dengan pesan "nominal melebihi sisa tagihan". Tidak ada data yang tersimpan.
  - E2 (BR-13, SC-07): nominal 0 atau kosong, sehingga ditolak dengan pesan "nominal harus lebih dari nol". Tidak ada data yang tersimpan.
  - A1 (SC-05): pembayaran sebagian. Status tetap BELUM atau MENUNGGAK dengan sisa lebih dari 0.
  - A2 (BR-05, SC-06, keputusan Q-02): beberapa tagihan dipilih. Sistem menyimpan satu `Pembayaran` dengan satu `AlokasiPembayaran` per tagihan, dimulai dari periode tertua (flowchart SC-06).
  - A3 (SC-04, flowchart SC-04): pemilik mengisi metode pembayaran (tunai atau transfer).
  - Keputusan Q-03: tidak ada pembayaran di muka. Pembayaran hanya untuk tagihan yang sudah ada, dan nominal maksimal sama dengan total sisa tagihan yang dipilih.
- **Pascakondisi (turunan)**: pembayaran tersimpan dengan tanggal bayar, sedangkan status dan sisa tagihan terkait berubah sesuai BR-07.

### UC-10 Mengambil Foto Bukti Pembayaran

- **Aktor**: Pemilik Kos
- **Referensi**: FR-13, BR-10. Skenario: SC-04.
- **Fitur**: F-06
- **Layar**: field "Bukti Pembayaran (Opsional)" di 10 `62:1117`. Alur kamera belum ada desain.
- **Relasi**: «extend» UC-09.
- **Prakondisi (turunan)**: pemilik sedang mengisi formulir UC-09; izin kamera diberikan.
- **Alur utama (flowchart SC-04, PRD tidak punya user story khusus)**:
  1. Pemilik memilih mengambil foto bukti.
  2. Pemilik memotret bukti dengan kamera perangkat.
  3. Pemilik menekan simpan pada formulir pembayaran.
  4. Sistem menyimpan pembayaran beserta foto.
- **Alur alternatif dan pengecualian**:
  - A1 (BR-10): pemilik tidak mengambil foto, dan pembayaran tetap tersimpan.
  - E1 (turunan, Batasan 09 untuk kasus serupa): izin kamera ditolak, sehingga pemilik tetap bisa menyimpan tanpa foto.
- **Pascakondisi (turunan)**: foto tersimpan di penyimpanan perangkat (flowchart SC-13) dan path-nya tercatat di `foto_path`.

### UC-11 Melihat Riwayat dan Bukti Pembayaran

- **Aktor**: Pemilik Kos
- **Referensi**: US-09, FR-12, FR-14. Skenario: SC-04, SC-05, SC-06.
- **Fitur**: F-03 (riwayat), F-06 (foto).
- **Layar**: 06c Riwayat Dimas `62:4083`, 9 Detail Tagihan `62:1027`, 09e `62:11494`, 11 `62:1221` (thumbnail bukti tersembunyi).
- **Prakondisi (turunan)**: penghuni punya minimal satu pembayaran.
- **Alur utama (US-09)**:
  1. Pemilik membuka detail penghuni.
  2. Pemilik memilih salah satu riwayat pembayaran.
  3. Sistem menampilkan detail pembayaran.
  4. Sistem menampilkan foto bukti jika tersedia.
- **Alur alternatif dan pengecualian**:
  - A1 (turunan, BR-10): pembayaran tanpa foto, sehingga detail tampil tanpa foto.
  - A2 (SC-06, keputusan Q-02): pembayaran multi-periode adalah satu `Pembayaran` dengan beberapa alokasi, sehingga tampil sebagai satu transaksi.
  - A3 (US-05 langkah 11): penghuni yang sudah check-out tetap punya riwayat yang dapat dibuka.
  - E1 (turunan): berkas foto hilang dari penyimpanan. Penanganannya tidak diatur PRD.
- **Pascakondisi (turunan)**: tidak ada data yang berubah.

### UC-12 Menerima Pengingat Jatuh Tempo

- **Aktor**: Penjadwal Sistem, Pemilik Kos
- **Referensi**: US-08, FR-17, FR-18, BR-09; terkait FR-16. Skenario: SC-08, SC-13.
- **Fitur**: F-05, dengan F-08 untuk pengaturan pengingat.
- **Layar**: notifikasi belum ada desain. Pengaturan pengingat ada di 15a–15d; 15b menunjukkan notifikasi nonaktif. Lonceng di Beranda tidak dijelaskan PRD (`DESIGN.md` D-05, D-12).
- **Prakondisi**: pengingat aktif, jumlah hari dan jam notifikasi diatur (US-08 langkah 1–2); izin notifikasi diberikan (Batasan 09).
- **Alur utama (US-08)**:
  1. Pemilik mengaktifkan pengingat pada pengaturan.
  2. Pemilik mengatur jumlah hari pengingat sebelum jatuh tempo dan jam notifikasi.
  3. Sistem menjadwalkan pekerjaan pengingat harian.
  4. Sistem memeriksa status tagihan dan tanggal jatuh tempo setiap penghuni aktif.
  5. Sistem menampilkan satu notifikasi ringkasan untuk tagihan yang jatuh tempo dalam jumlah hari yang diatur atau sudah melewati jatuh tempo.
- **Alur alternatif dan pengecualian**:
  - A1 (flowchart SC-08): pengingat nonaktif, sehingga proses selesai tanpa notifikasi.
  - A2 (flowchart SC-08, SC-08): tidak ada tagihan yang memenuhi syarat, sehingga tidak ada notifikasi. Penghuni yang semua tagihannya lunas tidak muncul.
  - A3 (SC-08, SC-15): pemilik mengetuk notifikasi, lalu membuka daftar kamar atau halaman Tagihan.
  - Keputusan Q-09: pengingat mencakup semua tagihan belum lunas, termasuk milik penghuni yang sudah check-out (BR-09, flowchart SC-08). Kalimat "penghuni aktif" di US-08 tidak dipakai.
- **Pascakondisi (turunan)**: paling banyak satu notifikasi ringkasan per hari.

### UC-13 Melihat Rekap Pemasukan

- **Aktor**: Pemilik Kos
- **Referensi**: US-10, FR-19, FR-20, FR-21, FR-32; BR-11. Skenario: SC-11.
- **Fitur**: F-07
- **Layar**: 12 Laporan Pemasukan, state 12a `62:7845` sampai 12e `62:8485`.
- **Relasi**: di-extend oleh UC-14.
- **Prakondisi (turunan)**: tidak ada; rekap bulan tanpa pembayaran menampilkan total Rp0.
- **Alur utama (US-10)**:
  1. Pemilik membuka halaman rekap pemasukan.
  2. Sistem menampilkan pilihan bulan.
  3. Pemilik memilih bulan yang ingin diperiksa.
  4. Sistem mengambil data pembayaran yang tanggal bayarnya berada pada bulan tersebut.
  5. Sistem menghitung total pemasukan.
  6. Sistem menampilkan total pemasukan, rincian pembayaran, dan total sisa tagihan yang belum lunas secara terpisah.
  7. Pemilik dapat mengurutkan rincian berdasarkan nominal.
- **Alur alternatif dan pengecualian**:
  - A1 (SC-11, BR-11): pelunasan tunggakan bulan lalu dan pembayaran sebagian dihitung di bulan tanggal bayarnya.
  - A2 (SC-10): pembayaran dari kamar terarsip tetap terhitung.
  - A3 (flowchart SC-11): pemilik mengekspor ke CSV (extend UC-14).
  - Ambigu (turunan): "total sisa tagihan" dihitung untuk semua tagihan belum lunas sampai hari ini atau hanya untuk bulan terpilih? PRD tidak menyebutkan.
- **Pascakondisi (turunan)**: tidak ada data yang berubah.

### UC-14 Ekspor Rekap CSV

- **Aktor**: Pemilik Kos
- **Referensi**: FR-23; Batasan 10 (fitur opsional). Skenario: SC-11 (flowchart).
- **Fitur**: F-09
- **Layar**: tombol Ekspor CSV di 12 dan tombol "Ekspor Laporan (CSV)" di 15d. Bagian `62:14364` hanya berisi teks "INI STRETCH FEATURE".
- **Relasi**: «extend» UC-13.
- **Prakondisi (turunan)**: pemilik berada di halaman rekap dengan bulan terpilih.
- **Alur utama (flowchart SC-11, PRD tidak punya user story khusus)**:
  1. Pemilik memilih ekspor ke CSV.
  2. Sistem membuat berkas CSV.
- **Alur alternatif dan pengecualian**:
  - A1 (turunan): pemilik tidak memilih ekspor, dan proses rekap selesai.
  - Ambigu (turunan): isi kolom CSV, lokasi penyimpanan berkas, dan peran tombol ekspor di Pengaturan 15d tidak diatur PRD.
- **Pascakondisi (turunan)**: satu berkas CSV berisi rekap bulan terpilih.

### UC-15 Mengatur Aplikasi

- **Aktor**: Pemilik Kos
- **Referensi**: US-11, FR-15, FR-16, FR-22; BR-08; FR-37 (template pesan). Skenario: SC-12.
- **Fitur**: F-08
- **Layar**: 15a `62:8889`, 15b `62:9020`, 15c `62:9151`, 15d `62:9282`.
- **Prakondisi (turunan)**: tidak ada.
- **Alur utama (US-11)**:
  1. Pemilik membuka halaman pengaturan.
  2. Sistem menampilkan pengaturan yang tersedia.
  3. Pemilik mengubah tanggal jatuh tempo default (tanggal 1–28).
  4. Pemilik mengaktifkan atau menonaktifkan pengingat serta mengatur jumlah hari dan jam pengingat.
  5. Pemilik mengubah tema aplikasi.
  6. Pemilik menyimpan pengaturan.
  7. Sistem menyimpan preferensi secara lokal.
- **Alur alternatif dan pengecualian**:
  - E1 (SC-12, flowchart SC-12): tanggal di luar 1–28, sehingga sistem menampilkan pesan galat.
  - A1 (BR-08, SC-12): default baru hanya dipakai untuk check-in berikutnya. Penghuni dan tagihan lama tidak berubah.
  - A2 (FR-37): template pesan WhatsApp diubah di halaman pengaturan. Langkah ini tidak ada di US-11 dan tidak ada di desain (`DESIGN.md` D-04).
  - A3 (turunan): pengingat dinonaktifkan, sehingga jadwal pengingat dibatalkan.
- **Pascakondisi**: preferensi tersimpan di DataStore (flowchart SC-12).

### UC-16 Backup dan Restore Data

- **Aktor**: Pemilik Kos
- **Referensi**: FR-24. Skenario: SC-14.
- **Fitur**: F-10
- **Layar**: tombol "Cadangkan Data (JSON)" dan "Pulihkan Data (JSON)" di 15d `62:9282`. Isi bagian `62:14890` belum dibaca.
- **Prakondisi (turunan)**: untuk backup, ada data; untuk restore, ada berkas backup yang bisa diakses perangkat.
- **Alur utama (narasi dan flowchart SC-14, PRD tidak punya user story khusus)**:
  1. Pemilik memilih backup di HP lama.
  2. Sistem mengekspor seluruh data ke berkas JSON.
  3. Pemilik memindahkan berkas ke HP baru.
  4. Pemilik memasang KostKu dan memilih restore.
  5. Pemilik memilih berkas backup.
  6. Sistem memeriksa keabsahan berkas.
  7. Sistem meminta konfirmasi sebelum menimpa data.
  8. Sistem memulihkan seluruh data dan menampilkannya seperti di HP lama.
- **Alur alternatif dan pengecualian**:
  - E1 (flowchart SC-14): berkas tidak valid, sehingga sistem menampilkan pesan galat dan pemilik memilih berkas lain.
  - A1 (flowchart SC-14): pemilik tidak mengonfirmasi, dan data tidak berubah.
  - Ambigu (turunan): foto bukti (berkas di penyimpanan perangkat) ikut dicadangkan atau tidak? Pengaturan DataStore ikut atau tidak? PRD hanya menyebut "data kamar, penghuni, tagihan, dan pembayaran".
- **Pascakondisi (turunan)**: data di HP baru sama dengan isi berkas backup.

### UC-17 Mengirim Pengingat via WhatsApp

- **Aktor**: Pemilik Kos
- **Referensi**: US-13, FR-35 sampai FR-40, BR-16, BR-17. Skenario: SC-15.
- **Fitur**: F-12
- **Layar**: 8 Tagihan (chip "Akan Jatuh Tempo", "Menunggak"); 14a Pesan untuk Dimas `62:7593`, 14b Pesan untuk Andi `62:7650`, 14c Pesan untuk Budi `62:7707`. Layar 14d `62:7764` berada di luar PRD (`DESIGN.md` D-03). Bagian `62:14894` berisi teks "Belum Ada Desainnya karena ini fitur fungsional".
- **Relasi**: «extend» UC-07.
- **Prakondisi**: tagihan belum lunas dan nomor HP penghuni valid (BR-16).
- **Alur utama (US-13)**:
  1. Pemilik membuka halaman Tagihan atau mengetuk notifikasi pengingat.
  2. Sistem menampilkan tagihan yang akan jatuh tempo dan yang menunggak beserta sisa tagihan dan waktu terakhir diingatkan.
  3. Pemilik menekan tombol WhatsApp pada salah satu tagihan.
  4. Sistem menyusun pesan dari template sesuai status tagihan dan mengubah nomor HP penyewa ke format 62.
  5. Sistem membuka WhatsApp dengan nomor penyewa dan pesan yang sudah terisi.
  6. Pemilik memeriksa atau mengedit pesan, lalu menekan tombol kirim di WhatsApp.
  7. Sistem mencatat waktu terakhir diingatkan pada tagihan tersebut.
- **Alur alternatif dan pengecualian**:
  - A1 (US-13, FR-40): WhatsApp tidak terpasang, sehingga sistem menawarkan opsi menyalin pesan.
  - A2 (flowchart SC-15, SC-15): tagihan MENUNGGAK memakai template menunggak; selain itu memakai template sebelum jatuh tempo.
  - A3 (BR-16): penghuni yang sudah check-out tetapi masih menunggak tetap dapat diingatkan.
  - E1 (flowchart SC-15): nomor HP tidak valid, sehingga sistem menampilkan pesan "lengkapi nomor HP penghuni" (lihat §5, S-05; keputusan Q-11).
  - A4 (SC-15): setelah kembali ke aplikasi, tagihan menampilkan keterangan "Diingatkan hari ini".
- **Pascakondisi**: `terakhir_diingatkan` pada tagihan terisi waktu saat WhatsApp dibuka (BR-17). Aplikasi tidak mengirim pesan sendiri.

## 4. Relasi include dan extend

Kelima relasi di teks PRD cocok dengan diagram halaman 16 (Gambar 1), termasuk arah panahnya.

| No | Relasi (teks PRD) | Diagram hal. 16 | Keterangan PRD |
|---|---|---|---|
| R-1 | UC-05 Check-in Penghuni «include» UC-08 Membuat Tagihan Otomatis | Ada, panah putus-putus dari UC-05 ke UC-08 | Setiap check-in selalu membuat tagihan pertama |
| R-2 | UC-06 Check-out Penghuni «include» UC-07 Melihat Tagihan dan Tunggakan | Ada, panah lengkung dari UC-06 ke UC-07 | Sebelum check-out dikonfirmasi, sistem selalu menampilkan tagihan yang belum lunas |
| R-3 | UC-10 Mengambil Foto Bukti Pembayaran «extend» UC-09 Mencatat Pembayaran | Ada, panah dari UC-10 ke UC-09 | Foto hanya diambil jika dipilih; pembayaran tetap bisa disimpan tanpa foto |
| R-4 | UC-14 Ekspor Rekap CSV «extend» UC-13 Melihat Rekap Pemasukan | Ada, panah dari UC-14 ke UC-13 | Ekspor dijalankan dari halaman rekap |
| R-5 | UC-17 Mengirim Pengingat via WhatsApp «extend» UC-07 Melihat Tagihan dan Tunggakan | Ada, panah dari UC-17 ke UC-07 | Tombol WhatsApp muncul pada daftar tagihan |

## 5. Selisih

Perbedaan antara diagram (hal. 16 dan 20–34) dan teks PRD, atau antarbagian teks PRD. Dokumen ini tidak memilih mana yang benar.

| ID | Bagian | Diagram atau teks A | Teks B | Pertanyaan |
|---|---|---|---|---|
| S-01 | Asosiasi aktor UC-10, UC-14, UC-17 | Diagram hal. 16 tidak punya garis asosiasi dari Pemilik Kos ke UC-10, UC-14, dan UC-17. Ketiganya hanya terhubung lewat «extend» | Tabel Daftar Use Case menulis aktor "Pemilik Kos" untuk ketiganya | Apakah garis asosiasi perlu ditambahkan di diagram laporan, atau tabelnya cukup dibaca sebagai aktor tidak langsung? |
| S-02 | Pemicu UC-08 | Diagram hanya menghubungkan UC-08 ke Penjadwal Sistem | US-12 langkah 5 dan flowchart SC-03: pemeriksaan juga berjalan "saat aplikasi dibuka", yang dipicu pemilik membuka aplikasi | Apakah pemicu "aplikasi dibuka" tetap dianggap aktor Penjadwal Sistem? |
| S-03 | Cakupan pengingat UC-12 | Flowchart SC-08: "Ambil tagihan yang belum lunas", tanpa syarat penghuni aktif. BR-09 juga tidak menyebut penghuni aktif | US-08 langkah 4: "setiap penghuni aktif" | Diputuskan (Q-09): ikuti BR-09 dan flowchart SC-08 |
| S-04 | Urutan pencatatan waktu UC-17 | Flowchart SC-15 dan BR-17: waktu dicatat saat WhatsApp dibuka, sebelum pemilik menekan kirim | US-13: "Sistem mencatat waktu terakhir diingatkan" ditulis setelah langkah pemilik menekan kirim | Urutan langkah US-13 perlu disesuaikan atau tidak? Aplikasi tidak bisa mengetahui apakah pesan benar-benar dikirim |
| S-05 | Nomor HP tidak valid di UC-17 | Flowchart SC-15: tombol WhatsApp bisa ditekan, lalu sistem menampilkan "Pesan: lengkapi nomor HP penghuni" | BR-16: tombol WhatsApp hanya tersedia untuk penghuni dengan nomor HP valid | Diputuskan (Q-11, D-13): ikuti flowchart SC-15; BR-16 di PRD perlu diubah |
| S-06 | Judul flowchart | Gambar 4 "SC-03 Pembuatan tagihan bulanan otomatis" hanya menggambarkan pembuatan tagihan berkala | Tabel SC-03 "Check-in di tengah bulan dengan jatuh tempo khusus". Langkah mengganti jatuh tempo hanya ada di flowchart SC-02 | Perlukah flowchart SC-03 memuat check-in dengan jatuh tempo khusus? |

## 6. Keputusan tim

Semua pertanyaan di bawah sudah diputuskan tim. Rincian dan alasannya ada di `DECISIONS.md`.

| ID | Pertanyaan | Use case | Keputusan |
|---|---|---|---|
| Q-01 | Jatuh tempo tagihan pertama jika check-in setelah tanggal jatuh tempo bulan itu | UC-05, UC-08 | Jika jatuh tempo bulan itu sudah lewat, tagihan pertama jatuh tempo pada hari check-in. Tanpa prorata |
| Q-02 | `AlokasiPembayaran` vs `transaksi_id` | UC-09, UC-11 | Pakai `AlokasiPembayaran`; `transaksi_id` tidak dipakai |
| Q-03 | Pembayaran di muka untuk tagihan yang belum dibuat | UC-09 | Tidak boleh; dicatat sebagai pengembangan lanjutan |
| Q-04 | Waktu pembuatan tagihan periode berikutnya | UC-08 | Tanggal yang lebih awal di antara tanggal 1 bulan P dan (jatuh tempo P dikurangi `hari_sebelum`), idempoten |
| D-01, D-06 | Status "JATUH TEMPO" dan label "Tunggak" di desain vs tiga status BR-07 | UC-01, UC-07 | "Jatuh tempo" hanya penanda visual; enum tetap 3 nilai. Label "Menunggak" di semua layar |
| D-02 | Tombol manual "Buat Tagihan Januari 2027" vs UC-08 otomatis | UC-08 | Tombol hanya di build debug; pembuatan resmi oleh worker |
| D-03, D-13 | Tanda terima WhatsApp dan "Nomor belum tersedia" vs BR-16 | UC-17 | Tanda terima (14d) tidak dikerjakan di versi ini. Nomor tidak valid: sistem meminta pemilik melengkapi nomor |
| D-04 | Template pesan dan nama kos tidak ada di Pengaturan, padahal FR-37 meminta template dapat diubah | UC-15, UC-17 | Tambah bagian "Pesan WhatsApp" di Pengaturan |
| D-12 | Lonceng di Beranda tidak dijelaskan PRD | UC-12 | Pintasan ke Tagihan dengan filter "Akan jatuh tempo" dan "Menunggak"; badge = jumlah tagihan akan jatuh tempo ditambah yang menunggak |
| Q-09 | Apakah notifikasi pengingat mencakup tagihan milik penghuni yang sudah check-out? | UC-12 | Ya, semua tagihan belum lunas |
| Q-10 | Batas "Akan jatuh tempo" untuk filter FR-35 | UC-07, UC-17 | Sama dengan `hari_sebelum` (default H-3) |
| Q-11 | Tombol WhatsApp jika nomor HP tidak valid | UC-17 | Tombol tetap tampil untuk tagihan belum lunas; sistem meminta pemilik melengkapi nomor |
| Q-12 | Apakah perubahan tarif kamar mengubah `tarif_sewa` penghuni aktif dan tagihan berikutnya? | UC-03, UC-08 | Ya, untuk tagihan periode berikutnya; tagihan yang sudah dibuat tidak berubah |
