package com.example.productsapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.productsapp.data.Product
import com.example.productsapp.viewmodel.ProductViewModel

@Composable
fun ProductDetailScreen(
    productId: Long,
    viewModel: ProductViewModel,
    onBack: () -> Unit
) {
    val isNewProduct = productId == -1L
    val selectedProduct by viewModel.selectedProduct.collectAsState()

    var name by rememberSaveable(productId) { mutableStateOf("") }
    var price by rememberSaveable(productId) { mutableStateOf("") }
    var description by rememberSaveable(productId) { mutableStateOf("") }
    var stock by rememberSaveable(productId) { mutableStateOf("0") }
    var category by rememberSaveable(productId) { mutableStateOf("") }
    var errorMessage by rememberSaveable(productId) { mutableStateOf<String?>(null) }

    LaunchedEffect(productId) {
        if (isNewProduct) {
            viewModel.clearSelectedProduct()
        } else {
            viewModel.loadProduct(productId)
        }
    }

    LaunchedEffect(selectedProduct?.id, productId) {
        val product = selectedProduct
        if (!isNewProduct && product != null && product.id == productId) {
            name = product.name
            price = product.price.toString()
            description = product.description
            stock = product.stock.toString()
            category = product.category
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(onClick = onBack) { Text("Back") }

        Text(
            text = if (isNewProduct) "New Product" else "Product Details",
            style = MaterialTheme.typography.headlineSmall
        )

        if (!isNewProduct && selectedProduct == null) {
            Text("Loading product...")
        } else {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Name") },
                singleLine = true
            )
            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Price") },
                singleLine = true
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Description") }
            )
            OutlinedTextField(
                value = stock,
                onValueChange = { stock = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Stock") },
                singleLine = true
            )
            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Category") },
                singleLine = true
            )

            errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            val parsedPrice = price.toDoubleOrNull()
            val parsedStock = stock.toIntOrNull()
            val canSave = name.isNotBlank() &&
                parsedPrice != null && parsedPrice >= 0.0 &&
                parsedStock != null && parsedStock >= 0

            if (isNewProduct) {
                Button(
                    onClick = {
                        if (canSave) {
                            viewModel.addProduct(
                                Product(
                                    name = name.trim(),
                                    price = parsedPrice!!,
                                    description = description.trim(),
                                    stock = parsedStock!!,
                                    category = category.trim()
                                )
                            )
                            onBack()
                        } else {
                            errorMessage = "Enter a name, a valid non-negative price and stock."
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Add Product")
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (canSave) {
                                viewModel.editProduct(
                                    Product(
                                        id = productId,
                                        name = name.trim(),
                                        price = parsedPrice!!,
                                        description = description.trim(),
                                        stock = parsedStock!!,
                                        category = category.trim()
                                    )
                                )
                                onBack()
                            } else {
                                errorMessage = "Enter a name, a valid non-negative price and stock."
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save")
                    }

                    Button(
                        onClick = {
                            selectedProduct?.let {
                                viewModel.deleteProduct(it)
                                onBack()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Delete")
                    }
                }
            }
        }
    }
}
