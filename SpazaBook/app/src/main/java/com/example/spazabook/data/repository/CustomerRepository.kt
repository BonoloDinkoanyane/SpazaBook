package com.example.spazabook.data.repository

import com.example.spazabook.data.Models.Customer
import com.example.spazabook.data.Models.dto.AddCustomerRequest
import com.example.spazabook.data.local.dao.CustomerDao
import com.example.spazabook.data.local.entity.toDomain
import com.example.spazabook.data.local.entity.toEntity
import com.example.spazabook.data.remote.SpazaBookApi

class CustomerRepository(
    private val api: SpazaBookApi,
    private val customerDao: CustomerDao
) {

    suspend fun getCustomers(): List<Customer> {
        return try {
            val remote = api.getCustomers()
            customerDao.replaceAll(remote.map { it.toEntity() })
            remote
        } catch (e: Exception) {
            val cached = customerDao.getAll()
            if (cached.isNotEmpty()) cached.map { it.toDomain() } else throw e
        }
    }

    suspend fun getCustomer(id: String): Customer {
        return try {
            val remote = api.getCustomer(id)
            customerDao.upsertAll(listOf(remote.toEntity()))
            remote
        } catch (e: Exception) {
            customerDao.getById(id)?.toDomain() ?: throw e
        }
    }

    // Customer CRUD is online-only (offline-write scope is credit sales + repayments).
    // A successful add is followed by getCustomers() in the ViewModel, which re-caches.
    suspend fun addCustomer(request: AddCustomerRequest): Customer =
        api.createCustomer(request)

    suspend fun updateCustomer(id: String, request: AddCustomerRequest): Customer =
        api.updateCustomer(id, request)

    suspend fun deleteCustomer(id: String) =
        api.deleteCustomer(id)
}