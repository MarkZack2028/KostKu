package com.kostku.domain.usecase

import com.kostku.domain.model.StatusTagihan
import java.time.YearMonth

sealed interface HasilPengingat {
    data object TidakAda : HasilPengingat
    data class Ada(
        val jumlahTagihan: Int,
        val ringkasanItem: List<ItemPengingat>,
    ) : HasilPengingat
}

data class ItemPengingat(
    val namaPenghuni: String,
    val nomorKamar: String?,
    val periode: YearMonth,
    val status: StatusTagihan,
    val sisa: Long,
)
