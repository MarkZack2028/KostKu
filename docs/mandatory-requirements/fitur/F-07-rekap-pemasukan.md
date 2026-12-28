# Bukti Requirement: F-07 Rekap Pemasukan

- Tanggal: 2026-12-28
- Pengerja: Aulia Fakhirah Hendraini (git user: auliafakhirah)
- Branch/commit: `feature/F-07-rekap-pemasukan` (`976603e`, PR #18) & `fix/F-07-navigation` (`b40a33e`, PR #20)
- FR/BR/SC terkait: FR-19, FR-20, FR-21, FR-32, BR-11, SC-11, UC-13, keputusan D-11

## Ringkasan fitur
F-07 menampilkan laporan pemasukan kos per bulan di tab **Laporan** (`Screen.Rekap`). Pemasukan dihitung dari tanggal pembayaran (`tanggalBayar`), termasuk pelunasan tunggakan bulan sebelumnya, sedangkan total sisa tagihan ditampilkan terpisah. Pengguna juga dapat memilih periode bulan/tahun, melihat grafik pemasukan 6 bulan terakhir, melihat rincian alokasi per penghuni/kamar, serta mengurutkan transaksi dari nominal terbesar atau terkecil.

## Kontribusi ke 2.1 OOP
| Konsep | Ada di fitur ini? | Class / file | Alasan satu kalimat |
|---|---|---|---|
| Interface / abstract class | Ya (pakai ulang) | `PembayaranRepository`, `TagihanRepository`, `PenghuniRepository`, `KamarRepository` | Rekap bergantung pada kontrak repository, bukan langsung pada implementasi Room. |
| Implementasi konkret | Ya (pakai ulang) | `*RepositoryImpl` (`data/repository/`) dan `Fake*Repository` (`data/fake/`) | Implementasi Room dipakai di aplikasi dan versi fake in-memory dipakai di tes/preview. |
| Inheritance (base → subclass) | Ya | `BaseViewModel` → `RekapViewModel` (`ui/rekap/RekapViewModel.kt`) | Mewarisi `launchSafely` dan kanal `UiEvent` sehingga penanganan galat tidak ditulis ulang. |
| Visibility modifier | Ya | `RekapViewModel._bulan`, `_urutTerbesar`, `_uiState` | State internal dibuat `private`; UI hanya membaca `uiState: StateFlow<RekapUiState>`. |
| Null safety | Ya | `RekapViewModel.kt` (`?: return@mapNotNull null`), `RekapScreen.kt` (`pembayaran.catatan?.let`) | Menangani data opsional dan relasi yang mungkin tidak ditemukan tanpa operator `!!`. |

### Inheritance (base → subclass)
- Potongan kode (`ui/rekap/RekapViewModel.kt`):
  ```kotlin
  @HiltViewModel
  class RekapViewModel @Inject constructor(
      pembayaranRepository: PembayaranRepository,
      tagihanRepository: TagihanRepository,
      penghuniRepository: PenghuniRepository,
      kamarRepository: KamarRepository,
      penyediaTanggal: PenyediaTanggal,
      private val eksporRekapCsv: EksporRekapCsv
  ) : BaseViewModel() {
  ```
- Cara menjelaskan: `RekapViewModel` mewarisi `BaseViewModel`, yang sudah menyediakan `launchSafely` untuk menangkap galat coroutine dan `events` untuk mengirim pesan snackbar. Dengan begitu `RekapViewModel` cukup fokus pada pengolahan data rekap tanpa mengulang logika penanganan error.

### Visibility modifier
- Potongan kode (`ui/rekap/RekapViewModel.kt`):
  ```kotlin
      private val _bulan = MutableStateFlow(
          YearMonth.from(penyediaTanggal.hariIni())
      )

      private val _urutTerbesar = MutableStateFlow(true)

      private val _uiState = MutableStateFlow(RekapUiState())

      val uiState: StateFlow<RekapUiState> = _uiState.asStateFlow()
  ```
- Cara menjelaskan: Semua `MutableStateFlow` disimpan sebagai `private`, sehingga layar tidak bisa mengubah state secara langsung. Layar hanya menerima `uiState` yang bersifat read-only (`StateFlow`), dan perubahan hanya terjadi lewat fungsi publik `pilihBulan()` dan `ubahUrutan()`.

### Null safety
- Potongan kode (`ui/rekap/RekapViewModel.kt`):
  ```kotlin
                  val rincian = alokasi.mapNotNull { itemAlokasi ->
                      val dataTagihan = tagihanById[itemAlokasi.tagihanId]
                          ?: return@mapNotNull null

                      val dataPenghuni = penghuniById[dataTagihan.penghuniId]
                          ?: return@mapNotNull null

                      val dataKamar = kamarById[dataPenghuni.kamarId]
                          ?: return@mapNotNull null
  ```
- Cara menjelaskan: Saat mencocokkan alokasi dengan tagihan, penghuni, dan kamar, hasil pencarian dari `Map` bisa bernilai `null`. Alih-alih memakai `!!` yang berisiko crash, saya memakai `?: return@mapNotNull null` agar item yang relasinya tidak ditemukan langsung dilewati dengan aman.

## Kontribusi ke 2.2 Coverage Checklist
| No | Topik | Class / file / fungsi di fitur ini | Cara menjelaskan |
|---|---|---|---|
| 1 | Kotlin essentials | `RekapViewModel.kt` (`if/else` urutan terbesar/terkecil); `RekapScreen.kt` (`if/else if/else` loading, kosong, data) | Percabangan dasar dipakai untuk menentukan urutan daftar dan tampilan status layar. |
| 2 | OOP | `BaseViewModel` → `RekapViewModel`; visibility `private` pada `_bulan`, `_urutTerbesar`, `_uiState`; null safety `?:` dan `?.let` | Pewarisan, enkapsulasi, dan null safety diterapkan langsung pada ViewModel rekap. |
| 3 | Data class, enum, companion, extension, collections | `RekapUiState`, `PembayaranRekapUi`, `RincianAlokasiUi`, `GrafikPemasukanUi`; `associateBy`, `sumOf`; `formatRupiah()`, `formatTanggal()` | Data rekap dimodelkan sebagai data class dan diformat memakai extension di `util/Extensions.kt`. |
| 4 | Lambda, higher-order, map/filter/sortedBy, scope functions | `RekapViewModel.kt` (`sortedByDescending`, `sortedBy`, `filter`, `mapNotNull`, `combine`, `flatMapLatest`); `RekapScreen.kt` (`catatan?.let`) | Daftar transaksi diurutkan dengan `sortedBy`/`sortedByDescending`, difilter per bulan, dan dijumlahkan dengan `sumOf`. |
| 5 | Compose basics | `RekapScreen.kt` (`OutlinedButton`, `DropdownMenu`, `DropdownMenuItem`, `onClick`) | Pemilih bulan/tahun dan tombol urutkan nominal menangani interaksi pengguna. |
| 6 | Layout | `RekapScreen.kt — RekapContent` (`Scaffold`, `TopAppBar`, `SnackbarHost`, `Row`, `Column`, `Box`, `Card`) | Menyusun halaman laporan dengan kerangka Material 3. |
| 7 | State | `RekapContent` stateless (state hoisting); `PemilihBulan` (`remember { mutableStateOf(false) }`) | State data dipegang `RekapViewModel`, sedangkan status buka/tutup dropdown lokal di `PemilihBulan`. |
| 8 | LazyColumn, Card, theme | `RekapContent` (`LazyColumn`, `items(key = { it.id })`); `KartuTransaksi`, `RingkasanPemasukan`, `StatistikTambahan`, `GrafikPemasukan` | Transaksi dirender efisien dengan `LazyColumn` dan `key` unik per pembayaran. |
| 10 | MVVM | `RekapScreen.kt` + `RekapViewModel.kt` + `RekapUiState` | Layar hanya menampilkan UI state, pengolahan data sepenuhnya ada di ViewModel. |
| 11 | UI State + StateFlow + UDF | `RekapViewModel._uiState` / `uiState`; `RekapScreen` (`collectAsStateWithLifecycle()`); aksi `pilihBulan()`, `ubahUrutan()` | Alur data satu arah dari ViewModel ke layar melalui `StateFlow`. |
| 12 | Navigation | `Screen.Rekap` (`ui/navigation/Screen.kt`), `KostKuNavHost.kt`, `TabUtama.REKAP` | Tab Laporan terhubung ke rute `Screen.Rekap` (keputusan D-11). |
| 13 | Coroutines & Flow | `RekapViewModel.kt` (`flatMapLatest`, `combine`, `launchSafely`) | Aliran data pembayaran, tagihan, penghuni, dan kamar digabung secara reaktif di coroutine. |
| 15 | Repository Pattern | `RekapViewModel` hanya bergantung pada interface repository dan `PenyediaTanggal` | Data dapat diuji memakai repository fake tanpa mengubah ViewModel. |
| 16 | Room | `PembayaranRepository.observePembayaranAntara`, `observeAlokasi`, `observeTotalDibayarPerTagihan` | Data transaksi dan alokasi dibaca secara reaktif sebagai `Flow` dari Room. |

## Persiapan tanya jawab
1. **Bagaimana total pemasukan bulanan dihitung (BR-11)?**
   - Berdasarkan `tanggalBayar` yang berada di antara tanggal 1 hingga akhir bulan terpilih lewat `observePembayaranAntara()`, bukan berdasarkan periode tagihan. Jadi pelunasan tunggakan bulan lalu yang dibayar di Februari tetap masuk pemasukan Februari.
2. **Kenapa total sisa tagihan ditampilkan terpisah dari total pemasukan?**
   - Sesuai FR-32 dan BR-11, pemasukan adalah uang yang benar-benar diterima di bulan terpilih, sedangkan sisa tagihan adalah uang yang belum terbayar dari seluruh tagihan (`tagihan.denganSisa(totalDibayar).sumOf { it.sisa }`).
3. **Kenapa satu pembayaran multi-periode tidak dihitung ganda?**
   - Karena total pemasukan dijumlahkan dari `pembayaran.nominal`, sedangkan rincian per kamar/penghuni diambil dari `AlokasiPembayaran` hanya untuk ditampilkan di dalam kartu transaksi yang sama.
4. **Kenapa grafik pemasukan menampilkan 6 bulan?**
   - `grafikPemasukanFlow` mengambil rentang pembayaran dari `bulan.minusMonths(5)` sampai akhir `bulan`, lalu mengelompokkannya per `YearMonth` dan menjumlahkannya dengan `sumOf`.
5. **Bagaimana fitur pengurutan transaksi bekerja?**
   - `ubahUrutan()` membalik nilai `MutableStateFlow` `_urutTerbesar`, lalu `combine` otomatis menyusun ulang daftar dengan `sortedByDescending` atau `sortedBy` berdasarkan `nominal`.

## Hasil verifikasi
| Perintah | Hasil |
|---|---|
| ./gradlew assembleDebug | Sukses; BUILD SUCCESSFUL in 1m 40s (2026-12-28) |
| ./gradlew testDebugUnitTest | Sukses; 159 tes lulus, 0 gagal, 0 error (32 test suite, 2026-12-28) |

## Temuan
- `!!` di kode: tidak ada (0 temuan di `app/src/main/java`).
- State yang tidak private: tidak ada (`_bulan`, `_urutTerbesar`, dan `_uiState` di `RekapViewModel` semuanya `private`).
- Catatan kode (aturan `AGENTS.md`):
  - `RekapScreen.kt` masih memiliki warna hex hardcode (`HijauKost`, `HijauMuda`, `AbuAbu`, `LatarAbu` di baris 64–67) dan ukuran `.dp` hardcode (36 titik).
  - Teks UI di `RekapScreen.kt` (kecuali `R.string.aksi_ekspor_csv`) dan pesan snackbar di `RekapViewModel.laporkanHasilEkspor` masih ditulis langsung di kode, belum di `res/values/strings.xml`.
  - Belum ada unit test khusus untuk `RekapViewModel` (unit test yang sudah ada untuk ekspor CSV adalah `domain/usecase/EksporRekapCsvTest.kt` dari F-09).
