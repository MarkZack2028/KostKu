# User Scenario KostKu

Sumber: PRD bagian 9 (tabel User Scenario dan Penjelasan User Scenario) dan bagian 11 (Flowchart). Persona untuk semua skenario: **Bu Sari, pemilik Kos Melati dengan 20 kamar dan tarif Rp800.000 per bulan**.

Konvensi:
- Nama, kondisi awal, hasil yang diharapkan, dan referensi disalin dari tabel PRD. Langkah dirangkum dari narasi PRD.
- **(turunan)** menandai isi yang tidak tertulis di PRD, misalnya langkah pemeriksaan tambahan pada uji manual.
- Fitur pemilik mengikuti `FEATURE_ASSIGNMENT.md` §1. Nama anggota belum diisi karena papan klaim masih kosong.
- Layar desain mengikuti `DESIGN.md` §1.

## Ringkasan

| ID | Nama | Fitur | Referensi |
|---|---|---|---|
| SC-01 | Pendataan kamar pertama kali | F-01 | US-02, FR-02 |
| SC-02 | Check-in penghuni di awal bulan | F-02, F-11 | US-04, US-12, BR-02, FR-25 |
| SC-03 | Check-in di tengah bulan dengan jatuh tempo khusus | F-02, F-11 | US-04, US-12, BR-14, FR-26, FR-27 |
| SC-04 | Pembayaran penuh tepat waktu | F-03, F-06 | US-06, US-09, BR-10 |
| SC-05 | Pembayaran sebagian hingga menunggak | F-03, F-04 | US-06, US-07, BR-07, FR-29 |
| SC-06 | Pelunasan beberapa tagihan sekaligus | F-03 | US-06, BR-05, FR-31 |
| SC-07 | Input nominal yang tidak valid | F-03 | BR-13, FR-30 |
| SC-08 | Pengingat jatuh tempo dan penagihan | F-04, F-05 | US-07, US-08, BR-09, FR-18 |
| SC-09 | Check-out penghuni yang masih menunggak | F-02 | US-05, FR-33, FR-34 |
| SC-10 | Menghapus kamar | F-01 | US-03, BR-12, FR-04 |
| SC-11 | Melihat rekap pemasukan bulanan | F-07, F-09 | US-10, BR-11, FR-20, FR-32 |
| SC-12 | Mengubah tanggal jatuh tempo default | F-08 | US-11, BR-08, FR-15 |
| SC-13 | Menggunakan aplikasi tanpa internet | Semua fitur (tugas bersama) | BR-04, BR-15 |
| SC-14 | Backup dan restore saat ganti HP | F-10 | F-10, FR-24 |
| SC-15 | Mengingatkan penyewa via WhatsApp | F-12 | US-13, FR-35 sampai FR-40, BR-16, BR-17 |

## Skenario

### SC-01 Pendataan kamar pertama kali

- **Kondisi awal**: aplikasi baru dipasang dan belum ada data kamar.
- **Langkah**:
  1. Bu Sari membuka halaman daftar kamar dan menekan tombol tambah.
  2. Ia mengisi nomor kamar dan tarif bulanan satu per satu, dari Kamar 01 sampai Kamar 20.
  3. Setiap kamar baru langsung tampil di daftar dengan status KOSONG.
  4. Ia tidak sengaja mengetik Kamar 05 dua kali, dan sistem menolak data kedua.
- **Hasil yang diharapkan**: 20 kamar tersimpan dengan status KOSONG; nomor kamar yang sama ditolak.
- **Referensi**: US-02, FR-02; terkait BR-01, NFR-05.
- **Fitur**: F-01
- **Layar desain**: 2 Daftar Kamar `62:203`; 4 Tambah / Edit Kamar `62:498`. Layar 4 memuat petunjuk "Uji nomor duplikat", tetapi tampilan pesan galat belum terbaca.
- **Data uji**: Kamar 01 sampai Kamar 20, masing-masing Rp800.000; input duplikat Kamar 05.
- **Uji manual**:
  - [ ] Kamar 01–20 tersimpan, dan daftar menampilkan 20 kamar.
  - [ ] Setiap kamar baru berstatus KOSONG.
  - [ ] Input kedua Kamar 05 ditolak dengan pesan galat dan jumlah kamar tetap 20.
  - [ ] (turunan) Nomor atau tarif kosong ditolak (flowchart SC-01: "Data lengkap?").

### SC-02 Check-in penghuni di awal bulan

- **Kondisi awal**: Kamar 03 berstatus KOSONG; jatuh tempo default tanggal 5.
- **Langkah**:
  1. Pada 1 Januari 2027, Bu Sari membuka Kamar 03 dan memilih check-in.
  2. Ia mengisi nama, nomor HP, dan tanggal masuk Rina.
  3. Sistem mengisi jatuh tempo default tanggal 5, dan Bu Sari tidak mengubahnya.
  4. Bu Sari menyimpan data.
- **Hasil yang diharapkan**: Kamar 03 menjadi TERISI; tagihan 2027-01 sebesar Rp800.000 dengan jatuh tempo 5 Januari terbentuk otomatis.
- **Referensi**: US-04, US-12, BR-02, FR-25; terkait BR-06, BR-08, FR-06, FR-08.
- **Fitur**: F-02, F-11
- **Layar desain**: 03a Kamar 02 kosong `62:11936` (tombol "Check-in Penghuni"); 5 Check-in Penghuni `62:539`.
- **Data uji**: penghuni Rina, Kamar 03, tanggal masuk 1 Januari 2027, jatuh tempo 5 (default), tarif Rp800.000. Nomor HP Rina tidak disebut PRD (lihat Q-07).
- **Uji manual**:
  - [ ] Formulir check-in terisi otomatis dengan jatuh tempo 5.
  - [ ] Setelah simpan, Kamar 03 berstatus TERISI.
  - [ ] Tagihan periode 2027-01, nominal Rp800.000, jatuh tempo 5 Januari 2027 muncul tanpa dibuat manual.
  - [ ] (turunan, BR-02) Check-in tidak tersedia untuk kamar yang berstatus TERISI.

### SC-03 Check-in di tengah bulan dengan jatuh tempo khusus

- **Kondisi awal**: Kamar 07 berstatus KOSONG; penghuni masuk 15 Januari.
- **Langkah**:
  1. Dimas masuk ke Kamar 07 pada 15 Januari 2027.
  2. Saat check-in, Bu Sari mengganti jatuh tempo default (tanggal 5) menjadi tanggal 15 khusus untuk Dimas.
  3. Sistem membuat tagihan pertama periode 2027-01 dengan jatuh tempo 15 Januari.
  4. Ketika siklus Februari dimulai, sistem membuat tagihan periode 2027-02 secara otomatis, lewat pemeriksaan berkala WorkManager atau saat aplikasi dibuka.
  5. Pemeriksaan berjalan lebih dari sekali, tetapi hanya satu tagihan yang terbentuk untuk periode yang sama.
- **Hasil yang diharapkan**: jatuh tempo penghuni menjadi tanggal 15; tagihan bulan berikutnya dibuat otomatis tanpa duplikat.
- **Referensi**: US-04, US-12, BR-14, FR-26, FR-27; terkait BR-06, BR-08.
- **Fitur**: F-02, F-11
- **Layar desain**: 5 Check-in Penghuni `62:539` (field "Tanggal Jatuh Tempo (Tanggal 1–28)"). Pembuatan tagihan otomatis belum ada desain; desain hanya punya tombol manual di 8 dan state 08e `62:5302` (`DESIGN.md` D-02).
- **Data uji**: penghuni Dimas, Kamar 07, tanggal masuk 15 Januari 2027, jatuh tempo 15, tarif Rp800.000. Tagihan 2027-01 jatuh tempo 15 Januari 2027 dan 2027-02 jatuh tempo 15 Februari 2027.
- **Uji manual**:
  - [ ] Jatuh tempo Dimas tersimpan sebagai tanggal 15, sedangkan default pengaturan tetap 5.
  - [ ] Tagihan 2027-01 terbentuk dengan jatuh tempo 15 Januari 2027.
  - [ ] Setelah siklus Februari mulai, tagihan 2027-02 terbentuk saat aplikasi dibuka.
  - [ ] Tagihan 2027-02 juga terbentuk lewat WorkManager tanpa membuka aplikasi.
  - [ ] Pemeriksaan dua kali (buka aplikasi dan WorkManager) tetap menghasilkan satu tagihan 2027-02.

### SC-04 Pembayaran penuh tepat waktu

- **Kondisi awal**: tagihan 2027-02 milik Rina berstatus BELUM.
- **Langkah**:
  1. Pada 4 Februari 2027, Rina mentransfer Rp800.000 untuk tagihan Februari yang jatuh tempo tanggal 5.
  2. Bu Sari membuka detail Rina dan memilih tagihan 2027-02.
  3. Ia mengisi nominal Rp800.000 dengan metode transfer, lalu memotret bukti transfer.
  4. Ia menyimpan pembayaran.
  5. Foto bukti dapat dibuka kembali dari riwayat pembayaran Rina.
- **Hasil yang diharapkan**: tagihan menjadi LUNAS dengan sisa Rp0; foto bukti tersimpan.
- **Referensi**: US-06, US-09, BR-10; terkait FR-09, FR-10, FR-13, FR-14, FR-28.
- **Fitur**: F-03, F-06
- **Layar desain**: 10 Catat Pembayaran `62:1117`; 11 Pembayaran Berhasil & Riwayat `62:1221`; 09e Budi lunas `62:11494` sebagai contoh tampilan LUNAS. Alur kamera belum ada desain.
- **Data uji**: Rina, Kamar 03, tagihan 2027-02 Rp800.000 jatuh tempo 5 Februari 2027; pembayaran Rp800.000 tanggal 4 Februari 2027, metode transfer, dengan foto.
- **Uji manual**:
  - [ ] Status tagihan 2027-02 berubah dari BELUM menjadi LUNAS dengan sisa Rp0.
  - [ ] Foto bukti tampil saat riwayat pembayaran dibuka.
  - [ ] Pembayaran yang sama tanpa foto tetap bisa disimpan (BR-10).

### SC-05 Pembayaran sebagian hingga menunggak

- **Kondisi awal**: tagihan 2027-02 milik Dimas Rp800.000, jatuh tempo tanggal 15.
- **Langkah**:
  1. Pada 10 Februari, Dimas membayar Rp400.000, dan Bu Sari mencatatnya.
  2. Sistem menampilkan status BELUM dengan sisa Rp400.000 karena jatuh tempo belum lewat.
  3. Pada 16 Februari sisa belum dibayar, sehingga status berubah sendiri menjadi MENUNGGAK.
  4. Pada 20 Februari, Dimas membayar sisa Rp400.000, dan status menjadi LUNAS.
- **Hasil yang diharapkan**: sisa Rp400.000 tampil; status menjadi MENUNGGAK setelah jatuh tempo, lalu LUNAS setelah dilunasi.
- **Referensi**: US-06, US-07, BR-07, FR-29; terkait FR-11, FR-28.
- **Fitur**: F-03, F-04
- **Layar desain**: 10 Catat Pembayaran `62:1117`; 08g Budi membayar sebagian `62:5792`; 08c Menunggak `62:4812`; 08f Budi lunas `62:5547`.
- **Data uji**: Dimas, Kamar 07, tagihan 2027-02 Rp800.000 jatuh tempo 15 Februari 2027. Pembayaran 1: Rp400.000 tanggal 10 Februari 2027. Pembayaran 2: Rp400.000 tanggal 20 Februari 2027.
- **Uji manual**:
  - [ ] Pada 10 Februari setelah pembayaran 1: status BELUM, sisa Rp400.000.
  - [ ] (turunan, batas BR-07) Pada 15 Februari: status masih BELUM.
  - [ ] Pada 16 Februari tanpa pembayaran baru: status MENUNGGAK tanpa diubah manual.
  - [ ] Pada 20 Februari setelah pembayaran 2: status LUNAS, sisa Rp0.
  - [ ] Riwayat Dimas menunjukkan dua transaksi untuk tagihan yang sama.

### SC-06 Pelunasan beberapa tagihan sekaligus

- **Kondisi awal**: Andi memiliki tagihan Januari sampai Maret yang belum dibayar.
- **Langkah**:
  1. Andi di Kamar 12 belum membayar tagihan Januari, Februari, dan Maret 2027, masing-masing Rp800.000.
  2. Pada 10 Maret, ia melunasi ketiganya dengan uang Rp2.400.000.
  3. Bu Sari memilih ketiga tagihan dalam satu formulir pembayaran dan mengisi total nominalnya.
  4. Sistem membagi pembayaran menjadi tiga catatan Rp800.000 dengan `transaksi_id` yang sama, dimulai dari periode tertua.
- **Hasil yang diharapkan**: tiga catatan pembayaran dengan `transaksi_id` yang sama; ketiga tagihan LUNAS.
- **Referensi**: US-06, BR-05, FR-31.
- **Fitur**: F-03
- **Layar desain**: 10 Catat Pembayaran `62:1117` (state tersembunyi "Januari terpilih"); state 10b `62:6685`, 10c `62:6789`, 10d `62:6893` (nama state belum dicatat).
- **Data uji**: Andi, Kamar 12; tagihan 2027-01, 2027-02, 2027-03 masing-masing Rp800.000; pembayaran Rp2.400.000 tanggal 10 Maret 2027. Tanggal masuk dan jatuh tempo Andi tidak disebut PRD (Q-07).
- **Uji manual**:
  - [ ] Ketiga tagihan bisa dipilih dalam satu formulir, dan total sisa tampil Rp2.400.000.
  - [ ] Tersimpan tiga catatan pembayaran Rp800.000 dengan `transaksi_id` yang sama.
  - [ ] Ketiga tagihan berstatus LUNAS.
  - [ ] Riwayat menunjukkan ketiganya berasal dari satu transaksi.
  - [ ] (turunan, flowchart SC-06) Nominal Rp1.200.000 untuk tiga tagihan melunasi Januari dan menyisakan Rp400.000 di Februari.

### SC-07 Input nominal yang tidak valid

- **Kondisi awal**: sisa tagihan Tono Rp300.000.
- **Langkah**:
  1. Tagihan Maret milik Tono masih bersisa Rp300.000.
  2. Bu Sari salah mengetik Rp500.000, dan sistem menolak dengan pesan bahwa nominal melebihi sisa tagihan.
  3. Ia mengosongkan kolom nominal sehingga bernilai 0, dan sistem menolak karena nominal harus lebih besar dari nol.
  4. Selama input belum valid, tidak ada data yang tersimpan dan status tagihan tidak berubah.
- **Hasil yang diharapkan**: nominal Rp500.000 dan Rp0 ditolak dengan pesan galat; tidak ada data yang tersimpan.
- **Referensi**: BR-13, FR-30; terkait NFR-05.
- **Fitur**: F-03
- **Layar desain**: 10 Catat Pembayaran `62:1117`. State galat belum ada desain (`DESIGN.md` D-09).
- **Data uji**: Tono, tagihan 2027-03 dengan sisa Rp300.000; input Rp500.000 lalu Rp0. Kamar dan nominal awal tagihan Tono tidak disebut PRD (Q-07).
- **Uji manual**:
  - [ ] Input Rp500.000 ditolak dengan pesan "nominal melebihi sisa tagihan".
  - [ ] Input Rp0 atau kosong ditolak dengan pesan "nominal harus lebih dari nol".
  - [ ] Jumlah catatan pembayaran Tono tidak bertambah dan sisa tetap Rp300.000.
  - [ ] (turunan) Input Rp300.000 diterima dan tagihan menjadi LUNAS.

### SC-08 Pengingat jatuh tempo dan penagihan

- **Kondisi awal**: pengingat aktif, H-3, pukul 08.00.
- **Langkah**:
  1. Bu Sari mengaktifkan pengingat 3 hari sebelum jatuh tempo pada pukul 08.00.
  2. Pada 12 Februari pukul 08.00, ia menerima satu notifikasi ringkasan: tagihan Dimas akan jatuh tempo dalam 3 hari, tagihan Tono dan Andi menunggak (keputusan Q-06).
  3. Ia membuka daftar kamar, yang menampilkan badge status tagihan terburuk pada setiap kamar terisi.
  4. Ia membuka detail Tono, melihat tagihan yang menunggak beserta sisanya, lalu menagih Tono secara langsung.
- **Hasil yang diharapkan**: satu notifikasi ringkasan muncul; badge kamar menunjukkan status BELUM atau MENUNGGAK.
- **Referensi**: US-07, US-08, BR-09, FR-18; terkait FR-16, FR-17.
- **Fitur**: F-04, F-05
- **Layar desain**: notifikasi belum ada desain. Pengaturan 15a `62:8889` (H-3, 08:00); badge di 2 `62:203`; lonceng di Beranda 1 `62:5` (`DESIGN.md` D-12).
- **Data uji**: tanggal 12 Februari 2027 pukul 08.00; pengingat aktif, `hari_sebelum` = 3. Dimas: tagihan 2027-02 jatuh tempo 15 Februari, belum lunas. Tono: tagihan 2027-02 menunggak, jatuh tempo tanggal 5. Andi: tagihan 2027-01 dan 2027-02 menunggak, jatuh tempo tanggal 5 (SC-06, keputusan Q-06).
- **Uji manual**:
  - [ ] Tepat satu notifikasi muncul pada 12 Februari pukul 08.00.
  - [ ] Notifikasi memuat tagihan Dimas (jatuh tempo dalam 3 hari) serta tagihan Tono dan Andi (menunggak).
  - [ ] Penghuni yang semua tagihannya lunas tidak muncul. Status tagihan Januari Rina tidak disebut PRD (Q-07), jadi pastikan data seed-nya lunas sebelum memakai Rina sebagai contoh.
  - [ ] Badge kamar Dimas BELUM, badge kamar Tono dan Andi MENUNGGAK.
  - [ ] (turunan, flowchart SC-08) Dengan pengingat nonaktif, tidak ada notifikasi.

### SC-09 Check-out penghuni yang masih menunggak

- **Kondisi awal**: Rina keluar saat tagihan Maret belum dibayar.
- **Langkah**:
  1. Rina keluar dari Kamar 03 pada 20 Maret 2027, sementara tagihan Maret Rp800.000 belum dibayar.
  2. Bu Sari menekan tombol check-out, dan sistem menampilkan ringkasan tagihan yang belum lunas beserta sisanya.
  3. Bu Sari mengisi tanggal keluar dan mengonfirmasi.
  4. Status Rina menjadi tidak aktif, Kamar 03 kembali KOSONG, dan sistem tidak membuat tagihan April.
  5. Tagihan Maret tetap tersimpan di riwayat Rina dan masih bisa dibayar.
- **Hasil yang diharapkan**: kamar menjadi KOSONG; tagihan Maret tetap tersimpan; tidak ada tagihan baru.
- **Referensi**: US-05, FR-33, FR-34; terkait BR-03, BR-04, FR-07.
- **Fitur**: F-02
- **Layar desain**: 3 Detail Kamar `62:382`; 7 Check-out Penghuni `62:720` (bagian peringatan tagihan belum lunas); 07a `62:4198` (tanpa sisa).
- **Data uji**: Rina, Kamar 03, tanggal keluar 20 Maret 2027; tagihan 2027-03 Rp800.000 belum dibayar (jatuh tempo 5 Maret 2027, berstatus MENUNGGAK).
- **Uji manual**:
  - [ ] Sebelum konfirmasi, ringkasan menampilkan tagihan 2027-03 dengan sisa Rp800.000.
  - [ ] Setelah konfirmasi, Rina tidak aktif dengan tanggal keluar 20 Maret 2027 dan Kamar 03 KOSONG.
  - [ ] Setelah siklus April mulai, tidak ada tagihan 2027-04 untuk Rina.
  - [ ] Tagihan 2027-03 masih tampil di riwayat Rina dan pembayarannya bisa dicatat.
  - [ ] (turunan, flowchart SC-09) Membatalkan konfirmasi tidak mengubah apa pun.

### SC-10 Menghapus kamar

- **Kondisi awal**: Kamar 07 sedang terisi; Kamar 20 kosong tetapi memiliki riwayat.
- **Langkah**:
  1. Bu Sari mencoba menghapus Kamar 07 yang masih ditempati Dimas, dan sistem menolak dengan pesan bahwa kamar masih memiliki penghuni aktif.
  2. Ia menghapus Kamar 20 yang akan dijadikan gudang. Kamar 20 kosong tetapi pernah dihuni dan punya riwayat tagihan, sehingga sistem mengarsipkannya.
  3. Kamar 20 tidak lagi tampil di daftar kamar aktif. Riwayat penghuni dan pembayarannya tetap tersimpan dan terhitung di rekap bulan sebelumnya.
- **Hasil yang diharapkan**: penghapusan Kamar 07 ditolak; Kamar 20 diarsipkan dan riwayatnya tetap ada.
- **Referensi**: US-03, BR-12, FR-04.
- **Fitur**: F-01
- **Layar desain**: 3 Detail Kamar `62:382` (tombol "Hapus atau arsipkan kamar"). Dialog konfirmasi dan pesan penolakan belum ada desain.
- **Data uji**: Kamar 07 dengan penghuni aktif Dimas; Kamar 20 kosong dengan riwayat penghuni dan tagihan. Penghuni lama Kamar 20 tidak disebut PRD (Q-07). (turunan) Kamar tanpa riwayat untuk uji hapus permanen.
- **Uji manual**:
  - [ ] Hapus Kamar 07 ditolak dengan pesan kamar masih berpenghuni, dan data tidak berubah.
  - [ ] Hapus Kamar 20 membuat kamar terarsip dan hilang dari daftar aktif.
  - [ ] Pembayaran lama Kamar 20 tetap terhitung di rekap bulan terkait.
  - [ ] (turunan, flowchart SC-10) Kamar tanpa riwayat terhapus permanen.

### SC-11 Melihat rekap pemasukan bulanan

- **Kondisi awal**: ada beberapa pembayaran pada Februari, termasuk pelunasan tunggakan Januari.
- **Langkah**:
  1. Pada awal Maret, Bu Sari membuka halaman rekap pemasukan dan memilih Februari 2027.
  2. Pada Februari tercatat pembayaran Tono Rp800.000 pada 2 Februari (melunasi tunggakan Januari), Rina Rp800.000 pada 4 Februari, serta Dimas Rp400.000 pada 10 Februari dan Rp400.000 pada 20 Februari.
  3. Sistem menghitung total pemasukan Februari Rp2.400.000 berdasarkan tanggal bayar.
  4. Total sisa tagihan yang belum lunas ditampilkan terpisah.
  5. Rincian pembayaran dapat diurutkan berdasarkan nominal.
- **Hasil yang diharapkan**: total pemasukan dihitung berdasarkan tanggal bayar; total sisa tagihan tampil terpisah.
- **Referensi**: US-10, BR-11, FR-20, FR-32; terkait FR-19, FR-21, FR-23 (flowchart).
- **Fitur**: F-07, dengan F-09 untuk ekspor CSV di flowchart.
- **Layar desain**: 12 Laporan Pemasukan, state 12a `62:7845` sampai 12e `62:8485` (Total Pemasukan Diterima, Total Sisa Tagihan, Total Transaksi, grafik 6 bulan, tombol "Urutkan Nominal", tombol Ekspor CSV).
- **Data uji**: bulan Februari 2027. Pembayaran: Tono Rp800.000 (2 Februari 2027, untuk tagihan 2027-01), Rina Rp800.000 (4 Februari 2027), Dimas Rp400.000 (10 Februari 2027), Dimas Rp400.000 (20 Februari 2027). Total yang diharapkan Rp2.400.000. Pembayaran Andi Rp2.400.000 tanggal 10 Maret 2027 tidak boleh masuk rekap Februari.
- **Uji manual**:
  - [ ] Rekap Februari 2027 menampilkan total Rp2.400.000.
  - [ ] Pembayaran Tono untuk tagihan Januari ikut terhitung di Februari.
  - [ ] Pembayaran Andi 10 Maret tidak masuk rekap Februari.
  - [ ] Total sisa tagihan tampil terpisah dari total pemasukan.
  - [ ] Urutan rincian berubah sesuai nominal.
  - [ ] (turunan, flowchart SC-11) Ekspor menghasilkan berkas CSV.

### SC-12 Mengubah tanggal jatuh tempo default

- **Kondisi awal**: default tanggal 5 dan sudah ada penghuni aktif.
- **Langkah**:
  1. Mulai April 2027, Bu Sari ingin penghuni baru membayar setiap tanggal 10.
  2. Ia membuka pengaturan dan mengubah jatuh tempo default dari 5 menjadi 10.
  3. Penghuni baru yang check-in ke Kamar 03 setelah itu otomatis mendapat jatuh tempo 10.
  4. Penghuni lama tidak terpengaruh: Dimas tetap tanggal 15, Tono tetap tanggal 5, dan tagihan yang sudah dibuat tidak berubah.
  5. Pengaturan hanya menerima tanggal 1 sampai 28.
- **Hasil yang diharapkan**: hanya penghuni baru yang memakai default baru; penghuni lama dan tagihan lama tidak berubah.
- **Referensi**: US-11, BR-08, FR-15.
- **Fitur**: F-08
- **Layar desain**: 15a `62:8889`; 15c Jadwal alternatif `62:9151` (contoh jatuh tempo 12); 5 Check-in `62:539` (keterangan "Tanggal jatuh tempo bawaan (tanggal 10) dapat diubah khusus untuk penghuni ini").
- **Data uji**: default lama 5, default baru 10 (April 2027). Penghuni baru di Kamar 03 (nama tidak disebut PRD). Dimas jatuh tempo 15, Tono jatuh tempo 5. (turunan) Input tidak valid: 0 dan 29.
- **Uji manual**:
  - [ ] Default tersimpan menjadi 10 setelah aplikasi ditutup dan dibuka lagi.
  - [ ] Check-in baru di Kamar 03 terisi otomatis jatuh tempo 10.
  - [ ] Jatuh tempo Dimas tetap 15 dan Tono tetap 5.
  - [ ] Tagihan lama tidak berubah tanggal jatuh temponya.
  - [ ] Input 0 dan 29 ditolak dengan pesan galat.

### SC-13 Menggunakan aplikasi tanpa internet

- **Kondisi awal**: perangkat tidak terhubung ke internet.
- **Langkah**:
  1. Kos Bu Sari berada di area dengan sinyal yang sering hilang.
  2. Tanpa koneksi, ia menambah kamar, mencatat check-in, mencatat pembayaran beserta foto bukti, dan melihat rekap.
  3. Semua data langsung tersimpan di database lokal.
  4. Pengingat tetap muncul karena dijadwalkan oleh sistem Android di perangkat.
- **Hasil yang diharapkan**: seluruh fitur utama tetap berjalan dan data tersimpan di perangkat.
- **Referensi**: Batasan 04, BR-15 (PRD menulis "BR-04"; keputusan Q-08); terkait NFR-03.
- **Fitur**: semua fitur (tugas bersama).
- **Layar desain**: tidak ada layar khusus. Pengaturan 15b menulis "Semua pengaturan tersimpan secara lokal di perangkat".
- **Data uji**: mode pesawat aktif; satu kamar baru (turunan: Kamar 21), satu check-in, satu pembayaran dengan foto, rekap bulan berjalan.
- **Uji manual**:
  - [ ] Dengan mode pesawat, tambah kamar, check-in, catat pembayaran dengan foto, dan lihat rekap berhasil.
  - [ ] Data tetap ada setelah aplikasi ditutup paksa dan dibuka lagi.
  - [ ] Notifikasi pengingat tetap muncul pada jam yang diatur tanpa internet.

### SC-14 Backup dan restore saat ganti HP

- **Kondisi awal**: pemilik kos akan berpindah ke HP baru.
- **Langkah**:
  1. Di HP lama, Bu Sari membuat backup, sehingga data kamar, penghuni, tagihan, dan pembayaran tersimpan dalam satu berkas JSON.
  2. Ia memindahkan berkas ke HP baru.
  3. Di HP baru ia memasang KostKu, memilih restore, dan memilih berkas tadi.
  4. Sistem meminta konfirmasi sebelum memulihkan data, lalu menampilkan seluruh data seperti di HP lama.
- **Hasil yang diharapkan**: seluruh data dari HP lama tampil kembali di HP baru.
- **Referensi**: F-10, FR-24.
- **Fitur**: F-10
- **Layar desain**: tombol "Cadangkan Data (JSON)" dan "Pulihkan Data (JSON)" di 15d `62:9282`. Isi bagian `62:14890` belum dibaca.
- **Data uji**: seluruh data demo (lihat bagian Data demo); (turunan) satu berkas JSON rusak untuk uji "Berkas valid?".
- **Uji manual**:
  - [ ] Backup menghasilkan satu berkas JSON.
  - [ ] Restore di perangkat atau emulator kedua meminta konfirmasi sebelum menimpa data.
  - [ ] Setelah restore, jumlah kamar, penghuni, tagihan, dan pembayaran sama dengan perangkat asal.
  - [ ] (turunan, flowchart SC-14) Berkas rusak ditolak dengan pesan galat dan data tidak berubah.

### SC-15 Mengingatkan penyewa via WhatsApp

- **Kondisi awal**: tagihan Februari milik Dimas Rp800.000 jatuh tempo 15 Februari dan belum dibayar.
- **Langkah**:
  1. Pada 12 Februari 2027, Bu Sari mengetuk notifikasi ringkasan dan membuka halaman Tagihan.
  2. Tagihan Februari Dimas Rp800.000 muncul di filter "Akan jatuh tempo" karena jatuh tempo tanggal 15.
  3. Bu Sari menekan tombol WhatsApp. KostKu membuka WhatsApp ke nomor Dimas (0812 diubah menjadi 62812) dengan pesan berisi nama, kamar, periode, sisa tagihan, dan tanggal jatuh tempo.
  4. Bu Sari membaca pesan dan menekan tombol kirim sendiri.
  5. Saat kembali ke KostKu, tagihan Dimas menampilkan keterangan "Diingatkan hari ini".
  6. Untuk tagihan Tono yang sudah menunggak, pesan disusun dengan template tagihan yang sudah melewati jatuh tempo.
- **Hasil yang diharapkan**: WhatsApp terbuka dengan pesan pengingat terisi; pemilik mengirim pesan; waktu terakhir diingatkan tercatat.
- **Referensi**: US-13, FR-35 sampai FR-40, BR-16, BR-17.
- **Fitur**: F-12
- **Layar desain**: 8 Tagihan `62:782` (chip "Akan Jatuh Tempo", "Menunggak"); 14a Pesan untuk Dimas `62:7593`; 14b `62:7650` ("Nomor belum tersedia"). Keterangan "Diingatkan hari ini" belum terlihat di desain.
- **Data uji**: tanggal 12 Februari 2027; Dimas, Kamar 07, tagihan 2027-02 Rp800.000 jatuh tempo 15 Februari 2027; nomor HP berawalan 0812 menjadi 62812 (nomor lengkap tidak disebut PRD). Tono dengan tagihan MENUNGGAK.
- **Uji manual**:
  - [ ] Filter "Akan jatuh tempo" menampilkan tagihan Dimas, dan filter "Menunggak" menampilkan tagihan Tono.
  - [ ] Tombol WhatsApp membuka WhatsApp dengan nomor berawalan 62812.
  - [ ] Pesan Dimas memuat nama, kamar, periode, sisa tagihan, dan tanggal jatuh tempo.
  - [ ] Pesan Tono memakai template menunggak.
  - [ ] Setelah kembali ke aplikasi, tagihan Dimas menampilkan "Diingatkan hari ini".
  - [ ] Aplikasi tidak mengirim pesan sendiri (BR-17).
  - [ ] Pada perangkat tanpa WhatsApp, aplikasi menawarkan opsi salin pesan (FR-40).
  - [ ] Tombol WhatsApp tidak muncul untuk tagihan LUNAS (BR-16).

## Data demo (seed)

Seed mengikuti skenario PRD (keputusan Q-05). Nilai yang tidak disebut PRD ditetapkan tim (keputusan Q-07). Semua nomor HP fiktif.

**Pemilik dan kos**: Bu Sari, Kos Melati, 20 kamar (Kamar 01 sampai Kamar 20), semua bertarif Rp800.000 per bulan. Jatuh tempo default tanggal 5, diubah menjadi 10 mulai April 2027 (SC-12).

| Tokoh | Kamar | Tanggal masuk | Jatuh tempo | Nomor HP | Tagihan dan pembayaran | Skenario |
|---|---|---|---|---|---|---|
| Rina | Kamar 03 | 1 Januari 2027 | Tanggal 5 | 081200000103 | 2027-01 Rp800.000 dibayar penuh 3 Januari 2027. 2027-02 dibayar Rp800.000 tanggal 4 Februari 2027, transfer, dengan foto. 2027-03 Rp800.000 belum dibayar. Check-out 20 Maret 2027; tidak ada tagihan April | SC-02, SC-04, SC-09, SC-11 |
| Dimas | Kamar 07 | 15 Januari 2027 | Tanggal 15 | 081200000107 | 2027-01 dibayar penuh 15 Januari 2027. 2027-02 Rp800.000: Rp400.000 tanggal 10 Februari dan Rp400.000 tanggal 20 Februari 2027 | SC-03, SC-05, SC-08, SC-10, SC-11, SC-12, SC-15 |
| Andi | Kamar 12 | 1 Januari 2027 | Tanggal 5 | 081200000112 | 2027-01, 2027-02, 2027-03 masing-masing Rp800.000 belum dibayar sampai 10 Maret 2027, lalu dilunasi Rp2.400.000 tanggal 10 Maret 2027 dalam satu transaksi | SC-06, SC-08 |
| Tono | Kamar 05 | 1 Desember 2026 | Tanggal 5 | 081200000105 | 2026-12 dibayar tepat waktu. 2027-01 dibayar Rp800.000 tanggal 2 Februari 2027. 2027-02 belum dibayar per 12 Februari 2027. 2027-03 dibayar Rp500.000 sehingga sisa Rp300.000 | SC-07, SC-08, SC-11, SC-12, SC-15 |
| Yoga (penghuni lama) | Kamar 20 | 1 Juni 2026 | Tidak ditetapkan | Tidak ditetapkan | Keluar 30 November 2026. Semua tagihan lunas | SC-10 |
| Penghuni baru | Kamar 03 | Setelah April 2027 (tanggal tidak disebut) | Tanggal 10 (default baru) | Tidak ditetapkan | Tidak disebut PRD | SC-12 |

Kejadian tambahan: Kamar 05 diinput dua kali dan input kedua ditolak (SC-01).

**Pemeriksaan SC-11**: pemasukan Februari 2027 tetap Rp2.400.000, yaitu Tono Rp800.000 (2 Februari) + Rina Rp800.000 (4 Februari) + Dimas Rp400.000 (10 Februari) + Rp400.000 (20 Februari). Pembayaran Januari Rina dan Dimas jatuh di bulan Januari, jadi tidak ikut terhitung.

**Data contoh di desain Figma berbeda** (dari `DESIGN.md` §1) dan tidak dipakai untuk seed: Rina di Kamar 01, Dimas di Kamar 03, Andi di Kamar 04, Budi di Kamar 07, Nadia Putri di Kamar 02, Kamar 03 dengan tarif contoh Rp850.000, dan periode sekitar Desember 2026.

## Selisih

| ID | Bagian | Diagram atau teks A | Teks B | Pertanyaan |
|---|---|---|---|---|
| S-07 | Judul SC-07 | Flowchart (Gambar 8) dan judul penjelasan: "Validasi nominal pembayaran" | Tabel: "Input nominal yang tidak valid" | Nama mana yang dipakai di laporan dan tes? |
| S-08 | Judul SC-10 | Flowchart (Gambar 11) dan judul penjelasan: "Menghapus atau mengarsipkan kamar" | Tabel: "Menghapus kamar" | Sama seperti S-07 |
| S-09 | Urutan pemeriksaan SC-07 | Flowchart memeriksa "Nominal > 0?" lebih dulu, lalu "tidak melebihi sisa" | Narasi menguji Rp500.000 (melebihi sisa) lebih dulu, lalu Rp0 | Urutan ini tidak bertentangan karena kedua input ditolak. Dicatat agar pesan galat untuk input yang melanggar keduanya disepakati |

Selisih S-01 sampai S-06 tercatat di `USE_CASES.md` §5, termasuk S-06 (judul flowchart SC-03).

## Perlu dikonfirmasi

| ID | Pertanyaan | Skenario |
|---|---|---|
| Q-05 (baru) | Data seed mengikuti PRD (Rina Kamar 03, Dimas Kamar 07, Andi Kamar 12, Tono, tahun 2027) atau desain Figma (Rina Kamar 01, Dimas Kamar 03, Andi Kamar 04, Budi Kamar 07, Nadia Kamar 02, akhir 2026)? Pilihan ini menentukan isi preview Compose, data demo, dan tangkapan layar laporan | Semua |
| Q-06 (baru) | SC-08 menyebut notifikasi 12 Februari 2027 hanya berisi Dimas dan Tono. Menurut SC-06, tagihan Januari dan Februari Andi belum dibayar sampai 10 Maret, sehingga tagihan Januari Andi sudah MENUNGGAK pada 12 Februari dan memenuhi BR-09. Apakah Andi seharusnya ikut di notifikasi, atau seed SC-08 tidak memuat data SC-06? | SC-06, SC-08 |
| Q-07 (baru) | Data yang tidak disebut PRD: kamar, tanggal masuk, dan nominal tagihan Tono; tanggal masuk dan jatuh tempo Andi; pembayaran Januari Rina dan Dimas; asal sisa Rp300.000 tagihan Maret Tono; penghuni lama Kamar 20; nomor HP lengkap. Siapa yang menentukan nilainya untuk seed? | SC-06, SC-07, SC-08, SC-10, SC-15 |
| Q-08 (baru) | SC-13 merujuk "BR-04" (Riwayat Penghuni), padahal isinya tentang penggunaan tanpa internet. Apakah yang dimaksud Batasan 04 ("Aplikasi tidak membutuhkan koneksi internet untuk menjalankan fitur utama")? | SC-13 |
| Q-01 | Check-in setelah tanggal jatuh tempo | SC-02, SC-03 |
| Q-02 | `AlokasiPembayaran` vs `transaksi_id` | SC-06 |
| Q-04 | Waktu pembuatan tagihan periode berikutnya ("ketika siklus Februari dimulai") | SC-03 |
| Q-09, Q-10, Q-11 | Lihat `USE_CASES.md` §6 | SC-08, SC-15 |
| D-02 | Tombol manual vs tagihan otomatis | SC-03 |
| D-09 | State galat nominal belum ada di desain | SC-07 |
| D-12 | Lonceng Beranda | SC-08 |
| D-13 | "Nomor belum tersedia" di layar 14 | SC-15 |
