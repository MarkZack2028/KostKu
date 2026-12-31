# Arsitektur KostKu

Dokumen ini adalah rancangan awal. Semua nama kelas di sini berstatus **usulan** sampai kodenya ada. Setelah sebuah kelas dibuat, nama di dokumen harus disamakan dengan nama di kode, dan juga dengan Class Diagram di laporan (Section 7.6).

## 1. Lapisan

```
UI (Compose)  ->  ViewModel (UiState + StateFlow)  ->  Domain (model, use case, interface repository)  ->  Data (Room, DataStore, implementasi repository)
```

- **UI**: Composable tanpa logika bisnis. Menerima `UiState` dan mengirim event ke ViewModel (state hoisting).
- **ViewModel**: menyimpan `private val _uiState = MutableStateFlow(...)` dan mengekspos `val uiState: StateFlow<...>`. Semua ViewModel turunan `BaseViewModel`.
- **Domain**: model murni Kotlin, enum, use case, dan interface repository. Tidak bergantung pada Android.
- **Data**: entity Room, DAO, `KostDatabase`, implementasi repository, `SettingsDataStore`.
- **Dependency injection (keputusan T-02)**: Hilt. Kelas `Application` diberi `@HiltAndroidApp`, ViewModel memakai `@HiltViewModel`, dan worker memakai `@HiltWorker` dari `hilt-work`. Modul Hilt menyediakan `KostDatabase`, DAO, DataStore, dan binding setiap interface repository ke implementasinya.

## 2. Struktur paket (usulan)

Nama paket induk: `com.kostku` (keputusan T-01). Namespace dan `applicationId` di proyek saat ini masih `com.example.kostku` dan diganti di awal Milestone 0, sebelum ada kode lain.

```
com.kostku
├─ data
│  ├─ local
│  │  ├─ KostDatabase.kt
│  │  ├─ entity/     KamarEntity, PenghuniEntity, TagihanEntity, PembayaranEntity, AlokasiPembayaranEntity
│  │  └─ dao/        KamarDao, PenghuniDao, TagihanDao, PembayaranDao, AlokasiPembayaranDao
│  ├─ preferences/   SettingsDataStore
│  └─ repository/    KamarRepositoryImpl, PenghuniRepositoryImpl, ...
├─ domain
│  ├─ model/         Kamar, Penghuni, Tagihan, Pembayaran, StatusKamar, StatusTagihan, ...
│  ├─ repository/    KamarRepository, PenghuniRepository, TagihanRepository, PembayaranRepository, SettingsRepository
│  └─ usecase/       SimpanKamar, HapusAtauArsipkanKamar (F-01); CheckInPenghuni, CheckOutPenghuni, HitungTagihanPertama (F-02); usulan: HitungStatusTagihan, BuatTagihanOtomatis, AlokasikanPembayaran, ...
├─ di/              modul Hilt (database, DAO, DataStore, binding repository)
├─ ui
│  ├─ base/          BaseViewModel
│  ├─ navigation/    Screen (sealed), KostKuNavHost
│  ├─ theme/         Color, Type, Theme
│  ├─ components/    komponen Composable yang dipakai bersama
│  └─ kamar/ penghuni/ tagihan/ pembayaran/ rekap/ pengaturan/ backup/
├─ worker/           TagihanWorker, PengingatWorker, NotificationHelper
└─ util/             Extensions, PhoneNumberFormatter, DateUtils
```

Repositori fake untuk tes dan preview berada di paket `data/fake` (`FakeKamarRepository`, `FakePenghuniRepository`, `FakeTagihanRepository`, `FakePembayaranRepository`, `FakeSettingsRepository`). Rute tab utama ada di `ui/navigation/TabUtama.kt`, dan kerangka aplikasi di `ui/KostKuRoot.kt`.

## 3. Rencana OOP (untuk Tabel 3)

| Konsep | Rencana |
|---|---|
| Interface | `KamarRepository` (dan interface repository lain dengan pola yang sama) |
| Implementasi #1 | `KamarRepositoryImpl`: memakai Room |
| Implementasi #2 | `FakeKamarRepository`: in-memory, dipakai unit test dan preview |
| Sealed hierarchy | `Screen` (rute navigasi), `UiEvent` |
| Pewarisan | `BaseViewModel` (abstract) diturunkan oleh `KamarListViewModel`, `PenghuniViewModel`, dst. Alasan: penanganan error coroutine dan kanal event satu pintu, supaya tidak diulang di tiap ViewModel |
| Enkapsulasi | `_uiState` dan `_events` private, `uiState` dan `events` publik read-only; mapper entity ↔ domain `internal` (`data/local/Mappers.kt`); `Keys` DataStore `private` |
| Null safety | `Penghuni.tanggalKeluar` (null = aktif), `Pembayaran.fotoPath`, `Tagihan.terakhirDiingatkan` ditangani dengan `?.`, `?:`, `let` |

## 4. Model data (ringkasan dari ERD PRD)

| Entitas | Atribut utama | Catatan |
|---|---|---|
| Kamar | id, nomorKamar (unik), tarifBulanan, catatan, isArsip | 1 kamar punya banyak penghuni (riwayat), maksimal 1 aktif |
| Penghuni | id, kamarId, nama, noHp (wajib), tanggalMasuk, tanggalKeluar (null = aktif), tarifSewa, tanggalJatuhTempo (1–28) | 1 penghuni punya banyak tagihan |
| Tagihan | id, penghuniId, periode (`YYYY-MM`), nominal, tanggalJatuhTempo, terakhirDiingatkan (opsional) | `UNIQUE(penghuniId, periode)`. Status tidak disimpan |
| Pembayaran | id, tanggalBayar, nominal (> 0), metode (tunai/transfer), fotoPath (opsional), catatan | Satu catatan per transaksi. Tanggal bayar, metode, dan foto disimpan sekali. Tidak ada `tagihanId` dan `transaksiId` (keputusan Q-02) |
| AlokasiPembayaran | id, pembayaranId, tagihanId, nominal (> 0) | 1 Pembayaran punya 1 atau lebih alokasi. Alokasi dimulai dari tagihan dengan periode tertua. Jumlah nominal alokasi sama dengan nominal pembayaran (keputusan Q-02) |
| Pengaturan (DataStore) | jatuhTempoDefault, pengingatAktif, hariSebelum, jamNotifikasi, tema, namaKos, templatePesanSebelumJatuhTempo, templatePesanMenunggak | Bukan di Room |

Enum: `StatusKamar { KOSONG, TERISI }` (BR-01), `StatusTagihan { LUNAS, BELUM, MENUNGGAK }` (BR-07), `MetodePembayaran { TUNAI, TRANSFER }`.

- **Penanda "Jatuh tempo" (keputusan D-01)**: bukan nilai enum. Penanda ini hanya tampilan untuk tagihan berstatus BELUM yang jatuh temponya ≤ `hariSebelum` hari lagi. `StatusTagihan` tetap 3 nilai.
- **Tanpa bayar di muka (keputusan Q-03)**: pembayaran hanya bisa dialokasikan ke tagihan yang sudah ada. Nominal maksimal sama dengan total sisa tagihan yang dipilih (BR-13). Bayar di muka dicatat sebagai pengembangan lanjutan.

## 5. Aturan bisnis yang paling sering salah diimplementasi

- **BR-07 Status tagihan** (dihitung, bukan disimpan):
  - `LUNAS` jika total pembayaran = nominal.
  - `BELUM` jika total < nominal dan hari ini belum melewati jatuh tempo.
  - `MENUNGGAK` jika total < nominal dan hari ini sudah melewati jatuh tempo.
- **BR-13 Validasi nominal**: harus > 0 dan tidak boleh melebihi total sisa tagihan yang dipilih. Jika tidak valid, tidak ada data yang tersimpan.
- **BR-05 dan SC-06 (keputusan Q-02)**: satu pembayaran untuk beberapa tagihan disimpan sebagai satu `Pembayaran` dengan beberapa `AlokasiPembayaran`, satu per tagihan. Alokasi dimulai dari periode tertua. `transaksiId` tidak dipakai.
- **BR-14 dan FR-27**: tidak boleh ada tagihan ganda untuk (penghuni, periode). Pemeriksaan dilakukan di logika dan dijaga oleh constraint `UNIQUE` di Room.
- **BR-12**: kamar dengan penghuni aktif tidak boleh dihapus. Kamar dengan riwayat diarsipkan (`isArsip`), kamar tanpa riwayat dihapus permanen.
- **BR-08**: perubahan jatuh tempo default hanya berlaku untuk penghuni baru. Rentang 1–28.
- **BR-09**: notifikasi pengingat berupa satu ringkasan per hari, hanya untuk tagihan belum lunas yang jatuh tempo dalam N hari (default H-3) atau sudah lewat, termasuk milik penghuni yang sudah check-out (keputusan Q-09).
- **BR-11**: rekap pemasukan dihitung dari `tanggalBayar` di bulan terpilih. Total sisa tagihan ditampilkan terpisah.
- **BR-16 dan BR-17 (keputusan Q-11)**: tombol WhatsApp tampil untuk tagihan belum lunas, termasuk milik penghuni yang sudah check-out tetapi menunggak. WhatsApp hanya dibuka untuk nomor HP yang valid; jika tidak valid, sistem meminta pemilik melengkapi nomor. Aplikasi hanya membuka WhatsApp, tidak mengirim otomatis. Waktu terakhir diingatkan dicatat saat WhatsApp dibuka.

## 6. Pertanyaan terbuka dari PRD (perlu keputusan tim)

PRD belum menjawab hal-hal berikut. Putuskan bersama sebelum fitur terkait dikerjakan, lalu catat keputusannya di bawah.

| ID | Pertanyaan | Fitur terkait | Keputusan |
|---|---|---|---|
| Q-01 | Jika check-in terjadi setelah tanggal jatuh tempo penghuni di bulan itu (mis. masuk 20 Jan, jatuh tempo tanggal 5), tagihan pertama jatuh temponya kapan? Contoh PRD hanya mencakup tanggal masuk ≤ jatuh tempo | F-02, F-11 | **B dengan aturan.** Tagihan pertama dibuat saat check-in. Jika tanggal jatuh tempo di bulan check-in belum lewat, tagihan pertama jatuh tempo pada tanggal itu. Jika sudah lewat, jatuh tempo pada hari check-in. Tagihan berikutnya mengikuti tanggal jatuh tempo bulanan. Tanpa prorata. Formulir check-in menampilkan petunjuk agar pemilik mempertimbangkan menyamakan jatuh tempo dengan tanggal masuk |
| Q-02 | ERD memuat entitas `AlokasiPembayaran`, sementara BR-05 memecah pembayaran menjadi beberapa catatan `Pembayaran` dengan `transaksiId` sama (setiap catatan sudah punya `tagihanId`). Apakah `AlokasiPembayaran` tetap dibuat atau cukup `transaksiId`? | F-03 | **A.** Tabel `AlokasiPembayaran` dipakai (satu `Pembayaran`, banyak alokasi). `transaksiId` tidak dipakai. Alokasi dimulai dari tagihan dengan periode tertua. Lihat §4 |
| Q-03 | Pembayaran yang nominalnya melebihi sisa ditolak (BR-13). Bagaimana jika penghuni membayar di muka untuk bulan yang tagihannya belum dibuat? | F-03, F-11 | **A.** Bayar di muka tidak boleh. Nominal maksimal sama dengan total sisa tagihan yang dipilih (BR-13). Bayar di muka dicatat sebagai pengembangan lanjutan |
| Q-04 | Tagihan periode berikutnya dibuat tepat saat siklus baru mulai atau beberapa hari sebelumnya? | F-11 | **B (varian).** Tagihan periode P dibuat oleh worker atau saat aplikasi dibuka, pada tanggal yang lebih awal di antara tanggal 1 bulan P dan (jatuh tempo P dikurangi `hariSebelum`). Pembuatan idempoten, tidak ada duplikat (BR-14). Alasan: SC-05 dan SC-15 membutuhkan tagihan Februari sudah ada pada 10 dan 12 Februari. Tombol "Buat Tagihan" hanya ada di build debug (keputusan D-02) |

## 7. Class diagram (diperbarui seiring implementasi)

```mermaid
classDiagram
    class KamarRepository {
        <<interface>>
        +observeKamar(termasukArsip) Flow
        +observeKamarById(id) Flow
        +isNomorKamarDipakai(nomorKamar) Boolean
        +tambah(kamar) Long
        +ubah(kamar)
        +arsipkan(id)
        +hapusPermanen(id)
    }
    class KamarRepositoryImpl
    class FakeKamarRepository
    KamarRepository <|.. KamarRepositoryImpl
    KamarRepository <|.. FakeKamarRepository
    KamarRepositoryImpl --> KamarDao

    class PenghuniRepository { <<interface>> }
    class TagihanRepository {
        <<interface>>
        +tambahJikaBelumAda(tagihan) Long?
    }
    class PembayaranRepository {
        <<interface>>
        +simpan(pembayaran, alokasi) Long
    }
    class SettingsRepository {
        <<interface>>
        +pengaturan Flow
        +perbarui(transform)
    }
    PenghuniRepository <|.. PenghuniRepositoryImpl
    PenghuniRepository <|.. FakePenghuniRepository
    TagihanRepository <|.. TagihanRepositoryImpl
    TagihanRepository <|.. FakeTagihanRepository
    PembayaranRepository <|.. PembayaranRepositoryImpl
    PembayaranRepository <|.. FakePembayaranRepository
    SettingsRepository <|.. SettingsDataStore
    SettingsRepository <|.. FakeSettingsRepository

    class KostDatabase {
        <<abstract>>
        +kamarDao() KamarDao
        +penghuniDao() PenghuniDao
        +tagihanDao() TagihanDao
        +pembayaranDao() PembayaranDao
        +alokasiPembayaranDao() AlokasiPembayaranDao
    }
    RoomDatabase <|-- KostDatabase

    class BaseViewModel {
        <<abstract>>
        -_events Channel
        +events Flow~UiEvent~
        #launchSafely(onError, block) Job
        #kirimEvent(event)
    }
    ViewModel <|-- BaseViewModel
    class UiEvent { <<sealed>> }
    UiEvent <|-- TampilkanPesan
    UiEvent <|-- Navigasi
    UiEvent <|-- Kembali
    BaseViewModel --> UiEvent

    class Screen { <<sealed>> +route String }
    Screen <|-- Beranda
    Screen <|-- Kamar
    Screen <|-- Tagihan
    Screen <|-- Rekap
    Screen <|-- Pengaturan
    class TabUtama { <<enumeration>> }
    TabUtama --> Screen

    class Tagihan
    class Pembayaran
    class AlokasiPembayaran
    Pembayaran "1" *-- "1..*" AlokasiPembayaran
    AlokasiPembayaran "*" --> "1" Tagihan

    %% F-01 Manajemen kamar
    class TransactionRunner {
        <<interface>>
        +jalankan(block) T
    }
    TransactionRunner <|.. RoomTransactionRunner
    TransactionRunner <|.. FakeTransactionRunner
    RoomTransactionRunner --> KostDatabase

    class SimpanKamar {
        +invoke(InputKamar) HasilSimpanKamar
        +normalisasiNomorKamar(input)$ String
        +parseTarif(input)$ Long?
    }
    class HapusAtauArsipkanKamar {
        +invoke(kamarId) HasilHapusKamar
    }
    class HasilSimpanKamar { <<sealed>> }
    HasilSimpanKamar <|-- Berhasil
    HasilSimpanKamar <|-- Gagal
    class HasilHapusKamar { <<sealed>> }
    HasilHapusKamar <|-- DitolakAdaPenghuniAktif
    HasilHapusKamar <|-- Diarsipkan
    HasilHapusKamar <|-- DihapusPermanen
    class GalatKamar { <<enumeration>> }
    class FilterKamar { <<enumeration>> }
    class TampilanKamar { <<enumeration>> }
    class StatusDenah {
        <<enumeration>>
        +dari(statusKamar, statusTagihanTerburuk)$ StatusDenah
    }
    class KamarDenganPenghuni {
        +kamar Kamar
        +penghuniAktif Penghuni?
        +status StatusKamar
    }
    SimpanKamar --> KamarRepository
    SimpanKamar --> PenghuniRepository
    SimpanKamar --> TransactionRunner
    SimpanKamar ..> HasilSimpanKamar
    HapusAtauArsipkanKamar --> KamarRepository
    HapusAtauArsipkanKamar --> PenghuniRepository
    HapusAtauArsipkanKamar --> TransactionRunner
    HapusAtauArsipkanKamar ..> HasilHapusKamar

    class KamarListViewModel {
        -_uiState MutableStateFlow
        +uiState StateFlow~KamarListUiState~
        +pilihFilter(filter)
        +ubahKueri(kueri)
        +pilihTampilan(tampilan)
    }
    class DetailKamarViewModel {
        -_uiState MutableStateFlow
        +uiState StateFlow~DetailKamarUiState~
        +hapus()
    }
    class FormKamarViewModel {
        -_uiState MutableStateFlow
        +uiState StateFlow~FormKamarUiState~
        +simpan()
    }
    BaseViewModel <|-- KamarListViewModel
    BaseViewModel <|-- DetailKamarViewModel
    BaseViewModel <|-- FormKamarViewModel
    KamarListViewModel ..> KamarDenganPenghuni
    KamarListViewModel ..> FilterKamar
    KamarListViewModel ..> TampilanKamar
    KamarListViewModel ..> StatusDenah
    StatusDenah ..> StatusKamar
    StatusDenah ..> StatusTagihan
    DetailKamarViewModel --> HapusAtauArsipkanKamar
    FormKamarViewModel --> SimpanKamar

    %% F-02 Manajemen penghuni
    class HitungTagihanPertama {
        +invoke(penghuni) Tagihan
        +jatuhTempoPertama(tanggalMasuk, tanggalJatuhTempo)$ LocalDate
    }
    class CheckInPenghuni {
        +invoke(InputCheckIn) HasilCheckIn
        +normalisasiNama(input)$ String
    }
    class CheckOutPenghuni {
        +invoke(penghuniId, tanggalKeluar) HasilCheckOut
        +validasiTanggalKeluar(penghuni, tanggalKeluar)$ GalatCheckOut?
    }
    class HasilCheckIn { <<sealed>> }
    HasilCheckIn <|-- `HasilCheckIn.Berhasil`
    HasilCheckIn <|-- `HasilCheckIn.Gagal`
    HasilCheckIn <|-- DitolakKamarTerisi
    HasilCheckIn <|-- KamarTidakTersedia
    class HasilCheckOut { <<sealed>> }
    HasilCheckOut <|-- `HasilCheckOut.Berhasil`
    HasilCheckOut <|-- `HasilCheckOut.Gagal`
    HasilCheckOut <|-- PenghuniTidakAktif
    class GalatCheckIn { <<enumeration>> }
    class GalatCheckOut { <<enumeration>> }
    class TagihanDenganSisa {
        +tagihan Tagihan
        +totalDibayar Long
        +sisa Long
        +belumLunas Boolean
    }
    class PhoneNumberFormatter {
        <<object>>
        +keFormat62(input) String?
        +keFormatLokal(input) String?
        +isValid(input) Boolean
    }
    CheckInPenghuni --> KamarRepository
    CheckInPenghuni --> PenghuniRepository
    CheckInPenghuni --> TagihanRepository
    CheckInPenghuni --> TransactionRunner
    CheckInPenghuni --> HitungTagihanPertama
    CheckInPenghuni ..> PhoneNumberFormatter
    CheckInPenghuni ..> HasilCheckIn
    CheckOutPenghuni --> PenghuniRepository
    CheckOutPenghuni --> TransactionRunner
    CheckOutPenghuni ..> HasilCheckOut
    TagihanDenganSisa --> Tagihan

    class CheckInViewModel {
        -_uiState MutableStateFlow
        +uiState StateFlow~CheckInUiState~
        +simpan()
    }
    class CheckOutViewModel {
        -_uiState MutableStateFlow
        +uiState StateFlow~CheckOutUiState~
        +mintaKonfirmasi()
        +konfirmasi()
        +batalKonfirmasi()
    }
    class DetailPenghuniViewModel {
        -_uiState MutableStateFlow
        +uiState StateFlow~DetailPenghuniUiState~
    }
    BaseViewModel <|-- CheckInViewModel
    BaseViewModel <|-- CheckOutViewModel
    BaseViewModel <|-- DetailPenghuniViewModel
    CheckInViewModel --> CheckInPenghuni
    CheckOutViewModel --> CheckOutPenghuni
    CheckOutViewModel ..> TagihanDenganSisa
    DetailPenghuniViewModel ..> TagihanDenganSisa

    %% F-04 Pemantauan tunggakan
    class PenyediaTanggal {
        <<interface>>
        +hariIni() LocalDate
        +sekarang() LocalDateTime
    }
    PenyediaTanggal <|.. PenyediaTanggalSistem
    PenyediaTanggal <|.. FakePenyediaTanggal
    class HitungStatusTagihan {
        +invoke(TagihanDenganSisa, hariIni) StatusTagihan
        +akanJatuhTempo(item, hariIni, hariSebelum) Boolean
        +statusTerburuk(daftar, hariIni) StatusTagihan?
    }
    class FilterTagihan { <<enumeration>> }
    class StatusTagihan { <<enumeration>> }
    class TagihanViewModel {
        -_uiState MutableStateFlow
        +uiState StateFlow~TagihanUiState~
        +pilihFilter(filter)
    }
    BaseViewModel <|-- TagihanViewModel
    TagihanViewModel --> HitungStatusTagihan
    TagihanViewModel --> PenyediaTanggal
    TagihanViewModel ..> FilterTagihan
    KamarListViewModel --> HitungStatusTagihan
    DetailPenghuniViewModel --> HitungStatusTagihan
    HitungStatusTagihan ..> StatusTagihan

    %% Beranda (irisan 1, keputusan D-05)
    class HitungRingkasanBeranda {
        +invoke(MasukanBeranda, hariIni) RingkasanBeranda
        +pembayaranTerbaru(daftar) List~Pembayaran~
    }
    class RingkasanBeranda { <<data class>> }
    class MasukanBeranda { <<data class>> }
    class BerandaViewModel {
        -_uiState MutableStateFlow
        +uiState StateFlow~BerandaUiState~
    }
    BaseViewModel <|-- BerandaViewModel
    BerandaViewModel --> HitungRingkasanBeranda
    BerandaViewModel --> PenyediaTanggal
    HitungRingkasanBeranda --> HitungStatusTagihan
    HitungRingkasanBeranda ..> MasukanBeranda
    HitungRingkasanBeranda ..> RingkasanBeranda

    %% F-11 Pembuatan tagihan otomatis
    class BuatTagihanBerkala {
        +invoke(hariIni) HasilBuatTagihan
        +tanggalPembuatan(periode, tanggalJatuhTempo, hariSebelum)$ LocalDate
        +periodeYangSudahWaktunya(penghuni, hariIni, hariSebelum)$ List~YearMonth~
    }
    class HasilBuatTagihan {
        +tagihanBaru List~Tagihan~
        +jumlahDibuat Int
    }
    class TagihanBerkalaWorker {
        +doWork() Result
    }
    class PenjadwalTagihanBerkala {
        +jadwalkanBerkala()
        +jalankanSekarang()
    }
    CoroutineWorker <|-- TagihanBerkalaWorker
    BuatTagihanBerkala --> PenghuniRepository
    BuatTagihanBerkala --> TagihanRepository
    BuatTagihanBerkala --> SettingsRepository
    BuatTagihanBerkala --> TransactionRunner
    BuatTagihanBerkala ..> HasilBuatTagihan
    TagihanBerkalaWorker --> BuatTagihanBerkala
    TagihanBerkalaWorker --> PenyediaTanggal
    PenjadwalTagihanBerkala ..> TagihanBerkalaWorker
    TagihanViewModel --> BuatTagihanBerkala

    %% F-03 Pencatatan pembayaran
    class CatatPembayaran {
        +invoke(penghuniId, tagihanDipilih, nominal, tanggalBayar, metode) HasilCatatPembayaran
        +validasi(dipilih, nominal, tanggalBayar)$ GalatPembayaran
        +alokasikan(dipilih, nominal)$ List~AlokasiPembayaran~
    }
    class GalatPembayaran {
        <<enumeration>>
        TAGIHAN_BELUM_DIPILIH
        NOMINAL_TIDAK_POSITIF
        NOMINAL_MELEBIHI_SISA
        TANGGAL_BAYAR_KOSONG
    }
    class HasilCatatPembayaran {
        <<sealed>>
    }
    class CatatPembayaranViewModel {
        +uiState StateFlow~CatatPembayaranUiState~
        +pilihTagihan(id)
        +ubahNominal(nilai)
        +simpan()
    }
    class CatatPembayaranUiState
    HasilCatatPembayaran <|-- Berhasil
    HasilCatatPembayaran <|-- Gagal
    BaseViewModel <|-- CatatPembayaranViewModel
    CatatPembayaran --> TagihanRepository
    CatatPembayaran --> PembayaranRepository
    CatatPembayaran --> TransactionRunner
    CatatPembayaran ..> GalatPembayaran
    CatatPembayaran ..> HasilCatatPembayaran
    CatatPembayaranViewModel --> CatatPembayaran
    CatatPembayaranViewModel ..> CatatPembayaranUiState
    DetailPenghuniViewModel --> PembayaranRepository

    %% F-10 Backup dan Restore JSON
    class BackupRepository {
        <<interface>>
        +ambilDataBackup() BackupData
        +pulihkanData(backupData)
    }
    class BackupRepositoryImpl
    class FakeBackupRepository
    BackupRepository <|.. BackupRepositoryImpl
    BackupRepository <|.. FakeBackupRepository

    class BackupData
    class EksporBackupJson {
        +invoke() HasilBackup
    }
    class ImporBackupJson {
        +invoke(jsonContent) HasilRestore
    }
    class ValidasiBackupJson {
        +invoke(jsonContent) HasilValidasiBackup
    }
    class BackupJsonSerializer {
        <<object>>
        +serialize(backupData)$ String
        +deserialize(jsonString)$ BackupData
    }
    class HasilBackup { <<sealed>> }
    class HasilRestore { <<sealed>> }
    class HasilValidasiBackup { <<sealed>> }
    class BackupCard {
        +BackupCard()
        +BackupCardContent()
    }

    EksporBackupJson --> BackupRepository
    EksporBackupJson ..> BackupJsonSerializer
    EksporBackupJson ..> HasilBackup
    ImporBackupJson --> BackupRepository
    ImporBackupJson ..> BackupJsonSerializer
    ImporBackupJson ..> HasilRestore
    ValidasiBackupJson ..> BackupJsonSerializer
    ValidasiBackupJson ..> HasilValidasiBackup
    BackupRepositoryImpl --> KostDatabase
    BackupRepositoryImpl --> SettingsRepository
    BackupRepositoryImpl --> TransactionRunner

    class BackupViewModel {
        -_uiState MutableStateFlow
        +uiState StateFlow~BackupUiState~
        +mulaiEkspor(onBerhasilEkspor)
        +pilihBerkasRestore(kontenJson, namaBerkas)
        +konfirmasiRestore()
        +batalkanKonfirmasi()
    }
    BaseViewModel <|-- BackupViewModel
    BackupViewModel --> EksporBackupJson
    BackupViewModel --> ImporBackupJson
    BackupViewModel --> ValidasiBackupJson
    BackupCard --> BackupViewModel

    %% F-06 Foto bukti pembayaran
    class PenyimpananFotoBukti {
        <<interface>>
        +buatPathBaru() String
        +salinDariStream(InputStream) String?
        +fileAda(path) Boolean
        +hapus(path)
    }
    PenyimpananFotoBukti <|.. PenyimpananFotoBuktiAndroid
    PenyimpananFotoBukti <|.. FakePenyimpananFotoBukti
    class DetailPembayaranViewModel
    BaseViewModel <|-- DetailPembayaranViewModel
    CatatPembayaranViewModel --> PenyimpananFotoBukti
    DetailPembayaranViewModel --> PenyimpananFotoBukti
    %% F-12 Pengingat WhatsApp
    class PratinjauWhatsApp {
        <<sealed interface>>
    }
    class Siap
    class NomorTidakValid
    class SudahLunas
    class TidakDitemukan
    PratinjauWhatsApp <|.. Siap
    PratinjauWhatsApp <|.. NomorTidakValid
    PratinjauWhatsApp <|.. SudahLunas
    PratinjauWhatsApp <|.. TidakDitemukan
    class SiapkanPengingatWhatsApp {
        +invoke(tagihanId) PratinjauWhatsApp
    }
    class SusunPesanWhatsApp {
        +invoke(status, pengaturan, data) String
        +isiPlaceholder(template, data) String
    }
    class DataPesanWhatsApp
    class CatatWaktuDiingatkan {
        +invoke(tagihanId) Boolean
    }
    class TautanWhatsApp {
        <<object>>
        +buat(nomor62, pesan) String
    }
    class PratinjauWhatsAppViewModel {
        -_uiState MutableStateFlow
        +uiState StateFlow~PratinjauWhatsAppUiState~
        +catatDiingatkan()
    }
    BaseViewModel <|-- PratinjauWhatsAppViewModel
    PratinjauWhatsAppViewModel --> SiapkanPengingatWhatsApp
    PratinjauWhatsAppViewModel --> CatatWaktuDiingatkan
    SiapkanPengingatWhatsApp ..> PratinjauWhatsApp
    SiapkanPengingatWhatsApp --> TagihanRepository
    SiapkanPengingatWhatsApp --> PembayaranRepository
    SiapkanPengingatWhatsApp --> PenghuniRepository
    SiapkanPengingatWhatsApp --> KamarRepository
    SiapkanPengingatWhatsApp --> SettingsRepository
    SiapkanPengingatWhatsApp --> HitungStatusTagihan
    SiapkanPengingatWhatsApp --> SusunPesanWhatsApp
    SiapkanPengingatWhatsApp --> PenyediaTanggal
    SusunPesanWhatsApp ..> DataPesanWhatsApp
    CatatWaktuDiingatkan --> TagihanRepository
    CatatWaktuDiingatkan --> PenyediaTanggal

    %% F-08 Pengaturan dan Notifikasi
    class JadwalPengingat {
        <<interface>>
        +jadwalkanPengingatHarian(jamNotifikasi)
        +batalkanPengingatHarian()
        +jalankanSekarang()
    }
    JadwalPengingat <|.. PenjadwalPengingat
    JadwalPengingat <|.. FakeJadwalPengingat
    class PeriksaDanKirimPengingat {
        +invoke() HasilPengingat
        +daftarPengingat() List~ItemPengingat~
    }
    class PengaturanViewModel {
        -_uiState MutableStateFlow
        +uiState StateFlow~PengaturanUiState~
        +ubahTema(tema)
        +ubahPengingatAktif(aktif)
    }
    class NotifikasiViewModel {
        -_uiState MutableStateFlow
        +uiState StateFlow~NotifikasiUiState~
        +muatNotifikasi()
    }
    BaseViewModel <|-- PengaturanViewModel
    BaseViewModel <|-- NotifikasiViewModel
    PengaturanViewModel --> SettingsRepository
    PengaturanViewModel --> JadwalPengingat
    NotifikasiViewModel --> PeriksaDanKirimPengingat
    Screen <|-- Notifikasi
```

Turunan `Screen` lain (`DetailKamar`, `FormKamar`, `CheckIn`, `CheckOut`, `DetailPenghuni`, `CatatPembayaran`, `DetailPembayaran`, `Backup`) tidak digambar agar diagram tetap terbaca. Subclass `BaseViewModel` ditambahkan oleh pemilik fitur.

Tambahkan kelas baru ke diagram ini setiap kali sebuah fitur selesai.
