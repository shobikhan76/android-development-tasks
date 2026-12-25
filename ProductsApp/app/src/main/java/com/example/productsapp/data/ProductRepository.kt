package com.example.productsapp.data

import kotlinx.coroutines.flow.Flow

class ProductRepository(private val dao: ProductDao) {
    val allProducts: Flow<List<Product>> = dao.getAllProducts()

    fun getProductById(id: Long): Flow<Product?> = dao.getProductById(id)

    fun searchProducts(query: String): Flow<List<Product>> =
        dao.searchByName(query)

    suspend fun addProduct(product: Product): Long = dao.insert(product)

    suspend fun updateProduct(product: Product) = dao.update(product)

    suspend fun deleteProduct(product: Product) = dao.delete(product)
}
