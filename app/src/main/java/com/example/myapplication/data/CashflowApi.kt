package com.example.myapplication.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface CashflowApi {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthUser

    @POST("purchases")
    suspend fun savePurchase(@Body request: PurchaseInput): ApiResponse

    @POST("sales")
    suspend fun saveSale(@Body request: SaleInput): ApiResponse

    @GET("dashboard/summary")
    suspend fun loadSummary(): DashboardSummary

    @GET("transactions/recent")
    suspend fun loadRecentFeed(@Query("limit") limit: Int = 10): List<FeedItem>
}