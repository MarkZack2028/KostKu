# F-05: Pengingat Jatuh Tempo

| | |
|---|---|
| Pemilik | Anjalin Aida Faza |
| Branch / PR | `feature/F-05-pengingat` / - |
| Status | Selesai |
| Tanggal selesai | 2026-12-17 |

## 1. Ringkasan

Fitur F-05 Pengingat Jatuh Tempo memberikan pengingat harian kepada pemilik kos melalui notifikasi sistem tentang tagihan yang akan jatuh tempo dalam $N$ hari (`hariSebelum`) atau yang sudah menunggak, termasuk tagihan milik penghuni yang sudah *check-out* (BR-09, Q-09). Notifikasi dijadwalkan secara berkala menggunakan WorkManager sesuai jam notifikasi di pengaturan, dan mengetuk notifikasi akan membuka halaman Tagihan.

## 2. Referensi PRD

| Jenis | ID |
|---|---|
| Fitur | F-05 |
| User story | US-08 |
| Kebutuhan fungsional | FR-16, FR-17, FR-18 |
| Aturan bisnis | BR-09 |
| Skenario yang sudah diuji | SC-08 |
| Use case | UC-12 |

## 3. Cara kerja

1. `PenjadwalPengingat` menghitung *initial delay* berdasarkan `jamNotifikasi` dan menjadwalkan `PengingatWorker` secara unik harian (`ExistingPeriodicWorkPolicy.UPDATE`).
2. `PengingatWorker` memanggil use case `PeriksaDanKirimPengingat`.
3. `PeriksaDanKirimPengingat` membaca pengaturan via `SettingsRepository`, mengambil data tagihan, pembayaran, penghuni, dan kamar, lalu menggunakan `HitungStatusTagihan` untuk menyaring tagihan yang BELUM (`akanJatuhTempo`) atau MENUNGGAK (termasuk penghuni *check-out* per Q-09).
4. Jika ada tagihan yang cocok, `NotificationHelper` menampilkan notifikasi ringkasan dengan teks dari `strings.xml`. Ketuk notifikasi membuka halaman Tagihan (`Screen.Tagihan`).
5. Izin runtime `POST_NOTIFICATIONS` diminta pada Android 13+ di `MainActivity` dan ditangani dengan aman jika ditolak.

## 4. File dan kelas

| File | Kelas / fungsi | Peran |
|---|---|---|
| `domain/usecase/PeriksaDanKirimPengingat.kt` | `PeriksaDanKirimPengingat`, `HasilPengingat`, `ItemPengingat` | Logika bisnis pemeriksaan pengingat (murni Kotlin) |
| `worker/PengingatWorker.kt` | `PengingatWorker` | Worker Hilt untuk menjalankan pemeriksaan di latar belakang |
| `worker/PenjadwalPengingat.kt` | `PenjadwalPengingat` | Penjadwalan WorkManager dengan perhitungan *initial delay* |
| `worker/NotificationHelper.kt` | `NotificationHelper` | Pembuatan channel dan penampilan notifikasi sistem dengan *pending intent* |
| `ui/pengaturan/PengaturanScreen.kt` | `PengaturanScreen`, `PengaturanViewModel` | Layar pengaturan termasuk tombol uji debug (`BuildConfig.DEBUG`) |

## 5. Bukti OOP (Tabel 3)

| Konsep | Kelas / file | Alasan satu kalimat |
|---|---|---|
| Sealed hierarchy | `HasilPengingat` (`domain/usecase/HasilPengingat.kt`) | Merepresentasikan hasil pemeriksaan pengingat (`TidakAda` atau `Ada`). |

## 6. Coverage Checklist (Tabel 4)

| # | Topic | Di mana (kelas / file / fungsi) |
|---|---|---|
| 18 | Device feature | `MainActivity.kt` (`POST_NOTIFICATIONS` permission di Android 13+) |
| 19 | Notification | `worker/NotificationHelper.kt`, `worker/PengingatWorker.kt` |

## 7. Aturan bisnis dan validasi

- **BR-09**: Pengingat harian berupa satu ringkasan per hari untuk tagihan belum lunas dalam $N$ hari atau lewat.
- **Q-09**: Notifikasi mencakup semua tagihan belum lunas, termasuk milik penghuni yang sudah *check-out*.

## 8. Pengujian

**Otomatis**
- `PeriksaDanKirimPengingatTest`: Menguji use case pengingat aktif/nonaktif, kondisi tanpa tagihan, serta deteksi tagihan jatuh tempo dan menunggak (SC-08, Q-09).
- `PenjadwalPengingatTest`: Menguji perhitungan *initial delay* untuk `jamNotifikasi`.

**Manual**
- Skenario SC-08: Uji manual di emulator Medium Phone (17 Des 2026) memakai tombol uji khusus debug, yang kemudian dihapus (28 Des 2026). Hasil: Lulus (satu notifikasi berisi tagihan menunggak dan akan jatuh tempo, ketuk notifikasi membuka Tagihan, izin ditolak tidak *crash*, dan tanpa tagihan tidak ada notifikasi). Pemicuan otomatis pada jam terjadwal belum diuji.
