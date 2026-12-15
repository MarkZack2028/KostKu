# KostKu

Aplikasi Android untuk pemilik kos kecil (10–30 kamar): mencatat kamar, penghuni, tagihan, dan pembayaran secara offline. Proyek kelompok mata kuliah pemrograman Android (Kotlin + Jetpack Compose). Proyek ini dinilai dengan rubrik "Mandatory Project Requirements" (40 poin).

## Baca dulu sebelum mengerjakan apa pun

1. `docs/PRD_KostKu.pdf`: sumber kebenaran untuk fitur, aturan bisnis (BR), kebutuhan fungsional (FR), dan ERD.
2. `docs/MANDATORY_REQUIREMENTS.md`: syarat penilaian (OOP dan Coverage Checklist). Buktinya, berupa nama kelas atau file yang nyata, dicatat di `docs/mandatory-requirements/`.
3. `docs/ARCHITECTURE.md`: struktur paket, lapisan, dan rencana OOP.
4. `docs/FEATURE_ASSIGNMENT.md`: daftar fitur dan siapa pemiliknya.
5. `docs/WORKFLOW.md`: alur kerja git dan Definition of Done.

Kerjakan hanya fitur milik anggota yang sedang memakai sesi ini. Kalau tidak jelas fiturnya yang mana, tanyakan dulu.

Dokumen acuan lain: `docs/DECISIONS.md` (keputusan tim).

## Commands

- Build: `./gradlew assembleDebug`
- Semua unit test: `./gradlew testDebugUnitTest`
- Satu test: `./gradlew testDebugUnitTest --tests "*NamaTest"`

## Stack (jangan diganti tanpa bertanya)

- Kotlin, Jetpack Compose, Material 3
- Arsitektur MVVM + Repository dengan UI State, `StateFlow`, dan alur data satu arah
- Hilt untuk dependency injection
- Navigation Compose
- Room dengan KSP (data utama), DataStore Preferences (pengaturan)
- Coroutines dan Flow
- WorkManager dan Notification (pengingat, pembuatan tagihan otomatis)
- Offline penuh: tanpa Firebase, REST API, atau Retrofit (lihat `docs/MANDATORY_REQUIREMENTS.md`, baris REST API)
- Jangan ubah versi AGP, Kotlin, atau Compose BOM tanpa bertanya

## Aturan kode (diperiksa langsung oleh penilai)

- **OOP nyata**, bukan hanya data class dan Composable. Interface atau abstract class harus punya minimal dua implementasi konkret. Pewarisan harus punya alasan yang jelas.
- **Visibility**: `MutableStateFlow` selalu `private`, diekspos sebagai `StateFlow` read-only. Detail implementasi dibuat `private` atau `internal`.
- **Null safety**: pakai `?.`, `?:`, `let`, `requireNotNull` di titik yang bermakna. Jangan memakai `!!`.
- Logika bisnis (hitung status tagihan, alokasi pembayaran, format nomor HP) ada di lapisan `domain`, bukan di Composable. Logika ini harus bisa dites tanpa Android.
- Status tagihan tidak disimpan di database. Status dihitung dari nominal, total pembayaran, dan tanggal jatuh tempo (BR-07). Status kamar juga dihitung, tidak disimpan.
- Uang memakai `Long` (rupiah), tanggal memakai `LocalDate`.
- `requireNotNull` selalu diberi pesan.
- Dilarang menulis warna hex atau ukuran langsung di layar. Pakai token dari `ui/theme`.
- Teks UI memakai bahasa Indonesia. Nama entitas domain mengikuti PRD (`Kamar`, `Penghuni`, `Tagihan`, `Pembayaran`). Nama teknis memakai bahasa Inggris (`Repository`, `ViewModel`, `UiState`).
- Nama kelas dan file harus stabil. Nama yang sama dipakai di kode, di `docs/mandatory-requirements/`, dan di Class Diagram laporan (Section 7.6). Jangan ganti nama tanpa memperbarui dokumen.

## Definition of Done: berlaku untuk SETIAP fitur

Sebuah fitur belum selesai sebelum semua poin ini terpenuhi:

1. Kode berjalan dan lolos build. Ada minimal satu unit test atau Compose UI test untuk logika fitur itu.
2. Aturan bisnis dan skenario PRD yang direferensikan fitur itu terpenuhi (lihat tabel di `docs/FEATURE_ASSIGNMENT.md`).
3. **Dokumentasi fitur dibuat** di `docs/features/F-XX-nama-fitur.md` memakai `docs/features/_TEMPLATE.md`. Dokumentasi harus mencantumkan nama kelas, file, dan fungsi yang sebenarnya, bukan rencana.
4. **Bukti requirement dicatat di `docs/mandatory-requirements/`** lewat `/laporan-requirement <ID> <nama fitur>`: laporan fitur di `fitur/` dan rekap Table 3 dan Table 4 di `README.md`, berisi nama kelas, file, atau fungsi nyata. `docs/MANDATORY_REQUIREMENTS.md` hanya berisi syarat dan tidak diisi jawaban (keputusan T-03).
5. Class diagram di `docs/ARCHITECTURE.md` diperbarui kalau ada kelas baru.

Setelah selesai mengimplementasikan sebuah fitur, Claude wajib langsung membuat dokumen pada poin 3 tanpa menunggu diminta, merangkum hasilnya, lalu mengingatkan pengguna menjalankan `/laporan-requirement` untuk poin 4 (skill ini hanya bisa dijalankan manual).

Setelah build dan test lulus, jalankan `/laporan-requirement <ID> <nama fitur>`. Hasilnya hanya ditulis di `docs/mandatory-requirements/`.

## Alur git

- Jangan commit langsung ke `main`. Pakai branch `feature/F-XX-nama-singkat`, lalu buat pull request.
- Pesan commit: `feat(F-03): catat pembayaran sebagian`, `fix(F-04): ...`, `docs(F-03): ...`, `test(F-04): ...`.
- File inti bersama (`KostDatabase`, `KostKuNavHost`, `Screen`, tema, interface repository) diubah seminimal mungkin dan dikabarkan ke anggota lain agar tidak terjadi konflik merge.
