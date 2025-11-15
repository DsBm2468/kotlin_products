package com.example.products_app.data.repository

import com.example.products_app.data.local.PreferencesManager
import com.example.products_app.data.model.CartItem
import com.example.products_app.data.model.LoginRequest
import com.example.products_app.data.model.Product
import com.example.products_app.data.remote.ApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
    object Loading : Result<Nothing>()
}

@Singleton
class AuthRepository @Inject constructor(
    private val apiService: ApiService,
    private val preferencesManager: PreferencesManager
) {
    val isLoggedIn: Flow<Boolean> = preferencesManager.isLoggedIn

    suspend fun login(username: String, password: String): Result<Boolean> {
        return try {
            val response = apiService.login(LoginRequest(username, password))
            if (response.isSuccessful && response.body() != null) {
                preferencesManager.saveLoginState(true, response.body()!!.token)
                Result.Success(true)
            } else {
                Result.Error("Credenciales inválidas")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error de conexión")
        }
    }

    suspend fun logout() {
        preferencesManager.logout()
    }
}

@Singleton
class ProductRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getProducts(): Result<List<Product>> {
        return try {
            val response = apiService.getProducts()
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error("Error al cargar productos")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Error de conexión")
        }
    }
}

@Singleton
class CartRepository @Inject constructor(
    private val preferencesManager: PreferencesManager
) {
    val cartItems: Flow<List<CartItem>> = preferencesManager.cartItems

    suspend fun addToCart(product: Product, quantity: Int) {
        val currentItems = cartItems.first().toMutableList()
        val existingItem = currentItems.find { it.product.id == product.id }

        if (existingItem != null) {
            currentItems.remove(existingItem)
            currentItems.add(existingItem.copy(quantity = existingItem.quantity + quantity))
        } else {
            currentItems.add(CartItem(product, quantity))
        }

        preferencesManager.saveCartItems(currentItems)
    }

    suspend fun updateQuantity(productId: Int, newQuantity: Int) {
        val currentItems = cartItems.first().toMutableList()
        val index = currentItems.indexOfFirst { it.product.id == productId }

        if (index != -1) {
            if (newQuantity > 0) {
                currentItems[index] = currentItems[index].copy(quantity = newQuantity)
            } else {
                currentItems.removeAt(index)
            }
            preferencesManager.saveCartItems(currentItems)
        }
    }

    suspend fun removeFromCart(productId: Int) {
        val currentItems = cartItems.first().toMutableList()
        currentItems.removeAll { it.product.id == productId }
        preferencesManager.saveCartItems(currentItems)
    }

    suspend fun clearCart() {
        preferencesManager.clearCart()
    }
}