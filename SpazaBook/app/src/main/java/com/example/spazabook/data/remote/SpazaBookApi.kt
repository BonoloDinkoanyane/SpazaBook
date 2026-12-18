package com.example.spazabook.data.remote

import com.example.spazabook.data.Models.*
import com.example.spazabook.data.Models.dto.AddCustomerRequest
import com.example.spazabook.data.remote.dto.DashboardResponse
import retrofit2.http.*

interface SpazaBookApi {

    // -------------------------
    // AUTH
    // -------------------------

    @POST("auth/google")
    suspend fun authenticateWithGoogle(
        @Body request: GoogleLoginRequest
    ): GoogleAuthResponse


    // -------------------------
    // CUSTOMERS
    // -------------------------

    @GET("api/customers")
    suspend fun getCustomers(): List<Customer>

    @GET("api/customers/{id}")
    suspend fun getCustomer(
        @Path("id") id: String
    ): Customer

    @POST("api/customers")
    suspend fun createCustomer(
        @Body request: AddCustomerRequest
    ): Customer

    @PUT("api/customers/{id}")
    suspend fun updateCustomer(
        @Path("id") id: String,
        @Body request: AddCustomerRequest
    ): Customer

    @DELETE("api/customers/{id}")
    suspend fun deleteCustomer(
        @Path("id") id: String
    )


    // -------------------------
    // CUSTOMER LEDGER
    // -------------------------

    @GET("api/ledger/{id}")
    suspend fun getLedger(
        @Path("id") id: String
    ): List<LedgerEntry>


    // -------------------------
    // CREDIT TRANSACTIONS
    // -------------------------

    @POST("api/customers/{id}/credit")
    suspend fun addCreditTransaction(
        @Path("id") customerId: String,
        @Body request: CreditSaleRequest
    ): LedgerEntry


    // -------------------------
    // REPAYMENTS
    // -------------------------

    @POST("api/customers/{id}/repayments")
    suspend fun addRepayment(
        @Path("id") customerId: String,
        @Body request: PaymentRequest
    ): LedgerEntry


    // -------------------------
    // STOCK
    // -------------------------

    @GET("api/stock")
    suspend fun getStockItems(): List<StockItem>

    @GET("api/stock/{id}")
    suspend fun getStockItem(
        @Path("id") id: String
    ): StockItem

    @POST("api/stock")
    suspend fun createStockItem(
        @Body request: AddStockRequest
    ): StockItem

    @PUT("api/stock/{id}")
    suspend fun updateStockItem(
        @Path("id") id: String,
        @Body request: AddStockRequest
    ): StockItem

    @DELETE("api/stock/{id}")
    suspend fun deleteStockItem(
        @Path("id") id: String
    )


    // -------------------------
    // PROFILE
    // -------------------------

    @GET("api/profile")
    suspend fun getProfile(): ShopProfile

    @PUT("api/profile")
    suspend fun updateProfile(
        @Body request: UpdateProfileRequest
    ): ShopProfile


    // -------------------------
    // DASHBOARD
    // -------------------------

    @GET("api/dashboard")
    suspend fun getDashboard(): DashboardResponse
}