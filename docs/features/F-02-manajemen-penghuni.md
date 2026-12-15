# F-02: Manajemen Penghuni (Check-in dan Check-out)

| | |
|---|---|
| Pemilik | Niko Aditya Alansyah |
| Branch / PR | `feature/F-02-penghuni` / (PR belum dibuat) |
| Status | Dikerjakan |
| Tanggal selesai | |

## 1. Ringkasan

Pemilik kos bisa mencatat penghuni baru di kamar KOSONG lewat formulir check-in. Tanggal jatuh tempo terisi otomatis dari pengaturan dan bisa diubah khusus untuk penghuni itu. Saat disimpan, kamar menjadi TERISI dan tagihan pertama langsung terbentuk. Check-out menampilkan ringkasan tagihan yang belum lunas beserta sisanya, meminta tanggal keluar dan konfirmasi, lalu mengosongkan kamar tanpa menghapus penghuni dan tagihannya. Detail penghuni menampilkan informasi penghuni dan semua tagihannya beserta sisa, termasuk milik penghuni yang sudah keluar.

## 2. Referensi PRD

| Jenis | ID |
|---|---|
| Fitur | F-02 (dengan F-11 untuk tagihan pertama, F-08 untuk jatuh tempo default) |
| User story | US-04, US-05 |
| Kebutuhan fungsional | FR-06, FR-07, FR-08, FR-33, FR-34; FR-25 (tagihan pertama, lihat Q-13) |
| Aturan bisnis | BR-02, BR-03, BR-04, BR-08; BR-06 dan BR-14 untuk tagihan pertama |
| Skenario yang sudah diuji | SC-02, SC-03 (bagian check-in), SC-09, SC-10 (lanjutan F-01): unit test dan manual |
| Use case | UC-05, UC-06 |
| Keputusan tim | Q-01 (jatuh tempo tagihan pertama), Q-13 (F-02 membuat tagihan pertama), Q-14 (validasi tanggal keluar) |

## 3. Cara kerja

**Check-in (layar 5)**
1. Di `DetailKamarScreen`, tombol "Check-in Penghuni" hanya tampil untuk kamar KOSONG (`DetailKamarUiState.bisaCheckIn`) dan membuka rute `Screen.CheckIn` (argumen `kamarId`).
2. `CheckInViewModel` membaca kamar dari `KamarRepository`, memeriksa penghuni aktif lewat `PenghuniRepository.getPenghuniAktifByKamar()`, dan membaca `Pengaturan.jatuhTempoDefault` dari `SettingsRepository`. Formulir terisi otomatis dengan tanggal masuk hari ini, tarif kamar, dan jatuh tempo default (UC-05 langkah 5).
3. Ketikan diteruskan ke `ubahNama()`, `ubahNoHp()`, `ubahTanggalMasuk()` (lewat `TanggalField` dengan date picker), `ubahTarifSewa()`, dan `ubahTanggalJatuhTempo()`. Jika jatuh tempo bulan masuk sudah lewat, `CheckInUiState.jatuhTempoPertamaDiHariMasuk` menampilkan petunjuk Q-01.
4. Tombol Simpan memanggil `CheckInViewModel.simpan()`, yang memanggil use case `CheckInPenghuni` dengan `InputCheckIn`.
5. `CheckInPenghuni` memvalidasi isian. Nomor HP diperiksa dan dirapikan dengan `PhoneNumberFormatter.keFormatLokal()`. Di dalam `TransactionRunner.jalankan()`, kamar diperiksa lagi (BR-02), `PenghuniRepository.tambah()` menyimpan penghuni, `HitungTagihanPertama` menyusun tagihan, lalu `TagihanRepository.tambahJikaBelumAda()` menyimpannya.
6. Jika berhasil, layar kembali ke detail kamar dengan snackbar berisi periode, nominal, dan jatuh tempo tagihan pertama. Kamar kini TERISI karena status dihitung dari penghuni aktif (FR-08).

**Check-out (layar 7)**
1. Tombol "Check-out Penghuni" di `DetailKamarScreen` atau `DetailPenghuniScreen` membuka rute baru `Screen.CheckOut` (argumen `penghuniId`).
2. `CheckOutViewModel` menggabungkan penghuni, nomor kamar (`flatMapLatest`), dan tagihan beserta total pembayaran (`TagihanRepository.observeTagihanByPenghuni()` + `PembayaranRepository.observeTotalDibayarPerTagihan()`), lalu memakai `denganSisa()` untuk menampilkan hanya tagihan yang belum lunas (UC-06 langkah 4).
3. Pemilik memilih tanggal keluar dan menekan Check-out. `mintaKonfirmasi()` memeriksa tanggal dengan `CheckOutPenghuni.validasiTanggalKeluar()`, lalu menampilkan `AlertDialog` konfirmasi. `batalKonfirmasi()` menutup dialog tanpa perubahan (flowchart SC-09).
4. `konfirmasi()` memanggil `CheckOutPenghuni`, yang mengisi `tanggalKeluar` lewat `PenghuniRepository.ubah()` dalam satu transaksi. Penghuni dan tagihannya tidak dihapus (BR-04, FR-34).
5. Layar kembali dengan snackbar, termasuk jumlah sisa tagihan yang tetap tersimpan.

**Detail penghuni (layar 6)**
1. Mengetuk kartu penghuni di `DetailKamarScreen` membuka rute `Screen.DetailPenghuni`.
2. `DetailPenghuniViewModel` menggabungkan penghuni, nomor kamar, dan semua tagihan beserta sisanya. `DetailPenghuniScreen` menampilkan badge AKTIF atau SUDAH KELUAR, informasi penghuni, total sisa, dan daftar tagihan (`DaftarTagihanSisa`).

## 4. File dan kelas

| File | Kelas / fungsi | Peran |
|---|---|---|
| `domain/usecase/CheckInPenghuni.kt` | `CheckInPenghuni`, `InputCheckIn`, `GalatCheckIn` (enum), `HasilCheckIn` (sealed), `RENTANG_JATUH_TEMPO`, `normalisasiNama()` | Validasi dan simpan check-in beserta tagihan pertama (FR-06, BR-02, BR-08) |
| `domain/usecase/CheckOutPenghuni.kt` | `CheckOutPenghuni`, `GalatCheckOut` (enum), `HasilCheckOut` (sealed), `validasiTanggalKeluar()` | Check-out (FR-07, BR-03, BR-04, Q-14) |
| `domain/usecase/HitungTagihanPertama.kt` | `HitungTagihanPertama`, `jatuhTempoPertama()` | Tagihan pertama: periode BR-06, jatuh tempo Q-01 (FR-25, Q-13) |
| `domain/model/TagihanDenganSisa.kt` | `TagihanDenganSisa`, `List<Tagihan>.denganSisa()`, `List<TagihanDenganSisa>.totalSisa()` | Sisa tagihan untuk ringkasan check-out dan detail penghuni |
| `util/PhoneNumberFormatter.kt` | `PhoneNumberFormatter` (object): `keFormatLokal()`, `keFormat62()`, `isValid()` | Validasi nomor HP; `keFormat62()` disiapkan untuk F-12 |
| `util/Extensions.kt` | `YearMonth.formatPeriode()` | "2027-01" menjadi "Januari 2027" |
| `ui/penghuni/CheckInScreen.kt` | `CheckInScreen`, `CheckInContent` | Layar 5 Check-in Penghuni |
| `ui/penghuni/CheckInViewModel.kt` | `CheckInViewModel`, `CheckInUiState` | Logika formulir check-in |
| `ui/penghuni/CheckOutScreen.kt` | `CheckOutScreen`, `CheckOutContent` | Layar 7 Check-out Penghuni dan dialog konfirmasi |
| `ui/penghuni/CheckOutViewModel.kt` | `CheckOutViewModel`, `CheckOutUiState` | Ringkasan tagihan dan check-out |
| `ui/penghuni/DetailPenghuniScreen.kt` | `DetailPenghuniScreen`, `DetailPenghuniContent` | Layar 6 Detail Penghuni |
| `ui/penghuni/DetailPenghuniViewModel.kt` | `DetailPenghuniViewModel`, `DetailPenghuniUiState` | Data penghuni dan tagihan |
| `ui/penghuni/PenghuniComponents.kt` | `DaftarTagihanSisa`, `GalatCheckIn.teks()`, `GalatCheckOut.teks()` | Daftar tagihan bersama, teks galat |
| `ui/components/TanggalField.kt` | `TanggalField` | Kolom tanggal dengan `DatePickerDialog` Material 3, bisa dipakai fitur lain |
| `ui/components/BarisInfo.kt` | `BarisInfo` | Baris label–nilai, dipindah dari `DetailKamarScreen` agar dipakai bersama |
| `ui/kamar/DetailKamarScreen.kt` | parameter `onCheckOut`, `onLihatPenghuni` | Tombol check-out dan kartu penghuni yang bisa diketuk |
| `ui/navigation/Screen.kt` | `Screen.CheckOut` | Rute baru `penghuni/checkout/{penghuniId}` |
| `ui/navigation/KostKuNavHost.kt` | rute `CheckIn`, `CheckOut`, `DetailPenghuni` | Placeholder F-02 diganti layar sebenarnya |
| `res/values/strings.xml` | String di bawah komentar `F-02 Manajemen penghuni` | Teks UI |

## 5. Bukti OOP (Tabel 3)

| Konsep | Kelas / file | Alasan satu kalimat |
|---|---|---|
| Interface / abstract class | `PenghuniRepository`, `TagihanRepository`, `SettingsRepository`, `TransactionRunner` (dari fondasi) | Use case F-02 hanya bergantung pada kontrak, sehingga bisa dites dengan fake |
| Implementasi #1 | `PenghuniRepositoryImpl`, `TagihanRepositoryImpl`, `SettingsDataStore`, `RoomTransactionRunner` | Dipakai aplikasi lewat Hilt |
| Implementasi #2 | `FakePenghuniRepository`, `FakeTagihanRepository`, `FakeSettingsRepository`, `FakeTransactionRunner` | Dipakai `CheckInPenghuniTest`, `CheckOutPenghuniTest`, `CheckInViewModelTest` |
| Pewarisan (base → subclass) | `BaseViewModel` → `CheckInViewModel`, `CheckOutViewModel`, `DetailPenghuniViewModel` | Memakai `launchSafely()` dan kanal `UiEvent` dari induk |
| Sealed hierarchy | `HasilCheckIn` (`Berhasil`, `Gagal`, `DitolakKamarTerisi`, `KamarTidakTersedia`), `HasilCheckOut` (`Berhasil`, `Gagal`, `PenghuniTidakAktif`) | `when` di ViewModel wajib menangani semua hasil |
| Visibility | `private val _uiState` di tiga ViewModel; `private val kamarId`/`penghuniId`; `private fun nomorPelanggan()` dan konstanta `private` di `PhoneNumberFormatter`; `private suspend fun simpan()` di `CheckInPenghuni`; `internal fun GalatCheckIn.teks()` | State dan detail implementasi tidak bisa diubah dari luar |
| Null safety | `Penghuni.tanggalKeluar` (null = aktif) di `CheckOutPenghuni`; `requireNotNull(savedStateHandle.get<Long>(...)) { ... }` di tiga ViewModel; `requireNotNull(tagihanRepository.tambahJikaBelumAda(tagihan)) { ... }`; `PhoneNumberFormatter.keFormatLokal()` mengembalikan `String?`; `penghuni?.let { ... } ?: flowOf(null)`; `totalPerTagihan[tagihan.id] ?: 0L` | Penghuni, kamar, dan nomor HP valid memang bisa tidak ada; tidak ada `!!` |

## 6. Coverage Checklist (Tabel 4)

| # | Topik | Di mana (kelas / file / fungsi) |
|---|---|---|
| 1 | Kotlin essentials | `when` di `CheckInPenghuni.invoke()` dan `CheckOutPenghuni.invoke()`; `if` di `HitungTagihanPertama.jatuhTempoPertama()` |
| 2 | OOP | `BaseViewModel` → 3 ViewModel penghuni; use case bergantung pada interface repository |
| 3 | Data class, enum, companion object, extension, collections | `InputCheckIn`, `TagihanDenganSisa`, `CheckInUiState` (data class); `GalatCheckIn`, `GalatCheckOut` (enum); companion `CheckInPenghuni.RENTANG_JATUH_TEMPO`, `HitungTagihanPertama.jatuhTempoPertama()`, `CheckOutPenghuni.validasiTanggalKeluar()`; extension `denganSisa()`, `totalSisa()`, `formatPeriode()`; `object PhoneNumberFormatter`; `associate`, `sumOf` |
| 4 | Lambda, higher-order, map/filter/sortedBy, scope functions | `denganSisa()` (`sortedBy`, `map`); `filter { it.belumLunas }`; `takeIf`, `let`, `filterNot` di `PhoneNumberFormatter` |
| 5 | Compose basics | `OutlinedTextField` di `CheckInContent`; `TanggalField` |
| 6 | Layout dan Material 3 | `Scaffold`, `TopAppBar`, `Card`, `AlertDialog`, `DatePickerDialog` |
| 7 | State | `rememberSaveable { mutableStateOf(false) }` untuk dialog di `TanggalField`; state hoisting di `CheckInContent`, `CheckOutContent` |
| 9 | UI/UX dan aksesibilitas | `contentDescription` pada ikon tanggal; status penghuni sebagai teks (`StatusBadge`); tombol `heightIn(min = Dimens.UkuranSentuhMinimum)` |
| 10 | MVVM | `CheckIn*`, `CheckOut*`, `DetailPenghuni*` (Screen + ViewModel + UiState) |
| 11 | UI State + StateFlow + UDF | `_uiState`/`uiState`; event naik lewat `onSimpan`, `onCheckOut`, `onKonfirmasi` |
| 12 | Navigation Compose | `Screen.CheckIn` (`kamarId`), `Screen.CheckOut` dan `Screen.DetailPenghuni` (`penghuniId`) di `KostKuNavHost` |
| 13 | Coroutines | `suspend operator fun invoke()`; `combine`, `flatMapLatest`, `first()` di ViewModel |
| 15 | Repository Pattern | `CheckInPenghuni` memakai 3 repository + `TransactionRunner` |
| 16 | Room | Penghuni dan tagihan pertama disimpan atomik lewat `RoomTransactionRunner` |
| 17 | DataStore | `CheckInViewModel` membaca `SettingsRepository.pengaturan` (`jatuhTempoDefault`) |
| 20 | Automated test | `CheckInPenghuniTest`, `CheckOutPenghuniTest`, `HitungTagihanPertamaTest`, `TagihanDenganSisaTest`, `PhoneNumberFormatterTest`, `CheckInViewModelTest` |
| 21 | Animasi | `AnimatedVisibility` untuk petunjuk Q-01 di `CheckInScreen` |

## 7. Aturan bisnis dan validasi

- **BR-02**: tombol check-in hanya tampil di kamar KOSONG (`DetailKamarUiState.bisaCheckIn`), `CheckInViewModel` menampilkan pesan jika kamar sudah terisi, dan `CheckInPenghuni` menolak dengan `HasilCheckIn.DitolakKamarTerisi` di dalam transaksi. Kamar arsip atau tidak ada ditolak dengan `KamarTidakTersedia`.
- **BR-08**: jatuh tempo terisi dari `Pengaturan.jatuhTempoDefault` dan disimpan di `Penghuni.tanggalJatuhTempo`, jadi perubahan default di kemudian hari tidak mengubah penghuni lama. Rentang 1–28 dicek dengan `CheckInPenghuni.RENTANG_JATUH_TEMPO` (`JATUH_TEMPO_DI_LUAR_RENTANG`).
- **Validasi isian (NFR-05, flowchart SC-02 E2)**: nama wajib (`NAMA_KOSONG`), nomor HP wajib dan valid (`NO_HP_KOSONG`, `NO_HP_TIDAK_VALID`), tanggal masuk wajib, tarif > 0. Jika ditolak, tidak ada data yang tersimpan.
- **FR-25, BR-06, Q-01**: `HitungTagihanPertama` memakai bulan masuk sebagai periode dan tarif sewa sebagai nominal, tanpa prorata. Jatuh tempo memakai tanggal jatuh tempo di bulan masuk, atau hari check-in jika tanggal itu sudah lewat.
- **BR-03, FR-08**: `CheckOutPenghuni` mengisi `tanggalKeluar`. Status kamar dihitung dari penghuni aktif, jadi kamar langsung KOSONG.
- **BR-04, FR-34**: tidak ada penghapusan. Penghuni yang keluar tetap bisa dibuka di `DetailPenghuniScreen` beserta tagihannya.
- **FR-33**: F-02 tidak membuat tagihan setelah check-out. Generator tagihan berkala (F-11) wajib hanya memproses penghuni aktif (`observePenghuniAktif()`).
- **Q-14**: tanggal keluar tidak boleh sebelum tanggal masuk (`TANGGAL_KELUAR_SEBELUM_MASUK`); boleh sama dengan tanggal masuk.

## 8. Pengujian

**Otomatis** (`./gradlew testDebugUnitTest`: 61 tes, semua lulus; 27 tes baru dari F-02)

| Tes | File | Yang diuji |
|---|---|---|
| `CheckInPenghuniTest` (8 tes) | `app/src/test/java/com/kostku/domain/usecase/CheckInPenghuniTest.kt` | SC-02 (kamar TERISI, tagihan 2027-01 Rp800.000 jatuh tempo 5 Januari, satu transaksi), SC-03 (jatuh tempo 15), BR-02, kamar arsip/tidak ada, BR-08 (0 dan 29 ditolak, 1 dan 28 diterima), galat per kolom tanpa menyimpan, normalisasi nama dan nomor HP, kamar bekas penghuni check-out bisa diisi lagi |
| `CheckOutPenghuniTest` (4 tes) | `app/src/test/java/com/kostku/domain/usecase/CheckOutPenghuniTest.kt` | SC-09 (BR-03, BR-04, FR-34), check-out di hari masuk, Q-14, check-out ganda ditolak |
| `HitungTagihanPertamaTest` (5 tes) | `app/src/test/java/com/kostku/domain/usecase/HitungTagihanPertamaTest.kt` | SC-02, SC-03, Q-01, BR-06, penghuni belum tersimpan |
| `TagihanDenganSisaTest` (2 tes) | `app/src/test/java/com/kostku/domain/model/TagihanDenganSisaTest.kt` | Sisa, urutan periode, total sisa |
| `PhoneNumberFormatterTest` (3 tes) | `app/src/test/java/com/kostku/util/PhoneNumberFormatterTest.kt` | Format 08/62/+62, nomor tidak valid, batas panjang |
| `CheckInViewModelTest` (5 tes) | `app/src/test/java/com/kostku/ui/penghuni/CheckInViewModelTest.kt` | SC-12 (default jatuh tempo 10 terisi), BR-08 (default pengaturan tidak berubah), galat, petunjuk Q-01, BR-02 di layar |

**Manual** (dijalankan di ponsel Android oleh Niko, 15 Desember 2026)

| Skenario | Langkah | Hasil yang diharapkan | Lulus? |
|---|---|---|---|
| SC-02 | Buka Kamar 03 (KOSONG) → Check-in Penghuni → isi Rina, 081200000103, tanggal masuk 1 Januari 2027 → Simpan | Jatuh tempo terisi 5; Kamar 03 TERISI; snackbar tagihan Januari 2027 Rp800.000 jatuh tempo 5 Januari 2027; detail penghuni menampilkan tagihan itu | ☑ |
| SC-02 (BR-02) | Buka Kamar 03 yang sudah TERISI | Tombol check-in tidak tampil | ☑ |
| SC-03 (check-in) | Check-in Dimas di Kamar 07, masuk 15 Januari 2027, ganti jatuh tempo menjadi 15 | Jatuh tempo Dimas 15; tagihan 2027-01 jatuh tempo 15 Januari 2027; default pengaturan tetap 5 | ☑ |
| Q-01 | Check-in dengan tanggal masuk 20 dan jatuh tempo 5 | Petunjuk tampil; tagihan pertama jatuh tempo pada hari masuk | ☑ |
| SC-09 | Buka Kamar 03 → Check-out Penghuni → lihat ringkasan → isi 20 Maret 2027 → Check-out → batal, lalu ulangi dan konfirmasi | Batal tidak mengubah apa pun; setelah konfirmasi Kamar 03 KOSONG dan tagihan belum lunas tetap tampil di detail Rina | ☑ |
| SC-10 (lanjutan F-01) | Hapus kamar berpenghuni, lalu hapus kamar yang penghuninya sudah check-out | Ditolak; lalu diarsipkan | ☑ |

## 9. Tangkapan layar

(Belum ada. Tambahkan gambar di `docs/features/img/` setelah uji manual.)

## 10. Batasan dan catatan

- **Untuk F-11 (Dzakki)**: tagihan pertama sudah dibuat F-02 lewat `HitungTagihanPertama` (keputusan Q-13). F-11 cukup membuat tagihan periode berikutnya, memakai ulang `HitungTagihanPertama` dan `TagihanRepository.tambahJikaBelumAda()`, dan hanya memproses penghuni aktif (FR-33). Bagian SC-03 tentang tagihan 2027-02 diuji di F-11.
- **Untuk F-04 (Dzakki)**: layar 6 belum menampilkan badge status BR-07. `TagihanDenganSisa` bisa dipakai sebagai masukan `HitungStatusTagihan`. Desain layar 6 memakai tab (Informasi, Tagihan, Riwayat); F-02 menampilkannya sebagai dua kartu, dan tab bisa ditambahkan saat riwayat pembayaran (F-03) masuk.
- **Untuk F-03**: tombol "Catat Pembayaran" dari detail penghuni belum ada; tambahkan di `DetailPenghuniScreen` dengan rute `Screen.CatatPembayaran`.
- **Untuk F-08 (Aulia)**: check-in membaca `Pengaturan.jatuhTempoDefault` dari `SettingsRepository`. Tidak perlu kunci baru.
- **Untuk F-12**: `PhoneNumberFormatter.keFormat62()` sudah siap dipakai untuk tautan WhatsApp.
- **File bersama yang diubah**: `Screen.kt` (rute baru `CheckOut`), `KostKuNavHost.kt`, `strings.xml`, `util/Extensions.kt` (`formatPeriode()`), dan `ui/components` (`TanggalField`, `BarisInfo`). Kabarkan ke anggota lain.
- Tanggal masuk dan tanggal keluar boleh di masa depan karena PRD tidak melarangnya.
- Tarif sewa terisi dari tarif kamar dan boleh diubah saat check-in (kolom "Tarif Bulanan" di layar 5). Jika tarif kamar diubah kemudian, tarif penghuni aktif ikut berubah (Q-12, F-01).
