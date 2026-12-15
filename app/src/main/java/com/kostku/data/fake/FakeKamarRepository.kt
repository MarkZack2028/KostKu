package com.kostku.data.fake

import com.kostku.domain.model.Kamar
import com.kostku.domain.repository.KamarRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Implementasi [KamarRepository] di memori untuk unit test dan preview Compose. */
class FakeKamarRepository(awal: List<Kamar> = emptyList()) : KamarRepository {
    private val data = MutableStateFlow(awal)
    private var idBerikutnya = (awal.maxOfOrNull { it.id } ?: 0L) + 1

    override fun observeKamar(termasukArsip: Boolean): Flow<List<Kamar>> =
        data.map { daftar -> daftar.filter { termasukArsip || !it.isArsip }.sortedBy { it.nomorKamar } }

    override fun observeKamarById(id: Long): Flow<Kamar?> = data.map { daftar -> daftar.firstOrNull { it.id == id } }

    override suspend fun isNomorKamarDipakai(nomorKamar: String): Boolean =
        data.value.any { it.nomorKamar == nomorKamar }

    override suspend fun tambah(kamar: Kamar): Long {
        check(!isNomorKamarDipakai(kamar.nomorKamar)) { "Nomor kamar ${kamar.nomorKamar} sudah ada" }
        val baru = kamar.copy(id = idBerikutnya++)
        data.update { it + baru }
        return baru.id
    }

    override suspend fun ubah(kamar: Kamar) =
        data.update { daftar -> daftar.map { if (it.id == kamar.id) kamar else it } }

    override suspend fun arsipkan(id: Long) =
        data.update { daftar -> daftar.map { if (it.id == id) it.copy(isArsip = true) else it } }

    override suspend fun hapusPermanen(id: Long) = data.update { daftar -> daftar.filterNot { it.id == id } }
}
