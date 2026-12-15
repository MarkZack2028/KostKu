package com.kostku.data.local

import com.kostku.data.local.dao.TotalPerTagihanRow
import com.kostku.data.local.entity.AlokasiPembayaranEntity
import com.kostku.data.local.entity.KamarEntity
import com.kostku.data.local.entity.PembayaranEntity
import com.kostku.data.local.entity.PenghuniEntity
import com.kostku.data.local.entity.TagihanEntity
import com.kostku.domain.model.AlokasiPembayaran
import com.kostku.domain.model.Kamar
import com.kostku.domain.model.Pembayaran
import com.kostku.domain.model.Penghuni
import com.kostku.domain.model.Tagihan
import com.kostku.domain.model.TotalDibayar

// Mapper dibuat internal: hanya lapisan data yang perlu tahu bentuk entity Room.

internal fun KamarEntity.toDomain() = Kamar(id, nomorKamar, tarifBulanan, catatan, isArsip)
internal fun Kamar.toEntity() = KamarEntity(id, nomorKamar, tarifBulanan, catatan, isArsip)

internal fun PenghuniEntity.toDomain() =
    Penghuni(id, kamarId, nama, noHp, tanggalMasuk, tanggalKeluar, tarifSewa, tanggalJatuhTempo)

internal fun Penghuni.toEntity() =
    PenghuniEntity(id, kamarId, nama, noHp, tanggalMasuk, tanggalKeluar, tarifSewa, tanggalJatuhTempo)

internal fun TagihanEntity.toDomain() =
    Tagihan(id, penghuniId, periode, nominal, tanggalJatuhTempo, terakhirDiingatkan)

internal fun Tagihan.toEntity() =
    TagihanEntity(id, penghuniId, periode, nominal, tanggalJatuhTempo, terakhirDiingatkan)

internal fun PembayaranEntity.toDomain() = Pembayaran(id, tanggalBayar, nominal, metode, fotoPath, catatan)
internal fun Pembayaran.toEntity() = PembayaranEntity(id, tanggalBayar, nominal, metode, fotoPath, catatan)

internal fun AlokasiPembayaranEntity.toDomain() = AlokasiPembayaran(id, pembayaranId, tagihanId, nominal)
internal fun AlokasiPembayaran.toEntity() = AlokasiPembayaranEntity(id, pembayaranId, tagihanId, nominal)

internal fun TotalPerTagihanRow.toDomain() = TotalDibayar(tagihanId, total)
