# Panduan Mengerjakan Fitur dengan Agen AI (Gemini di Android Studio)

Panduan ini untuk anggota tim yang memakai Gemini (agent mode) di Android Studio. Tujuannya: cukup menyalin prompt di bawah, dan hasilnya tetap mengikuti aturan, pola kode, dan dokumentasi proyek.

Aturan untuk agen ada di `AGENTS.md` (root repositori). Agen tidak "ingat" percakapan tim sebelumnya; semua konteks ada di file dokumen, jadi selalu suruh agen membacanya.

## 1. Persiapan (sekali saja)

1. `git checkout main` lalu `git pull` agar mendapat fitur terbaru (F-01, F-02, dan file ini).
2. Buka proyek di Android Studio, tunggu Gradle sync selesai, pastikan `./gradlew testDebugUnitTest` lulus.
3. Buka panel Gemini dan pilih **Agent** (bukan Ask/Chat), karena agent mode bisa membaca dan mengubah banyak file.
4. Agar aturan selalu dipakai, tambahkan aturan proyek di **Settings → Gemini → Prompt Library → Rules** (cakupan proyek), isinya:
   `Sebelum mengerjakan apa pun di proyek ini, baca dan patuhi AGENTS.md di root repositori.`
   Android Studio versi baru juga membaca `AGENTS.md` otomatis. Kalau menu Rules tidak ada, cukup awali setiap prompt dengan kalimat itu (prompt di bawah sudah memuatnya).

## 2. Alur satu fitur: salin prompt ini berurutan

Ganti `F-XX Nama Fitur` dengan fitur kamu (lihat `docs/FEATURE_ASSIGNMENT.md`). Tunggu setiap langkah selesai dan periksa hasilnya sebelum lanjut.

**Langkah 0: buat branch (di terminal, oleh kamu sendiri)**
```
git checkout main
git pull
git checkout -b feature/F-XX-nama-singkat
```

**Prompt 1: rencana (agen belum boleh menulis kode)**
```
Baca AGENTS.md, lalu semua dokumen yang disebut di bagian "Baca dulu", termasuk catatan
fitur F-XX di docs/PANDUAN_AGEN.md §4. Saya akan mengerjakan F-XX Nama Fitur.
Jangan menulis kode dulu. Buat rencana implementasi:
1) daftar US/FR/BR/SC dan keputusan (Q/D) yang berlaku untuk fitur ini,
2) kelas yang dibuat beserta paketnya (domain/usecase, ui/<fitur>, dll.),
   mengikuti pola F-01 dan F-02,
3) kelas yang sudah ada dan akan dipakai ulang,
4) file bersama yang perlu diubah,
5) daftar unit test (nama test menyebut ID skenario),
6) hal yang ambigu di PRD dan perlu saya putuskan.
```
Jawab pertanyaan agen di poin 6. Kalau jawabannya menjadi aturan baru, minta agen mencatatnya di `docs/DECISIONS.md`.

**Prompt 2: implementasi**
```
Rencana disetujui. Implementasikan F-XX sesuai rencana dan AGENTS.md:
logika di domain/, ViewModel turunan BaseViewModel dengan private _uiState,
tanpa !!, tanpa warna/ukuran hardcode, teks di strings.xml.
Tulis unit test-nya. Setelah itu jalankan ./gradlew assembleDebug dan
./gradlew testDebugUnitTest, lalu perbaiki sampai keduanya lulus.
```
Kalau agen tidak bisa menjalankan Gradle, jalankan sendiri di terminal Android Studio dan tempelkan error-nya ke agen.

**Prompt 3: dokumentasi fitur**
```
Buat docs/features/F-XX-nama-fitur.md dari docs/features/_TEMPLATE.md.
Isi dengan nama kelas, file, dan fungsi yang benar-benar ada di kode (cek dengan pencarian).
Contoh yang sudah jadi: docs/features/F-02-manajemen-penghuni.md.
Perbarui juga class diagram di docs/ARCHITECTURE.md §7 untuk kelas baru,
dan status fitur di docs/FEATURE_ASSIGNMENT.md menjadi "Dikerjakan" dengan tautan dokumen.
Biarkan tabel uji manual kosong (☐).
```

**Langkah 4: uji manual (oleh kamu sendiri)**
Jalankan aplikasi di ponsel atau emulator, ikuti tabel uji manual di dokumen fitur, lalu:
```
Uji manual sudah saya jalankan di <ponsel/emulator> pada <tanggal>. Hasil: <semua lulus /
skenario X gagal karena ...>. Perbarui tabel uji manual di docs/features/F-XX-....md.
```

**Prompt 5: bukti requirement (pengganti /laporan-requirement)**
```
Ikuti docs/prompts/laporan-requirement.md untuk F-XX Nama Fitur.
```
Contoh hasil yang benar: `docs/mandatory-requirements/fitur/F-02-manajemen-penghuni.md`.

**Langkah 6: commit, push, PR (oleh kamu sendiri)**
```
git add .
git status            (pastikan tidak ada local.properties atau file aneh)
git commit -m "feat(F-XX): <ringkasan>"
git push -u origin feature/F-XX-nama-singkat
```
Buat pull request ke `main` di GitHub. Deskripsi PR bisa dibuat agen:
```
Buatkan deskripsi pull request untuk F-XX dengan format seperti PR #5:
Ringkasan, Perubahan utama, File bersama yang ikut diubah, Catatan untuk anggota lain, Pengujian.
```

## 3. Cara memeriksa hasil agen (2 menit sebelum commit)

- [ ] Build dan test lulus (lihat sendiri hasilnya, jangan percaya kata "berhasil" saja).
- [ ] Tidak ada `!!` (Ctrl+Shift+F cari `!!` di `app/src/main`).
- [ ] Setiap `MutableStateFlow` bernama `_uiState` dan `private`.
- [ ] Tidak ada `Color(0x...)` atau angka `.dp` langsung di file layar.
- [ ] Logika perhitungan ada di `domain/`, bukan di Composable.
- [ ] Agen tidak mengubah file bersama di luar yang ia sebutkan, dan tidak mengubah versi library.
- [ ] Nama kelas di dokumen sama dengan nama di kode.

Kalau ada yang melanggar, minta: `Perbaiki pelanggaran AGENTS.md berikut: ...`.

## 4. Catatan serah terima per fitur

Kontrak yang sudah ada di kode. Agen wajib memakai ulang ini, bukan membuat versi baru.

**Sudah tersedia untuk semua fitur**
- Repository (interface di `domain/repository/`, implementasi Room di `data/repository/`, fake di `data/fake/`): `KamarRepository`, `PenghuniRepository`, `TagihanRepository`, `PembayaranRepository`, `SettingsRepository`, `TransactionRunner`.
- Komponen UI: `StatusBadge` (badge teks + warna), `TanggalField` (date picker), `BarisInfo` (baris label–nilai) di `ui/components/`.
- Format: `formatRupiah()`, `formatTanggal()`, `formatPeriode()` di `util/Extensions.kt`.
- Sisa tagihan: `TagihanDenganSisa`, `List<Tagihan>.denganSisa(totalDibayar)`, `totalSisa()` di `domain/model/TagihanDenganSisa.kt`, dengan data dari `PembayaranRepository.observeTotalDibayarPerTagihan()`.
- Pesan snackbar antarlayar: `kembaliDenganPesan()` dan `pesanMasuk()` di `KostKuNavHost.kt`.

**F-03 Pencatatan pembayaran (Dzakki)**
- Simpan lewat `PembayaranRepository.simpan(pembayaran, alokasi)`: satu `Pembayaran` dengan beberapa `AlokasiPembayaran`, alokasi dari periode tertua, tanpa `transaksiId` (Q-02). Tidak boleh bayar di muka; nominal > 0 dan ≤ total sisa (Q-03, BR-13).
- Rute `Screen.CatatPembayaran` (argumen `penghuniId`) dan `Screen.DetailPembayaran` sudah ada sebagai placeholder. Tambahkan tombol "Catat Pembayaran" di `ui/penghuni/DetailPenghuniScreen.kt`.
- Penghuni yang sudah check-out tetap boleh membayar tunggakan (BR-04, FR-34).

**F-04 Pemantauan tunggakan (Dzakki)**
- Buat `HitungStatusTagihan` di `domain/usecase/` (BR-07: LUNAS, BELUM, MENUNGGAK; `StatusTagihan` di `domain/model/Enums.kt`). Penanda "Jatuh tempo" hanya tampilan, bukan nilai enum (D-01). Masukan yang cocok: `TagihanDenganSisa` dan tanggal hari ini.
- Tampilkan badge dengan `StatusBadge`. Tambahkan badge di `DetailPenghuniScreen` (daftar tagihan dari `DaftarTagihanSisa` di `ui/penghuni/PenghuniComponents.kt`) dan isi slot `KamarItemUi.statusTagihanTerburuk` di `KamarListViewModel` (UC-01 A1).
- Layar tab Tagihan: ganti `PlaceholderScreen` di rute `Screen.Tagihan`.

**F-11 Pembuatan tagihan otomatis (Dzakki)**
- Tagihan **pertama** sudah dibuat saat check-in oleh F-02 (keputusan Q-13). F-11 hanya membuat tagihan periode berikutnya.
- Pakai ulang `HitungTagihanPertama.jatuhTempoPertama()` atau aturan yang sama, dan simpan dengan `TagihanRepository.tambahJikaBelumAda()` (idempoten, BR-14).
- Hanya proses penghuni aktif: `PenghuniRepository.observePenghuniAktif()` (FR-33). Nominal = `Penghuni.tarifSewa` (bisa berubah karena Q-12).
- Waktu pembuatan menurut Q-04 (lebih awal antara tanggal 1 bulan P dan jatuh tempo P dikurangi `hariSebelum`). Pemicu: worker dengan `@HiltWorker` dan saat aplikasi dibuka. Tombol manual hanya di build debug (D-02). `KostKuApp` sudah memakai `HiltWorkerFactory`.

**F-05 Pengingat jatuh tempo (Anjalin)**
- Butuh `HitungStatusTagihan` dari F-04. Satu notifikasi ringkasan per hari (BR-09), termasuk tagihan penghuni yang sudah check-out (Q-09).
- Pengaturan dibaca dari `SettingsRepository.pengaturan`: `pengingatAktif`, `hariSebelum`, `jamNotifikasi`. Minta izin `POST_NOTIFICATIONS` di Android 13+ (mengisi Table 4 baris 18–19).

**F-06 Foto bukti pembayaran (Annisa)**
- Path foto disimpan di `Pembayaran.fotoPath` (nullable). Kamera dengan `ActivityResultContracts.TakePicture` + `FileProvider` dan izin kamera (Table 4 baris 18). Bergantung pada layar F-03.

**F-07 Rekap pemasukan (Aulia)**
- Pemasukan dihitung dari `tanggalBayar` di bulan terpilih (BR-11) lewat `PembayaranRepository.observePembayaranAntara(dari, sampai)`. Total sisa tagihan ditampilkan terpisah (FR-32), bisa memakai `denganSisa()` + `totalSisa()`. Rute `Screen.Rekap`, judul "Laporan" (D-11).

**F-08 Pengaturan (Aulia)**
- Ubah lewat `SettingsRepository.perbarui { it.copy(...) }`. Field ada di `domain/model/Pengaturan.kt`. `jatuhTempoDefault` dibaca check-in F-02 dan harus 1–28; pakai `CheckInPenghuni.RENTANG_JATUH_TEMPO` untuk validasi. Mengubah default tidak mengubah penghuni lama (BR-08).

**F-09 Ekspor CSV (Annisa)** dan **F-10 Backup/restore JSON (Anjalin)**
- F-09 memakai data rekap F-07. F-10 memakai semua entity di `KostDatabase` dan Storage Access Framework; ini juga bukti JSON untuk Table 4 baris 14.

**F-12 Pengingat WhatsApp (Niko)**
- `PhoneNumberFormatter.keFormat62()` sudah siap di `util/`. Bergantung pada status tagihan F-04 (BR-16, BR-17, Q-11). Template pesan ada di `Pengaturan`.

## 5. Urutan kerja yang disarankan

F-04 dan F-08 dulu, karena F-05, F-07, F-11, dan F-12 bergantung padanya. Fitur yang bergantung pada fitur yang belum di-merge memakai interface dan fake dulu, lalu disambungkan setelah fitur asalnya masuk `main`.

## 6. Kalau memakai Claude Code

Claude Code membaca `CLAUDE.md` dan punya perintah `/laporan-requirement`, jadi langkah 2–5 cukup dengan prompt biasa ("kerjakan F-XX") dan `/laporan-requirement F-XX Nama Fitur`.
