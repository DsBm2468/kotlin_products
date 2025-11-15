package com.example.products_app.ui.screens.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.products_app.data.model.CartItem
import com.example.products_app.data.repository.CartRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CartUiState(
    val cartItems: List<CartItem> = emptyList(),
    val totalPrice: Double = 0.0,
    val showCheckoutDialog: Boolean = false,
    val isCheckoutComplete: Boolean = false
)

@HiltViewModel
class CartViewModel @Inject constructor(
    private val cartRepository: CartRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    init {
        observeCartItems()
    }

    private fun observeCartItems() {
        viewModelScope.launch {
            cartRepository.cartItems.collectLatest { items ->
                _uiState.value = _uiState.value.copy(
                    cartItems = items,
                    totalPrice = items.sumOf { it.totalPrice }
                )
            }
        }
    }

    fun updateQuantity(productId: Int, newQuantity: Int) {
        viewModelScope.launch {
            cartRepository.updateQuantity(productId, newQuantity)
        }
    }

    fun removeFromCart(productId: Int) {
        viewModelScope.launch {
            cartRepository.removeFromCart(productId)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            cartRepository.clearCart()
        }
    }

    fun showCheckoutDialog() {
        if (_uiState.value.cartItems.isNotEmpty()) {
            _uiState.value = _uiState.value.copy(showCheckoutDialog = true)
        }
    }

    fun hideCheckoutDialog() {
        _uiState.value = _uiState.value.copy(showCheckoutDialog = false)
    }

    fun checkout() {
        viewModelScope.launch {
            cartRepository.clearCart()
            _uiState.value = _uiState.value.copy(
                showCheckoutDialog = false,
                isCheckoutComplete = true
            )
        }
    }

    fun resetCheckoutComplete() {
        _uiState.value = _uiState.value.copy(isCheckoutComplete = false)
    }
}