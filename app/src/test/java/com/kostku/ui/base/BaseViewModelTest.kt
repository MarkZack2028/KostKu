package com.kostku.ui.base

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BaseViewModelTest {

    /** Subclass uji untuk memanggil fungsi protected milik BaseViewModel. */
    private class ContohViewModel : BaseViewModel() {
        var galatDiterima: Throwable? = null
            private set

        fun jalankanYangGagal(pesan: String?) =
            launchSafely(onError = { galatDiterima = it }) { throw IllegalStateException(pesan) }
    }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `galat di launchSafely dikirim sebagai pesan`() = runTest {
        val viewModel = ContohViewModel()
        viewModel.jalankanYangGagal("Nominal melebihi sisa tagihan")

        assertEquals(UiEvent.TampilkanPesan("Nominal melebihi sisa tagihan"), viewModel.events.first())
        assertEquals("Nominal melebihi sisa tagihan", viewModel.galatDiterima?.message)
    }

    @Test
    fun `galat tanpa pesan memakai pesan umum`() = runTest {
        val viewModel = ContohViewModel()
        viewModel.jalankanYangGagal(null)

        assertEquals(UiEvent.TampilkanPesan("Terjadi kesalahan. Coba lagi."), viewModel.events.first())
    }
}
