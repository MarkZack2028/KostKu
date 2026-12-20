# F-12: Pengingat via WhatsApp

| | |
|---|---|
| Pemilik | Niko Aditya Alansyah |
| Branch / PR | `feature/F-12-whatsapp` / (belum ada PR) |
| Status | Dikerjakan (kode dan tes otomatis selesai; uji manual di perangkat belum) |
| Tanggal selesai | |

## 1. Ringkasan

Pada setiap tagihan yang belum lunas di layar Tagihan ada tombol WhatsApp. Tombol itu membuka layar Pratinjau Pesan yang berisi nama dan nomor penerima, isi pesan dari template di Pengaturan, dan waktu terakhir diingatkan. Tombol "Buka WhatsApp" membuka aplikasi WhatsApp dengan pesan terisi dan mencatat waktu diingatkan. Aplikasi tidak mengirim apa pun sendiri (BR-17).

## 2. Referensi PRD

| Jenis | ID |
|---|---|
| Fitur | F-12 |
| User story | US-13 |
| Kebutuhan fungsional | FR-35 sampai FR-40 |
| Aturan bisnis | BR-16, BR-17 |
| Skenario | SC-15 |
| Use case | UC-17 |
| Keputusan | Q-10, Q-11, D-03, D-04 (`docs/DECISIONS.md`) |

## 3. Cara kerja

1. Di `TagihanScreen`, kartu tagihan yang `bisaDiingatkan` (status bukan LUNAS) menampilkan tombol WhatsApp. Chip filter Akan Jatuh Tempo dan Menunggak (FR-35) sudah dibuat di F-04 dan dipakai apa adanya.
2. Tombol memanggil `onKirimWhatsApp(tagihanId)`, lalu `KostKuNavHost` membuka rute `Screen.PratinjauWhatsApp`.
3. `PratinjauWhatsAppViewModel` memanggil use case `SiapkanPengingatWhatsApp`. Use case ini mengambil tagihan, penghuni, kamar, total pembayaran, dan pengaturan. Hasilnya `PratinjauWhatsApp`: `Siap`, `NomorTidakValid`, `SudahLunas`, atau `TidakDitemukan`.
4. Teks pesan dibuat `SusunPesanWhatsApp`: template menunggak untuk status MENUNGGAK, template sebelum jatuh tempo untuk status lain, lalu placeholder `{nama}`, `{kamar}`, `{periode}`, `{sisa}`, `{jatuhTempo}`, `{namaKos}` diisi.
5. "Buka WhatsApp" memanggil `catatDiingatkan()` (use case `CatatWaktuDiingatkan` mengisi `Tagihan.terakhirDiingatkan`), lalu membuka `TautanWhatsApp.buat(nomor62, pesan)` lewat `Intent.ACTION_VIEW`. Jika tidak ada aplikasi yang bisa membukanya, pesan disalin otomatis ke clipboard (FR-40).
6. "Salin Pesan" selalu tersedia di layar pratinjau.
7. Waktu terakhir diingatkan tampil di kartu tagihan (FR-39) dan di layar pratinjau.

## 4. File dan kelas

| File | Kelas / fungsi | Peran |
|---|---|---|
| `ui/whatsapp/PratinjauWhatsAppScreen.kt` | `PratinjauWhatsAppScreen`, `PratinjauWhatsAppContent`, `bukaWhatsApp()` | Layar 14: pratinjau, buka WhatsApp, salin pesan |
| `ui/whatsapp/PratinjauWhatsAppViewModel.kt` | `PratinjauWhatsAppViewModel`, `PratinjauWhatsAppUiState` | Logika layar, `catatDiingatkan()` |
| `domain/model/PratinjauWhatsApp.kt` | `PratinjauWhatsApp` (sealed interface: `Siap`, `NomorTidakValid`, `SudahLunas`, `TidakDitemukan`) | Hasil menyiapkan pengingat |
| `domain/usecase/SiapkanPengingatWhatsApp.kt` | `SiapkanPengingatWhatsApp.invoke()` | Aturan BR-16, validasi nomor, susun pratinjau |
| `domain/usecase/SusunPesanWhatsApp.kt` | `SusunPesanWhatsApp`, `DataPesanWhatsApp`, `isiPlaceholder()` | Memilih template dan mengisi placeholder |
| `domain/usecase/CatatWaktuDiingatkan.kt` | `CatatWaktuDiingatkan.invoke()` | Mengisi `terakhirDiingatkan` (BR-17) |
| `util/TautanWhatsApp.kt` | `TautanWhatsApp.buat()` | Tautan `wa.me` dengan pesan terenkode |
| `util/PenyediaTanggal.kt` | `PenyediaTanggal.sekarang()` (baru), `PenyediaTanggalSistem` | Sumber waktu yang bisa diganti di tes |
| `util/Extensions.kt` | `LocalDateTime.formatWaktu()` | Format "15 Februari 2027, 09.30" |
| `ui/tagihan/TagihanScreen.kt`, `TagihanViewModel.kt` | `KartuTagihan`, `TagihanItemUi.terakhirDiingatkan`, `bisaDiingatkan` | Tombol WhatsApp dan teks terakhir diingatkan |
| `ui/navigation/Screen.kt`, `KostKuNavHost.kt` | `Screen.PratinjauWhatsApp` | Rute layar 14 |
| `res/values/strings.xml` | string `whatsapp_*`, `aksi_*whatsapp*` | Teks UI bahasa Indonesia |

File bersama yang diubah (kabari anggota lain): `Screen`, `KostKuNavHost`, `PenyediaTanggal` (+ `FakePenyediaTanggal`), `Extensions`, `strings.xml`, `TagihanScreen`/`TagihanViewModel` milik F-04.

## 5. Bukti OOP (Tabel 3)

| Konsep | Kelas / file | Alasan satu kalimat |
|---|---|---|
| Sealed interface | `PratinjauWhatsApp` | UI wajib menangani setiap hasil, termasuk nomor tidak valid. |
| Interface + 2 implementasi | `PenyediaTanggal` → `PenyediaTanggalSistem`, `FakePenyediaTanggal` | Waktu "sekarang" bisa diganti di tes. |
| Pewarisan | `PratinjauWhatsAppViewModel` → `BaseViewModel` | Penanganan galat dan event dipakai bersama. |
| Visibility | `PratinjauWhatsAppViewModel._uiState` private | Hanya `uiState` read-only yang terbuka. |
| Null safety | `SiapkanPengingatWhatsApp` (`?: return`, `?.let`), `requireNotNull` dengan pesan di ViewModel | Tagihan atau penghuni yang hilang tidak membuat crash. |

## 6. Coverage Checklist (Tabel 4)

Nomor baris mengikuti `docs/MANDATORY_REQUIREMENTS.md`; lengkapi lewat `/laporan-requirement`.

| Topik | Di mana |
|---|---|
| Intent implisit (ACTION_VIEW) | `bukaWhatsApp()` di `PratinjauWhatsAppScreen.kt` |
| Lambda, map/filter/scope function | `TagihanViewModel` (`mapNotNull`), `SiapkanPengingatWhatsApp` (`firstOrNull`, `?.let`), `SusunPesanWhatsApp` (`replace` berantai) |
| Navigasi dengan argumen | `Screen.PratinjauWhatsApp.ARG_TAGIHAN_ID` + `navArgument` |
| ViewModel + StateFlow + Hilt | `PratinjauWhatsAppViewModel` (`@HiltViewModel`) |
| Unit test | bagian 8 |

## 7. Aturan bisnis dan validasi

- **BR-16**: tombol hanya untuk tagihan belum lunas (`TagihanItemUi.bisaDiingatkan`); `SiapkanPengingatWhatsApp` mengembalikan `SudahLunas` jika sisa Rp0. Penghuni check-out yang menunggak tetap bisa diingatkan karena penghuni dicari dari semua penghuni, bukan hanya yang aktif.
- **BR-17**: hanya membuka WhatsApp; `CatatWaktuDiingatkan` mengisi `terakhirDiingatkan` saat tombol ditekan. Tidak ada status "terkirim".
- **Q-11**: nomor tidak valid → `NomorTidakValid`; tombol tetap tampil di kartu, layar pratinjau meminta melengkapi nomor dan pesan tetap bisa disalin.
- **Q-10**: filter Akan Jatuh Tempo memakai `hari_sebelum` (dari F-04).
- **D-03**: layar 14d (tanda terima) tidak dikerjakan.
- **D-04**: template dan nama kos diubah di `PengaturanScreen` (F-08, sudah ada di `main`).
- Format nomor: `PhoneNumberFormatter.keFormat62()` (F-02).

## 8. Pengujian

**Otomatis** (16 tes, semua lulus pada `testDebugUnitTest`)

| Tes | File | Yang diuji |
|---|---|---|
| `SusunPesanWhatsAppTest` (5) | `domain/usecase/` | Placeholder terisi, template sesuai status, placeholder tak dikenal dibiarkan |
| `SiapkanPengingatWhatsAppTest` (7) | `domain/usecase/` | Nomor 62, template menunggak, sisa setelah bayar sebagian, nomor kosong, penghuni check-out, lunas, tagihan tak ada |
| `CatatWaktuDiingatkanTest` (2) | `domain/usecase/` | `terakhirDiingatkan` terisi (BR-17), tagihan tak ada |
| `TautanWhatsAppTest` (2) | `util/` | Format `wa.me` dan encoding karakter khusus |

**Manual** (belum dijalankan di perangkat)

| Skenario | Langkah | Hasil yang diharapkan | Lulus? |
|---|---|---|---|
| SC-15 | Buka tab Tagihan, tekan WhatsApp pada tagihan menunggak | Pratinjau memakai template menunggak, nomor 62 | ☐ |
| SC-15 | Tekan Buka WhatsApp | WhatsApp terbuka dengan pesan terisi; kartu tagihan menampilkan "Terakhir diingatkan" | ☐ |
| Q-11 | Penghuni tanpa nomor valid | Pesan "Nomor HP penghuni belum valid", tombol Lengkapi Nomor dan Salin Pesan | ☐ |
| FR-40 | Perangkat tanpa WhatsApp | Pesan disalin otomatis dan muncul snackbar | ☐ |
| BR-16 | Tagihan lunas | Tidak ada tombol WhatsApp | ☐ |

## 9. Tangkapan layar

(Belum ada.)

## 10. Batasan dan catatan

- `wa.me` membuka aplikasi WhatsApp jika terpasang, atau browser jika tidak. Pesan disalin otomatis hanya bila tidak ada aplikasi yang bisa menangani tautan.
- "Lengkapi Nomor HP" membuka detail penghuni. Apakah nomor bisa diubah dari sana bergantung pada F-02; belum diverifikasi.
- Tidak ada Compose UI test untuk layar pratinjau.
- `{kamar}` diisi "kamar 07", sehingga template default terbaca "tagihan kos kamar 07".
