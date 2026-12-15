# Instruksi untuk Agen AI (Gemini, Copilot, dan lainnya)

File ini dibaca agen AI di Android Studio (Gemini agent mode). Isinya sama dengan aturan di `CLAUDE.md`, ditulis ulang tanpa perintah khusus Claude. Kalau dua file ini berbeda, `CLAUDE.md` yang berlaku.

## Proyek

KostKu: aplikasi Android offline untuk pemilik kos kecil (10–30 kamar), mencatat kamar, penghuni, tagihan, dan pembayaran. Proyek kelompok mata kuliah pemrograman Android, dinilai dengan rubrik "Mandatory Project Requirements".

## Baca dulu sebelum menulis kode

1. `docs/PRD_KostKu.pdf`: fitur, aturan bisnis (BR), kebutuhan fungsional (FR), ERD.
2. `docs/FEATURE_ASSIGNMENT.md`: daftar fitur, pemilik, dan referensi US/FR/BR/SC per fitur.
3. `docs/USE_CASES.md` dan `docs/USER_SCENARIOS.md`: alur dan data uji per skenario (versi teks PRD yang lebih mudah dibaca).
4. `docs/ARCHITECTURE.md`: paket, lapisan, rencana OOP, class diagram.
5. `docs/DECISIONS.md`: keputusan tim (Q-.., D-.., T-..). Keputusan di sini mengalahkan teks PRD.
6. `docs/DESIGN.md`: layar Figma per fitur.
7. `docs/PANDUAN_AGEN.md` §4: catatan serah terima per fitur (kelas yang sudah ada dan wajib dipakai ulang).
8. Contoh fitur yang sudah selesai: F-01 (`ui/kamar/`, `domain/usecase/SimpanKamar.kt`) dan F-02 (`ui/penghuni/`, `domain/usecase/CheckInPenghuni.kt`). Tiru polanya.

Kerjakan hanya fitur yang diminta. Kalau tidak jelas fiturnya yang mana, tanyakan dulu.

## Perintah

- Build: `./gradlew assembleDebug`
- Semua unit test: `./gradlew testDebugUnitTest`
- Satu test: `./gradlew testDebugUnitTest --tests "*NamaTest"`

## Stack (jangan diganti)

Kotlin, Jetpack Compose, Material 3, MVVM + Repository, UI State + `StateFlow`, alur data satu arah, Hilt, Navigation Compose, Room (KSP), DataStore Preferences, Coroutines + Flow, WorkManager + Notification. Offline penuh: tanpa Firebase, REST API, atau Retrofit. Jangan ubah versi AGP, Kotlin, Compose BOM, atau menambah library tanpa bertanya.

## Aturan kode (diperiksa penilai)

- **OOP nyata**: interface atau abstract class punya minimal dua implementasi konkret. Pewarisan harus punya alasan. Semua ViewModel turunan `BaseViewModel` (`ui/base/BaseViewModel.kt`) dan memakai `launchSafely { }`.
- **Visibility**: `MutableStateFlow` selalu `private val _uiState`, diekspos sebagai `val uiState: StateFlow<...> = _uiState.asStateFlow()`. Detail implementasi `private` atau `internal`.
- **Null safety**: pakai `?.`, `?:`, `let`, `requireNotNull("pesan")`. **Dilarang `!!`.** `requireNotNull` selalu diberi pesan.
- **Logika bisnis di `domain/`** (use case di `domain/usecase/`, murni Kotlin, bisa dites tanpa Android), bukan di Composable atau ViewModel.
- **Status tagihan dan status kamar dihitung, tidak disimpan** di database (BR-07, BR-01).
- Uang `Long` (rupiah), tanggal `LocalDate`, periode `YearMonth`. Format tampilan pakai `formatRupiah()`, `formatTanggal()`, `formatPeriode()` di `util/Extensions.kt`.
- **Dilarang menulis warna hex atau ukuran (`16.dp`) langsung di layar.** Pakai `MaterialTheme.colorScheme` dan `Dimens` dari `ui/theme`.
- Teks UI bahasa Indonesia di `res/values/strings.xml` (tambahkan di bawah komentar `<!-- F-XX ... -->`). Nama entitas domain mengikuti PRD (`Kamar`, `Penghuni`, `Tagihan`, `Pembayaran`); nama teknis bahasa Inggris (`Repository`, `ViewModel`, `UiState`).
- Pola layar: `XxxScreen` (ambil ViewModel dengan `hiltViewModel()`, kumpulkan event) + `XxxContent` (tanpa ViewModel, untuk preview) + `XxxViewModel` + `data class XxxUiState`. Hasil use case berupa `sealed interface HasilXxx`, galat isian berupa `enum class GalatXxx`.
- Test memakai fake di `data/fake/` (`FakeKamarRepository`, `FakePenghuniRepository`, `FakeTagihanRepository`, `FakePembayaranRepository`, `FakeSettingsRepository`, `FakeTransactionRunner`). Nama test boleh kalimat dengan backtick, sebutkan ID skenario (`SC-04 ...`).
- Nama kelas dan file harus stabil karena dipakai di dokumen dan Class Diagram laporan.

## File bersama: ubah seminimal mungkin

`KostDatabase`, entity, DAO, interface repository, `Screen.kt`, `KostKuNavHost.kt`, tema. Ganti hanya `PlaceholderScreen` milik fitur sendiri di `KostKuNavHost`. Kalau harus mengubah kontrak bersama, sebutkan di ringkasan agar pemilik mengabari tim.

## Definition of Done untuk SETIAP fitur

1. `./gradlew assembleDebug` dan `./gradlew testDebugUnitTest` lulus. Ada minimal satu unit test untuk logika fitur.
2. Aturan bisnis dan skenario PRD fitur itu terpenuhi (tabel di `docs/FEATURE_ASSIGNMENT.md`).
3. Dokumentasi `docs/features/F-XX-nama-fitur.md` dibuat dari `docs/features/_TEMPLATE.md`, berisi nama kelas, file, dan fungsi yang sebenarnya.
4. Bukti requirement dicatat dengan mengikuti `docs/prompts/laporan-requirement.md` (hasil hanya di `docs/mandatory-requirements/`).
5. Class diagram di `docs/ARCHITECTURE.md` §7 diperbarui jika ada kelas baru. Keputusan baru dicatat di `docs/DECISIONS.md`.

Setelah implementasi selesai, langsung buat dokumen poin 3 tanpa menunggu diminta, lalu ringkas hasilnya.

## Git

- Jangan commit ke `main`. Branch: `feature/F-XX-nama-singkat`.
- Pesan commit: `feat(F-03): catat pembayaran sebagian`, `fix(F-04): ...`, `docs(F-03): ...`, `test(F-04): ...`.
- Jangan commit `local.properties`, `.env`, atau file rahasia.
