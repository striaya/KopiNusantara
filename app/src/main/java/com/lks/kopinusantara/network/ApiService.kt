package com.lks.kopinusantara.network

import com.lks.kopinusantara.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("register")
    suspend fun register(@Body request: RegisterRequest): Response<BaseResponse>

    @GET("categories")
    suspend fun getCategories(): Response<CategoriesResponse>

    @GET("products")
    suspend fun getProducts(): Response<ProductsResponse>

    @POST("checkout")
    suspend fun checkout(@Body request: CheckoutRequest): Response<BaseResponse>

    @GET("history")
    suspend fun getHistory(@Query("userId") userId: Int): Response<HistoryResponse>
}
