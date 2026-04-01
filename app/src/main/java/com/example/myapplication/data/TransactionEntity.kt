package com.example.myapplication.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val type: String,
    val amount: Long,
    val description: String,
    val transactionDate: String,
    val transactionDateMillis: Long,
    val createdAt: Long = System.currentTimeMillis()
)