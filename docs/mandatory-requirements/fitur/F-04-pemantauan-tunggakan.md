# Bukti Requirement: F-04 Pemantauan Tunggakan

- Tanggal: 2026-12-17
- Pengerja: Dzakki Naufal Hanif
- Branch/commit: `feature/F-04-tunggakan`, commit `41daf04 feat(F-04): hitung status tagihan dan layar pemantauan tunggakan`, masuk `main` lewat PR #6 (`f22ed88`)
- FR/BR/SC terkait: FR-11, FR-29, FR-35 (filter); BR-07; SC-05, SC-08; keputusan D-01, D-06, Q-09, Q-10; UC-07 (A1, A2), UC-01 A1

## Ringkasan fitur
F-04 menghitung status setiap tagihan (LUNAS, BELUM, MENUNGGAK) dan sisanya, lalu menampilkannya di tab Tagihan (dengan ringkasan dan filter), di Detail Penghuni, dan sebagai badge status terburuk di Daftar Kamar. Status tidak disimpan di database. Ia dihitung setiap tampil dari nominal, total pembayaran, dan tanggal hari ini, sehingga berubah sendiri setelah jatuh tempo lewat. Tagihan penghuni yang sudah check-out tetap tampil karena masih bisa dibayar (BR-04).

## Kontribusi ke 2.1 OOP
| Konsep | Ada di fitur ini? | Class / file | Alasan satu kalimat |
|---|---|---|---|
| Interface / abstract class | Ya | `PenyediaTanggal` (`util/PenyediaTanggal.kt`) | Tanggal "hari ini" diambil lewat kontrak, sehingga status tagihan bisa dites pada tanggal mana pun. |
| Implementasi konkret | Ya (2) | `PenyediaTanggalSistem` (`util/PenyediaTanggal.kt`) dan `FakePenyediaTanggal` (`data/fake/FakePenyediaTanggal.kt`) | Yang pertama membaca jam perangkat di aplikasi, yang kedua memakai tanggal yang diatur sendiri di unit test ViewModel (`KamarListViewModelTest`). |
| Inheritance (base → subclass) | Ya (memakai) | `BaseViewModel` → `TagihanViewModel` (`ui/tagihan/`) | Penanganan galat coroutine dan kanal event cukup ditulis sekali di induk. |
| Visibility modifier | Ya | `TagihanViewModel` (`private val _uiState`, `private val _filter`), `urutanTampil` (private, top-level) | Layar hanya bisa membaca `StateFlow`, dan aturan urutan daftar tidak bisa dipanggil dari luar. |
| Null safety | Ya | `HitungStatusTagihan.statusTerburuk()` mengembalikan `StatusTagihan?`; `TagihanViewModel` memakai `?: return@mapNotNull null` | Kamar tanpa tagihan atau tagihan tanpa penghuni ditangani tanpa `!!`. |

### Interface / abstract class dan implementasi konkret
- Potongan kode (`util/PenyediaTanggal.kt` dan `data/fake/FakePenyediaTanggal.kt`):
  ```kotlin
  interface PenyediaTanggal {
      fun hariIni(): LocalDate
  }

  class PenyediaTanggalSistem @Inject constructor() : PenyediaTanggal {
      override fun hariIni(): LocalDate = LocalDate.now()
  }

  class FakePenyediaTanggal(var tanggal: LocalDate) : PenyediaTanggal {
      override fun hariIni(): LocalDate = tanggal
  }
  ```
- Cara menjelaskan: Status MENUNGGAK bergantung pada tanggal hari ini. Kalau kami memanggil `LocalDate.now()` langsung, tes harus menunggu tanggal berubah. Karena itu tanggal diambil lewat interface `PenyediaTanggal`. Di aplikasi Hilt memasang `PenyediaTanggalSistem` (lewat `WaktuModule`). Di unit test ViewModel kami memasang `FakePenyediaTanggal` yang dikunci ke 12 Februari 2027, jadi badge kamar selalu sama. Aturan statusnya sendiri, `HitungStatusTagihan`, menerima tanggal sebagai parameter, sehingga `HitungStatusTagihanTest` bisa menguji 15 dan 16 Februari langsung.

### Inheritance
- Potongan kode (`ui/tagihan/TagihanViewModel.kt`):
  ```kotlin
  @HiltViewModel
  class TagihanViewModel @Inject constructor(
      tagihanRepository: TagihanRepository,
      pembayaranRepository: PembayaranRepository,
      private val hitungStatusTagihan: HitungStatusTagihan,
      private val penyediaTanggal: PenyediaTanggal,
      ...
  ) : BaseViewModel() {
  ```
- Cara menjelaskan: Semua ViewModel di aplikasi ini turunan `BaseViewModel`. Induknya menyediakan `launchSafely`, yaitu `try/catch` coroutine yang mengubah galat menjadi pesan di layar, dan kanal `UiEvent`. Jadi `TagihanViewModel` tidak perlu menulis ulang penanganan galat, dan hierarkinya ada alasannya, bukan sekadar pewarisan.

### Visibility modifier
- Potongan kode (`ui/tagihan/TagihanViewModel.kt`):
  ```kotlin
  private val _filter = MutableStateFlow(FilterTagihan.SEMUA)
  private val _uiState = MutableStateFlow(TagihanUiState())
  val uiState: StateFlow<TagihanUiState> = _uiState.asStateFlow()
  ```
- Cara menjelaskan: Yang bisa diubah (`MutableStateFlow`) kami buat `private`, dan ke luar hanya diberikan `StateFlow` yang tidak bisa diubah. Jadi layar hanya bisa meminta perubahan lewat fungsi seperti `pilihFilter()`, dan alurnya satu arah.

### Null safety
- Potongan kode (`domain/usecase/HitungStatusTagihan.kt` dan `ui/tagihan/TagihanViewModel.kt`):
  ```kotlin
  fun statusTerburuk(daftar: List<TagihanDenganSisa>, hariIni: LocalDate): StatusTagihan? =
      daftar.map { invoke(it, hariIni) }.maxByOrNull { it.tingkatKeparahan() }

  val pemilik = penghuniPerId[item.tagihan.penghuniId] ?: return@mapNotNull null
  ```
- Cara menjelaskan: Kamar yang belum punya tagihan memang tidak punya status, jadi fungsinya mengembalikan `StatusTagihan?` dan layar memutuskan apa yang ditampilkan. Tagihan yang pemiliknya tidak ditemukan dilewati dengan `?: return@mapNotNull null`, tanpa `!!`.

## Kontribusi ke 2.2 Coverage Checklist
| No | Topik | Class / file / fungsi di fitur ini | Cara menjelaskan |
|---|---|---|---|
| 1 | Kotlin essentials | `HitungStatusTagihan.invoke` (`when` tiga cabang), `akanJatuhTempo` (`if`, return awal) | Status ditentukan oleh `when` berurutan: lunas dulu, lalu lewat jatuh tempo, selain itu belum. |
| 2 | OOP | `PenyediaTanggal` dan dua implementasinya, `BaseViewModel` → `TagihanViewModel`, `override fun hariIni()` | Interface dan override dipakai agar tanggal bisa diganti saat tes. |
| 3 | Data class, enum, collections | `TagihanItemUi`, `TagihanUiState` (data class), `FilterTagihan` (enum dengan fungsi `cocok`), `associateBy`, `associate`, `associateWith`, `count` di `TagihanViewModel` | Satu kartu tagihan dibungkus data class, dan filter adalah enum yang tahu sendiri cara mencocokkan status. |
| 4 | Lambda, higher-order, map/filter/sortedBy | `TagihanViewModel` (`filter`, `sortedWith(urutanTampil)`, `sumOf`, `mapNotNull`), `HitungStatusTagihan.statusTerburuk` (`map`, `maxByOrNull`), `StatusTagihan.tingkatKeparahan()` (extension) | Daftar disaring dan diurutkan dengan lambda, menunggak paling atas. |
| 6 | Layout, Material 3 | `ui/tagihan/TagihanScreen.kt` (`Scaffold`, `TopAppBar`, `Card`, `FilterChip`, `Row`, `Column`) | Layar dirangkai dari komponen Material 3 dengan jarak dari `Dimens`. |
| 8 | LazyColumn / LazyRow, Card | `TagihanContent` (`LazyColumn`), `ChipFilter` (`LazyRow` dari `FilterChip`), `KartuTagihan` (`Card`) | Daftar tagihan bisa panjang, jadi memakai `LazyColumn`, dan chip filter digulir ke samping. |
| 9 | UI/UX, aksesibilitas | `ui/tagihan/TagihanComponents.kt — StatusTagihanBadge` | Status selalu ditulis sebagai teks, tidak hanya warna, dan memakai badge yang sama di tiga layar. |
| 10 | MVVM | `TagihanViewModel` (state dan logika layar), `TagihanScreen`/`TagihanContent` (tampilan), `HitungStatusTagihan` (aturan di domain) | Aturan BR-07 ada di domain, ViewModel menyusun state, Composable hanya menampilkan. |
| 11 | UI State, StateFlow | `TagihanUiState`, `TagihanViewModel.uiState`, `pilihFilter()`, `collectAsStateWithLifecycle()` di `TagihanScreen` | Layar mengirim pilihan filter ke ViewModel, dan state baru mengalir kembali. |
| 13 | Coroutines | `TagihanViewModel` (`combine` lima Flow di dalam `launchSafely`) | Lima sumber data (tagihan, pembayaran, penghuni, kamar, pengaturan) digabung menjadi satu state. |
| 15 | Repository Pattern | `TagihanViewModel` hanya memakai interface `TagihanRepository`, `PembayaranRepository`, `PenghuniRepository`, `KamarRepository`, `SettingsRepository` | ViewModel tidak tahu data berasal dari Room. |
| 17 | DataStore | `TagihanViewModel` membaca `settingsRepository.pengaturan.hariSebelum` | Batas "akan jatuh tempo" mengikuti pengaturan pemilik (Q-10). |
| 20 | Automated test | `HitungStatusTagihanTest` (10 tes), `KamarListViewModelTest` (4 tes) | `HitungStatusTagihanTest` menguji tanggal batas (15 dan 16 Februari), `KamarListViewModelTest` menguji badge kamar dengan `FakePenyediaTanggal`. |
| 21 | Animasi | `ui/components/StatusBadge.kt — StatusBadge` (`animateColorAsState`), dipakai `StatusTagihanBadge` | Warna badge berubah halus saat status berganti. |

## Persiapan tanya jawab
1. **Kenapa status tagihan tidak disimpan di database?** Karena nilainya bergantung pada waktu. Kalau disimpan, harus ada proses yang mengubahnya setiap hari dan bisa salah. Dengan dihitung dari nominal, pembayaran, dan tanggal, status selalu benar (BR-07).
2. **Pada tanggal jatuh tempo itu sendiri, statusnya apa?** Masih BELUM. MENUNGGAK baru mulai sehari setelahnya (`hariIni.isAfter(tanggalJatuhTempo)`). Ini diuji di `SC-05 pada hari jatuh tempo status masih BELUM`.
3. **Apa bedanya "Jatuh tempo" dan MENUNGGAK?** "Jatuh tempo" hanya penanda tampilan untuk tagihan BELUM yang tinggal `hariSebelum` hari lagi (keputusan D-01). Enum `StatusTagihan` tetap tiga nilai.
4. **Kenapa tanggal lewat interface `PenyediaTanggal`?** Supaya ViewModel bisa dites tanpa menunggu waktu: `FakePenyediaTanggal` bisa diatur ke tanggal mana pun. Aturan statusnya sendiri menerima tanggal sebagai parameter, jadi mudah dites pada tanggal batas.
5. **Bagaimana kamar menunjukkan badge status?** `KamarListViewModel` memanggil `HitungStatusTagihan.statusTerburuk()` untuk tagihan penghuni aktif, dengan urutan MENUNGGAK, lalu BELUM, lalu LUNAS (UC-01 A1).
6. **Kenapa tagihan penghuni yang sudah check-out masih muncul?** Tunggakannya tetap harus ditagih (BR-04, FR-34), karena itu ViewModel memakai `observeSemuaPenghuni()`, bukan hanya penghuni aktif.

## Hasil verifikasi
| Perintah | Hasil |
|---|---|
| ./gradlew assembleDebug | BUILD SUCCESSFUL (dijalankan penuh dengan `--rerun-tasks`, tanpa peringatan kompilator) |
| ./gradlew testDebugUnitTest | 99 tes seluruh proyek, 0 gagal, 0 dilewati. Khusus F-04: `HitungStatusTagihanTest` 10 tes dan `KamarListViewModelTest` 4 tes lulus |

## Temuan
- `!!` di kode: tidak ada (seluruh `app/src/main`).
- State yang tidak private: tidak ada (`MutableStateFlow` dan `mutableStateOf` bernama `_...` semuanya `private`).
- Uji manual F-04 sudah dijalankan pada 2026-12-17 dan semuanya lulus (lihat tabel di `docs/features/F-04-pemantauan-tunggakan.md`).
