package com.example.myapplication.data

data class AuthUser(
    val id: Long,
    val username: String,
    val displayName: String,
    val role: String
)

data class LoginRequest(
    val username: String,
    val password: String
)

data class ApiResponse(
    val success: Boolean,
    val message: String
)

data class DashboardSummary(
    val totalPurchaseSpend: Long,
    val totalSalesRevenue: Long,
    val totalHpp: Long,
    val grossProfit: Long,
    val stockBalance: Long
)

data class FeedItem(
    val entryType: String,
    val code: String,
    val title: String,
    val subtitle: String,
    val amount: Long,
    val dateLabel: String,
    val isPositive: Boolean
)

data class PurchaseInput(
    val invoiceNo: String,
    val purchaseAtMillis: Long,
    val supplierName: String,
    val productName: String,
    val sku: String,
    val category: String,
    val quantity: Int,
    val unitCost: Long,
    val additionalCost: Long,
    val paymentStatus: String,
    val createdBy: Long?
)

data class SaleInput(
    val receiptNo: String,
    val soldAtMillis: Long,
    val customerName: String,
    val productName: String,
    val sku: String,
    val category: String,
    val quantity: Int,
    val unitPrice: Long,
    val discountTotal: Long,
    val paymentMethod: String,
    val cashierName: String,
    val createdBy: Long?
)

enum class TransactionMode {
    PURCHASE,
    SALE;

    companion object {
        fun fromValue(value: String?): TransactionMode {
            return when (value?.uppercase()) {
                SALE.name -> SALE
                else -> PURCHASE
            }
        }
    }
}