# Bukti Requirement: F-11 Pembuatan Tagihan Otomatis

- Tanggal: 2026-12-17
- Pengerja: Dzakki Naufal Hanif
- Branch/commit: `feature/F-11-tagihan-otomatis`, commit `7c3c37b feat(F-11): buat tagihan berkala otomatis dengan WorkManager`, masuk `main` lewat PR #7 (`b6148e7`)
- FR/BR/SC terkait: FR-25, FR-26, FR-27, FR-33; BR-06, BR-14; SC-02, SC-03; UC-08; keputusan Q-01, Q-04, Q-12, Q-13, D-02

## Ringkasan fitur
F-11 membuat tagihan periode berikutnya secara otomatis untuk setiap penghuni aktif, tanpa pemilik menekan apa pun. Pemeriksaan berjalan sekali sehari lewat WorkManager dan sekali setiap aplikasi dibuka. Tagihan yang sudah ada tidak dibuat dua kali, dan penghuni yang sudah check-out tidak mendapat tagihan baru. Tagihan pertama tetap dibuat saat check-in oleh F-02 (keputusan Q-13). Di build debug ada tombol "Buat Tagihan Sekarang" untuk pengujian dan demo (keputusan D-02).

## Kontribusi ke 2.1 OOP
| Konsep | Ada di fitur ini? | Class / file | Alasan satu kalimat |
|---|---|---|---|
| Interface / abstract class | Ya (memakai) | `TransactionRunner`, `TagihanRepository`, `PenghuniRepository`, `SettingsRepository` (`domain/repository/`) | Use case hanya bergantung pada kontrak, bukan pada Room. |
| Implementasi konkret | Ya (memakai) | `RoomTransactionRunner` dan `FakeTransactionRunner`; `TagihanRepositoryImpl` dan `FakeTagihanRepository` | Kode yang sama berjalan dengan Room di aplikasi dan dengan data di memori di unit test. |
| Inheritance (base → subclass) | Ya | `CoroutineWorker` → `TagihanBerkalaWorker` (`worker/TagihanBerkalaWorker.kt`) | Worker mewarisi siklus hidup WorkManager, sehingga hanya `doWork()` yang perlu ditulis. |
| Visibility modifier | Ya | `PenjadwalTagihanBerkala` (`private val workManager`, `private companion object`), `TagihanBerkalaWorker` (`private val buatTagihanBerkala`) | Detail WorkManager dan nama pekerjaan tersembunyi dari pemanggil. |
| Null safety | Ya | `BuatTagihanBerkala.invoke` (`tambahJikaBelumAda(tagihan)?.let { ... }`), `TagihanRepository.tambahJikaBelumAda` mengembalikan `Long?` | Hasil `null` berarti tagihan sudah ada, dan itu dilewati tanpa `!!`. |

### Interface / abstract class dan implementasi konkret
- Potongan kode (`domain/usecase/BuatTagihanBerkala.kt`):
  ```kotlin
  class BuatTagihanBerkala @Inject constructor(
      private val penghuniRepository: PenghuniRepository,
      private val tagihanRepository: TagihanRepository,
      private val settingsRepository: SettingsRepository,
      private val transactionRunner: TransactionRunner,
  ) {
  ```
- Cara menjelaskan: Aturan pembuatan tagihan hanya mengenal interface repository. Di aplikasi, Hilt memberikan implementasi Room. Di `BuatTagihanBerkalaTest`, kami memberikan `FakeTagihanRepository` dan `FakePenghuniRepository` yang menyimpan data di memori. Karena itu aturan seperti "jangan membuat tagihan dua kali" dites dalam hitungan milidetik tanpa emulator.

### Inheritance
- Potongan kode (`worker/TagihanBerkalaWorker.kt`):
  ```kotlin
  @HiltWorker
  class TagihanBerkalaWorker @AssistedInject constructor(
      @Assisted context: Context,
      @Assisted params: WorkerParameters,
      private val buatTagihanBerkala: BuatTagihanBerkala,
      private val penyediaTanggal: PenyediaTanggal,
  ) : CoroutineWorker(context, params) {
  ```
- Cara menjelaskan: `CoroutineWorker` adalah kelas dari WorkManager yang sudah mengurus siklus hidup pekerjaan latar belakang dan mendukung coroutine. Kami menurunkannya dan hanya menulis `doWork()`. Pewarisan ini memang diwajibkan WorkManager, dan worker-nya sengaja tipis: ia hanya memanggil use case, supaya hasilnya sama dengan pemicu lain.

### Visibility modifier
- Potongan kode (`worker/PenjadwalTagihanBerkala.kt`):
  ```kotlin
  private val workManager: WorkManager get() = WorkManager.getInstance(context)

  private companion object {
      const val NAMA_PEKERJAAN_BERKALA = "tagihan_berkala_harian"
      const val NAMA_PEKERJAAN_SAAT_DIBUKA = "tagihan_berkala_saat_dibuka"
  }
  ```
- Cara menjelaskan: Pemanggil hanya perlu tahu dua fungsi publik, `jadwalkanBerkala()` dan `jalankanSekarang()`. Objek WorkManager dan nama pekerjaannya kami buat `private` supaya tidak ada kode lain yang ikut mengaturnya.

### Null safety
- Potongan kode (`domain/usecase/BuatTagihanBerkala.kt`):
  ```kotlin
  penghuniAktif.flatMap { penghuni ->
      periodeYangSudahWaktunya(penghuni, hariIni, hariSebelum).mapNotNull { periode ->
          val tagihan = susunTagihan(penghuni, periode)
          tagihanRepository.tambahJikaBelumAda(tagihan)?.let { id -> tagihan.copy(id = id) }
      }
  }
  ```
- Cara menjelaskan: `tambahJikaBelumAda` mengembalikan id baru, atau `null` kalau tagihan periode itu sudah ada. Dengan `?.let`, hanya tagihan yang benar-benar baru yang masuk ke hasil, dan `mapNotNull` membuang sisanya. Tidak ada `!!` di mana pun.

## Kontribusi ke 2.2 Coverage Checklist
| No | Topik | Class / file / fungsi di fitur ini | Cara menjelaskan |
|---|---|---|---|
| 1 | Kotlin essentials | `BuatTagihanBerkala.tanggalPembuatan` (`minOf`, `require`), `periodeYangSudahWaktunya` | Tanggal mulai dibuat adalah yang lebih awal antara tanggal 1 dan jatuh tempo dikurangi `hariSebelum` (Q-04). |
| 2 | OOP | `CoroutineWorker` → `TagihanBerkalaWorker` (`override suspend fun doWork`), interface repository | Pewarisan dan override dipakai karena diwajibkan WorkManager. |
| 3 | Data class, companion object, collections | `HasilBuatTagihan` (data class), `BuatTagihanBerkala.Companion` (`tanggalPembuatan`, `periodeYangSudahWaktunya`), `generateSequence`, `takeWhile`, `flatMap`, `mapNotNull` | Aturan murni diletakkan di companion object supaya bisa dites tanpa membuat objek dan tanpa Android. |
| 4 | Lambda, higher-order | `TransactionRunner.jalankan { ... }` di `BuatTagihanBerkala.invoke`, `flatMap`/`mapNotNull`/`let` | Seluruh pembuatan tagihan dibungkus satu lambda transaksi, jadi semuanya tersimpan atau tidak sama sekali. |
| 5 | Compose basics | `ui/tagihan/TagihanScreen.kt — TombolBuatTagihan` (`OutlinedButton`, `onClick`) | Tombol debug memicu use case yang sama dengan worker. |
| 10 | MVVM | `TagihanViewModel.buatTagihanSekarang()` memanggil use case, layar hanya meneruskan `onBuatTagihan` | Logika ada di domain, ViewModel hanya memicu dan mengirim pesan hasilnya. |
| 13 | Coroutines | `BuatTagihanBerkala.invoke` (`suspend`), `TagihanBerkalaWorker.doWork` (`try/catch`, `CancellationException` diteruskan, `Result.retry()`) | Galat sementara membuat worker mencoba lagi, tetapi pembatalan coroutine tidak ditelan. |
| 15 | Repository Pattern | `BuatTagihanBerkala` memakai `PenghuniRepository`, `TagihanRepository`, `SettingsRepository` | Use case tidak tahu sumber datanya. |
| 16 | Room | `TagihanRepositoryImpl.tambahJikaBelumAda` → `TagihanDao.insertAbaikanDuplikat` (`OnConflictStrategy.IGNORE`), indeks UNIQUE `(penghuniId, periode)` di `TagihanEntity` | Database sendiri menolak tagihan ganda, sebagai pengaman kedua setelah pemeriksaan di use case (BR-14). |
| 17 | Offline-first | `PenjadwalTagihanBerkala.jadwalkanBerkala` (`Constraints.NONE`) | Pembuatan tagihan tidak butuh jaringan sama sekali. |
| 19 | WorkManager | `worker/TagihanBerkalaWorker.kt` (`@HiltWorker`), `worker/PenjadwalTagihanBerkala.kt` (`PeriodicWorkRequestBuilder` 1 hari dengan `ExistingPeriodicWorkPolicy.KEEP`, `OneTimeWorkRequestBuilder`), `KostKuApp.onCreate`, `KostKuApp.workManagerConfiguration` (`HiltWorkerFactory`), `MainActivity.onStart` | Ada dua pemicu: pekerjaan harian dan sekali setiap aplikasi dibuka. Yang kedua menutup celah karena WorkManager periodik tidak tepat waktu. |
| 20 | Automated test | `BuatTagihanBerkalaTest` (8 tes) | Diuji: belum waktunya, tepat waktunya, pemeriksaan berulang, periode terlewat, penghuni check-out, nominal terbaru, dan rumus tanggal. |

## Persiapan tanya jawab
1. **Kenapa tagihan tidak dibuat sekali untuk banyak bulan ke depan?** Karena tarif sewa bisa berubah (keputusan Q-12). Tagihan dibuat saat waktunya tiba dan memakai tarif terbaru. Tagihan lama tidak berubah.
2. **Bagaimana mencegah tagihan ganda?** Ada dua lapis. Use case memakai `tambahJikaBelumAda()`, dan Room punya indeks UNIQUE `(penghuniId, periode)` dengan `OnConflictStrategy.IGNORE`. Jadi pemeriksaan boleh jalan berkali-kali (BR-14). Ini diuji di `SC-03 BR-14 pemeriksaan berulang ...`.
3. **Kapan tagihan bulan berikutnya dibuat?** Pada tanggal yang lebih awal antara tanggal 1 bulan itu dan (jatuh tempo dikurangi `hariSebelum`), supaya tagihan sudah ada saat pengingat dikirim (keputusan Q-04). Contoh: jatuh tempo tanggal 2 dengan H-3 membuat tagihan sejak 30 Januari.
4. **Kalau aplikasi lama tidak dibuka, apa yang terjadi?** Semua periode yang terlewat dibuat sekaligus saat pemeriksaan berikutnya (diuji di `tagihan periode yang terlewat dibuat sekaligus ...`).
5. **Kenapa ada dua pemicu, worker dan saat aplikasi dibuka?** WorkManager periodik dijalankan sistem dengan toleransi waktu dan bisa tertunda, jadi pemeriksaan saat aplikasi dibuka memastikan tagihan selalu terbarui saat pemilik melihatnya.
6. **Kenapa aturan ada di use case, bukan di worker?** Supaya bisa dites tanpa Android, dan supaya worker, tombol debug, dan pemicu saat dibuka menghasilkan hasil yang sama.
7. **Penghuni yang sudah check-out bagaimana?** Hanya `observePenghuniAktif()` yang diproses, jadi tidak ada tagihan baru untuknya (FR-33), sedangkan tunggakan lamanya tetap tersimpan (BR-04).

## Hasil verifikasi
| Perintah | Hasil |
|---|---|
| ./gradlew assembleDebug | BUILD SUCCESSFUL. Build penuh dengan `--rerun-tasks` dijalankan di sesi yang sama dan tanpa peringatan kompilator. Kode tidak berubah sesudahnya, sehingga eksekusi terakhir memakai hasil yang sama. |
| ./gradlew testDebugUnitTest | 99 tes seluruh proyek, 0 gagal, 0 dilewati. Khusus F-11: `BuatTagihanBerkalaTest` 8 tes lulus |

## Temuan
- `!!` di kode: tidak ada (seluruh `app/src/main`).
- State yang tidak private: tidak ada.
- Keterbatasan yang jujur: `TagihanBerkalaWorker` dan `PenjadwalTagihanBerkala` belum punya tes otomatis (butuh pustaka `work-testing`). Keduanya diuji manual pada 2026-12-17 (pekerjaan `tagihan_berkala_harian` terdaftar di Background Task Inspector, dan pemeriksaan saat aplikasi dibuka membuat tagihan periode terlewat), semuanya lulus.
