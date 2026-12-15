# Alur Kerja Tim

## 1. Langkah mengerjakan satu fitur

1. Ambil fitur di papan klaim (`docs/FEATURE_ASSIGNMENT.md`, bagian 5), isi nama Anda, dan ubah status menjadi `Dikerjakan`.
2. Pastikan `main` sudah berisi fondasi, lalu buat branch: `git checkout -b feature/F-03-pembayaran`.
3. Buka Claude Code di folder proyek dan jalankan prompt standar (bagian 3). Claude Code otomatis membaca `CLAUDE.md`.
4. Minta rencana dulu dan baca rencananya. Periksa apakah sesuai PRD (user story, FR, BR, skenario yang tercantum untuk fitur itu).
5. Implementasikan, jalankan di emulator atau perangkat, dan jalankan tes.
6. Buat dokumentasi fitur, lalu jalankan `/laporan-requirement <ID> <nama fitur>` untuk mencatat bukti di `docs/mandatory-requirements/` (lihat Definition of Done).
7. Commit, push, lalu buat pull request ke `main`. Minta minimal satu anggota lain mereview.
8. Setelah di-merge, ubah status fitur menjadi `Selesai` dan isi kolom Dokumentasi.

## 2. Definition of Done

Fitur dianggap selesai jika semua poin berikut terpenuhi:

- [ ] Aplikasi ter-build dan fitur berjalan di emulator atau perangkat.
- [ ] Semua skenario PRD yang tercantum untuk fitur itu (kolom Skenario) berhasil dijalankan secara manual.
- [ ] Ada minimal satu unit test atau Compose UI test untuk logika fitur, dan tes lulus.
- [ ] Tidak ada `!!`; `MutableStateFlow` bersifat `private`; validasi input ada sebelum data disimpan (NFR-05).
- [ ] `docs/features/F-XX-nama.md` dibuat dari template, berisi nama kelas dan file yang sebenarnya.
- [ ] Bukti requirement dicatat di `docs/mandatory-requirements/` dengan menjalankan `/laporan-requirement <ID> <nama fitur>` setelah build dan test lulus. `docs/MANDATORY_REQUIREMENTS.md` hanya berisi syarat dan tidak diisi jawaban (keputusan T-03).
- [ ] Class diagram di `docs/ARCHITECTURE.md` diperbarui jika ada kelas baru.
- [ ] Pull request direview oleh minimal satu anggota lain.

## 3. Prompt standar untuk Claude Code

Ganti `F-XX` dan nama fitur. Tempel ke Claude Code di terminal Android Studio.

Memakai Gemini (agent mode) di Android Studio? Ikuti `docs/PANDUAN_AGEN.md`. Aturan untuk agen selain Claude ada di `AGENTS.md`, dan pengganti `/laporan-requirement` ada di `docs/prompts/laporan-requirement.md`.

```
Saya mengerjakan fitur F-XX (nama fitur) untuk proyek KostKu.

1. Baca CLAUDE.md, docs/PRD_KostKu.pdf, docs/MANDATORY_REQUIREMENTS.md,
   docs/ARCHITECTURE.md, dan baris F-XX di docs/FEATURE_ASSIGNMENT.md.
2. Jangan menulis kode dulu. Usulkan rencana implementasi: file yang akan
   dibuat atau diubah, urutan langkah, dan skenario PRD yang akan diuji.
   Sebutkan jika ada hal di PRD yang ambigu.
3. Setelah saya setujui, implementasikan fitur ini, termasuk unit test.
4. Setelah selesai, WAJIB langsung:
   a. buat docs/features/F-XX-nama-fitur.md dari docs/features/_TEMPLATE.md
      dengan nama kelas, file, dan fungsi yang sebenarnya;
   b. ingatkan saya menjalankan /laporan-requirement F-XX (nama fitur)
      setelah build dan test lulus, agar bukti Tabel 3 dan Tabel 4
      tercatat di docs/mandatory-requirements/;
   c. perbarui class diagram di docs/ARCHITECTURE.md bila ada kelas baru.
5. Di akhir, ringkas apa yang dibuat dan baris mandatory mana yang kini terpenuhi.
```

## 4. Konvensi

- **Branch**: `feature/F-XX-nama-singkat`. Jangan commit langsung ke `main`.
- **Commit**: `feat(F-03): ...`, `fix(F-04): ...`, `docs(F-03): ...`, `test(F-04): ...`.
- **File bersama** (`KostDatabase`, `KostKuNavHost`, `Screen`, tema, interface repository): ubah seminimal mungkin dan beri tahu anggota lain di grup. Jika interface repository perlu diubah, kabari dulu karena itu mempengaruhi semua fitur.
- **Konflik merge**: tarik `main` secara berkala (`git pull origin main`) ke branch fitur Anda.
- **Nama kelas** stabil. Jika harus berganti, perbarui `docs/mandatory-requirements/` dan class diagram pada saat yang sama.
