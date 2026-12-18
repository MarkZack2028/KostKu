# Desain UI KostKu (ringkasan dari Figma)

> **Pembaruan 18 Desember 2026:** token (warna terang dan gelap, tipografi, radius, border, bayangan) dan teks layer "Text" untuk layar 1, 8, 5, dan 15d sudah terbaca; lihat §2 dan §3. Layar lain masih dibaca satu per satu saat dikerjakan.
>
> **Status sebelumnya: DRAF TIDAK LENGKAP.** Pembacaan Figma terhenti karena kuota Figma MCP paket Starter habis (14 Desember 2026). Yang terbaca lewat konektor hanya **struktur layer** (`get_metadata`) dari 5 dari 7 bagian. Data bagian Pemantauan Tunggakan, Laporan Pemasukan, dan bagian yang hampir kosong berasal dari pembacaan terpisah yang sudah diverifikasi tim. Belum ada screenshot, `get_variable_defs`, maupun `get_design_context` yang berhasil, jadi **warna, font, radius, dan isi teks yang bernama "Text" belum diketahui**. Semua yang belum terbaca ditandai _belum terbaca_. Tidak ada yang ditebak dari gambar.

- File Figma: key `OSTy927Tg8e2cGyUh87oI4`, halaman "Duplikat" (node `62:4`).
- Sumber data dokumen ini: nama layer, ukuran, dan posisi dari `get_metadata`. Pada file ini, nama layer teks sering sama dengan isi teksnya (mis. `Nomor Kamar *`), tetapi banyak juga yang hanya bernama `Text`. Isi layer bernama `Text` belum diketahui.

| Bagian | Node | Terbaca? |
|---|---|---|
| Manajemen Kamar | `62:11002` | Ya (struktur) |
| Manajemen Penghuni | `62:11003` | Ya (struktur) |
| Pencatatan Pembayaran | `62:11249` | Ya (struktur) |
| Pemantauan Tunggakan | `62:12096` | Ya (pembacaan terpisah): 15 frame state dari layar 8–11 |
| Pengingat Jatuh Tempo | `62:12711` | Ya (struktur) |
| Rekap Pemasukan | `62:13326` | Ya (pembacaan terpisah): layar 12 "Laporan Pemasukan" |
| Pengaturan Aplikasi | `62:13556` | Ya (struktur) |
| Rekap Ekspor CSV | `62:14364` | Hampir kosong: hanya teks "INI STRETCH FEATURE" |
| Backup & Restore | `62:14890` | Isi belum dibaca |
| Pembuatan Tagihan Otomatis | `62:14892` | Kosong |
| Pengingat WhatsApp | `62:14894` | Hanya teks "Belum Ada Desainnya karena ini fitur fungsional" |

## 1. Daftar layar

Semua frame layar berukuran **390 × 884**.

| No | Nama di Figma | Node | Tujuan (dari nama layer) | Fitur PRD | State/variasi |
|---|---|---|---|---|---|
| 1 | 1. Beranda (Dashboard) | `62:5` | Ringkasan: section "Ringkasan Keuangan Bulan Ini" (Rp12.000.000, Rp2.400.000), "Ringkasan Kamar dan Penghuni", "Aksi Cepat", "Perlu Perhatian" (link Overdue dan Approaching Due Date), "Aktivitas Terbaru", link lonceng "Buka pusat pengingat (3 notifikasi)" | Tidak ada fitur khusus (lihat §7). Menampilkan data F-04, F-07 | Tidak ada variasi |
| 2 | 2. Daftar Kamar | `62:203` | Daftar kamar dengan pencarian ("Cari kamar atau penghuni") dan grup chip filter status kamar | F-01 (FR-01–05), badge dari F-04 | `02a` Filter Terisi `62:1728` (chip "Semua (20)", "Terisi (15)"), `02b` Filter Kosong `62:1907` ("Kosong (5)"), `02c` Pencarian Dimas `62:2086` (chip "Dimas • Kamar 03 (ketuk untuk hapus)") |
| 3 | 3. Detail Kamar | `62:382` | Info kamar, info penghuni, status tagihan berjalan, riwayat pembayaran, aksi check-out / check-in, edit, hapus atau arsipkan | F-01, F-02, F-04 | `03a` Kamar 02 kosong `62:11936` (badge "KOSONG", tombol "Check-in Penghuni"), `03e` Kamar 01 terisi `62:11703` (Rina, status "LUNAS", sisa Rp0), `03f` Kamar 04 terisi `62:11819` (Andi, status "BELUM"). Varian 03b–03d tidak ditemukan |
| 4 | 4. Tambah / Edit Kamar | `62:498` | Form: Nomor Kamar *, Tarif Bulanan (Rp) *, Catatan (Opsional) | F-01 | `04c` Edit tarif kamar `62:12053` (catatan "Tarif contoh baru berlaku untuk periode berikutnya."). Varian 04a–04b tidak ditemukan |
| 5 | 5. Check-in Penghuni | `62:539` | Form: Nama Penghuni *, Nomor HP / WhatsApp *, Tanggal Masuk *, Tarif Bulanan (Rp) *, Tanggal Jatuh Tempo (Tanggal 1–28) * | F-02, F-08 (jatuh tempo bawaan) | Tidak ada variasi |
| 6 | 6. Detail Penghuni | `62:605` | Tab: Informasi Penghuni, Tagihan, Riwayat; tombol aksi | F-02, F-04 | `06a` Nadia Putri `62:3853` (tab info), `06b` Tagihan Dimas `62:3968` (tab tagihan), `06c` Riwayat Dimas `62:4083` (tab riwayat) |
| 7 | 7. Check-out Penghuni | `62:720` | Ringkasan penghuni, Tanggal Check-out *, peringatan tagihan belum lunas, catatan "Setelah check-out, kamar menjadi kosong. Tagihan yang belum lunas tetap tersimpan." | F-02 | `07a` Check-out Nadia `62:4198` (tanpa peringatan; "Tidak ada sisa tagihan.") |
| 8 | 8. Tagihan Penghuni | `62:782` | Kartu ringkasan, 5 chip filter status tagihan, tombol "Buat Tagihan Januari 2027", daftar kartu tagihan | F-04, F-11 (lihat §7) | Kartu contoh: Dimas (Menunggak), Budi (Menunggak, bayar sebagian), Andi (Belum / akan jatuh tempo), Rina (Lunas). Elemen tersembunyi: kartu "Tagihan Januari • Budi" (BELUM) dan pesan "Tagihan Januari untuk Budi berhasil dibuat." State di bagian `62:12096`: `08a` Akan jatuh tempo `62:4322`, `08b` Belum bayar `62:4567`, `08c` Menunggak `62:4812`, `08d` Lunas `62:5057`, `08e` Tagihan Januari dibuat `62:5302`, `08f` Budi lunas `62:5547`, `08g` Budi membayar sebagian `62:5792` |
| 9 | 9. Detail Tagihan | `62:1027` | Ringkasan tagihan, "Riwayat Pembayaran Tagihan Ini", aksi | F-03, F-04 | `09e` Budi lunas `62:11494` (LUNAS, sisa Rp0, "Transfer / Tunai • Pelunasan", link "Lihat Laporan Pemasukan"). State kosong: "Belum ada pembayaran untuk tagihan ini." State di bagian `62:12096`: `09a` `62:6037`, `09b` `62:6127`, `09c` `62:6217` (nama state belum dicatat) |
| 10 | 10. Catat Pembayaran | `62:1117` | Pilih Periode Tagihan, Jumlah Pembayaran (Rp) *, Tanggal Pembayaran *, metode (fieldset, ada state "Tunai terpilih"), Bukti Pembayaran (Opsional) | F-03, F-06 | Elemen tersembunyi "Januari terpilih" (pilih lebih dari satu periode). Hint: "Ketuk jumlah untuk mencoba cicilan Rp200.000, atau bayar penuh." State di bagian `62:12096`: `10b` `62:6685`, `10c` `62:6789`, `10d` `62:6893` (nama state belum dicatat) |
| 11 | 11. Pembayaran Berhasil & Riwayat | `62:1221` | Kartu konfirmasi "Pembayaran Berhasil Dicatat", thumbnail bukti (tersembunyi), daftar riwayat transaksi, link "Lihat Tagihan & Riwayat" | F-03, F-06 | State di bagian `62:12096`: `11c` `62:7265`, `11d` `62:7347` (nama state belum dicatat) |
| 12 | Laporan Pemasukan (tab Laporan; tidak ada frame induk "12." yang dicatat) | bagian `62:13326` | Pilih bulan dan tahun, tombol Ekspor CSV, kartu Total Pemasukan Diterima (dihitung dari tanggal transaksi), Total Sisa Tagihan, Total Transaksi, grafik batang 6 bulan, Rincian Transaksi dengan tombol "Urutkan Nominal" | F-07 (BR-11), F-09 (tombol Ekspor CSV) | `12a` `62:7845`, `12b` `62:8003`, `12c` `62:8161`, `12d` `62:8319`, `12e` `62:8485` (nama state belum dicatat) |
| 13 | Tidak ditemukan | — | Lihat §7, D-07 | — | — |
| 14 | (tidak ada frame induk "14." di bagian `62:12711`) | — | Pratinjau pesan WhatsApp | F-12 | `14a` Pesan untuk Dimas `62:7593` (nomor 0812-3456-7890), `14b` Pesan untuk Andi `62:7650` ("Nomor belum tersedia"), `14c` Pesan untuk Budi, Januari `62:7707`, `14d` Tanda terima Rina `62:7764` (judul "Tanda Terima WhatsApp") |
| 15 | (tidak ada frame induk "15." di bagian `62:13556`) | — | Pengaturan | F-08, plus tombol F-09 dan F-10 | `15a` Pengaturan tersimpan `62:8889`, `15b` Notifikasi nonaktif `62:9020`, `15c` Jadwal alternatif `62:9151` (jatuh tempo 12, H-5, jam 09:00), `15d` Pratinjau mode gelap `62:9282` |

Detail layar 14 (dari layer bernama): ringkasan penerima (nama • kamar, nomor HP, periode, sisa, jatuh tempo), kotak "Pratinjau Pesan Pengingat" dengan teks terisi, misalnya _"Halo Dimas, sisa tagihan kos Kamar 03 untuk Desember 2026 adalah Rp800.000. Jatuh tempo: 01 Desember 2026. Terima kasih."_, keterangan _"Buka WhatsApp untuk meninjau pesan dan memilih penerima. Tidak ada pesan yang dikirim otomatis."_, satu link (teks belum terbaca) dan tombol "Cara Salin Pesan". Pada 14d labelnya "Pratinjau Tanda Terima" dengan pesan _"Halo Rina, pembayaran kos Kamar 01 untuk Desember 2026 sebesar Rp800.000 sudah diterima. Terima kasih."_

Detail layar 15 (dari 15d): A. Pengaturan Tagihan (Jatuh Tempo Bawaan (1–28), Aktifkan Pengingat Tagihan, Hari Sebelum Jatuh Tempo, Jam Notifikasi dengan format 08:00 AM), B. Tampilan (Mode Terang / Mode Gelap), C. Manajemen Data Lokal (Cadangkan Data (JSON), Pulihkan Data (JSON), Ekspor Laporan (CSV)), D. Informasi Aplikasi (Nama Aplikasi KostKu, Versi 1.0.0, deskripsi menyebut "pemilik Kos Melati"), tombol simpan (mis. "Simpan · Mode Gelap"), pesan umpan balik.

## 2. Token desain

> Nilai di bagian ini dibaca dari `get_design_context` frame `62:5` (Beranda), `62:782` (Tagihan), `62:539` (Check-in), dan `62:9282` (15d, gelap) di file salinan `3dI28vy8UEugWzlU4uVGmW`. File ini tidak memakai Figma Variables, jadi nilainya hex langsung. Implementasi: `ui/theme/Color.kt`, `Type.kt`, `Shape.kt`, `Dimens.kt`.

### Warna terang

| Token Figma | Hex | Dipakai untuk | Token kode |
|---|---|---|---|
| Latar layar | `#F7F8F5` | background, header | `LightBackground` |
| Permukaan | `#FFFFFF` | kartu, input, navigasi | `LightSurface` |
| Primer | `#176B50` | tombol utama, chip terpilih, tab aktif, link, kartu pemasukan | `LightPrimary` |
| Wadah primer | `#DCECE2` | tombol sekunder, kotak ikon, pil "Offline" | `LightPrimaryContainer` |
| Teks utama | `#202923` | judul, isi | `LightOnSurface` |
| Teks sekunder | `#56615B` | keterangan, label nonaktif | `LightOnSurfaceVariant` |
| Garis | `#D3DBD5` | border input dan chip (alfa penuh) | `LightOutline` |
| Border kartu | `#D3DBD5` alfa 50% (`#80`) | kartu | `KostKuColors.borderKartu` |
| Garis header | `#D3DBD5` alfa 40% (`#66`) | garis bawah header, pemisah dalam kartu | `KostKuColors.borderHeader` |
| Garis navigasi | `#D3DBD5` alfa 60% (`#99`) | garis atas navigasi bawah, border tombol bulat | `KostKuColors.borderNavigasi` |
| Menunggak | `#8C211E` / `#FBE5E4` | teks / latar badge, angka sisa | `menunggak` / `menunggakContainer` |
| Jatuh tempo | `#7A4B08` / `#FDF1DC` | teks / latar badge "JATUH TEMPO" | `jatuhTempo` / `jatuhTempoContainer` |
| Belum | `#7A4B08` / `#FAEFDA` | teks / latar badge "BELUM" (latar beda sedikit dari jatuh tempo) | `jatuhTempo` / `belumContainer` |
| Lunas | `#115C38` / `#DDF3E8` | teks / latar badge, angka dibayar | `lunas` / `lunasContainer` |
| Badge notifikasi | `#D9534F`, teks `#171717` | angka di lonceng (teksnya gelap, bukan putih) | `notifBadge` / `onNotifBadge` |
| Bayangan | `0 1px 1px` hitam 5% (`#0000000D`) | semua kartu | `KostKuColors.bayangan`, `Dimens.ElevasiKartu` |

Warna hasil ukur dari screenshot Beranda cocok dengan nilai ini, kecuali dua hal: outline `#E9EDE9` adalah hasil campuran `#D3DBD5` alfa 50% di atas putih, jadi nilai Figma yang dipakai; dan teks badge notifikasi `#171717` tidak ada di daftar ukur.

### Warna gelap (hanya dari 15d)

> Sampai F-08 menyediakan pilihan tema, aplikasi selalu tampil terang (`KostKuTheme(darkTheme = false)`). Skema gelap di `Theme.kt` belum dipakai di layar mana pun.

| Token | Hex | Dipakai untuk | Token kode |
|---|---|---|---|
| Latar layar | `#15231D` | background, header, latar tombol data | `DarkBackground` |
| Permukaan | `#1D2D26` | kartu, input, navigasi | `DarkSurface` |
| Teks | `#D8E9E1` | semua teks (tidak ada tingkat sekunder di 15d) | `DarkOnSurface` |
| Garis | `#304138` | border input; alfa 50% kartu, 40% header, 60% navigasi | `DarkOutline` |
| Primer | `#176B50` | tombol terpilih, tombol simpan, centang | `DarkPrimary` |
| Tombol tidak terpilih | `#304138` | "Mode Terang" saat gelap aktif | `DarkPrimaryContainer` |

**Belum terbaca untuk gelap:** warna badge status, teks sekunder, dan warna tab nonaktif (15d tidak memuat badge, dan semua label navigasi berwarna `#D8E9E1`; tab aktif hanya dibedakan ikon yang lebih tebal). Sementara `DarkKostKuColors` memakai warna status terang. Perlu frame gelap lain yang memuat badge.

### Tipografi

Dua keluarga, keduanya OFL dan variabel, ada di `res/font`: **Wix Madefor Display** (judul dan angka) dan **Instrument Sans** (lainnya). Ukuran dalam sp (frame 390 lebar = dp).

| Gaya | Font | Ukuran / baris | Bobot | Letter spacing | Contoh | Token kode |
|---|---|---|---|---|---|---|
| Judul layar tab | Wix Madefor | 24 / 30 | Bold | −0.3 | "Tagihan Penghuni" | `headlineMedium` |
| Judul layar dengan tombol kembali | Wix Madefor | 20 / 26 | Bold | −0.2 | "Check-in Penghuni" | `headlineSmall` |
| Angka besar | Wix Madefor | 18 / 24 | SemiBold | −0.1 | "Rp12.000.000", "20" | `titleLarge` |
| Angka sedang | Wix Madefor | 16 / 22 | SemiBold | 0 | "15", "11" (kartu ringkasan Tagihan) | `KostKuTextStyles.AngkaSedang` |
| Judul section, nilai uang | Instrument Sans | 16 / 22 | SemiBold | 0 | "Aksi Cepat", "Rp800.000" | `titleMedium` |
| Judul kartu | Instrument Sans | 14 / 20 | SemiBold | 0 | "Dimas • Kamar 03" (Beranda) | `titleSmall` |
| Teks isi, isi input | Instrument Sans | 14 / 20 | Regular | 0 | "Nadia Putri" | `bodyMedium` |
| Keterangan | Instrument Sans | 12 / 16 | Regular | 0.1 | "Jatuh tempo: 01 Desember 2026" | `bodySmall` |
| Tombol utama | Instrument Sans | 14 / 20 | SemiBold | 0.1 | "Simpan & Check-in" | `labelLarge` |
| Label, badge, chip, tab, tombol kecil | Instrument Sans | 12 / 16 | SemiBold | 0.2 | "MENUNGGAK", "Catat Bayar", "Beranda" | `labelMedium` |

Catatan: judul kartu di layar Tagihan memakai 16/22 SemiBold (`titleMedium`), bukan 14/20 seperti di Beranda. Variasi bobot font variabel hanya berlaku di API 26 ke atas; di API 24–25 semua bobot tampil Regular (minSdk proyek 24).

### Radius

| Elemen | Radius | Token kode |
|---|---|---|
| Kartu, kartu ringkasan Beranda, kartu aksi cepat | 16 | `KostKuShape.Kartu` |
| Input, tombol utama, tombol footer kartu, kartu ringkasan Tagihan, kotak ikon 40 | 12 | `KostKuShape.Kontrol` |
| Badge status, chip, tombol bulat (kembali 40, lonceng 44), ikon bulat 36, pil "Offline", badge notifikasi | penuh (9999) | `KostKuShape.Pil` |

### Border

Tebal 1 (`Dimens.TebalBorder`). Input dan chip nonaktif memakai `#D3DBD5` alfa penuh; kartu alfa 50%. Padding dalam kartu 17 di desain (border 1 + padding 16).
| Ukuran layar | 390 × 884; area gulir 390 × 819; bottom navigation 65 (garis atas 1 + isi 64) |
| Margin horizontal layar | 16 (konten di x=16, lebar 358) |
| Jarak antar-section/kartu | 16 (mis. layar 14: section di y=16, 198, 416) |
| Padding dalam kartu | 17 (kemungkinan border 1 + padding 16; border belum dikonfirmasi) |
| Jarak label ke input | 4 (label tinggi 16, input mulai y=20) |
| Jarak antar-tombol bertumpuk | 8 |
| Jarak antar-chip | 8 (horizontal dan vertikal) |
| Tinggi input | 46 |
| Tinggi tombol | 44 (tombol aksi layar 14) |
| Tombol kembali di header | 40 × 40, ikon 20 |
| Bentuk kartu dan tombol | Lihat tabel Radius dan Border di atas |
| Tinggi input (terukur dari screenshot 62:539) | 46 (padding 13 + isi 20); tombol "Simpan & Check-in" 44 (padding 12 + isi 20); tombol footer kartu 32 (padding 8 + isi 16 + 8) |
| Tema gelap (15d) | Lihat tabel Warna gelap di atas |

## 3. Komponen berulang

| Komponen | Yang terbaca | Belum terbaca |
|---|---|---|
| Bottom navigation (`Navigasi utama`) | 5 tab sama lebar, 78 × 64: **Beranda, Kamar, Tagihan, Laporan, Pengaturan**. Ikon 22 × 22 di atas label (12/16 SemiBold), jarak ikon ke label 4. Latar permukaan, garis atas 1 (`borderNavigasi`). Tab aktif: ikon dan label `#176B50`; nonaktif: `#56615B`. Tidak ada indikator pil. Di gelap semua label `#D8E9E1`. Ada di layar 1, 2, 2a–2c, 8, 15a–15d | Indikator tab aktif di gelap |
| Header layar tab | Latar `#F7F8F5`, padding 16 (bawah 13), garis bawah 1. Judul 24/30 Wix Bold. Beranda: pil "Offline • Kos Melati" (ikon 14, wadah primer, teks 12/16) di atas sapaan "Selamat Pagi, Bu Sari", lonceng bulat 44 di kanan dengan badge angka (tinggi 20, geser −4/−4) | |
| Header layar bertombol kembali | Tombol bulat 40 (putih, border `borderNavigasi`, ikon 20), jarak 12, judul 20/26 + subjudul 12/16 ("Kamar 02 • Kosong") | |
| Tombol utama | Latar primer, radius 12, padding 20 × 12, ikon 20 + teks 14/20 SemiBold putih, jarak 8 ("Simpan & Check-in") | |
| Tombol footer kartu tagihan | Dua tombol sama lebar, radius 12, padding 12 × 8, jarak 8: sekunder (wadah primer, ikon 16, teks `#202923`) "Pengingat WA" dan utama (primer, teks putih) "Catat Bayar". Tagihan lunas: satu tombol sekunder "Kirim Tanda Terima WA" (lihat D-03) | |
| Kartu ringkasan Tagihan | 4 kartu sama lebar, radius 12, padding 8, jarak 8: Total (putih, border), Lunas (hijau), Belum (kuning), Tunggak (merah). Label 12/16 SemiBold, angka 16/22 Wix SemiBold, rata tengah | |
| Chip filter | Tinggi 24: terpilih latar primer teks putih padding 12 × 4; tidak terpilih putih, border `#D3DBD5`, teks `#56615B`, padding 13 × 5. Jarak 8 horizontal, 6 vertikal. Bentuk pil | |
| Input teks | Label 12/16 SemiBold di atas, jarak 4; kotak putih, border `#D3DBD5`, radius 12, padding 13, isi 14/20 `#202923`. Keterangan bawah 12/16 `#56615B`. Jarak antar-field 16 | State error dan fokus |
| Pengaturan: baris label + input kecil | Teks 14/20 di kiri, input lebar 80 (padding 9 × 5, isi rata tengah) di kanan; centang 18 berlatar primer; "Jam Notifikasi" tampil "08:00 AM" (lihat D-10). Tombol data (Cadangkan, Pulihkan, Ekspor): radius 12, padding 12 × 8, teks 12/16 SemiBold kiri, ikon 20 kanan; latar `#15231D` di gelap | Latar tombol data di terang |

Teks layer bernama `Text` yang terbaca dari `get_design_context`:

- **Beranda (`62:5`):** "Offline • Kos Melati"; "Selamat Pagi, Bu Sari"; badge lonceng "2"; "Pemasukan Bulan Ini" (dua baris), "Rp12.000.000"; "Total Tunggakan", "Rp2.400.000"; "Total Kamar" 20, "Kamar Terisi" 15, "Kamar Kosong" 5, "Penghuni Aktif" 15; aksi cepat "Tambah Kamar", "Check-in Penghuni", "Catat Pembayaran", "Lihat Tagihan"; "Perlu Perhatian" + "Lihat Semua"; "Dimas • Kamar 03 / Jatuh tempo: 01 Desember 2026 / MENUNGGAK / Tagihan Menunggak / Rp800.000"; "Andi • Kamar 04 / Jatuh tempo: 10 Desember 2026 / JATUH TEMPO / Tagihan Akan Jatuh Tempo / Rp800.000"; "Aktivitas Pembayaran Terbaru" + "Riwayat"; "Rina • Kamar 01 / 05 Desember 2026 • Transfer / +Rp800.000"; "Siti • Kamar 05 / 04 Desember 2026 • Tunai / +Rp850.000".
- **Tagihan (`62:782`):** "Tagihan Penghuni", "Riwayat Bayar"; kartu ringkasan "Total 15", "Lunas 11", "Belum 2", "Tunggak 2"; chip "Semua, Akan Jatuh Tempo, Belum Bayar, Menunggak, Lunas"; "Buat Tagihan Januari 2027" (teks link, bukan tombol); kartu Dimas (Kamar 03, tempo 01 Des, MENUNGGAK, Rp800.000 / Rp0 / Rp800.000), Budi (Kamar 07, tempo 03 Des, MENUNGGAK, Rp800.000 / Rp400.000 / Rp400.000), Andi (Kamar 04, tempo 10 Des, **BELUM**, Rp800.000 / Rp0 / Rp800.000), Rina (Kamar 01, tempo 05 Des, LUNAS, Rp800.000 / Rp800.000 / Rp0). Kolom: "Tagihan", "Dibayar", "Sisa". Tombol "Pengingat WA", "Catat Bayar", "Kirim Tanda Terima WA".
- **Check-in (`62:539`):** "Check-in Penghuni", "Kamar 02 • Kosong"; field berisi contoh "Nadia Putri", "081398765432", "07/12/2026", "800000", "10"; keterangan "Tanggal jatuh tempo bawaan (tanggal 10) dapat diubah khusus untuk penghuni ini."; tombol "Simpan & Check-in".
- **Pengaturan gelap (`62:9282`):** "Pengaturan", "Pratinjau tema gelap"; "A. Pengaturan Tagihan" (Jatuh Tempo Bawaan (1–28) = 10, Aktifkan Pengingat Tagihan, Hari Sebelum Jatuh Tempo = 3, Jam Notifikasi = 08:00 AM); "B. Tampilan" (Mode Terang, Mode Gelap); "C. Manajemen Data Lokal"; "D. Informasi Aplikasi" (Nama Aplikasi KostKu, Versi 1.0.0, deskripsi "…pemilik Kos Melati."); tombol "Simpan · Mode Gelap"; umpan balik "Perubahan contoh. Ketuk Simpan untuk mengonfirmasi."

Selisih baru yang terlihat: kartu ringkasan Tagihan berlabel "Tunggak" sedangkan badge dan chip "Menunggak" (D-06, sudah diputuskan "Menunggak"); badge Beranda untuk Andi "JATUH TEMPO" tetapi badge di layar Tagihan "BELUM" (D-01, sudah diputuskan).
| Kartu kamar | `Link - Kamar 01` dst. di daftar; isi contoh "Kamar 02", "Penghuni: Nadia"; ada sub-layer `Status` | Warna, isi badge |
| Kartu tagihan | `Article` 358 × 190: header (nama, keterangan dua baris), badge status di kanan, baris Tagihan / Dibayar / Sisa, footer. Contoh teks periode: "Januari 2027 • Tempo: 03 Januari 2027" | Isi footer, warna |
| Ringkasan angka | Layar 8: `Summary Cards`, 4 kartu 83.5 × 56 (label 16 + angka 22). Beranda: section ringkasan keuangan dan ringkasan kamar | Label tiap kartu |
| Chip filter | Kamar: "Semua (20)", "Terisi (15)", "Kosong (5)". Tagihan: 5 chip tinggi 24–26 dalam dua baris: Semua, Akan Jatuh Tempo, Belum Bayar, Menunggak, Lunas | Warna chip terpilih |
| Badge status | Teks yang terbaca: **LUNAS**, **BELUM**, **MENUNGGAK**, **JATUH TEMPO** (Beranda), **KOSONG** (kamar). Kartu ringkasan Tagihan memakai label "Tunggak" (lihat §7, D-01 dan D-06). **Keputusan D-01:** "JATUH TEMPO" hanya penanda visual untuk tagihan BELUM yang jatuh temponya ≤ `hari_sebelum` hari lagi, bukan status keempat; enum `StatusTagihan` tetap LUNAS, BELUM, MENUNGGAK. **Keputusan D-06:** label "Menunggak" dipakai di semua layar, termasuk kartu ringkasan | Warna tiap badge, ikon |
| Form field | Label di atas (16) + input 46, tanda `*` untuk wajib, "(Opsional)" untuk opsional, textarea dengan placeholder, pemilih tanggal DD/MM/YYYY dengan tombol menu | Warna border, state error |
| Tombol utama dan sekunder | Grup `Buttons` di form, `Section - Actions`, tombol 44 tinggi dengan ikon 20 + teks | Gaya (isi/garis), warna |

## 4. Navigasi antarlayar

Disusun dari nama layer link yang terbaca. Prototype link Figma belum dibaca.

- Bottom nav: Beranda (1), Kamar (2), Tagihan (8), Laporan (12, "Laporan Pemasukan"), Pengaturan (15).
- 1 → pusat pengingat (link lonceng; layar tujuan belum diketahui), → tagihan Overdue / Approaching Due Date (Perlu Perhatian).
- 2 → 3 (ketuk kartu kamar).
- 3 → 2 (`Kembali ke Daftar Kamar`), → 4 (`Edit Kamar`), → hapus/arsipkan, → 7 (`Check-out Action`), → 5 (`Check-in Penghuni`, saat kamar kosong).
- 4 → kembali (`Batal dan kembali`).
- 6 (tab) → tagihan dan riwayat penghuni; asal layar 6 belum diketahui.
- 8 → 9 (ketuk kartu tagihan).
- 9 → 8 (`Kembali ke Tagihan`), → 10 (dari `Section - Actions`, perlu dikonfirmasi), → Laporan (`Lihat Laporan Pemasukan`, di 09e).
- 10 → 11 setelah simpan (dugaan dari urutan; perlu dikonfirmasi).
- 11 → 8 (`Kembali ke Tagihan`), → 9 (`Lihat Tagihan & Riwayat`).
- 14 → 8 (`Kembali ke Tagihan`), → WhatsApp eksternal.

## 5. Aksesibilitas yang terlihat

- **Ukuran sentuh**: tombol kembali 40 × 40, tombol aksi 44 tinggi, dan chip filter 24–26 tinggi. Semuanya di bawah 48 dp (minimum Material). Tab bottom nav 78 × 64 sudah cukup.
- **Status tidak hanya dengan warna**: badge memuat teks (LUNAS, BELUM, KOSONG). Apakah badge juga punya ikon belum terbaca.
- **Label form**: setiap input punya label teks di atasnya, dan field wajib ditandai `*`.
- **Kontras**: _belum terbaca_ (perlu nilai warna).
- Nama layer seperti `Link - Buka pusat pengingat (3 notifikasi)` dan `Button - Hapus atau arsipkan kamar` bisa dipakai sebagai `contentDescription`.

## 6. Cakupan desain terhadap fitur PRD

| Fitur | Cakupan | Bukti |
|---|---|---|
| F-01 Manajemen kamar | Ada desain | Layar 2, 3, 4 dan variasinya |
| F-02 Manajemen penghuni | Ada desain | Layar 5, 6, 7 |
| F-03 Pencatatan pembayaran | Ada desain | Layar 9, 10, 11 |
| F-04 Pemantauan tunggakan | Ada desain | Layar 8–11 beserta 15 state di bagian `62:12096` (08a–08g, 09a–09c, 10b–10d, 11c–11d) |
| F-05 Pengingat jatuh tempo (notifikasi) | Sebagian | Pengaturan pengingat di 15; lonceng di Beranda. Tampilan notifikasi belum terlihat |
| F-06 Foto bukti | Sebagian | Field "Bukti Pembayaran (Opsional)" di 10, thumbnail tersembunyi di 11. Alur kamera belum ada |
| F-07 Rekap pemasukan | Ada desain | Layar 12 "Laporan Pemasukan" (12a–12e, bagian `62:13326`) |
| F-08 Pengaturan | Ada desain | Layar 15a–15d |
| F-09 Ekspor CSV | Sebagian | Hanya tombol "Ekspor Laporan (CSV)" di 15; bagian khususnya disebut hampir kosong |
| F-10 Backup dan restore | Sebagian | Hanya tombol "Cadangkan/Pulihkan Data (JSON)" di 15; bagian khususnya disebut hampir kosong |
| F-11 Tagihan otomatis | Sebagian | Hanya tombol "Buat Tagihan Januari 2027" di 8 (lihat §7) |
| F-12 Pengingat WhatsApp | Ada desain | Layar 14a–14c (14d di luar PRD) |

## 7. Selisih desain vs PRD dan hal yang perlu dikonfirmasi

Semua butir ditulis sebagai pertanyaan untuk tim. Keputusan tim dicatat di kolom "Status verifikasi" dan di `DECISIONS.md`.

| ID | Temuan | Status verifikasi | Pertanyaan untuk tim |
|---|---|---|---|
| D-01 | Badge "JATUH TEMPO" di Beranda, sedangkan PRD hanya punya LUNAS, BELUM, MENUNGGAK (BR-07). Di Beranda terbaca link `Approaching Due Date` | Terverifikasi. Tagihan yang sama berbeda badge di dua layar: Andi (Kamar 04) berbadge "JATUH TEMPO" di Beranda, tetapi "BELUM" di Daftar Kamar. **Diputuskan (A):** "JATUH TEMPO" hanya penanda visual untuk tagihan BELUM yang jatuh temponya ≤ `hari_sebelum` hari lagi; enum tetap 3 nilai | Apakah "JATUH TEMPO" status keempat, atau hanya penanda visual untuk BELUM yang mendekati tempo? Jika visual, apakah enum `StatusTagihan` tetap tiga nilai? |
| D-02 | Tombol manual "Buat Tagihan Januari 2027" di layar 8, sedangkan FR-25–27 meminta pembuatan otomatis | Terverifikasi. **Diputuskan (C):** tombol hanya ada di build debug (`BuildConfig.DEBUG`) untuk pengujian dan demo, disembunyikan di build rilis. Pembuatan resmi tetap oleh worker (lihat `DECISIONS.md`) | Apakah tombol ini tetap ada sebagai cadangan manual, hanya untuk demo, atau dihapus karena tagihan dibuat oleh `TagihanWorker`? (Terkait Q-04) |
| D-03 | Layar 14d "Tanda Terima WhatsApp" (pesan konfirmasi pembayaran diterima) tidak ada di PRD. BR-16 membatasi WhatsApp untuk tagihan belum lunas, sedangkan 14d menunjukkan sisa Rp0 | Terverifikasi. **Diputuskan (A):** layar 14d tidak dikerjakan di versi ini; dicatat sebagai pengembangan lanjutan | Apakah tanda terima masuk lingkup F-12? Jika ya, PRD dan BR-16 perlu diperbarui |
| D-04 | Pengaturan tidak memuat nama kos maupun template pesan WhatsApp (FR-37, field `namaKos`, `templatePesan...` di ARCHITECTURE §4). Deskripsi aplikasi justru menulis "Kos Melati" sebagai teks tetap | Terverifikasi untuk 15a–15d. **Diputuskan (A):** tambah bagian "Pesan WhatsApp" di Pengaturan berisi nama kos, template sebelum jatuh tempo, template menunggak, daftar placeholder, dan tombol kembalikan ke default, dengan gaya komponen Pengaturan yang ada | Di mana nama kos dan template diubah? Perlu section baru di Pengaturan? |
| D-05 | Fitur di luar PRD: pencarian kamar (layar 2/02c), grafik 6 bulan, lonceng notifikasi (Beranda), Beranda itu sendiri | Terverifikasi semua. Grafik batang 6 bulan ada di layar 12 (Laporan Pemasukan). **Diputuskan:** Beranda dan pencarian kamar dikerjakan (irisan 1); lonceng dikerjakan sebagai pintasan ke Tagihan (irisan 4); grafik 6 bulan tidak dikerjakan di versi ini | Mana yang ikut dikerjakan, dan masuk fitur siapa? Beranda tidak punya pemilik di `FEATURE_ASSIGNMENT.md` |
| D-06 | Label "Tunggak" vs status PRD "MENUNGGAK" | Terverifikasi. Kartu ringkasan di layar Tagihan memakai "Tunggak", sedangkan badge dan chip memakai "MENUNGGAK". Chip filter tagihan: Semua, Akan Jatuh Tempo, Belum Bayar, Menunggak, Lunas. **Diputuskan (A):** "Menunggak" di semua layar | Teks mana yang dipakai di badge dan chip? Disarankan seragam di semua layar (tugas bersama aksesibilitas) |
| D-07 | Penomoran layar melompat 12 → 14 | Layar 12 ada (Laporan Pemasukan). Hanya layar 13 yang tidak ditemukan. Layar 14 dan 15 hanya punya varian (14a–d, 15a–d) tanpa frame induk. **Diputuskan:** ditanyakan ke pembuat desain; sementara memakai varian terdekat yang ada | Apakah layar 13 memang tidak ada? Di mana frame induk 14 dan 15? |
| D-08 | Varian bernomor tidak berurutan: hanya 03a, 03e, 03f; 04c; 09e | Terverifikasi. **Diputuskan:** ditanyakan ke pembuat desain; sementara memakai varian terdekat yang ada | Apakah 03b–03d, 04a–04b, 09a–09d dihapus atau ada di halaman lain? |
| D-09 | Layar 10 punya state "Januari terpilih" (bayar beberapa periode sekaligus) | Terverifikasi. **Diputuskan (A):** pesan galat di bawah kolom nominal (sesuai SC-07) | Sesuai BR-05/SC-06. Bagaimana tampilan jika pembayaran melebihi sisa (BR-13)? State error belum terlihat |
| D-10 | Jam notifikasi memakai format 12 jam (AM/PM) | Terverifikasi. **Diputuskan (A):** format 24 jam (contoh 08.00) | Apakah tetap 12 jam atau 24 jam sesuai kebiasaan Indonesia? |
| D-11 | Tab "Laporan" di bottom nav; PRD menyebut "Rekap pemasukan" | Terjawab dari desain: judul layar "Laporan Pemasukan", label tab "Laporan". **Diputuskan (B):** nama rute `Screen.Rekap`; judul layar boleh "Laporan" | Sisa pertanyaan: apakah nama rute `Screen` mengikuti desain ("Laporan") atau PRD ("Rekap")? |
| D-12 | Badge lonceng di Beranda menampilkan angka 2, sedangkan nama layernya `Link - Buka pusat pengingat (3 notifikasi)` | Terverifikasi. **Diputuskan:** badge = jumlah tagihan belum lunas yang akan jatuh tempo (≤ `hari_sebelum`) ditambah yang menunggak, sama dengan isi notifikasi ringkasan; lonceng membuka Tagihan dengan filter "Akan jatuh tempo" dan "Menunggak" | Berapa angka yang benar? Apa yang dihitung oleh badge itu (jumlah tagihan, penghuni, atau notifikasi), dan layar pusat pengingat seperti apa? |
| D-13 | Layar 14d (Tanda Terima Rina) menampilkan "Nomor belum tersedia" dengan sisa Rp0, tetapi tetap menyediakan aksi membuka WhatsApp. Menurut BR-16 (lihat juga BR-17 di `ARCHITECTURE.md` §5), tombol WhatsApp hanya untuk tagihan belum lunas dan penghuni dengan nomor HP valid. Layar 14b (Andi) juga menampilkan "Nomor belum tersedia" | Terverifikasi. **Diputuskan (B, Q-11):** tombol WhatsApp tetap tampil untuk tagihan belum lunas; jika nomor tidak valid, sistem meminta pemilik melengkapi nomor | Bagaimana tampilan saat nomor HP tidak ada: tombol disembunyikan, dinonaktifkan, atau diganti ajakan melengkapi nomor? Nomor HP wajib saat check-in (layar 5), jadi bagaimana kondisi "Nomor belum tersedia" bisa terjadi? |

## 8. Langkah lanjutan untuk melengkapi dokumen ini

Setelah kuota Figma MCP tersedia kembali (atau memakai akun dengan paket lebih tinggi):

1. ~~Baca `62:12096`, `62:13326`, dan cari node bagian yang hampir kosong~~ (selesai lewat pembacaan terpisah). Sisa: baca isi bagian Backup & Restore (`62:14890`) dan catat nama state 09a–c, 10b–d, 11c–d, 12a–e.
2. ~~`get_variable_defs`~~ Selesai lewat `get_design_context` pada `62:5`, `62:782`, `62:539`, `62:9282` (file ini tidak memakai Figma Variables, hasil `get_variable_defs` kosong). Sisa: warna badge dan teks sekunder tema gelap.
3. `get_screenshot` layar 1–15 untuk teks yang layernya bernama `Text` (badge Beranda, label chip tagihan, label ringkasan).
4. Perbarui §2, §3, §5, dan §6 (F-10 setelah `62:14890` dibaca).
