# Bukti Requirement: Beranda (Dashboard)

- Tanggal: 2026-12-18
- Pengerja: MarkZack2028 (git user), pemilik layar Niko Aditya Alansyah (irisan 1, keputusan D-05)
- Branch/commit: `feature/beranda-dashboard`, commit `c2dda2a` (fitur) dan `22a0673` (tautan PR). PR https://github.com/MarkZack2028/KostKu/pull/13, berbasis branch `style/token-desain-figma` (PR #12)
- FR/BR/SC terkait: layar di luar PRD (D-05). Memakai FR-08, FR-11, FR-29, FR-32; BR-01, BR-04, BR-07, BR-11; keputusan D-01 dan D-12; SC-05 dan SC-08 lewat `HitungStatusTagihan`

## Ringkasan fitur
Beranda adalah layar pertama aplikasi. Layar ini menampilkan pemasukan bulan ini, total tunggakan, jumlah kamar dan penghuni, tagihan yang menunggak atau akan jatuh tempo, dan dua pembayaran terbaru, lalu menyediakan tombol pintasan ke layar lain. Semua hitungan ada di use case `HitungRingkasanBeranda`; ViewModel hanya mengumpulkan data dari lima repository.

## Kontribusi ke 2.1 OOP
| Konsep | Ada di fitur ini? | Class / file | Alasan satu kalimat |
|---|---|---|---|
| Interface / abstract class | Dipakai, tidak dibuat baru | `PenyediaTanggal` (`util/PenyediaTanggal.kt`), repository `KamarRepository`, `PenghuniRepository`, `TagihanRepository`, `PembayaranRepository`, `SettingsRepository` | `BerandaViewModel` hanya bergantung pada interface, sehingga bisa dites dengan fake. |
| Implementasi konkret | Dipakai, tidak dibuat baru | `PenyediaTanggalSistem` dan `FakePenyediaTanggal` (`BerandaViewModelTest` memakai `FakePenyediaTanggal`, Hilt mengikat `PenyediaTanggalSistem` di `di/WaktuModule.kt`) | Tanggal "hari ini" bisa diatur di tes tanpa menunggu tanggal sebenarnya. |
| Inheritance (base → subclass) | Ya | `BaseViewModel` (`ui/base/BaseViewModel.kt`) → `BerandaViewModel` (`ui/beranda/BerandaViewModel.kt`) | Penanganan galat coroutine `launchSafely` dipakai bersama, tidak ditulis ulang. |
| Visibility modifier | Ya | `BerandaViewModel._uiState` (`private`), `BerandaViewModel.DataMaster` dan `DataPembayaran` (`private class`), `BerandaViewModel.Companion` (`private`), `BerandaContent.kt` (semua komposabel bagian layar `private`) | Detail implementasi tidak bisa dipakai dari luar, hanya `uiState` dan `BerandaContent` yang tampil. |
| Null safety | Ya | `HitungRingkasanBeranda.aktivitasTerbaru` (`?.firstOrNull()`, `?.let`), `AktivitasPembayaran.namaPenghuni: String?`, `BerandaContent` (`ringkasan == null` ditangani), `BerandaViewModelTest` (`requireNotNull` dengan pesan) | Alokasi atau penghuni bisa tidak ditemukan; layar tetap tampil tanpa nama dan tanpa `!!`. |

### Inheritance
- Potongan kode:
  ```kotlin
  ) : BaseViewModel() {
      private val _uiState = MutableStateFlow(BerandaUiState())
      val uiState: StateFlow<BerandaUiState> = _uiState.asStateFlow()
  ```
- Cara menjelaskan: Semua ViewModel di KostKu mewarisi `BaseViewModel`. Alasannya satu tempat untuk menangani galat coroutine dan mengirim pesan ke layar, jadi `BerandaViewModel` cukup memanggil `launchSafely` dan tidak menulis `try/catch` sendiri.

### Visibility modifier
- Potongan kode:
  ```kotlin
  private val _uiState = MutableStateFlow(BerandaUiState())
  val uiState: StateFlow<BerandaUiState> = _uiState.asStateFlow()
  ```
- Cara menjelaskan: State yang bisa diubah (`_uiState`) saya sembunyikan di dalam ViewModel. Layar hanya menerima `StateFlow` read-only, jadi satu-satunya cara mengubah state adalah lewat ViewModel. Ini menjaga alur data satu arah.

### Null safety
- Potongan kode:
  ```kotlin
  val tagihanId = masukan.alokasiPerPembayaran[pembayaran.id]?.firstOrNull()?.tagihanId
  val pemilik = tagihanId?.let { penghuniPerTagihan[it] }
  nomorKamar = pemilik?.let { nomorKamarPerId[it.kamarId] },
  ```
- Cara menjelaskan: Satu pembayaran bisa dibagi ke beberapa tagihan, dan datanya bisa belum lengkap. Karena itu nama dan nomor kamar dibuat nullable dan dirantai dengan `?.` dan `let`. Kalau tidak ketemu, baris aktivitas tetap tampil dengan teks "Pembayaran", tidak crash.

## Kontribusi ke 2.2 Coverage Checklist
| No | Topik | Class / file / fungsi di fitur ini | Cara menjelaskan |
|---|---|---|---|
| 1 | Kotlin essentials | `domain/usecase/HitungRingkasanBeranda.kt — HitungRingkasanBeranda.invoke` (variabel `val`, `filter`, `sumOf`, `take`); `BerandaContent` (`if`/`when`) | Fungsi `invoke` murni: menerima data, mengembalikan ringkasan, tanpa efek samping. |
| 3 | Data class, companion object, extension | `domain/model/RingkasanBeranda.kt — RingkasanBeranda`, `TagihanPerhatian`, `AktivitasPembayaran`; `MasukanBeranda`; `HitungRingkasanBeranda.Companion` (`BATAS_PERLU_PERHATIAN`, `BATAS_AKTIVITAS`); extension `Modifier.bayanganKartu()` dan `MaterialTheme.kostColors` | Data class membawa hasil hitungan; batas tampilan disimpan sebagai konstanta di companion. |
| 4 | Lambda, higher-order, koleksi | `HitungRingkasanBeranda.invoke` (`mapNotNull`, `sortedWith`, `filter`, `sumOf`, `associateBy`), `pembayaranTerbaru` (`sortedWith`, `take`); `BerandaAksi` (kumpulan lambda) | Daftar mentah diubah menjadi daftar siap tampil dengan rantai fungsi koleksi. |
| 5 | Compose basics | `ui/beranda/BerandaContent.kt — BerandaContent`, `TombolLonceng` (`Surface(onClick)`), `KartuAksi` (kartu bisa diketuk) | Setiap tombol hanya memanggil lambda; tidak ada logika di layar. |
| 6 | Layout | `BerandaContent` (`Column`, `Row`, `Box`, `IntrinsicSize.Min`, `verticalScroll`, `HorizontalDivider`) | Dua kartu keuangan dibuat sama tinggi dengan `IntrinsicSize.Min`. |
| 7 | State dan state hoisting | `BerandaContent(uiState, aksi)` tidak punya ViewModel sendiri; `BerandaScreen` yang memegang state | Dipisah supaya `BerandaContent` bisa dipratinjau lewat `@Preview` dan dites. |
| 8 | Theme Material 3 | `ui/theme/Theme.kt — KostKuTheme`, `Color.kt — KostKuColors`, `Type.kt`, `Shape.kt`; `ui/components/KartuKostKu.kt — KartuKostKu` | Warna, huruf, bentuk, dan ukuran diambil dari token desain Figma, bukan ditulis di layar. |
| 9 | UI/UX | `BerandaContent.TombolLonceng` (`contentDescription` memuat jumlah notifikasi), badge status berupa teks lewat `StatusTagihanBadge`, teks untuk keadaan kosong | Status tidak hanya warna, dan pengguna pembaca layar tahu jumlah notifikasi. |
| 10 | MVVM | `BerandaViewModel` + `BerandaScreen` + `HitungRingkasanBeranda` | Layar menampilkan, ViewModel mengumpulkan, use case menghitung. |
| 11 | UI State + StateFlow + UDF | `BerandaViewModel.uiState: StateFlow<BerandaUiState>`, `BerandaScreen` (`collectAsStateWithLifecycle`) | Data mengalir satu arah: repository → ViewModel → layar, dan layar hanya mengirim navigasi. |
| 12 | Navigation Compose | `ui/navigation/KostKuNavHost.kt` (rute `Screen.Beranda`, `NavHostController.keTab`) | `keTab` memakai opsi yang sama dengan bottom navigation agar status tab tersimpan. |
| 13 | Coroutines | `BerandaViewModel` (`combine`, `flatMapLatest`, `launchSafely`) | Alokasi hanya diamati untuk dua pembayaran yang tampil, dan data diperbarui otomatis. |
| 15 | Repository Pattern | `BerandaViewModel` bergantung pada `KamarRepository`, `PenghuniRepository`, `TagihanRepository`, `PembayaranRepository`, `SettingsRepository` | ViewModel tidak tahu data berasal dari Room atau fake. |
| 17 | DataStore / offline-first | `BerandaViewModel` membaca `namaKos` dan `hariSebelum` dari `SettingsRepository.pengaturan` | Pengaturan dari DataStore langsung memengaruhi isi Beranda. |
| 20 | Automated test | `domain/usecase/HitungRingkasanBerandaTest` (10 tes), `ui/beranda/BerandaViewModelTest` (3 tes) | Hitungan diuji tanpa Android; ViewModel diuji dengan fake repository. |

Baris 2 (OOP) dipenuhi oleh tabel 2.1 di atas. Baris 14, 16, 18, 19, dan 21 tidak disentuh fitur ini.

## Persiapan tanya jawab
1. **Kenapa hitungan ada di use case, bukan di ViewModel?** Supaya bisa dites tanpa Android dan aturan bisnis (BR-07, BR-11) tidak tercampur dengan urusan tampilan. Tes `HitungRingkasanBerandaTest` berjalan sebagai unit test biasa.
2. **Kenapa state di ViewModel dibuat private?** Agar hanya ViewModel yang boleh mengubah state. Layar menerima `StateFlow` read-only, sehingga alur data tetap satu arah.
3. **Apa yang terjadi kalau data penghuni atau alokasi tidak ditemukan?** Nama dan nomor kamar bernilai null, dan baris aktivitas tampil dengan teks "Pembayaran". Ini diuji di `aktivitas tanpa alokasi tetap muncul tanpa nama`.
4. **Kenapa pemasukan bulan ini memakai tanggal bayar, bukan tanggal tagihan?** Itu aturan BR-11: pemasukan dihitung menurut tanggal transaksi. Pembayaran tagihan bulan lalu yang dibayar bulan ini ikut dihitung, dan sebaliknya.
5. **Apakah tagihan penghuni yang sudah check-out ikut dihitung?** Ya, sesuai BR-04, karena tagihannya masih harus dibayar. Ada tesnya: `tagihan penghuni yang sudah check-out tetap dihitung sebagai tunggakan`.
6. **Kenapa "JATUH TEMPO" bukan status?** Keputusan D-01: status tagihan tetap tiga (LUNAS, BELUM, MENUNGGAK). "JATUH TEMPO" hanya penanda tampilan yang dihitung dari `akanJatuhTempo`.

## Hasil verifikasi
| Perintah | Hasil |
|---|---|
| `./gradlew assembleDebug` | Berhasil, tanpa galat kompilasi |
| `./gradlew testDebugUnitTest` | 120 tes, 0 gagal (termasuk 13 tes Beranda), dijalankan 2026-12-18 pada branch `feature/beranda-dashboard` |

Uji manual di emulator Pixel_8 dengan data kosong: Beranda tampil, semua angka nol, bayangan kartu sesuai Figma. Tampilan dengan data dan tombol navigasi belum diuji di emulator.

## Temuan
- `!!` di kode: tidak ada di `app/src/main`.
- State yang tidak private: tidak ada (`MutableStateFlow`, `MutableState`, `mutableStateOf`, dan `MutableSharedFlow` yang ditemukan semuanya `private`).
- Catatan lain: `docs/features/BERANDA-dashboard.md` menyebut ikon bottom navigation masih sementara, lonceng belum memfilter Tagihan, dan tema selalu terang sampai F-08. Itu bukan pelanggaran requirement, tetapi ada di batasan fitur.
