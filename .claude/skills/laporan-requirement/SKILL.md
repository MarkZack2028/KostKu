---
name: laporan-requirement
description: Setelah satu fitur KostKu selesai, mencatat bukti untuk Mandatory Requirement 2.1 (OOP, Table 3) dan 2.2 (Coverage Checklist, Table 4), lengkap dengan penjelasan lisan dan persiapan tanya jawab, ke docs/mandatory-requirements/. Dijalankan manual setelah fitur lulus build dan test.
disable-model-invocation: true
argument-hint: "[ID-fitur] [nama fitur]"
---

Fitur yang dilaporkan: $ARGUMENTS

Tujuan: tim bisa menunjukkan DI MANA setiap poin requirement ada di kode dan bisa MENJELASKANNYA secara lisan ketika ditanya dosen atau asisten. Tulis hasilnya hanya di `docs/mandatory-requirements/`. Jangan mengubah kode dan jangan mengubah dokumentasi lain.

## Requirement yang harus dijawab

### 2.1 OOP Requirement (Table 3)
1. Interface atau abstract class, dengan minimal dua implementasi konkret (misalnya Repository interface dengan implementasi Room dan Fake, atau sealed class/interface untuk UI event atau rute navigasi).
2. Inheritance: minimal satu base class yang diturunkan subclass, dengan alasan hierarki yang jelas (bukan pewarisan tanpa alasan).
3. Visibility modifier: private/internal dipakai untuk menyembunyikan detail implementasi (contoh: private MutableStateFlow diekspos sebagai StateFlow publik read-only).
4. Null safety: ?., ?:, let, requireNotNull dipakai dengan sengaja di tempat yang perlu, tanpa !! sembarangan.

Table 3 berisi: Interface or abstract class, Concrete implementation #1, Concrete implementation #2, Inheritance (base → subclass). Kolomnya: OOP concept used, Class / file name, One-sentence reason. Nama class dan file di Table 3 harus SAMA PERSIS dengan Class Diagram di Section 7.6.

### 2.2 Coverage Checklist (Table 4), 21 baris
1. Kotlin essentials: variables, control flow, functions
2. OOP: class, inheritance, abstract class, interface, visibility, overriding, null safety
3. Data class, enum, companion object, extension function, collections
4. Lambda, higher-order function, map/filter/sortedBy, scope functions
5. Jetpack Compose basics: @Composable, Modifier, Button, TextField, event handler
6. Layout: Column, Row, Box, Scaffold, Material 3 components
7. State: remember, rememberSaveable, mutableStateOf, recomposition, state hoisting
8. LazyColumn / LazyRow / LazyVerticalGrid, Card, Material 3 theme
9. UI/UX: visual hierarchy, consistency, accessibility, adaptive layout
10. MVVM: separation of concerns, ViewModel, lifecycle
11. UI State + StateFlow + Unidirectional Data Flow
12. Navigation Compose: NavController, NavHost, route, argument
13. Coroutines: suspend function, scope, dispatcher, error handling
14. REST API / HTTP / JSON / Retrofit (ATAU sumber data lokal/mock yang dijustifikasi)
15. Repository Pattern
16. Room: Entity, DAO, Database, CRUD, Flow (ATAU justifikasi jika tidak berlaku)
17. DataStore (Preferences) / offline-first
18. Device feature: permission + camera/media ATAU location
19. WorkManager dan/atau Notification
20. Automated test: minimal satu unit test atau Compose UI test
21. Compose animation / performance pass / polishing

Untuk baris yang memang tidak berlaku di KostKu, tulis justifikasi, jangan dikosongkan. Contoh baris 14: KostKu sengaja offline-first (BR-04, BR-15), sehingga sumber datanya Room lokal, bukan REST API; sebutkan juga JSON dipakai di backup/restore bila sudah ada.

## Langkah

1. Kumpulkan perubahan fitur ini: `git log --oneline main..HEAD` dan `git diff --stat main...HEAD` (kalau sudah di-merge, cari commit fitur di `git log`). Baca file layar, ViewModel, repository, domain, worker, dan test yang terkait.
2. Verifikasi dan simpan ringkasan output:
   - `./gradlew assembleDebug`
   - `./gradlew testDebugUnitTest`
3. Pemeriksaan otomatis di seluruh `app/src/main`:
   - Cari `!!`. Catat setiap lokasinya dan alasan pemakaiannya, atau tandai sebagai perlu diperbaiki.
   - Cari `MutableStateFlow` dan `MutableState` yang TIDAK private. Catat sebagai pelanggaran enkapsulasi.
   - Untuk setiap nama class atau fungsi yang akan kamu tulis sebagai bukti, pastikan namanya benar-benar ada di kode (grep). Jangan menulis bukti yang tidak bisa ditemukan.
4. Tulis laporan fitur ke `docs/mandatory-requirements/fitur/<ID>-<nama-fitur-kebab-case>.md` dengan template A. Kalau file sudah ada, perbarui, jangan menduplikasi.
5. Perbarui rekap proyek `docs/mandatory-requirements/README.md` dengan template B (buat kalau belum ada). Rekap ini kumulatif untuk SELURUH aplikasi, bukan hanya fitur ini:
   - Table 3: pilih bukti terbaik yang ada di kode saat ini.
   - Table 4: isi ke-21 baris; untuk setiap baris pilih 1–3 lokasi terbaik dari semua fitur yang sudah selesai.
   - Bagian "Celah": baris yang belum punya bukti, beserta fitur berikutnya yang paling cocok untuk mengisinya.
6. Di akhir, laporkan kepada saya: file yang dibuat atau diubah, baris Table 3/4 yang baru terisi oleh fitur ini, celah yang masih ada, dan temuan `!!` atau state yang tidak private. Jangan memperbaiki kode secara diam-diam. Kalau ada celah yang mudah diisi, usulkan saja di mana dan bagaimana.

## Aturan menulis

- Bahasa Indonesia yang ringkas dan natural. Bagian "Cara menjelaskan" ditulis seperti orang berbicara saat presentasi, 2–4 kalimat, tanpa istilah yang tidak dijelaskan.
- Bukti selalu berupa path file + nama class/fungsi, misalnya `ui/screens/tagihan/TagihanViewModel.kt — TagihanViewModel.uiState`.
- Potongan kode maksimal 10 baris per contoh, diambil apa adanya dari kode.
- Jangan mengklaim sesuatu yang tidak ada di kode.

## Batasan

- Hanya boleh membuat atau mengubah file di dalam `docs/mandatory-requirements/`.
- Jangan mengubah kode, `docs/prd.md`, `ARCHITECTURE.md`, `FEATURE_ASSIGNMENT.md`, `docs/DECISIONS.md`, atau `CLAUDE.md`.

## Template A: laporan per fitur

```markdown
# Bukti Requirement: <ID> <Nama Fitur>

- Tanggal: <YYYY-MM-DD>
- Pengerja: <nama dari git log>
- Branch/commit: <...>
- FR/BR/SC terkait: <...>

## Ringkasan fitur
<2–3 kalimat: apa yang dibangun di fitur ini.>

## Kontribusi ke 2.1 OOP
| Konsep | Ada di fitur ini? | Class / file | Alasan satu kalimat |
|---|---|---|---|
| Interface / abstract class | Ya/Tidak | ... | ... |
| Implementasi konkret | ... | ... | ... |
| Inheritance (base → subclass) | ... | ... | ... |
| Visibility modifier | ... | ... | ... |
| Null safety | ... | ... | ... |

Untuk setiap konsep yang "Ya":
### <Konsep>
- Potongan kode:
  ```kotlin
  <maks 10 baris>
  ```
- Cara menjelaskan: <2–4 kalimat lisan>

## Kontribusi ke 2.2 Coverage Checklist
| No | Topik | Class / file / fungsi di fitur ini | Cara menjelaskan |
|---|---|---|---|
<hanya baris yang benar-benar disentuh fitur ini>

## Persiapan tanya jawab
<4–6 pertanyaan yang mungkin diajukan tentang fitur ini beserta jawaban singkatnya. Contoh: "Kenapa state di ViewModel dibuat private?", "Apa yang terjadi kalau data penghuni null?", "Kenapa pakai Flow dari Room?">

## Hasil verifikasi
| Perintah | Hasil |
|---|---|
| ./gradlew assembleDebug | ... |
| ./gradlew testDebugUnitTest | ... |

## Temuan
- `!!` di kode: <lokasi dan alasan, atau "tidak ada">
- State yang tidak private: <lokasi, atau "tidak ada">
```

## Template B: rekap proyek (README.md)

```markdown
# Rekap Mandatory Requirement KostKu

Terakhir diperbarui: <YYYY-MM-DD> setelah fitur <ID>

## Table 3. OOP evidence
| OOP concept used | Class / file name | One-sentence reason |
|---|---|---|
| Interface or abstract class | ... | ... |
| Concrete implementation #1 | ... | ... |
| Concrete implementation #2 | ... | ... |
| Inheritance (base → subclass) | ... | ... |

Catatan: nama di tabel ini harus sama persis dengan Class Diagram Section 7.6.

## Table 4. Coverage checklist
| No | Topic | ✓ | Where in your app (class/file/function) | Fitur |
|---|---|---|---|---|
<21 baris, urutan sama dengan dokumen tugas; ✓ hanya jika buktinya ada di kode; baris yang tidak berlaku diisi justifikasi>

## Celah yang masih kosong
| Topik | Usulan cara mengisi | Fitur yang cocok |
|---|---|---|

## Indeks laporan fitur
| ID | Fitur | Laporan | Tanggal |
|---|---|---|---|
```
