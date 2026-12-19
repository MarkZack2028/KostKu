package com.kostku.ui.pengaturan

import com.kostku.ui.base.BaseViewModel
import com.kostku.ui.base.UiEvent
import com.kostku.worker.PenjadwalPengingat
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PengaturanViewModel @Inject constructor(
    private val penjadwalPengingat: PenjadwalPengingat,
) : BaseViewModel() {

    fun ujiPengingatSekarang() {
        penjadwalPengingat.jalankanSekarang()
        kirimEvent(UiEvent.TampilkanPesan("Worker pengingat dijalankan."))
    }
}
