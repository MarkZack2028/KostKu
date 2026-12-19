# Bukti Requirement: F-10 Backup dan Restore JSON

- Tanggal: 2027-02-20
- Pengerja: Anjalin Aida Faza
- Branch/commit: `feature/F-10-backup-restore`
- FR/BR/SC terkait: FR-24, BR-01, BR-04, BR-07, NFR-03, SC-14, UC-16

## Ringkasan fitur
Fitur ini menyediakan mekanisme ekspor seluruh data aplikasi (kamar, penghuni, tagihan, pembayaran, alokasi pembayaran, dan pengaturan) ke dalam satu berkas JSON secara offline menggunakan Storage Access Framework (SAF), serta memulihkannya kembali ke basis data Room dan DataStore dalam satu transaksi atomik setelah melalui tahap pemeriksaan keabsahan berkas dan konfirmasi dialog.

## Kontribusi ke 2.1 OOP
| Konsep | Ada di fitur ini? | Class / file | Alasan satu kalimat |
|---|---|---|---|
| Interface / abstract class | Ya | `com.kostku.domain.repository.BackupRepository` | Interface kontrak operasi backup dan restore data. |
| Implementasi konkret #1 | Ya | `com.kostku.data.repository.BackupRepositoryImpl` | Implementasi konkret berbasis Room, DataStore, dan `TransactionRunner`. |
| Implementasi konkret #2 | Ya | `com.kostku.data.fake.FakeBackupRepository` | Implementasi konkret in-memory untuk unit test dan UI preview. |
| Inheritance (base $\rightarrow$ subclass) | Ya | `com.kostku.ui.backup.BackupViewModel` | Turunan `BaseViewModel` untuk penanganan coroutine dan event yang aman. |
| Visibility modifier | Ya | `com.kostku.ui.backup.BackupViewModel` | Enkapsulasi `private val _uiState` diekspos sebagai `val uiState: StateFlow`. |
| Null safety | Ya | `com.kostku.data.local.BackupJsonSerializer` | Membaca bidang nullable seperti `catatan`, `tanggalKeluar`, `terakhirDiingatkan`, `fotoPath` dengan `?.`, `?:`, `isNull`. |

### Interface / Abstract Class & Implementasi Konkret
- Potongan kode:
  ```kotlin
  interface BackupRepository {
      suspend fun ambilDataBackup(): BackupData
      suspend fun pulihkanData(backupData: BackupData)
  }
  ```
- Cara menjelaskan: `BackupRepository` didefinisikan sebagai interface di lapisan domain untuk memisahkan kontrak bisnis backup dari detail implementasi. Implementasi pertamanya adalah `BackupRepositoryImpl` yang menggunakan Room dan DataStore, sedangkan implementasi keduanya adalah `FakeBackupRepository` yang menyimpan data di memori untuk keperluan pengujian dan Compose preview.

### Inheritance
- Potongan kode:
  ```kotlin
  @HiltViewModel
  class BackupViewModel @Inject constructor(
      private val eksporBackupJson: EksporBackupJson,
      private val imporBackupJson: ImporBackupJson,
  ) : BaseViewModel()
  ```
- Cara menjelaskan: `BackupViewModel` mewarisi `BaseViewModel` untuk memanfaatkan mekanisme peluncuran coroutine yang aman (`launchSafely`) dan pengiriman event UI terpusat tanpa menulis ulang logika penanganan error coroutine.

### Visibility Modifier
- Potongan kode:
  ```kotlin
  private val _uiState = MutableStateFlow(BackupUiState())
  val uiState: StateFlow<BackupUiState> = _uiState.asStateFlow()
  ```
- Cara menjelaskan: `_uiState` dibuat private agar perubahan state UI hanya dapat dilakukan di dalam `BackupViewModel`, kemudian diekspos ke Composable sebagai `uiState` berupa `StateFlow` read-only yang aman dari efek samping luar.

### Null Safety
- Potongan kode:
  ```kotlin
  private fun JSONObject.getStringOrNull(key: String): String? {
      if (!has(key) || isNull(key)) return null
      val value = getString(key)
      return if (value == "null") null else value
  }
  ```
- Cara menjelaskan: Fungsi ekstensi `getStringOrNull` menangani bidang opsional dalam JSON seperti catatan atau fotoPath secara aman tanpa menggunakan operator `!!`, mengembalikan `null` jika bidang tidak ada atau bernilai JSON null.

## Kontribusi ke 2.2 Coverage Checklist
| No | Topik | Class / file / fungsi di fitur ini | Cara menjelaskan |
|---|---|---|---|
| 13 | Coroutines: suspend function, scope, dispatcher, error handling | `data/repository/BackupRepositoryImpl.kt — BackupRepositoryImpl.pulihkanData` | Fungsi `pulihkanData` menggunakan suspend function dan berjalan di dalam coroutine scope ViewModel via `launchSafely` dengan penanganan error. |
| 14 | REST API / HTTP / JSON / Retrofit (ATAU sumber data lokal/mock yang dijustifikasi) | `data/local/BackupJsonSerializer.kt — BackupJsonSerializer.serialize` | Bukti penggunaan JSON nyata untuk memformat seluruh data aplikasi menjadi string JSON dan mengimpornya kembali saat restore. |
| 15 | Repository Pattern | `domain/repository/BackupRepository.kt — BackupRepository` | Mengabstraksi sumber data Room dan DataStore ke dalam interface repositori untuk ekspor dan impor data. |
| 16 | Room: Entity, DAO, Database, CRUD, Flow | `data/repository/BackupRepositoryImpl.kt — BackupRepositoryImpl.pulihkanData` | Memanggil DAO (`getSemuaEntity`, `hapusSemua`, `insertSemua`) dalam satu transaksi atomik via `TransactionRunner`. |
| 17 | DataStore (Preferences) / offline-first | `data/repository/BackupRepositoryImpl.kt — BackupRepositoryImpl.pulihkanData` | Membaca dan memulihkan preferensi `Pengaturan` dari `SettingsRepository` setelah transaksi Room berhasil. |
| 20 | Automated test | `test/java/com/kostku/ui/backup/BackupViewModelTest.kt — BackupViewModelTest` | Menguji logika ekspor, dialog konfirmasi restore, dan penanganan berkas JSON invalid pada ViewModel. |

## Persiapan tanya jawab
1. **Kenapa status kamar dan tagihan tidak dimasukkan ke dalam JSON backup?**
   - Sesuai aturan bisnis BR-01 dan BR-07, status kamar (TERISI/KOSONG) dan status tagihan (LUNAS/BELUM/MENUNGGAK) dihitung secara dinamis dari relasi data dan tanggal. Oleh karena itu, yang dicadangkan hanya entitas data murni, dan statusnya otomatis terhitung dengan benar setelah restore.
2. **Bagaimana memastikan data lokal tidak rusak jika berkas JSON yang diimpor tidak valid?**
   - Validasi struktur dan parsing JSON (`BackupJsonSerializer.deserialize`) dilakukan secara penuh *sebelum* fungsi penghapusan database dipanggil. Jika berkas JSON tidak valid, proses dibatalkan dan mengembalikan pesan error tanpa mengubah data lokal sama sekali.
3. **Mengapa penghapusan database saat restore dilakukan dari tabel anak ke induk?**
   - Karena tabel Room KostKu memiliki foreign key constraint (misalnya `AlokasiPembayaran` menunjuk `Pembayaran` dan `Tagihan`). Menghapus dari anak ke induk mencegah pelanggaran integritas referensial foreign key saat tabel dibersihkan.
4. **Mengapa preferensi DataStore ditulis setelah transaksi Room selesai?**
   - Agar pemulihan bersifat atomik. Jika transaksi basis data gagal atau mengalami penolakan, pengaturan aplikasi tidak berubah.

## Hasil verifikasi
| Perintah / Pengujian | Hasil |
|---|---|
| `./gradlew assembleDebug` | SUCCESS |
| `./gradlew testDebugUnitTest` | SUCCESS |
| Uji Manual (Medium Phone Emulator, 17 Des 2026) | LULUS (Backup, Restore konfirmasi, Batal restore, Clear data / HP baru, Penolakan berkas rusak) |

## Temuan
- `!!` di kode: tidak ada
- State yang tidak private: tidak ada
