# F-11: Pembuatan Tagihan Otomatis

| | |
|---|---|
| Pemilik | Dzakki Naufal Hanif |
| Branch / PR | `feature/F-11-tagihan-otomatis` / PR #7 (merged) |
| Status | Selesai |
| Tanggal selesai | 2026-12-17 (kode, tes otomatis, dan uji manual) |

## 1. Ringkasan

Tagihan periode berikutnya dibuat otomatis untuk setiap penghuni aktif, tanpa pemilik menekan apa pun. Pemeriksaan berjalan sekali sehari lewat WorkManager dan sekali setiap aplikasi dibuka. Tagihan yang sudah ada tidak dibuat dua kali. Tagihan pertama tetap dibuat saat check-in oleh F-02 (keputusan Q-13).

## 2. Referensi PRD

| Jenis | ID |
|---|---|
| Fitur | F-11 |
| User story | US-12 |
| Kebutuhan fungsional | FR-25, FR-26, FR-27 (FR-33 untuk penghuni aktif) |
| Aturan bisnis | BR-06, BR-14 |
| Skenario yang diuji | SC-02, SC-03 |
| Use case | UC-08 |
| Keputusan | Q-01, Q-04, Q-12, Q-13, D-02 |

## 3. Cara kerja

1. `KostKuApp.onCreate()` memanggil `PenjadwalTagihanBerkala.jadwalkanBerkala()`: pekerjaan harian `TagihanBerkalaWorker` (KEEP, tidak ditimpa tiap buka aplikasi).
2. `MainActivity.onStart()` memanggil `PenjadwalTagihanBerkala.jalankanSekarang()`: satu pemeriksaan setiap aplikasi dibuka.
3. `TagihanBerkalaWorker.doWork()` memanggil `BuatTagihanBerkala` dengan tanggal dari `PenyediaTanggal`.
4. `BuatTagihanBerkala` mengambil penghuni aktif dan `hariSebelum` dari pengaturan, lalu menentukan periode yang sudah waktunya (`periodeYangSudahWaktunya`).
5. Tiap periode disimpan lewat `TagihanRepository.tambahJikaBelumAda()` dalam satu transaksi. Yang sudah ada dilewati (BR-14).
6. Tagihan baru langsung muncul di tab Tagihan karena daftar membaca dari Flow Room.
7. Di build debug, tombol "Buat Tagihan Sekarang" di tab Tagihan memanggil use case yang sama (`TagihanViewModel.buatTagihanSekarang()`).

## 4. File dan kelas

| File | Kelas / fungsi | Peran |
|---|---|---|
| `domain/usecase/BuatTagihanBerkala.kt` | `BuatTagihanBerkala.invoke()`, `tanggalPembuatan()`, `periodeYangSudahWaktunya()`, `HasilBuatTagihan` | Aturan pembuatan tagihan, murni Kotlin |
| `worker/TagihanBerkalaWorker.kt` | `TagihanBerkalaWorker` (`@HiltWorker`, `CoroutineWorker`) | Pemicu latar belakang |
| `worker/PenjadwalTagihanBerkala.kt` | `jadwalkanBerkala()`, `jalankanSekarang()` | Mendaftarkan pekerjaan ke WorkManager |
| `KostKuApp.kt` | `onCreate()` | Menjadwalkan pekerjaan harian |
| `MainActivity.kt` | `onStart()` | Pemeriksaan saat aplikasi dibuka |
| `ui/tagihan/TagihanViewModel.kt`, `TagihanScreen.kt` | `buatTagihanSekarang()`, `TombolBuatTagihan` | Tombol khusus debug (D-02) |

File bersama yang diubah: `KostKuApp`, `MainActivity` (inject penjadwal), `strings.xml` (satu string).

## 5. Bukti OOP (Tabel 3)

| Konsep | Kelas / file | Alasan satu kalimat |
|---|---|---|
| Pewarisan | `TagihanBerkalaWorker` turunan `CoroutineWorker` | Mewarisi siklus hidup WorkManager, hanya `doWork()` yang ditulis |
| Interface (dipakai ulang) | `TagihanRepository`, `PenghuniRepository`, `SettingsRepository`, `TransactionRunner` | Use case tidak tahu Room atau fake, sehingga teruji tanpa Android |
| Visibility | `PenjadwalTagihanBerkala.workManager` dan nama pekerjaan `private` | Detail WorkManager tersembunyi dari pemanggil |
| Null safety | `tagihanRepository.tambahJikaBelumAda(tagihan)?.let { ... }` di `BuatTagihanBerkala` | Hasil `null` (sudah ada) dilewati tanpa `!!` |

## 6. Coverage Checklist (Tabel 4)

| # | Topik | Di mana |
|---|---|---|
| 13 | Coroutines: suspend, error handling | `BuatTagihanBerkala.invoke()` (suspend), `TagihanBerkalaWorker.doWork()` (try/catch, `CancellationException` diteruskan) |
| 17 | Offline-first | Pemeriksaan tanpa jaringan: `Constraints.NONE` di `PenjadwalTagihanBerkala` |
| 19 | WorkManager | `TagihanBerkalaWorker`, `PenjadwalTagihanBerkala` (periodik harian dan sekali jalan) |
| 20 | Automated test | `BuatTagihanBerkalaTest` |
| 3 | Companion object, collections | `BuatTagihanBerkala.Companion`, `generateSequence`/`takeWhile`/`flatMap` |

## 7. Aturan bisnis dan validasi

- **Q-04**: `tanggalPembuatan()` = yang lebih awal antara tanggal 1 bulan itu dan (jatuh tempo dikurangi `hariSebelum`).
- **BR-06 / Q-13**: pembuatan dimulai dari bulan setelah tanggal masuk. Periode pertama milik `HitungTagihanPertama` (F-02).
- **BR-14**: `tambahJikaBelumAda()` idempoten, jadi pemeriksaan berulang tidak menggandakan tagihan.
- **FR-33**: hanya `observePenghuniAktif()` yang diproses, jadi penghuni check-out tidak mendapat tagihan baru.
- **Q-12**: nominal = `Penghuni.tarifSewa` saat pemeriksaan; tagihan lama tidak berubah.
- **Periode terlewat**: jika aplikasi lama tidak dibuka, semua periode yang sudah waktunya dibuat sekaligus.
- **D-02**: tombol manual hanya muncul jika `BuildConfig.DEBUG`.

## 8. Pengujian

**Otomatis** (`BuatTagihanBerkalaTest`)

| Tes | Yang diuji |
|---|---|
| `SC-03 tagihan Februari belum dibuat pada 31 Januari` | Belum waktunya |
| `SC-03 tagihan Februari dibuat saat siklus Februari mulai ...` | Nominal Rp800.000, jatuh tempo 15 Februari |
| `SC-03 BR-14 pemeriksaan berulang ...` | Satu tagihan meski dicek tiga kali |
| `tagihan periode yang terlewat ...` | Februari sampai April dibuat sekaligus |
| `FR-33 penghuni yang sudah check-out ...` | Tidak ada tagihan baru |
| `Q-12 nominal ...` | Mengikuti tarif terbaru |
| `Q-04 ...` (2 tes) | Rumus tanggal pembuatan |

Worker dan penjadwal tidak punya tes otomatis (butuh pustaka work-testing); keduanya diuji manual.

**Manual** (dijalankan pada build debug di emulator Medium Phone API 37 oleh Dzakki, 17 Desember 2026, tanggal perangkat 17 Desember 2026)

Data uji: empat kamar bertarif Rp800.000. Rina (Kamar A1) dan Andi (A3) masuk 1 Oktober 2026 dengan jatuh tempo 5; Dimas (A2) masuk 1 Desember 2026 dengan jatuh tempo 28; Tono (A4) masuk 1 Desember 2026 dengan jatuh tempo 5. Tanggal masuk dibuat di masa lalu, sehingga periode yang terlewat diuji tanpa mengubah tanggal perangkat.

| Skenario | Langkah | Hasil yang diharapkan | Lulus? |
|---|---|---|---|
| SC-03 (periode terlewat) | Setelah check-in keempat penghuni, tutup lalu buka aplikasi dan lihat tab Tagihan | Rina dan Andi masing-masing punya tagihan Oktober, November, dan Desember. Dimas dan Tono tetap satu tagihan (Desember). Tidak ada tagihan Januari 2027 | ☑ |
| D-02 / BR-14 | Pada build debug tekan "Buat Tagihan Sekarang" dua kali | Pesan "Tidak ada tagihan baru..." dan jumlah tagihan tidak bertambah | ☑ |
| BR-14 | Tutup dan buka aplikasi tiga kali | Jumlah tagihan tetap | ☑ |
| WorkManager | Background Task Inspector di Android Studio | Pekerjaan `tagihan_berkala_harian` terdaftar | ☑ |
| FR-33 | Check-out Tono (17 Desember 2026), lalu tekan "Buat Tagihan Sekarang" | Tidak ada tagihan baru untuk Tono | ☑ |

Belum diuji secara manual: pembuatan tagihan bulan berikutnya setelah tanggal perangkat dimajukan ke tanggal 1 bulan depan (SC-03 jalur "majukan tanggal"). Logikanya dicakup `BuatTagihanBerkalaTest` (`SC-03 tagihan Februari dibuat saat siklus Februari mulai ...`).

## 9. Tangkapan layar

(Belum ada.)

## 10. Batasan dan catatan

- Branch ini bergantung pada F-04 (memakai `PenyediaTanggal` dan layar Tagihan). Merge F-04 lebih dulu.
- Jatuh tempo berasal dari `Penghuni.tanggalJatuhTempo` (1–28), jadi tidak ada masalah bulan pendek.
- Periodik WorkManager minimal 15 menit dan dijalankan sistem dengan toleransi waktu; pemeriksaan saat aplikasi dibuka menutup celahnya.
- F-05 (notifikasi) dapat mengandalkan tagihan sudah ada pada `hariSebelum` sebelum jatuh tempo.
