package com.example.myapplication.data

import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class CashflowRepository {

    private val api: CashflowApi = Retrofit.Builder()
        .baseUrl(DatabaseConfig.apiBaseUrl)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(CashflowApi::class.java)

    suspend fun authenticate(username: String, password: String): AuthUser? {
        return try {
            api.login(LoginRequest(username, password))
        } catch (exception: HttpException) {
            if (exception.code() == 401) {
                null
            } else {
                throw exception
            }
        }
    }

    suspend fun savePurchase(input: PurchaseInput) {
        val response = api.savePurchase(input)
        if (!response.success) {
            throw IllegalStateException(response.message)
        }
    }

    suspend fun saveSale(input: SaleInput) {
        val response = api.saveSale(input)
        if (!response.success) {
            throw IllegalStateException(response.message)
        }
    }

    suspend fun loadSummary(): DashboardSummary = api.loadSummary()

    suspend fun loadRecentFeed(limit: Int = 10): List<FeedItem> = api.loadRecentFeed(limit)
}