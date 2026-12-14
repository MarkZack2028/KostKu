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

## 2. Struktur paket (usulan)

Nama paket induk menyesuaikan saat proyek Android dibuat (di sini ditulis `com.kostku`).

```
com.kostku
├─ data
│  ├─ local
│  │  ├─ KostDatabase.kt
│  │  ├─ entity/     KamarEntity, PenghuniEntity, TagihanEntity, PembayaranEntity
│  │  └─ dao/        KamarDao, PenghuniDao, TagihanDao, PembayaranDao
│  ├─ preferences/   SettingsDataStore
│  └─ repository/    KamarRepositoryImpl, PenghuniRepositoryImpl, ...
├─ domain
│  ├─ model/         Kamar, Penghuni, Tagihan, Pembayaran, StatusKamar, StatusTagihan, ...
│  ├─ repository/    KamarRepository, PenghuniRepository, TagihanRepository, PembayaranRepository, SettingsRepository
│  └─ usecase/       HitungStatusTagihan, BuatTagihanOtomatis, AlokasikanPembayaran, ...
├─ ui
│  ├─ base/          BaseViewModel
│  ├─ navigation/    Screen (sealed), KostKuNavHost
│  ├─ theme/         Color, Type, Theme
│  ├─ components/    komponen Composable yang dipakai bersama
│  └─ kamar/ penghuni/ tagihan/ pembayaran/ rekap/ pengaturan/ backup/
├─ worker/           TagihanWorker, PengingatWorker, NotificationHelper
└─ util/             Extensions, PhoneNumberFormatter, DateUtils
```

Repositori fake untuk tes dan preview berada di `src/test` atau paket `data/fake`.

## 3. Rencana OOP (untuk Tabel 3)

| Konsep | Rencana |
|---|---|
| Interface | `KamarRepository` (dan interface repository lain dengan pola yang sama) |
| Implementasi #1 | `KamarRepositoryImpl`: memakai Room |
| Implementasi #2 | `FakeKamarRepository`: in-memory, dipakai unit test dan preview |
| Sealed hierarchy | `Screen` (rute navigasi), `UiEvent` |
| Pewarisan | `BaseViewModel` (abstract) diturunkan oleh `KamarListViewModel`, `PenghuniViewModel`, dst. Alasan: penanganan error coroutine dan kanal event satu pintu, supaya tidak diulang di tiap ViewModel |
| Enkapsulasi | `_uiState` private dan `uiState` publik read-only; DAO dan mapper `internal` |
| Null safety | `Penghuni.tanggalKeluar` (null = aktif), `Pembayaran.fotoPath`, `Tagihan.terakhirDiingatkan` ditangani dengan `?.`, `?:`, `let` |

## 4. Model data (ringkasan dari ERD PRD)

| Entitas | Atribut utama | Catatan |
|---|---|---|
| Kamar | id, nomorKamar (unik), tarifBulanan, catatan, isArsip | 1 kamar punya banyak penghuni (riwayat), maksimal 1 aktif |
| Penghuni | id, kamarId, nama, noHp (wajib), tanggalMasuk, tanggalKeluar (null = aktif), tarifSewa, tanggalJatuhTempo (1–28) | 1 penghuni punya banyak tagihan |
| Tagihan | id, penghuniId, periode (`YYYY-MM`), nominal, tanggalJatuhTempo, terakhirDiingatkan (opsional) | `UNIQUE(penghuniId, periode)`. Status tidak disimpan |
| Pembayaran | id, tagihanId, tanggalBayar, nominal (> 0), metode (tunai/transfer), fotoPath (opsional), catatan, transaksiId | `transaksiId` mengelompokkan pembayaran multi-periode |
| AlokasiPembayaran | id, pembayaranId, tagihanId, nominal | Lihat pertanyaan terbuka Q-02 |
| Pengaturan (DataStore) | jatuhTempoDefault, pengingatAktif, hariSebelum, jamNotifikasi, tema, namaKos, templatePesanSebelumJatuhTempo, templatePesanMenunggak | Bukan di Room |

Enum: `StatusKamar { KOSONG, TERISI }` (BR-01), `StatusTagihan { LUNAS, BELUM, MENUNGGAK }` (BR-07), `MetodePembayaran { TUNAI, TRANSFER }`.

## 5. Aturan bisnis yang paling sering salah diimplementasi

- **BR-07 Status tagihan** (dihitung, bukan disimpan):
  - `LUNAS` jika total pembayaran = nominal.
  - `BELUM` jika total < nominal dan hari ini belum melewati jatuh tempo.
  - `MENUNGGAK` jika total < nominal dan hari ini sudah melewati jatuh tempo.
- **BR-13 Validasi nominal**: harus > 0 dan tidak boleh melebihi total sisa tagihan yang dipilih. Jika tidak valid, tidak ada data yang tersimpan.
- **BR-05 dan SC-06**: satu pembayaran untuk beberapa tagihan dipecah menjadi satu catatan per tagihan dengan `transaksiId` yang sama. Alokasi dimulai dari periode tertua.
- **BR-14 dan FR-27**: tidak boleh ada tagihan ganda untuk (penghuni, periode). Pemeriksaan dilakukan di logika dan dijaga oleh constraint `UNIQUE` di Room.
- **BR-12**: kamar dengan penghuni aktif tidak boleh dihapus. Kamar dengan riwayat diarsipkan (`isArsip`), kamar tanpa riwayat dihapus permanen.
- **BR-08**: perubahan jatuh tempo default hanya berlaku untuk penghuni baru. Rentang 1–28.
- **BR-09**: notifikasi pengingat berupa satu ringkasan per hari, hanya untuk tagihan belum lunas yang jatuh tempo dalam N hari (default H-3) atau sudah lewat.
- **BR-11**: rekap pemasukan dihitung dari `tanggalBayar` di bulan terpilih. Total sisa tagihan ditampilkan terpisah.
- **BR-16 dan BR-17**: tombol WhatsApp hanya untuk tagihan belum lunas dan penghuni dengan nomor HP valid (termasuk penghuni yang sudah check-out tetapi menunggak). Aplikasi hanya membuka WhatsApp, tidak mengirim otomatis. Waktu terakhir diingatkan dicatat saat WhatsApp dibuka.

## 6. Pertanyaan terbuka dari PRD (perlu keputusan tim)

PRD belum menjawab hal-hal berikut. Putuskan bersama sebelum fitur terkait dikerjakan, lalu catat keputusannya di bawah.

| ID | Pertanyaan | Fitur terkait | Keputusan |
|---|---|---|---|
| Q-01 | Jika check-in terjadi setelah tanggal jatuh tempo penghuni di bulan itu (mis. masuk 20 Jan, jatuh tempo tanggal 5), tagihan pertama jatuh temponya kapan? Contoh PRD hanya mencakup tanggal masuk ≤ jatuh tempo | F-02, F-11 | _belum diputuskan_ |
| Q-02 | ERD memuat entitas `AlokasiPembayaran`, sementara BR-05 memecah pembayaran menjadi beberapa catatan `Pembayaran` dengan `transaksiId` sama (setiap catatan sudah punya `tagihanId`). Apakah `AlokasiPembayaran` tetap dibuat atau cukup `transaksiId`? | F-03 | _belum diputuskan_ |
| Q-03 | Pembayaran yang nominalnya melebihi sisa ditolak (BR-13). Bagaimana jika penghuni membayar di muka untuk bulan yang tagihannya belum dibuat? | F-03, F-11 | _belum diputuskan_ |
| Q-04 | Tagihan periode berikutnya dibuat tepat saat siklus baru mulai atau beberapa hari sebelumnya? | F-11 | _belum diputuskan_ |

## 7. Class diagram (diperbarui seiring implementasi)

```mermaid
classDiagram
    class KamarRepository {
        <<interface>>
        +observeKamar() Flow
        +tambah(kamar)
        +ubah(kamar)
        +hapusAtauArsip(id)
    }
    class KamarRepositoryImpl
    class FakeKamarRepository
    KamarRepository <|.. KamarRepositoryImpl
    KamarRepository <|.. FakeKamarRepository

    class BaseViewModel {
        <<abstract>>
        #launchSafely(block)
        +events: Flow
    }
    class KamarListViewModel
    class PenghuniViewModel
    BaseViewModel <|-- KamarListViewModel
    BaseViewModel <|-- PenghuniViewModel
    KamarListViewModel --> KamarRepository
```

Tambahkan kelas baru ke diagram ini setiap kali sebuah fitur selesai.
