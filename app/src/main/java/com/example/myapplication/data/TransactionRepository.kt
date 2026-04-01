package com.example.myapplication.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class TransactionRepository(private val dao: TransactionDao) {

    fun getTransactionsFlow(): Flow<List<TransactionEntity>> = dao.getTransactionsFlow()

    fun getSummaryFlow(): Flow<BalanceSummary> = dao.getSummaryFlow()

    suspend fun insertTransaction(transaction: TransactionEntity) {
        withContext(Dispatchers.IO) {
            dao.insertTransaction(transaction)
        }
    }
}