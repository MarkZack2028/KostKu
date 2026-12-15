package com.kostku.data.fake

import com.kostku.domain.repository.TransactionRunner

/** Implementasi [TransactionRunner] untuk unit test: langsung menjalankan block dan menghitung transaksi. */
class FakeTransactionRunner : TransactionRunner {
    var jumlahTransaksi: Int = 0
        private set

    override suspend fun <T> jalankan(block: suspend () -> T): T {
        jumlahTransaksi++
        return block()
    }
}
