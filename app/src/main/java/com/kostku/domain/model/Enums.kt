package com.kostku.domain.model

/** Status kamar (BR-01). Dihitung dari ada tidaknya penghuni aktif, tidak disimpan di database. */
enum class StatusKamar { KOSONG, TERISI }

/**
 * Status tagihan (BR-07). Dihitung dari nominal, total pembayaran, dan tanggal jatuh tempo,
 * tidak disimpan di database. Penanda "Jatuh tempo" di UI bukan nilai enum ini (keputusan D-01).
 */
enum class StatusTagihan { LUNAS, BELUM, MENUNGGAK }

enum class MetodePembayaran { TUNAI, TRANSFER }

/** Pilihan tema aplikasi (FR-22). */
enum class TemaAplikasi { SISTEM, TERANG, GELAP }
