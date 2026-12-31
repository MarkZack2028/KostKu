# Bukti Requirement: DENAH Denah Kamar

- Tanggal: 2026-12-31
- Pengerja: MarkZack2028 (git user). Pemilik fitur belum dicatat di `docs/FEATURE_ASSIGNMENT.md`
- Branch/commit: `feature/denah-kamar`, berbasis `ff9030a`. Kode belum di-commit saat laporan ini ditulis
- FR/BR/SC terkait: fitur di luar PRD (usulan T-08, menunggu konfirmasi tim). Memakai FR-01, FR-05, FR-08, FR-11; BR-01 dan BR-07

## Ringkasan fitur
Tab Kamar punya tampilan kedua, yaitu Denah: setiap kamar menjadi kotak berwarna sesuai statusnya (Kosong, Lunas, Belum bayar, Menunggak), dengan legenda jumlah kamar per status. Kotak yang diketuk membesar menjadi layar Detail Kamar dan mengecil lagi saat kembali. Status dihitung dari data yang sudah ada, tanpa tabel atau dependensi baru.

## Kontribusi ke 2.1 OOP
| Konsep | Ada di fitur ini? | Class / file | Alasan satu kalimat |
|---|---|---|---|
| Interface / abstract class | Dipakai, tidak dibuat baru | `KamarRepository`, `PenghuniRepository`, `TagihanRepository`, `PembayaranRepository` (`domain/repository/`) | `KamarListViewModel` bergantung pada kontrak, bukan pada Room. |
| Implementasi konkret | Dipakai, tidak dibuat baru | `KamarRepositoryImpl` (`data/repository/`) dan `FakeKamarRepository` (`data/fake/`) | Aplikasi memakai Room, sedangkan `KamarListViewModelTest` memakai data di memori. |
| Inheritance (base → subclass) | Dipakai, tidak dibuat baru | `BaseViewModel` → `KamarListViewModel` (`ui/kamar/KamarListViewModel.kt`) | Penanganan galat `launchSafely` diwarisi, tidak ditulis ulang. |
| Visibility modifier | Ya | `KamarListViewModel._tampilan` (`private`), `CakupanTransisi` (`private class`, `ui/components/TransisiBersama.kt`), `WarnaDenah` (`private data class`) dan `DenahKamar` (`internal`) di `ui/kamar/DenahKamar.kt` | Detail tampilan dan animasi tidak bisa dipakai sembarangan dari luar. |
| Null safety | Ya | `StatusDenah.dari` (`StatusTagihan?`), `Modifier.batasBersama` (`?: return this`), `PetaRute` di `ui/navigation/KostKuNavHost.kt` (`requireNotNull` dengan pesan) | Setiap nilai yang bisa null punya perlakuan yang jelas, tanpa `!!`. |

### Visibility modifier
- Potongan kode:
  ```kotlin
  private val _tampilan = MutableStateFlow(TampilanKamar.DAFTAR)
  private val _uiState = MutableStateFlow(KamarListUiState())
  val uiState: StateFlow<KamarListUiState> = _uiState.asStateFlow()
  ```
- Cara menjelaskan: Pilihan Daftar atau Denah disimpan di ViewModel dan dibuat private. Layar tidak bisa mengubahnya langsung, hanya bisa memanggil `pilihTampilan`. Hasilnya dibaca layar lewat `uiState`, yang hanya bisa dibaca.

### Null safety
- Potongan kode:
  ```kotlin
  StatusKamar.TERISI -> when (statusTagihanTerburuk) {
      StatusTagihan.MENUNGGAK -> MENUNGGAK
      StatusTagihan.BELUM -> BELUM
      StatusTagihan.LUNAS, null -> LUNAS
  }
  ```
- Cara menjelaskan: Penghuni bisa saja belum punya tagihan, jadi statusnya boleh null. Kasus null itu kami tulis jelas di `when`: kalau tidak ada tagihan, berarti tidak ada yang perlu dibayar, sehingga dianggap lunas. Compiler juga memaksa semua kemungkinan ditangani.

## Kontribusi ke 2.2 Coverage Checklist
| No | Topik | Class / file / fungsi di fitur ini | Cara menjelaskan |
|---|---|---|---|
| 1 | Kotlin essentials | `domain/model/StatusDenah.kt — StatusDenah.dari` (`when` bertingkat) | Fungsi ini menerima status kamar dan status tagihan, lalu mengembalikan satu status untuk kotak. |
| 3 | Data class, enum, companion object, extension function, collections | `StatusDenah` (enum) dengan companion `dari`; `List<StatusDenah>.jumlahPerStatus()` (extension); `TampilanKamar` (enum, `ui/kamar/KamarListViewModel.kt`); `WarnaDenah` (data class) | Enum membuat pilihan status terbatas dan aman. Extension membuat hitungan legenda bisa dipanggil langsung dari daftar. |
| 4 | Lambda, higher-order function | `jumlahPerStatus` (`associateWith`, `count`); parameter `onPilihKamar: (Long) -> Unit` di `DenahKamar` | Untuk setiap status, kami hitung berapa kamar yang cocok. Hasilnya map dari status ke jumlah. |
| 5 | Compose basics | `ui/kamar/KamarListScreen.kt — PilihanTampilan` (`SegmentedButton`, `onClick`); `KotakKamar` (`Surface(onClick)`) | Tombol hanya meneruskan kejadian ke atas lewat lambda, tidak mengubah data sendiri. |
| 6 | Layout | `ui/kamar/DenahKamar.kt — LegendaDenah` (`FlowRow`, `Row`, `Box`), `KotakKamar` (`Column`) | `FlowRow` memindahkan legenda ke baris berikutnya kalau layar sempit. |
| 7 | State hoisting | `DenahKamar(daftar, jumlahPerStatus, onPilihKamar)` tanpa state sendiri | Denah hanya menampilkan data yang diberikan, jadi mudah dipratinjau lewat `DenahKamarPreview`. |
| 8 | LazyVerticalGrid, Material 3 theme | `DenahKamar` (`LazyVerticalGrid`, `GridCells.Adaptive(Dimens.UkuranKotakDenah)`, `items(key)`); `StatusDenah.warna()` memakai `MaterialTheme.kostColors` | Grid hanya membuat kotak yang terlihat, dan jumlah kolomnya menyesuaikan lebar layar. Warnanya diambil dari tema. |
| 9 | UI/UX: accessibility, adaptive layout | `KotakKamar` (teks status), `LegendaDenah`, `GridCells.Adaptive` | Status ditulis sebagai teks selain warna, jadi tetap terbaca oleh orang yang sulit membedakan warna. |
| 10 | MVVM | `KamarListViewModel` + `KamarListScreen` + `StatusDenah` di domain | Aturan status ada di domain, ViewModel menyiapkan data, layar hanya menggambar. |
| 11 | UI State + StateFlow + UDF | `KamarListUiState.tampilan`, `KamarListUiState.jumlahPerStatusDenah`, `KamarListViewModel.pilihTampilan` | Ketukan naik ke ViewModel, lalu state baru turun ke layar. |
| 12 | Navigation Compose | `ui/navigation/KostKuNavHost.kt — PetaRute` (rute `Screen.DetailKamar`, argumen `kamarId`) | Id kamar dari rute juga menjadi kunci animasi, sehingga kotak yang benar yang membesar. |
| 13 | Coroutines | `KamarListViewModel` (`combine` di dalam `launchSafely`) | Data kamar, filter, pencarian, dan pilihan tampilan digabung. Kalau salah satu berubah, layar ikut berubah. |
| 20 | Automated test | `StatusDenahTest` (4 tes); `KamarListViewModelTest` (1 tes baru: `denah menandai kamar menunggak dan legenda tidak terpengaruh filter`) | Aturan status diuji tanpa Android, dan ViewModel diuji dengan repository fake. |
| 21 | Compose animation | `ui/components/TransisiBersama.kt — Modifier.batasBersama` (`sharedBounds`), `SediakanTransisiBersama`; `KostKuNavHost` (`SharedTransitionLayout`); `KotakKamar` (`animateColorAsState`); `DenahKamar` (`animateItem`) | Kotak dan layar detail diberi kunci yang sama, lalu Compose menganimasikan perubahan ukuran di antara keduanya. |

Baris 2 dipenuhi oleh tabel 2.1 di atas. Baris 14 sampai 19 tidak mendapat bukti baru dari fitur ini.

## Persiapan tanya jawab
1. **Kenapa statusnya empat, bukan hanya kosong, lunas, dan menunggak?** Ada kamar yang belum bayar tetapi belum lewat jatuh tempo. Kalau hanya tiga status, kamar itu akan tampil sebagai lunas, padahal belum.
2. **Kenapa status denah tidak disimpan di database?** Status berubah sendiri saat tanggal berganti atau pembayaran masuk (BR-07). Kalau disimpan, nilainya bisa basi, jadi selalu dihitung dari data terbaru.
3. **Bagaimana kotak bisa membesar menjadi layar detail?** Kotak dan layar detail memakai kunci yang sama, misalnya `kamar-5`. `SharedTransitionLayout` mengenali kunci itu dan menganimasikan posisi serta ukurannya.
4. **Apa yang terjadi kalau Detail Kamar dibuka dari tampilan Daftar?** Tidak ada kotak dengan kunci yang sama, jadi layar berpindah tanpa animasi membesar. Fungsinya tetap sama.
5. **Bagaimana kalau kamar kosong, tetapi penghuni lamanya masih menunggak?** Kotaknya tetap Kosong karena status kamar mengikuti penghuni aktif (BR-01). Tunggakan penghuni lama tetap terlihat di tab Tagihan.
6. **Kenapa angka legenda tidak berubah saat difilter?** Legenda menggambarkan seluruh kos, jadi dihitung dari semua kamar aktif. Ada tes yang menjaga perilaku ini.

## Hasil verifikasi
| Perintah | Hasil |
|---|---|
| `./gradlew assembleDebug` | BUILD SUCCESSFUL |
| `./gradlew testDebugUnitTest` | 172 tes, 0 gagal (2026-12-31, branch `feature/denah-kamar`) |

Uji manual di emulator Pixel_8 dengan 20 kamar contoh: warna, legenda, animasi membesar, dan animasi kembali sesuai. Tema gelap serta filter dan pencarian di Denah belum diuji manual.

## Temuan
- `!!` di kode: tidak ada di `app/src/main`.
- State yang tidak private: tidak ada `MutableStateFlow` yang terbuka. `mutableStateOf` yang ditemukan semuanya variabel lokal di dalam komposabel (misalnya `DetailKamarContent`, `RekapScreen.kt`), jadi tidak terlihat dari luar.
