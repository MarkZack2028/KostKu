package com.kostku.data.local

import com.kostku.data.local.entity.AlokasiPembayaranEntity
import com.kostku.data.local.entity.KamarEntity
import com.kostku.data.local.entity.PembayaranEntity
import com.kostku.data.local.entity.PenghuniEntity
import com.kostku.data.local.entity.TagihanEntity
import com.kostku.domain.model.BackupData
import com.kostku.domain.model.MetodePembayaran
import com.kostku.domain.model.Pengaturan
import com.kostku.domain.model.TemaAplikasi
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth

object BackupJsonSerializer {

    fun serialize(backupData: BackupData): String {
        val root = JSONObject()
        root.put("versi", backupData.versi)
        root.put("tanggalBackup", backupData.tanggalBackup)

        // Kamar
        val kamarArray = JSONArray()
        backupData.kamar.forEach { k ->
            val obj = JSONObject()
            obj.put("id", k.id)
            obj.put("nomorKamar", k.nomorKamar)
            obj.put("tarifBulanan", k.tarifBulanan)
            obj.put("catatan", k.catatan ?: JSONObject.NULL)
            obj.put("isArsip", k.isArsip)
            kamarArray.put(obj)
        }
        root.put("kamar", kamarArray)

        // Penghuni
        val penghuniArray = JSONArray()
        backupData.penghuni.forEach { p ->
            val obj = JSONObject()
            obj.put("id", p.id)
            obj.put("kamarId", p.kamarId)
            obj.put("nama", p.nama)
            obj.put("noHp", p.noHp)
            obj.put("tanggalMasuk", p.tanggalMasuk.toString())
            obj.put("tanggalKeluar", p.tanggalKeluar?.toString() ?: JSONObject.NULL)
            obj.put("tarifSewa", p.tarifSewa)
            obj.put("tanggalJatuhTempo", p.tanggalJatuhTempo)
            penghuniArray.put(obj)
        }
        root.put("penghuni", penghuniArray)

        // Tagihan
        val tagihanArray = JSONArray()
        backupData.tagihan.forEach { t ->
            val obj = JSONObject()
            obj.put("id", t.id)
            obj.put("penghuniId", t.penghuniId)
            obj.put("periode", t.periode.toString())
            obj.put("nominal", t.nominal)
            obj.put("tanggalJatuhTempo", t.tanggalJatuhTempo.toString())
            obj.put("terakhirDiingatkan", t.terakhirDiingatkan?.toString() ?: JSONObject.NULL)
            tagihanArray.put(obj)
        }
        root.put("tagihan", tagihanArray)

        // Pembayaran
        val pembayaranArray = JSONArray()
        backupData.pembayaran.forEach { pb ->
            val obj = JSONObject()
            obj.put("id", pb.id)
            obj.put("tanggalBayar", pb.tanggalBayar.toString())
            obj.put("nominal", pb.nominal)
            obj.put("metode", pb.metode.name)
            obj.put("fotoPath", pb.fotoPath ?: JSONObject.NULL)
            obj.put("catatan", pb.catatan ?: JSONObject.NULL)
            pembayaranArray.put(obj)
        }
        root.put("pembayaran", pembayaranArray)

        // Alokasi Pembayaran
        val alokasiArray = JSONArray()
        backupData.alokasiPembayaran.forEach { a ->
            val obj = JSONObject()
            obj.put("id", a.id)
            obj.put("pembayaranId", a.pembayaranId)
            obj.put("tagihanId", a.tagihanId)
            obj.put("nominal", a.nominal)
            alokasiArray.put(obj)
        }
        root.put("alokasiPembayaran", alokasiArray)

        // Pengaturan
        val p = backupData.pengaturan
        val pObj = JSONObject()
        pObj.put("jatuhTempoDefault", p.jatuhTempoDefault)
        pObj.put("pengingatAktif", p.pengingatAktif)
        pObj.put("hariSebelum", p.hariSebelum)
        pObj.put("jamNotifikasi", p.jamNotifikasi.toString())
        pObj.put("tema", p.tema.name)
        pObj.put("namaKos", p.namaKos)
        pObj.put("templatePesanSebelumJatuhTempo", p.templatePesanSebelumJatuhTempo)
        pObj.put("templatePesanMenunggak", p.templatePesanMenunggak)
        root.put("pengaturan", pObj)

        return root.toString(2)
    }

    fun deserialize(jsonString: String): BackupData {
        require(jsonString.isNotBlank()) { "Berkas JSON kosong" }
        val root = JSONObject(jsonString)

        val versi = root.optInt("versi", -1)
        require(versi > 0) { "Versi backup tidak valid: $versi" }
        val tanggalBackup = root.getStringOrNull("tanggalBackup") ?: throw IllegalArgumentException("Tanggal backup tidak ada")

        // Kamar
        val kamarArray = root.getJSONArray("kamar")
        val kamarList = mutableListOf<KamarEntity>()
        for (i in 0 until kamarArray.length()) {
            val obj = kamarArray.getJSONObject(i)
            kamarList.add(
                KamarEntity(
                    id = obj.getLong("id"),
                    nomorKamar = obj.getString("nomorKamar"),
                    tarifBulanan = obj.getLong("tarifBulanan"),
                    catatan = obj.getStringOrNull("catatan"),
                    isArsip = obj.getBoolean("isArsip"),
                ),
            )
        }

        // Penghuni
        val penghuniArray = root.getJSONArray("penghuni")
        val penghuniList = mutableListOf<PenghuniEntity>()
        for (i in 0 until penghuniArray.length()) {
            val obj = penghuniArray.getJSONObject(i)
            penghuniList.add(
                PenghuniEntity(
                    id = obj.getLong("id"),
                    kamarId = obj.getLong("kamarId"),
                    nama = obj.getString("nama"),
                    noHp = obj.getString("noHp"),
                    tanggalMasuk = LocalDate.parse(obj.getString("tanggalMasuk")),
                    tanggalKeluar = obj.getStringOrNull("tanggalKeluar")?.let(LocalDate::parse),
                    tarifSewa = obj.getLong("tarifSewa"),
                    tanggalJatuhTempo = obj.getInt("tanggalJatuhTempo"),
                ),
            )
        }

        // Tagihan
        val tagihanArray = root.getJSONArray("tagihan")
        val tagihanList = mutableListOf<TagihanEntity>()
        for (i in 0 until tagihanArray.length()) {
            val obj = tagihanArray.getJSONObject(i)
            tagihanList.add(
                TagihanEntity(
                    id = obj.getLong("id"),
                    penghuniId = obj.getLong("penghuniId"),
                    periode = YearMonth.parse(obj.getString("periode")),
                    nominal = obj.getLong("nominal"),
                    tanggalJatuhTempo = LocalDate.parse(obj.getString("tanggalJatuhTempo")),
                    terakhirDiingatkan = obj.getStringOrNull("terakhirDiingatkan")?.let(LocalDateTime::parse),
                ),
            )
        }

        // Pembayaran
        val pembayaranArray = root.getJSONArray("pembayaran")
        val pembayaranList = mutableListOf<PembayaranEntity>()
        for (i in 0 until pembayaranArray.length()) {
            val obj = pembayaranArray.getJSONObject(i)
            pembayaranList.add(
                PembayaranEntity(
                    id = obj.getLong("id"),
                    tanggalBayar = LocalDate.parse(obj.getString("tanggalBayar")),
                    nominal = obj.getLong("nominal"),
                    metode = MetodePembayaran.valueOf(obj.getString("metode")),
                    fotoPath = obj.getStringOrNull("fotoPath"),
                    catatan = obj.getStringOrNull("catatan"),
                ),
            )
        }

        // Alokasi Pembayaran
        val alokasiArray = root.getJSONArray("alokasiPembayaran")
        val alokasiList = mutableListOf<AlokasiPembayaranEntity>()
        for (i in 0 until alokasiArray.length()) {
            val obj = alokasiArray.getJSONObject(i)
            alokasiList.add(
                AlokasiPembayaranEntity(
                    id = obj.getLong("id"),
                    pembayaranId = obj.getLong("pembayaranId"),
                    tagihanId = obj.getLong("tagihanId"),
                    nominal = obj.getLong("nominal"),
                ),
            )
        }

        // Pengaturan
        val pObj = root.getJSONObject("pengaturan")
        val pengaturan = Pengaturan(
            jatuhTempoDefault = pObj.getInt("jatuhTempoDefault"),
            pengingatAktif = pObj.getBoolean("pengingatAktif"),
            hariSebelum = pObj.getInt("hariSebelum"),
            jamNotifikasi = LocalTime.parse(pObj.getString("jamNotifikasi")),
            tema = TemaAplikasi.valueOf(pObj.getString("tema")),
            namaKos = pObj.getString("namaKos"),
            templatePesanSebelumJatuhTempo = pObj.getString("templatePesanSebelumJatuhTempo"),
            templatePesanMenunggak = pObj.getString("templatePesanMenunggak"),
        )

        return BackupData(
            versi = versi,
            tanggalBackup = tanggalBackup,
            kamar = kamarList,
            penghuni = penghuniList,
            tagihan = tagihanList,
            pembayaran = pembayaranList,
            alokasiPembayaran = alokasiList,
            pengaturan = pengaturan,
        )
    }

    private fun JSONObject.getStringOrNull(key: String): String? {
        if (!has(key) || isNull(key)) return null
        val value = getString(key)
        return if (value == "null") null else value
    }
}
