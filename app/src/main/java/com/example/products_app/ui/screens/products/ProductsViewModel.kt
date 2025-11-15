package com.example.products_app.ui.screens.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.products_app.data.model.Product
import com.example.products_app.data.repository.AuthRepository
import com.example.products_app.data.repository.CartRepository
import com.example.products_app.data.repository.ProductRepository
import com.example.products_app.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProductsUiState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val cartItemCount: Int = 0,
    val selectedProduct: Product? = null,
    val selectedQuantity: Int = 1,
    val showAddToCartDialog: Boolean = false
)

@HiltViewModel
class ProductsViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductsUiState())
    val uiState: StateFlow<ProductsUiState> = _uiState.asStateFlow()

    init {
        loadProducts()
        observeCartItems()
    }

    private fun loadProducts() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            when (val result = productRepository.getProducts()) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        products = result.data,
                        isLoading = false
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
                else -> {}
            }
        }
    }

    private fun observeCartItems() {
        viewModelScope.launch {
            cartRepository.cartItems.collectLatest { items ->
                _uiState.value = _uiState.value.copy(
                    cartItemCount = items.sumOf { it.quantity }
                )
            }
        }
    }

    fun showAddToCartDialog(product: Product) {
        _uiState.value = _uiState.value.copy(
            selectedProduct = product,
            selectedQuantity = 1,
            showAddToCartDialog = true
        )
    }

    fun hideAddToCartDialog() {
        _uiState.value = _uiState.value.copy(
            showAddToCartDialog = false,
            selectedProduct = null,
            selectedQuantity = 1
        )
    }

    fun updateSelectedQuantity(quantity: Int) {
        if (quantity > 0) {
            _uiState.value = _uiState.value.copy(selectedQuantity = quantity)
        }
    }

    fun addToCart() {
        val product = _uiState.value.selectedProduct ?: return
        val quantity = _uiState.value.selectedQuantity

        viewModelScope.launch {
            cartRepository.addToCart(product, quantity)
            hideAddToCartDialog()
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }

    fun retryLoadProducts() {
        loadProducts()
    }
}