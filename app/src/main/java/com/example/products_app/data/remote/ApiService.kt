package com.example.products_app.data.remote

import com.example.products_app.data.model.LoginRequest
import com.example.products_app.data.model.LoginResponse
import com.example.products_app.data.model.Product
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    @POST("auth/login")
    suspend fun login(@Body loginRequest: LoginRequest): Response<LoginResponse>

    @GET("products")
    suspend fun getProducts(): Response<List<Product>>
}

object ApiConstants {
    const val BASE_URL = "https://fakestoreapi.com/"
}