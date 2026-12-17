# Bukti Requirement: F-05 Pengingat Jatuh Tempo

- Tanggal: 2026-12-17
- Pengerja: Anjalin Aida Faza
- Branch/commit: `feature/F-05-pengingat`
- FR/BR/SC terkait: FR-16, FR-17, FR-18, BR-09, SC-08, UC-12

## Ringkasan fitur
F-05 memberikan pengingat harian melalui notifikasi sistem untuk tagihan yang akan jatuh tempo dalam $N$ hari atau yang sudah menunggak, termasuk milik penghuni yang sudah *check-out*. Pekerjaan dijalankan secara berkala oleh WorkManager berdasarkan jam notifikasi di pengaturan, dan ketuk notifikasi membuka halaman Tagihan.

## Kontribusi ke 2.1 OOP
| Konsep | Ada di fitur ini? | Class / file | Alasan satu kalimat |
|---|---|---|---|
| Interface / abstract class | Tidak | - | Fitur ini menggunakan use case, worker, dan helper mandiri tanpa perlu membuat interface baru. |
| Implementasi konkret | Tidak | - | - |
| Inheritance (base → subclass) | Ya | `worker/PengingatWorker.kt — PengingatWorker` | Diturunkan dari `CoroutineWorker` untuk menjalankan pekerjaan latar belakang dengan Hilt worker. |
| Visibility modifier | Ya | `worker/NotificationHelper.kt — NotificationHelper` | Fungsi pembantu internal dan konstanta kanal dibatasi visibilitasnya. |
| Null safety | Ya | `domain/usecase/PeriksaDanKirimPengingat.kt` | Menggunakan operator `?.`, `?:`, dan `mapNotNull` untuk menangani data nullable secara aman. |

### Inheritance (base → subclass)
- Potongan kode:
  ```kotlin
  @HiltWorker
  class PengingatWorker @AssistedInject constructor(
      @Assisted context: Context,
      @Assisted params: WorkerParameters,
      private val periksaDanKirimPengingat: PeriksaDanKirimPengingat,
      private val notificationHelper: NotificationHelper,
  ) : CoroutineWorker(context, params) {
  ```
- Cara menjelaskan: `PengingatWorker` mewarisi `CoroutineWorker` agar dapat diinjeksi oleh Hilt dan dijalankan secara asinkron di latar belakang oleh WorkManager.

## Kontribusi ke 2.2 Coverage Checklist
| No | Topic | Class / file / fungsi di fitur ini | Cara menjelaskan |
|---|---|---|---|
| 18 | Device feature | `MainActivity.kt` | Meminta izin runtime `POST_NOTIFICATIONS` pada Android 13+ saat aplikasi berjalan. |
| 19 | WorkManager dan/atau Notification | `worker/PenjadwalPengingat.kt`, `worker/PengingatWorker.kt`, `worker/NotificationHelper.kt` | Menjadwalkan WorkManager harian dengan initial delay dan menampilkan notifikasi ringkasan. |

## Persiapan tanya jawab
1. **Bagaimana WorkManager dijadwalkan agar berjalan tepat pada jam notifikasi?**
   - `PenjadwalPengingat` menghitung *initial delay* dari waktu saat ini hingga `jamNotifikasi` berikutnya, lalu menjadwalkan `PeriodicWorkRequestBuilder` berulang setiap 1 hari.
2. **Apakah tagihan penghuni yang sudah *check-out* ikut diingatkan?**
   - Ya, sesuai keputusan Q-09 dan BR-09, pengingat mencakup semua tagihan belum lunas termasuk milik penghuni yang sudah *check-out*.
3. **Apa yang terjadi jika izin notifikasi ditolak di Android 13+?**
   - Panggilan `notificationHelper.tampilkanNotifikasiPengingat` dibungkus dengan blok `try-catch (e: SecurityException)` sehingga penolakan izin ditangani tanpa menyebabkan *crash*.
4. **Ke mana arah navigasi saat notifikasi diketuk?**
   - Menggunakan *pending intent* dengan ekstra `navigate_to = "tagihan"` yang ditangkap oleh `MainActivity` dan dinavigasi ke rute `Screen.Tagihan`.

## Hasil verifikasi
| Perintah | Hasil |
|---|---|
| ./gradlew assembleDebug | Sukses |
| ./gradlew testDebugUnitTest | 104 tes lulus |

## Temuan
- `!!` di kode: tidak ada
- State yang tidak private: tidak ada
