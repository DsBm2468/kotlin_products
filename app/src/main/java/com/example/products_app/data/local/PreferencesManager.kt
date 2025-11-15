package com.example.products_app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.products_app.data.model.CartItem
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "shopping_preferences")

@Singleton
class PreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore

    companion object {
        private val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        private val USER_TOKEN = stringPreferencesKey("user_token")
        private val CART_ITEMS = stringPreferencesKey("cart_items")
    }

    private val gson = Gson()

    // Auth Methods
    val isLoggedIn: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[IS_LOGGED_IN] ?: false
    }

    suspend fun saveLoginState(isLoggedIn: Boolean, token: String? = null) {
        dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = isLoggedIn
            if (token != null) {
                preferences[USER_TOKEN] = token
            }
        }
    }

    suspend fun logout() {
        dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = false
            preferences.remove(USER_TOKEN)
        }
    }

    // Cart Methods
    val cartItems: Flow<List<CartItem>> = dataStore.data.map { preferences ->
        val json = preferences[CART_ITEMS] ?: return@map emptyList()
        try {
            val type = object : TypeToken<List<CartItem>>() {}.type
            gson.fromJson<List<CartItem>>(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun saveCartItems(items: List<CartItem>) {
        dataStore.edit { preferences ->
            val json = gson.toJson(items)
            preferences[CART_ITEMS] = json
        }
    }

    suspend fun clearCart() {
        dataStore.edit { preferences ->
            preferences.remove(CART_ITEMS)
        }
    }
}