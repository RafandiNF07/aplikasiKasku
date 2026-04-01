package com.example.myapplication.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Insert
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions ORDER BY transactionDateMillis DESC, createdAt DESC")
    fun getTransactionsFlow(): Flow<List<TransactionEntity>>

    @Query(
        """
        SELECT
            IFNULL(SUM(CASE WHEN type = 'INCOME' THEN amount ELSE 0 END), 0) AS totalIncome,
            IFNULL(SUM(CASE WHEN type = 'EXPENSE' THEN amount ELSE 0 END), 0) AS totalExpense
        FROM transactions
        """
    )
    fun getSummaryFlow(): Flow<BalanceSummary>
}

data class BalanceSummary(
    val totalIncome: Long,
    val totalExpense: Long
)