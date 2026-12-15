package com.kostku.data.local

import androidx.room.withTransaction
import com.kostku.domain.repository.TransactionRunner
import javax.inject.Inject

/** Implementasi [TransactionRunner] dengan transaksi Room: semua perubahan di [jalankan] berhasil atau batal bersama. */
class RoomTransactionRunner @Inject constructor(
    private val database: KostDatabase,
) : TransactionRunner {
    override suspend fun <T> jalankan(block: suspend () -> T): T = database.withTransaction(block)
}
