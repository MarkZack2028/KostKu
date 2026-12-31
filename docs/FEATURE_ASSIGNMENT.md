# Pembagian Fitur

Setiap anggota memilih 2–3 fitur untuk diimplementasikan sendiri. Ada 12 fitur (F-01 sampai F-12) dan 5 anggota, sehingga pembagian 3-3-2-2-2 atau 3-3-3-2-1 cukup.

**Anggota**: Dzakki Naufal Hanif, Niko Aditya Alansyah, Anjalin Aida Faza, Annisa Ramadhani, Aulia Fakhirah Hendraini.

## 1. Daftar fitur dan keterkaitannya

| ID | Fitur | Prioritas | User story | FR | Aturan bisnis | Skenario | Bergantung pada |
|---|---|---|---|---|---|---|---|
| F-01 | Manajemen kamar | Must | US-01, 02, 03 | FR-01–05, FR-08 | BR-01, BR-12 | SC-01, SC-10 | Fondasi |
| F-02 | Manajemen penghuni (check-in/out) | Must | US-04, 05 | FR-06, 07, 08, 33, 34 | BR-02, 03, 04, 08 | SC-02, 03, 09 | F-01, F-08, F-11 |
| F-03 | Pencatatan pembayaran | Must | US-06 | FR-09, 10, 12, 28, 30, 31 | BR-05, BR-13 | SC-04, 06, 07 | F-11, F-04 |
| F-04 | Pemantauan tunggakan (status dan sisa tagihan) | Must | US-07 | FR-11, FR-29 | BR-07 | SC-05, 08 | Fondasi (data tagihan dan pembayaran) |
| F-05 | Pengingat jatuh tempo (notifikasi harian) | Should | US-08 | FR-16, 17, 18 | BR-09 | SC-08, 13 | F-04, F-08 |
| F-06 | Foto bukti pembayaran | Should | US-09 | FR-13, 14 | BR-10 | SC-04 | F-03 |
| F-07 | Rekap pemasukan bulanan | Must | US-10 | FR-19, 20, 21, 32 | BR-11 | SC-11 | F-03 |
| F-08 | Pengaturan aplikasi | Should | US-11 | FR-15, 16, 22 | BR-08 | SC-12 | Fondasi |
| F-09 | Ekspor rekap CSV | Could | (UC-14) | FR-23 | | SC-11 | F-07 |
| F-10 | Backup dan restore JSON | Should | (UC-16) | FR-24 | | SC-14 | Semua entitas data |
| F-11 | Pembuatan tagihan otomatis | Must | US-12 | FR-25, 26, 27 | BR-06, BR-14 | SC-02, 03 | F-02 |
| F-12 | Pengingat via WhatsApp | Should | US-13 | FR-35–40 | BR-16, BR-17 | SC-15 | F-04 |

Keterkaitan penting: daftar kamar (F-01) menampilkan badge status tagihan terburuk dari F-04 (US-07). Check-in (F-02) selalu memicu pembuatan tagihan pertama dari F-11 (relasi «include» di use case diagram).

## 2. Milestone 0: Fondasi (kerjakan lebih dulu, agar fitur lain bisa paralel)

Sebelum anggota mengerjakan fitur masing-masing, satu orang (atau bersama-sama) menyiapkan:

1. Proyek Android (Compose, Material 3, Kotlin) di repositori ini, dengan `minSdk` yang disepakati.
2. Tema (`KostKuTheme`), `KostKuNavHost` dan `Screen` (sealed) dengan rute kosong untuk setiap fitur.
3. `KostDatabase` dengan **semua entity dan DAO** dari ERD, serta **semua interface repository** dan model domain. Dengan begitu setiap orang tahu kontrak data dan tidak saling menunggu.
4. `BaseViewModel`, `FakeKamarRepository`, dan fake repository lain agar fitur bisa dikembangkan dan dites tanpa menunggu fitur lain.
5. Keputusan untuk pertanyaan terbuka Q-01 sampai Q-04 di `docs/ARCHITECTURE.md`.

Setelah fondasi di-merge ke `main`, semua anggota membuat branch fiturnya dari `main`.

## 3. Usulan paket fitur

Usulan ini mengelompokkan fitur yang saling terkait agar mengurangi konflik. Tim bebas menukar. Isi kolom "Pemilik" dengan nama anggota.

| Paket | Fitur | Beban | Topik mandatory yang dominan | Pemilik |
|---|---|---|---|---|
| A | F-01, F-02, F-11 | Besar (inti data) | Room CRUD, LazyColumn, navigasi dengan argumen, repository, WorkManager (tagihan otomatis) | |
| B | F-03, F-04, F-06 | Besar (inti keuangan) | Form dan validasi, `HitungStatusTagihan`, kamera + permission, unit test | |
| C | F-05, F-08, F-12 | Sedang | DataStore, notifikasi + WorkManager + permission, Intent WhatsApp, `PhoneNumberFormatter` | |
| D | F-07, F-09 | Ringan | `sortedBy`/`groupBy`/`sumOf`, month picker, ekspor berkas | |
| E | Fondasi (Milestone 0) + F-10 | Sedang | Struktur proyek, tema, NavHost, coroutines + dispatcher, JSON, Storage Access Framework | |

Paket E memegang fondasi karena fitur lain bergantung padanya, jadi pekerjaannya harus selesai paling awal. Paket A dan B berat, sehingga sebaiknya diberikan ke anggota yang sudah paling nyaman dengan Room dan Compose.

### Pembagian yang disepakati

Tim memakai pembagian berikut sebagai pengganti usulan paket di atas. Fondasi (M0) dikerjakan oleh Niko Aditya Alansyah.

| Anggota | Fitur |
|---|---|
| Niko Aditya Alansyah | F-01, F-02, F-12 |
| Dzakki Naufal Hanif | F-03, F-04, F-11 |
| Anjalin Aida Faza | F-05, F-10 |
| Annisa Ramadhani | F-06, F-09 |
| Aulia Fakhirah Hendraini | F-07, F-08 |

### Layar di luar PRD (keputusan D-05)

Layar berikut ada di desain Figma tetapi bukan fitur F-01 sampai F-12. Keputusan D-05 (`docs/DECISIONS.md`) memasukkannya ke irisan kerja berikut.

| Layar | Irisan | Pemilik | Bergantung pada | Catatan |
|---|---|---|---|---|
| Beranda (layar 1, frame `62:5`) | Irisan 1 (Beranda + Kamar) | Niko Aditya Alansyah | Data F-04 (tagihan menunggak dan jatuh tempo), F-03 (pembayaran terbaru), F-01 dan F-02 (jumlah kamar dan penghuni), F-08 (`hari_sebelum`) | Mengikuti D-12 untuk badge lonceng |
| Pencarian kamar (layar 2/02c) | Irisan 1 (Beranda + Kamar) | Niko Aditya Alansyah | F-01 | |
| Lonceng notifikasi (pintasan ke Tagihan dengan filter "Akan jatuh tempo" dan "Menunggak") | Irisan 4 | belum dicatat | F-04 | Tombolnya ada di Beranda |
| Grafik batang 6 bulan (layar 12) | tidak dikerjakan di versi ini | - | F-07 | |
| Denah kamar di tab Kamar (tidak ada di Figma) | Usulan T-08 | Niko Aditya Alansyah | F-01, F-04 | [DENAH-kamar.md](features/DENAH-kamar.md) |

### Ketergantungan antaranggota dan urutan kerja

Semua anggota bisa mulai paralel setelah fondasi di-merge, karena interface repository dan fake repository sudah tersedia. Fitur yang bergantung pada fitur milik anggota lain memakai fake atau interface dulu, lalu disambungkan setelah fitur asalnya di-merge.

| Fitur | Pemilik | Bergantung pada fitur anggota lain | Yang perlu disepakati lebih dulu |
|---|---|---|---|
| F-01 | Niko | F-04 (Dzakki) | Cara F-01 mengambil status tagihan terburuk per kamar untuk badge |
| F-02 | Niko | F-11 (Dzakki), F-08 (Aulia) | Fungsi pembuatan tagihan pertama saat check-in; kunci pengaturan yang dibaca saat check-in |
| F-03 | Dzakki | (fitur sendiri: F-11, F-04) | |
| F-05 | Anjalin | F-04 (Dzakki), F-08 (Aulia) | Fungsi daftar tagihan jatuh tempo; kunci pengaturan jam dan hari pengingat |
| F-06 | Annisa | F-03 (Dzakki) | Tempat menyimpan path foto pada `Pembayaran` |
| F-07 | Aulia | F-03 (Dzakki) | Query total pembayaran per bulan |
| F-09 | Annisa | F-07 (Aulia) | Bentuk data rekap yang diekspor |
| F-10 | Anjalin | Semua entitas data | Tidak ada, cukup memakai `KostDatabase` dari fondasi |
| F-12 | Niko | F-04 (Dzakki) | Fungsi daftar tagihan yang belum lunas |

Urutan yang disarankan agar tidak saling menunggu:

1. **Dzakki** mendahulukan F-04 dan F-11, karena dipakai oleh F-01, F-02, F-05, dan F-12.
2. **Aulia** mendahulukan F-08, karena dipakai oleh F-02 dan F-05. F-07 menyusul setelah F-03.
3. **Niko** mengerjakan F-01, lalu F-02, lalu F-12.
4. **Anjalin** bisa langsung mengerjakan F-10, lalu F-05.
5. **Annisa** mengerjakan F-06 setelah F-03 siap, lalu F-09 setelah F-07 siap. Sambil menunggu, bagian UI dan izin kamera di F-06 bisa dikerjakan lebih dulu.

Jika sebuah fitur perlu mengubah interface repository atau `KostDatabase`, kabari anggota lain lebih dulu (lihat `docs/WORKFLOW.md`, bagian 4).

## 4. Tugas bersama (bukan milik satu orang)

Topik ini tidak ada pemilik tunggal, tetapi nilainya terhitung untuk seluruh tim:

- **Aksesibilitas dan konsistensi UI** (baris 9): semua layar memakai badge status yang sama (warna + teks), `contentDescription`, ukuran sentuh minimum.
- **Animasi dan polish** (baris 21): minimal satu animasi bermakna per fitur, mis. transisi badge atau `AnimatedVisibility`.
- **Unit test**: setiap pemilik fitur menulis minimal satu tes untuk logika fiturnya.
- **Laporan**: Tabel 3, Tabel 4, dan Class Diagram (Section 7.6) disusun dari `docs/mandatory-requirements/README.md` (diisi lewat `/laporan-requirement`) dan `docs/ARCHITECTURE.md`, yang diisi bertahap oleh setiap pemilik fitur.

## 5. Papan klaim fitur

Isi nama dan perbarui status. Status: `Belum` → `Dikerjakan` → `Selesai` (setelah memenuhi Definition of Done di `docs/WORKFLOW.md`).

| Fitur | Pemilik | Branch | Status | Dokumentasi |
|---|---|---|---|---|
| Fondasi (M0) | Niko Aditya Alansyah | `feature/M0-fondasi` | Selesai | [M0-fondasi.md](features/M0-fondasi.md) |
| F-01 | Niko Aditya Alansyah | `feature/F-01-kamar` | Selesai | [F-01-manajemen-kamar.md](features/F-01-manajemen-kamar.md) |
| F-02 | Niko Aditya Alansyah | `feature/F-02-penghuni` | Dikerjakan | [F-02-manajemen-penghuni.md](features/F-02-manajemen-penghuni.md) |
| F-03 | Dzakki Naufal Hanif | `feature/F-03-pembayaran` | Selesai | [F-03-pencatatan-pembayaran.md](features/F-03-pencatatan-pembayaran.md) |
| F-04 | Dzakki Naufal Hanif | `feature/F-04-tunggakan` | Selesai | [F-04-pemantauan-tunggakan.md](features/F-04-pemantauan-tunggakan.md) |
| F-05 | Anjalin Aida Faza | `feature/F-05-pengingat` | Selesai | [F-05-pengingat-jatuh-tempo.md](features/F-05-pengingat-jatuh-tempo.md) |
| F-06 | Annisa Ramadhani | `feature/F-06-foto-bukti` | Belum | |
| F-07 | Aulia Fakhirah Hendraini | `feature/F-07-rekap` | Belum | |
| F-08 | Aulia Fakhirah Hendraini | `feature/F-08-pengaturan` | Belum | |
| F-09 | Annisa Ramadhani | `feature/F-09-ekspor-csv` | Belum | |
| F-10 | Anjalin Aida Faza | `feature/F-10-backup-restore` | Selesai | [F-10-backup-restore.md](features/F-10-backup-restore.md) |
| F-11 | Dzakki Naufal Hanif | `feature/F-11-tagihan-otomatis` | Selesai | [F-11-pembuatan-tagihan-otomatis.md](features/F-11-pembuatan-tagihan-otomatis.md) |
| F-12 | Niko Aditya Alansyah | `feature/F-12-whatsapp` | Belum | |
