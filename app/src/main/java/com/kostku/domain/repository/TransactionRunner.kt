package com.kostku.domain.repository

/**
 * Menjalankan beberapa operasi repository dalam satu transaksi: semuanya tersimpan, atau tidak
 * ada yang tersimpan sama sekali. Implementasi: `RoomTransactionRunner` (Room) dan
 * `FakeTransactionRunner` (unit test).
 */
interface TransactionRunner {
    suspend fun <T> jalankan(block: suspend () -> T): T
}
