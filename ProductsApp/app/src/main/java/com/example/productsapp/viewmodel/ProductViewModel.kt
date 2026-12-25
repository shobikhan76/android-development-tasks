package com.example.productsapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.productsapp.data.Product
import com.example.productsapp.data.ProductRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProductViewModel(
    private val repository: ProductRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedProduct = MutableStateFlow<Product?>(null)
    val selectedProduct: StateFlow<Product?> = _selectedProduct.asStateFlow()

    private var productLoadJob: Job? = null

    val products: StateFlow<List<Product>> =
        _searchQuery
            .flatMapLatest { query ->
                if (query.isBlank()) repository.allProducts
                else repository.searchProducts(query)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    fun onSearchChanged(value: String) {
        _searchQuery.value = value
    }

    fun loadProduct(productId: Long) {
        productLoadJob?.cancel()
        productLoadJob = viewModelScope.launch {
            repository.getProductById(productId).collect {
                _selectedProduct.value = it
            }
        }
    }

    fun clearSelectedProduct() {
        productLoadJob?.cancel()
        _selectedProduct.value = null
    }

    fun addProduct(product: Product) {
        viewModelScope.launch { repository.addProduct(product) }
    }

    fun editProduct(product: Product) {
        viewModelScope.launch { repository.updateProduct(product) }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch { repository.deleteProduct(product) }
    }
}
